import sys, realclient as rc
P, G, ground, lo, hi = int(sys.argv[1]), int(sys.argv[2]), sys.argv[3] == '1', int(sys.argv[4]), int(sys.argv[5])
every = lambda a, b, st=50: list(range(a, b + 1, st))
stop = 1000; sp = 0.215 / 50
sends = every(0, stop, P) + every(stop + G, stop + G + 1500, P)
path = lambda t: (sp * (t if t <= stop else stop + (t - stop - G) if t >= stop + G else stop), 64.0, 0.0)
a, b = rc.Test(path(0)), rc.Real(path(0)); nxt = 0
for t in range(10, hi, 50):
    while nxt < len(sends) and sends[nxt] < t:
        p = path(sends[nxt]); a.add(sends[nxt]*rc.MS, p, ground); b.add(sends[nxt]*rc.MS, p, ground); nxt += 1
    pa, pb = a.picks, b.picks
    a.tick(t*rc.MS); b.tick(t*rc.MS)
    if t >= lo:
        f = lambda c, p0: f"x={c.x[0]:.3f} tgt={c.t[0]:.3f} st={c.steps} pick={'Y a=%.2f' % c.alpha if c.picks>p0 else '-'} cl={c.cl.stamp//rc.MS if c.cl else None} dq={[e.stamp//rc.MS for e in c.d]}"
        print(t, "T", f(a, pa)); print(t, "R", f(b, pb))
