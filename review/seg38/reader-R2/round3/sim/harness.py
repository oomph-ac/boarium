# The PredictedMovementTest network (downlink jitter, 60 fps frames, ticks in frames, stamps = arrival) with both client ports.
# Prints, after the first 2 s: the most the real client is from the test client, and the most it is outside the box around the moves it
# received in the last 2 s widened by 0.1 (a stand-in for recentHull, which bounds the miss report).
import math, random, realclient as rc
MS = rc.MS; TICK = 50 * MS
def RUN(t):
    s = t / TICK; ph = s % 30 / 30
    y = 64 + max(0, 1.25 * math.sin(math.pi * ph * 3)) * (1 if ph < 1/3 else 0)
    return (0.3 * s, y, 2 * math.sin(s / 20))
SPRINT = lambda t: (0.28 * t / TICK, 64.0, 0.0)
def KNOCK(t):
    s = t / TICK; since = s % 40
    return (math.floor(s / 40) * 2.5 + (1 - 0.6 ** since) / 0.4, 64.0, 0.0)
def STROLL(seed):
    r = random.Random(seed); legs = []; t = 0; x = z = 0.0
    while t < 20000 * MS:
        walk = r.randint(300, 1500) * MS; pause = r.randint(100, 900) * MS; ang = r.uniform(0, 2 * math.pi); air = r.random() < 0.3
        legs.append((t, t + walk, x, z, ang, air)); x += math.cos(ang) * 0.215 * walk / TICK; z += math.sin(ang) * 0.215 * walk / TICK; t += walk + pause
    def path(tt):
        for a, b, x0, z0, ang, air in legs:
            if tt < a: break
            last = (a, b, x0, z0, ang, air)
        a, b, x0, z0, ang, air = last
        d = 0.215 * (min(tt, b) - a) / TICK
        return (x0 + math.cos(ang) * d, 64.0 + (0.4 if air else 0.0), z0 + math.sin(ang) * d)
    return path
def run(path, rtt, jit, gaps, per_send, seed, secs=12, frame_ms=1000 / 60):
    r = random.Random(seed); end = secs * 1000 * MS
    sends = []; sent = 10 * MS; g = 0
    while sent < end:
        sends.append((sent, [path(sent - i * TICK) for i in range(per_send - 1, -1, -1)]))
        sent += gaps[g % len(gaps)] * MS * per_send; g += 1
    rec = []; last = 0
    for s, _ in sends:
        last = max(last, s + (rtt // 2 + (r.randint(0, jit) if jit else 0)) * MS); rec.append(last)
    p0 = sends[0][1][0]; A, B = rc.Test(p0), rc.Real(p0)
    phase = r.random() * frame_ms; nxt_tick = rec[0] + 30 * MS; h = 0; got = []
    worst_d = worst_h = 0.0; where = None
    f = 0
    while True:
        fr = int((phase + f * frame_ms) * MS); f += 1
        if fr > end: break
        if fr < rec[0]: continue
        while nxt_tick <= fr:
            A.tick(fr); B.tick(fr); nxt_tick += TICK
            if fr > rec[0] + 2000 * MS:
                d = math.dist(A.x, B.x)
                if d > worst_d: worst_d, where = d, fr // MS
                pts = [p for (ts, p) in got if ts >= fr - 2000 * MS] or [got[-1][1]]
                lo = [min(p[i] for p in pts) - 0.1 for i in range(3)]; hi = [max(p[i] for p in pts) + 0.1 for i in range(3)]
                ex = math.sqrt(sum(max(lo[i] - B.x[i], 0, B.x[i] - hi[i]) ** 2 for i in range(3)))
                worst_h = max(worst_h, ex)
        while h < len(sends) and rec[h] <= fr:
            for p in sends[h][1]:
                g_ = p[1] <= 64.0
                A.add(rec[h], p, g_); B.add(rec[h], p, g_); got.append((rec[h], p))
            h += 1
    return worst_d, worst_h, where
if __name__ == '__main__':
    cfgs = [("run rtt100 j30", RUN, 100, 30, [50], 1), ("run gaps200 j30", RUN, 100, 30, [200], 1), ("run bursts3 j20", RUN, 100, 20, [50], 3),
            ("run gaps mix", RUN, 100, 20, [10, 90, 50, 10, 140], 1), ("sprint j0", SPRINT, 100, 0, [50], 1), ("sprint gaps200", SPRINT, 100, 0, [200], 1),
            ("knock j30", KNOCK, 100, 30, [50], 1), ("run j200 gaps200", RUN, 100, 200, [200], 1), ("run bursts3 j100", RUN, 100, 100, [50], 3)]
    for name, path, rtt, jit, gaps, ps in cfgs:
        res = [run(path, rtt, jit, gaps, ps, s) for s in range(1, 6)]
        print(f"{name:20s} |real-test| max {max(r[0] for r in res):.3f}   real outside recent-moves box+0.1: {max(r[1] for r in res):.3f}")
    for gap in (50, 100, 200):
        for air_seed in range(1, 4):
            res = [run(STROLL(air_seed * 10 + s), 100, 20, [gap], 1, s, secs=20) for s in range(1, 4)]
            print(f"stroll gaps{gap} set{air_seed}    |real-test| max {max(r[0] for r in res):.3f}   real outside recent-moves box+0.1: {max(r[1] for r in res):.3f}")
