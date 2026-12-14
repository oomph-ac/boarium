# 1) A port of MoveHull.distanceAtLeast (a47c68f4/3e18f3ec), checked against a reference distance (many projected-gradient steps over the
#    convex weights, which converge to the true distance from above). The port must never be more than the reference.
# 2) How far a no-look hit can be from the cow's own box and still go unreported, for paths the old 40-input AABB let through (round 3 M1).
import math, random
def clamp(v, a, b): return a if v < a else b if v > b else v
def support(places, n, w, lo, hi):
    m = max(n[0]*p[0]+n[1]*p[1]+n[2]*p[2] for p in places)
    return m + w*(abs(n[0])+abs(n[2])) + max(n[1]*lo, n[1]*hi)
def at_least(places, eye, reach, grow, hw, below, above, steps=64):
    w, lo, hi = hw+grow, below-grow, above+grow
    f = places[0]; q = eye
    x = [clamp(q[0], f[0]-w, f[0]+w), clamp(q[1], f[1]+lo, f[1]+hi), clamp(q[2], f[2]-w, f[2]+w)]
    best = 0.0
    for _ in range(steps):
        g = [x[i]-q[i] for i in range(3)]; L = math.sqrt(sum(c*c for c in g))
        if L <= reach: return min(best, reach)
        n = [-c/L for c in g]
        best = max(best, sum(n[i]*q[i] for i in range(3)) - support(places, n, w, lo, hi))
        if best > reach: return best
        c = min(places, key=lambda p: g[0]*p[0]+g[1]*p[1]+g[2]*p[2])
        d = [c[0]+(-w if g[0] > 0 else w)-x[0], c[1]+(lo if g[1] > 0 else hi)-x[1], c[2]+(-w if g[2] > 0 else w)-x[2]]
        gap = -sum(g[i]*d[i] for i in range(3)); span = sum(v*v for v in d)
        if gap <= 1e-9 or span == 0: break
        t = min(1.0, gap/span); x = [x[i]+t*d[i] for i in range(3)]
    return best
def true_dist(places, eye, grow, hw, below, above, iters=4000):
    # exact: hull of the 8 corners of each grown box; Frank-Wolfe with away steps is overkill, plain FW to many steps gives an upper bound
    w, lo, hi = hw+grow, below-grow, above+grow
    pts = [(p[0]+sx*w, p[1]+(lo if sy < 0 else hi), p[2]+sz*w) for p in places for sx in (-1, 1) for sy in (-1, 1) for sz in (-1, 1)]
    x = list(pts[0]); best = float('inf')
    for k in range(iters):
        g = [x[i]-eye[i] for i in range(3)]
        best = min(best, math.sqrt(sum(c*c for c in g)))
        c = min(pts, key=lambda p: g[0]*p[0]+g[1]*p[1]+g[2]*p[2])
        d = [c[i]-x[i] for i in range(3)]; gap = -sum(g[i]*d[i] for i in range(3)); span = sum(v*v for v in d)
        if gap <= 1e-12 or span == 0: break
        t = min(1.0, gap/span); x = [x[i]+t*d[i] for i in range(3)]
    return min(best, math.sqrt(sum((x[i]-eye[i])**2 for i in range(3))))
rnd = random.Random(7); worst = 0; over = 0; N = 3000
for _ in range(N):
    k = rnd.randint(1, 30); c = [rnd.uniform(-6, 6), 0, rnd.uniform(-6, 6)]
    pl = [(c[0]+rnd.gauss(0, 1.5), rnd.choice((0, 0, 0.5, 1)), c[2]+rnd.gauss(0, 1.5)) for _ in range(k)]
    eye = (rnd.uniform(-10, 10), 1.62, rnd.uniform(-10, 10))
    a = at_least(pl, eye, 2.91, 0.1, 0.45, 0, 1.3); t = true_dist(pl, eye, 0.1, 0.45, 0, 1.3)
    if a > t + 1e-6: over += 1
    if a > 2.91: worst = max(worst, a - t)
print(f"MoveHull port: {over} of {N} random hulls gave more than the true distance; when it reports, it is at most {worst:.4f} under... (lower bound gap)")
# 2) no-look hit: the hull lower bound against the cow's own box, eye at (0, 1.62, 0), cow 0.9 x 1.3 on the ground, 40 inputs of moves.
def own(p): return math.sqrt(max(abs(p[0])-0.55, 0)**2 + max(abs(p[2])-0.55, 0)**2 + max(0, 1.62-1.4)**2)
def unreported(path, n=40, T0=40, T1=400):
    worst = 0
    for T in range(T0, T1):
        pl = [path(t) for t in range(T-n, T+1)]
        if at_least(pl, (0, 1.62, 0), 2.91, 0.1, 0.45, 0, 1.3) <= 2.91:
            worst = max(worst, own(pl[-1]))
    return worst
for s, lab in ((0.215, "walk"), (0.28, "sprint")):
    for D in (4.0, 5.0, 6.0):
        u = (math.sqrt(.5), math.sqrt(.5)); nr = (math.sqrt(.5), -math.sqrt(.5))
        print(f"{lab}, straight line {D} blocks away: unreported up to {unreported(lambda t: (D*nr[0]+(t-200)*s*u[0], 0, D*nr[1]+(t-200)*s*u[1])):.2f} from its own box")
    R = 5.0
    print(f"{lab}, circling at {R}: unreported up to {unreported(lambda t: (R*math.cos(t*s/R), 0, R*math.sin(t*s/R))):.2f}")
