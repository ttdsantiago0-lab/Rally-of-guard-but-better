import json,statistics as st
def load(p,k=5):
    D={}
    for l in open(p):
        r=json.loads(l)
        if r.get('control'): continue
        D.setdefault(r['scenario'][k:],{})[r['seed']]=r
    return D
def pct(r,s): return 100*r[s]['healthLeft']/r['extra']['hp%s@0'%('Blue' if s=='blue' else 'Red')]
def dc(r,cb): return pct(r,'blue')-pct(r,'red') if cb else pct(r,'red')-pct(r,'blue')
def m(v): return st.mean(v), st.stdev(v)/len(v)**.5
def E(D,x,y):
    ss=sorted(set(D[x])&set(D[y])); return {s:(dc(D[x][s],True)+dc(D[y][s],False))/2 for s in ss}
Ms=[32,36,40,44,48]
def cross(means):
    for a,b in zip(Ms,Ms[1:]):
        if means[a]>0>=means[b]: return a+(b-a)*means[a]/(means[a]-means[b])
for lbl,paths in (('F414',['runs.jsonl']),('F411',['../t431/runs.jsonl']),('UNION',['runs.jsonl','../t431/runs.jsonl'])):
    Es={M:[] for M in Ms}
    for p in paths:
        R=load(p)
        for M in Ms: Es[M]+=list(E(R,f'c32-s{M}',f's{M}-c32').values())
    print(lbl); means={}
    for M in Ms:
        a,e=m(Es[M]); means[M]=a; print(f"  M={M} n={len(Es[M])} Ē {a:+6.1f} ± {e:.1f} ({a/e:+.1f} EE)")
    if lbl!='UNION':
        for a,b in zip(Ms,Ms[1:]):
            v=[x-y for x,y in zip(Es[b],Es[a])]; x,e=m(v); print(f"   Δ{b}-{a} {x:+.1f} ± {e:.1f} ({x/e:+.1f} EE)")
    c=cross(means); print(f"  M* {c:.2f} factor {c/32:.3f}")
R=load('runs.jsonl')
for M in Ms:
    for n,cb in ((f'c32-s{M}',True),(f's{M}-c32',False)):
        rr=list(R[n].values()); w=st.mean([(r['winner']=='blue')==cb for r in rr])*100
        c='blue' if cb else 'red'; i='red' if cb else 'blue'
        kb=sorted({(r['extra'].get('kit:bow'),r['extra'].get('kit:iron_sword')) for r in rr})
        qr=sum(1 for r in rr if r['extra'].get('act:quickRetarget',0)>0)
        print(f"   {n:10s} Dc {st.mean([dc(r,cb) for r in rr]):+6.1f} winC {w:3.0f}% vivC {st.mean([r[c]['survivors'] for r in rr]):5.1f} vivI {st.mean([r[i]['survivors'] for r in rr]):5.1f} seg {st.mean([r['seconds'] for r in rr]):4.1f} kit {kb} start {sorted({(r['blue']['start'],r['red']['start']) for r in rr})} to {sum(r['timeout'] for r in rr)} qr {qr}/{len(rr)}")
