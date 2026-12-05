# F387: escalera M* del mixto 32 (defecto quickRetarget). Uso: analisis_f387.py runs.jsonl ../t406/runs.jsonl
import json,sys,statistics as st
def load(f):
    R={}
    for l in open(f):
        r=json.loads(l)
        if r.get('control'): continue
        R.setdefault(r['scenario'],{})[r['seed']]=r
    return R
def pct(r,s): return 100*r[s]['healthLeft']/r['extra']['hp%s@0'%('Blue' if s=='blue' else 'Red')]
def dc(r,cb): return pct(r,'blue')-pct(r,'red') if cb else pct(r,'red')-pct(r,'blue')
m=st.mean
def se(x): return st.stdev(x)/len(x)**.5 if len(x)>1 else 0
A=load(sys.argv[1]); B=load(sys.argv[2])
rows=[(36,B,'t406-m32-c32-s36','t406-m32-s36-c32')]+[(M,A,f't407-c32-s{M}',f't407-s{M}-c32') for M in (40,44,48)]
for M,R,x,y in rows:
    X,Y=R[x],R[y]; ss=sorted(set(X)&set(Y))
    E=[(dc(X[s],True)+dc(Y[s],False))/2 for s in ss]
    a=[dc(X[s],True) for s in ss]; b=[dc(Y[s],False) for s in ss]
    z=m(E)/se(E) if se(E) else 0
    print(f"M={M} n={len(ss)} E {m(E):+.1f}±{se(E):.1f} ({z:+.1f}EE)  Dc c-s {m(a):+.1f}±{se(a):.1f}  s-c {m(b):+.1f}±{se(b):.1f}")
    wc=100*m([X[s]['winner']=='blue' for s in ss]); wr=100*m([Y[s]['winner']=='red' for s in ss])
    print(f"   gana completo c-s {wc:.0f}% s-c {wr:.0f}%  vivos compl {m([X[s]['blue']['survivors'] for s in ss]):.1f}/{m([Y[s]['red']['survivors'] for s in ss]):.1f}  indiv {m([X[s]['red']['survivors'] for s in ss]):.1f}/{m([Y[s]['blue']['survivors'] for s in ss]):.1f}  seg {m([X[s]['seconds'] for s in ss]):.1f}/{m([Y[s]['seconds'] for s in ss]):.1f}  tiros compl {m([X[s]['blue']['shots'] for s in ss]):.0f}/{m([Y[s]['red']['shots'] for s in ss]):.0f}")
    if R is A:
        qr=sum(1 for s in ss if X[s]['extra'].get('act:quickRetarget',0)>0)
        st0=set((X[s]['extra'].get('startBlue',X[s]['blue'].get('start')),X[s]['extra'].get('startRed',X[s]['red'].get('start'))) for s in ss)
        kits=sorted(k for k in X[ss[0]]['extra'] if k.startswith('kit:'))
        print(f"   vida: qr>0 c-s {qr}/{len(ss)}  start {st0}  kits {[(k,X[ss[0]]['extra'][k]) for k in kits]}")
