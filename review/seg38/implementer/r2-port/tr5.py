# usage: tr5.py kind P X ground seed lo hi [frame] [stamp] [delay]
import sys, os, grid5 as G, drive5 as D
kind, P, X, ground, seed, lo, hi = sys.argv[1], int(sys.argv[2]), int(sys.argv[3]), sys.argv[4] == '1', int(sys.argv[5]), int(sys.argv[6]), int(sys.argv[7])
fr = sys.argv[8] if len(sys.argv) > 8 else '60'; st = sys.argv[9] if len(sys.argv) > 9 else 'arrival'
dl = sys.argv[10] if len(sys.argv) > 10 else 'rtt100'
ev = {'stroll': lambda: G.stroll(P, X, G.WALK, ground), 'burst': lambda: G.burst(P, X, G.WALK, ground), 'steady': lambda: G.steady(P, G.WALK, ground)}[kind]()
MS = D.MS
def on_tick(k, f, cl, pmc):
    if lo <= k <= hi:
        env = pmc.env; ps = env.shown
        E, L = getattr(env, 'last_E', None), getattr(env, 'last_L', None)
        fmt = lambda pk: None if pk is None else f"[{pk.kind} {pk.lower.seq}-{pk.upper.seq} a={pk.alpha:.2f} keeps={pk.keeps} pt={None if pk.point is None else round(pk.point[0],3)}]"
        print(f"k={k} f={f:.1f} CL x={cl.x[0]:.3f} t={cl.t[0]:.3f} steps={cl.steps} why={cl.why} a={cl.alpha} cl={cl.cl.seq if cl.cl else None} dq={[(e.seq, round(e.stamp/MS), round(e.p[0],2)) for e in cl.d]}")
        print(f"     BOAR shown=[{ps.lo(0):.3f},{ps.hi(0):.3f}] target=[{env.target.lo(0):.3f},{env.target.hi(0):.3f}] mask={env.mask:04b} delays={env.delays()} E={fmt(E)} L={fmt(L)} ent={[(e.seq, e.lo//MS, e.hi//MS, round(e.p[0],2)) for e in env.entries]} trusted={pmc.trusted()} ex={ps.excess(cl.x):.3f}")
frame = (lambda r: 1000/60) if fr == '60' else (lambda r: r.uniform(5, 25))
delay = dict(G.FIXED + G.JIT + G.BIG)[dl]
D.run(ev, delay, 7000, seed=seed, frame=frame, stamp=st, on_tick=on_tick)
