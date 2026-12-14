# Physically consistent sampled clients for one Boar input stream: tick k runs at now_k = k*T + e_k (e_k in [0, emax] ms); a move answered after
# input j was handled after tick j and before tick j+1, stamped at arrival, at most one frame (fr ms) before tick j's frame: s in [now_j - fr, now_{j+1}).
# Modes: random, 'late' (s just before now_{j+1}), 'early' (s = now_j - fr). Periods from send gaps (Boar's assumption) unless STAMPPER.
import random, os, grid as G, drive as D, client as C
MS, T = D.MS, D.T
STAMPPER = os.environ.get('STAMPPER') == '1'
def sample(stream, n, seed, emax=16, fr=16):
    r = random.Random(seed); res = []
    for m in ['late', 'early', 'late0', 'early0'] + ['rand'] * n:
        e = {}
        def now(k):
            if k not in e: e[k] = 0 if m.endswith('0') else r.uniform(0, emax)
            return k * T + int(e[k] * MS)
        cl = None; last = -(1 << 62); pos = {}
        for ev in stream:
            if ev[0] == 'tick':
                if cl: cl.tick(now(ev[1])); pos[ev[1]] = list(cl.x)
                continue
            kind, sent, j, p, g = ev
            lo, hi = now(j) - fr * MS, now(j + 1) - MS
            s = hi if m.startswith('late') else lo if m.startswith('early') else r.randint(lo, hi)
            s = max(s, last); last = s
            if kind == 'add':
                cl = C.Client(p, s); cl.SENTPER = not STAMPPER; cl.add(s, p, g, True, sent=sent); cl.add(s, None, False, False)
            elif kind == 'move': cl.add(s, p, g, True, sent=sent)
            else: cl.add(s, None, g, False)
        res.append((m, pos))
    return res
def check(ev, dl, seed=1, n=40):
    out = D.run(ev, dl, 6000, seed=seed); stream = D.run.stream
    cls = sample(stream, n, seed)
    wo = (0, None); we = (0, None)
    for k, f, x, ps, tr, why, a in out:
        if k < 40 or not tr: continue
        xs = []
        for m, c in cls:
            if k in c:
                xs.append(c[k][0]); ex = ps.excess(c[k])
                if ex > wo[0]: wo = (ex, (k, m, round(c[k][0], 3), round(ps.lo(0), 3), round(ps.hi(0), 3)))
        extra = min(xs) - ps.lo(0)
        if extra > we[0]: we = (extra, (k, round(min(xs), 3), round(ps.lo(0), 3)))
    return wo, we
if __name__ == '__main__':
    cases = [("steady P50 walk g", G.steady(50, G.WALK, True)), ("steady P50 walk air", G.steady(50, G.WALK, False)),
             ("steady P100 walk g", G.steady(100, G.WALK, True)), ("steady P200 walk g", G.steady(200, G.WALK, True)),
             ("steady P200 walk air", G.steady(200, G.WALK, False)), ("steady P400 sprint g", G.steady(400, G.SPRINT, True)),
             ("steady P400 sprint air", G.steady(400, G.SPRINT, False)),
             ("stroll P100 G450 g", G.stroll(100, 450, G.WALK, True)), ("stroll P200 G450 air", G.stroll(200, 450, G.WALK, False)),
             ("stroll P50 G1300 air", G.stroll(50, 1300, G.WALK, False)), ("hops P100", G.hops(100, G.SPRINT)),
             ("burst P50 x2 g", G.burst(50, 2, G.WALK, True)), ("burst P100 x2 g", G.burst(100, 2, G.WALK, True)),
             ("burst P100 x3 air", G.burst(100, 3, G.WALK, False)), ("burst P100 x4 g", G.burst(100, 4, G.WALK, True))]
    for name, ev in cases:
        for dn, dl in G.FIXED + [G.JIT[1]]:
            wo, we = check(ev, dl)
            print(f"{name:24s} {dn:6s} outside {wo[0]:.3f} {wo[1] if wo[0] > 0.005 else ''} | reaches back past the furthest-back client by {we[0]:.3f}", flush=True)
