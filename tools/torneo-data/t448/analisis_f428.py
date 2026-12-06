import json,statistics as st
def load(p,k=5):
    D={}
    for l in open(p):
        r=json.loads(l)
        if r.get('control'): continue
        D.setdefault(r['scenario'][k:],{})[r['seed']]=r
    return D
R=load('runs.jsonl'); P=load('../t447/runs.jsonl')
def pct(r,s): return 100*r[s]['healthLeft']/r['extra']['hp%s@0'%('Blue' if s=='blue' else 'Red')]
def dc(r,cb): return pct(r,'blue')-pct(r,'red') if cb else pct(r,'red')-pct(r,'blue')
def m(v): return st.mean(v), st.stdev(v)/len(v)**.5
def E(D,x,y):
    ss=sorted(set(D[x])&set(D[y])); return {s:(dc(D[x][s],True)+dc(D[y][s],False))/2 for s in ss}
def diff(lbl,a,b):
    ss=sorted(set(a)&set(b)); v=[a[s]-b[s] for s in ss]; x,e=m(v)
    print(f"  Δ {lbl:14s} {x:+6.1f} ± {e:.1f} ({x/e:+.1f} EE) n={len(ss)}"); return x,e
def two(lbl,a,b):
    x1,e1=m(list(a.values())); x2,e2=m(list(b.values())); e=(e1**2+e2**2)**.5
    print(f"  dos muestras {lbl:8s} {x1-x2:+6.1f} ± {e:.1f} ({(x1-x2)/e:+.1f} EE)")
Ms=[16,18,20,22]; Es={}; Ps={}; U={}
for M in Ms:
    Es[M]=E(R,f'c16-s{M}',f's{M}-c16'); a,e=m(list(Es[M].values()))
    Ps[M]=E(P,f'c16-s{M}',f's{M}-c16'); U[M]=list(Es[M].values())+list(Ps[M].values()); ua,ue=m(U[M])
    print(f"M={M} n={len(Es[M])} Ē {a:+6.1f} ± {e:.1f} ({a/e:+.1f} EE)   unión n={len(U[M])} {ua:+.1f} ± {ue:.1f}")
    for n,cb in ((f'c16-s{M}',True),(f's{M}-c16',False)):
        rr=list(R[n].values()); w=st.mean([(r['winner']=='blue')==cb for r in rr])*100
        c='blue' if cb else 'red'; i='red' if cb else 'blue'
        kb=sorted({(r['extra'].get('kit:bow'),r['extra'].get('kit:iron_sword')) for r in rr})
        qr=sum(1 for r in rr if r['extra'].get('act:quickRetarget',0)>0)
        print(f"   {n:10s} Dc {st.mean([dc(r,cb) for r in rr]):+6.1f} winC {w:3.0f}% vivC {st.mean([r[c]['survivors'] for r in rr]):5.1f} vivI {st.mean([r[i]['survivors'] for r in rr]):5.1f} seg {st.mean([r['seconds'] for r in rr]):4.1f} kitAzul {kb} start {sorted({(r['blue']['start'],r['red']['start']) for r in rr})} to {sum(r['timeout'] for r in rr)} qr {qr}/{len(rr)}")
    two(f'vs F427 {M}',Es[M],Ps[M])
print('vecinos:')
for a,b in zip(Ms,Ms[1:]): diff(f'{b}-{a}',Es[b],Es[a])
def cruce(f):
    for a,b in zip(Ms,Ms[1:]):
        ea=f(a); eb=f(b)
        if ea>0>=eb: return a+(b-a)*ea/(ea-eb)
print('M* este lote', cruce(lambda M: st.mean(Es[M].values())))
print('M* F427', cruce(lambda M: st.mean(Ps[M].values())))
print('M* unión', cruce(lambda M: st.mean(U[M])))
# bootstrap EE de M*
import random; random.seed(1); bs=[]
for _ in range(2000):
    def f(M,_c={}):
        return 0
    smp={M:[random.choice(U[M]) for _ in U[M]] for M in Ms}
    x=cruce(lambda M: st.mean(smp[M]))
    if x: bs.append(x)
print('bootstrap M* unión sd', st.stdev(bs), len(bs))
