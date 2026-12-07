# F440: ordenes en espejo a 16 y 64 (t460). Por rep, ultimo intento. Comparar con F435 (t455, 100).
import json,statistics as st
F={}
for f,pre in [('t460/runs.jsonl',''),('t455/runs.jsonl','')]:
    for l in open(f):
        d=json.loads(l)
        if d['control']: continue
        F.setdefault(d['scenario'],{})[d['rep']]=d
m=st.mean; med=st.median
def se(v): return st.stdev(v)/len(v)**.5
def x(d,k): return d['extra'].get(k,0)
def sc(N,r): return ('t455-rr100-' if N==100 else 't460-rr%d-'%N)+r
for N in [16,64,100]:
  for r in ['nada','avanzar','retirarse','flanquear']:
    ds=list(F[sc(N,r)].values())
    ok3=sum(1 for d in ds if 0<=x(d,'ordT90')<=3)
    def mm(k):
        v=[x(d,k) for d in ds if x(d,k)>=0]; return ('%.1f(%d)'%(med(v),len(v))) if v else '-'
    cas10=sum(1 for d in ds if x(d,'aliveBlue@10')<N and x(d,'aliveRed@10')<N)
    print(N,r,'n',len(ds),'retr',sum(d['retried'] for d in ds),'to',sum(d['timeout'] for d in ds),
      'gana %.0f%%'%(100*m([d['winner']=='blue' for d in ds])),'vivos %.1f/%.1f'%(m([d['blue']['survivors'] for d in ds]),m([d['red']['survivors'] for d in ds])),
      'bajas2@10 %d'%cas10,'alive@10 %.1f/%.1f'%(m([x(d,'aliveBlue@10') for d in ds]),m([x(d,'aliveRed@10') for d in ds])),
      'dur>=20tras %d'%sum(d['seconds']-max(x(d,'ordAt'),10)>=20 for d in ds),
      'alive10 %d'%sum(x(d,'instrAlive10')>0 for d in ds),'ordN %.0f'%med([x(d,'ordN') for d in ds]),
      '| T90',mm('ordT90'),'<=3 %d'%ok3,'T50',mm('ordT50'),'R',mm('ordT90R'),'I',mm('ordT90I'),'Mv',mm('ordMoveT90'),
      'D10 %.0f(>=90 %d)'%(med([x(d,'ordDone10') for d in ds]),sum(x(d,'ordDone10')>=90 for d in ds)),
      'coh %.1f p99 %.1f'%(m([x(d,'ordCoh') for d in ds]),m([x(d,'ordTickP99') for d in ds])))
for N in [16,64]:
  nada=F[sc(N,'nada')]
  for r in ['avanzar','retirarse','flanquear']:
    a=F[sc(N,r)]; reps=sorted(set(a)&set(nada))
    for name,f in [('gana',lambda d:100*(d['winner']=='blue')),('vivos az',lambda d:d['blue']['survivors'])]:
        v=[f(a[i])-f(nada[i]) for i in reps]; print(f'  {N} {r}-nada {name} {m(v):+.1f}±{se(v):.1f} ({m(v)/se(v) if se(v) else 0:+.1f} EE)')
