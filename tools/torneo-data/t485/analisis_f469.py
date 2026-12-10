# F469 / t485: ordT90 y ordTickP99 por brazo, pareados contra base (por semilla); prueba de vida.
import json, statistics as st, sys
from collections import defaultdict
f = sys.argv[1] if len(sys.argv) > 1 else 'tools/torneo-data/t485/runs.jsonl'
g = defaultdict(dict)
for l in open(f):
    if l.strip():
        r = json.loads(l)
        if not r.get('control'): g[r['scenario']][r['seed']] = r
q = lambda xs: [round(x, 2) for x in st.quantiles(xs, n=4)]
for ins in ['avanzar', 'flanquear']:
    b = g[f't485-rr100-{ins}-base']
    for arm in ['base', 'nodelay', 'cap10', 'cap20', 'stag10']:
        a = g[f't485-rr100-{ins}-{arm}']; s = [k for k in a if k in b]
        e = lambda k, key: a[k]['extra'].get(key)
        rt = [e(k, 'ordTickP99') / b[k]['extra']['ordTickP99'] for k in s]
        dt = [e(k, 'ordT90') - b[k]['extra']['ordT90'] for k in s]
        dv = [a[k]['blue']['survivors'] - b[k]['blue']['survivors'] for k in s]
        print(ins, arm, len(s), 'win', sum(a[k]['winner'] == 'blue' for k in s),
              'vivos', round(st.mean(a[k]['blue']['survivors'] for k in s), 1), 'dviv', round(st.mean(dv), 1),
              'alive10', sum(e(k, 'instrAlive10') == 1 for k in s), 'ordN', st.median(e(k, 'ordN') for k in s),
              'T90', round(st.median(e(k, 'ordT90') for k in s), 2), 'dT90', round(st.median(dt), 2),
              'faster', sum(d < 0 for d in dt),
              'P99', round(st.median(e(k, 'ordTickP99') for k in s), 2), 'ratio', round(st.median(rt), 2), 'IQR', q(rt))
