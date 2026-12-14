# Answers held and sent together after every n-th input (a client that holds its latency answers up to (n-1) ticks). Boar only sees the answer tick.
# The order of answers and inputs on the stream must stay: an answer held past input j' comes after input j'. Boar ticks k use moves answered before k.
import grid as G, drive as D, math, os
for n in (1, 2, 3):
    for P, sp in ((50, G.WALK), (50, G.SPRINT), (100, G.WALK)):
        for g in (True, False):
            B = 0; W = 0
            for dn, dl in G.FIXED + G.JIT:
                for seed in range(1, 4):
                    out = D.run(G.steady(P, sp, g), dl, 6000, seed=seed, answer=lambda j: math.ceil(j / n) * n if j >= 0 else j)
                    w, b = D.measure(out); B = max(B, b); W = max(W, w[0])
            print(f"answers every {n} inputs, P{P} {'walk' if sp == G.WALK else 'sprint'} ground={g}: backtrack {B:.3f} outside {W:.3f}", flush=True)
