# F442: 3.a semilla cabana v14 + v16 (t462, seed 53700), completo vs -solo; union v14 con F434 (t454) y F438 (t458).
import json,statistics as st
def load(p,pre):
    F={}
    for l in open(p):
        d=json.loads(l)
        if d['control']: continue
        F.setdefault(d['scenario'].replace(pre,''),{})[d['rep']]=d
    return F
A=load('t462/runs.jsonl','t462-dung-'); B=load('t458/runs.jsonl','t458-dung-'); C=load('t454/runs.jsonl','t454-dung-')
m=st.mean
def se(v): return st.stdev(v)/len(v)**.5
def x(d,k): return d['extra'].get(k,0)
def top(d): return d['timeout'] or d['seconds']>=179
for r in sorted(A):
    ds=list(A[r].values())
    print(r,'n',len(ds),'tope %d'%sum(top(d) for d in ds),'gana %.0f%%'%(100*m([d['winner']=='blue' for d in ds])),'s %.1f'%m([d['seconds'] for d in ds]),
      'esc %.2f±%.2f arc %.2f'%(m([x(d,'blue.survMelee') for d in ds]),se([x(d,'blue.survMelee') for d in ds]),m([x(d,'blue.survRanged') for d in ds])),'vida %.1f'%m([d['blue']['healthLeft'] for d in ds]),
      'meleeHold %.0f focusFormed %.1f'%(m([x(d,'meleeHold') for d in ds]),m([x(d,'act:focusFormed') for d in ds])),
      'blocks min %s guard %s'%(min(x(d,'struct:blocks') for d in ds),sorted({x(d,'struct:guardians') for d in ds})))
fs=[('escudos',lambda d:x(d,'blue.survMelee')),('vida',lambda d:d['blue']['healthLeft']),('arcos',lambda d:x(d,'blue.survRanged')),('s',lambda d:d['seconds']),('limpia',lambda d:100*(d['winner']=='blue'))]
def diff(F,N,f,keep=None):
    a=F[f'ac-v{N}']; b=F[f'ac-v{N}-solo']; ks=sorted(set(a)&set(b))
    if keep: ks=[i for i in ks if keep(a[i]) and keep(b[i])]
    return [f(a[i])-f(b[i]) for i in ks]
def fmt(v): return f'{m(v):+.2f}±{se(v):.2f} ({m(v)/se(v) if se(v) else 0:+.1f} EE) n={len(v)}'
for N in (14,16):
    for name,f in fs:
        v=diff(A,N,f); s=f'  v{N} {name}: lote {fmt(v)}'
        if N==14: s+=f' | union3 {fmt(v+diff(B,N,f)+diff(C,N,f))}'
        print(s)
for name,f in fs:
    d14=diff(A,14,f); d16=diff(A,16,f); dd=[a-b for a,b in zip(d16,d14)]
    print(f'  D(v16)-D(v14) {name}: {fmt(dd)}')
nt=lambda d: not top(d)
print('  v16 escudos solo terminadas:',fmt(diff(A,16,fs[0][1],nt)))
