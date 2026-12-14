# Usage: cmpw.py <B results> <new results> [base results]: R5 width and spam rows side by side (width: trustedMoving/allMoving behindView, ahead, out, outN;
# spam and others: passed/attacks and flags).
import sys,re
def load(p):
    d={}
    for l in open(p,encoding='utf-8',errors='replace'):
        m=re.match(r'(RevB38R5\w*?)(?:V2225(On|Off))?Test (\d+) (on|off) (\S+) (.*)',l)
        if not m: continue
        cls,_,_,mode,name,rest=m.groups()
        d[(cls.replace('RevB38',''),name,mode)]=rest
    return d
def short(rest):
    kv=dict(re.findall(r'\b(attacks|passed|reachFlags|maxPassedDist)=(-?[\d.]+)',rest))
    s=f"{kv.get('passed')}/{kv.get('attacks')} f{kv.get('reachFlags')} maxPassed={kv.get('maxPassedDist')}"
    for g in ('trustedMoving','allMoving','trustedStopped'):
        m=re.search(g+r'\{n=(\d+) behindView=(\S+) ahead=(\S+) behindNewest=\S+ len=\S+ perp=\S+ out=(\S+) outN=(\d+)\}',rest)
        if m: s+=f" {g[:-6] if g!='trustedStopped' else 'tStop'}(bV={m.group(2)} ah={m.group(3)} out={m.group(4)} n={m.group(5)})"
    m=re.search(r'convergeMsTrusted=(\S+)',rest)
    if m: s+=f" conv={m.group(1)}"
    m=re.search(r'srcs=\{([^}]*)\}',rest)
    if m and m.group(1): s+=f" [{m.group(1)}]"
    return s
a,b=load(sys.argv[1]),load(sys.argv[2]); c=load(sys.argv[3]) if len(sys.argv)>3 else {}
for k in sorted(set(a)|set(b)):
    print(' '.join(k)); 
    if k in c: print('   base ',short(c[k]))
    print('   B-tip',short(a[k]) if k in a else '-'); print('   new  ',short(b[k]) if k in b else '-')
