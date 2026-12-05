import json,statistics as st
R={}
for l in open('t403-escalera.jsonl'):
    r=json.loads(l)
    if r.get('control'): continue
    R.setdefault(r['scenario'],{})[r['seed']]=r
def pct(r,s): return 100*r[s]['healthLeft']/r['extra']['hp%s@0'%('Blue' if s=='blue' else 'Red')]
def dc(r,cb): return pct(r,'blue')-pct(r,'red') if cb else pct(r,'red')-pct(r,'blue')
for M in [76,78,82]:
    x=f't403-m64-c64-s{M}'; y=f't403-m64-s{M}-c64'
    ss=sorted(set(R[x])&set(R[y]))
    E=[(dc(R[x][s],True)+dc(R[y][s],False))/2 for s in ss]
    w=[(R[x][s]['winner']=='blue')+(R[y][s]['winner']=='red') for s in ss]
    q=[ (R[x][s]['extra'].get('act:quickRetarget',0)>0) for s in ss]+[(R[y][s]['extra'].get('act:quickRetarget',0)>0) for s in ss]
    hp=[R[x][s]['extra'].get('hpRed@0') for s in ss[:1]]+[R[y][s]['extra'].get('hpBlue@0') for s in ss[:1]]
    print(M,len(ss),f"E {st.mean(E):+.1f}±{st.stdev(E)/len(E)**.5:.1f}  cx {st.mean([dc(R[x][s],True) for s in ss]):+.1f} cy {st.mean([dc(R[y][s],False) for s in ss]):+.1f} win {50*st.mean(w):.0f}%  qr>0 {sum(q)}/{len(q)} hpInd {hp}")
