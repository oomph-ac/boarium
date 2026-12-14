import harness as H, realclient as rc
# Worst excess of each client over the recent-moves box (+0.1), and how often the real client picks a negative alpha after its first pick.
import math, random
MS, TICK = H.MS, H.TICK
class RealCount(rc.Real):
    def apply(s, lower, upper, lk):
        super().apply(lower, upper, lk)
        if s.alpha < 0 and s.picks > 1: s.neg += 1
def run(path, rtt, jit, gap, per, seed, secs=12, frame_ms=1000/60):
    r = random.Random(seed); end = secs * 1000 * MS
    sends = []; sent = 10 * MS
    while sent < end:
        sends.append((sent, [path(sent - i * TICK) for i in range(per - 1, -1, -1)])); sent += gap * MS * per
    rec = []; last = 0
    for s, _ in sends:
        last = max(last, s + (rtt // 2 + (r.randint(0, jit) if jit else 0)) * MS); rec.append(last)
    A, B = rc.Test(sends[0][1][0]), RealCount(sends[0][1][0]); B.neg = 0
    phase = r.random() * frame_ms; nt = rec[0] + 30 * MS; h = 0; got = []; f = 0; wa = wb = 0; ticks = 0
    while True:
        fr = int((phase + f * frame_ms) * MS); f += 1
        if fr > end: break
        if fr < rec[0]: continue
        while nt <= fr:
            A.tick(fr); B.tick(fr); nt += TICK; ticks += 1
            if fr > rec[0] + 2000 * MS:
                pts = [p for (ts, p) in got if ts >= fr - 2000 * MS]
                lo = [min(p[i] for p in pts) - 0.1 for i in range(3)]; hi = [max(p[i] for p in pts) + 0.1 for i in range(3)]
                ex = lambda X: math.sqrt(sum(max(lo[i] - X[i], 0, X[i] - hi[i]) ** 2 for i in range(3)))
                wa = max(wa, ex(A.x)); wb = max(wb, ex(B.x))
        while h < len(sends) and rec[h] <= fr:
            for p in sends[h][1]:
                A.add(rec[h], p, p[1] <= 64.0); B.add(rec[h], p, p[1] <= 64.0); got.append((rec[h], p))
            h += 1
    return wa, wb, B.neg, ticks
if __name__ == "__main__":
  for pname, path in (("run", H.RUN), ("sprint", H.SPRINT), ("knock", H.KNOCK)):
      for gap in (50, 100, 200):
          for per in (1, 3):
              row = []
              for jit in (0, 30, 60, 100, 200):
                  res = [run(path, 100, jit, gap, per, s) for s in range(1, 6)]
                  row.append(f"j{jit}: test {max(r[0] for r in res):.2f} real {max(r[1] for r in res):.2f} neg {sum(r[2] for r in res)}")
              print(f"{pname:6s} gap{gap:3d} x{per}  " + " | ".join(row))
