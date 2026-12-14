import env2 as V, grid as G, drive as D, functools
V_sample = V.sample
for emax, fr in ((25, 25), (40, 25)):
    V.sample = functools.partial(V_sample, emax=emax, fr=fr)
    for name, ev in (("burst P100 x2 g", G.burst(100, 2, G.WALK, True)), ("burst P100 x3 air", G.burst(100, 3, G.WALK, False)),
                     ("burst P100 x4 g", G.burst(100, 4, G.WALK, True)), ("stroll P200 G450 air", G.stroll(200, 450, G.WALK, False)),
                     ("stroll P50 G1300 air", G.stroll(50, 1300, G.WALK, False))):
        for dn, dl in G.FIXED + [G.JIT[1]]:
            wo, we = V.check(ev, dl, n=150)
            print(f"emax={emax} fr={fr} {name:22s} {dn:6s} outside {wo[0]:.3f} {wo[1] if wo[0] > 0.005 else ''} | back past furthest-back client {we[0]:.3f} {we[1]}", flush=True)
