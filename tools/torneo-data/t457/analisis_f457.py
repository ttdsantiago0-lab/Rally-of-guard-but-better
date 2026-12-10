# F457: espejo 100 v 100, base vs rapido (ord:now+nodelay+keep), pareado por rep (t457).
import json,statistics as st
F={}
for l in open('t457/runs.jsonl'):
    d=json.loads(l)
    if d['control']: continue
    F.setdefault(d['scenario'],{})[d['rep']]=d
m=st.mean; med=st.median
def se(v): return st.stdev(v)/len(v)**.5 if len(v)>1 else 0
def x(d,k): return d['extra'].get(k,-1)
def mm(ds,k):
    v=[x(d,k) for d in ds if x(d,k)>=0]; return ('%.2f(%d)'%(med(v),len(v))) if v else '-'
for r in ['avanzar','mantener_linea','retirarse','flanquear']:
    A={}
    for arm in ['base','rapido']:
        A[arm]=F[f't457-rr100-{r}-{arm}']; ds=list(A[arm].values())
        print(r,arm,'n',len(ds),'retried',sum(d['retried'] for d in ds),'stuck',sum(d['stuck'] for d in ds),'timeout',sum(d['timeout'] for d in ds),
          'gana %.0f%%'%(100*m([d['winner']=='blue' for d in ds])),'vivos az %.1f rj %.1f'%(m([d['blue']['survivors'] for d in ds]),m([d['red']['survivors'] for d in ds])),
          's med %.1f min %.1f'%(med([d['seconds'] for d in ds]),min(d['seconds'] for d in ds)),
          'ordN %.0f[%d-%d]'%(med([x(d,'ordN') for d in ds]),min(x(d,'ordN') for d in ds),max(x(d,'ordN') for d in ds)),'alive10 %d'%sum(x(d,'instrAlive10')>0 for d in ds),
          'dead<10 both %d'%sum(d['extra'].get('aliveBlue@10',100)<100 and d['extra'].get('aliveRed@10',100)<100 for d in ds),
          '| T90',mm(ds,'ordT90'),'<=3s %d'%sum(0<=x(d,'ordT90')<=3 for d in ds),'T50',mm(ds,'ordT50'),'T90R',mm(ds,'ordT90R'),'T90I',mm(ds,'ordT90I'),'Move',mm(ds,'ordMoveT90'),
          'Done10 %.0f'%med([x(d,'ordDone10') for d in ds]),'NoDest10 %.1f'%m([max(0,x(d,'ordNoDest10')) for d in ds]),
          'p99 med %.2f mean %.2f'%(med([x(d,'ordTickP99') for d in ds]),m([x(d,'ordTickP99') for d in ds])),'coh %.1f'%m([x(d,'ordCoh') for d in ds]))
    reps=sorted(set(A['base'])&set(A['rapido']))
    for name,f in [('T90',lambda d:x(d,'ordT90')),('T90R',lambda d:x(d,'ordT90R')),('T90I',lambda d:x(d,'ordT90I')),('gana',lambda d:100*(d['winner']=='blue')),('vivos az',lambda d:d['blue']['survivors']),('vivos rj',lambda d:d['red']['survivors']),('p99',lambda d:x(d,'ordTickP99'))]:
        v=[f(A['rapido'][i])-f(A['base'][i]) for i in reps if f(A['rapido'][i])>=-100 and f(A['base'][i])>=-100 and (name not in('T90','T90R','T90I') or (f(A['rapido'][i])>=0 and f(A['base'][i])>=0))]
        print(f'  {r} rapido-base {name} {m(v):+.2f}±{se(v):.2f} ({m(v)/se(v) if se(v) else 0:+.1f} EE, n={len(v)})')
