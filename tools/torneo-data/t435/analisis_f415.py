# F415: analisis_f413.py con t435 (seed 48300); al final unión F413+F415.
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
for M in (32,40,48,56,64):
    X=R[f't435-r32-gv{M}']; Y=R[f't435-gv{M}-r32']; ss=sorted(set(X)&set(Y))
    a=[pct(X[s],'blue')-pct(X[s],'red') for s in ss]; b=[pct(Y[s],'red')-pct(Y[s],'blue') for s in ss]
    e=[(x+y)/2 for x,y in zip(a,b)]; E[M]=m(e)
    wr=100*m([X[s]['winner']=='blue' for s in ss]+[Y[s]['winner']=='red' for s in ss])
    vr=m([X[s]['blue']['survivors'] for s in ss]+[Y[s]['red']['survivors'] for s in ss])
    vg=m([X[s]['red']['survivors'] for s in ss]+[Y[s]['blue']['survivors'] for s in ss])
    gvarq=m([Y[s]['extra'].get('blueProj',0) for s in ss])/max(1,Y[ss[0]]['extra'].get('kit:bow',1)); rarq=m([X[s]['blue']['shots'] for s in ss])/max(1,X[ss[0]]['extra'].get('kit:bow',1))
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
# fuego amigo de GV: % de bajas de GV (GV azul) por flechas propias
for M in (32,40,48,56,64):
    Y=R[f't435-gv{M}-r32'].values()
    f=sum(r['extra'].get('death:friend:arrow',0) for r in Y); t=sum(v for r in Y for k,v in r['extra'].items() if k.startswith('death:'))
    print(f"M={M} fuego amigo GV {f:.0f}/{t:.0f} = {100*f/t:.0f}%")
for M in (32,40,48,56,64):
    Y=list(R[f't435-gv{M}-r32'].values()); d={}
    for r in Y:
        for k,v in r['extra'].items():
            if k.startswith('death:'): d[k]=d.get(k,0)+v
    print(M,{k:round(v/len(Y),1) for k,v in d.items()})
def Ev(M,pre):
    X=R[f'{pre}-r32-gv{M}']; Y=R[f'{pre}-gv{M}-r32']; ss=sorted(set(X)&set(Y))
    return {s:((pct(X[s],'blue')-pct(X[s],'red'))+(pct(Y[s],'red')-pct(Y[s],'blue')))/2 for s in ss}
for i in range(len(Ms)-1):
    p,q=Ms[i],Ms[i+1]; a=Ev(p,'t435'); b=Ev(q,'t435'); ss=sorted(set(a)&set(b)); d=[b[s]-a[s] for s in ss]
    print(f"vecinos {q}-{p}: {m(d):+.1f}±{se(d):.1f} ({m(d)/se(d):+.1f}EE)")
# unión F413 + F415 (n = 60, cada lote pareado dentro de sí)
if len(sys.argv)>2:
    R2={}
    for l in open(sys.argv[2]):
        r=json.loads(l)
        if r.get('control'): continue
        R2.setdefault(r['scenario'],{})[r['seed']]=r
    R.update(R2); EU={}
    for M in Ms:
        e=list(Ev(M,'t435').values())+list(Ev(M,'t433').values()); EU[M]=m(e)
        print(f"unión M={M} n={len(e)} E {m(e):+.1f}±{se(e):.1f}")
    for i in range(len(Ms)-1):
        p,q=Ms[i],Ms[i+1]
        if EU[p]>=0>EU[q]: x=p+(q-p)*EU[p]/(EU[p]-EU[q]); print(f"cruce unión {p}-{q}: M*={x:.1f} ({x/32:.2f}x)")
