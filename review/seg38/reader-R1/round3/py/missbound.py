# Reach's miss report (a1cf033d): a look that misses every box is reported only when the eye is more than 2.91 from every miss box
# (the shown set, and the AABB of the moves answered within the last 40 inputs, each grown by the cow's half width 0.45 and BOX_EXPANSION 0.1).
# For a reach cheat whose look misses (no rotation sent), how far from the cow's own box can it hit unreported?
# Cow box 0.9 wide, 1.3 tall, on the ground (y 0); eye at y 1.62 on the player at the origin. Moves every 50 ms.
import math
HW, H, EXP, TOL, EYE_Y = 0.45, 1.3, 0.1, 2.91, 1.62
def dist_box(lo, hi):
    # eye (0, EYE_Y, 0) to box [lo, hi] in x, z, with y range [-EXP, H + EXP]
    dx = max(lo[0] - 0, 0, 0 - hi[0]); dz = max(lo[1] - 0, 0, 0 - hi[1])
    dy = max(0, EYE_Y - (H + EXP))
    return math.sqrt(dx*dx + dy*dy + dz*dz)
def worst(path, n=40):
    # path(t) for t in ticks; the attack at tick T with moves T-n..T. Returns the largest own-box distance with no report, over T.
    best = 0
    for T in range(n, 400):
        pts = [path(t) for t in range(T - n, T + 1)]
        g = HW + EXP
        lo = (min(p[0] for p in pts) - g, min(p[1] for p in pts) - g); hi = (max(p[0] for p in pts) + g, max(p[1] for p in pts) + g)
        aabb = dist_box(lo, hi)
        # tight: the path itself (segments), each point's grown box; a lower bound on what a convex hull of the moves would give is the polyline,
        # so also give the zonotope-free bound: distance to the nearest move's grown box
        near = min(dist_box((p[0]-g, p[1]-g), (p[0]+g, p[1]+g)) for p in pts)
        cur = pts[-1]
        own = dist_box((cur[0]-HW-EXP, cur[1]-HW-EXP), (cur[0]+HW+EXP, cur[1]+HW+EXP))
        if aabb <= TOL:
            best = max(best, own)
        yield own, aabb, near
def report(name, path):
    unreported_aabb = max((own for own, aabb, near in worst(path) if aabb <= TOL), default=0)
    unreported_path = max((own for own, aabb, near in worst(path) if near <= TOL), default=0)
    print(f"{name}: hits unreported from up to {unreported_aabb:.2f} from the cow's own box with the 40-input AABB; up to {unreported_path:.2f} with the moves themselves")
for speed, label in ((0.11, "walk 2.2 b/s"), (0.215, "walk 4.3 b/s"), (0.28, "sprint 5.6 b/s")):
    for D in (4.0, 5.0, 6.0):
        u = (math.sqrt(.5), math.sqrt(.5)); nrm = (math.sqrt(.5), -math.sqrt(.5))
        p = lambda t, s=speed, D=D: (D*nrm[0] + (t-200)*s*u[0], D*nrm[1] + (t-200)*s*u[1])
        report(f"{label}, diagonal line passing {D} blocks away", p)
    R = 5.0
    c = lambda t, s=speed: (R*math.cos(t*s/R), R*math.sin(t*s/R))
    report(f"{label}, circling the player at {R} blocks", c)
