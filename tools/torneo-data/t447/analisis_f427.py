import json,statistics as st
def load(p,k=5):
    D={}
    for l in open(p):
        r=json.loads(l)
        if r.get('control'): continue
        D.setdefault(r['scenario'][k:],{})[r['seed']]=r
    return D
R=load('runs.jsonl'); P=load('../t409/runs.jsonl')
def pct(r,s): return 100*r[s]['healthLeft']/r['extra']['hp%s@0'%('Blue' if s=='blue' else 'Red')]
def dc(r,cb): return pct(r,'blue')-pct(r,'red') if cb else pct(r,'red')-pct(r,'blue')
def m(v): return st.mean(v), st.stdev(v)/len(v)**.5
def E(D,x,y):
    ss=sorted(set(D[x])&set(D[y])); return {s:(dc(D[x][s],True)+dc(D[y][s],False))/2 for s in ss}
def diff(lbl,a,b):
    ss=sorted(set(a)&set(b)); v=[a[s]-b[s] for s in ss]; x,e=m(v)
    print(f"  Δ {lbl:14s} {x:+6.1f} ± {e:.1f} ({x/e:+.1f} EE) n={len(ss)}"); return x,e
Ms=[16,18,20,22]; Es={}
for M in Ms:
    Es[M]=E(R,f'c16-s{M}',f's{M}-c16'); a,e=m(list(Es[M].values()))
    print(f"M={M} n={len(Es[M])} Ē {a:+6.1f} ± {e:.1f} ({a/e:+.1f} EE)")
    for n,cb in ((f'c16-s{M}',True),(f's{M}-c16',False)):
        rr=list(R[n].values()); w=st.mean([(r['winner']=='blue')==cb for r in rr])*100
        c='blue' if cb else 'red'; i='red' if cb else 'blue'
        kb=sorted({(r['extra'].get('kit:bow'),r['extra'].get('kit:iron_sword')) for r in rr})
        qr=sum(1 for r in rr if r['extra'].get('act:quickRetarget',0)>0)
        print(f"   {n:10s} Dc {st.mean([dc(r,cb) for r in rr]):+6.1f} winC {w:3.0f}% vivC {st.mean([r[c]['survivors'] for r in rr]):5.1f} vivI {st.mean([r[i]['survivors'] for r in rr]):5.1f} seg {st.mean([r['seconds'] for r in rr]):4.1f} kitAzul {kb} start {sorted({(r['blue']['start'],r['red']['start']) for r in rr})} to {sum(r['timeout'] for r in rr)} t/aC {st.mean([r[c]['shots']/8 for r in rr]):.1f} qr {qr}/{len(rr)}")
print('vecinos:')
for a,b in zip(Ms,Ms[1:]): diff(f'{b}-{a}',Es[b],Es[a])
print('contra F389 (t409):')
for M in (18,20,22):
    p=E(P,f'c16-s{M}',f's{M}-c16'); a,e=m(list(p.values())); print(f" t409 M={M} Ē {a:+.1f} ± {e:.1f}")
    diff(f'aj-col {M}',Es[M],p)
Q=load('../t406/runs.jsonl')
if 'c16-s16' in Q:
    p=E(Q,'c16-s16','s16-c16'); a,e=m(list(p.values())); print(f" t406 M=16 Ē {a:+.1f} ± {e:.1f}"); diff('aj-t406 16',Es[16],p)
# cruce interpolado
for a,b in zip(Ms,Ms[1:]):
    ea=st.mean(Es[a].values()); eb=st.mean(Es[b].values())
    if ea>0>=eb: print('M* =',a+(b-a)*ea/(ea-eb))
p=E(Q,'m16-c16-s16','m16-s16-c16'); a,e=m(list(p.values())); print(f" t406 M=16 (F389 base) Ē {a:+.1f} ± {e:.1f}"); diff('aj-t406 16',Es[16],p)
