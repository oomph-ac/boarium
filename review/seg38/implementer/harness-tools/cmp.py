# Usage: cmp.py <base results> <tip results>: per case and config, base vs tip. on: passed/attacks; off: flags (tip sources). Marks rows where tip is worse
# for an honest case (fewer passed with mitigations on by more than 2, or more off-mode flags, or any non-BASE off-mode flag).
import sys,re,collections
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
b,t=load(sys.argv[1]),load(sys.argv[2])
honestKinds={'Honest'}
def honest(k):
    if k[0] in ('Honest','R3b') or k[0]=='Cheat' and k[1]=='riding': return True
    if k[0]=='R3' and not re.match(r'(hold|upStall140|ramp|far|back)',k[1]): return True
    return False
worse=[]
for k in sorted(t):
    kb=b.get(k); kt=t[k]
    if kb is None: print(*k,'| base - | tip',kt.get('passed'),'/',kt.get('attacks'),'f',kt.get('reachFlags'),kt['src']); continue
    if k[3]=='on':
        s=f"{kb['passed']}/{kb['attacks']} f{kb['reachFlags']} | {kt['passed']}/{kt['attacks']} f{kt['reachFlags']} [{kt['src']}]"
        bad=honest(k) and (int(kt['attacks'])-int(kt['passed']))-(int(kb['attacks'])-int(kb['passed']))>2
    else:
        s=f"f{kb['reachFlags']}/{kb['attacks']} | f{kt['reachFlags']}/{kt['attacks']} [{kt['src']}]"
        nb=[x for x in re.findall(r'(\w+)=(\d+)',kt['src']) if x[0]!='BASE' and int(x[1])>0]
        bad=honest(k) and (int(kt['reachFlags'])>int(kb['reachFlags']) or nb)
    print(('WORSE ' if bad else '')+' '.join(k),'|',s)
    if bad: worse.append(k)
print('honest rows worse than base:',len(worse))
