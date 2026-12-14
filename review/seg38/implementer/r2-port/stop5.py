import grid5 as G, drive5 as D
for P in (50, 100, 200, 300, 400):
    for sp, sn in ((G.WALK, 'walk'), (G.SPRINT, 'sprint')):
        for g in (True, False):
            worst = 0; ahead = -9
            for dn, dl in G.FIXED + G.JIT:
                for seed in (1, 2, 3):
                    stop = 1500; sends = list(range(0, stop + 1, P)); last = sp * sends[-1]
                    ev = D.moves(sends, lambda t: (sp * min(t, stop), 64.0, 0.0), lambda t: g)
                    out = D.run(ev, dl, 5000, seed=seed)
                    lastk = max(k for k, *_ in out if k * 50 < stop + 120)
                    conv = None
                    for k, f, x, ps, tr, why, a in out:
                        if k > lastk: ahead = max(ahead, ps.hi(0) - last)
                        if k > lastk and conv is None and ps.lo(0) >= last - 1e-4 and ps.hi(0) <= last + 1e-4: conv = k - lastk
                    worst = max(worst, conv if conv is not None else 999)
            print(f"stop P{P} {sn} ground={g}: set is the last place within {worst} ticks of the last move's tick; ahead {ahead:+.4f}")
