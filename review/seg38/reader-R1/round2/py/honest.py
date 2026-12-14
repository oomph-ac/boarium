import sys,re,math
L=open(sys.argv[1],encoding='utf-8').read().splitlines()
held=set(int(x) for x in L[0].split()[1:])
rows=[];cur=None
for l in L[1:]:
    m=re.search(r't=(\d+) tick=(\d+) client shown=\(([-\d.]+),([-\d.]+)\).*boar cur=\(([-\d.]+),([-\d.]+)\) prev=\(([-\d.]+),([-\d.]+)\).*shown=(\d+|null)(?: x=\[([-\d.]+),([-\d.]+)\] z=\[([-\d.]+),([-\d.]+)\])?',l)
    if m:
        g=m.groups(); cur=dict(sx=float(g[2]),sz=float(g[3]),bx=float(g[4]),bz=float(g[5]),att=[]); rows.append(cur); continue
    m=re.search(r'attack (\d+) aim=\(([-\d.]+),([-\d.]+)\) age=(\d+)',l)
    if m: cur['att'].append((int(m.group(1)),float(m.group(2)),float(m.group(3))))
EYE=(0,1.62,0)
def hit(box,d):
    # slab test, ray from EYE dir d (unit), returns t or None
    t0,t1=0,1e9
    for i in range(3):
        o=EYE[i]; lo,hi=box[i]
        if abs(d[i])<1e-12:
            if o<lo or o>hi: return None
        else:
            a=(lo-o)/d[i]; b=(hi-o)/d[i]
            if a>b: a,b=b,a
            t0=max(t0,a); t1=min(t1,b)
            if t0>t1: return None
    return t0
def box(x,z,e=0.55): return ((x-e,x+e),(-0.1,1.4),(z-e,z+e))
cnt={}
for i in range(1,len(rows)):
    r=rows[i];p=rows[i-1]
    for idx,ax,az in r['att']:
        cx=max(min(0,ax+0.45),ax-0.45); cz=max(min(0,az+0.45),az-0.45); cy=1.3
        v=(cx,cy-1.62,cz); n=math.sqrt(sum(c*c for c in v)); d=tuple(c/n for c in v)
        def ok(b):
            t=hit(b,d); return t is not None and t<=3.0
        hk1=ok(box(p['sx'],p['sz'])); hk=ok(box(r['sx'],r['sz']))
        nx=rows[i+1] if i+1<len(rows) else r; base=ok(box(r['bx'],r['bz'])) or ok(box(nx['bx'],nx['bz']))
        key=(idx not in held, hk1, hk, base)
        cnt[key]=cnt.get(key,0)+1
print("passed, honest(k-1) box hit, honest(k) box hit, base boxes hit -> count")
for k,v in sorted(cnt.items()): print(k,v)
