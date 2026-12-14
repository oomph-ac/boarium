# Two ports of PredictedMovementComponent::tickNextPosition (1047ff9f0):
#   Test: boarium's ClientPredictedMovement (the test client, as written).
#   Real: the decomp as read this round, with
#     (a) the two-entry fallback (1047fff08) also when a cached lower exists but its stamp is not before the lookup (1047ffd48..1047ffda8),
#     (b) no upper found: re-pick through the cached upper (1047ffed0.., 1048001a4), which keeps this+0x10 at the pair's lower, not the last entry.
import math, struct
MS = 1_000_000
def f32(x): return struct.unpack('f', struct.pack('f', x))[0]

class E:
    __slots__ = ('seq', 'stamp', 'p', 'g', 'valid')
    def __init__(s, seq, stamp, p, g): s.seq, s.stamp, s.p, s.g, s.valid = seq, stamp, p, g, True

def ge(e, ref):  # e at or after ref, by (stamp, seq) as the client compares
    return ref.seq <= e.seq if e.stamp == ref.stamp else ref.stamp <= e.stamp

class Base:
    def __init__(s, spawn):
        s.d = []; s.seq = 0; s.cl = None; s.cu = None; s.cut = -1
        s.last = None; s.old = s.tgt = 0; s.cnt = 3
        s.x = list(spawn); s.t = list(spawn); s.steps = 0; s.picks = 0
    def add(s, ns, p, g):
        st = ns if not s.d else max(ns, s.d[-1].stamp)
        s.d.append(E(s.seq, st, p, g)); s.seq += 1
        if s.last is not None:
            per = (st - s.last) // MS
            if per != s.tgt: s.old, s.tgt, s.cnt = s.tgt, per, 0
        s.last = st
    def step(s):
        if s.steps > 0:
            w = 1.0 / s.steps
            s.x = list(s.t) if s.steps == 1 else [s.x[i] + (s.t[i] - s.x[i]) * w for i in range(3)]
            s.steps -= 1
    def lookup(s, now):
        s.cnt = min(s.cnt + 1, 3)
        per = s.old + int(f32(s.cnt / 3.0) * (s.tgt - s.old)) if s.cnt < 3 else s.tgt
        fac = 0 if per == 0 else min(8.0, per / 50.0)
        delay = max(100, int(fac * 100))
        lk = now - delay * MS
        if s.cl is not None: lk = max(lk, s.cl.stamp)
        return lk
    def apply(s, lower, upper, lk):
        if upper.g:
            a = 1.0
        else:
            dn = upper.stamp - lower.stamp; d = int(dn / MS); n = int((lk - lower.stamp) / MS)
            a = n / d if dn > 999999 and n <= d else 1.0
        s.t = [lower.p[i] + (upper.p[i] - lower.p[i]) * a for i in range(3)]
        s.steps = 3; s.picks += 1
        s.cut = lower.seq + (1 if a + 1.1920929e-7 >= 1 else 0)
        s.cl, s.cu = lower, upper
        s.alpha = a

class Test(Base):
    def tick(s, now):
        s.step(); lk = s.lookup(now)
        lower = None
        for e in s.d:
            if e.stamp <= lk: lower = e
        if lower is None and s.cl is not None and s.cl.stamp < lk: lower = s.cl
        if lower is None and s.cl is None and len(s.d) == 2: lower = s.d[0]
        if lower is None: return
        upper = None
        for e in s.d:
            if e.seq <= lower.seq: continue
            upper = e
            if e.stamp >= lk: break
        if upper is None:
            if lower is s.cl: return
            upper = lower
        s.apply(lower, upper, lk)
        s.d = [e for e in s.d if e.seq >= s.cut]

class Real(Base):
    def tick(s, now):
        s.step(); lk = s.lookup(now)
        lower = None
        for e in s.d:
            if not e.valid: continue
            if lk < e.stamp: break
            lower = e
        if lower is None:
            if s.cl is not None and s.cl.stamp < lk: lower = s.cl
            elif len(s.d) == 2 and s.d[0].valid: lower = s.d[0]
        if lower is not None:
            upper = None
            for e in s.d:
                if (e.stamp == lower.stamp and lower.seq < e.seq) or (e.stamp != lower.stamp and lower.stamp <= e.stamp):
                    upper = e
                    if lk <= e.stamp: break
            if upper is None and s.cu is not None and s.d:
                found = None
                for i, e in enumerate(s.d):
                    if ge(e, s.cu) or e.valid: found = i; break
                if found is not None:
                    lower = s.d[found]
                    if found + 1 < len(s.d): upper = s.d[found + 1]
            if upper is None and s.d:
                for i, e in enumerate(s.d):
                    if ge(e, lower):
                        if i + 1 < len(s.d): upper = s.d[i + 1]
                        break
            if upper is None and s.cl is None and s.cu is None and len(s.d) > 1 and s.d[0].valid:
                lower, upper = s.d[0], s.d[1]   # 1048007a8: before any pick
            if upper is not None:
                s.apply(lower, upper, lk)
        if s.cl is not None:
            s.d = [e for e in s.d if e.seq >= s.cut]

def run(sends_ms, path, ground, until_ms, tick0=10):
    a, b = Test(path(0)), Real(path(0))
    out = []; nxt = 0
    for t in range(tick0, until_ms + 1, 50):
        while nxt < len(sends_ms) and sends_ms[nxt] < t:
            p = path(sends_ms[nxt]); g = ground(sends_ms[nxt])
            a.add(sends_ms[nxt] * MS, p, g); b.add(sends_ms[nxt] * MS, p, g); nxt += 1
        a.tick(t * MS); b.tick(t * MS)
        out.append((t, a.x[:], b.x[:]))
    return out

def report(name, out, frm=0):
    worst = max(((math.dist(x, y), t, x, y) for t, x, y in out if t >= frm), key=lambda r: r[0])
    print(f"{name:60s} worst |real - test| {worst[0]:.3f} at {worst[1]} ms  test {worst[2][0]:.3f} real {worst[3][0]:.3f}")
    return worst

if __name__ == '__main__':
    every = lambda a, b, st=50: list(range(a, b + 1, st))
    # FollowerEnvelopeTest cases
    lin = lambda t: (0.02 * min(t, 1000), 64.0, 0.0)
    report("settlesOnTheLastEntry (air)", run(every(0, 1000), lin, lambda t: False, 1600))
    report("settlesOnTheLastEntryOnTheGround", run(every(0, 1000), lin, lambda t: True, 1600))
    lin2 = lambda t: (0.02 * min(t, 2200), 64.0, 0.0)
    report("keepsItsTargetOnTheGround...AfterAGap", run(every(0, 1000) + [1300, 1600, 1900, 2200], lin2, lambda t: True, 2800))
    # A mob that walks, stops, walks again (stroll). Moves P ms apart, pause G ms.
    for ground in (False, True):
        for P in (50, 100, 200):
            for G in (150, 250, 350, 450, 550, 650, 750, 900):
                stop = 1000
                sends = every(0, stop, P) + every(stop + G, stop + G + 1500, P)
                sp = 0.215 / 50 * 1.0  # blocks per ms (walk)
                def path(t, stop=stop, G=G):
                    return (sp * (t if t <= stop else stop + (t - stop - G) if t >= stop + G else stop), 64.0, 0.0)
                w = report(f"stroll ground={ground} P={P} G={G}", run(sends, path, lambda t, g=ground: g, stop + G + 1500))
