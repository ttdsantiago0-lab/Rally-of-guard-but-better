# F405: como analisis_f380.py (t401) con t425 y las medidas v2 pairShareContact*/pairAssignDist.
import json,sys,statistics as st,collections
R=collections.defaultdict(dict)
for l in open(sys.argv[1]):
    r=json.loads(l)
    if r.get('control'): continue
    R[r['scenario']][r['rep']]=r
def comp(name):
    k=name.replace('t425-','').replace('-p','')
    return 'blue' if k.startswith('c') else 'red'
def dc(r,name):
    c=comp(name); s='red' if c=='blue' else 'blue'
    return 100*(r[c]['survivors']/r[c]['start']-r[s]['survivors']/r[s]['start'])
def ms(x): 
    m=st.mean(x); e=st.stdev(x)/len(x)**.5; return m,e
print("row n win% pairShareC base/tag meleeHold base/tag pair:assign pair:refused  Dc base / tag")
for k in ['c8-s8','s8-c8','c16-s16','s16-c16','c16-s17','s17-c16','v12']:
    b=R['t425-'+k]; t=R['t425-'+k+'-p']; n=len(b); 
    c=comp(k) if k!='v12' else 'blue'; C='Blue' if c=='blue' else 'Red'
    ps=lambda D: st.mean(r['extra'].get('pairShare'+C,0) for r in D.values())
    mh=lambda D: st.mean(r['extra'].get('meleeHold',0) for r in D.values())
    pa=lambda D: st.mean(r['extra'].get('pair:assign',0) for r in D.values())
    pc=lambda D: st.mean(r['extra'].get('pairShareContact'+C,0) for r in D.values())
    pd=lambda D: st.mean(r['extra'].get('pairAssignDist',0) for r in D.values())
    pr=lambda D: st.mean(r['extra'].get('pair:refused',0) for r in D.values())
    w=lambda D: 100*st.mean(r['winner']==c for r in D.values())
    dm=lambda D: (min(r['blue']['damage'] for r in D.values()),min(r['red']['damage'] for r in D.values()))
    st_ok=all(r['blue']['start']>0 for r in list(b.values())+list(t.values()))
    if k!='v12':
        db=ms([dc(b[i],k) for i in b]); dt=ms([dc(t[i],k) for i in t])
        dd=ms([dc(t[i],k)-dc(b[i],k) for i in b if i in t])
    else: db=dt=dd=(0,0)
    print(f"{k:8} {n}/{len(t)} {w(b):.0f}/{w(t):.0f} {ps(b):.2f}/{ps(t):.2f} {mh(b):.0f}/{mh(t):.0f} {pa(b):.1f}/{pa(t):.1f} {pr(b):.1f}/{pr(t):.1f}  {db[0]:+.1f}±{db[1]:.1f} / {dt[0]:+.1f}±{dt[1]:.1f}  d={dd[0]:+.1f}±{dd[1]:.1f}  dmgmin b{dm(b)} t{dm(t)} CONTACT {pc(b):.2f}/{pc(t):.2f} adist {pd(t):.2f} start{b[0]['blue']['start']},{b[0]['red']['start']}")
def E(pref,M,cn=None):
    pass
for size,pairs in [(8,[('c8-s8','s8-c8')]),(16,[('c16-s16','s16-c16')]),(17,[('c16-s17','s17-c16')])]:
    a,bb=pairs[0]
    for suf in ['','-p']:
        A=R['t425-'+a+suf];B=R['t425-'+bb+suf]
        e=[.5*(dc(A[i],a)+dc(B[i],bb)) for i in A]
        m,s=ms(e); print(size,suf or 'base',f"E={m:+.1f}±{s:.1f}")
    A0=R['t425-'+a];B0=R['t425-'+bb];A1=R['t425-'+a+'-p'];B1=R['t425-'+bb+'-p']
    d=[.5*(dc(A1[i],a)+dc(B1[i],bb))-.5*(dc(A0[i],a)+dc(B0[i],bb)) for i in A0]
    m,s=ms(d); print(size,f"  dE={m:+.1f}±{s:.1f} ({m/s:.1f} EE)")
# v12
b=R['t425-v12'];t=R['t425-v12-p']
d=[t[i]['blue']['survivors']-b[i]['blue']['survivors'] for i in b]; m,s=ms(d)
print('v12 alive base',ms([r['blue']['survivors'] for r in b.values()]),'tag',ms([r['blue']['survivors'] for r in t.values()]),f'd={m:+.2f}±{s:.2f}')
print('v12 hpLeft', ms([r['blue']['healthLeft'] for r in b.values()]), ms([r['blue']['healthLeft'] for r in t.values()]))
