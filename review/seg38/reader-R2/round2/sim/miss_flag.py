# Honest hit while the shown set is untrusted (Reach keeps only Boar's two boxes, which lead the client's pick box).
# Cow (0.9 x 1.3) sprinting away at an angle; the client's pick box has its nearest point at 2.85 from the eye.
# For looks spread over the pick box's face: does the look miss both of Boar's boxes, and is their nearest point past 2.91?
# Base: a miss is a silent cancel. seg38 (7a77cb6e): that nearest distance is reported as a Reach flag.
import math
EYE = (0.0, 1.62, 0.0)
HW, H, EXP, TOL = 0.45, 1.3, 0.1, 2.91
def box(cx, cz, e=EXP):
    return (cx - HW - e, -e, cz - HW - e), (cx + HW + e, H + e, cz + HW + e)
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
    lo, hi = b
    p = [min(max(EYE[i], lo[i]), hi[i]) for i in range(3)]
    return math.dist(p, EYE)
for lead_ticks in (2, 3):
    for angle in (20, 45, 70):
        step = 0.28 * lead_ticks
        a = math.radians(angle)
        # pick box centre on +z; nearest point 2.85 away
        cz = 2.85 + HW
        for scale in [x / 100 for x in range(250, 330)]:
            if closest(box(0, cz * scale / 2.85 * 2.85 / cz * cz / cz, 0)) >= 2.85: break
        pick = (0.0, None)
        lo = 2.0
        while closest(box(0, lo, 0)) < 2.85: lo += 0.001
        pz = lo
        legacy = [(math.sin(a) * step * f, pz + math.cos(a) * step * f) for f in (0.7, 1.0)]
        flagged = total = 0
        worst = 0
        n = 40
        for i in range(n + 1):
            for j in range(n + 1):
                tx = -HW + 2 * HW * i / n
                ty = H * j / n
                p = (tx, ty, pz - HW)          # a point on the pick box's near face
                d = [p[k] - EYE[k] for k in range(3)]
                L = math.sqrt(sum(v * v for v in d)); d = [v / L for v in d]
                if L - 0.1 > TOL: continue     # out of honest reach
                total += 1
                if all(clip(d, box(*c)) is None for c in legacy):
                    c = min(closest(box(*c)) for c in legacy)
                    if c > TOL:
                        flagged += 1; worst = max(worst, c)
        print(f"Boar's boxes {lead_ticks} ticks ahead at sprint, running away at {angle:2d} deg: {flagged}/{total} honest looks flagged (up to {worst:.2f})")
