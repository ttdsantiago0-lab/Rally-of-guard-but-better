import json,statistics as st,random
R={}
for l in open('runs.jsonl'):
    r=json.loads(l)
    if r.get('control'): continue
    R.setdefault(r['scenario'],{})[r['seed']]=r
def pct(r,s): return 100*r[s]['healthLeft']/r['extra']['hp%s@0'%('Blue' if s=='blue' else 'Red')]
def m(v): return st.mean(v)
def se(v): return st.stdev(v)/len(v)**.5
Ms=[16,20,24,28,32]; E={}
for M in Ms:
    X=R[f't449-r16-gv{M}']; Y=R[f't449-gv{M}-r16']; ss=sorted(set(X)&set(Y))
    a=[pct(X[s],'blue')-pct(X[s],'red') for s in ss]; b=[pct(Y[s],'red')-pct(Y[s],'blue') for s in ss]
    e=[(x+y)/2 for x,y in zip(a,b)]; E[M]=dict(zip(ss,e))
    wr=100*m([X[s]['winner']=='blue' for s in ss]+[Y[s]['winner']=='red' for s in ss])
    vr=m([X[s]['blue']['survivors'] for s in ss]+[Y[s]['red']['survivors'] for s in ss])
    vg=m([X[s]['red']['survivors'] for s in ss]+[Y[s]['blue']['survivors'] for s in ss])
    sec=m([r['seconds'] for r in list(X.values())+list(Y.values())])
    to=sum(r['timeout'] for r in list(X.values())+list(Y.values()))
    kx=sorted({(r['blue']['start'],r['red']['start'],r['extra'].get('kit:bow'),r['extra'].get('kit:iron_sword')) for r in X.values()})
    ky=sorted({(r['blue']['start'],r['red']['start'],r['extra'].get('kit:bow'),r['extra'].get('kit:iron_sword')) for r in Y.values()})
    dmg=min(min(r['blue']['damage'],r['red']['damage']) for r in list(X.values())+list(Y.values()))
    rarq=m([X[s]['blue']['shots'] for s in ss])/8
    gvarq=m([Y[s]['blue']['shots'] or Y[s]['extra'].get('blueProj',0) for s in ss])/(M/2)
    ff=sum(r['extra'].get('death:friend:arrow',0) for r in Y.values()); tt=sum(v for r in Y.values() for k,v in r['extra'].items() if k.startswith('death:'))
    print(f"M={M} n={len(ss)} gana Rally {wr:.0f}% vivos R/GV {vr:.1f}/{vg:.1f} Dc az {m(a):+.1f} rojo {m(b):+.1f} E {m(e):+.1f}±{se(e):.1f} ({m(e)/se(e):+.1f}EE) s {sec:.1f} to {to} kitX {kx} kitY {ky} dmgmin {dmg:.0f} flechas/arq Rally {rarq:.1f} GV {gvarq:.1f} ffGV {ff:.0f}/{tt:.0f}")
print('vecinos:')
for a,b in zip(Ms,Ms[1:]):
    ss=sorted(set(E[a])&set(E[b])); v=[E[b][s]-E[a][s] for s in ss]; print(f"  {b}-{a} {m(v):+.1f} ± {se(v):.1f} ({m(v)/se(v):+.1f} EE)")
def cruce(f):
    for a,b in zip(Ms,Ms[1:]):
        ea=f(a); eb=f(b)
        if ea>0>=eb: return a+(b-a)*ea/(ea-eb)
print('M*',cruce(lambda M: m(list(E[M].values()))))
random.seed(1); bs=[]
for _ in range(2000):
    smp={M:[random.choice(list(E[M].values())) for _ in E[M]] for M in Ms}
    x=cruce(lambda M: m(smp[M]))
    if x: bs.append(x)
print('bootstrap sd',st.stdev(bs),len(bs), sorted(bs)[50],sorted(bs)[1950])
