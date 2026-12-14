# A hovering mob (not on ground) that drifts 0.01 blocks a tick, sent every P ms, pauses G ms, then is teleported 10 blocks along +x.
# How far behind the box around the moves of the last 2 s (widened by 0.1) each client shows it, after the teleport.
import realclient as rc
MS = rc.MS
def run(P, G, phase, jump=10.0, drift=0.01):
    sends = list(range(0, 3001, P)); O_t = sends[-1]; T_t = O_t + G
    pos = {t: (drift * t / 50, 70.0, 0.0) for t in sends}; pos[T_t] = (drift * O_t / 50 + jump, 70.0, 0.0)
    order = sends + [T_t]
    A, B = rc.Test(pos[0]), rc.Real(pos[0]); n = 0; worst = [0.0, 0.0]
    for t in range(phase, T_t + 1500, 50):
        while n < len(order) and order[n] < t:
            A.add(order[n] * MS, pos[order[n]], False); B.add(order[n] * MS, pos[order[n]], False); n += 1
        A.tick(t * MS); B.tick(t * MS)
        if t > T_t:
            lo = min(pos[s][0] for s in order[:n] if s >= t - 2000 or s >= O_t - 2 * P) - 0.1
            worst[0] = max(worst[0], lo - A.x[0]); worst[1] = max(worst[1], lo - B.x[0])
    return worst
cases = 0; out = 0; worst = (0, None)
for P in (50, 100, 150, 200, 250, 300, 400):
    for G in range(100, 1600, 50):
        for phase in range(1, 50, 7):
            a, b = run(P, G, phase); cases += 1
            out += b > 0
            if b > worst[0]: worst = (b, (P, G, phase), a)
print(f"real client behind the recent-moves box in {out}/{cases} cases; worst {worst[0]:.2f} blocks at (P, G, phase) {worst[1]}; test client there {worst[2]:.2f}")
for P in (100, 200, 300, 400):
    print(f"P={P}: " + " ".join(f"G{G}:{max(run(P, G, ph)[1] for ph in range(1, 50, 7)):.2f}" for G in (300, 400, 500, 600, 700, 800, 1000, 1200)))
