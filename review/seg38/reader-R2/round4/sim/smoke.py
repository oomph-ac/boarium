import grid as G, drive as D
for P in (50, 200):
    ev = G.steady(P, G.WALK, True)
    out = D.run(ev, lambda i, r: 50, 3000, seed=1)
    w, b = D.measure(out)
    print(P, w, b, sum(1 for o in out if o[4]), len(out))
    for o in out[:8]: print("  ", o[0], round(o[1],1), [round(v,3) for v in o[2]], round(o[3].lo(0),3), round(o[3].hi(0),3), o[4], o[5], o[6])
