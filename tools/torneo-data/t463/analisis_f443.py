import json,statistics as st
def load(p,k=5):
    D={}
    for l in open(p):
        r=json.loads(l)
        if r.get('control'): continue
        D.setdefault(r['scenario'][k:],{})[r['seed']]=r
    return D
R=load('runs.jsonl')
def pct(r,s): return 100*r[s]['healthLeft']/r['extra']['hp%s@0'%('Blue' if s=='blue' else 'Red')]
def dc(r,cb): return pct(r,'blue')-pct(r,'red') if cb else pct(r,'red')-pct(r,'blue')
def m(v): return st.mean(v), st.stdev(v)/len(v)**.5
def E(x,y):
    ss=sorted(set(R[x])&set(R[y])); return {s:(dc(R[x][s],True)+dc(R[y][s],False))/2 for s in ss}
Ms=[8,10,12]; Es={}
for M in Ms:
    Es[M]=E(f'c8-s{M}',f's{M}-c8'); a,e=m(list(Es[M].values()))
    print(f"M={M} n={len(Es[M])} Ē {a:+6.1f} ± {e:.1f} ({a/e:+.1f} EE)")
    for n,cb in ((f'c8-s{M}',True),(f's{M}-c8',False)):
        rr=list(R[n].values()); w=st.mean([(r['winner']=='blue')==cb for r in rr])*100
        c='blue' if cb else 'red'; i='red' if cb else 'blue'
        kb=sorted({(r['extra'].get('kit:bow'),r['extra'].get('kit:iron_sword')) for r in rr})
        qr=sum(1 for r in rr if r['extra'].get('act:quickRetarget',0)>0)
        print(f"   {n:9s} Dc {st.mean([dc(r,cb) for r in rr]):+6.1f} winC {w:3.0f}% vivC {st.mean([r[c]['survivors'] for r in rr]):4.1f} vivI {st.mean([r[i]['survivors'] for r in rr]):4.1f} seg {st.mean([r['seconds'] for r in rr]):4.1f} kitAzul {kb} start {sorted({(r['blue']['start'],r['red']['start']) for r in rr})} to {sum(r['timeout'] for r in rr)} qr {qr}/{len(rr)}")
print('vecinos:')
for a,b in zip(Ms,Ms[1:]):
    ss=sorted(set(Es[a])&set(Es[b])); x,e=m([Es[b][s]-Es[a][s] for s in ss]); print(f"  {b}-{a} {x:+.1f} ± {e:.1f} ({x/e:+.1f} EE)")
for a,b in zip(Ms,Ms[1:]):
    ea=st.mean(Es[a].values()); eb=st.mean(Es[b].values())
    if ea>0>=eb: print('M* =',a+(b-a)*ea/(ea-eb), 'factor', (a+(b-a)*ea/(ea-eb))/8)
# union con F441 (seed 53500): Es indexado por semilla, distintas semillas
import os
R2=load('../t461/runs.jsonl'); R1=R
R=R2; U={}
for M in Ms:
    e2=E(f'c8-s{M}',f's{M}-c8'); u=list(Es[M].values())+list(e2.values()); a,e=m(u); U[M]=a
    print(f"union M={M} n={len(u)} Ē {a:+6.1f} ± {e:.1f} ({a/e:+.1f} EE)")
for a,b in zip(Ms,Ms[1:]):
    if U[a]>0>=U[b]: x=a+(b-a)*U[a]/(U[a]-U[b]); print('union M* =',x,'factor',x/8)
