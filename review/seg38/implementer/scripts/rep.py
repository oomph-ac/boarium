# Usage: rep.py <file> <pairs.py>: applies the (old, new) pairs in REPS from pairs.py, each exactly once, keeping the file's line endings.
import sys
p=sys.argv[1]
s=open(p,newline='').read()
nl='\r\n' if '\r\n' in s else '\n'
s=s.replace('\r\n','\n')
ns={}
exec(open(sys.argv[2]).read(),ns)
for a,b in ns['REPS']:
    assert s.count(a)==1,(s.count(a),a[:200])
    s=s.replace(a,b)
open(p,'w',newline='').write(s.replace('\n',nl))
print('ok',p)
