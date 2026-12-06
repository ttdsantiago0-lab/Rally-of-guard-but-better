import json,statistics as S
from collections import defaultdict
def load(p):
    rows=defaultdict(list)
    for l in open(p):
        if not l.strip(): continue
        r=json.loads(l)
        if not r.get('control'): rows[r['scenario']].append(r)
    return rows
def m(v):
    v=list(v); return (S.mean(v), S.stdev(v)/len(v)**.5 if len(v)>1 else 0) if v else (float('nan'),0)
def get(r,k):
    if callable(k): return k(r)
    if '.' in k and k.split('.')[0] in ('blue','red') and k.split('.')[1] in r[k.split('.')[0]]: a,b=k.split('.'); return r[a][b]
    if k in r: return r[k]
    return r['extra'].get(k,0)
def pair(a,b,k,name=''):
    A={(r['seed'],r['rep']):get(r,k) for r in a}; B={(r['seed'],r['rep']):get(r,k) for r in b}
    keys=[x for x in A if x in B]
    if len(keys)<len(A):
        A={r['seed']:get(r,k) for r in a}; B={r['seed']:get(r,k) for r in b}; keys=[x for x in A if x in B]
    d=[A[x]-B[x] for x in keys]; mm,se=m(d)
    print(f'  {name or k}: n={len(d)} d={mm:+.2f} se={se:.2f} z={mm/se if se else 0:.1f}')
    return mm,se
def tab(rows,keys):
    for s,rs in sorted(rows.items()):
        out=[f'{s} n={len(rs)} win={100*sum(r["winner"]=="blue" for r in rs)/len(rs):.0f}% to={sum(r["timeout"] for r in rs)}']
        for k in keys:
            v=[get(r,k) for r in rs]; out.append(f'{k if isinstance(k,str) else "f"}={S.mean(v):.2f}')
        print(' '.join(out))
