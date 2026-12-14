import math, random, harness as H, realclient as rc
MS, TICK = H.MS, H.TICK
class RL(rc.Real):
    def tick(s, now):
        s.why = None; d0 = list(s.d); cl0 = s.cl; p0 = s.picks
        super().tick(now)
        if s.picks > p0:
            in_d = s.cl in d0
            s.why = ('fallback2' if (cl0 is not None and s.cl is d0[0] and len(d0) == 2 and cl0.stamp >= 0 and not any(e.stamp <= s.cl.stamp and e is not s.cl for e in d0)) else 'pick') + f" a={s.alpha:.2f}"
def run(path, rtt, jit, gap, per, seed, secs=12, frame_ms=1000/60):
    r = random.Random(seed); end = secs * 1000 * MS
    sends = []; sent = 10 * MS
    while sent < end:
        sends.append((sent, [path(sent - i * TICK) for i in range(per - 1, -1, -1)])); sent += gap * MS * per
    rec = []; last = 0
    for s, _ in sends:
        last = max(last, s + (rtt // 2 + (r.randint(0, jit) if jit else 0)) * MS); rec.append(last)
    A, B = rc.Test(sends[0][1][0]), RL(sends[0][1][0]); B.why = None
    phase = r.random() * frame_ms; nt = rec[0] + 30 * MS; h = 0; f = 0; ahead = behind = 0; hist = []
    while True:
        fr = int((phase + f * frame_ms) * MS); f += 1
        if fr > end: break
        if fr < rec[0]: continue
        while nt <= fr:
            A.tick(fr); B.tick(fr); nt += TICK
            hist.append((fr // MS, round(A.x[0], 3), round(B.x[0], 3), B.why, A.picks, B.picks))
            if fr > rec[0] + 2000 * MS:
                d = B.x[0] - A.x[0]
                if d > ahead: ahead, wa = d, len(hist)
                if -d > behind: behind, wb = -d, len(hist)
        while h < len(sends) and rec[h] <= fr:
            for p in sends[h][1]:
                A.add(rec[h], p, p[1] <= 64.0); B.add(rec[h], p, p[1] <= 64.0)
            h += 1
    return ahead, behind, hist, (wa if ahead else None), (wb if behind else None)
for seed in range(1, 6):
    a, b, hist, wa, wb = run(H.RUN, 100, 20, 50, 3, seed)
    print(f"seed {seed}: real ahead of test along the path by up to {a:.3f}, behind by up to {b:.3f}")
    if seed == 1:
        for row in hist[(wa or 1) - 6:(wa or 1)]: print("   ahead ", row)
        for row in hist[(wb or 1) - 6:(wb or 1)]: print("   behind", row)
