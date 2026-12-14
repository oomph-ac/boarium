# How often BoarPlayer's clock-slip rule (INPUT_CLOCK_SLIP_NS 150 ms, SETTLE_TICKS 10) distrusts the set for an honest client.
# Uplink: ordered link, deliver = max(last, send + up + U(0, jitter)) as in reviewer B's harness (RevB38Base.link). Inputs every 50 ms.
import random, sys
def run(jitter, seconds=600, seed=1, spikes=None, drift_ppm=0, catchup=True):
    rnd = random.Random(seed)
    n = seconds * 20
    last = -1e18
    mn = float('inf')
    untrusted = 0
    slips = 0
    left = 0
    t_client = 0.0
    spike_at = {}
    if spikes:
        every, length = spikes
        for k in range(every, n, every):
            spike_at[k] = length
    stall = 0.0
    for k in range(n):
        send = k * 50.0 * (1 + drift_ppm * 1e-6) + stall
        if k in spike_at:
            stall += spike_at[k]
            send += spike_at[k]
            if catchup:
                # Bedrock runs the missed ticks right away: the stall delays these inputs, later ones are back on time
                stall -= spike_at[k]
        d = max(last, send + rnd.random() * jitter)
        last = d
        off = d - k * 50.0
        mn = min(mn, off)
        if off - mn > 150:
            slips += 1
            mn = off
            left = max(left, 10)
        if left > 0:
            untrusted += 1
            left -= 1
    return slips, untrusted / n
for j in (0, 60, 100, 150, 160, 200, 300):
    s, f = run(j)
    print(f"uplink jitter U(0,{j}) ms: {s} slips in 600 s, {100*f:.1f}% of ticks untrusted by the slip rule")
for every, length in ((200, 300), (200, 1000), (600, 200)):
    s, f = run(20, spikes=(every, length))
    print(f"jitter 20 ms + a {length} ms stall every {every/20:.0f} s (client catches up): {s} slips, {100*f:.1f}% untrusted")
for ppm in (-1000, 1000, 10000, 50000):
    s, f = run(20, drift_ppm=ppm)
    print(f"client tick clock {ppm:+} ppm vs proxy: {s} slips in 600 s, {100*f:.1f}% untrusted")
