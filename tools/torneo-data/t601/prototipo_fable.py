import sys,glob,collections
sys.path.insert(0,'tools')
import confianza as C
paths=glob.glob('tools/torneo-data/t582/*.jsonl')+['tools/torneo-data/t583/runs.jsonl','tools/torneo-data/t591/runs.jsonl']
sd=C.sides(C.load(paths,None),r'.')
def qser(v,w):
    HA0,HE0,nA0,nE0=v[0]; cA,cE=HA0,HE0; kA,kE=nA0,nE0; lA=lE=0.0; q=[];fa=[]
    for i,(HA,HE,nA,nE) in enumerate(v):
        if i:
            pHA,pHE,pnA,pnE=v[i-1]
            if nA>pnA: cA+=max(0,HA-pHA); kA+=nA-pnA
            else: lA+=max(0,pHA-HA)
            if nE>pnE: cE+=max(0,HE-pHE); kE+=nE-pnE
            else: lE+=max(0,pHE-HE)
        fA=min(1,lA/cA) if cA>0 else 1; fE=min(1,lE/cE) if cE>0 else 1
        num=(1-fA)*fE; den=num+(1-fE)*fA; m=0.5 if den<=0 else num/den
        p=C.prior(HA,nA,HE,nE); k=C.weight(lA+lE,cA+cE)
        q.append((1-k)*p+k*m-w*(1-nA/kA)); fa.append(fA)
    return q,fa
rows=sys.argv[1].split(',')
for w in (0,0.5,0.75,1.0):
    print('w',w)
    agg={}
    for s in sd:
        k=(s['run']['scenario'],s['side'])
        if not any(r in k[0] for r in rows): continue
        q,fa=qser(s['v'],w); b=C.break_index(q,fa,s['dmg'],'R2')
        a=agg.setdefault(k,[0,0,0,0,0.0,0.0]); a[0]+=1; a[1]+=s['won']==1
        if b>=0:
            a[2]+=1; a[3]+=s['won']==1; a[4]+=s['v'][b][2]; a[5]+=s['v'][b][3]
    for k,a in sorted(agg.items()):
        print('  %-18s %-4s n=%3d gana=%3d quiebra=%3d (ganando %3d) vivos@q propios %.1f enem %.1f'%(k[0],k[1],a[0],a[1],a[2],a[3],a[4]/max(1,a[2]),a[5]/max(1,a[2])))
