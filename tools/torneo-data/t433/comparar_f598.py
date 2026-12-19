# F598: Ē(M) de hoy (runs_f598.jsonl) menos F413 (runs.jsonl), pareado por semilla; y unión.
import json,sys,statistics as st
def load(f):
    R={}
    for l in open(f):
        r=json.loads(l)
        if r.get('control'): continue
        R.setdefault(r['scenario'],{})[r['seed']]=r
    return R
def pct(r,s): return 100*r[s]['healthLeft']/r['extra']['hp%s@0'%('Blue' if s=='blue' else 'Red')]
def Ev(R,M):
    X=R[f't433-r32-gv{M}']; Y=R[f't433-gv{M}-r32']
    return {s:((pct(X[s],'blue')-pct(X[s],'red'))+(pct(Y[s],'red')-pct(Y[s],'blue')))/2 for s in set(X)&set(Y)}
A=load('runs.jsonl'); B=load('runs_f598.jsonl')
m=st.mean; se=lambda x: st.stdev(x)/len(x)**.5
U={}
for M in (32,40,48,56,64):
    a=Ev(A,M); b=Ev(B,M); ss=sorted(set(a)&set(b)); d=[b[s]-a[s] for s in ss]
    u=list(a.values())+list(b.values()); U[M]=m(u)
    print(f"M={M} n={len(ss)} F413 {m(a.values()):+.1f} hoy {m(b.values()):+.1f} dif {m(d):+.1f}±{se(d):.1f} ({m(d)/se(d):+.1f}EE) union {m(u):+.1f}±{se(u):.1f}")
Ms=sorted(U)
for p,q in zip(Ms,Ms[1:]):
    if U[p]>=0>U[q]: x=p+(q-p)*U[p]/(U[p]-U[q]); print(f"union cruce {p}-{q}: M*={x:.1f} ({x/32:.2f}x)")
# EE de M* hoy por bootstrap pareado de semillas
import random; random.seed(1)
def cross(E):
    for p,q in zip(Ms,Ms[1:]):
        if E[p]>=0>E[q]: return p+(q-p)*E[p]/(E[p]-E[q])
for nm,R in (('F413',A),('hoy',B)):
    D={M:Ev(R,M) for M in Ms}; ss=sorted(set.intersection(*[set(D[M]) for M in Ms])); xs=[]
    for _ in range(2000):
        bs=[random.choice(ss) for _ in ss]; c=cross({M:m([D[M][s] for s in bs]) for M in Ms})
        if c: xs.append(c)
    print(nm,f"M* boot {m(xs):.1f}±{st.stdev(xs):.1f}")
