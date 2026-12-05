# F386: defecto (quickRetarget on) - off, mixto 32 y 16; union con F379 (t400: base=off, -q=on).
import json,sys,statistics as st
def load(f):
    R={}
    for l in open(f):
        r=json.loads(l)
        if r.get('control'): continue
        R.setdefault(r['scenario'],{})[r['seed']]=r
    return R
def pct(r,s): return 100*r[s]['healthLeft']/r['extra']['hp%s@0'%('Blue' if s=='blue' else 'Red')]
def dc(r,cb): return pct(r,'blue')-pct(r,'red') if cb else pct(r,'red')-pct(r,'blue')
m=st.mean
def se(x): return st.stdev(x)/len(x)**.5
def comp(r,cb,k):
    s='blue' if cb else 'red'
    if k=='win': return 100*(r['winner']==s)
    if k=='surv': return r[s]['survivors']
    if k=='sec': return r['seconds']
    if k=='shots': return r[s]['shots']
    return r['extra'].get(k,0)
A=load(sys.argv[1]); B=load(sys.argv[2]) if len(sys.argv)>2 else {}
def arms(R,pre,fam,onsuf,offsuf): return R[pre+fam+offsuf],R[pre+fam+onsuf]
def E(R,pre,g,x,y,onsuf,offsuf):
    out={}
    for side,cb in ((x,True),(y,False)):
        off,on=arms(R,pre,f'{g}-{side}',onsuf,offsuf)
        for s in set(off)&set(on): out.setdefault(s,[]).append((dc(off[s],cb),dc(on[s],cb)))
    ss=sorted(s for s in out if len(out[s])==2)
    Eo=[(out[s][0][0]+out[s][1][0])/2 for s in ss]; Ei=[(out[s][0][1]+out[s][1][1])/2 for s in ss]
    return ss,Eo,Ei
for g,x,y in [('m32','c32-s36','s36-c32'),('m16','c16-s16','s16-c16')]:
    ss,Eo,Ei=E(A,'t406-',g,x,y,'','-off'); D=[b-a for a,b in zip(Eo,Ei)]
    print(f"{g} F386 n={len(ss)} Eoff {m(Eo):+.1f}±{se(Eo):.1f} Edef {m(Ei):+.1f}±{se(Ei):.1f} dE {m(D):+.1f}±{se(D):.1f} ({m(D)/se(D):+.1f}EE)")
    if B:
        s2,Eo2,Ei2=E(B,'t400-',g,x,y,'-q','')
        D2=[b-a for a,b in zip(Eo2,Ei2)]; U=D+D2
        print(f"   F379 n={len(s2)} dE {m(D2):+.1f}±{se(D2):.1f}; union n={len(U)} Eoff {m(Eo+Eo2):+.1f} Edef {m(Ei+Ei2):+.1f} dE {m(U):+.1f}±{se(U):.1f} ({m(U)/se(U):+.1f}EE)")
    for side,cb in ((x,True),(y,False)):
        off,on=arms(A,'t406-',f'{g}-{side}','','-off'); ss=sorted(set(off)&set(on))
        a=[dc(off[s],cb) for s in ss]; c=[dc(on[s],cb) for s in ss]; d=[q-p for p,q in zip(a,c)]
        print(f"  {side} Dc off {m(a):+.1f} def {m(c):+.1f} d {m(d):+.1f} ({m(d)/se(d):+.1f}EE)")
        for k in ['win','surv','sec','shots','act:quickRetarget']:
            a=[comp(off[s],cb,k) for s in ss]; c=[comp(on[s],cb,k) for s in ss]; d=[q-p for p,q in zip(a,c)]
            z=(m(d)/se(d)) if se(d) else 0
            print(f"     {k:20s} off {m(a):8.2f} def {m(c):8.2f} d {m(d):+7.2f} ({z:+.1f}EE)")
        if cb:
            n=sum(1 for s in ss if on[s]['extra'].get('act:quickRetarget',0)>0); z=sum(1 for s in ss if off[s]['extra'].get('act:quickRetarget',0)==0)
            print(f"     vida: def>0 {n}/{len(ss)}  off==0 {z}/{len(ss)}")
        else:
            print(f"     vida s-c: off act>0 {sum(1 for s in ss if off[s]['extra'].get('act:quickRetarget',0)>0)}")
    print()
