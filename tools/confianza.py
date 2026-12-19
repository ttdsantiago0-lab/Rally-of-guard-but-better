"""F582 (O7): moral desde el motor, paso 2 - estimadores de confianza comparados FUERA DE LÍNEA sobre la serie cruda.

La sim (etiqueta conf:probe, debug/sim/SimConfidence) escribe por muestra i (0 = primera con los dos bandos):
conf:raw:hb@i, conf:raw:hr@i (vida sumada de vivos azul / rojo) y conf:raw:nb@i, conf:raw:nr@i (vivos).
Esta herramienta reconstruye por corrida y bando la serie y calcula 15 candidatos = 5 estimadores x 3 reglas de
quiebre, fijados en la ficha F582 (no se añaden otros):

  v1      el de Java (morale/Confidence, ventana de 5 s); debe reproducir conf:c<S> con error < 0,001
  win10   v1 con ventana de 10 s
  cum     m = (1-fA)·fE / ((1-fA)·fE + (1-fE)·fA) (0,5 si el denominador es 0); c = (1-k)·p + k·m
  cumS05  cum con fA+0,05 y fE+0,05 dentro de m, y k = 1
  cumS10  igual con 0,10
  (fA = max(0, 1 - HA/HA0), fE = max(0, 1 - HE/HE0); p y k como en morale/Confidence)

  R1  3 muestras seguidas con c < 0,30
  R2  2 muestras seguidas con c < 0,30 y fA >= 0,20
  R3  2 muestras seguidas con c < 0,25 y fA >= 0,30
  El quiebre se busca desde el primer daño (como en Java).

Métricas (solo bandos de guardias: el azul siempre; el rojo en las filas de --rojo-guardia; los bandos de mobs van
aparte, como dato; los empates por tiempo no cuentan en 1 ni en 2):
  1 huida falsa  = % de bandos que ganaron y quebraron (meta < 5 %)
  2 salvable     = en los bandos que perdieron, media de vivos / iniciales en el segundo del quiebre (0 si no quebró)
                   (meta >= 0,50 en la fila ref y >= 0,35 en el conjunto)
  3 Brier de c a +4 s contra el de las cabezas (h = nA / (nA + nE)); cumple si es menor

Elección (fijada antes, con la semilla de ajuste): entre los que cumplen 1 y 3, el de mayor métrica 2; empate (< 0,03)
-> el más simple: cum, cumS05, cumS10, win10, v1; y R2, R3, R1.

F601: estimador loss (a prueba de refuerzos) y término de bajas, igual que tools/torneo-data/t601/prototipo_fable.py:
  por bando, C = vida comprometida (la de la muestra 0 + la que entra cuando sube el n.º de vivos), L = suma de bajadas
  de vida entre muestras (las muestras con llegada no suman), K = cabezas comprometidas; fA = L/C, fN = 1 - n/K;
  m y c como cum con esos fA, fE (k sobre L y C de los dos bandos); q = c - w·fN; quiebre R2 sobre q con ese fA.
  Candidatos loss:R2:w con w = 0 / 0,5 / 0,75 (modo moral: tabla por fila y bando con el rango de cada bando).
  El Java que actúa con esto: debug/sim/SimMoraleConf (etiqueta morale:conf:<w>).

Uso:
  python3 tools/confianza.py moral [--w=0,0.5,0.75] runs.jsonl [...]      F601: loss:R2:w por fila y bando
  python3 tools/confianza.py ajuste runs.jsonl [runs-mods.jsonl ...]     tabla de los 15 + el elegido
  python3 tools/confianza.py valida --cand=cum:R2 runs.jsonl [...]       solo ese candidato (semilla de validación)
  python3 tools/confianza.py --selftest
Opciones: --rojo-guardia=<regex sobre el id del escenario> (por defecto: filas ref, num, espejo y las p-* de F583);
          --seeds=A-B (solo corridas con semilla en [A, B]).
Sin dependencias nuevas (solo la biblioteca estándar).
"""
import json
import re
import sys
from collections import defaultdict

ESTIMATORS = ('cum', 'cumS05', 'cumS10', 'win10', 'v1')  # orden de "más simple"
RULES = ('R2', 'R3', 'R1')
AT = (0, 2, 4, 6, 8, 10, 15, 20)
FULL_WEIGHT_LOSS = 0.10
RED_GUARD_DEFAULT = r'-(ref|num|espejo)$|-p-'


# ---- morale/Confidence, copiado tal cual ----
def prior(hA, nA, hE, nE):
    us, them = max(0.0, hA) * max(0, nA), max(0.0, hE) * max(0, nE)
    return 0.5 if us + them <= 0.0 else us / (us + them)


def measured(hA, a, hE, e, fallback):
    tl, tw = max(0.0, hA) * max(0.0, e), max(0.0, hE) * max(0.0, a)
    return fallback if tl + tw <= 0.0 else tl / (tl + tw)


def weight(lost, start):
    if start <= 0.0:
        return 1.0
    return max(0.0, min(1.0, max(0.0, lost) / (FULL_WEIGHT_LOSS * start)))


def confidence(hA, nA, a, hE, nE, e, lost, start):
    p = prior(hA, nA, hE, nE)
    k = weight(lost, start)
    m = measured(hA, a, hE, e, p)
    return max(0.0, min(1.0, (1.0 - k) * p + k * m))


def heads(nA, nE):
    t = max(0, nA) + max(0, nE)
    return 0.5 if t == 0 else max(0, nA) / t


# ---- serie ----
def series(extra):
    """[(hb, hr, nb, nr)] desde conf:raw:*@i; [] si no hay."""
    out, i = [], 0
    while f'conf:raw:hb@{i}' in extra:
        out.append((float(extra[f'conf:raw:hb@{i}']), float(extra[f'conf:raw:hr@{i}']),
                    int(round(extra[f'conf:raw:nb@{i}'])), int(round(extra[f'conf:raw:nr@{i}']))))
        i += 1
    return out


def first_damage(s):
    start = s[0][0] + s[0][1]
    for i, (hb, hr, _, _) in enumerate(s):
        if max(0.0, start - (hb + hr)) > 0.0:
            return i
    return -1


def side_view(s, side):
    """Serie (HA, HE, nA, nE) vista desde el bando side ('blue' / 'red')."""
    return [(hb, hr, nb, nr) if side == 'blue' else (hr, hb, nr, nb) for hb, hr, nb, nr in s]


def conf_series(v, est):
    """c por muestra del bando cuya vista es v, con el estimador est."""
    HA0, HE0 = v[0][0], v[0][1]
    start = HA0 + HE0
    out = []
    for i, (HA, HE, nA, nE) in enumerate(v):
        lost = max(0.0, start - (HA + HE))
        if est in ('v1', 'win10'):
            W = 5 if est == 'v1' else 10
            w = min(W, i)
            a = e = 0.0
            if w > 0:
                a = max(0.0, v[i - w][0] - HA) / w
                e = max(0.0, v[i - w][1] - HE) / w
            out.append(confidence(HA, nA, a, HE, nE, e, lost, start))
            continue
        fA = max(0.0, 1.0 - HA / HA0) if HA0 > 0 else 1.0
        fE = max(0.0, 1.0 - HE / HE0) if HE0 > 0 else 1.0
        if est == 'cum':
            num, den = (1 - fA) * fE, (1 - fA) * fE + (1 - fE) * fA
            m = 0.5 if den <= 0.0 else num / den
            p, k = prior(HA, nA, HE, nE), weight(lost, start)
            c = (1.0 - k) * p + k * m
        else:
            sm = 0.05 if est == 'cumS05' else 0.10
            a_, e_ = fA + sm, fE + sm
            num, den = (1 - a_) * e_, (1 - a_) * e_ + (1 - e_) * a_
            c = 0.5 if den <= 0.0 else num / den
        out.append(max(0.0, min(1.0, c)))
    return out


def fA_series(v):
    HA0 = v[0][0]
    return [max(0.0, 1.0 - HA / HA0) if HA0 > 0 else 1.0 for HA, _, _, _ in v]


def loss_series(v, w):
    """F601: (q, fA) por muestra con el estimador loss y el término de bajas w (ver la cabecera)."""
    HA0, HE0, nA0, nE0 = v[0]
    cA, cE, kA, kE, lA, lE = HA0, HE0, nA0, nE0, 0.0, 0.0
    q, fa = [], []
    for i, (HA, HE, nA, nE) in enumerate(v):
        if i:
            pHA, pHE, pnA, pnE = v[i - 1]
            if nA > pnA:
                cA += max(0.0, HA - pHA)
                kA += nA - pnA
            else:
                lA += max(0.0, pHA - HA)
            if nE > pnE:
                cE += max(0.0, HE - pHE)
                kE += nE - pnE
            else:
                lE += max(0.0, pHE - HE)
        fA = min(1.0, lA / cA) if cA > 0 else 1.0
        fE = min(1.0, lE / cE) if cE > 0 else 1.0
        num = (1 - fA) * fE
        den = num + (1 - fE) * fA
        m = 0.5 if den <= 0 else num / den
        c = (1 - weight(lA + lE, cA + cE)) * prior(HA, nA, HE, nE) + weight(lA + lE, cA + cE) * m
        fN = 1 - nA / kA if kA > 0 else 1.0
        q.append(c - w * fN)
        fa.append(fA)
    return q, fa


def ranks(path='src/main/resources/rallyguard_sim/scenarios.json'):
    """{id de escenario: (rango azul, rango rojo, tipo rojo)} desde la matriz (vacío si no se puede leer)."""
    try:
        d = json.load(open(path))
    except (OSError, ValueError):
        return {}
    return {s['id']: (s.get('blue', {}).get('rank', 0), s.get('red', {}).get('rank', 0),
                      s.get('red', {}).get('kind', 'guard')) for s in d.get('scenarios', [])}


def moral(sd, ws):
    """F601: por fila (id de escenario) y bando, con loss:R2:w: n, gana, quiebra (ganando), vivos propios / enemigos en
    el quiebre."""
    rk = ranks()
    for w in ws:
        print(f'\nloss:R2:{w:g}')
        print('| escenario | bando | rango | guardia | n | gana | quiebra | quiebra ganando | vivos propios @q | vivos enemigos @q |')
        print('|---|---|---|---|---|---|---|---|---|---|')
        agg = {}
        for x in sd:
            sid = x['run']['scenario']
            q, fa = loss_series(x['v'], w)
            b = break_index(q, fa, x['dmg'], 'R2')
            r = rk.get(sid)
            guard = x['side'] == 'blue' or (x['guard'] if r is None else r[2] == 'guard')  # tipo rojo desde la matriz
            a = agg.setdefault((sid, x['side']), [0, 0, 0, 0, 0.0, 0.0, guard])
            a[0] += 1
            a[1] += x['won'] == 1
            if b >= 0:
                a[2] += 1
                a[3] += x['won'] == 1
                a[4] += x['v'][b][2]
                a[5] += x['v'][b][3]
        for (sid, side), a in sorted(agg.items()):
            r = rk.get(sid)
            rank = '?' if r is None else (r[0] if side == 'blue' else r[1])
            print(f"| {sid} | {side} | {rank} | {'sí' if a[6] else 'no (mob)'} | {a[0]} | {a[1]} | {a[2]} | {a[3]} | "
                  f"{a[4] / max(1, a[2]):.1f} | {a[5] / max(1, a[2]):.1f} |")


def break_index(c, fA, dmg, rule):
    """Índice de muestra del quiebre (la última de la racha) o -1."""
    if dmg < 0:
        return -1
    thr, run_n, need = {'R1': (0.30, 3, 0.0), 'R2': (0.30, 2, 0.20), 'R3': (0.25, 2, 0.30)}[rule]
    run = 0
    for i in range(dmg, len(c)):
        run = run + 1 if c[i] < thr and fA[i] >= need else 0
        if run >= run_n:
            return i
    return -1


# ---- lectura ----
def load(paths, seeds):
    runs = []
    for p in paths:
        for line in open(p):
            try:
                r = json.loads(line)
            except ValueError:
                continue
            if r.get('control'):
                continue
            if seeds and not (seeds[0] <= r.get('seed', -1) <= seeds[1]):
                continue
            runs.append(r)
    return runs


def row_of(sid):
    return re.sub(r'^t\d+-', '', sid)


def sides(runs, red_guard):
    """Por bando: dict con fila, bando, serie vista, resultado (1 ganó, 0 perdió, None empate), guardia o mob."""
    out = []
    for r in runs:
        s = series(r.get('extra', {}))
        if not s:
            continue
        dmg = first_damage(s)
        tie = r.get('timeout') or r.get('winner') not in ('blue', 'red')
        for side in ('blue', 'red'):
            won = None if tie else (1 if r['winner'] == side else 0)
            guard = side == 'blue' or re.search(red_guard, r['scenario']) is not None
            out.append({'row': row_of(r['scenario']), 'side': side, 'v': side_view(s, side), 'dmg': dmg, 'won': won,
                        'guard': guard, 'run': r})
    return out


def evaluate(sd, est, rule):
    """Métricas de un candidato sobre una lista de bandos."""
    fl_n = fl_k = 0
    sav, sav_by = [], defaultdict(list)
    bc, bh = [], []
    cmin_red_ref = []
    for x in sd:
        v, dmg = x['v'], x['dmg']
        c = conf_series(v, est)
        fA = fA_series(v)
        b = break_index(c, fA, dmg, rule)
        if x['side'] == 'red' and x['row'] == 'ref' and dmg >= 0:
            cmin_red_ref.append(min(c[dmg:]))
        if x['won'] is None:
            continue
        if x['won'] == 1:
            fl_n += 1
            fl_k += b >= 0
        else:
            n0 = v[0][2]
            val = 0.0 if b < 0 or n0 <= 0 else v[b][2] / n0
            sav.append(val)
            sav_by[x['row']].append(val)
        i4 = dmg + 4
        if dmg >= 0 and i4 < len(v):
            bc.append((c[i4] - x['won']) ** 2)
            bh.append((heads(v[i4][2], v[i4][3]) - x['won']) ** 2)
    mean = lambda a: sum(a) / len(a) if a else float('nan')
    return {'false': 100.0 * fl_k / fl_n if fl_n else float('nan'), 'falseN': f'{fl_k}/{fl_n}',
            'save': mean(sav), 'saveN': len(sav), 'saveBy': {k: mean(a) for k, a in sav_by.items()},
            'brier': mean(bc), 'brierH': mean(bh), 'brierN': len(bc),
            'cminRedRef': min(cmin_red_ref) if cmin_red_ref else float('nan'),
            'cminRedRefMean': mean(cmin_red_ref)}


def passes(m):
    ok1 = m['false'] == m['false'] and m['false'] < 5.0
    ok3 = m['brier'] == m['brier'] and m['brier'] < m['brierH']
    ref = m['saveBy'].get('ref', float('nan'))
    ok2 = m['save'] == m['save'] and m['save'] >= 0.35 and (ref != ref or ref >= 0.50)
    return ok1, ok2, ok3


def life_proof(runs, sd):
    """conf:raw:* presente por fila y error máximo de v1 desde la serie contra las claves de Java."""
    have, tot = defaultdict(int), defaultdict(int)
    for r in runs:
        tot[r['scenario']] += 1
        have[r['scenario']] += bool(series(r.get('extra', {})))
    err = 0.0
    nchk = 0
    for x in sd:
        ex, dmg = x['run'].get('extra', {}), x['dmg']
        if dmg < 0:
            continue
        c = conf_series(x['v'], 'v1')
        suf = '' if x['side'] == 'blue' else 'Red'
        for at in AT:
            k = f'conf:c{at}{suf}'
            if k in ex and dmg + at < len(c):
                err = max(err, abs(c[dmg + at] - ex[k]))
                nchk += 1
    return have, tot, err, nchk


def fmt(x, d=3):
    return 'nan' if x != x else f'{x:.{d}f}'


def table(sd, cands):
    print('| candidato | huida falsa % | salvable | salvable ref | Brier c+4 | Brier cabezas | cumple 1/2/3 |')
    print('|---|---|---|---|---|---|---|')
    res = {}
    for est, rule in cands:
        m = evaluate([x for x in sd if x['guard']], est, rule)
        res[(est, rule)] = m
        ok = passes(m)
        print(f"| {est}:{rule} | {fmt(m['false'], 1)} ({m['falseN']}) | {fmt(m['save'])} (n {m['saveN']}) | "
              f"{fmt(m['saveBy'].get('ref', float('nan')))} | {fmt(m['brier'])} | {fmt(m['brierH'])} | "
              f"{'/'.join('sí' if o else 'no' for o in ok)} |")
    return res


def by_row(sd, est, rule):
    print(f'\nPor fila con {est}:{rule} (guardias; mobs aparte, como dato):')
    print('| fila | bando | guardia | huida falsa % | salvable | Brier c+4 | Brier cabezas |')
    print('|---|---|---|---|---|---|---|')
    keys = sorted({(x['row'], x['side'], x['guard']) for x in sd})
    for row, side, guard in keys:
        m = evaluate([x for x in sd if x['row'] == row and x['side'] == side], est, rule)
        print(f"| {row} | {side} | {'sí' if guard else 'no (mob)'} | {fmt(m['false'], 1)} ({m['falseN']}) | "
              f"{fmt(m['save'])} | {fmt(m['brier'])} | {fmt(m['brierH'])} |")


def choose(res):
    ok = {k: m for k, m in res.items() if passes(m)[0] and passes(m)[2] and m['save'] == m['save']}
    if not ok:
        return None
    best = max(m['save'] for m in ok.values())
    tied = [k for k, m in ok.items() if best - m['save'] < 0.03]
    return min(tied, key=lambda k: (ESTIMATORS.index(k[0]), RULES.index(k[1])))


def main(argv):
    if '--selftest' in argv:
        return selftest()
    opts = dict(a[2:].split('=', 1) for a in argv if a.startswith('--') and '=' in a)
    pos = [a for a in argv if not a.startswith('--')]
    if not pos or pos[0] not in ('ajuste', 'valida', 'moral'):
        print(__doc__)
        return 2
    mode, paths = pos[0], pos[1:]
    seeds = tuple(int(x) for x in opts['seeds'].split('-')) if 'seeds' in opts else None
    runs = load(paths, seeds)
    sd = sides(runs, opts.get('rojo-guardia', RED_GUARD_DEFAULT))
    have, tot, err, nchk = life_proof(runs, sd)
    print('Prueba de vida (conf:raw:* por fila):')
    for sid in sorted(tot):
        print(f'  {sid}: {have[sid]}/{tot[sid]}')
    print(f'  v1 desde la serie contra conf:c<S> de Java: error máx {err:.6f} en {nchk} valores '
          f"({'SIN DATOS' if nchk == 0 else 'OK' if err < 0.001 else 'FALLA'})")
    if mode == 'moral':
        moral(sd, [float(x) for x in opts.get('w', '0,0.5,0.75').split(',')])
        return 0
    if mode == 'ajuste':
        res = table(sd, [(e, r) for e in ESTIMATORS for r in RULES])
        pick = choose(res)
        if pick is None:
            print('\nElegido: NINGUNO (ningún candidato cumple 1 y 3 en el ajuste)')
            by_row(sd, 'v1', 'R1')
            return 0
        print(f'\nElegido: {pick[0]}:{pick[1]}')
        by_row(sd, *pick)
        print(f"\nc mínimo del rojo en ref con el elegido: {fmt(res[pick]['cminRedRef'])} "
              f"(media por corrida {fmt(res[pick]['cminRedRefMean'])})")
    else:
        est, rule = opts.get('cand', 'cum:R2').split(':')
        res = table(sd, [(est, rule)])
        by_row(sd, est, rule)
        m = res[(est, rule)]
        print(f"\nc mínimo del rojo en ref: {fmt(m['cminRedRef'])} (media por corrida {fmt(m['cminRedRefMean'])})")
    return 0


# ---- autoprueba con series sintéticas ----
def selftest():
    def run(sid, s, winner, seed=1):
        ex = {}
        for i, (hb, hr, nb, nr) in enumerate(s):
            ex[f'conf:raw:hb@{i}'], ex[f'conf:raw:hr@{i}'] = hb, hr
            ex[f'conf:raw:nb@{i}'], ex[f'conf:raw:nr@{i}'] = nb, nr
        return {'scenario': sid, 'seed': seed, 'winner': winner, 'timeout': False, 'extra': ex}

    # Azul (10 x 20) pierde 10 por segundo, el rojo (10 x 20) 3 por segundo, empezando en la muestra 2.
    s = []
    for i in range(25):
        t = max(0, i - 1)
        hb, hr = max(0.0, 200.0 - 10 * t), max(0.0, 200.0 - 3 * t)
        s.append((hb, hr, int((hb + 19.99) // 20), int((hr + 19.99) // 20)))
    assert first_damage(s) == 2, first_damage(s)
    # simetría: c azul + c rojo = 1 en todos los estimadores
    for est in ESTIMATORS:
        cb, cr = conf_series(side_view(s, 'blue'), est), conf_series(side_view(s, 'red'), est)
        assert all(abs(a + b - 1.0) < 1e-9 for a, b in zip(cb, cr)), est
    # v1 reproduce la fórmula de Java escrita a mano en la muestra 6 (ventana 5)
    i = 6
    hb, hr, nb, nr = s[i]
    a, e = (s[1][0] - hb) / 5, (s[1][1] - hr) / 5
    want = confidence(hb, nb, a, hr, nr, e, 400 - hb - hr, 400)
    assert abs(conf_series(side_view(s, 'blue'), 'v1')[i] - want) < 1e-12
    # cum a mano en la muestra 6
    fA, fE = 1 - hb / 200, 1 - hr / 200
    m = (1 - fA) * fE / ((1 - fA) * fE + (1 - fE) * fA)
    k = weight(400 - hb - hr, 400)
    want = (1 - k) * prior(hb, nb, hr, nr) + k * m
    assert abs(conf_series(side_view(s, 'blue'), 'cum')[i] - want) < 1e-12
    # el azul que pierde quiebra con todas las reglas; el rojo que gana no
    vb, vr = side_view(s, 'blue'), side_view(s, 'red')
    for est in ESTIMATORS:
        for rule in RULES:
            assert break_index(conf_series(vb, est), fA_series(vb), 2, rule) >= 0, (est, rule)
            assert break_index(conf_series(vr, est), fA_series(vr), 2, rule) < 0, (est, rule)
    # R2 pide fA >= 0,20: no quiebra antes de que el azul haya perdido 40 de 200
    b = break_index(conf_series(vb, 'cum'), fA_series(vb), 2, 'R2')
    assert fA_series(vb)[b] >= 0.20 and fA_series(vb)[b - 1] >= 0.20
    # R1 = 3 seguidas; serie que baja de 0,30 solo 2 muestras seguidas no quiebra
    assert break_index([0.5, 0.2, 0.2, 0.5, 0.2, 0.2], [1.0] * 6, 0, 'R1') == -1
    assert break_index([0.5, 0.2, 0.2, 0.2], [1.0] * 4, 0, 'R1') == 3
    assert break_index([0.5, 0.2, 0.2], [0.1, 0.1, 0.1], 0, 'R2') == -1
    assert break_index([0.5, 0.2, 0.2], [0.3, 0.3, 0.3], 0, 'R3') == 2
    # métricas sobre corridas sintéticas: ref con rojo guardia; el ganador rojo no huye; el azul quiebra con vivos
    runs = [run('t582-ref', s, 'red', seed=j) for j in range(3)]
    sd = sides(runs, RED_GUARD_DEFAULT)
    assert all(x['guard'] for x in sd)
    mt = evaluate(sd, 'cum', 'R2')
    assert mt['falseN'] == '0/3' and mt['saveN'] == 3 and 0.0 < mt['save'] <= 1.0, mt
    assert mt['brier'] == mt['brier']
    # fila de mobs: el rojo no es guardia
    assert not [x for x in sides([run('t582-pelear', s, 'red')], RED_GUARD_DEFAULT) if x['side'] == 'red'][0]['guard']
    assert [x for x in sides([run('t583-p-linea', s, 'red')], RED_GUARD_DEFAULT) if x['side'] == 'red'][0]['guard']
    # empate: no cuenta en 1 ni en 2
    tie = run('t582-ref', s, 'draw')
    tie['timeout'] = True
    mt2 = evaluate(sides([tie], RED_GUARD_DEFAULT), 'cum', 'R2')
    assert mt2['falseN'] == '0/0' and mt2['saveN'] == 0
    # elección: empate < 0,03 -> el más simple
    fake = {('v1', 'R1'): {'false': 0.0, 'brier': 0.1, 'brierH': 0.2, 'save': 0.60, 'saveBy': {}},
            ('cum', 'R1'): {'false': 0.0, 'brier': 0.1, 'brierH': 0.2, 'save': 0.58, 'saveBy': {}},
            ('cum', 'R2'): {'false': 9.0, 'brier': 0.1, 'brierH': 0.2, 'save': 0.70, 'saveBy': {}}}
    assert choose(fake) == ('cum', 'R1'), choose(fake)
    # F601 loss: con refuerzo rojo (10 x 20 más en la muestra 5) cum se ciega (fE = 0) y loss no
    r = []
    for i in range(20):
        t = max(0, i - 1)
        hb = max(0.0, 200.0 - 4 * t)
        hr = max(0.0, 200.0 - 8 * t) + (200.0 if i >= 5 else 0.0)
        nb = int((hb + 19.99) // 20)
        nr = int((max(0.0, 200.0 - 8 * t) + 19.99) // 20) + (10 if i >= 5 else 0)
        r.append((hb, hr, nb, nr))
    vb = side_view(r, 'blue')
    cb = conf_series(vb, 'cum')
    qb, fab = loss_series(vb, 0.0)
    assert cb[8] < 0.30, cb[8]  # cum: HE > HE0 -> fE = 0 -> c azul bajo el umbral aunque el azul pierde la mitad que el rojo
    assert qb[8] > 0.30, qb[8]  # loss: L rojo / C rojo cuenta lo perdido sobre 400 comprometidos
    # a mano en la muestra 8: lA = 4·7 = 28 de 200; lE = 8·7 = 56 de 400 (la muestra 5 no suma pérdida)
    lA, cA = 28.0, 200.0
    lE = 8.0 * 7 - 8.0
    cE = 200.0 + (r[5][1] - r[4][1])
    fA, fE = lA / cA, lE / cE
    m = (1 - fA) * fE / ((1 - fA) * fE + (1 - fE) * fA)
    k = weight(lA + lE, cA + cE)
    want = (1 - k) * prior(r[8][0], r[8][2], r[8][1], r[8][3]) + k * m
    assert abs(qb[8] - want) < 1e-9, (qb[8], want)
    # w: el término de bajas resta w·(1 - n/K)
    qw, _ = loss_series(vb, 0.75)
    fN = 1 - r[8][2] / 10
    assert abs(qb[8] - qw[8] - 0.75 * fN) < 1e-12
    # w = 0 con series sin refuerzo: loss = cum (L = HA0 - HA si la vida no sube)
    vb0 = side_view(s, 'blue')
    assert all(abs(a - b) < 1e-9 for a, b in zip(loss_series(vb0, 0.0)[0], conf_series(vb0, 'cum')))
    print('selftest OK')
    return 0


if __name__ == '__main__':
    sys.exit(main(sys.argv[1:]))
