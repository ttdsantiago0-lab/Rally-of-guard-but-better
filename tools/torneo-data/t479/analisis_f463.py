# F463 / t479: ordT90 y ordTickP99 por brazo, pareados contra base (por semilla).
import json, statistics as st, sys
from collections import defaultdict
f = sys.argv[1] if len(sys.argv) > 1 else 'tools/torneo-data/t479/runs.jsonl'
g = defaultdict(dict)
for l in open(f):
    if l.strip():
        r = json.loads(l)
        if not r.get('control'): g[r['scenario']][r['seed']] = r
for ins in ['avanzar', 'flanquear']:
    b = g[f't479-rr100-{ins}-base']
    for arm in ['base', 'now', 'nodelay', 'rapido']:
        a = g[f't479-rr100-{ins}-{arm}']; s = [k for k in a if k in b]
        rt = [a[k]['extra']['ordTickP99'] / b[k]['extra']['ordTickP99'] for k in s]
        dt = [a[k]['extra']['ordT90'] - b[k]['extra']['ordT90'] for k in s]
        print(ins, arm, len(s), 'win', sum(a[k]['winner'] == 'blue' for k in s),
              'vivos', round(st.mean(a[k]['blue']['survivors'] for k in s), 1),
              'T90', round(st.median(a[k]['extra']['ordT90'] for k in s), 2), 'dT90', round(st.median(dt), 2),
              'P99', round(st.median(a[k]['extra']['ordTickP99'] for k in s), 2), 'ratio', round(st.median(rt), 2))
