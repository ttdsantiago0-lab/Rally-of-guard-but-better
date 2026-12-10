import json,statistics as st
D={}
for l in open('runs.jsonl'):
    r=json.loads(l)
    if r.get('control'): continue
    D.setdefault(r['scenario'][5:],{})[r['seed']]=r
def pct(r,s): return 100*r[s]['healthLeft']/r['extra']['hp%s@0'%('Blue' if s=='blue' else 'Red')]
def dc(r,cb): return pct(r,'blue')-pct(r,'red') if cb else pct(r,'red')-pct(r,'blue')
def m(v): return st.mean(v), st.stdev(v)/len(v)**.5
Es={}
for T in ('flat','mountain','forest'):
    x,y=D[f'{T}-c8-s8'],D[f'{T}-s8-c8']; ss=sorted(set(x)&set(y))
    Es[T]={s:(dc(x[s],True)+dc(y[s],False))/2 for s in ss}; a,e=m(list(Es[T].values()))
    print(f"{T} n={len(ss)} Ē {a:+6.1f} ± {e:.1f} ({a/e:+.1f} EE)")
    for n,cb in ((f'{T}-c8-s8',True),(f'{T}-s8-c8',False)):
        rr=list(D[n].values()); w=st.mean([(r['winner']=='blue')==cb for r in rr])*100
        c='blue' if cb else 'red'; i='red' if cb else 'blue'
        kb=sorted({(r['extra'].get('kit:bow'),r['extra'].get('kit:iron_sword')) for r in rr})
        qr=sum(1 for r in rr if r['extra'].get('act:quickRetarget',0)>0)
        print(f"   {n:16s} Dc {st.mean([dc(r,cb) for r in rr]):+6.1f} winC {w:3.0f}% vivC {st.mean([r[c]['survivors'] for r in rr]):4.1f} vivI {st.mean([r[i]['survivors'] for r in rr]):4.1f} seg {st.mean([r['seconds'] for r in rr]):4.1f} max {max(r['seconds'] for r in rr)} kit {kb} start {sorted({(r['blue']['start'],r['red']['start']) for r in rr})} to {sum(r['timeout'] for r in rr)} qr {qr}/{len(rr)}")
for T in ('mountain','forest'):
    ss=sorted(set(Es[T])&set(Es['flat'])); x,e=m([Es[T][s]-Es['flat'][s] for s in ss])
    print(f"{T}-flat {x:+.1f} ± {e:.1f} ({x/e:+.1f} EE)")
