# Round-2 miss_flag.py against the a1cf033d bound: an honest look that misses Boar's two boxes is now measured against those boxes and also the box around
# the recent moves (widened by 0.1, plus the cow's size). The recent moves run from Boar's boxes back along the path past the client's pick box.
import math
EYE = (0.0, 1.62, 0.0)
HW, H, EXP, TOL = 0.45, 1.3, 0.1, 2.91
def box(cx, cz, e=EXP): return (cx - HW - e, -e, cz - HW - e), (cx + HW + e, H + e, cz + HW + e)
def clip(d, b):
    lo, hi = b; t0, t1 = 0.0, 100.0
    for i in range(3):
        if abs(d[i]) < 1e-12:
            if not lo[i] <= EYE[i] <= hi[i]: return None
            continue
        a, c = (lo[i] - EYE[i]) / d[i], (hi[i] - EYE[i]) / d[i]
        if a > c: a, c = c, a
        t0, t1 = max(t0, a), min(t1, c)
        if t0 > t1: return None
    return t0
def closest(b):
    lo, hi = b; p = [min(max(EYE[i], lo[i]), hi[i]) for i in range(3)]; return math.dist(p, EYE)
for lead_ticks in (2, 3, 6):
    for angle in (20, 45, 70):
        step = 0.28 * lead_ticks; a = math.radians(angle)
        pz = 2.0
        while closest(box(0, pz, 0)) < 2.85: pz += 0.001
        legacy = [(math.sin(a) * step * f, pz + math.cos(a) * step * f) for f in (0.7, 1.0)]
        # recent moves: from 40 ticks back along the path to Boar's newest place; the hull is their box widened by 0.1 and the cow's half width.
        path = [(math.sin(a) * 0.28 * k, pz + math.cos(a) * 0.28 * k) for k in range(-40 + lead_ticks, lead_ticks + 1)]
        hull = ((min(p[0] for p in path) - HW - 0.1, -0.1, min(p[1] for p in path) - HW - 0.1), (max(p[0] for p in path) + HW + 0.1, H + 0.1, max(p[1] for p in path) + HW + 0.1))
        old = new = total = 0; worst = 0
        n = 40
        for i in range(n + 1):
            for j in range(n + 1):
                p = (-HW + 2 * HW * i / n, H * j / n, pz - HW)
                d = [p[k] - EYE[k] for k in range(3)]; L = math.sqrt(sum(v * v for v in d)); d = [v / L for v in d]
                if L - 0.1 > TOL: continue
                total += 1
                if all(clip(d, box(*c)) is None for c in legacy):
                    c = min(closest(box(*c)) for c in legacy)
                    old += c > TOL
                    c2 = min(c, closest(hull))
                    new += c2 > TOL; worst = max(worst, c2)
        print(f"Boar's boxes {lead_ticks} ticks ahead, running away at {angle:2d} deg: round-2 bound flags {old}/{total}, a1cf033d bound flags {new}/{total} (nearest up to {worst:.2f})")
