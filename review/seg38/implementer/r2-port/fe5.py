# Python port of Boar seg38 tip e8089ce2: FollowerEnvelope (sendPeriods = true, positions only) and PositionSet (with the path's turn-back cut).
import math
MS = 1_000_000
MAX_ENTRIES, LERP_STEPS, SMOOTH_STEPS = 64, 3, 3
MAX_DELAY_MS, BASE_DELAY_MS, MAX_PERIODS = 800, 100, 8
MAX_PIECES = 12
EPS = 1.1920929e-7
CUT_TURNBACK = True     # PositionSet.path's new axis cut
KEEP_MODE = 'tip'
FIX_LASTFROM = False
FIX_WALK = False
PAIR_AHEAD = False
WALK_FWD = False
WALK_KEEP = False
SIDE = False
DROP_KEEP = False
TWO_ADV = False
TWO_ANY = False

def ulp(x): return math.ulp(abs(x)) if x != 0 else 1.4e-45
def fslack(x, y, z): return 4 * max(math.ulp(abs(x)) * 2 ** -29 if False else ulpf(x), ulpf(y), ulpf(z))
def ulpf(x):
    # float32 ulp
    x = abs(x)
    if x == 0: return 1.4e-45
    e = math.frexp(x)[1]
    return 2.0 ** (e - 24)

class PS:
    __slots__ = ('c', 'p')
    def __init__(s, c, p=None): s.c = list(c); s.p = p if p is not None else []
    @staticmethod
    def point(x): return PS(x[:3])
    @staticmethod
    def path(pts):
        f, l = pts[0], pts[-1]
        s = PS([(f[i] + l[i]) * .5 for i in range(3)])
        mn = list(f[:3]); mx = list(f[:3]); tr = [0.0, 0.0, 0.0]
        for a, b in zip(pts, pts[1:]):
            s.add([(b[i] - a[i]) * .5 for i in range(3)])
            for ax in range(3):
                mn[ax] = min(mn[ax], b[ax]); mx[ax] = max(mx[ax], b[ax]); tr[ax] += abs(b[ax] - a[ax])
        if CUT_TURNBACK:
            sl = 4 * max(ulpf(f[0]), ulpf(f[1]), ulpf(f[2])) * len(pts)
            for ax in range(3):
                if tr[ax] > mx[ax] - mn[ax] + sl:
                    for q in s.p: q[ax] = 0
                    s.p = [q for q in s.p if q[0] != 0 or q[1] != 0 or q[2] != 0]
                    q = [0.0, 0.0, 0.0]; q[ax] = (mx[ax] - mn[ax]) * .5; s.add(q)
                    s.c[ax] = (mn[ax] + mx[ax]) * .5
        s.reduce(); return s
    def copy(s): return PS(s.c, [q[:] for q in s.p])
    def add(s, q):
        if q[0] != 0 or q[1] != 0 or q[2] != 0: s.p.append(list(q))
    def reduce(s):
        if len(s.p) <= MAX_PIECES: return
        s.p.sort(key=lambda q: q[0] * q[0] + q[1] * q[1] + q[2] * q[2])
        fold = len(s.p) - (MAX_PIECES - 3)
        b = [sum(abs(q[i]) for q in s.p[:fold]) for i in range(3)]
        del s.p[:fold]
        s.add([b[0], 0, 0]); s.add([0, b[1], 0]); s.add([0, 0, b[2]])
    def mix(s, o, w):
        k = 1.0 - w
        s.c = [s.c[i] * k + o.c[i] * w for i in range(3)]
        s.p = [[q[0] * k, q[1] * k, q[2] * k] for q in s.p]
        for q in o.p: s.add([q[0] * w, q[1] * w, q[2] * w])
        s.reduce()
    def reach(s, a): return sum(abs(q[a]) for q in s.p)
    def lo(s, a): return s.c[a] - s.reach(a)
    def hi(s, a): return s.c[a] + s.reach(a)
    def hull(s, o):
        mn = [min(s.lo(a), o.lo(a)) for a in range(3)]; mx = [max(s.hi(a), o.hi(a)) for a in range(3)]
        r = PS([(mn[a] + mx[a]) * .5 for a in range(3)])
        r.add([(mx[0] - mn[0]) * .5, 0, 0]); r.add([0, (mx[1] - mn[1]) * .5, 0]); r.add([0, 0, (mx[2] - mn[2]) * .5])
        return r
    def same_point(s, o): return not s.p and not o.p and s.c == o.c
    def support(s, d): return sum(s.c[i] * d[i] for i in range(3)) + sum(abs(q[0] * d[0] + q[1] * d[1] + q[2] * d[2]) for q in s.p)
    def excess(s, x, slack=1e-4):
        al = s.p + [[slack, 0, 0], [0, slack, 0], [0, 0, slack]]
        d = [x[i] - s.c[i] for i in range(3)]
        worst = -1e9
        for i in range(len(al)):
            for j in range(i + 1, len(al)):
                a, b = al[i], al[j]
                n = [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]]
                nn = math.sqrt(n[0] ** 2 + n[1] ** 2 + n[2] ** 2)
                if nn < 1e-12: continue
                n = [v / nn for v in n]
                size = sum(abs(n[0] * q[0] + n[1] * q[1] + n[2] * q[2]) for q in al)
                worst = max(worst, abs(n[0] * d[0] + n[1] * d[1] + n[2] * d[2]) - size)
        return worst

class Entry:
    __slots__ = ('seq', 'lo', 'hi', 'p', 'g', 'valid', 'move', 'first')

def smoothed(count, old, tgt):
    # FollowerHistory.smoothed: old + trunc(count/3 * (target - old)) while count < 3
    return old + int((count / 3.0) * (tgt - old)) if count < SMOOTH_STEPS else tgt
def delay_ms(per): return max(BASE_DELAY_MS, min(MAX_DELAY_MS, 2 * per))

class Pick:
    __slots__ = ('lower', 'upper', 'point', 'alpha', 'keeps', 'settled', 'kind', 'ahead', 'adv')
    def __init__(s, lower, upper, point, alpha, keeps, settled, kind='', ahead=False, adv=False):
        s.lower, s.upper, s.point, s.alpha, s.keeps, s.settled, s.kind, s.ahead, s.adv = lower, upper, point, alpha, keeps, settled, kind, ahead, adv

class FE:
    def __init__(s, now, p):
        s.entries = []; s.next_seq = 0; s.ticks = 0
        s.reset(now, now, p)
    def reset(s, nlo, now, p):
        s.entries = []; s.latest_move = None
        s.last_lo, s.last_hi, s.last_sent = nlo, now, nlo
        s.periods = []
        s.target = PS.point(p); s.shown = PS.point(p); s.render = PS.point(p)
        s.mask = 1; s.side = None; s.side_mask = 0
        s.efrom = s.lfrom = None; s.ereached = s.lreached = None
        s.picked = False; s.settled = False; s.ticked_seq = s.next_seq
        s.keep_events = []
    def add_move(s, sent, lo, hi, p, g): s.add_entry(lo, hi, sent, p, True, g, True)
    def add_motion(s, sent, lo, hi, g): s.add_entry(lo, hi, sent, s.latest_move.p, False, g, False)
    def add_entry(s, lo, hi, sent, p, move, g, upd):
        e = Entry(); e.seq = s.next_seq; s.next_seq += 1
        e.lo = lo; e.hi = max(lo, hi); e.p = list(p); e.g = g; e.move = move
        e.valid = move or s.latest_move is not None
        e.first = move and s.latest_move is None
        if move:
            if upd:
                gap = max(0, (sent - s.last_sent) // MS)
                s.set_period(gap, gap)
                s.last_lo = lo; s.last_hi = e.hi; s.last_sent = sent
            s.latest_move = e
        s.entries.append(e); s.settled = False
        while len(s.entries) > MAX_ENTRIES: s.entries.pop(0)
    def set_period(s, lo, hi):
        s.periods.append((lo, hi, s.ticks))
        while len(s.periods) > 2 and s.ticks - s.periods[1][2] >= SMOOTH_STEPS: s.periods.pop(0)
        if len(s.periods) > MAX_PERIODS:
            a = s.periods.pop(0); b = s.periods[0]
            s.periods[0] = (min(a[0], b[0]), max(a[1], b[1]), b[2])
    def delays(s):
        if not s.periods: return [(BASE_DELAY_MS, BASE_DELAY_MS)]
        out = []; mlo, mhi = -(1 << 62), 1 << 62
        for i in range(len(s.periods) - 1, -1, -1):
            lo, hi, tk = s.periods[i]
            mlo = max(mlo, lo); mhi = min(mhi, hi)
            if mlo > mhi: break
            olo = s.periods[i - 1][0] if i > 0 else 0; ohi = s.periods[i - 1][1] if i > 0 else 0
            since = min(s.ticks - tk, SMOOTH_STEPS)
            for c in range(since, SMOOTH_STEPS + 1):
                out.append((delay_ms(smoothed(c, olo, mlo)), delay_ms(smoothed(c, ohi, mhi))))
            if since == SMOOTH_STEPS: break
        return out
    def delay_range(s):
        d = s.delays(); return min(a for a, b in d), max(b for a, b in d)
    def tick(s, nlo, now):
        if s.settled and s.ticked_seq == s.next_seq and s.mask == 1 and s.side_mask <= 1 and s.shown.same_point(s.render):
            s.ticks += 1; return
        s.render = s.shown.copy(); s.advance(); s.select(nlo, now)
        s.ticked_seq = s.next_seq
    def advance(s):
        res = None; mask = 0
        for r in range(LERP_STEPS + 1):
            if not s.mask & (1 << r): continue
            if r == 0: n = s.target.copy() if s.settled else s.shown.copy()
            elif r == 1: n = s.target.copy()
            else: n = s.shown.copy(); n.mix(s.target, 1.0 / r)
            res = n if res is None else res.hull(n)
            mask |= 1 << max(0, r - 1)
        if s.side is not None:
            smask = 0
            for r in range(1, LERP_STEPS + 1):
                if not s.side_mask & (1 << r): continue
                if r == 1: n = s.side.copy()
                else: n = s.shown.copy(); n.mix(s.side, 1.0 / r)
                res = res.hull(n); smask |= 1 << (r - 1)
            s.side_mask = smask
            if smask <= 1: s.side = None
        s.shown = res; s.mask = mask
    def select(s, nlo, now):
        s.ticks += 1
        delays = s.delays()
        dlo = min(a for a, b in delays); dhi = max(b for a, b in delays)
        low = nlo
        qlo = low - dhi * MS; qhi = now - dlo * MS
        lookups = [(low - b * MS, now - a * MS) for a, b in delays]
        E = s.pick(qlo, True, s.efrom, s.ereached, lookups)
        L = s.pick(qhi, False, s.lfrom, s.lreached, lookups)
        s.last_E, s.last_L = E, L
        if E is not None and not E.keeps:
            r = reached(E)
            if r is None and DROP_KEEP and E.lower is s.efrom and E.upper is s.ereached: r = s.ereached
            s.efrom = E.lower; s.ereached = r
        if L is not None and not L.keeps:
            r = reached(L)
            if r is None and DROP_KEEP and L.lower is s.lfrom and L.upper is s.lreached: r = s.lreached
            s.lfrom = L.lower; s.lreached = r
        if L is not None and L.keeps and L.adv:
            s.lfrom = L.upper; s.lreached = s.entries[-1] if s.entries[-1].g else None
        if E is not None or L is not None: s.picked = True
        s.settled = (E is not None and E.settled and L is not None and L.settled
                     and (not s.periods or s.ticks - s.periods[-1][2] >= SMOOTH_STEPS))
        ahead = (E is not None and E.ahead) or (L is not None and L.ahead)
        if not ahead and (E is None or E.keeps) and (L is None or L.keeps): return
        done = -(1 << 62) if s.efrom is None or s.lfrom is None else min(s.efrom.seq, s.lfrom.seq)
        s.entries = [e for e in s.entries if e.seq >= done]
        pts = []
        if E is None:
            first = next(e for e in s.entries if e.valid)
            pts.append(first.p); fseq = first.seq
        elif E.point is None:
            fseq = E.lower.seq + 1
        else:
            pts.append(E.point); fseq = (E.lower if E.alpha < 0 else E.upper).seq
        tseq = (1 << 62) if L is None else (L.upper.seq if (L.keeps and L.point is not None) else L.lower.seq)
        fwd = WALK_FWD and L is not None and L.kind == 'walk' and E is not None and E.kind not in ('walk', 'last')
        if fwd: tseq = s.entries[-1].seq
        for e in s.entries:
            if fseq <= e.seq <= tseq: pts.append(e.p)
        if L is not None and L.point is not None:
            if not fwd: pts.append(L.point)
            elif L.upper.seq < fseq: pts.insert(0, L.point)
        walking = WALK_KEEP and any(P is not None and P.kind in ('walk', 'last') for P in (E, L))
        if ahead or walking: pts.append(s.entries[-1].p)
        nxt = PS.path(pts) if len(pts) > 1 else PS.point(pts[0])
        if E is None or E.point is None or L is None or L.point is None:
            nxt = nxt.hull(s.target); s.mask |= 1 << LERP_STEPS
        elif E.keeps or L.keeps or walking:
            s.mask |= 1 << LERP_STEPS
        else:
            if SIDE and any(P is not None and P.kind in ('walk', 'last') for P in (E, L)):
                lp = PS.point(s.entries[-1].p); s.side = lp if s.side is None else s.side.hull(lp); s.side_mask |= s.mask
            s.mask = 1 << LERP_STEPS
        s.target = nxt
    def stamps(s):
        ent = s.entries; n = len(ent)
        early = []; run = -(1 << 62)
        for e in ent: run = max(run, e.lo); early.append(run)
        late = [0] * n; rl = 1 << 62
        for i in range(n - 1, -1, -1):
            rl = min(rl, ent[i].hi); late[i] = max(rl, early[i])
        return early, late
    def pick(s, raw, late_st, prev, reached_e, lookups):
        ent = s.entries; n = len(ent)
        early, late = s.stamps()
        st = late if late_st else early
        pi = ent.index(prev) if prev is not None and prev in ent else -1
        q = max(raw, st[pi]) if pi >= 0 else raw
        lower = -1
        for i in range(n):
            if ent[i].valid and st[i] <= q: lower = i
        if lower < 0:
            if s.picked or n != 2 or not ent[0].valid:
                return None if prev is None else Pick(prev, prev, None, 1.0, True, False, 'none')
            return Pick(ent[0], ent[1], s.point(0, 1, st, q), s.alpha(0, 1, st, q), False, False, 'two')
        upper = -1
        for i in range(lower + 1, n):
            upper = i
            if st[i] >= q: break
        if upper < 0:
            last = ent[lower]
            if FIX_WALK and prev is not None and pi >= 0:
                a = reached_e if (reached_e is not None and reached_e in ent) else prev
                ai = ent.index(a)
                if ai < n - 1:
                    b = ent[ai + 1]
                    return Pick(a, b, list(b.p), 1.0, False, b is last, 'walk')
            if FIX_WALK and prev is None:
                a = next((e for e in ent if e.valid), None)
                if a is not None and ent.index(a) < n - 1:
                    b = ent[ent.index(a) + 1]
                    return Pick(a, b, list(b.p), 1.0, False, b is last, 'walk')
            if FIX_LASTFROM and prev is not None and pi >= 0 and prev.seq < last.seq:
                # The client's past-last pick (first held, next) or no pick leaves its cached lower where it was.
                return Pick(prev, last, list(last.p), 1.0, last is reached_e, True, 'last*')
            return Pick(last, last, list(last.p), 1.0, last is prev or last is reached_e, True, 'last')
        lo_e, up_e = ent[lower], ent[upper]
        if reached_e is not None and lo_e is prev and up_e is reached_e and raw <= st[pi]:
            k = s.keeps(pi, upper, early, late, lookups)
            if KEEP_MODE == 'never': k = False
            if KEEP_MODE == 'always': k = True
            s.keep_events.append((s.ticks, late_st, k))
            if k:
                clamped = any(lk[0] <= late[pi] for lk in lookups)
                two = pi + 1 == upper and n == pi + 3
                ahead = PAIR_AHEAD and two and ent[n - 1].g and clamped
                adv = TWO_ADV and two and clamped
                return Pick(lo_e, up_e, list(up_e.p), 1.0, True, False, 'keep', ahead, adv)
            return s.pick_from(upper, max(raw, st[upper]), st)
        two_c = TWO_ANY and reached_e is not None and lo_e is prev and up_e is reached_e and pi + 1 == upper and n == pi + 3             and any(lk[0] <= late[pi] for lk in lookups)
        return Pick(lo_e, up_e, s.point(lower, upper, st, q), s.alpha(lower, upper, st, q), False, False, 'pair', two_c and ent[n - 1].g, two_c)
    def keeps(s, pi, ri, early, late, lookups):
        n = len(s.entries)
        pair = ri == pi + 1 and n == pi + 3 and s.entries[n - 1].g
        for lk in lookups:
            if (lk[1] > early[pi] and lk[0] < late[ri]) or (lk[0] <= late[pi] and not pair): return True
        return False
    def pick_from(s, fi, q, st):
        ent = s.entries; lower = fi
        for i in range(fi, len(ent)):
            if ent[i].valid and st[i] <= q: lower = i
        upper = -1
        for i in range(lower + 1, len(ent)):
            upper = i
            if st[i] >= q: break
        lo_e = ent[lower]
        if upper < 0: return Pick(lo_e, lo_e, list(lo_e.p), 1.0, False, True, 'from-last')
        return Pick(lo_e, ent[upper], s.point(lower, upper, st, q), s.alpha(lower, upper, st, q), False, False, 'from')
    def alpha(s, li, ui, st, q):
        d = int((st[ui] - st[li]) / MS); nn = int((q - st[li]) / MS)
        if not s.entries[ui].g and d >= 1 and nn <= d: return nn / d
        return 1.0
    def point(s, li, ui, st, q):
        lo, up = s.entries[li], s.entries[ui]
        if up.g: return list(up.p)
        a = s.alpha(li, ui, st, q)
        return [lo.p[i] + (up.p[i] - lo.p[i]) * a for i in range(3)]
    def resync(s, nlo, now):
        box = s.shown.hull(s.target)
        fseq = min(s.ticked_seq, s.efrom.seq if s.efrom is not None else 1 << 62)
        pts = [e.p for e in s.entries if e.seq >= fseq]
        if len(pts) == 1: box = box.hull(PS.point(pts[0]))
        elif len(pts) > 1: box = box.hull(PS.path(pts))
        s.select(nlo, now)
        s.shown = box.hull(s.target); s.render = s.shown.copy(); s.mask = 0b1111; s.ticked_seq = s.next_seq

def reached(pk): return pk.upper if pk.alpha + EPS >= 1.0 else None
