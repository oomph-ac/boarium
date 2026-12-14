import sys, grid as G, drive as D
ev = eval(sys.argv[1], {'G': G}); dl = dict(G.FIXED + G.JIT + G.BIG)[sys.argv[2]]
best = []
for seed in range(1, 4):
    out = D.run(ev, dl, 6000, seed=seed)
    for k, f, x, ps, tr, why, a in out:
        if k >= 40 and tr: best.append((x[0] - ps.lo(0), seed, k, round(x[0], 3), round(ps.lo(0), 3), round(ps.hi(0), 3)))
best.sort(reverse=True); print(best[:5])
