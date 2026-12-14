# Fuzz FollowerEnvelope.delays() (sendPeriods: exact periods) against the client's smoother (_updateRuntimeData: a new value restarts a 3-step
# blend from the old target; tickNextPosition: counter++ then blend). The client may see each period up to `lag` ticks earlier than Boar adds it.
import random, struct, fe5 as F
def f32(x): return struct.unpack('f', struct.pack('f', x))[0]
def cdelay(old, tgt, cnt):
    per = old + int(f32(cnt / 3.0) * (tgt - old)) if cnt < 3 else tgt
    return F.delay_ms(per)
r = random.Random(5); bad = 0; n = 0; ex = []
for trial in range(40000):
    fe = F.FE(0, [0, 0, 0])
    steps = []
    for _ in range(r.randint(3, 40)):
        if r.random() < 0.55: steps.append(('p', r.choice([0, 50, 50, 100, 200, 400, r.randint(0, 600)])))
        else: steps.append(('t',))
    early = r.random() < 0.5   # client gets each period one tick before Boar's tick count says
    # client
    old = tgt = 0; cnt = 3; first = True
    pend = []
    for i, s in enumerate(steps):
        if s[0] == 'p':
            fe.set_period(s[1], s[1])
            if s[1] != tgt: old, tgt, cnt = tgt, s[1], 0
        else:
            fe.ticks += 1
            cnt = min(cnt + 1, 3)
            d = cdelay(old, tgt, cnt)
            # Boar's delays at the next selectTarget: ticks already incremented there
            ds = fe.delays()
            n += 1
            if not any(lo <= d <= hi for lo, hi in ds):
                bad += 1
                if len(ex) < 5: ex.append((steps[:i + 1], d, ds, fe.periods, fe.ticks))
print(n, "checks, client delay outside every range:", bad)
for e in ex: print(e)
