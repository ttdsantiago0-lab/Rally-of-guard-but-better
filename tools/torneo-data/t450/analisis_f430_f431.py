# F430 (t450, arcos 32 2.a semilla) y F431 (t451, Rally 16 aj contra GV 2.a semilla). Uso: python3 analisis_f430_f431.py (desde tools/torneo-data)
import json,statistics as st,random
def load(p):
    R={}
    for l in open(p):
        r=json.loads(l)
        if r.get('control'): continue
        R.setdefault(r['scenario'],{})[r['seed']]=r
    return R
def pct(r,s): return 100*r[s]['healthLeft']/r['extra']['hp%s@0'%('Blue' if s=='blue' else 'Red')]
m=st.mean
def se(v): return st.stdev(v)/len(v)**.5
def ladder(R,Ms,cs,sc,base,qrcheck=True):
    E={}
    for M in Ms:
        X=R[cs(M)]; Y=R[sc(M)]; ss=sorted(set(X)&set(Y))
        a=[pct(X[s],'blue')-pct(X[s],'red') for s in ss]; b=[pct(Y[s],'red')-pct(Y[s],'blue') for s in ss]
        e=[(x+y)/2 for x,y in zip(a,b)]; E[M]=dict(zip(ss,e))
        w=100*m([X[s]['winner']=='blue' for s in ss]+[Y[s]['winner']=='red' for s in ss])
        vc=m([X[s]['blue']['survivors'] for s in ss]+[Y[s]['red']['survivors'] for s in ss])
        vi=m([X[s]['red']['survivors'] for s in ss]+[Y[s]['blue']['survivors'] for s in ss])
        sec=m([r['seconds'] for r in list(X.values())+list(Y.values())]); to=sum(r['timeout'] for r in list(X.values())+list(Y.values()))
        st0=sorted({(r['blue']['start'],r['red']['start']) for r in X.values()})+sorted({(r['blue']['start'],r['red']['start']) for r in Y.values()})
        kits=sorted({tuple(sorted((k,v) for k,v in r['extra'].items() if k.startswith('kit:'))) for r in list(X.values())+list(Y.values())})
        qr=sum(1 for s in ss if X[s]['extra'].get('act:quickRetarget',0)>0)
        dmg=min(min(r['blue']['damage'],r['red']['damage']) for r in list(X.values())+list(Y.values()))
        print(f"M={M} n={len(ss)} gana {w:.0f}% vivos {vc:.1f}/{vi:.1f} Dc cs {m(a):+.1f} sc {m(b):+.1f} E {m(e):+.1f}±{se(e):.1f} ({m(e)/se(e):+.1f}EE) s {sec:.1f} to {to} start {st0} qr>0 {qr}/{len(ss)} dmgmin {dmg:.0f}\n    kits {kits[:3]}")
    print(' vecinos:')
    for a,b in zip(Ms,Ms[1:]):
        ss=sorted(set(E[a])&set(E[b])); v=[E[b][s]-E[a][s] for s in ss]; print(f"  {b}-{a} {m(v):+.1f} ± {se(v):.1f} ({m(v)/se(v):+.1f} EE)")
    return E
def cruce(Ms,f):
    for a,b in zip(Ms,Ms[1:]):
        ea=f(a); eb=f(b)
        if ea>0>=eb: return a+(b-a)*ea/(ea-eb)
def report(Ms,E,base):
    x=cruce(Ms,lambda M:m(list(E[M].values()))); random.seed(1); bs=[]
    for _ in range(2000):
        smp={M:[random.choice(list(E[M].values())) for _ in E[M]] for M in Ms}
        y=cruce(Ms,lambda M:m(smp[M]))
        if y: bs.append(y)
    bs.sort(); print(f" M*={x:.2f} factor {x/base:.3f} bootstrap sd {st.stdev(bs):.2f} 90% {bs[int(.05*len(bs))]:.1f}-{bs[int(.95*len(bs))]:.1f}")
    return x
print('== F430 t450'); R=load('t450/runs.jsonl'); Ms=[36,40,44,48]
E450=ladder(R,Ms,lambda M:f't450-a32-c32-s{M}',lambda M:f't450-a32-s{M}-c32',32); x450=report(Ms,E450,32)
# union con seed 42900: t411 (36,40) + t413 (44,48)
P=load('t411/runs.jsonl'); Q=load('t413/runs.jsonl'); Eold={}
for M,(S,pre) in {36:(P,'t411'),40:(P,'t411'),44:(Q,'t413'),48:(Q,'t413')}.items():
    X=S.get(f'{pre}-a32-c32-s{M}'); Y=S.get(f'{pre}-a32-s{M}-c32')
    if not X: print('falta',pre,M); continue
    ss=sorted(set(X)&set(Y)); Eold[M]={('o',s):((pct(X[s],'blue')-pct(X[s],'red'))+(pct(Y[s],'red')-pct(Y[s],'blue')))/2 for s in ss}
    print(f" seed42900 M={M} E {m(list(Eold[M].values())):+.1f} n={len(ss)}")
U={M:{**Eold.get(M,{}),**E450[M]} for M in Ms}; print(' union'); report(Ms,U,32)
for M in Ms: print(f"  M={M} union E {m(list(U[M].values())):+.1f}±{se(list(U[M].values())):.1f} n={len(U[M])}; dif semillas {m(list(E450[M].values()))-m(list(Eold[M].values())):+.1f}±{(se(list(E450[M].values()))**2+se(list(Eold[M].values()))**2)**.5:.1f}")
print('== F431 t451'); R=load('t451/runs.jsonl'); Ms=[16,20,24,28,32]
E451=ladder(R,Ms,lambda M:f't451-r16-gv{M}',lambda M:f't451-gv{M}-r16',16); report(Ms,E451,16)
P=load('t449/runs.jsonl'); Eold={}
for M in Ms:
    X=P[f't449-r16-gv{M}']; Y=P[f't449-gv{M}-r16']; ss=sorted(set(X)&set(Y))
    Eold[M]={('o',s):((pct(X[s],'blue')-pct(X[s],'red'))+(pct(Y[s],'red')-pct(Y[s],'blue')))/2 for s in ss}
U={M:{**Eold[M],**E451[M]} for M in Ms}; print(' union'); report(Ms,U,16)
for M in Ms: print(f"  M={M} union E {m(list(U[M].values())):+.1f}±{se(list(U[M].values())):.1f} n={len(U[M])}; dif semillas {m(list(E451[M].values()))-m(list(Eold[M].values())):+.1f}±{(se(list(E451[M].values()))**2+se(list(Eold[M].values()))**2)**.5:.1f}")
# GV orders 0 check
bad=[(sc,s) for sc,D in R.items() for s,r in D.items() if (r['red']['orders'] if '-r16-' in sc else r['blue']['orders'])>0]
print(' GV con orders>0:',len(bad))
