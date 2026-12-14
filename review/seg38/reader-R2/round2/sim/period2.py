# Round-1 period case against seg38's FollowerEnvelope.delayRange (sendPeriods, PredictedMovementComponent). RTT ~0: arrival = send.
import struct
def f32(x): return struct.unpack('f', struct.pack('f', x))[0]
def smoothed(c, old, tgt):            # FollowerHistory.smoothed and the client: old + trunc(c/3 * (tgt-old))
    return old + int(f32(f32(c / 3.0) * f32(tgt - old))) if c < 3 else tgt
def delay_client(p):
    if p == 0: return 100
    fac = min(8.0, f32(p / 50.0)); return max(100, int(f32(fac * 100)))
def delay_boar(p): return max(100, min(800, 2 * p))
def run(moves, ticks):
    c_old = c_tgt = 0; c_cnt = 3; c_last = None
    periods = []; boar_ticks = 0; last_sent = moves[0]
    events = sorted([(t, 'm') for t in moves] + [(t, 't') for t in ticks])
    bad = 0
    for t, kind in events:
        if kind == 'm':
            # client: the first move after the reset has no period (the component starts at the spawn's AddActor)
            if c_last is not None:
                p = t - c_last
                if p != c_tgt: c_old, c_tgt, c_cnt = c_tgt, p, 0
            c_last = t
            # Boar: setPeriod on every move, the gap from the last send (0 for the spawn move)
            periods.append((t - last_sent, boar_ticks)); last_sent = t
            while len(periods) > 2 and boar_ticks - periods[1][1] >= 3: periods.pop(0)
        else:
            c_cnt = min(c_cnt + 1, 3); cd = delay_client(smoothed(c_cnt, c_old, c_tgt))
            boar_ticks += 1
            lo, hi = 10**9, -10**9; meet = None
            for i in range(len(periods) - 1, -1, -1):
                p, tk = periods[i]
                if meet is not None and p != meet: break
                meet = p
                old = periods[i - 1][0] if i > 0 else 0
                since = min(boar_ticks - tk, 3)
                for c in range(since, 4):
                    lo = min(lo, delay_boar(smoothed(c, old, p))); hi = max(hi, delay_boar(smoothed(c, old, p)))
                if since == 3: break
            ok = lo <= cd <= hi
            bad += not ok
            print(f"tick {t:5d}: client {cd:4d} ms   Boar [{lo:4d}, {hi:4d}]{'' if ok else '   <-- outside'}")
    return bad
print("round-1 case: moves 400 ms apart, then 50 ms apart")
b = run([0, 400, 800, 850, 900, 950, 1000], [10 + 50 * k for k in range(22)])
print("outside:", b)
print("\nslow, fast, slow again")
b = run([0, 400, 800, 850, 900, 950, 1000, 1400, 1800, 1850, 1900], [10 + 50 * k for k in range(42)])
print("outside:", b)
