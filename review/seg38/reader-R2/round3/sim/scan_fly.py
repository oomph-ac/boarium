import math, scan, harness as H
TICK = H.TICK
# A flying mob (phantom- or bee-like): a circle of radius 4 at 0.3 blocks a tick, bobbing 1 block, never on the ground.
FLY = lambda t: (4 * math.cos(0.3 * t / TICK / 4), 70 + math.sin(t / TICK / 10), 4 * math.sin(0.3 * t / TICK / 4))
# A straight flyer.
LINE = lambda t: (0.3 * t / TICK, 70.0, 0.0)
for pname, path in (("fly", FLY), ("line", LINE)):
    for gap in (50, 100, 200):
        row = []
        for jit in (0, 30, 60, 100, 200):
            res = [scan.run(path, 100, jit, gap, 1, s) for s in range(1, 6)]
            row.append(f"j{jit}: test {max(r[0] for r in res):.2f} real {max(r[1] for r in res):.2f} neg {sum(r[2] for r in res)}")
        print(f"{pname:5s} gap{gap:3d}  " + " | ".join(row))
