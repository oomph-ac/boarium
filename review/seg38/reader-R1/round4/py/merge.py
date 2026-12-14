# Does FollowerEnvelope's MAX_PERIODS merge ever narrow delayRange()? Port of setPeriod/delayRange (2cb8075f..a47c68f4), with and without the cap,
# on random period ranges and tick gaps (many periods in one tick, as for a far actor or answers released together).
import random, struct
def f32(x): return struct.unpack('f', struct.pack('f', x))[0]
S = 3
def smoothed(c, old, t):
    if c >= S: return t
    v = f32(f32(c / f32(S)) * f32(t - old)); return old + int(v)
def delay(p): return max(100, min(800, 2 * p))
def add(periods, lo, hi, ticks, cap):
    periods.append((lo, hi, ticks))
    while len(periods) > 2 and ticks - periods[1][2] >= S: periods.pop(0)
    if cap and len(periods) > cap:
        a = periods.pop(0); b = periods[0]; periods[0] = (min(a[0], b[0]), max(a[1], b[1]), b[2])
def rng(periods, ticks):
    if not periods: return (100, 100)
    dlo, dhi = 10**9, -10**9; mlo, mhi = -10**9, 10**9
    for i in range(len(periods) - 1, -1, -1):
        p = periods[i]; mlo = max(mlo, p[0]); mhi = min(mhi, p[1])
        if mlo > mhi: break
        olo, ohi = (periods[i-1][0], periods[i-1][1]) if i > 0 else (0, 0)
        since = min(ticks - p[2], S)
        for c in range(since, S + 1):
            dlo = min(dlo, delay(smoothed(c, olo, mlo))); dhi = max(dhi, delay(smoothed(c, ohi, mhi)))
        if since == S: break
    return dlo, dhi
r = random.Random(5); bad = 0; trials = 0; merges = 0
for trial in range(20000):
    A, B = [], []; ticks = 0
    for step in range(r.randint(5, 30)):
        ticks += r.choice((0, 0, 0, 1, 1, 2, 5))
        lo = r.choice((0, 0, 50, 50, 100, 200, 400, r.randint(0, 600))); hi = lo + r.choice((0, 0, 10, 50, 150))
        add(A, lo, hi, ticks, 8); add(B, lo, hi, ticks, None)
        merges += len(B) > 8
        for extra in (0, 1, 2, 3):
            a, b = rng(A, ticks + extra), rng(B, ticks + extra); trials += 1
            if a[0] > b[0] or a[1] < b[1]: bad += 1
print(f"{trials} checks, {merges} with more than 8 periods; capped range narrower than uncapped in {bad}")
