import os, sys, band5 as B, grid5 as G, drive5 as D
W = G.WALK
def side(name, ev, until):
    ah = be = 0; mah = mbe = 0.0; whys = {}
    for seed in (1, 2, 3):
        out = D.run(ev, G.FIXED[0][1], until, seed=seed)
        fam = B.family(D.run.stream, seed, 60)
        for k, f, x, ps, tr, why, a in out:
            if k < 40 or not tr: continue
            for c in fam:
                if k not in c: continue
                p, cw, _ = c[k]
                if ps.excess(p, 1e-3) > 1e-3:
                    if p[0] > ps.hi(0): ah += 1; mah = max(mah, p[0] - ps.hi(0))
                    else: be += 1; mbe = max(mbe, ps.lo(0) - p[0])
    print(f"{name}: ahead {ah} (max {mah:.3f}), behind {be} (max {mbe:.3f})")
for P, Gp, g in ((200, 250, True), (200, 450, True), (100, 450, True), (200, 450, False)):
    side(f"stroll P{P} G{Gp} ground={g}", G.stroll(P, Gp, W, g), 5000 + Gp)
for P, n, g in ((100, 4, False), (50, 4, False), (100, 3, False)):
    side(f"burst P{P} x{n} ground={g}", G.burst(P, n, W, g), 6000)
