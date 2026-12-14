import grid as G, drive as D, math
# A mob stands, is knocked back (0.6 block a tick, decaying 0.6x, off the ground for the first 6 ticks), lands and stands. Moves every 50 ms while it moves.
def path(t):
    s = max(0.0, (t - 1000) / 50.0)
    return ((1 - 0.6 ** s) / 0.4 * 0.6 if t > 1000 else 0.0, 64.0 + (0.4 * math.sin(math.pi * s / 6) if 0 < s < 6 else 0.0), 0.0)
sends = list(range(0, 1001, 50)) + list(range(1050, 1600, 50))
for g_rule in ('air while hit', 'all air'):
    ev = D.moves(sends, path, (lambda t: path(t)[1] <= 64.0) if g_rule == 'air while hit' else (lambda t: False))
    last = path(sends[-1])
    for dn, dl in G.FIXED + G.JIT:
        out = D.run(ev, dl, 8000, seed=1)
        k, f, x, ps, tr, why, a = out[-1]
        print(f"{g_rule:14s} {dn:6s}: 6 s later client x={x[0]:.3f} y={x[1]:.3f}; set x=[{ps.lo(0):.3f},{ps.hi(0):.3f}] y=[{ps.lo(1):.3f},{ps.hi(1):.3f}]; last place x={last[0]:.3f} y={last[1]:.3f}; trusted={tr}")
