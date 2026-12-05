import json,sys,statistics as st
R={}
for l in open(sys.argv[1]):
    r=json.loads(l)
    if r.get('control'): continue
    R.setdefault(r['scenario'],{})[r['seed']]=r
pre=sys.argv[2] if len(sys.argv)>2 else 't402-'
def pct(r,side):
    return 100*r[side]['healthLeft']/r['extra']['hp%s@0'%('Blue' if side=='blue' else 'Red')]
def dc(r,compBlue):
    return pct(r,'blue')-pct(r,'red') if compBlue else pct(r,'red')-pct(r,'blue')
def comp_side(name): # 'c..-s..' => blue completo
    fam=name.split('-',2)[-1] if name.startswith(pre) else name
    return fam.split('-')[1].startswith('c') if pre=='t402-' else name.split('-')[1].startswith('c')
def m(x): return st.mean(x)
def se(x): return st.stdev(x)/len(x)**.5
def comp(r,cb,k):
    s='blue' if cb else 'red'; S='Blue' if cb else 'Red'
    if k=='shots/arq': return r[s]['shots']
    if k=='alive10': return r['extra'].get('alive%s@10'%S,0)
    if k=='win': return 1 if r['winner']==s else 0
    if k=='surv': return r[s]['survivors']
    if k=='sec': return r['seconds']
    return r['extra'].get(k,0)
for sc in sorted(R): print(sc,len(R[sc]))
fams=sorted({k[:-2] for k in R if k.endswith('-q')})
EB={}
for f in fams:
    b,q=R[f],R[f+'-q']; seeds=sorted(set(b)&set(q))
    cb=f.split('-')[2].startswith('c')
    A=[dc(b[s],cb) for s in seeds]; B=[dc(q[s],cb) for s in seeds]; D=[y-x for x,y in zip(A,B)]
    print(f"\n{f} n={len(seeds)} complBlue={cb} Dc base {m(A):+.1f}±{se(A):.1f}  q {m(B):+.1f}±{se(B):.1f}  d {m(D):+.1f}±{se(D):.1f} ({m(D)/se(D):+.1f}EE)")
    for k in ['win','surv','sec','shots/arq','alive10','act:quickRetarget','act:noShot:iframeRetarget','iframeHits','meleeHold']:
        a=[comp(b[s],cb,k) for s in seeds]; c=[comp(q[s],cb,k) for s in seeds]; d=[y-x for x,y in zip(a,c)]
        print(f"   {k:28s} base {m(a):8.2f} q {m(c):8.2f} d {m(d):+8.2f} ({(m(d)/se(d)) if se(d) else 0:+.1f}EE)")
    EB[f]=(seeds,A,B)
# E per family pair
import re
groups={}
for f in fams:
    g=f.split('-')[1]; groups.setdefault(g,[]).append(f)
print()
for f in fams: pass
pairs=[('m64','c64-s66','s66-c64'),('m64','c64-s70','s70-c64'),('m32','c32-s36','s36-c32'),('a64','c64-s76','s76-c64'),('m16','c16-s16','s16-c16')]
for g,x,y in pairs:
    fx,fy=f't402-{g}-{x}',f't402-{g}-{y}'
    if fx not in EB or fy not in EB: print('missing',fx,fy); continue
    sx,Ax,Bx=EB[fx]; sy,Ay,By=EB[fy]
    dx=dict(zip(sx,zip(Ax,Bx))); dy=dict(zip(sy,zip(Ay,By)))
    ss=sorted(set(dx)&set(dy))
    Eb=[(dx[s][0]+dy[s][0])/2 for s in ss]; Eq=[(dx[s][1]+dy[s][1])/2 for s in ss]; D=[b-a for a,b in zip(Eb,Eq)]
    print(f"{g} {x}/{y} n={len(ss)} Ebase {m(Eb):+.1f}±{se(Eb):.1f} Eq {m(Eq):+.1f}±{se(Eq):.1f} dE {m(D):+.1f}±{se(D):.1f} ({m(D)/se(D):+.1f}EE)")
