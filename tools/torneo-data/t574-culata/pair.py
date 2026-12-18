import json,sys,math,re
def load(paths):
    rows=[]
    for p in paths:
        for l in open(p):
            r=json.loads(l)
            if r.get('control'): continue
            rows.append(r)
    return rows
def get(r,k):
    if k.startswith('x:'): return r['extra'].get(k[2:],0.0)
    if k=='win': return 1.0 if r['winner']=='blue' else 0.0
    if '.' in k:
        a,b=k.split('.'); return r[a][b]
    return r[k]
def ms(v):
    n=len(v); m=sum(v)/n
    sd=math.sqrt(sum((x-m)**2 for x in v)/(n-1)) if n>1 else 0
    return m, sd/math.sqrt(n)
paths=sys.argv[1].split(','); A=sys.argv[2]; B=sys.argv[3]; keys=sys.argv[4].split(',')
rows=load(paths)
ka={(r['seed'],r['rep']):r for r in rows if r['scenario']==A}
kb={(r['seed'],r['rep']):r for r in rows if r['scenario']==B}
common=sorted(set(ka)&set(kb))
print(f"{A} vs {B}: n={len(common)} (a={len(ka)}, b={len(kb)})")
for k in keys:
    a=[get(ka[c],k) for c in common]; b=[get(kb[c],k) for c in common]
    d=[x-y for x,y in zip(a,b)]
    ma,ea=ms(a); mb,eb=ms(b); md,ed=ms(d)
    z=md/ed if ed>0 else float('nan')
    print(f"  {k:28s} A {ma:9.3f}±{ea:.3f}  B {mb:9.3f}±{eb:.3f}  Δ {md:+.3f}±{ed:.3f} z={z:+.2f}")
