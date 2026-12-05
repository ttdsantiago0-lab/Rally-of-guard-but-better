# F398: igual que analisis_f395.py con M=120,136,152 (+ fuego amigo GV). Uso: analisis_f398.py runs.jsonl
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
for M in (120,136,152):
    X=R[f't418-a-r32-gv{M}']; Y=R[f't418-a-gv{M}-r32']; ss=sorted(set(X)&set(Y))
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
E0={104:15.3}  # F395
Ms=sorted(E)
for i in range(len(Ms)-1):
    p,q=Ms[i],Ms[i+1]
    if E[p]>=0>E[q]: x=p+(q-p)*E[p]/(E[p]-E[q]); print(f"cruce {p}-{q}: M*={x:.1f} ({x/32:.2f}x)")
# cruce 104->120 si toca
if E[120]<0: x=104+16*15.3/(15.3-E[120]); print(f"cruce 104-120: M*={x:.1f} ({x/32:.2f}x)")
# fuego amigo de GV: % de bajas de GV (GV azul) por flechas propias
for M in (120,136,152):
    Y=R[f't418-a-gv{M}-r32'].values()
    f=sum(r['extra'].get('death:friend:arrow',0) for r in Y); t=sum(v for r in Y for k,v in r['extra'].items() if k.startswith('death:'))
    print(f"M={M} fuego amigo GV {f:.0f}/{t:.0f} = {100*f/t:.0f}%")
