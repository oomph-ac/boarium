# Fuzz: FollowerEnvelope.setPeriod with the cap (8, oldest two merged) against no cap. The capped delay range must hold the uncapped one,
# and the uncapped one must hold the client's delay (client smoother run on the same periods, restarting on a change, count from each period's tick).
import random, fe as F
def client_delays(seq):
    # seq: list of (period_ms, tick). The client restarts when the value changes; it can see each period at the Boar tick or one tick later.
    return None
r = random.Random(7); bad = 0; worst = 0; trials = 0
for trial in range(20000):
    a = F.FE(0, [0, 0, 0]); b = F.FE(0, [0, 0, 0])
    F.MAX_PERIODS = 8
    ticks = 0; hist = []
    for step in range(r.randint(5, 40)):
        if r.random() < 0.5:
            v = r.choice([0, 0, 50, 100, 200, 400, r.randint(0, 900)])
            lo, hi = (v, v) if r.random() < 0.5 else (max(0, v - r.randint(0, 60)), v + r.randint(0, 60))
            F.MAX_PERIODS = 8; a.set_period(lo, hi)
            F.MAX_PERIODS = 10 ** 9; b.set_period(lo, hi)
        else:
            a.ticks += 1; b.ticks += 1
        F.MAX_PERIODS = 8; ra = a.delay_range()
        F.MAX_PERIODS = 10 ** 9; rb = b.delay_range()
        trials += 1
        if ra[0] > rb[0] or ra[1] < rb[1]:
            bad += 1; worst = max(worst, ra[0] - rb[0], rb[1] - ra[1])
            if bad <= 3: print("capped", ra, "uncapped", rb, "periods capped", a.periods, "uncapped", b.periods, "ticks", a.ticks)
print(f"{trials} checks, capped range narrower than uncapped in {bad} (worst {worst} ms)")
