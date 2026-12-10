# F465: aporte de cada pieza = Dc(full) - Dc(sin pieza), pareado por semilla, por terreno; caída monte - llano.
# Dc = vida % azul (completo) - vida % rojo (individual).
import json,statistics as st
D={}
for l in open('runs.jsonl'):
    r=json.loads(l)
    if r.get('control'): continue
    D.setdefault(r['scenario'][5:],{})[r['seed']]=r
def pct(r,s): return 100*r[s]['healthLeft']/r['extra']['hp%s@0'%('Blue' if s=='blue' else 'Red')]
def dc(r): return pct(r,'blue')-pct(r,'red')
def m(v): return st.mean(v), st.stdev(v)/len(v)**.5
for k,rr in sorted(D.items()):
    rr=list(rr.values())
    a,e=m([dc(r) for r in rr])
    qr=sum(1 for r in rr if r['extra'].get('act:quickRetarget',0)>0)
    kb=sorted({(r['extra'].get('kit:bow'),r['extra'].get('kit:iron_sword')) for r in rr})
    print(f"{k:18s} n={len(rr)} Dc {a:+6.1f} ± {e:.1f} win {100*st.mean([r['winner']=='blue' for r in rr]):3.0f}% vivA {st.mean([r['blue']['survivors'] for r in rr]):.1f} vivR {st.mean([r['red']['survivors'] for r in rr]):.1f} seg {st.mean([r['seconds'] for r in rr]):.1f} max {max(r['seconds'] for r in rr)} to {sum(r['timeout'] for r in rr)} start {sorted({(r['blue']['start'],r['red']['start']) for r in rr})} kit {kb} qr {qr}/{len(rr)}")
for p in ('nofire','notarget','noform'):
    A={}
    for T in ('flat','mountain'):
        f,x=D[f'{T}-full'],D[f'{T}-{p}']; ss=sorted(set(f)&set(x))
        A[T]={s:dc(f[s])-dc(x[s]) for s in ss}
        a,e=m(list(A[T].values())); print(f"{p:9s} {T:8s} aporte {a:+6.1f} ± {e:.1f} ({a/e:+.1f} EE) n={len(ss)}")
    ss=sorted(set(A['flat'])&set(A['mountain'])); a,e=m([A['mountain'][s]-A['flat'][s] for s in ss])
    print(f"{p:9s} monte-llano {a:+6.1f} ± {e:.1f} ({a/e:+.1f} EE)")
