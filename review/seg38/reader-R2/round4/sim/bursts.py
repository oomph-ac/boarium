import grid as G, drive as D, sys
dls = G.FIXED + G.JIT
for P in (50, 100):
    for n in (2, 3, 4):
        for g in (True, False):
            for fr in ('60', 'var'):
                W = (0, None); B = 0
                for dn, dl in dls:
                    for st in ('arrival', 'frame'):
                        for seed in range(1, 7):
                            frame = (lambda r: 1000/60) if fr == '60' else (lambda r: r.uniform(5, 25))
                            out = D.run(G.burst(P, n, G.WALK, g), dl, 6000, seed=seed, frame=frame, stamp=st)
                            w, b = D.measure(out)
                            if w[0] > W[0]: W = (w[0], (dn, st, seed, w[1]))
                            B = max(B, b)
                print(f"burst P{P} x{n} ground={g} frames={fr}: outside {W[0]:.3f} {W[1] if W[0] > 1e-3 else ''} backtrack {B:.3f}", flush=True)
