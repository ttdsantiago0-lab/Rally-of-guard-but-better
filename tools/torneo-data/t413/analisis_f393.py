# F393: arcos 32 (defecto, quickRetarget) contra M=44,48. Uso: analisis_f393.py runs.jsonl [t411/runs.jsonl]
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
for M in (44,48):
    X=R[f't413-a32-c32-s{M}']; Y=R[f't413-a32-s{M}-c32']; ss=sorted(set(X)&set(Y))
    E[M]={s:(dc(X[s],True)+dc(Y[s],False))/2 for s in ss}
    e=list(E[M].values()); a=[dc(X[s],True) for s in ss]; b=[dc(Y[s],False) for s in ss]
    wc=100*m([X[s]['winner']=='blue' for s in ss]); wr=100*m([Y[s]['winner']=='red' for s in ss])
    qrc=sum(1 for s in ss if X[s]['extra'].get('act:quickRetarget',0)>0); qmean=m([X[s]['extra'].get('act:quickRetarget',0) for s in ss])
    print(f"M={M} n={len(ss)} E {m(e):+.1f}±{se(e):.1f} ({m(e)/se(e):+.1f}EE) Dc c-s {m(a):+.1f} s-c {m(b):+.1f} | gana compl {wc:.0f}/{wr:.0f}% "
          f"vivos compl {m([X[s]['blue']['survivors'] for s in ss]):.1f}/{m([Y[s]['red']['survivors'] for s in ss]):.1f} indiv {m([X[s]['red']['survivors'] for s in ss]):.1f}/{m([Y[s]['blue']['survivors'] for s in ss]):.1f} "
          f"seg {m([X[s]['seconds'] for s in ss]):.1f}/{m([Y[s]['seconds'] for s in ss]):.1f} tiros/arq compl {m([X[s]['blue']['shots'] for s in ss])/32:.1f}/{m([Y[s]['red']['shots'] for s in ss])/32:.1f} "
          f"iframeHits {m([X[s]['extra'].get('iframeHits',0) for s in ss]):.0f}/{m([Y[s]['extra'].get('iframeHitsRed',0) for s in ss]):.0f} qr>0 {qrc}/{len(ss)} qr̄ {qmean:.1f} timeout {sum(bool(X[s]['timeout'] or Y[s]['timeout']) for s in ss)}")
    x=X[ss[0]]; y=Y[ss[0]]; print('   start',x['blue']['start'],x['red']['start'],y['blue']['start'],y['red']['start'],{k:v for k,v in x['extra'].items() if k.startswith('kit:')},{k:v for k,v in y['extra'].items() if k.startswith('kit:')})
if len(sys.argv)>2:
    P=load(sys.argv[2]); X=P['t411-a32-c32-s40']; Y=P['t411-a32-s40-c32']
    E40={s:(dc(X[s],True)+dc(Y[s],False))/2 for s in set(X)&set(Y)}
    e40=m(E40.values()); print(f"E40 {e40:+.1f} (t411)")
    for M in (44,48):
        ss=sorted(set(E40)&set(E[M])); d=[E[M][s]-E40[s] for s in ss]
        print(f"  E{M}-E40 {m(d):+.1f}±{se(d):.1f} n={len(ss)}")
    e44=m(E[44].values()); x=40+4*e40/(e40-e44); print(f"  cruce interpolado 40-44: M*={x:.1f} ({x/32:.2f}x)")
