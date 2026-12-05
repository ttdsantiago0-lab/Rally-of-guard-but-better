# F395: arcos Rally 32 (defecto) contra GV arcos M=72,88,104. Uso: analisis_f395.py runs.jsonl
import json,sys,statistics as st
R={}
for l in open(sys.argv[1]):
    r=json.loads(l)
    if r.get('control'): continue
    R.setdefault(r['scenario'],{})[r['seed']]=r
m=st.mean
def se(x): return st.stdev(x)/len(x)**.5
def pct(r,s): return 100*r[s]['healthLeft']/r['extra']['hp%s@0'%('Blue' if s=='blue' else 'Red')]
E={}
for M in (72,88,104):
    X=R[f't415-a-r32-gv{M}']; Y=R[f't415-a-gv{M}-r32']; ss=sorted(set(X)&set(Y))
    a=[pct(X[s],'blue')-pct(X[s],'red') for s in ss]; b=[pct(Y[s],'red')-pct(Y[s],'blue') for s in ss]
    e=[(x+y)/2 for x,y in zip(a,b)]; E[M]=m(e)
    wr=100*m([X[s]['winner']=='blue' for s in ss]+[Y[s]['winner']=='red' for s in ss])
    vr=m([X[s]['blue']['survivors'] for s in ss]+[Y[s]['red']['survivors'] for s in ss])
    vg=m([X[s]['red']['survivors'] for s in ss]+[Y[s]['blue']['survivors'] for s in ss])
    gvarq=m([Y[s]['extra'].get('blueProj',0) for s in ss])/M; rarq=m([X[s]['blue']['shots'] for s in ss])/32
    to=sum(bool(X[s]['timeout'] or Y[s]['timeout']) for s in ss)
    qr=sum(1 for s in ss if X[s]['extra'].get('act:quickRetarget',0)>0); qm=m([X[s]['extra'].get('act:quickRetarget',0) for s in ss])
    sec=m([X[s]['seconds'] for s in ss]+[Y[s]['seconds'] for s in ss])
    print(f"M={M} n={len(ss)} gana Rally {wr:.0f}% vivos R/GV {vr:.1f}/{vg:.1f} Dc az {m(a):+.1f} rojo {m(b):+.1f} E {m(e):+.1f}±{se(e):.1f} ({m(e)/se(e):+.1f}EE) flechas/arq GV {gvarq:.1f} Rally {rarq:.1f} s {sec:.1f} timeout {to} qr>0 {qr}/{len(ss)} qr̄ {qm:.1f}")
    x=X[ss[0]]; y=Y[ss[0]]
    print('   start',x['blue']['start'],x['red']['start'],y['blue']['start'],y['red']['start'],{k:v for k,v in x['extra'].items() if k.startswith('kit:')},{k:v for k,v in y['extra'].items() if k.startswith('kit:')})
Ms=sorted(E)
for i in range(len(Ms)-1):
    p,q=Ms[i],Ms[i+1]
    if E[p]>=0>E[q]: x=p+(q-p)*E[p]/(E[p]-E[q]); print(f"cruce {p}-{q}: M*={x:.1f} ({x/32:.2f}x)")
# pareado M=72 contra t397 (F375). Uso extra: analisis_f395.py runs.jsonl ../397/runs.jsonl
if len(sys.argv)>2:
    Q={}
    for l in open(sys.argv[2]):
        r=json.loads(l)
        if r.get('control'): continue
        Q.setdefault(r['scenario'],{})[r['seed']]=r
    ks=[k for k in Q if k.endswith('gv72') or 'gv72-' in k]; print('t397 escenarios 72:',ks)
    A=[k for k in ks if k.endswith('gv72')][0]; B=[k for k in ks if 'gv72-' in k][0]
    X=R['t415-a-r32-gv72']; Y=R['t415-a-gv72-r32']; ss=sorted(set(X)&set(Y)&set(Q[A])&set(Q[B]))
    eh=[(pct(X[s],'blue')-pct(X[s],'red')+pct(Y[s],'red')-pct(Y[s],'blue'))/2 for s in ss]
    ea=[(pct(Q[A][s],'blue')-pct(Q[A][s],'red')+pct(Q[B][s],'red')-pct(Q[B][s],'blue'))/2 for s in ss]
    d=[x-y for x,y in zip(eh,ea)]
    print(f"pareado 72 n={len(ss)}: hoy {m(eh):+.1f} t397 {m(ea):+.1f} dif {m(d):+.1f}±{se(d):.1f} ({m(d)/se(d):+.1f}EE)")
