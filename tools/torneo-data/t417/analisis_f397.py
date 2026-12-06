import json,statistics as S,sys
from collections import defaultdict
def load(p):
    return [json.loads(l) for l in open(p) if l.strip()]
rows=defaultdict(list)
for r in load('tools/torneo-data/t417/runs.jsonl'):
    if not r.get('control'): rows[r['scenario']].append(r)
old=defaultdict(list)
for r in load('tools/torneo-data/t395/runs.jsonl'): old[r['scenario']].append(r)
def ok(r):
    e=r['extra']; return e.get('srv_p99',999)<=50 and e.get('srv_gt50',0)<=0.01*e.get('perfRegTicks',1)
def m(v): return S.mean(v), (S.stdev(v)/len(v)**.5 if len(v)>1 else 0)
for s,rs in sorted(rows.items()):
    e=lambda k:[r['extra'].get(k,0) for r in rs]
    p=e('srv_p99'); gt=[r['extra'].get('srv_gt50',0)/max(1,r['extra'].get('perfRegTicks',1))*100 for r in rs]
    print(s,len(rs),'seeds',sorted(set(r['seed'] for r in rs))[:3],'..', 'start',set((r['blue']['start'],r['red']['start']) for r in rs),
      'p99 %.1f±%.1f'%m(p),'min-max %.1f-%.1f'%(min(p),max(p)),'srvms %.1f'%S.mean(e('srv_msReg')),'gt50%% %.1f'%S.mean(gt),
      'rally %.2f'%S.mean(e('rally_msReg')),'qr %.0f min %.0f'%(S.mean(e('act:quickRetarget')),min(e('act:quickRetarget'))),
      'lodsk',max(e('lod:skipped')),'bajas min',min(min(r['blue']['start']-r['blue']['survivors'],r['red']['start']-r['red']['survivors']) for r in rs),
      'shots %.0f'%S.mean([r['blue']['shots']+r['red']['shots'] for r in rs]),'cumplen %d/%d'%(sum(map(ok,rs)),len(rs)), 'stuck',sum(r['stuck'] for r in rs),'s %.0f'%S.mean([r['seconds'] for r in rs]))
print([k for k in old])
def pair(a,b,key='srv_p99'):
    A={r['seed']:r['extra'].get(key) for r in a}; B={r['seed']:r['extra'].get(key) for r in b}
    d=[A[k]-B[k] for k in A if k in B]; mm,se=m(d); print(key,'pairs',len(d),'d %.2f se %.2f z %.1f'%(mm,se,mm/se if se else 0))
pair(rows['t417-400-def'],rows['t417-400-off'])
pair(rows['t417-400-def'],rows['t417-400-off'],'rally_msReg')
k=[x for x in old if 'ctl' in x][0]
for s in old: 
  p=[r['extra'].get('srv_p99') for r in old[s]]; print(s,len(p),'%.1f±%.1f'%m(p), 'cumplen',sum(map(ok,old[s])))
pair(rows['t417-400-off'],old[k])
# unpaired
a=[r['extra']['srv_p99'] for r in rows['t417-400-off']]; b=[r['extra']['srv_p99'] for r in old[k]]
ma,sa=m(a); mb,sb=m(b); print('unpaired d %.2f z %.1f'%(ma-mb,(ma-mb)/(sa**2+sb**2)**.5))
