# Python port of Boar seg38 tip (a56c3fb4..3e18f3ec): FollowerEnvelope (sendPeriods = true, positions only) and PositionSet,
# as PredictedMovementComponent drives them (stamp window [j*T - 25 ms, (j+1)*T + 25 ms], now = k*T).
import math
MS = 1_000_000
T = 50 * MS
CAP = 25 * MS
MAX_ENTRIES, LERP_STEPS, SMOOTH_STEPS = 64, 3, 3
MAX_DELAY_MS, BASE_DELAY_MS, MAX_PERIODS = 800, 100, 8
MAX_PIECES = 12

class PS:
    __slots__ = ('c', 'p')
    def __init__(s, c, p=None): s.c = list(c); s.p = p if p is not None else []
    @staticmethod
    def point(x): return PS(x[:3])
    @staticmethod
    def path(pts):
        f, l = pts[0], pts[-1]
        s = PS([(f[i] + l[i]) * .5 for i in range(3)])
        for a, b in zip(pts, pts[1:]): s.add([(b[i] - a[i]) * .5 for i in range(3)])
        s.reduce(); return s
    def copy(s): return PS(s.c, [q[:] for q in s.p])
    def add(s, q):
        if q[0] != 0 or q[1] != 0 or q[2] != 0: s.p.append(q)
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
    return old + int((count / 3.0) * (tgt - old)) if count < SMOOTH_STEPS else tgt
def delay_ms(per): return max(BASE_DELAY_MS, min(MAX_DELAY_MS, 2 * per))

class Pick:
    __slots__ = ('lower', 'upper', 'point', 'alpha', 'keeps', 'settled', 'below', 'also', 'also_pair', 'may_keep')
    def __init__(s, lower, upper, point, alpha, keeps, settled, below, also):
        s.lower, s.upper, s.point, s.alpha, s.keeps, s.settled, s.below, s.also = lower, upper, point, alpha, keeps, settled, below, also
        s.also_pair = None; s.may_keep = False

class FE:
    def __init__(s, now, p):
        s.entries = []; s.next_seq = 0; s.ticks = 0
        s.reset(now, now, p)
    def reset(s, nlo, now, p):
        s.entries = []; s.latest_move = None
        s.last_lo, s.last_hi, s.last_sent = nlo, now, nlo
        s.periods = []
        s.target = PS.point(p); s.shown = PS.point(p); s.render = PS.point(p)
        s.mask = 1
        s.efrom = s.lfrom = None
        s.ecut = s.lcut = -(1 << 62)
        s.efs = s.lfs = 0
        s.picked = False; s.settled = False; s.ticked_seq = s.next_seq
        s.settled_ticks = 0
        s.alts = []   # FIX_B: states of a client that took a held-pair choice: (cut, from entry)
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
    def delay_range(s):
        if not s.periods: return BASE_DELAY_MS, BASE_DELAY_MS
        dlo, dhi = 1 << 62, -(1 << 62); mlo, mhi = -(1 << 62), 1 << 62
        for i in range(len(s.periods) - 1, -1, -1):
            lo, hi, tk = s.periods[i]
            mlo = max(mlo, lo); mhi = min(mhi, hi)
            if mlo > mhi: break
            olo = s.periods[i - 1][0] if i > 0 else 0; ohi = s.periods[i - 1][1] if i > 0 else 0
            since = min(s.ticks - tk, SMOOTH_STEPS)
            for c in range(since, SMOOTH_STEPS + 1):
                dlo = min(dlo, delay_ms(smoothed(c, olo, mlo))); dhi = max(dhi, delay_ms(smoothed(c, ohi, mhi)))
            if since == SMOOTH_STEPS: break
        return dlo, dhi
    def tick(s, nlo, now):
        if s.settled and s.ticked_seq == s.next_seq and s.mask == 1 and s.shown.same_point(s.render):
            s.ticks += 1; return
        s.render = s.shown.copy(); s.advance(); s.select(nlo, now)
        if FIX_E:
            # Every timing holds only the last entry with its lookup past it: its last pick's target was that entry (alpha 1), so after 3 more ticks
            # with no new entry every client shows it.
            s.settled_ticks = s.settled_ticks + 1 if s.settled and s.ticked_seq == s.next_seq else 0
            if s.settled_ticks > LERP_STEPS:
                p = s.entries[-1].p
                s.target = PS.point(p); s.shown = PS.point(p); s.mask = 1
        s.ticked_seq = s.next_seq
    def advance(s):
        res = None; mask = 0
        for r in range(LERP_STEPS + 1):
            if not s.mask & (1 << r): continue
            if r == 0: n = s.target.copy() if (FIX_F and s.settled) else s.shown.copy()
            elif r == 1: n = s.target.copy()
            else: n = s.shown.copy(); n.mix(s.target, 1.0 / r)
            res = n if res is None else res.hull(n)
            mask |= 1 << max(0, r - 1)
        s.shown = res; s.mask = mask
    def select(s, nlo, now):
        s.ticks += 1
        dlo, dhi = s.delay_range()
        qlo = nlo - dhi * MS; qhi = now - dlo * MS
        E = s.pick(qlo, qlo, qhi, True, s.efrom, s.ecut, s.efs)
        L = s.pick(qhi, qlo, qhi, False, s.lfrom, s.lcut, s.lfs)
        s.last_E, s.last_L = E, L
        if E is not None and not E.keeps:
            s.efs = from_stamp(E, qhi, s.efrom); s.efrom = E.lower; s.ecut = max(s.ecut, cut(E))
        if L is not None and not L.keeps:
            s.lfs = from_stamp(L, qhi, s.lfrom); s.lfrom = L.lower; s.lcut = max(s.lcut, cut(L))
        if E is not None or L is not None: s.picked = True
        s.settled = (E is not None and E.settled and L is not None and L.settled
                     and (not s.periods or s.ticks - s.periods[-1][2] >= SMOOTH_STEPS))
        if FIX_F and s.settled:
            # Every timing holds only the last entry, its lookup past it: its last pick's target was that entry.
            s.target = PS.point(s.entries[-1].p); return
        more = (E is not None and E.also is not None) or (L is not None and L.also is not None)
        alt_pts = []; alt_keep = False
        if FIX_B:
            new = []
            for pk in (E, L):
                if pk is not None and pk.also is not None and pk.also_pair is not None: new.append(pk.also_pair)
            for (ac, af) in s.alts:
                if af not in s.entries: continue
                n = len(s.entries); held = n
                for i in range(n - 1, -1, -1):
                    if s.entries[i].seq < ac: break
                    held = i
                if n - held == 2 and s.entries[held].valid and qlo < af.hi:
                    st = [max(e.lo for e in s.entries[:i + 1]) for i in range(n)]
                    alt_pts += [s.point(held, held + 1, st, qlo), s.point(held, held + 1, st, min(af.hi, qhi))]
                    a = s.alpha(held, held + 1, st, qlo)
                    new.append((s.entries[held].seq + (1 if a + 1.1920929e-7 >= 1 else 0), s.entries[held]))
                if ac > min(s.ecut, s.lcut): new.append((ac, af)); alt_keep = True
            s.alts = list({(c, id(f)): (c, f) for c, f in new}.values())
            alt_keep = alt_keep or bool(new)
            more = more or bool(alt_pts)
        if (E is None or E.keeps) and (L is None or L.keeps) and not more and not alt_keep: return
        done = -(1 << 62) if s.efrom is None or s.lfrom is None else min(s.efrom.seq, s.lfrom.seq)
        s.entries = [e for e in s.entries if e.seq >= done]
        pts = []
        first = next((e for e in s.entries if e.valid), None)
        fseq = (E.lower if E.alpha < 0 else E.upper).seq if E is not None else first.seq
        tseq = L.lower.seq if L is not None else 1 << 62
        if FIX_D:
            # The main path runs forward along the entries; a keeping timing adds no point (its old target is hulled below); the other choices are a
            # second path, joined by a box hull, so no path doubles back.
            if E is not None and not E.keeps: pts.append(E.point)
            elif E is None: pts.append(first.p)
            for e in s.entries:
                if fseq <= e.seq <= tseq: pts.append(e.p)
            if L is not None and not L.keeps: pts.append(L.point)
            extra = [p for pk in (E, L) if pk is not None and pk.also is not None for p in pk.also] + alt_pts
            if not pts: pts = extra; extra = []
            nxt = PS.path(pts) if len(pts) > 1 else PS.point(pts[0])
            if extra: nxt = nxt.hull(PS.path(extra) if len(extra) > 1 else PS.point(extra[0]))
        else:
            pts.append(E.point if E is not None else first.p)
            for e in s.entries:
                if fseq <= e.seq <= tseq: pts.append(e.p)
            pts.append(L.point if L is not None else pts[-1])
            for pk in (E, L):
                if pk is not None and pk.also is not None: pts.extend(pk.also)
            pts.extend(alt_pts)
            nxt = PS.path(pts)
        if E is None or E.keeps or L is None or L.keeps or alt_keep or E.may_keep or L.may_keep:
            nxt = nxt.hull(s.target); s.mask |= 1 << LERP_STEPS
        else:
            s.mask = 1 << LERP_STEPS
        s.target = nxt
    def pick(s, raw, qlo, qhi, late, prev, cutv, fstamp):
        ent = s.entries; n = len(ent)
        early = []; run = -(1 << 62)
        for e in ent: run = max(run, e.lo); early.append(run)
        if late:
            st = [0] * n; rl = 1 << 62
            for i in range(n - 1, -1, -1):
                rl = min(rl, ent[i].hi); st[i] = max(rl, early[i])
        else: st = early
        pi = ent.index(prev) if prev is not None and prev in ent else -1
        q = raw
        if pi >= 0: q = max(q, early[pi])
        held = n
        for i in range(n - 1, -1, -1):
            if ent[i].seq < cutv: break
            held = i
        held_pair = n - held == 2 and ent[held].valid
        also = None; also_pair = None
        if pi >= 0 and held_pair and qlo < min(fstamp, prev.hi):
            also = [s.point(held, held + 1, st, qlo), s.point(held, held + 1, st, min(fstamp, min(prev.hi, qhi)))]
            a = s.alpha(held, held + 1, st, qlo)
            also_pair = (ent[held].seq + (1 if a + 1.1920929e-7 >= 1 else 0), ent[held])
        if OLD: also = None; also_pair = None
        r = s._pick2(ent, n, st, early, q, held, also, prev)
        if r is not None:
            r.also_pair = also_pair
            # FIX_C: the lower is the dropped last lower entry, found only through the clamp: a client whose raw lookup is not past its stamp picks nothing
            r.may_keep = FIX_C and not r.keeps and r.lower is prev and prev.seq < cutv and raw <= prev.hi
        return r
    def _pick2(s, ent, n, st, early, q, held, also, prev):
        lower = -1
        for i in range(n):
            if ent[i].valid and st[i] <= q: lower = i
        if lower < 0:
            if s.picked or n != 2 or not ent[0].valid: return None if OLD else s.no_pick(prev, False, also)
            return Pick(ent[0], ent[1], s.point(0, 1, st, q), s.alpha(0, 1, st, q), False, False, False, None)
        upper = -1
        for i in range(lower + 1, n):
            upper = i
            if st[i] >= q: break
        if upper < 0 and OLD:
            return Pick(ent[lower], ent[lower], list(ent[lower].p), 1.0, False, True, True, None)
        if upper < 0:
            while held < n and not ent[held].valid: held += 1
            if held + 1 >= n: return s.no_pick(prev, True, also)
            walk = [ent[i].p for i in range(held + 1, n)]
            if also is not None: walk.extend(also)
            return Pick(ent[held], ent[held + 1], s.point(held, held + 1, st, q), s.alpha(held, held + 1, st, q), False, False, True, walk)
        return Pick(ent[lower], ent[upper], s.point(lower, upper, st, q), s.alpha(lower, upper, st, q), False, False, True, also)
    def alpha(s, li, ui, st, q):
        d = int((st[ui] - st[li]) / MS); nn = int((q - st[li]) / MS)   # Java long division truncates toward 0
        if not s.entries[ui].g and d >= 1 and nn <= d: return nn / d
        return 1.0
    def point(s, li, ui, st, q):
        lo, up = s.entries[li], s.entries[ui]
        if up.g: return list(up.p)
        a = s.alpha(li, ui, st, q)
        return [lo.p[i] + (up.p[i] - lo.p[i]) * a for i in range(3)]
    def no_pick(s, prev, settled, also):
        return None if prev is None else Pick(prev, prev, list(prev.p), 1.0, True, settled and also is None, True, also)

def cut(pk): return pk.lower.seq + (1 if pk.alpha + 1.1920929e-7 >= 1.0 else 0)
FIX_A = False
FIX_B = False
FIX_C = False
OLD = False
FIX_D = False
FIX_E = False
FIX_F = False
def from_stamp(pk, qhi, prev):
    if FIX_A and prev is not None: qhi = max(qhi, prev.hi)   # the client's lookup is clamped up to its last lower entry's stamp
    return min(pk.lower.hi, qhi) if pk.below else pk.lower.hi
