import sys, random, grid as G, drive as D, client as C, env2 as V
MS, T = D.MS, D.T
ev = eval(sys.argv[1], {'G': G}); dl = dict(G.FIXED + G.JIT)[sys.argv[2]]; lo, hi = int(sys.argv[3]), int(sys.argv[4])
snap = {}
def on_tick(k, f, cl, pmc):
    if lo <= k <= hi:
        env = pmc.env; ps = env.shown; E, L = env.last_E, env.last_L
        fmt = lambda pk: None if pk is None else f"[{pk.lower.seq}-{pk.upper.seq} a={pk.alpha:.2f} k={int(pk.keeps)} pt=({pk.point[0]:.2f},{pk.point[1]:.2f}) also={None if pk.also is None else [(round(a[0],2), round(a[1],2)) for a in pk.also]}]"
        snap[k] = f"boar x[{ps.lo(0):.3f},{ps.hi(0):.3f}] y[{ps.lo(1):.3f},{ps.hi(1):.3f}] tgt y[{env.target.lo(1):.3f},{env.target.hi(1):.3f}] mask={env.mask:04b} dl={env.delay_range()} E={fmt(E)} L={fmt(L)} ent={[(e.seq, e.lo//MS, e.hi//MS, round(e.p[0],2), round(e.p[1],2), int(e.g)) for e in env.entries]}"
D.run(ev, dl, 6000, seed=1, on_tick=on_tick); stream = D.run.stream
cl = None; last = -(1 << 62)
for e in stream:
    if e[0] == 'tick':
        if cl:
            cl.tick(e[1] * T)
            if lo <= e[1] <= hi:
                print(e[1], f"late client x=({cl.x[0]:.3f},{cl.x[1]:.3f}) t=({cl.t[0]:.2f},{cl.t[1]:.2f}) st={cl.steps} why={cl.why} a={cl.alpha} cl={cl.cl.seq if cl.cl else None} dq={[(x.seq, x.stamp//MS, round(x.p[0],2), round(x.p[1],2), int(x.g)) for x in cl.d]} per={cl.old},{cl.tgt},{cl.cnt}")
                print("     ", snap[e[1]])
        continue
    kind, sent, j, p, g = e
    s = (j + 1) * T - MS
    s = max(s, last); last = s
    if kind == 'add': cl = C.Client(p, s); cl.SENTPER = True; cl.add(s, p, g, True, sent=sent); cl.add(s, None, False, False)
    elif kind == 'move': cl.add(s, p, g, True, sent=sent)
    else: cl.add(s, None, g, False)
