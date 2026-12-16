import json,sys,statistics as st
def load(f):
  d={}
  for l in open(f):
    r=json.loads(l)
    if r["control"]: continue
    d[(r["scenario"],r["rep"])]=r
  return d
def pct(r,side):
  return 100*r[side]["healthLeft"]/r["extra"][f"hp{side.capitalize()}@0"]
def rows(ds):
  out={}
  for fam in "xa":
    for m in (12,14,16):
      E=[];win=[];vr=[];vg=[];sec=[]
      for i,d in enumerate(ds):
        for rep in range(30):
          b=d[(f"t543-{fam}-r8-gv{m}",rep)]; g=d[(f"t543-{fam}-gv{m}-r8",rep)]
          dcb=pct(b,"blue")-pct(b,"red"); dcr=pct(g,"red")-pct(g,"blue")
          E.append((dcb+dcr)/2)
          win+= [b["winner"]=="blue", g["winner"]=="red"]
          vr+=[b["blue"]["survivors"],g["red"]["survivors"]]; vg+=[b["red"]["survivors"],g["blue"]["survivors"]]
          sec+=[b["seconds"],g["seconds"]]
      n=len(E); m_=st.mean(E); se=st.stdev(E)/n**.5
      out[(fam,m)]=m_
      print(f"{'mixto' if fam=='x' else 'arcos'} {m} n={n} gana={100*st.mean(win):.0f}% vivos {st.mean(vr):.2f}/{st.mean(vg):.2f} E={m_:+.1f}±{se:.1f} ({abs(m_)/se:.1f}EE) s={st.mean(sec):.1f}")
  for fam in "xa":
    for a,b in ((12,14),(14,16)):
      ea,eb=out[(fam,a)],out[(fam,b)]
      if ea>=0>eb: print(fam,"M*=",round(a+(b-a)*ea/(ea-eb),2),"factor",round((a+(b-a)*ea/(ea-eb))/8,2))
fs=sys.argv[1:]
print("== cada lote"); 
for f in fs: print(f); rows([load(f)])
if len(fs)>1: print("== union"); rows([load(f) for f in fs])
