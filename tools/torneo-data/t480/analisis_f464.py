# F464: Ē(mountain)-Ē(flat) en t480 (seed 58000) y unido con t476/F460 (seed 57300).
# Regla de unión: diferencias pareadas por semilla de los dos lotes juntas (n = 60), media y EE.
import json,statistics as st,sys
def load(f,pre):
    D={}
    for l in open(f):
        r=json.loads(l)
        if r.get('control'): continue
        D.setdefault(r['scenario'][len(pre):],{})[r['seed']]=r
    return D
def pct(r,s): return 100*r[s]['healthLeft']/r['extra']['hp%s@0'%('Blue' if s=='blue' else 'Red')]
def dc(r,cb): return pct(r,'blue')-pct(r,'red') if cb else pct(r,'red')-pct(r,'blue')
def m(v): return st.mean(v), st.stdev(v)/len(v)**.5
def E(D,T):
    x,y=D[f'{T}-c8-s8'],D[f'{T}-s8-c8']; ss=sorted(set(x)&set(y))
    return {s:(dc(x[s],True)+dc(y[s],False))/2 for s in ss}
diffs=[]
for f,pre in (('runs.jsonl','t480-'),('../t476/runs.jsonl','t476-')):
    D=load(f,pre); print('==',f)
    Es={T:E(D,T) for T in ('flat','mountain')}
    for T in Es:
        a,e=m(list(Es[T].values())); print(f"{T} n={len(Es[T])} Ē {a:+6.1f} ± {e:.1f} ({a/e:+.1f} EE)")
        for n,cb in ((f'{T}-c8-s8',True),(f'{T}-s8-c8',False)):
            rr=list(D[n].values()); w=st.mean([(r['winner']=='blue')==cb for r in rr])*100
            c='blue' if cb else 'red'; i='red' if cb else 'blue'
            kb=sorted({(r['extra'].get('kit:bow'),r['extra'].get('kit:iron_sword')) for r in rr})
            qr=sum(1 for r in rr if r['extra'].get('act:quickRetarget',0)>0)
            print(f"   {n:16s} Dc {st.mean([dc(r,cb) for r in rr]):+6.1f} winC {w:3.0f}% vivC {st.mean([r[c]['survivors'] for r in rr]):4.1f} vivI {st.mean([r[i]['survivors'] for r in rr]):4.1f} seg {st.mean([r['seconds'] for r in rr]):4.1f} max {max(r['seconds'] for r in rr)} kit {kb} start {sorted({(r['blue']['start'],r['red']['start']) for r in rr})} to {sum(r['timeout'] for r in rr)} qr {qr}/{len(rr)}")
    ss=sorted(set(Es['mountain'])&set(Es['flat'])); d=[Es['mountain'][s]-Es['flat'][s] for s in ss]; diffs+=d
    x,e=m(d); print(f"mountain-flat n={len(d)} {x:+.1f} ± {e:.1f} ({x/e:+.1f} EE)")
x,e=m(diffs); print(f"UNION mountain-flat n={len(diffs)} {x:+.1f} ± {e:.1f} ({x/e:+.1f} EE)")
