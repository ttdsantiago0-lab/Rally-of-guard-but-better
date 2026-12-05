# F390: mixto a 8 (Rally) contra GV, defecto quickRetarget vs off. Uso: analisis_f390.py runs.jsonl
import json,sys,statistics as st
R={}
for l in open(sys.argv[1]):
    r=json.loads(l)
    if r.get('control'): continue
    R.setdefault(r['scenario'],{})[r['seed']]=r
def pct(r,s): return 100*r[s]['healthLeft']/r['extra']['hp%s@0'%('Blue' if s=='blue' else 'Red')]
def dc(r,rb): return pct(r,'blue')-pct(r,'red') if rb else pct(r,'red')-pct(r,'blue')
m=st.mean
def se(x): return st.stdev(x)/len(x)**.5
def arm(M,suf):
    X,Y=R[f't410-r8-gv{M}{suf}'],R[f't410-gv{M}-r8{suf}']; ss=sorted(set(X)&set(Y))
    a=[dc(X[s],True) for s in ss]; b=[dc(Y[s],False) for s in ss]; E=[(p+q)/2 for p,q in zip(a,b)]
    return X,Y,ss,a,b,E
out={}
for M,suf in ((12,'-off'),(12,''),(14,''),(16,'')):
    X,Y,ss,a,b,E=arm(M,suf); out[(M,suf)]=dict(zip(ss,E))
    w=100*m([X[s]['winner']=='blue' for s in ss]+[Y[s]['winner']=='red' for s in ss])
    vr=m([X[s]['blue']['survivors'] for s in ss]+[Y[s]['red']['survivors'] for s in ss])
    vg=m([X[s]['red']['survivors'] for s in ss]+[Y[s]['blue']['survivors'] for s in ss])
    shR=m([X[s]['blue']['shots']/X[s]['extra']['blue.startRanged'] for s in ss])
    sec=m([X[s]['seconds'] for s in ss]+[Y[s]['seconds'] for s in ss])
    qr=sum(1 for s in ss if X[s]['extra'].get('act:quickRetarget',0)>0)
    qrr=sum(1 for s in ss if Y[s]['extra'].get('act:quickRetarget',0)>0)
    st0={(X[s]['blue']['start'],X[s]['red']['start']) for s in ss}|{(Y[s]['blue']['start'],Y[s]['red']['start']) for s in ss}
    print(f"M={M}{suf or ' def'} n={len(ss)} E {m(E):+.1f}±{se(E):.1f} ({m(E)/se(E):+.1f}EE) DcRazul {m(a):+.1f} DcRrojo {m(b):+.1f} gana Rally {w:.0f}% vivos R/GV {vr:.1f}/{vg:.1f} flechas/arquero Rally azul {shR:.1f} s {sec:.1f} qr>0 azul {qr}/{len(ss)} rojo {qrr}/{len(ss)} start {st0}")
d=[out[(12,'')][s]-out[(12,'-off')][s] for s in out[(12,'')] if s in out[(12,'-off')]]
print(f"dE(12) def-off {m(d):+.1f}±{se(d):.1f} ({m(d)/se(d):+.1f}EE) n={len(d)}")
