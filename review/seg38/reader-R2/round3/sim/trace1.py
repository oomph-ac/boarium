import realclient as rc
every = lambda a, b, st=50: list(range(a, b + 1, st))
lin = lambda t: (0.02 * min(t, 1000), 64.0, 0.0)
a, b = rc.Test(lin(0)), rc.Real(lin(0))
sends = every(0, 1000); nxt = 0
for t in range(10, 1400, 50):
    while nxt < len(sends) and sends[nxt] < t:
        p = lin(sends[nxt]); a.add(sends[nxt]*rc.MS, p, True); b.add(sends[nxt]*rc.MS, p, True); nxt += 1
    pa, pb = a.picks, b.picks
    a.tick(t*rc.MS); b.tick(t*rc.MS)
    if t > 900:
        f = lambda c, p0: f"x={c.x[0]:.3f} tgt={c.t[0]:.2f} steps={c.steps} pick={'Y' if c.picks>p0 else '-'} cl={c.cl.stamp//rc.MS if c.cl else None} deque={[e.stamp//rc.MS for e in c.d]}"
        print(t, "TEST", f(a, pa)); print(t, "REAL", f(b, pb))
