# Delay of the client (tickNextPosition + _updateRuntimeData) against Boar's FollowerEnvelope delay range, RTT ~0.
import struct
def f32(x): return struct.unpack('f', struct.pack('f', x))[0]
def smoothed(c, old, tgt):
    return old + int(f32(f32(c/3.0) * f32(tgt-old))) if c < 3 else tgt
def delay_client(p):
    if p == 0: return 100
    fac = min(8.0, f32(p/50.0)); return max(100, int(f32(fac*100)))
def delay_boar(p): return max(100, min(800, 2*p))
moves = [0, 400, 800, 850, 900, 950, 1000]   # send = arrival (RTT 0), reply 1 ms later
# client
c_old=c_tgt=0; c_cnt=3; c_last=0; first=True
# boar
b_oldlo=b_oldhi=b_tlo=b_thi=0; b_cnt=3; have=False; lastlo=lasthi=0
events = sorted([(t,'m') for t in moves] + [(10+50*k,'t') for k in range(22)])
for t,kind in events:
    if kind=='m':
        lo, hi = t, t+1
        if first:
            first=False; c_last=t  # client: size<2, no update
            lastlo,lasthi=t,t       # Boar: reset time = first send
        else:
            p=t-c_last; c_last=t
            if p!=c_tgt: c_old=c_tgt; c_tgt=p; c_cnt=0
        # Boar setPeriod on every move (also the first)
        plo=max(0,(lo-lasthi)); phi=max(0,(hi-lastlo))
        b_oldlo=b_tlo if have else 0; b_oldhi=b_thi if have else 0
        b_tlo,b_thi=plo,phi; b_cnt=0; have=True; lastlo,lasthi=lo,hi
    else:
        c_cnt=min(c_cnt+1,3); cd=delay_client(smoothed(c_cnt,c_old,c_tgt))
        b_cnt=min(b_cnt+1,3)
        dlo=min(delay_boar(smoothed(c,b_oldlo,b_tlo)) for c in range(b_cnt,4))
        dhi=max(delay_boar(smoothed(c,b_oldhi,b_thi)) for c in range(b_cnt,4))
        flag = '' if dlo-50<=cd<=dhi else '   <-- client delay outside Boar range'
        print(f"tick {t:5d}: client {cd:4d} ms   Boar [{min(dlo,50):3d}, {dhi:4d}]{flag}")
