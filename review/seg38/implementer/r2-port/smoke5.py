import grid5 as G, drive5 as D
for P in (50, 200):
    ev = G.steady(P, G.WALK, True)
    out = D.run(ev, lambda i, r: 50, 3000, seed=1)
    w, b = D.measure(out)
    print(P, w, b, sum(1 for o in out if o[4]), len(out))
