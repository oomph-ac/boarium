# Usage: cmp3.py <B's cmp.txt> <B's tip results> <new tip results>: per case and config, base (from cmp.txt), B's tip and the new tip.
# on: passed/attacks fFlags; off: fFlags/attacks. Marks honest rows where the new tip is worse than base, and rows that changed from B's tip.
import sys,re
def load(p):
    d={}
    for l in open(p,encoding='utf-8',errors='replace'):
        m=re.match(r'RevB38(\w+?)V(\d+)(On|Off)Test (\d+) (on|off) (\S+) (.*)',l)
        if not m: continue
        kind,ver,_,_,mode,name,rest=m.groups()
        kv=dict(re.findall(r'(\w+)=(-?[\d.]+)',rest))
        m2=re.search(r'srcs=\{([^}]*)\}',rest)
        kv['src']=m2.group(1) if m2 else ''
        d[(kind,name,ver,mode)]=kv
    return d
base={}
for l in open(sys.argv[1],encoding='utf-8'):
    l=l.strip()
    if l.startswith('WORSE '): l=l[6:]
    m=re.match(r'(\w+) (\S+) (\d+) (on|off) \| (.*?) \| (.*)$',l)
    if not m: continue
    kind,name,ver,mode,b,_=m.groups()
    base[(kind,name,ver,mode)]=b
t,n=load(sys.argv[2]),load(sys.argv[3])
def honest(k):
    if k[0] in ('Honest','R3b') or k[0]=='Cheat' and k[1]=='riding': return True
    if k[0]=='R3' and not re.match(r'(hold|upStall140|ramp|far|back)',k[1]): return True
    return False
def fmt(kv,mode):
    if kv is None: return '-'
    return (f"{kv['passed']}/{kv['attacks']} f{kv['reachFlags']}" if mode=='on' else f"f{kv['reachFlags']}/{kv['attacks']}")+(f" [{kv['src']}]" if kv['src'] else '')
worse=changed=0
for k in sorted(set(t)|set(n)):
    b=base.get(k,'-'); o=fmt(t.get(k),k[3]); x=fmt(n.get(k),k[3])
    mark=''
    kn=n.get(k)
    if kn and honest(k) and b!='-':
        if k[3]=='on':
            bp,ba=map(int,re.match(r'(\d+)/(\d+)',b).groups())
            if (int(kn['attacks'])-int(kn['passed']))-(ba-bp)>2: mark='WORSE '
        else:
            bf=int(re.match(r'f(\d+)',b).group(1))
            if int(kn['reachFlags'])>bf: mark='WORSE '
    if o.split(' [')[0]!=x.split(' [')[0]: mark+='CHG '
    worse+=mark.startswith('WORSE'); changed+='CHG' in mark
    print(f"{mark}{' '.join(k)} | base {b} | B-tip {o} | new {x}")
print('honest rows worse than base:',worse,' rows changed from B tip:',changed)
