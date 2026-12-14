import sys, math, random
import drive5 as D, fe5 as FE_
import os
FE_.FIX_WALK = os.environ.get('FIX_WALK') == '1'
FE_.WALK_FWD = os.environ.get('WALK_FWD') == '1'
FE_.WALK_KEEP = os.environ.get('WALK_KEEP') == '1'
FE_.SIDE = os.environ.get('SIDE') == '1'
FE_.DROP_KEEP = os.environ.get('DROP_KEEP') == '1'
FE_.TWO_ADV = os.environ.get('TWO_ADV') == '1'
FE_.TWO_ANY = os.environ.get('TWO_ANY') == '1'
FE_.PAIR_AHEAD = os.environ.get('PAIR_AHEAD') == '1'
FE_.FIX_LASTFROM = os.environ.get('FIX_LASTFROM') == '1'
FE_.KEEP_MODE = os.environ.get('KEEP_MODE', 'tip')
import client as CC
CC.Client.SENTPER = os.environ.get('SENTPER') == '1'
WALK, SPRINT = 0.215 / 50, 0.28 / 50   # blocks per ms

def steady(P, sp, ground, secs=6):
    sends = list(range(0, secs * 1000, P))
    return D.moves(sends, lambda t: (sp * t, 64.0, 0.0), lambda t: ground)

def stroll(P, G, sp, ground, stop=1500):
    sends = list(range(0, stop + 1, P)) + list(range(stop + G, stop + G + 2000, P))
    def path(t): return (sp * (t if t <= stop else stop + (t - stop - G) if t >= stop + G else stop), 64.0, 0.0)
    return D.moves(sends, path, lambda t: ground)

def burst(P, n, sp, ground, secs=6):
    # n moves sent together every n*P ms (a server that flushes late)
    sends = []
    for b in range(0, secs * 1000, n * P):
        sends += [b + 0.001 * i for i in range(n)]
    pos = lambda t: (sp * (math.floor(t / (n * P)) * n * P + round((t % 1) * 1000) * P), 64.0, 0.0)
    return D.moves(sends, pos, lambda t: ground)

def jump_path(P, sp):
    # walks and hops: off the ground for 10 ticks of every 30
    def path(t):
        s = t / 50; ph = s % 30
        y = 64 + (max(0.0, 1.25 * math.sin(math.pi * ph / 10)) if ph < 10 else 0.0)
        return (sp * t, y, 0.0)
    return path

def hops(P, sp, secs=6):
    path = jump_path(P, sp)
    sends = list(range(0, secs * 1000, P))
    return D.moves(sends, path, lambda t: path(t)[1] <= 64.0)

def run_case(name, ev, until, delays, seeds=range(1, 4), frames=('60',), stamps=('arrival',)):
    W = (0.0, None); B = 0.0
    for dname, dl in delays:
        for fr in frames:
            frame = (lambda r: 1000 / 60) if fr == '60' else (lambda r: r.uniform(5, 25))
            for st in stamps:
                for seed in seeds:
                    out = D.run(ev, dl, until, seed=seed, frame=frame, stamp=st)
                    w, b = D.measure(out)
                    if w[0] > W[0]: W = (w[0], (dname, fr, st, seed) + (w[1],))
                    B = max(B, b)
    print(f"{name:45s} outside {W[0]:.4f} {W[1] if W[0] > 1e-3 else ''}  backtrack {B:.3f}", flush=True)
    return W, B

FIXED = [('rtt100', lambda i, r: 50)]
JIT = [('j30', lambda i, r: 50 + r.randint(0, 30)), ('j60', lambda i, r: 50 + r.randint(0, 60))]
BIG = [('j100', lambda i, r: 50 + r.randint(0, 100)), ('j200', lambda i, r: 50 + r.randint(0, 200))]

if __name__ == '__main__':
    which = sys.argv[1] if len(sys.argv) > 1 else 'fixed'
    delays = {'fixed': FIXED, 'jit': JIT, 'big': BIG}[which]
    frames = ('60', 'var')
    stamps = ('arrival', 'frame')
    for P in (50, 100, 150, 200, 250, 300, 400):
        for sp, sn in ((WALK, 'walk'), (SPRINT, 'sprint')):
            for g in (True, False):
                run_case(f"steady P{P} {sn} ground={g}", steady(P, sp, g), 6000, delays, frames=frames, stamps=stamps)
    for P in (50, 100, 200):
        for G in (150, 250, 350, 450, 550, 650, 750, 900, 1300):
            for g in (True, False):
                run_case(f"stroll P{P} G{G} ground={g}", stroll(P, G, WALK, g), 5000 + G, delays, frames=frames, stamps=stamps)
    for P in (50, 100):
        for n in (2, 3, 4):
            for g in (True, False):
                run_case(f"burst P{P} x{n} ground={g}", burst(P, n, WALK, g), 6000, delays, frames=frames, stamps=stamps)
    for P in (50, 100, 200):
        run_case(f"hops P{P}", hops(P, SPRINT), 6000, delays, frames=frames, stamps=stamps)
