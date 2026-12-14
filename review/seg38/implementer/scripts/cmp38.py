# Usage: compare.py [filter] [a] [b]: compares out/<a> (default old) with out/<b> (default new) line by line, after taking out run-to-run noise.
# The trace's "input: ... data=[...]" flags and TeleportUtil's rawInput differ by design and are counted apart, as is the harness's own INPUT probe line.
import sys, os, re
base = "C:/Users/benji/AppData/Local/Temp/claude/s/812808699971/scratchpad/seg38/out"
flt = sys.argv[1] if len(sys.argv) > 1 else ""
A = sys.argv[2] if len(sys.argv) > 2 else "old"
B = sys.argv[3] if len(sys.argv) > 3 else "new"


def strip_expected(line):
    line = re.sub(r"rawInput=[-0-9.Ee]+", "rawInput=X", line)
    return re.sub(r"(input: vec=Vec3\([^)]*\) data=)\[[^\]]*\]", r"\1[X]", line)


def noise(line):
    # The RakNet port, the count of Boar's latency packets (its timer keepalives raise it), identity hash codes, and the order of HashMaps keyed by enums.
    line = re.sub(r"127\.0\.0\.1:\d+", "127.0.0.1:P", line)
    line = re.sub(r"\b(nsl|ack|flagMap|rtt)=\d+", r"\1=N", line)
    # Segment 32: the old Boar keeps no entity for the ride, so its count of the player's entities differs by design.
    line = re.sub(r" entities=\d+", " entities=E", line)
    return re.sub(r"\{([^{}]*)\}", lambda m: "{" + ", ".join(sorted(m.group(1).split(", "))) + "}", line)


total = 0
for f in sorted(os.listdir(os.path.join(base, B))):
    if flt not in f: continue
    o = os.path.join(base, A, f)
    if not os.path.exists(o): print("NO", A, f); continue
    # Boar warns once per JVM that the test server lacks its items, so the warning lands in whichever test runs first.
    keep = lambda l: "lacks Boar's items" not in l
    nl = [l.rstrip("\n") for l in open(os.path.join(base, B, f), encoding="utf-8") if keep(l)]
    ol = [l.rstrip("\n") for l in open(o, encoding="utf-8") if keep(l)]
    probe = exp = 0; diffs = []; kinds = set()
    for i, (a, b) in enumerate(zip(ol, nl)):
        a, b = noise(a), noise(b)
        if a == b: continue
        if a.startswith("  INPUT ") and b.startswith("  INPUT "):
            probe += 1; continue
        if strip_expected(a) == strip_expected(b):
            exp += 1; kinds.add("rawInput" if "rawInput" in a else "input data"); continue
        diffs.append((i, a, b))
    if len(ol) != len(nl): diffs.append((-1, "len %d" % len(ol), "len %d" % len(nl)))
    total += len(diffs)
    print("%-48s lines=%5d probeInput=%3d expected=%3d %-22s other=%d" % (f, len(nl), probe, exp, sorted(kinds), len(diffs)))
    for i, a, b in diffs[:6]:
        print("   line", i); print("    old:", a[:900]); print("    new:", b[:900])
print("TOTAL other diffs", total)
