import math, random, sys, realclient as rc
from harness import RUN, MS, TICK
# Instrumented: log the real client's picks with alpha < 0 or via the two-entry fallback, and its worst excess outside the recent-moves box.
class RealLog(rc.Real):
    def apply(s, lower, upper, lk):
        super().apply(lower, upper, lk)
        s.lastpick = (lower.stamp // MS, upper.stamp // MS, lk // MS, s.alpha, lower in s.d, len(s.d))
def run(seed, rtt=100, jit=200, gap=200, secs=12, frame_ms=1000/60, path=RUN):
    r = random.Random(seed); end = secs * 1000 * MS
    sends = []; sent = 10 * MS
    while sent < end:
        sends.append((sent, [path(sent)])); sent += gap * MS
    rec = []; last = 0
    for s, _ in sends:
        last = max(last, s + (rtt // 2 + (r.randint(0, jit) if jit else 0)) * MS); rec.append(last)
    A, B = rc.Test(sends[0][1][0]), RealLog(sends[0][1][0]); B.lastpick = None
    phase = r.random() * frame_ms; nt = rec[0] + 30 * MS; h = 0; got = []; f = 0; worst = (0, None)
    wt = 0
    while True:
        fr = int((phase + f * frame_ms) * MS); f += 1
        if fr > end: break
        if fr < rec[0]: continue
        while nt <= fr:
            A.tick(fr); B.tick(fr); nt += TICK
            if fr > rec[0] + 2000 * MS:
                pts = [p for (ts, p) in got if ts >= fr - 2000 * MS]
                lo = [min(p[i] for p in pts) - 0.1 for i in range(3)]; hi = [max(p[i] for p in pts) + 0.1 for i in range(3)]
                ex = lambda X: math.sqrt(sum(max(lo[i] - X[i], 0, X[i] - hi[i]) ** 2 for i in range(3)))
                e, et = ex(B.x), ex(A.x)
                wt = max(wt, et)
                if e > worst[0]: worst = (e, fr // MS, B.lastpick, [round(v, 2) for v in B.x], [round(v, 2) for v in B.t], [round(v, 2) for v in A.x])
        while h < len(sends) and rec[h] <= fr:
            for p in sends[h][1]:
                A.add(rec[h], p, p[1] <= 64.0); B.add(rec[h], p, p[1] <= 64.0); got.append((rec[h], p))
            h += 1
    return worst, wt
for seed in range(1, 6):
    w, wt = run(seed)
    print(seed, f"real outside {w[0]:.3f} at {w[1]} ms; last pick (lowerStamp, upperStamp, lookup, alpha, lowerInDeque, dequeSize)={w[2]} real={w[3]} tgt={w[4]} test={w[5]}; test outside max {wt:.3f}")
