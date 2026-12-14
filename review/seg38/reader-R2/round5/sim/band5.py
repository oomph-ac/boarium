# The band: Boar's trusted set against a family of honest clients it cannot tell apart (decomp client.py, period from sends),
# each tick k at k*T + d_k (d_k in [0, 16] ms), a move answered after input j stamped in [now(j) - 16, now(j+1) - 1] ms (the test's family).
import sys, os, random, math
import grid5 as G, client as C
if os.environ.get('R4') == '1':
    import drive4 as D
else:
    import drive5 as D
MS, T = D.MS, D.T
NCL = int(os.environ.get('NCL', '120'))

def family(stream, seed, n):
    r = random.Random(seed)
    modes = [(0, 'hi'), (0, 'lo'), (16, 'hi'), (16, 'lo')] + [('ends', 'ends')] * (n // 2) + [('rand', 'rand')] * (n - n // 2)
    out = []
    for dm, sm in modes:
        dk = {}
        def now(k):
            if k not in dk:
                dk[k] = (dm if isinstance(dm, int) else (r.choice((0, 16)) if dm == 'ends' else r.uniform(0, 16)))
            return k * T + int(dk[k] * MS)
        cl = None; last = -(1 << 62); shown = {}
        for ev in stream:
            if ev[0] == 'tick':
                if cl is not None:
                    before = list(cl.t); cl.tick(now(ev[1]))
                    shown[ev[1]] = (list(cl.x), cl.why, before == cl.t and cl.why is None)
                continue
            j = ev[2]; lo = now(j) - 16 * MS; hi = now(j + 1) - MS
            st = hi if sm == 'hi' else lo if sm == 'lo' else (r.choice((lo, hi)) if sm == 'ends' else r.randint(lo, hi))
            st = max(st, last); last = st
            if ev[0] == 'add':
                cl = C.Client(ev[3], st); cl.add(st, ev[3], ev[4], True, sent=ev[1]); cl.add(st, ev[3], False, False)
            elif ev[0] == 'move':
                cl.add(st, ev[3], ev[4], True, sent=ev[1])
            else:
                cl.add(st, None, ev[4], False)
        out.append(shown)
    return out

C.Client.SENTPER = True
if os.environ.get('FIX_WALK') == '1':
    import fe5; fe5.FIX_WALK = True
def case(name, ev, sp, delay=G.FIXED[0][1], seeds=(1, 2, 3), until=6000):
    R = dict(beyond=0.0, ahead=-9, out_n=0, out_tot=0, out_max=0.0, ticks=0, keep=0, keep_none=0, keep_none_wide=0.0, where='')
    for seed in seeds:
        keeps = {}
        def on_tick(k, f, cl, pmc):
            ev_ = [e for e in getattr(pmc.env, 'keep_events', []) if e[0] == pmc.env.ticks]
            keeps[k] = [e[2] for e in ev_]
        out = D.run(ev, delay, until, seed=seed, on_tick=on_tick)
        stream = D.run.stream
        newest = {}; nx = None
        for e in stream:
            if e[0] in ('add', 'move'): nx = e[3][0]
            if e[0] == 'tick': newest[e[1]] = nx
        fam = family(stream, seed, NCL)
        for k, f, x, ps, tr, why, a in out:
            if k < 40 or not tr: continue
            xs = [c[k][0] for c in fam if k in c]
            if not xs: continue
            R['ticks'] += 1
            minc = min(p[0] for p in xs)
            b = minc - ps.lo(0) - sp * 100
            if b > R['beyond']: R['beyond'] = b; R['where'] = f"seed {seed} k {k}"
            R['ahead'] = max(R['ahead'], ps.hi(0) - newest[k])
            for p in xs:
                R['out_tot'] += 1
                ex = ps.excess(p, 1e-3)
                if ex > 1e-3:
                    R['out_n'] += 1; R['out_max'] = max(R['out_max'], ex)
            for kept in keeps.get(k, []):
                if kept:
                    R['keep'] += 1
                    if not any(c[k][2] for c in fam if k in c):
                        R['keep_none'] += 1
                        R['keep_none_wide'] = max(R['keep_none_wide'], b + sp * 100)
    print(f"{name:34s} ticks {R['ticks']:4d}  beyond band {R['beyond']:+.3f} ({R['where']})  ahead of newest {R['ahead']:+.3f}  "
          f"outside {R['out_n']}/{R['out_tot']} ({100.0 * R['out_n'] / max(1, R['out_tot']):.2f}%) max {R['out_max']:.3f}  keeps {R['keep']} no-keeper {R['keep_none']} (back {R['keep_none_wide']:.3f})", flush=True)

if __name__ == '__main__':
    which = sys.argv[1] if len(sys.argv) > 1 else 'all'
    W, S = G.WALK, G.SPRINT
    if which in ('all', 'steady'):
        for P in (50, 100, 200, 300, 400):
            for g in (True, False):
                case(f"steady P{P} ground={g}", G.steady(P, W, g), W)
    if which in ('all', 'stroll'):
        for P in (50, 100, 200):
            for Gp in (250, 450, 650, 900):
                for g in (True, False):
                    case(f"stroll P{P} G{Gp} ground={g}", G.stroll(P, Gp, W, g), W, until=5000 + Gp)
    if which in ('all', 'burst'):
        for P in (50, 100):
            for n in (2, 3, 4):
                for g in (True, False):
                    case(f"burst P{P} x{n} ground={g}", G.burst(P, n, W, g), W)
    if which in ('all', 'hops'):
        for P in (50, 100, 200):
            case(f"hops P{P}", G.hops(P, S), S)
    if which in ('all', 'stop'):
        for P in (50, 200, 400):
            for g in (True, False):
                sends = list(range(0, 1501, P))
                ev = D.moves(sends, lambda t: (W * min(t, 1500), 64.0, 0.0), lambda t, g=g: g)
                case(f"stop P{P} ground={g}", ev, W, until=5000)
