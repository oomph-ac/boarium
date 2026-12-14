# How far back the held-pair targets (also) reach: alpha at queryLoNs as Boar computes it, against alpha at the earliest stamp of the last lower entry
# (the client computes alpha with its lookup clamped up to that entry's stamp, tickNextPosition 0x1047ff9f0).
import grid as G, drive as D, fe as F
rec = []
orig = F.FE.pick
def pick(s, raw, qlo, qhi, late, prev, cutv, fstamp):
    r = orig(s, raw, qlo, qhi, late, prev, cutv, fstamp)
    if r is not None and r.also_pair is not None:
        ent = s.entries; n = len(ent)
        early = []; run = -(1 << 62)
        for e in ent: run = max(run, e.lo); early.append(run)
        held = next(i for i in range(n) if ent[i].seq >= cutv)
        st = early  # either; compare both ends
        a_boar = s.alpha(held, held + 1, st, qlo)
        a_client_min = s.alpha(held, held + 1, st, max(qlo, early[ent.index(prev)]))
        rec.append((a_boar, a_client_min, ent[held].g, ent[held + 1].g, abs(ent[held + 1].p[0] - ent[held].p[0])))
    return r
F.FE.pick = pick
for name, ev in (("stroll P200 G450 air", G.stroll(200, 450, G.WALK, False)), ("stroll P50 G1300 air", G.stroll(50, 1300, G.WALK, False)),
                 ("burst P100 x3 air", G.burst(100, 3, G.WALK, False)), ("steady P200 air", G.steady(200, G.WALK, False)),
                 ("steady P50 air", G.steady(50, G.WALK, False))):
    rec.clear()
    for dn, dl in G.FIXED + G.JIT:
        for seed in (1, 2, 3): D.run(ev, dl, 6000, seed=seed)
    air = [x for x in rec if not x[3]]
    if air:
        w = min(air, key=lambda x: x[0])
        print(f"{name:22s}: {len(air)} off-ground held-pair picks; lowest alpha at queryLoNs {w[0]:.2f} (clamped lookup gives {w[1]:.2f}); that point is {-w[0] * w[4]:.2f} blocks behind the pair's first entry (clamped: {-min(0, w[1]) * w[4]:.2f})")
    else:
        print(f"{name:22s}: no off-ground held-pair picks")
