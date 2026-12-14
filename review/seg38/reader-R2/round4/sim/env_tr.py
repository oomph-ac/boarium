import sys, grid as G, drive as D, client as C
MS, T, CAP = D.MS, D.T, D.CAP
ev = eval(sys.argv[1], {'G': G}); dl = dict(G.FIXED + G.JIT)[sys.argv[2]]; mode = sys.argv[3]; lo, hi = int(sys.argv[4]), int(sys.argv[5])
snap = {}
def on_tick(k, f, cl, pmc):
    if lo <= k <= hi: snap[k] = (pmc.env.shown.lo(0), pmc.env.shown.hi(0), cl.x[0])
D.run(ev, dl, 6000, seed=1, on_tick=on_tick); stream = D.run.stream
cl = None; last = -(1 << 62)
for e in stream:
    if e[0] == 'tick':
        if cl:
            cl.tick(e[1] * T)
            if lo <= e[1] <= hi:
                print(e[1], f"sampled x={cl.x[0]:.3f} t={cl.t[0]:.3f} why={cl.why} a={cl.alpha} cl={cl.cl.seq if cl.cl else None} dq={[(x.seq, x.stamp//MS, round(x.p[0],2)) for x in cl.d]}  boar=[{snap[e[1]][0]:.3f},{snap[e[1]][1]:.3f}] real={snap[e[1]][2]:.3f}")
        continue
    kind, sent, j, p, g = e
    s = j * T - CAP if mode == 'early' else (j + 1) * T + CAP
    s = max(s, last); last = s
    if kind == 'add': cl = C.Client(p, s); cl.SENTPER = True; cl.add(s, p, g, True, sent=sent); cl.add(s, None, False, False)
    elif kind == 'move': cl.add(s, p, g, True, sent=sent)
    else: cl.add(s, None, g, False)
