import sys; sys.path.insert(0,sys.argv[1])
from an_lib import *
rows=load(sys.argv[1]+'/runs.jsonl')
strict=lambda r: 1.0 if (r['winner']=='blue' and not r['timeout']) else 0.0
for f in ('e4a4','s4a4','juego'):
    print('==',f)
    for arm in ('', '-stale','-stale400'):
        s='t428-'+f+arm; rs=rows[s]; n=len(rs)
        sr=[r['extra'].get('act:staleRelease',0) for r in rs]
        mean=lambda k: S.mean(get(r,k) for r in rs)
        print(f'{s} n={n} strict={100*S.mean(map(strict,rs)):.0f}% to={sum(r["timeout"] for r in rs)} viv={mean("blue.survivors"):.2f} melee/rng={mean("blue.survMelee"):.2f}/{mean("blue.survRanged"):.2f} pax={mean("red.survivors"):.2f} vida={mean("blue.healthLeft"):.0f} s={mean("seconds"):.0f} stale={S.mean(sr):.0f} ({sum(x>0 for x in sr)}/{n}) dinRout={mean("din:R:out"):.2f} dinRin={mean("din:R:in"):.2f}')
    b=rows['t428-'+f]
    for arm in ('-stale','-stale400'):
        a=rows['t428-'+f+arm]; print(' ',arm,'- base')
        for k,nm in ((strict,'estricta'),('blue.survivors','vivos'),('red.survivors','pax'),('blue.healthLeft','vida'),('seconds','s'),('blue.survRanged','arcos')): pair(a,b,k,nm)
    print('  -stale400 - -stale'); a=rows['t428-'+f+'-stale400']; c=rows['t428-'+f+'-stale']
    for k,nm in ((strict,'estricta'),('blue.survivors','vivos'),('red.survivors','pax'),('blue.healthLeft','vida'),('seconds','s'),('act:staleRelease','stale')): pair(a,c,k,nm)
