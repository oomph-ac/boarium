import sys, realclient as rc
MS = rc.MS
P, G, phase = int(sys.argv[1]), int(sys.argv[2]), int(sys.argv[3])
sends = list(range(0, 1001, P)); O = sends[-1]; T = O + G
pos = {t: (0.1 * t / 50, 70.0, 0.0) for t in sends}; pos[T] = (0.1 * O / 50 + 10, 70.0, 0.0)
order = sends + [T]; B = rc.Real(pos[0]); n = 0
for t in range(phase, T + 600, 50):
    while n < len(order) and order[n] < t:
        B.add(order[n] * MS, pos[order[n]], False); n += 1
    p0 = B.picks; B.tick(t * MS)
    if t > O - 100:
        print(t, f"x={B.x[0]:.2f} tgt={B.t[0]:.2f} pick={'a=%.2f' % B.alpha if B.picks > p0 else '-'} cl={B.cl.stamp // MS if B.cl else None} cu={B.cu.stamp // MS if B.cu else None} dq={[e.stamp // MS for e in B.d]} per={B.old}->{B.tgt} cnt={B.cnt}")
