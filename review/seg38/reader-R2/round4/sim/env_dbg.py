import sys, env as V, grid as G, drive as D
ev = eval(sys.argv[1], {'G': G}); dl = dict(G.FIXED + G.JIT)[sys.argv[2]]
out = D.run(ev, dl, 6000, seed=1); stream = D.run.stream
cls = V.sample_clients(stream, 60, 1)
bad = []
for k, f, x, ps, tr, why, a in out:
    if k < 40 or not tr: continue
    for i, c in enumerate(cls):
        if k in c:
            e = ps.excess([c[k], 64.0, 0.0])
            if e > 0.01: bad.append((round(e, 3), k, i, round(c[k], 3), round(ps.lo(0), 3), round(ps.hi(0), 3)))
bad.sort(reverse=True); print(len(bad), bad[:8])
print([s for s in stream if s[0] != 'tick'][:12])
