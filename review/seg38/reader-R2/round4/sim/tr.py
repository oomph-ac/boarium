import sys, grid as G, drive as D, client as C
P, Gp, ground, seed, lo, hi = int(sys.argv[1]), int(sys.argv[2]), sys.argv[3] == '1', int(sys.argv[4]), int(sys.argv[5]), int(sys.argv[6])
fr = sys.argv[7] if len(sys.argv) > 7 else '60'; st = sys.argv[8] if len(sys.argv) > 8 else 'arrival'
ev = G.stroll(P, Gp, G.WALK, ground)
MS = D.MS
def on_tick(k, f, cl, pmc):
    if lo <= k <= hi:
        env = pmc.env; ps = env.shown
        E, L = getattr(env, 'last_E', None), getattr(env, 'last_L', None)
        fmt = lambda pk: None if pk is None else f"[{pk.lower.seq}-{pk.upper.seq} a={pk.alpha:.2f} keeps={pk.keeps} pt={pk.point[0]:.3f} also={None if pk.also is None else [round(a[0],3) for a in pk.also]}]"
        print(f"k={k} f={f:.1f} CL x={cl.x[0]:.3f} t={cl.t[0]:.3f} why={cl.why} a={cl.alpha} cl={cl.cl.seq if cl.cl else None} dq={[(e.seq, round(e.stamp/MS), round(e.p[0],2)) for e in cl.d]}")
        print(f"     BOAR shown=[{ps.lo(0):.3f},{ps.hi(0):.3f}] target=[{env.target.lo(0):.3f},{env.target.hi(0):.3f}] mask={env.mask:04b} dl={env.delay_range()} E={fmt(E)} L={fmt(L)} ecut={env.ecut} lcut={env.lcut} ent={[(e.seq, e.lo//MS, e.hi//MS, round(e.p[0],2)) for e in env.entries]} trusted={pmc.trusted()} ex={ps.excess(cl.x):.3f}")
frame = (lambda r: 1000/60) if fr == '60' else (lambda r: r.uniform(5, 25))
D.run(ev, lambda i, r: 50, 5000 + Gp, seed=seed, frame=frame, stamp=st, on_tick=on_tick)
