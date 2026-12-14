# The honest client: tickNextPosition 0x1047ff9f0 as read from Ghidra this round, with valid-start flags and motion entries
# (HistoryCache::addHistory 0x1047fef70 / 0x1047fe1b8 / 0x1047ff1cc; period only on moves, only with 2+ items, _updateRuntimeData 0x104bad5bc).
import struct
MS = 1_000_000
def f32(x): return struct.unpack('f', struct.pack('f', x))[0]

class E:
    __slots__ = ('seq', 'stamp', 'p', 'g', 'valid', 'move')

def ge(e, ref): return ref.seq <= e.seq if e.stamp == ref.stamp else ref.stamp <= e.stamp

class Client:
    def __init__(s, spawn, created_ns):
        s.d = []; s.seq = 0; s.cl = s.cu = None; s.cut = 0
        s.last_move = created_ns          # runtime data +0x10 = steady_clock::now() in the constructor 0x1047ff6ac
        s.old = s.tgt = 0; s.cnt = 3
        s.x = list(spawn); s.t = list(spawn); s.steps = 0; s.any_move = False
        s.picks = 0; s.alpha = None; s.why = None; s.last_sent = None
    SENTPER = False
    def add(s, arrival, p, g, move=True, sent=None):
        st = arrival if not s.d else max(arrival, s.d[-1].stamp)
        e = E(); e.seq = s.seq; s.seq += 1; e.stamp = st; e.p = list(p) if move else list(s.lastp); e.g = g; e.move = move
        e.valid = move or s.any_move
        if move: s.any_move = True; s.lastp = list(p)
        s.d.append(e)
        if move and s.SENTPER and sent is not None:
            if s.last_sent is not None:
                per = (sent - s.last_sent) // MS
                if per != s.tgt: s.old, s.tgt, s.cnt = s.tgt, per, 0
            s.last_sent = sent
        elif move and len(s.d) >= 2:
            per = (st - s.last_move) // MS
            if per != s.tgt: s.old, s.tgt, s.cnt = s.tgt, per, 0
            s.last_move = st
    def step(s):
        if s.steps > 0:
            w = 1.0 / s.steps
            s.x = list(s.t) if s.steps == 1 else [s.x[i] + (s.t[i] - s.x[i]) * w for i in range(3)]
            s.steps -= 1
    def tick(s, now):
        s.step(); s.why = None
        s.cnt = min(s.cnt + 1, 3)
        per = s.old + int(f32(s.cnt / 3.0) * (s.tgt - s.old)) if s.cnt < 3 else s.tgt
        fac = 0 if per == 0 else min(8.0, per / 50.0)
        delay = max(100, int(fac * 100))
        lk = now - delay * MS
        if s.cl is not None: lk = max(lk, s.cl.stamp)
        lower = None
        for e in s.d:
            if not e.valid: continue
            if lk < e.stamp: break
            lower = e
        why = 'lookup'
        if lower is None:
            if s.cl is not None and s.cl.stamp < lk: lower = s.cl; why = 'cached'
            elif len(s.d) == 2 and s.d[0].valid: lower = s.d[0]; why = 'two'
        if lower is not None:
            upper = None
            for e in s.d:
                if (e.stamp == lower.stamp and lower.seq < e.seq) or (e.stamp != lower.stamp and lower.stamp <= e.stamp):
                    upper = e
                    if lk <= e.stamp: break
            if upper is None:
                why = 'pastlast'
                if s.cu is not None and s.d:
                    for i, e in enumerate(s.d):
                        if ge(e, s.cu) or e.valid:
                            lower = e
                            if i + 1 < len(s.d): upper = s.d[i + 1]
                            break
                if upper is None and s.d:
                    for i, e in enumerate(s.d):
                        if ge(e, lower):
                            if i + 1 < len(s.d): upper = s.d[i + 1]
                            break
                if upper is None and s.cl is None and s.cu is None and len(s.d) > 1 and s.d[0].valid:
                    lower, upper = s.d[0], s.d[1]
            if upper is not None:
                if upper.g: a = 1.0
                else:
                    dn = upper.stamp - lower.stamp; d = int(dn / MS); n = int((lk - lower.stamp) / MS)
                    a = n / d if abs(dn) > 999999 and n <= d else 1.0
                s.t = [lower.p[i] + (upper.p[i] - lower.p[i]) * a for i in range(3)]
                s.steps = 3; s.picks += 1; s.alpha = a; s.why = why
                s.cut = lower.seq + (1 if a + 1.1920929e-7 >= 1 else 0)
                s.cl, s.cu = lower, upper
        if s.cl is not None:
            s.d = [e for e in s.d if e.seq >= s.cut]
