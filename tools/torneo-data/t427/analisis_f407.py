import json,statistics as st,sys
R={}
for l in open('runs.jsonl'):
    r=json.loads(l)
    if r.get('control'): continue
    R.setdefault(r['scenario'][5:],{})[r['seed']]=r
def pct(r,s): return 100*r[s]['healthLeft']/r['extra']['hp%s@0'%('Blue' if s=='blue' else 'Red')]
def dc(r,cb): return pct(r,'blue')-pct(r,'red') if cb else pct(r,'red')-pct(r,'blue')
def m(v): return st.mean(v), st.stdev(v)/len(v)**.5
def E(x,y):
    ss=sorted(set(R[x])&set(R[y]))
    return {s:(dc(R[x][s],True)+dc(R[y][s],False))/2 for s in ss}
def show(lbl,d):
    a,e=m(list(d.values())); print(f"{lbl:28s} n={len(d)} {a:+6.1f} ± {e:.1f}"); return d
def diff(lbl,a,b):
    ss=sorted(set(a)&set(b)); v=[a[s]-b[s] for s in ss]; x,e=m(v)
    print(f"  Δ {lbl:24s} {x:+6.1f} ± {e:.1f}  ({x/e if e else 0:+.1f} EE)")
pairs={'76':('c64-s76','s76-c64'),'78':('c64-s78','s78-c64'),'78al':('c64-s78al','s78al-c64'),'76cr':('c64-s76cr','s76cr-c64'),
'64col':('c64-s64col','s64col-c64'),'64aj':('c64-s64aj','s64aj-c64'),'64ed':('c64-s64ed','s64ed-c64'),
'D-aj':('c64aj-s64','s64-c64aj'),'D-ed':('c64ed-s64','s64-c64ed')}
Es={k:show(k,E(*v)) for k,v in pairs.items()}
# rep control: one orientation, compare Dc c-s
rep={s:dc(R['c64-s78-rep'][s],True) for s in R['c64-s78-rep']}; base={s:dc(R['c64-s78'][s],True) for s in R['c64-s78']}
show('Dc c64-s78',base); show('Dc c64-s78-rep',rep); diff('rep-base',rep,base)
print('B:'); diff('78al-78',Es['78al'],Es['78']); diff('76cr-76',Es['76cr'],Es['76'])
print('C:'); diff('aj-col',Es['64aj'],Es['64col']); diff('ed-col',Es['64ed'],Es['64col'])
print('D:'); diff('Daj-col',Es['D-aj'],Es['64col']); diff('Ded-col',Es['D-ed'],Es['64col'])
# per orientation
print('orient Dc c-s / s-c, win completo, vivos completo, s, kit:bow/kit:sword azul, tiros/arquero azul')
for k,(x,y) in pairs.items():
    for n,cb in ((x,True),(y,False)):
        rr=list(R[n].values())
        w=st.mean([(r['winner']=='blue')==cb for r in rr])*100
        viv=st.mean([r['blue' if cb else 'red']['survivors'] for r in rr])
        kb=sorted({r['extra'].get('kit:bow') for r in rr}); ks=sorted({r['extra'].get('kit:iron_sword') for r in rr})
        tpa=st.mean([r['blue']['shots']/max(1,r['extra'].get('kit:bow',1)) for r in rr])
        st_=sorted({(r['blue']['start'],r['red']['start']) for r in rr})
        print(f"{n:14s} Dc {st.mean([dc(r,cb) for r in rr]):+6.1f} win {w:3.0f}% viv {viv:5.1f} seg {st.mean([r['seconds'] for r in rr]):4.1f} kit {kb}/{ks} t/a {tpa:5.1f} start {st_} timeout {sum(r['timeout'] for r in rr)}")
# control vs F382 (t403-escalera, misma seed 41800)
P={}
for l in open('../t403/t403-escalera.jsonl'):
    r=json.loads(l)
    if r.get('control'): continue
    P.setdefault(r['scenario'],{})[r['seed']]=r
for M in ('76','78'):
    x,y=P[f't403-m64-c64-s{M}'],P[f't403-m64-s{M}-c64']
    old={s:(dc(x[s],True)+dc(y[s],False))/2 for s in set(x)&set(y)}
    show(f'F382 {M}',old); diff(f'{M} hoy-F382',Es[M],old)
