import sys, os, grid as G, drive as D
MS = D.MS
scen, lo, hi, dl, fr, st, seed = sys.argv[1], int(sys.argv[2]), int(sys.argv[3]), sys.argv[4], sys.argv[5], sys.argv[6], int(sys.argv[7])
ev = eval(scen, {'G': G})
delay = dict(G.FIXED + G.JIT + G.BIG)[dl]
def on_tick(k, f, cl, pmc):
    if lo <= k <= hi:
        env = pmc.env; ps = env.shown
        E, L = env.last_E, env.last_L
        fmt = lambda pk: None if pk is None else f"[{pk.lower.seq}-{pk.upper.seq} a={pk.alpha:.2f} k={int(pk.keeps)} pt={pk.point[0]:.3f} also={None if pk.also is None else [round(a[0],3) for a in pk.also]}]"
        print(f"k={k} f={f:.1f} CL x={cl.x[0]:.3f} t={cl.t[0]:.3f} st={cl.steps} why={cl.why} a={cl.alpha} cl={cl.cl.seq if cl.cl else None} dq={[(e.seq, round(e.stamp/MS), round(e.p[0],2)) for e in cl.d]} per={cl.old},{cl.tgt},{cl.cnt}")
        print(f"     BOAR shown=[{ps.lo(0):.3f},{ps.hi(0):.3f}] tgt=[{env.target.lo(0):.3f},{env.target.hi(0):.3f}] mask={env.mask:04b} dl={env.delay_range()} E={fmt(E)} L={fmt(L)} cut={env.ecut},{env.lcut} ent={[(e.seq, e.lo//MS, e.hi//MS, round(e.p[0],2)) for e in env.entries]} tr={pmc.trusted()} ex={ps.excess(cl.x):.3f}")
frame = (lambda r: 1000/60) if fr == '60' else (lambda r: r.uniform(5, 25))
D.run(ev, delay, 7000, seed=seed, frame=frame, stamp=st, on_tick=on_tick)
