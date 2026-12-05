import json,statistics as st
R={}
for l in open('t403-qr-defecto.jsonl'):
    r=json.loads(l)
    if r.get('control'): continue
    R.setdefault(r['scenario'],{})[r['seed']]=r
def pct(r,s): return 100*r[s]['healthLeft']/r['extra']['hp%s@0'%('Blue' if s=='blue' else 'Red')]
def dc(r,cb): return pct(r,'blue')-pct(r,'red') if cb else pct(r,'red')-pct(r,'blue')
res={}
for suf,name in [('','defecto'),('-q','etiqueta'),('-off','apagado')]:
    x='t403-m64-c64-s66'+suf; y='t403-m64-s66-c64'+suf
    ss=sorted(set(R[x])&set(R[y]))
    E={s:(dc(R[x][s],True)+dc(R[y][s],False))/2 for s in ss}; res[name]=E
    w=[(R[x][s]['winner']=='blue')+(R[y][s]['winner']=='red') for s in ss]
    qx=sum(R[x][s]['extra'].get('act:quickRetarget',0)>0 for s in ss)
    qy=sum(R[y][s]['extra'].get('act:quickRetarget',0)>0 for s in ss)
    sh=st.mean(R[x][s]['blue'].get('shots',0) for s in ss)
    sec=st.mean([R[x][s]['seconds'] for s in ss]+[R[y][s]['seconds'] for s in ss])
    v=st.mean([R[x][s]['blue']['survivors'] for s in ss]+[R[y][s]['red']['survivors'] for s in ss])
    mh=st.mean(R[x][s]['extra'].get('act:meleeHold',0) for s in ss)
    e=list(E.values())
    print(name,len(ss),f"E {st.mean(e):+.1f}±{st.stdev(e)/len(e)**.5:.1f} cs {st.mean(dc(R[x][s],True) for s in ss):+.1f} sc {st.mean(dc(R[y][s],False) for s in ss):+.1f} win {50*st.mean(w):.0f}% qr>0 cs {qx}/{len(ss)} sc {qy}/{len(ss)} shots(c-s azul) {sh:.0f} vivosComp {v:.1f} seg {sec:.1f} meleeHold {mh:.0f}")
for a,b in [('defecto','apagado'),('defecto','etiqueta')]:
    ss=sorted(set(res[a])&set(res[b])); d=[res[a][s]-res[b][s] for s in ss]
    print(a,'-',b,len(ss),f"{st.mean(d):+.1f}±{st.stdev(d)/len(d)**.5:.1f}  ({st.mean(d)/(st.stdev(d)/len(d)**.5):.1f} EE)")
