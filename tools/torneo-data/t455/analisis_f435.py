# F435: ordenes en el espejo Rally 100 v 100 (t455). Por rep, ultimo intento.
import json,statistics as st
F={}
for l in open('t455/runs.jsonl'):
    d=json.loads(l)
    if d['control']: continue
    F.setdefault(d['scenario'],{})[d['rep']]=d
m=st.mean; med=st.median
def se(v): return st.stdev(v)/len(v)**.5
def x(d,k): return d['extra'].get(k,0)
for r in ['nada','avanzar','mantener_linea','retirarse','flanquear']:
    ds=list(F['t455-rr100-'+r].values())
    t90=[x(d,'ordT90') for d in ds if x(d,'ordT90')>=0]; ok3=sum(1 for d in ds if 0<=x(d,'ordT90')<=3)
    def mm(k,neg=True):
        v=[x(d,k) for d in ds if (x(d,k)>=0 or not neg)]; return ('%.1f(%d)'%(med(v),len(v))) if v else '-'
    print(r,'n',len(ds),'retried',sum(d['retried'] for d in ds),'stuck',sum(d['stuck'] for d in ds),'timeout',sum(d['timeout'] for d in ds),
      'gana %.0f%%'%(100*m([d['winner']=='blue' for d in ds])),'vivos az %.1f rj %.1f'%(m([d['blue']['survivors'] for d in ds]),m([d['red']['survivors'] for d in ds])),
      's med %.1f min %.1f; >=30s %d'%(med([d['seconds'] for d in ds]),min(d['seconds'] for d in ds),sum(d['seconds']>=30 for d in ds)),
      'ordN med %.0f min %d max %d'%(med([x(d,'ordN') for d in ds]),min(x(d,'ordN') for d in ds),max(x(d,'ordN') for d in ds)),'given %d alive10 %d'%(sum(x(d,'orderGiven')>0 for d in ds),sum(x(d,'instrAlive10')>0 for d in ds)),
      '| T90 med',mm('ordT90'),'<=3s %d'%ok3,'T50',mm('ordT50'),'T90R',mm('ordT90R'),'T90I',mm('ordT90I'),'Move',mm('ordMoveT90'),
      'Done10 med %.0f (>=90 en %d)'%(med([x(d,'ordDone10') for d in ds]),sum(x(d,'ordDone10')>=90 for d in ds)),'NoDest10 %.1f'%m([x(d,'ordNoDest10') for d in ds]),
      'coh %.1f p99 %.1f died %.1f ordAt %.1f'%(m([x(d,'ordCoh') for d in ds]),m([x(d,'ordTickP99') for d in ds]),m([x(d,'ordDied') for d in ds]),m([x(d,'ordAt') for d in ds])))
nada=F['t455-rr100-nada']
for r in ['avanzar','mantener_linea','retirarse','flanquear']:
    a=F['t455-rr100-'+r]; reps=sorted(set(a)&set(nada))
    for name,f in [('gana',lambda d:100*(d['winner']=='blue')),('vivos az',lambda d:d['blue']['survivors']),('vivos rj',lambda d:d['red']['survivors'])]:
        v=[f(a[i])-f(nada[i]) for i in reps]; print(f'  {r}-nada {name} {m(v):+.1f}±{se(v):.1f} ({m(v)/se(v) if se(v) else 0:+.1f} EE)')
