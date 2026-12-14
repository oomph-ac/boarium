# A hovering (not on ground) mob: moves P ms apart along +x at 0.1 blocks a tick, a pause of G ms, then a teleport of 10 blocks along +x.
# Both client ports, ticks every 50 ms at a phase. Reports how far behind the last place before the jump (O) each client shows the mob,
# against the box around every move (old path, O and the jump's end), widened by 0.1.
import realclient as rc
MS = rc.MS
def run(P, G, phase, jump=10.0):
    sends = list(range(0, 1000 + 1, P)); O_t = sends[-1]; T_t = O_t + G
    pos = {t: (0.1 * t / 50, 70.0, 0.0) for t in sends}; pos[T_t] = (0.1 * O_t / 50 + jump, 70.0, 0.0)
    order = sends + [T_t]
    A, B = rc.Test(pos[0]), rc.Real(pos[0]); n = 0; worst = [0.0, 0.0]
    lo = min(p[0] for p in pos.values()) - 0.1
    for t in range(phase, T_t + 1500, 50):
        while n < len(order) and order[n] < t:
            A.add(order[n] * MS, pos[order[n]], False); B.add(order[n] * MS, pos[order[n]], False); n += 1
        A.tick(t * MS); B.tick(t * MS)
        if t > T_t:
            worst[0] = max(worst[0], lo - A.x[0]); worst[1] = max(worst[1], lo - B.x[0])
    return worst
hits = 0; tot = 0; big = (0, None)
for P in (50, 100, 150, 200, 250, 300):
    for G in range(100, 1600, 50):
        for phase in range(1, 50, 7):
            a, b = run(P, G, phase); tot += 1
            if b > 0: hits += 1
            if b > big[0]: big = (b, (P, G, phase, a))
print(f"{hits}/{tot} (P, G, phase) cases put the real client behind the box around all moves; worst {big[0]:.2f} blocks at P,G,phase={big[1][:3]} (test client {big[1][3]:.2f})")
for P in (100, 200, 300):
    row = []
    for G in (300, 400, 500, 600, 700, 800, 900):
        row.append(f"G{G}:{max(run(P, G, ph)[1] for ph in range(1, 50, 7)):.2f}")
    print(f"P={P}: worst behind the box " + " ".join(row))
