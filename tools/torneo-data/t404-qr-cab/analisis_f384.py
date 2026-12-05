import json,sys,math,collections
R=[json.loads(l) for l in open(sys.argv[1])]
R=[r for r in R if not r.get('control')]
by=collections.defaultdict(dict)
for r in R: by[r['scenario']][(r['seed'],r['rep'])]=r
def strict(r): return 1.0 if r['red']['survivors']==0 and r['blue']['survivors']>0 else 0.0
def x(r,k): return r['extra'].get(k,0.0)
mets={'estricta':strict,'vivos':lambda r:r['blue']['survivors'],'vidaAzul':lambda r:r['blue']['healthLeft'],
 'paxVivos':lambda r:r['red']['survivors'],'s':lambda r:r['seconds'],'dañoAzul':lambda r:r['red']['damage'],
 'tiros':lambda r:r['blue']['shots'],'blueProjDmg':lambda r:x(r,'blueProjDmg'),'guardSec':lambda r:x(r,'guardSeconds'),
 'win':lambda r:1.0 if r['winner']=='blue' else 0.0,'timeout':lambda r:1.0 if r['timeout'] else 0.0,
 'qr':lambda r:x(r,'act:quickRetarget'),'noShotIfr':lambda r:x(r,'act:noShot:iframeRetarget'),'iframeHits':lambda r:x(r,'iframeHits'),'survArc':lambda r:x(r,'blue.survRanged'),'survEsc':lambda r:x(r,'blue.survMelee'),'mountDeaths':lambda r:x(r,'mountDeaths'),'sinContacto':lambda r:1.0 if r['red']['damage']==0 and r['blue']['damage']==0 else 0.0}
for c in ['t404-p112-cab','t404-p144-cab']:
  a,b=by[c],by[c+'-off']; keys=sorted(set(a)&set(b))
  print(c,'n pares',len(keys),'qr>0 def',sum(x(a[k],'act:quickRetarget')>0 for k in a),'/',len(a),'qr>0 off',sum(x(b[k],'act:quickRetarget')>0 for k in b))
  for m,f in mets.items():
    d=[f(a[k])-f(b[k]) for k in keys]; n=len(d); mu=sum(d)/n; sd=math.sqrt(sum((v-mu)**2 for v in d)/(n-1)) if n>1 else 0
    se=sd/math.sqrt(n) if sd else 0
    ma=sum(f(a[k]) for k in keys)/n; mb=sum(f(b[k]) for k in keys)/n
    print(f"  {m:12s} def {ma:8.2f} off {mb:8.2f} Δ {mu:+8.2f} z {mu/se if se else 0:+.2f}")
print('--- B: pares sin corridas atascadas (stuck) en ningun brazo; reintentos fuera')
for c in ['t404-p112-cab','t404-p144-cab']:
  a,b=by[c],by[c+'-off']; keys=sorted(k for k in set(a)&set(b) if not a[k]['stuck'] and not b[k]['stuck'] and not a[k]['retried'] and not b[k]['retried'])
  print(c,'n pares',len(keys))
  for m in ['estricta','vivos','vidaAzul','paxVivos','s','dañoAzul','tiros','blueProjDmg','guardSec','survArc','survEsc','mountDeaths']:
    f=mets[m]; d=[f(a[k])-f(b[k]) for k in keys]; n=len(d); mu=sum(d)/n; sd=math.sqrt(sum((v-mu)**2 for v in d)/(n-1)); se=sd/math.sqrt(n) if sd else 0
    print(f"  {m:12s} def {sum(f(a[k]) for k in keys)/n:8.2f} off {sum(f(b[k]) for k in keys)/n:8.2f} Δ {mu:+8.2f} z {mu/se if se else 0:+.2f}")
