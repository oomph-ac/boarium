# How often PredictedMovementComponent's batch rule (moves answered after one input but sent > 150 ms apart) trips for an honest client:
# moves sent every 50 ms (+-2 ms server jitter), downlink ordered with U(0, J) jitter as in B's harness, handled in the next frame
# (frames of F ms), answered at once; the answer comes after the last input sent before it. Each trip distrusts HISTORY_TICKS = 20 ticks.
import random
def run(J, F=16.7, seconds=600, seed=2, stall=None):
    rnd = random.Random(seed)
    n = seconds * 20
    last_a = -1e9
    trips = 0
    batch_tick = None; first_sent = None
    untrusted_until = -1; untrusted = 0
    ticks_seen = set()
    for m in range(n):
        sent = 50.0 * m + rnd.uniform(-2, 2)
        a = max(last_a, sent + rnd.random() * J)
        if stall and m % stall[0] == 0 and m:
            a = max(a, sent + stall[1])
        last_a = a
        h = (a // F + 1) * F  # next frame
        j = int(h // 50)       # input sent at the tick before this frame's answers
        if j != batch_tick:
            batch_tick, first_sent = j, sent
        elif sent - first_sent > 150:
            trips += 1
            untrusted_until = max(untrusted_until, j + 20)
    # fraction of ticks covered
    return trips
for J in (0, 60, 100, 150, 200, 300):
    print(f"downlink jitter U(0,{J}) ms: {run(J)} batch trips in 600 s")
for F in (50, 100, 150, 167, 200):
    print(f"no jitter, frames of {F} ms: {run(0, F=F)} batch trips in 600 s")
print(f"jitter 20 + a 300 ms downlink stall every 10 s: {run(20, stall=(200, 300))} trips")
