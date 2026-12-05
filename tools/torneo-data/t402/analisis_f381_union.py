import json,statistics as st
def load(f,pre):
    R={}
    for l in open(f):
        r=json.loads(l)
        if r.get('control'): continue
        R.setdefault(r['scenario'].replace(pre,''),{})[r['seed']]=r
    return R
def pct(r,s): return 100*r[s]['healthLeft']/r['extra']['hp%s@0'%('Blue' if s=='blue' else 'Red')]
def dc(r,cb): return pct(r,'blue')-pct(r,'red') if cb else pct(r,'red')-pct(r,'blue')
for x,y in [('m64-c64-s66','m64-s66-c64'),('m64-c64-s70','m64-s70-c64'),('m32-c32-s36','m32-s36-c32'),('a64-c64-s76','a64-s76-c64')]:
    D=[]
    for f,p in [('../t400/runs.jsonl','t400-'),('t402-quick.jsonl','t402-')]:
        R=load(f,p)
        for s in R[x]:
            Eb=(dc(R[x][s],True)+dc(R[y][s],False))/2; Eq=(dc(R[x+'-q'][s],True)+dc(R[y+'-q'][s],False))/2
            D.append(Eq-Eb)
    m=st.mean(D); se=st.stdev(D)/len(D)**.5
    print(x,len(D),f"{m:+.1f}±{se:.1f} ({m/se:.1f}EE)")
