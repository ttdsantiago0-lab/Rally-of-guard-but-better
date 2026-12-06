import json,statistics as st
R={}
for l in open('runs.jsonl'):
    r=json.loads(l)
    if r.get('control'): continue
    R.setdefault(r['scenario'][5:],{})[r['seed']]=r
P={}
for l in open('../t427/runs.jsonl'):
    r=json.loads(l)
    if r.get('control'): continue
    P.setdefault(r['scenario'][5:],{})[r['seed']]=r
def pct(r,s): return 100*r[s]['healthLeft']/r['extra']['hp%s@0'%('Blue' if s=='blue' else 'Red')]
def dc(r,cb): return pct(r,'blue')-pct(r,'red') if cb else pct(r,'red')-pct(r,'blue')
def m(v): return st.mean(v), st.stdev(v)/len(v)**.5
def E(D,x,y):
    ss=sorted(set(D[x])&set(D[y])); return {s:(dc(D[x][s],True)+dc(D[y][s],False))/2 for s in ss}
def diff(lbl,a,b):
    ss=sorted(set(a)&set(b)); v=[a[s]-b[s] for s in ss]; x,e=m(v)
    print(f"  Δ {lbl:14s} {x:+6.1f} ± {e:.1f} ({x/e:+.1f} EE)"); return x,e
Ms=[64,68,72,76,80,84]; Es={}
for M in Ms:
    Es[M]=E(R,f'c64-s{M}',f's{M}-c64'); a,e=m(list(Es[M].values()))
    print(f"M={M} n={len(Es[M])} Ē {a:+6.1f} ± {e:.1f}")
    for n,cb in ((f'c64-s{M}',True),(f's{M}-c64',False)):
        rr=list(R[n].values()); w=st.mean([(r['winner']=='blue')==cb for r in rr])*100
        c='blue' if cb else 'red'; i='red' if cb else 'blue'
        kb=sorted({(r['extra'].get('kit:bow'),r['extra'].get('kit:iron_sword')) for r in rr})
        tpa=st.mean([r[c]['shots']/32 for r in rr])
        print(f"   {n:10s} Dc {st.mean([dc(r,cb) for r in rr]):+6.1f} winC {w:3.0f}% vivC {st.mean([r[c]['survivors'] for r in rr]):5.1f} vivI {st.mean([r[i]['survivors'] for r in rr]):5.1f} seg {st.mean([r['seconds'] for r in rr]):4.1f} kitAzul {kb} start {sorted({(r['blue']['start'],r['red']['start']) for r in rr})} to {sum(r['timeout'] for r in rr)} t/aC {tpa:.1f}")
print('vecinos:')
for a,b in zip(Ms,Ms[1:]): diff(f'{b}-{a}',Es[b],Es[a])
p=E(P,'c64aj-s64','s64-c64aj'); a,e=m(list(p.values())); print(f"F407 c64aj vs s64col Ē {a:+.1f} ± {e:.1f}")
diff('64aj/aj - aj/col',Es[64],p)
p2=E(P,'c64-s64aj','s64aj-c64'); diff('64 aj/aj - col/aj',Es[64],p2)
