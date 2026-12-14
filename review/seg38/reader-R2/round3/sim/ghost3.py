# A flying mob that hovers (moves sent every P ms, still), pauses G ms with no moves, then flies off at v blocks a tick (moves every P ms again).
# How far behind the box around its moves of the last 2 s and the entries before the pause (widened by 0.1) each client shows it.
import realclient as rc
MS = rc.MS
def run(P, G, phase, v):
    hover = list(range(0, 3001, P)); O_t = hover[-1]; T0 = O_t + G
    fly = list(range(T0, T0 + 1500, P))
    pos = {t: (0.0, 70.0, 0.0) for t in hover}
    for t in fly: pos[t] = (v * (t - T0 + P) / 50, 70.0, 0.0)
    order = hover + fly
    A, B = rc.Test(pos[0]), rc.Real(pos[0]); n = 0; worst = [0.0, 0.0]
    for t in range(phase, T0 + 1500, 50):
        while n < len(order) and order[n] < t:
            A.add(order[n] * MS, pos[order[n]], False); B.add(order[n] * MS, pos[order[n]], False); n += 1
        A.tick(t * MS); B.tick(t * MS)
        lo = min(pos[s][0] for s in order[:n] if s >= t - 2000 or s >= O_t - 2 * P) - 0.1
        worst[0] = max(worst[0], lo - A.x[0]); worst[1] = max(worst[1], lo - B.x[0])
    return worst
for v in (0.2, 0.5):
    for P in (50, 100, 200):
        row = []
        cnt = tot = 0
        for G in range(100, 1000, 50):
            w = 0
            for ph in range(1, 50, 4):
                b = run(P, G, ph, v)[1]; w = max(w, b); tot += 1; cnt += b > 0
            row.append(f"{G}:{w:.2f}")
        print(f"v={v} P={P}: behind in {cnt}/{tot}; worst by pause " + " ".join(row))
