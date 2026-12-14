# For one recorded Boar input stream: sample clients consistent with what Boar sees (each stamp anywhere in its window, monotone; now = k*T;
# periods from the send gaps, as Boar assumes). Per tick: how far the set reaches back past the furthest-back sampled client (excess width),
# and whether any sampled client is outside the set.
import random, grid as G, drive as D, client as C, fe as F
MS, T, CAP = D.MS, D.T, D.CAP
def sample_clients(stream, n, seed):
    r = random.Random(seed)
    modes = ['early', 'late'] + ['rand'] * n
    res = []
    for m in modes:
        cl = None; last = -(1 << 62); pos = {}
        for ev in stream:
            if ev[0] == 'tick':
                if cl: cl.tick(ev[1] * T); pos[ev[1]] = cl.x[0]
                continue
            kind, sent, j, p, g = ev
            lo, hi = j * T - CAP, (j + 1) * T + CAP
            s = lo if m == 'early' else hi if m == 'late' else r.randint(lo, hi)
            s = max(s, last); last = s
            if kind == 'add':
                cl = C.Client(p, s); cl.SENTPER = True; cl.add(s, p, g, True, sent=sent); cl.add(s, None, False, False)
            elif kind == 'move': cl.add(s, p, g, True, sent=sent)
            else: cl.add(s, None, g, False)
        res.append(pos)
    return res
def check(ev, dl, seed=1, n=60, until=6000):
    out = D.run(ev, dl, until, seed=seed); stream = D.run.stream
    cls = sample_clients(stream, n, seed)
    worst_out = 0; worst_extra = (0, None)
    for k, f, x, ps, tr, why, a in out:
        if k < 40 or not tr: continue
        xs = [c[k] for c in cls if k in c]
        for v in xs: worst_out = max(worst_out, ps.excess([v, 64.0, 0.0]))
        extra = min(xs) - ps.lo(0)
        if extra > worst_extra[0]: worst_extra = (extra, k, round(min(xs), 3), round(ps.lo(0), 3), round(x[0], 3))
    return worst_out, worst_extra
if __name__ == '__main__':
    import sys
    cases = [("steady P50 walk g", G.steady(50, G.WALK, True)), ("steady P50 walk air", G.steady(50, G.WALK, False)),
             ("steady P200 walk g", G.steady(200, G.WALK, True)), ("steady P200 walk air", G.steady(200, G.WALK, False)),
             ("steady P400 sprint g", G.steady(400, G.SPRINT, True)),
             ("stroll P100 G450 g", G.stroll(100, 450, G.WALK, True)), ("stroll P200 G450 air", G.stroll(200, 450, G.WALK, False)),
             ("stroll P50 G1300 air", G.stroll(50, 1300, G.WALK, False)),
             ("burst P50 x2 g", G.burst(50, 2, G.WALK, True)), ("burst P100 x2 g", G.burst(100, 2, G.WALK, True)),
             ("burst P100 x3 air", G.burst(100, 3, G.WALK, False)), ("burst P100 x4 g", G.burst(100, 4, G.WALK, True)),
             ("burst P100 x4 air", G.burst(100, 4, G.WALK, False))]
    for name, ev in cases:
        for dn, dl in G.FIXED + [G.JIT[1]]:
            o, e = check(ev, dl)
            print(f"{name:24s} {dn:6s} sampled clients outside {o:.3f}; set reaches back past the furthest-back sampled client by {e[0]:.3f} {e[1:]}", flush=True)
