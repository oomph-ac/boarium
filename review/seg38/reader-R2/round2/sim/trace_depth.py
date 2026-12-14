# B's trace: hit rate of the backtrack aims against the honest pick box (render) and the same client's pick box 1, 2, 3 ticks older.
import math, re, sys
EYE = (0.0, 1.62, 0.0)
HW, H, EXP, TOL = 0.45, 1.3, 0.1, 2.91
def closest(cx, cz):
    lo = (cx - HW, 0, cz - HW); hi = (cx + HW, H, cz + HW)
    return [min(max(EYE[i], lo[i]), hi[i]) for i in range(3)]
def hit(d, cx, cz):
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
lines = open(sys.argv[1]).read().splitlines()
held = set(int(x) for x in lines[0].split()[1:])
renders = []
res = {n: 0 for n in range(5)}
cnt = passed = 0
for ln in lines[1:]:
    m = re.match(r"t=(\d+) .*render=\(([-\d.]+),([-\d.]+)\)", ln)
    if m:
        renders.append((float(m.group(2)), float(m.group(3)))); continue
    m = re.match(r"\s+attack (\d+) aim=\(([-\d.]+),([-\d.]+)\)", ln)
    if m:
        i = int(m.group(1)); p = closest(float(m.group(2)), float(m.group(3)))
        d = [p[k] - EYE[k] for k in range(3)]; n = math.sqrt(sum(v * v for v in d)); d = [v / n for v in d]
        cnt += 1; passed += i not in held
        for back in range(5):
            if len(renders) > back:
                # any box from the honest pick box back to this many ticks older
                res[back] += any(hit(d, *renders[-1 - b]) for b in range(back + 1))
print(f"attacks {cnt}, Boar passed {passed}")
for back in range(5):
    print(f"honest pick box and the {back} older ones: {res[back]}")
