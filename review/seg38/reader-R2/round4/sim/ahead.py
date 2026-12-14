# A mob walks (moves P ms apart) and stops for good. How far the trusted set reaches past the furthest place the server ever sent (ahead), and
# behind the place where it stands, while it stands still. Base accepts only its last two places.
import sys, grid as G, drive as D
def case(P, sp, g, dl, seed):
    stop = 1500
    sends = list(range(0, stop + 1, P))
    ev = D.moves(sends, lambda t: (sp * min(t, stop), 64.0, 0.0), lambda t: g)
    last_x = sp * sends[-1]
    out = D.run(ev, dl, 6000, seed=seed)
    worst_ahead = 0; hold = 0; worst_behind = 0
    for k, f, x, ps, tr, why, a in out:
        if f > sends[-1] + 1500 and tr:
            worst_ahead = max(worst_ahead, ps.hi(0) - last_x); worst_behind = max(worst_behind, last_x - ps.lo(0)); hold += ps.hi(0) - last_x > 0.05
    return worst_ahead, worst_behind, hold
for P in (50, 100, 200, 300, 400):
    for sp, sn in ((G.WALK, 'walk'), (G.SPRINT, 'sprint')):
        for g in (True, False):
            r = [case(P, sp, g, dl, s) for dn, dl in G.FIXED + G.JIT for s in (1, 2, 3)]
            print(f"P{P} {sn:6s} ground={g!s:5s}: one move {sp * P:.2f}; set past the last place, after 1.5 s standing: up to {max(x[0] for x in r):.3f} ahead, {max(x[1] for x in r):.3f} behind; ticks ahead>0.05 (max per run) {max(x[2] for x in r)}", flush=True)
