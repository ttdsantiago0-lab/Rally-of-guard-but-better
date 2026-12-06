# F412: escalera mixto 64 aj, seed 47800; y unión con F409 (t429, seed 41800).
import json,statistics as st
def load(p):
    R={}
    for l in open(p):
        r=json.loads(l)
        if r.get('control'): continue
        R.setdefault(r['scenario'][5:],{})[r['seed']]=r
    return R
R=load('runs.jsonl'); O=load('../t429/runs.jsonl')
def pct(r,s): return 100*r[s]['healthLeft']/r['extra']['hp%s@0'%('Blue' if s=='blue' else 'Red')]
def dc(r,cb): return pct(r,'blue')-pct(r,'red') if cb else pct(r,'red')-pct(r,'blue')
def m(v): return st.mean(v), st.stdev(v)/len(v)**.5
def E(D,x,y):
    ss=sorted(set(D[x])&set(D[y])); return {s:(dc(D[x][s],True)+dc(D[y][s],False))/2 for s in ss}
def diff(lbl,a,b):
    ss=sorted(set(a)&set(b)); v=[a[s]-b[s] for s in ss]; x,e=m(v)
    print(f"  Δ {lbl:14s} {x:+6.1f} ± {e:.1f} ({x/e:+.1f} EE)"); return x,e
def cross(Es):
    Ms=sorted(Es); a=[st.mean(Es[M].values()) for M in Ms]
    for i in range(len(Ms)-1):
        if a[i]>0>=a[i+1]: return Ms[i]+(Ms[i+1]-Ms[i])*a[i]/(a[i]-a[i+1])
Ms=[64,68,72,76,80,84]; Es={}; Eo={}; Eu={}
for M in Ms:
    Es[M]=E(R,f'c64-s{M}',f's{M}-c64'); a,e=m(list(Es[M].values()))
    Eo[M]=E(O,f'c64-s{M}',f's{M}-c64')
    Eu[M]={('n',k):v for k,v in Es[M].items()}; Eu[M].update({('o',k):v for k,v in Eo[M].items()})
    au,eu=m(list(Eu[M].values()))
    print(f"M={M} n={len(Es[M])} Ē {a:+6.1f} ± {e:.1f}   unión n={len(Eu[M])} Ē {au:+6.1f} ± {eu:.1f}")
    for n,cb in ((f'c64-s{M}',True),(f's{M}-c64',False)):
        rr=list(R[n].values()); w=st.mean([(r['winner']=='blue')==cb for r in rr])*100
        c='blue' if cb else 'red'; i='red' if cb else 'blue'
        kb=sorted({(r['extra'].get('kit:bow'),r['extra'].get('kit:iron_sword')) for r in rr})
        qr=st.mean([r['extra'].get('act:quickRetarget',0)>0 for r in rr])*100
        tpa=st.mean([r[c]['shots']/32 for r in rr])
        print(f"   {n:10s} Dc {st.mean([dc(r,cb) for r in rr]):+6.1f} winC {w:3.0f}% vivC {st.mean([r[c]['survivors'] for r in rr]):5.1f} vivI {st.mean([r[i]['survivors'] for r in rr]):5.1f} seg {st.mean([r['seconds'] for r in rr]):4.1f} kitAzul {kb} start {sorted({(r['blue']['start'],r['red']['start']) for r in rr})} to {sum(r['timeout'] for r in rr)} qr>0 {qr:.0f}% t/aC {tpa:.1f}")
print('vecinos F412:')
for a,b in zip(Ms,Ms[1:]): diff(f'{b}-{a}',Es[b],Es[a])
print('vecinos unión:')
for a,b in zip(Ms,Ms[1:]): diff(f'{b}-{a}',Eu[b],Eu[a])
print('F412 - F409 por M (no pareado):')
for M in Ms:
    a,e=m(list(Es[M].values())); b,f=m(list(Eo[M].values())); d=a-b; s=(e*e+f*f)**.5
    print(f"  M={M} {d:+.1f} ± {s:.1f} ({d/s:+.1f} EE)")
print(f"M* F412 {cross(Es):.1f}  F409 {cross(Eo):.1f}  unión {cross(Eu):.1f}")
