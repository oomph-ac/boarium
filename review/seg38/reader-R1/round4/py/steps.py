# Frank-Wolfe steps MoveHull takes near the tolerance, and inner loop work per attack (11 eye steps), for a wandering cow's 105 places.
import math, random
exec(open("hull.py").read().split("def true_dist")[0].replace("def at_least(", "def _unused(", 0))
def at_least_n(places, eye, reach, grow, hw, below, above, steps=64):
    w, lo, hi = hw+grow, below-grow, above+grow
    f = places[0]; q = eye
    x = [clamp(q[0], f[0]-w, f[0]+w), clamp(q[1], f[1]+lo, f[1]+hi), clamp(q[2], f[2]-w, f[2]+w)]
    best = 0.0
    for s in range(steps):
        g = [x[i]-q[i] for i in range(3)]; L = math.sqrt(sum(c*c for c in g))
        if L <= reach: return s + 1
        n = [-c/L for c in g]
        best = max(best, sum(n[i]*q[i] for i in range(3)) - support(places, n, w, lo, hi))
        if best > reach: return s + 1
        c = min(places, key=lambda p: g[0]*p[0]+g[1]*p[1]+g[2]*p[2])
        d = [c[0]+(-w if g[0] > 0 else w)-x[0], c[1]+(lo if g[1] > 0 else hi)-x[1], c[2]+(-w if g[2] > 0 else w)-x[2]]
        gap = -sum(g[i]*d[i] for i in range(3)); span = sum(v*v for v in d)
        if gap <= 1e-9 or span == 0: return s + 1
        t = min(1.0, gap/span); x = [x[i]+t*d[i] for i in range(3)]
    return steps
r = random.Random(1); counts = []
for trial in range(2000):
    a = r.uniform(0, 2*math.pi); pts = []; x = z = 0.0
    for k in range(105):
        if k % 30 == 0: a += r.uniform(-1.5, 1.5)
        x += 0.11*math.cos(a); z += 0.11*math.sin(a); pts.append((x, 0.0, z))
    cx, cz = sum(p[0] for p in pts)/len(pts), sum(p[2] for p in pts)/len(pts)
    ang = r.uniform(0, 2*math.pi); lo, hi = 0.0, 20.0
    for _ in range(40):   # place the eye so the true distance is just past 2.91 along this direction
        mid = (lo+hi)/2; e = (cx+mid*math.cos(ang), 1.62, cz+mid*math.sin(ang))
        if true_dist(pts, e, 0.1, 0.45, 0, 1.3, iters=300) > 2.95: hi = mid
        else: lo = mid
    counts.append(at_least_n(pts, (cx+hi*math.cos(ang), 1.62, cz+hi*math.sin(ang)), 2.91, 0.1, 0.45, 0, 1.3))
counts.sort()
print(f"eye 0.04 past tolerance: steps median {counts[len(counts)//2]}, 90% {counts[int(.9*len(counts))]}, max {counts[-1]}, at the cap {sum(c == 64 for c in counts)}")
print(f"worst inner work per attack: 11 eye steps x 64 steps x 2 x 105 places = {11*64*2*105} dot products")
