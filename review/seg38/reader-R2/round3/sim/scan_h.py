import math, random, scan, harness as H, realclient as rc
MS, TICK = H.MS, H.TICK
# As scan.run, but the excess over the recent-moves box in x/z only, and in y above the box only (a mob shown below the floor cannot be hit through it).
def run(path, rtt, jit, gap, seed, secs=12, frame_ms=1000/60):
    r = random.Random(seed); end = secs * 1000 * MS
    sends = []; sent = 10 * MS
    while sent < end:
        sends.append((sent, path(sent))); sent += gap * MS
    rec = []; last = 0
    for s, _ in sends:
        last = max(last, s + (rtt // 2 + (r.randint(0, jit) if jit else 0)) * MS); rec.append(last)
    B = rc.Real(sends[0][1]); phase = r.random() * frame_ms; nt = rec[0] + 30 * MS; h = 0; got = []; f = 0; w = 0
    while True:
        fr = int((phase + f * frame_ms) * MS); f += 1
        if fr > end: break
        if fr < rec[0]: continue
        while nt <= fr:
            B.tick(fr); nt += TICK
            if fr > rec[0] + 2000 * MS:
                pts = [p for (ts, p) in got if ts >= fr - 2000 * MS]
                lo = [min(p[i] for p in pts) - 0.1 for i in range(3)]; hi = [max(p[i] for p in pts) + 0.1 for i in range(3)]
                X = B.x
                w = max(w, math.sqrt(max(lo[0] - X[0], 0, X[0] - hi[0]) ** 2 + max(lo[2] - X[2], 0, X[2] - hi[2]) ** 2 + max(0, X[1] - hi[1]) ** 2))
        while h < len(sends) and rec[h] <= fr:
            p = sends[h][1]; B.add(rec[h], p, p[1] <= 64.0); got.append((rec[h], p)); h += 1
    return w
for jit in (100, 200):
    print(f"run gap200 j{jit}: real outside the recent-moves box sideways or above: {max(run(H.RUN, 100, jit, 200, s) for s in range(1, 21)):.3f} (20 seeds)")
