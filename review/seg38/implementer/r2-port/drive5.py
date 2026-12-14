# Drives the decomp client (client.py) and the Boar port (fe.py) with the same server sends, downlink delays and client frames.
# Client: frames (60 fps by default), ticks inside frames at k*50 + tick0 with now = frame time, packets handled after the frame's ticks,
# stamped at arrival (or at the frame with stamp='frame'); the answer comes after the last tick run. Boar sees ticks and answers in that order.
import math, random
import fe5 as F, client as C
MS = F.MS; T = 50 * MS; CAP = 25 * MS
HISTORY_TICKS = (F.MAX_DELAY_MS * MS + CAP) // T + 1 + 3
GUARD_TICKS = 3 * HISTORY_TICKS
BATCH_SPAN = 2 * T + 2 * CAP

class Guard:
    def __init__(s): s.ticks = 0; s.behind = False
    def set(s, p, frm, ticks):
        d = [frm[i] - p[i] for i in range(3)]; L = math.sqrt(sum(v * v for v in d))
        s.p = p; s.b = [0, 0, 0] if L == 0 else [v / L for v in d]; s.ticks = ticks
    def reached(s, ps):
        return s.ticks > 0 and ps.support(s.b) - sum(s.p[i] * s.b[i] for i in range(3)) > 0.1

class PMC:
    def __init__(s, sent, p):
        s.env = F.FE(sent, p); s.latest = list(p); s.latest_sent = sent; s.moves = 0; s.untrusted = 0
        s.tp = Guard(); s.late = Guard(); s.batch_tick = None; s.batch_first = 0; s.batch_from = None
    def add_move(s, sent, j, p, g, teleport=False):
        if j != s.batch_tick:
            s.batch_tick = j; s.batch_first = sent; s.batch_from = list(s.latest)
        elif sent - s.batch_first > BATCH_SPAN:
            s.untrusted = max(s.untrusted, HISTORY_TICKS); s.late.set(p, s.batch_from, GUARD_TICKS)
        s.env.add_move(sent, j * T - CAP, (j + 1) * T + CAP, p, g)
        d2 = sum((p[i] - s.latest[i]) ** 2 for i in range(3))
        jump = 2.0 if g else max(2.0, 0.6 * ((sent - s.latest_sent) // T))
        if teleport or d2 > jump * jump:
            s.tp.set(p, s.latest, HISTORY_TICKS + 1); s.moves = 0
        s.latest = list(p); s.latest_sent = sent; s.moves += 1
    def add_motion(s, sent, j, g): s.env.add_motion(sent, j * T - CAP, (j + 1) * T + CAP, g)
    def tick(s, k):
        if s.untrusted > 0: s.untrusted -= 1
        if s.tp.ticks > 0: s.tp.ticks -= 1
        if s.late.ticks > 0: s.late.ticks -= 1
        s.env.tick(k * T, k * T)
        rel = s.late.reached(s.env.shown); was = s.late.behind; s.late.behind = rel
        if was and not rel: s.untrusted = max(s.untrusted, 10)
    def trusted(s):
        return s.moves >= 2 and not s.tp.reached(s.env.shown) and s.untrusted == 0 and not s.late.reached(s.env.shown)

def run(events, delay, until_ms, seed=0, frame=lambda r: 1000 / 60, tick0=7.0, stamp='arrival', on_tick=None, answer=lambda j: j):
    """events: list of (send_ms, kind, pos, onGround, teleport) with kind in 'add', 'move', 'motion'. delay(i, r) -> downlink ms."""
    r = random.Random(seed)
    arr = []; last = -1e9
    for i, ev in enumerate(events):
        a = max(last, ev[0] + delay(i, r)); arr.append(a); last = a
    spawn = events[0][2]
    cl = None; pmc = None
    f = r.random() * 16.0; k = 0; ki = 0; nxt_tick = tick0; last_tick = -1
    out = []; run.stream = stream = []
    while f <= until_ms:
        while nxt_tick <= f:
            last_tick = k
            if cl is not None:
                cl.tick(int(f * MS))
            if pmc is not None:
                pmc.tick(k); stream.append(('tick', k))
                out.append((k, f, list(cl.x), pmc.env.shown.copy(), pmc.trusted(), cl.why, cl.alpha))
                if on_tick: on_tick(k, f, cl, pmc)
            k += 1; nxt_tick += 50
        while ki < len(events) and arr[ki] <= f:
            ev = events[ki]; st = int((arr[ki] if stamp == 'arrival' else f) * MS)
            sent = int(ev[0] * MS); j = answer(last_tick)
            if ev[1] == 'add':
                cl = C.Client(ev[2], st); cl.add(st, ev[2], ev[3], True, sent=sent); cl.add(st, ev[2], False, False)
                pmc = PMC(sent, ev[2]); pmc.add_move(sent, j, ev[2], ev[3]); pmc.add_motion(sent, j, False)
                stream.append(('add', sent, j, ev[2], ev[3]))
            elif ev[1] == 'move':
                cl.add(st, ev[2], ev[3], True, sent=sent); pmc.add_move(sent, j, ev[2], ev[3], ev[4]); stream.append(('move', sent, j, ev[2], ev[3]))
            else:
                cl.add(st, None, ev[3], False); pmc.add_motion(sent, j, ev[3]); stream.append(('motion', sent, j, None, ev[3]))
            ki += 1
        f += frame(r)
    return out

def moves(sends, path, ground, tp=lambda t: False):
    ev = [(sends[0], 'add', path(sends[0]), False, False)]
    for t in sends[1:]: ev.append((t, 'move', path(t), ground(t), tp(t)))
    return ev

def measure(out, frm_tick=0, trusted_only=True, dirn=(1, 0, 0)):
    worst = (0.0, None); back = 0.0
    for k, f, x, ps, tr, why, a in out:
        if k < frm_tick or (trusted_only and not tr): continue
        ex = ps.excess(x)
        if ex > worst[0]: worst = (ex, (k, round(f), why, a))
        if k >= 40:
            back = max(back, sum(x[i] * dirn[i] for i in range(3)) + ps.support([-v for v in dirn]))
    return worst, back
