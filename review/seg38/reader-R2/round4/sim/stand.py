import grid as G, drive as D
for P, sp, g in ((50, G.WALK, True), (50, G.SPRINT, False), (200, G.WALK, False), (400, G.SPRINT, False)):
    stop = 1500; sends = list(range(0, stop + 1, P)); last = sp * sends[-1]
    ev = D.moves(sends, lambda t: (sp * min(t, stop), 64.0, 0.0), lambda t: g)
    out = D.run(ev, lambda i, r: 50, 30000, seed=1)
    for k, f, x, ps, tr, why, a in out:
        if k in (60, 100, 200, 400, 590):
            print(f"P{P} sp={sp*50:.3f}/tick ground={g}: tick {k} ({(f - stop)/1000:.1f} s after the last move) client x={x[0]:.3f}  set x=[{ps.lo(0):.3f}, {ps.hi(0):.3f}]  last place {last:.3f}  trusted={tr}")
