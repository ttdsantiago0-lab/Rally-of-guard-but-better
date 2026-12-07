# F433: kite:los en la cabana (t453). Tope = timeout (180 s). Por rep, ultimo intento.
import json,statistics as st
def load(p):
    F={}
    for l in open(p):
        d=json.loads(l)
        if d['control']: continue
        F.setdefault(d['scenario'],{})[d['rep']]=d
    return F
F=load('t453/runs.jsonl'); m=st.mean
def se(v): return st.stdev(v)/len(v)**.5 if len(v)>1 else 0
def x(d,k): return d['extra'].get(k,0)
def top(d): return d['timeout'] or d['seconds']>=179
for r in sorted(F):
    ds=list(F[r].values()); T=[d for d in ds if top(d)]
    print(r,'n',len(ds),'retried',sum(d['retried'] for d in ds),'stuck',sum(d['stuck'] for d in ds),'tope %d'%len(T),'gana %.0f%%'%(100*m([d['winner']=='blue' for d in ds])),
      's %.1f'%m([d['seconds'] for d in ds]),'vivos %.2f esc/arc %.2f/%.2f'%(m([d['blue']['survivors'] for d in ds]),m([x(d,'blue.survMelee') for d in ds]),m([x(d,'blue.survRanged') for d in ds])),
      'vida %.1f'%m([d['blue']['healthLeft'] for d in ds]),'kite %.0f'%m([x(d,'act:kite') for d in ds]),'noLos %.0f'%m([x(d,'act:noShot:noLos') for d in ds]),
      'kiteNoLos %.1f (>0 en %d)'%(m([x(d,'act:kiteNoLos') for d in ds]),sum(x(d,'act:kiteNoLos')>0 for d in ds)),
      'blocks min %s guard %s'%(min(x(d,'struct:blocks') for d in ds),sorted({x(d,'struct:guardians') for d in ds})),'rojos vivos %.1f'%m([d['red']['survivors'] for d in ds]))
    if T: print('   tope: kite %.0f noLos %.0f redLeft %.1f redSeen %.1f redNearBlue %.1f esc %.2f arc %.2f kiteNoLos %.0f'%tuple(m([f(d) for d in T]) for f in [lambda d:x(d,'act:kite'),lambda d:x(d,'act:noShot:noLos'),lambda d:x(d,'struct:redLeft'),lambda d:x(d,'struct:redSeen'),lambda d:x(d,'struct:redNearBlue'),lambda d:x(d,'blue.survMelee'),lambda d:x(d,'blue.survRanged'),lambda d:x(d,'act:kiteNoLos')]))
def pair(a,b,f,name):
    reps=sorted(set(F[a])&set(F[b])); v=[f(F[a][i])-f(F[b][i]) for i in reps]; print(' ',a,'-',b,name,'%+.2f±%.2f (%+.1f EE) n=%d'%(m(v),se(v),m(v)/se(v) if se(v) else 0,len(reps)))
for a,b in [('t453-dung-ac-v24-kl','t453-dung-ac-v24'),('t453-dung-nada-v24-kl','t453-dung-nada-v24')]:
    for name,f in [('tope',lambda d:100*top(d)),('s',lambda d:d['seconds']),('vivos',lambda d:d['blue']['survivors']),('arcos',lambda d:x(d,'blue.survRanged')),('escudos',lambda d:x(d,'blue.survMelee')),('vida',lambda d:d['blue']['healthLeft']),('kite',lambda d:x(d,'act:kite'))]:
        pair(a,b,f,name)
