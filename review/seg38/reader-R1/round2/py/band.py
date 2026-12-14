import sys,re,math
L=open(sys.argv[1],encoding='utf-8').read().splitlines()
held=set(int(x) for x in L[0].split()[1:])
rows=[];att={}
cur=None
for l in L[1:]:
    m=re.search(r't=(\d+) tick=(\d+) client shown=\(([-\d.]+),([-\d.]+)\).*boar cur=\(([-\d.]+),([-\d.]+)\).*shown=(\d+|null)(?: x=\[([-\d.]+),([-\d.]+)\] z=\[([-\d.]+),([-\d.]+)\])?',l)
    if m:
        g=m.groups(); cur=dict(t=int(g[0]),k=int(g[1]),sx=float(g[2]),sz=float(g[3]),bx=float(g[4]),bz=float(g[5]),band=None if g[6]=='null' else tuple(map(float,g[7:11])),att=[])
        rows.append(cur); continue
    m=re.search(r'attack (\d+) aim=\(([-\d.]+),([-\d.]+)\) age=(\d+)',l)
    if m: cur['att'].append((int(m.group(1)),float(m.group(2)),float(m.group(3)),int(m.group(4))))
R=3.4
def ang(x,z): return math.atan2(z,x)
def arc(a,b):
    d=a-b
    while d>math.pi: d-=2*math.pi
    while d<-math.pi: d+=2*math.pi
    return d*R
out=[]
for i in range(1,len(rows)):
    r=rows[i]; p=rows[i-1]
    if not r['band']: continue
    x0,x1,z0,z1=r['band']
    th=ang(p['sx'],p['sz'])  # honest after tick k-1
    t=(-math.sin(th),math.cos(th))
    # band support backwards (-t) and forwards (+t) of AABB corners, minus honest_{k-1}
    cs=[(x,z) for x in (x0,x1) for z in (z0,z1)]
    back=max(-( (cx-p['sx'])*t[0]+(cz-p['sz'])*t[1]) for cx,cz in cs)
    fwd=max(((cx-p['sx'])*t[0]+(cz-p['sz'])*t[1]) for cx,cz in cs)
    lag_srv=arc(ang(r['bx'],r['bz']),th)
    for a in r['att']:
        idx,ax,az,age=a
        aim_behind=-arc(ang(ax,az),th)   # aim centre behind honest_{k-1}, along arc
        # corner of aim box nearest origin
        cx=ax-0.45*math.copysign(1,ax); cz=az-0.45*math.copysign(1,az)
        corner_behind=-((cx-p['sx'])*t[0]+(cz-p['sz'])*t[1])
        out.append((idx, idx not in held, round(math.degrees(ang(ax,az))%360), round(aim_behind,3), round(corner_behind,3), round(back,3), round(fwd,3), age))
print("idx pass aimDeg aimBehindHonest(k-1) cornerBehind bandBack bandFwd age")
for o in out: print(*o)
P=[o for o in out if o[1]];H=[o for o in out if not o[1]]
import statistics as s
print('bandBack mean %.3f min %.3f max %.3f' % (s.mean(o[5] for o in out), min(o[5] for o in out), max(o[5] for o in out)))
print('aimBehind mean %.3f' % s.mean(o[3] for o in out))
