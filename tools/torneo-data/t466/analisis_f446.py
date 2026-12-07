import json,statistics as st,random
R={}
for l in open('runs.jsonl'):
    r=json.loads(l)
    if r.get('control'): continue
    R.setdefault(r['scenario'],{})[r['seed']]=r
def pct(r,s): return 100*r[s]['healthLeft']/r['extra']['hp%s@0'%('Blue' if s=='blue' else 'Red')]
def m(v): return st.mean(v)
def se(v): return st.stdev(v)/len(v)**.5
Ms=[8,10,12,14]; E={}
for M in Ms:
    X=R[f't466-r8-gv{M}']; Y=R[f't466-gv{M}-r8']; ss=sorted(set(X)&set(Y))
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
    rarq=m([X[s]['blue']['shots'] for s in ss])/4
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
random.seed(1); bs=[]  # remuestreo fijo por bootstrap (el de F444 re-sorteaba en cada llamada a cruce)
for _ in range(2000):
    smp={M:m([random.choice(list(E[M].values())) for _ in E[M]]) for M in Ms}
    x=cruce(lambda M: smp[M])
    if x: bs.append(x)
bs.sort(); print('bootstrap sd',st.stdev(bs),len(bs),bs[int(.05*len(bs))],bs[int(.95*len(bs))])
# vida y control
rr=[json.loads(l) for l in open('runs.jsonl')]
ctl=[r for r in rr if r.get('control')]
print('control',[(r['scenario'],r['winner'],r['blue']['survivors'],r['red']['survivors']) for r in ctl])
qr=[r for r in rr if not r.get('control')]
def rallyside(r): return 'blue' if '-r8-' in r['scenario'] else 'red'
print('quickRetarget>0 Rally', sum(1 for r in qr if r['extra'].get('act:quickRetarget',0)>0), len(qr))
print('claves orders', sorted({k for r in qr for k in r['extra'] if 'order' in k.lower()})[:20])
# union con F444 (M 8-14)
E1=E; R1=R
R={}
for l in open('../t464/runs.jsonl'):
    r=json.loads(l)
    if r.get('control'): continue
    R.setdefault(r['scenario'].replace('t464-','t466-'),{})[r['seed']]=r
E2={}
for M in Ms:
    X=R[f't466-r8-gv{M}']; Y=R[f't466-gv{M}-r8']; ss=sorted(set(X)&set(Y))
    E2[M]=[ (pct(X[s],'blue')-pct(X[s],'red')+pct(Y[s],'red')-pct(Y[s],'blue'))/2 for s in ss]
U={M:list(E1[M].values())+E2[M] for M in Ms}
for M in Ms: print(f'union M={M} n={len(U[M])} E {m(U[M]):+.1f}±{se(U[M]):.1f}  dif F446-F444 {m(list(E1[M].values()))-m(E2[M]):+.1f} ± {(se(list(E1[M].values()))**2+se(E2[M])**2)**.5:.1f}')
print('M* union',cruce(lambda M: m(U[M])))
random.seed(2); bs=[];b1=[]
for _ in range(2000):
    su={M:m([random.choice(U[M]) for _ in U[M]]) for M in Ms}
    s1={M:m([random.choice(list(E1[M].values())) for _ in E1[M]]) for M in Ms}
    s2={M:m([random.choice(E2[M]) for _ in E2[M]]) for M in Ms}
    x=cruce(lambda M: su[M]); y=cruce(lambda M: s1[M]); z=cruce(lambda M: s2[M])
    if x: bs.append(x)
    if y and z: b1.append(y-z)
bs.sort(); print('union bootstrap sd',st.stdev(bs),len(bs),bs[int(.05*len(bs))],bs[int(.95*len(bs))])
print('dif M* F446-F444', st.mean(b1), 'sd', st.stdev(b1), len(b1))
