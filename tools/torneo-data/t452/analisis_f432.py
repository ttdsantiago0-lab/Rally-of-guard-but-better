# F432: caballeria a 144 Pax por composicion. Por rep se toma el ultimo intento (el arnes repite las corridas "sin enfrentamiento").
import json,statistics as st
F={}
for l in open('t452/runs.jsonl'):
    d=json.loads(l)
    if d['control']: continue
    F.setdefault(d['scenario'],{})[d['rep']]=d   # en orden de archivo: el reintento sobreescribe
m=st.mean
def se(v): return st.stdev(v)/len(v)**.5
def x(d,k): return d['extra'].get(k,0)
rows=['t452-e4a4','t452-e2a6','t452-a8']
for r in rows:
    D=F[r]; ds=list(D.values()); bad=sum(1 for d in ds if d['stuck'] or d['timeout'])
    print(r,'n',len(ds),'gana %.0f%%'%(100*m([d['winner']=='blue' for d in ds])),'vivos %.2f±%.2f'%(m([d['blue']['survivors'] for d in ds]),se([d['blue']['survivors'] for d in ds])),
      'melee/arco vivos %.2f/%.2f'%(m([x(d,'blue.survMelee') for d in ds]),m([x(d,'blue.survRanged') for d in ds])),
      'start %s'%sorted({(x(d,'blue.startMelee'),x(d,'blue.startRanged'),d['red']['start']) for d in ds}),
      'vida %.1f'%m([d['blue']['healthLeft'] for d in ds]),'pax vivos %.1f'%m([d['red']['survivors'] for d in ds]),'s %.1f'%m([d['seconds'] for d in ds]),
      'monturas muertas %.1f'%m([x(d,'mountDeaths') for d in ds]),'mountedShare min %.2f med %.2f'%(min(x(d,'mountedShare') for d in ds),m([x(d,'mountedShare') for d in ds])),
      'atasc/agot final %d'%bad,'tiros az %.0f'%m([d['blue']['shots'] for d in ds]))
for r in rows[1:]:
    reps=sorted(set(F[r])&set(F['t452-e4a4']))
    for k,f in [('vivos',lambda d:d['blue']['survivors']),('vida',lambda d:d['blue']['healthLeft']),('pax',lambda d:d['red']['survivors']),('gana',lambda d:100*(d['winner']=='blue'))]:
        v=[f(F[r][i])-f(F['t452-e4a4'][i]) for i in reps]; print(' ',r,'-e4a4',k,'%+.2f±%.2f (%+.1f EE)'%(m(v),se(v),m(v)/se(v)))
    ok=[i for i in reps if not(F[r][i]['stuck'] or F[r][i]['timeout'])]
    v=[F[r][i]['blue']['survivors']-F['t452-e4a4'][i]['blue']['survivors'] for i in ok]; print('  solo terminadas n',len(ok),'vivos %+.2f±%.2f'%(m(v),se(v)), 'gana fila %.0f%%'%(100*m([F[r][i]['winner']=='blue' for i in ok])))
