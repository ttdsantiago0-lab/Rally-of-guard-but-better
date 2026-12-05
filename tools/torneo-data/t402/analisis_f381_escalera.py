import json,statistics as st
R={}
for f,p in [('t402-escalera.jsonl','t402-'),('t402-quick.jsonl','t402-')]:
    for l in open(f):
        r=json.loads(l)
        if r.get('control'): continue
        R.setdefault(r['scenario'],{})[r['seed']]=r
def pct(r,s): return 100*r[s]['healthLeft']/r['extra']['hp%s@0'%('Blue' if s=='blue' else 'Red')]
def dc(r,cb): return pct(r,'blue')-pct(r,'red') if cb else pct(r,'red')-pct(r,'blue')
print(sorted(k for k in R if 'esc' in k or k.count('-')>=4)[:20])
for M in [70,74,78,82]:
    x=f't402-m64-c64-s{M}-q'; y=f't402-m64-s{M}-c64-q'
    if x not in R: print('miss',x); continue
    ss=sorted(set(R[x])&set(R[y]))
    E=[(dc(R[x][s],True)+dc(R[y][s],False))/2 for s in ss]
    w=[(R[x][s]['winner']=='blue')+(R[y][s]['winner']=='red') for s in ss]
    print(M,len(ss),f"E {st.mean(E):+.1f}±{st.stdev(E)/len(E)**.5:.1f} win {50*st.mean(w):.0f}%")
