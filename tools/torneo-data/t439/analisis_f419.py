# F419: arcos 64 (2.a semilla 49500) contra M=76..84 paso 2. Uso: analisis_f419.py runs.jsonl [t416 runs.jsonl]
import json,sys,statistics as st
def load(p):
    R={}
    for l in open(p):
        r=json.loads(l)
        if r.get('control'): continue
        R.setdefault(r['scenario'],{})[r['seed']]=r
    return R
R=load(sys.argv[1])
def pct(r,s): return 100*r[s]['healthLeft']/r['extra']['hp%s@0'%('Blue' if s=='blue' else 'Red')]
def dc(r,cb): return pct(r,'blue')-pct(r,'red') if cb else pct(r,'red')-pct(r,'blue')
m=st.mean
def se(x): return st.stdev(x)/len(x)**.5
E={}
for M in (76,78,80,82,84):
    X=R[f't439-a64-c64-s{M}']; Y=R[f't439-a64-s{M}-c64']; ss=sorted(set(X)&set(Y))
    E[M]={s:(dc(X[s],True)+dc(Y[s],False))/2 for s in ss}
    e=list(E[M].values()); a=[dc(X[s],True) for s in ss]; b=[dc(Y[s],False) for s in ss]
    wc=100*m([X[s]['winner']=='blue' for s in ss]); wr=100*m([Y[s]['winner']=='red' for s in ss])
    qrc=sum(1 for s in ss if X[s]['extra'].get('act:quickRetarget',0)>0); qrc2=sum(1 for s in ss if Y[s]['extra'].get('act:quickRetarget',0)>0)
    print(f"M={M} n={len(ss)} E {m(e):+.1f}±{se(e):.1f} ({m(e)/se(e):+.1f}EE) Dc c-s {m(a):+.1f}±{se(a):.1f} s-c {m(b):+.1f}±{se(b):.1f} | gana compl {wc:.0f}/{wr:.0f}% "
          f"vivos compl {m([X[s]['blue']['survivors'] for s in ss]):.1f}/{m([Y[s]['red']['survivors'] for s in ss]):.1f} indiv {m([X[s]['red']['survivors'] for s in ss]):.1f}/{m([Y[s]['blue']['survivors'] for s in ss]):.1f} "
          f"seg {m([X[s]['seconds'] for s in ss]):.1f}/{m([Y[s]['seconds'] for s in ss]):.1f} tiros/arq compl {m([X[s]['blue']['shots'] for s in ss])/64:.1f}/{m([Y[s]['red']['shots'] for s in ss])/64:.1f} "
          f"qr>0 {qrc}/{qrc2} timeout {sum(bool(X[s].get('timeout') or Y[s].get('timeout')) for s in ss)}")
    x=X[ss[0]]; y=Y[ss[0]]; print('   start',x['blue']['start'],x['red']['start'],y['blue']['start'],y['red']['start'],{k:v for k,v in x['extra'].items() if k.startswith('kit:')},{k:v for k,v in y['extra'].items() if k.startswith('kit:')})
for a,b in ((76,78),(78,80),(80,82),(82,84)):
    ss=sorted(set(E[a])&set(E[b])); d=[E[b][s]-E[a][s] for s in ss]; print(f"  E{b}-E{a} {m(d):+.1f}±{se(d):.1f}")
Ms=sorted(E); em={M:m(list(E[M].values())) for M in Ms}
for a,b in zip(Ms,Ms[1:]):
    if em[a]>=0>em[b]: print(f"M* = {a+(b-a)*em[a]/(em[a]-em[b]):.2f} factor {(a+(b-a)*em[a]/(em[a]-em[b]))/64:.3f}")
if len(sys.argv)>2:
    P=load(sys.argv[2])
    for M in (76,80,84):
        X=P[f't416-a64-c64-s{M}']; Y=P[f't416-a64-s{M}-c64']; ss=sorted(set(X)&set(Y))
        e=[(dc(X[s],True)+dc(Y[s],False))/2 for s in ss]; d=m(e)-em[M]; z=(se(e)**2+se(list(E[M].values()))**2)**.5
        print(f"  union M={M}: t416 {m(e):+.1f}±{se(e):.1f} vs t439 {em[M]:+.1f}  dif {d:+.1f}±{z:.1f} ({d/z:+.1f}EE) media {(m(e)+em[M])/2:+.1f}")
