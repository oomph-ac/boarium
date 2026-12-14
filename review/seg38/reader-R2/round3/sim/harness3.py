import math, random, realclient as rc
from harness import RUN, MS, TICK
class RealLog(rc.Real):
    def apply(s, lower, upper, lk):
        fb = lower not in s.d or lower is not None
        super().apply(lower, upper, lk)
        if s.alpha < 0:
            s.log.append((lk // MS, lower.stamp // MS, upper.stamp // MS, round(s.alpha, 2), lower in s.d, [round(v, 2) for v in lower.p], [round(v, 2) for v in upper.p], [round(v, 2) for v in s.t]))
def run(seed, rtt=100, jit=200, gap=200, secs=12, frame_ms=1000/60, path=RUN):
    r = random.Random(seed); end = secs * 1000 * MS
    sends = []; sent = 10 * MS
    while sent < end:
        sends.append((sent, [path(sent)])); sent += gap * MS
    rec = []; last = 0
    for s, _ in sends:
        last = max(last, s + (rtt // 2 + (r.randint(0, jit) if jit else 0)) * MS); rec.append(last)
    B = RealLog(sends[0][1][0]); B.log = []
    phase = r.random() * frame_ms; nt = rec[0] + 30 * MS; h = 0; f = 0
    while True:
        fr = int((phase + f * frame_ms) * MS); f += 1
        if fr > end: break
        if fr < rec[0]: continue
        while nt <= fr:
            B.tick(fr); nt += TICK
        while h < len(sends) and rec[h] <= fr:
            for p in sends[h][1]:
                B.add(rec[h], p, p[1] <= 64.0)
            h += 1
    return B.log
for seed in range(1, 6):
    log = run(seed)
    print("seed", seed, len(log), "negative-alpha picks")
    for e in log[:4]: print("   lookup", e[0], "lower", e[1], "upper", e[2], "alpha", e[3], "lowerInDeque", e[4], "lower", e[5], "upper", e[6], "target", e[7])
