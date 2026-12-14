# How far back can a hit land on a sprinting mob (B's sprint case: circle r=3.4, 5.6 b/s, a move every 50 ms, on the ground)?
# Client: a port of B's RevB38Client (stepFirst, delay = max(100, 100 * period/50), lookup, upper = the newer entry on the ground, lerp 3 steps).
# The attack goes out before the tick's actor movement, so the client picks against the box after its last tick.
# Clients compared, all with ticks at k*50 ms and the server's sends at m*50 + phase:
#   typical: the stamp is the send time (B's 0-latency harness), arrival before the handle that answers after input j
#   worst:   the latest stamp an honest client can have for an answer after input j: just before tick j+1
#   band:    Boar's back end: the stamp at (j+1)*50 + 25
import math, random
R, SPEED = 3.4, 5.6
W = SPEED / R
EYE = (0.0, 1.62, 0.0)
HW, H, EXP, TOL, EDGE = 0.45, 1.3, 0.1, 2.91, 2.99

def pos(t):
    a = W * t
    return (R * math.cos(a), R * math.sin(a))

class Client:
    def __init__(self, x, z):
        self.items = []  # (stamp, seq, x, z)
        self.seq = 0
        self.x, self.z = x, z
        self.tx, self.tz, self.steps = x, z, 0
        self.lastMove = None
        self.old = self.target = self.value = 0
        self.counter = 3
        self.cachedLower = None
    def add(self, stamp, x, z):
        if self.items and stamp <= self.items[-1][0]:
            stamp = self.items[-1][0]
        self.seq += 1
        self.items.append((stamp, self.seq, x, z))
        if self.lastMove is not None:
            p = int(stamp - self.lastMove)
            if p != self.target:
                self.old, self.target, self.counter = self.target, p, 0
        self.lastMove = stamp
    def tick(self, now):
        # stepFirst
        if self.steps > 0:
            w = 1.0 / self.steps
            self.x += (self.tx - self.x) * w
            self.z += (self.tz - self.z) * w
            self.steps -= 1
        self.counter += 1
        if self.counter < 3:
            self.value = self.old + int(self.counter / 3 * (self.target - self.old))
        else:
            self.counter, self.value = 3, self.target
        delay = max(100, int(min(8, self.value / 50) * 100)) if self.value else 100
        lookup = now - delay
        if self.cachedLower and self.cachedLower[0] > lookup:
            lookup = self.cachedLower[0]
        lower = None
        for it in self.items:
            if lookup < it[0]:
                break
            lower = it
        if lower is None:
            return
        upper = None
        for it in self.items:
            if (it[0], it[1]) > (lower[0], lower[1]):
                upper = it
                if lookup <= it[0]:
                    break
        if upper is None:
            return
        self.tx, self.tz, self.steps = upper[2], upper[3], 3   # on the ground: the target is the newer entry
        self.cachedLower = lower
        self.items = [it for it in self.items if it[1] >= lower[1]]

def closest(cx, cz):
    lo = (cx - HW, 0, cz - HW); hi = (cx + HW, H, cz + HW)
    return [min(max(EYE[i], lo[i]), hi[i]) for i in range(3)]

def hits(d, cx, cz):
    lo = (cx - HW - EXP, -EXP, cz - HW - EXP); hi = (cx + HW + EXP, H + EXP, cz + HW + EXP)
    t0, t1 = 0.0, 100.0
    for i in range(3):
        if abs(d[i]) < 1e-12:
            if not lo[i] <= EYE[i] <= hi[i]: return False
            continue
        a, b = (lo[i] - EYE[i]) / d[i], (hi[i] - EYE[i]) / d[i]
        if a > b: a, b = b, a
        t0, t1 = max(t0, a), min(t1, b)
        if t0 > t1: return False
    return t0 <= TOL

def run(kind, seed, ticks=200):
    rnd = random.Random(seed)
    phase = rnd.uniform(0, 50)
    sends = [m * 50 + phase for m in range(ticks + 5)]
    p0 = pos(0)
    c = Client(*p0)
    picks = {}
    m = 0
    for k in range(1, ticks):
        now = k * 50.0
        picks[k] = (c.x, c.z)          # the box after tick k-1: what the attack of tick k is tested against
        # moves handled in the frames before tick k (after tick k-1)
        while sends[m] < now:
            s = sends[m]
            j = math.floor(s / 50)      # answered after input j (0 latency, handled before tick j+1)
            if kind == "typical":
                stamp = s
            elif kind == "worst":
                stamp = (j + 1) * 50 - 1
            else:
                stamp = (j + 1) * 50 + 25
            c.add(stamp, *pos(s / 1000))
            m += 1
        c.tick(now)
    return picks, sends

def depth(kind, back_ms, seeds=20):
    tried = ok = 0
    lags = []
    for seed in range(seeds):
        picks, sends = run(kind, seed)
        for k in range(40, 190):
            now = k * 50.0
            want = now - back_ms
            s = max(x for x in sends if x <= want)
            ax, az = pos(s / 1000)
            cpt = closest(ax, az)
            if math.dist(cpt, EYE) > EDGE:
                continue
            d = [cpt[i] - EYE[i] for i in range(3)]
            n = math.sqrt(sum(v * v for v in d)); d = [v / n for v in d]
            px, pz = picks[k]
            tried += 1
            ok += hits(d, px, pz)
            lags.append(((W * now / 1000 - math.atan2(pz, px)) % (2 * math.pi)) / W * 1000)
    return tried, ok, sorted(lags)[len(lags) // 2]

for kind in ("typical", "worst", "band"):
    _, _, lag = depth(kind, 300)
    row = []
    for back in (300, 350, 400, 450, 500, 550):
        t, o, _ = depth(kind, back)
        row.append(f"{back}:{100 * o / max(t, 1):.0f}%")
    print(f"{kind:8s} pick box lag {lag:5.0f} ms   aims that hit it: " + " ".join(row))
