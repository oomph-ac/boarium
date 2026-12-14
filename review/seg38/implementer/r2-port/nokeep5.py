import collections, band5 as B, grid5 as G, drive5 as D
for P, Gp, g in ((100, 450, True), (50, 450, True), (200, 450, True)):
    ev = G.stroll(P, Gp, G.WALK, g)
    for seed in (1, 2, 3):
        keeps = {}
        def on_tick(k, f, cl, pmc):
            keeps[k] = [(e[1], e[2]) for e in pmc.env.keep_events if e[0] == pmc.env.ticks]
            keeps.setdefault('ps', {})[k] = (pmc.env.shown.lo(0), pmc.env.shown.hi(0), pmc.env.target.lo(0), pmc.env.target.hi(0))
        out = D.run(ev, G.FIXED[0][1], 5000 + Gp, seed=seed, on_tick=on_tick)
        fam = B.family(D.run.stream, seed, 200)
        for k, v in keeps.items():
            if k == 'ps' or not any(kk for _, kk in v): continue
            whys = collections.Counter(c[k][1] for c in fam if k in c)
            kept = sum(1 for c in fam if k in c and c[k][2])
            xs = [c[k][0][0] for c in fam if k in c]
            print(f"P{P} G{Gp} g={g} seed {seed} tick {k}: timing(late stamps?) {v}; clients keeping {kept}/{len(xs)}; picks {dict(whys)}; clients x [{min(xs):.3f},{max(xs):.3f}] set {tuple(round(q,3) for q in keeps['ps'][k])}")
