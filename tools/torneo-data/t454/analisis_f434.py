# F434: cabana con 10/12/14 vindicadores, completo vs -solo, todas con kite:los (t454). Por rep, ultimo intento.
import json,statistics as st
F={}
for l in open('t454/runs.jsonl'):
    d=json.loads(l)
    if d['control']: continue
    F.setdefault(d['scenario'],{})[d['rep']]=d
m=st.mean
def se(v): return st.stdev(v)/len(v)**.5
def x(d,k): return d['extra'].get(k,0)
def top(d): return d['timeout'] or d['seconds']>=179
for r in sorted(F):
    ds=list(F[r].values())
    print(r,'n',len(ds),'tope %d'%sum(top(d) for d in ds),'stuck',sum(d['stuck'] for d in ds),'gana %.0f%%'%(100*m([d['winner']=='blue' for d in ds])),'s %.1f'%m([d['seconds'] for d in ds]),
      'esc %.2f±%.2f arc %.2f'%(m([x(d,'blue.survMelee') for d in ds]),se([x(d,'blue.survMelee') for d in ds]),m([x(d,'blue.survRanged') for d in ds])),'vida %.1f'%m([d['blue']['healthLeft'] for d in ds]),
      'gs %.0f'%m([x(d,'guardSeconds') for d in ds]),'meleeHold %.0f focusFormed %.1f'%(m([x(d,'meleeHold') for d in ds]),m([x(d,'act:focusFormed') for d in ds])),
      'blocks min %s guard %s'%(min(x(d,'struct:blocks') for d in ds),sorted({x(d,'struct:guardians') for d in ds})),'kite %.0f kiteNoLos %.0f'%(m([x(d,'act:kite') for d in ds]),m([x(d,'act:kiteNoLos') for d in ds])),
      'esc dist %s'%[sum(x(d,'blue.survMelee')==k for d in ds) for k in range(5)])
for N in (10,12,14):
    a=F[f't454-dung-ac-v{N}']; b=F[f't454-dung-ac-v{N}-solo']; reps=sorted(set(a)&set(b))
    for name,f in [('escudos',lambda d:x(d,'blue.survMelee')),('vida',lambda d:d['blue']['healthLeft']),('arcos',lambda d:x(d,'blue.survRanged')),('s',lambda d:d['seconds']),('limpia',lambda d:100*(d['winner']=='blue')),('gs',lambda d:x(d,'guardSeconds'))]:
        v=[f(a[i])-f(b[i]) for i in reps]; print(f'  v{N} completo-solo {name} {m(v):+.2f}±{se(v):.2f} ({m(v)/se(v) if se(v) else 0:+.1f} EE) n={len(reps)}')
