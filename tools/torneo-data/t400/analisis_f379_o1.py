import json,sys,statistics as st
R={}
for l in open(sys.argv[1]):
    r=json.loads(l)
    if r.get('control'): continue
    R.setdefault(r['scenario'],{})[r['seed']]=r
b,q=R['t400-o1-pax48'],R['t400-o1-pax48-q']
seeds=sorted(set(b)&set(q)); print('paired',len(seeds), 'seeds', seeds[:3])
def g(r,k):
    if k=='surv': return r['blue']['survivors']
    if k=='hp': return r['blue']['healthLeft']
    if k=='shots': return r['blue']['shots']/8
    if k=='sec': return r['seconds']
    if k=='win': return 1 if r['winner']=='blue' else 0
    if k=='reddmg': return r['red']['damage']
    return r['extra'].get(k,0)
for k in ['win','surv','hp','shots','sec','reddmg','guardSeconds','iframeHits','act:quickRetarget','act:noShot:iframeRetarget','blueProjHit']:
    A=[g(b[s],k) for s in seeds];B=[g(q[s],k) for s in seeds];D=[y-x for x,y in zip(A,B)]
    se=st.stdev(D)/len(D)**.5 if len(D)>1 else 0
    print(f"{k:28s} base {st.mean(A):8.2f} q {st.mean(B):8.2f} d {st.mean(D):+7.2f} se {se:6.2f} z {st.mean(D)/se if se else 0:+.2f}")
print([k for k in b[seeds[0]]['extra'] if 'Retarget' in k or 'quick' in k])
print([k for k in q[seeds[0]]['extra'] if 'Retarget' in k or 'quick' in k])
