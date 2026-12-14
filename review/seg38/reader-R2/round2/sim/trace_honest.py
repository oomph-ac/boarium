# For each attack in B's trace: does the look at the aimed box's closest point hit, within Boar's reach tolerance,
# the box the honest client really picks (the box after its last tick, "render" in the trace) or the box after this tick ("shown")?
import math, re, sys
EYE = (0.0, 1.62, 0.0)
HW, H, EXP, TOL = 0.45, 1.3, 0.1, 2.91

def closest(cx, cz, hw=HW, exp=0.0):
    lo = (cx - hw - exp, 0 - exp, cz - hw - exp); hi = (cx + hw + exp, H + exp, cz + hw + exp)
    p = [min(max(EYE[i], lo[i]), hi[i]) for i in range(3)]
    return p, math.dist(p, EYE)

def clip(d, cx, cz, exp=EXP):
    lo = (cx - HW - exp, -exp, cz - HW - exp); hi = (cx + HW + exp, H + exp, cz + HW + exp)
    t0, t1 = 0.0, 100.0
    for i in range(3):
        if abs(d[i]) < 1e-12:
            if EYE[i] < lo[i] or EYE[i] > hi[i]:
                return None
            continue
        a, b = (lo[i] - EYE[i]) / d[i], (hi[i] - EYE[i]) / d[i]
        if a > b: a, b = b, a
        t0, t1 = max(t0, a), min(t1, b)
        if t0 > t1: return None
    return t0

lines = open(sys.argv[1]).read().splitlines()
held = set(int(x) for x in lines[0].split()[1:])
cur = None
rows = []
for ln in lines[1:]:
    m = re.match(r"t=(\d+) .*client shown=\(([-\d.]+),([-\d.]+)\) render=\(([-\d.]+),([-\d.]+)\)", ln)
    if m:
        cur = tuple(float(x) for x in m.groups()); continue
    m = re.match(r"\s+attack (\d+) aim=\(([-\d.]+),([-\d.]+)\) age=(\d+)", ln)
    if m:
        i = int(m.group(1)); ax, az = float(m.group(2)), float(m.group(3))
        p, dist = closest(ax, az)
        d = [p[k] - EYE[k] for k in range(3)]; n = math.sqrt(sum(x * x for x in d)); d = [x / n for x in d]
        hr = clip(d, cur[3], cur[4]); hs = clip(d, cur[1], cur[2])
        rows.append((i, i not in held, hr is not None and hr <= TOL, hs is not None and hs <= TOL, hr, hs))
n = len(rows)
print("attacks", n, "boarPassed", sum(r[1] for r in rows))
print("hit honest pick box (render, before the tick):", sum(r[2] for r in rows))
print("hit box after the tick (shown):", sum(r[3] for r in rows))
print("hit either:", sum(r[2] or r[3] for r in rows))
print("boar passed but honest pick box misses:", sum(r[1] and not r[2] for r in rows), " ...and shown misses too:", sum(r[1] and not r[2] and not r[3] for r in rows))
print("boar held but honest pick box hits:", sum((not r[1]) and r[2] for r in rows))
