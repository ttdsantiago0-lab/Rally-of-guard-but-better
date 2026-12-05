# F391: quickRetarget defecto vs off en arcos a 32 (M=36,40) y 16 espejo. Uso: analisis_f391.py runs.jsonl
import json,sys,statistics as st
R={}
for l in open(sys.argv[1]):
    r=json.loads(l)
    if r.get('control'): continue
    R.setdefault(r['scenario'],{})[r['seed']]=r
def pct(r,s): return 100*r[s]['healthLeft']/r['extra']['hp%s@0'%('Blue' if s=='blue' else 'Red')]
def dc(r,cb): return pct(r,'blue')-pct(r,'red') if cb else pct(r,'red')-pct(r,'blue')
m=st.mean
def se(x): return st.stdev(x)/len(x)**.5
for fam,M in (('a32',36),('a32',40),('a16',16)):
    E={}
    for arm in ('','-off'):
        X=R[f't411-{fam}-c{fam[1:]}-s{M}{arm}']; Y=R[f't411-{fam}-s{M}-c{fam[1:]}{arm}']; ss=sorted(set(X)&set(Y))
        E[arm]={s:(dc(X[s],True)+dc(Y[s],False))/2 for s in ss}
        e=list(E[arm].values()); a=[dc(X[s],True) for s in ss]; b=[dc(Y[s],False) for s in ss]
        wc=100*m([X[s]['winner']=='blue' for s in ss]); wr=100*m([Y[s]['winner']=='red' for s in ss])
        qrc=sum(1 for s in ss if X[s]['extra'].get('act:quickRetarget',0)>0); qrs=sum(1 for s in ss if Y[s]['extra'].get('act:quickRetarget',0)>0)
        qmean=m([X[s]['extra'].get('act:quickRetarget',0) for s in ss])
        nc=int(fam[1:]); 
        print(f"{fam} M={M} arm={arm or 'def'} n={len(ss)} E {m(e):+.1f}±{se(e):.1f} ({m(e)/se(e):+.1f}EE) Dc c-s {m(a):+.1f} s-c {m(b):+.1f} | gana compl {wc:.0f}/{wr:.0f}% "
              f"vivos compl {m([X[s]['blue']['survivors'] for s in ss]):.1f}/{m([Y[s]['red']['survivors'] for s in ss]):.1f} indiv {m([X[s]['red']['survivors'] for s in ss]):.1f}/{m([Y[s]['blue']['survivors'] for s in ss]):.1f} "
              f"seg {m([X[s]['seconds'] for s in ss]):.1f}/{m([Y[s]['seconds'] for s in ss]):.1f} tiros/arq compl {m([X[s]['blue']['shots'] for s in ss])/nc:.1f}/{m([Y[s]['red']['shots'] for s in ss])/nc:.1f} "
              f"iframeHits {m([X[s]['extra'].get('iframeHits',0) for s in ss]):.0f}/{m([Y[s]['extra'].get('iframeHitsRed',0) for s in ss]):.0f} qr>0 {qrc}/{qrs} qr̄ {qmean:.1f} timeout {sum(X[s]['timeout'] or Y[s]['timeout'] for s in ss)}")
        if arm=='':
            x=X[ss[0]]; print('   start',x['blue']['start'],x['red']['start'],{k:v for k,v in x['extra'].items() if k.startswith('kit:')}, [k for k in x['extra'] if k.startswith('off')][:12])
    ss=sorted(set(E[''])&set(E['-off'])); d=[E[''][s]-E['-off'][s] for s in ss]
    print(f"  ΔE def-off {m(d):+.1f}±{se(d):.1f} ({m(d)/se(d):+.1f}EE) n={len(ss)}")
