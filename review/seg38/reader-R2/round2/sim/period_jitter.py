# The client times its period from arrivals; Boar (sendPeriods) from its sends. 50 ms moves, arrival = send + jitter in [0, J).
import random, struct, importlib.util, sys
def f32(x): return struct.unpack('f', struct.pack('f', x))[0]
def smoothed(c, old, tgt): return old + int(f32(f32(c / 3.0) * f32(tgt - old))) if c < 3 else tgt
def delay_client(p):
    if p == 0: return 100
    return max(100, int(f32(min(8.0, f32(p / 50.0)) * 100)))
for J in (10, 25, 40):
    rnd = random.Random(1)
    sends = [50 * k for k in range(200)]
    arr = []
    last = -1
    for s in sends:
        a = max(last, s + rnd.random() * J); arr.append(a); last = a
    c_old = c_tgt = 0; c_cnt = 3; c_last = None; worst = 0; over = 0; n = 0
    events = sorted([(a, 'm') for a in arr] + [(10 + 50 * k, 't') for k in range(200)])
    for t, kind in events:
        if kind == 'm':
            if c_last is not None:
                p = int(t - c_last)
                if p != c_tgt: c_old, c_tgt, c_cnt = c_tgt, p, 0
            c_last = t
        else:
            c_cnt = min(c_cnt + 1, 3); cd = delay_client(smoothed(c_cnt, c_old, c_tgt)); n += 1
            worst = max(worst, cd - 100); over += cd > 100
    print(f"arrival jitter {J:2d} ms: Boar's delay is 100 ms; the client's is longer at {over}/{n} ticks, by up to {worst} ms")
