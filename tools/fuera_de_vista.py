#!/usr/bin/env python3
"""F83 (O10): modelo sin entidades v0. Lanchester de dos ecuaciones ajustado a las corridas que ya hay.

    dA/dt = -b * R * A^(2 - pR)      dR/dt = -a * A * R^(2 - pA)

p es la "ley" del arma del bando que dispara: 1 = lineal (cuerpo a cuerpo: las bajas crecen con los dos bandos),
2 = cuadrada (tiro: las bajas solo dependen de cuántos tiran). a y b, uno por emparejamiento; p global por clase de arma.
Integrado en pasos de 1 s hasta que un bando llega a 0 o al capSeconds (ambos vivos = empate, como la sim).

Uso: python3 tools/fuera_de_vista.py            -> escribe tools/torneo-data/fuera_de_vista.md
     python3 tools/fuera_de_vista.py --v1       -> lo mismo + sección F111 (v1: P(azul gana) = logística del margen
                                                    final de la v0, una pendiente global ajustada en semillas pares)
     python3 tools/fuera_de_vista.py --v2       -> v0 + v1 + sección F113 (v2: término independiente b y un factor de
                                                    daño azul d; vivos v2 = escala global s sobre los vivos de la v0)
     python3 tools/fuera_de_vista.py --v3       -> v0 + v1 + v2 + sección F437 (v3: nitidez por tamaño (A0+R0)^γ y k
                                                    por clase; descomposición del hueco por celda; vivos bimodales)
     python3 tools/fuera_de_vista.py --v3c      -> v0 + v1 + v2 + sección F448 (v3c: la v2 con una ordenada al origen b_c
                                                    por clase bc×rc, contraída hacia la b global; sin la v3)
     python3 tools/fuera_de_vista.py --v3c --v3d -> lo mismo + sección F450 (v3d: ordenada por clase × aldea/resto)
     python3 tools/fuera_de_vista.py --aldea    -> solo imprime la sección F487 (tabla de aldea aparte y prudente;
                                                    no reescribe fuera_de_vista.md; el modelo general no cambia)
     python3 tools/fuera_de_vista.py --aldea --aldea-partida -> lo mismo + sección F537 (la misma tabla con la clase
                                                    azul `cuerpo` partida en `espada` / `escudo` por kit:shield)
     python3 tools/fuera_de_vista.py --aldea --aldea-partida --aldea-tamanos -> lo mismo + sección F547 (la cota
                                                    prudente calculada entre tamaños, no entre corridas)
Solo biblioteca estándar.
"""
import collections
import glob
import json
import math
import os
import sys
import time

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DATA = os.path.join(ROOT, 'tools', 'torneo-data')
SCEN = os.path.join(ROOT, 'src', 'main', 'resources', 'rallyguard_sim', 'scenarios.json')

# Escenarios fuera de la v0 ("campo abierto, sin órdenes especiales"): prefijo de etiqueta -> motivo
EXCLUDE_TAGS = {
    'refuge': 'refugio', 'instruction': 'instrucción', 'instructionAt': 'instrucción', 'unitInstr': 'instrucción',
    'retreat': 'retirada', 'escort': 'escolta', 'march': 'marcha', 'marchCharge': 'marcha', 'relay': 'relevos',
    'relayNoCharge': 'relevos', 'waves': 'oleadas', 'wavePause': 'oleadas', 'waveKinds': 'oleadas',
    'village': 'aldea', 'door': 'aldea', 'force': 'fuerzas', 'mirror': 'espejo guardia v guardia',
    'scale': 'escala espejo', 'rider': 'montados', 'flank': 'flanqueo', 'lab': 'improvisación',
    # F263: prefijos que aparecieron en lotes posteriores al 23-nov y no son "campo abierto sin órdenes"
    'struct': 'estructura', 'place': 'estructura', 'placeTpl': 'estructura', 'guardians': 'mazmorra',
    'shieldgrid': 'rejilla de escudos', 'lure': 'cebo', 'unit': 'unidades', 'fullTime': 'tiempo completo',
    'lod': 'LOD de IA',
}
BOSSES = ('cataclysm:', 'alexscaves:')
LAWS = (1.0, 1.25, 1.5, 1.75, 2.0)
RANGED_RED = ('pillager', 'skeleton', 'stray', 'blaze')


def load_rows(only=None):
    """only: conjunto de carpetas de primer nivel de torneo-data (F263: --carpetas-de <commit>); None = todas."""
    rows = []
    for f in sorted(glob.glob(os.path.join(DATA, '**', 'runs.jsonl'), recursive=True)):
        if only is not None and os.path.relpath(f, DATA).split(os.sep)[0] not in only:
            continue
        lote = os.path.relpath(f, DATA).split(os.sep)[0]  # F487: lote = carpeta de primer nivel
        with open(f, encoding='utf-8') as fh:
            for line in fh:
                line = line.strip()
                if not line:
                    continue
                try:
                    row = json.loads(line)
                except ValueError:
                    continue
                if isinstance(row, dict):
                    row['_lote'] = lote
                rows.append(row)
    return rows


def excluded(sc):
    red = (sc.get('red') or {}).get('kind') or ''
    if not red:
        return 'espejo guardia v guardia'
    if red.startswith(BOSSES):
        return 'jefes'
    for t in sc.get('tags', ()):
        head = t.split(':')[0]
        if head == 'lab' and t != 'lab':  # lab:C etc. = familia del laboratorio; solo 'lab' es improvisación
            continue
        if head in EXCLUDE_TAGS:
            return EXCLUDE_TAGS[head]
    return None


def blue_class(row, sc):
    if 'sg:guardGuns' in sc.get('tags', ()):
        return 'pistola'
    n = max(1, row['blue']['start'])
    bows = row.get('extra', {}).get('kit:bow', 0.0) / n
    return 'arco' if bows >= 0.75 else 'cuerpo' if bows <= 0.25 else 'mixto'


def red_class(sc):
    kind = sc['red'].get('kind', '').split(':')[-1]
    if any(t.startswith('redHand:scguns') for t in sc.get('tags', ())):
        return 'pistola'
    return 'tiro' if kind in RANGED_RED else 'cuerpo'


def keys(row, sc):
    ex = row.get('extra', {})
    n = max(1, row['blue']['start'])
    kit = ','.join(f"{k[4:]}={round(v / n, 1)}" for k, v in sorted(ex.items())
                   if k.startswith('kit:') and k != 'kit:foodOffhand' and v)
    rally = 'gv' if 'norally' in sc.get('tags', ()) else 'rally'
    hand = next((t.split(':', 1)[1] for t in sc.get('tags', ()) if t.startswith('redHand:')), '')
    red = sc['red'].get('kind', '') + (f'[{hand}]' if hand else '')
    tier = next((t for t in sc.get('tags', ()) if t.startswith('tier:')), '')
    base = (rally, kit or sc['blue'].get('role', '?'), tier, row['blue']['start'], red, sc.get('terrain', '?'))
    return base + (row['red']['start'],), base


def simulate(A0, R0, a, b, pA, pR, cap):
    """Pasos de 1 s. -> (A final, R final, segundos, ganador)."""
    A, R, t = float(A0), float(R0), 0
    ea, er = 2.0 - pR, 2.0 - pA
    while t < cap:
        dA = b * R * (A ** ea)
        dR = a * A * (R ** er)
        t += 1
        nA, nR = A - dA, R - dR
        if nA <= 0 or nR <= 0:
            # fracción del paso en que cada bando llega a 0: gana el que aguanta más
            # F263: dA/dR == 0 -> ese bando no llega a 0 en este paso
            fa = A / dA if nA <= 0 and dA > 0 else 2.0
            fr = R / dR if nR <= 0 and dR > 0 else 2.0
            if fr <= fa:
                return max(0.0, A - dA * fr), 0.0, t - 1 + fr, 'blue'
            return 0.0, max(0.0, R - dR * fa), t - 1 + fa, 'red'
        A, R = nA, nR
    return A, R, float(cap), 'draw'


def loss(runs, pred):
    A, R, T, W = pred
    s = 0.0
    for r in runs:
        s += ((A - r['A']) / r['A0']) ** 2 + ((R - r['R']) / r['R0']) ** 2 + ((T - r['T']) / r['cap']) ** 2
        s += 1.0 if W != r['W'] else 0.0
    return s / len(runs)


def fit(groups, pA, pR):
    """groups = lista de (A0, R0, cap, runs) que comparten a y b. Rejilla log gruesa y luego fina."""
    def total(la, lb):
        a, b = math.exp(la), math.exp(lb)
        s = 0.0
        for A0, R0, cap, runs in groups:
            s += loss(runs, simulate(A0, R0, a, b, pA, pR, cap)) * len(runs)
        return s

    best = None
    coarse = [math.log(10.0) * (x / 2.0) for x in range(-12, 3)]  # 1e-6 .. 10
    for la in coarse:
        for lb in coarse:
            v = total(la, lb)
            if best is None or v < best[0]:
                best = (v, la, lb)
    step = math.log(10.0) / 2.0
    for _ in range(3):
        step /= 3.0
        v0, la0, lb0 = best
        for i in range(-3, 4):
            for j in range(-3, 4):
                v = total(la0 + i * step, lb0 + j * step)
                if v < best[0]:
                    best = (v, la0 + i * step, lb0 + j * step)
    return math.exp(best[1]), math.exp(best[2]), best[0]


def grouped(runs, keyf):
    g = collections.defaultdict(list)
    for r in runs:
        g[keyf(r)].append(r)
    return g


def to_groups(runs):
    g = collections.defaultdict(list)
    for r in runs:
        g[(r['A0'], r['R0'], r['cap'])].append(r)
    return [(k[0], k[1], k[2], v) for k, v in g.items()]


def fit_all(runs, laws):
    params = {}
    for key, rs in grouped(runs, lambda r: r['key']).items():
        bc, rc = rs[0]['bc'], rs[0]['rc']
        params[key] = fit(to_groups(rs), laws[bc], laws['r:' + rc])
    return params


def evaluate(runs, params, laws, keyf):
    out = collections.defaultdict(list)
    for r in runs:
        k = keyf(r)
        if k not in params:
            continue
        a, b, _ = params[k]
        A, R, T, W = simulate(r['A0'], r['R0'], a, b, laws[r['bc']], laws['r:' + r['rc']], r['cap'])
        out[r['key']].append({'ok': W == r['W'], 'eA': (A - r['A']) / r['A0'], 'eT': T - r['T'], 'r': r, 'W': W})
    return out


def summary(ev):
    flat = [e for v in ev.values() for e in v]
    if not flat:
        return 0, float('nan'), float('nan'), float('nan')
    return (len(flat), sum(e['ok'] for e in flat) / len(flat), sum(abs(e['eA']) for e in flat) / len(flat),
            sum(abs(e['eT']) for e in flat) / len(flat))


def why(rs):
    n = len(rs)
    ex = lambda k: sum(r['row'].get('extra', {}).get(k, 0.0) for r in rs) / n
    w = collections.Counter(r['W'] for r in rs)
    bits = []
    if w['draw'] / n >= 0.2:
        bits.append(f"límite de tiempo {round(100 * w['draw'] / n)} %")
    top = w.most_common(2)
    if len(top) > 1 and top[1][1] / n >= 0.25:
        bits.append(f"resultado partido ({top[0][0]} {top[0][1]}/{n}, {top[1][0]} {top[1][1]}/{n})")
    ret = sum(r['row']['blue'].get('retreats', 0) for r in rs) / n
    if ret >= 1:
        bits.append(f"retiradas {ret:.1f}/corrida")
    if ex('act:kite') >= 10:
        bits.append(f"kite {ex('act:kite'):.0f}/corrida")
    if ex('act:standOff') >= 10:
        bits.append(f"stand-off {ex('act:standOff'):.0f}/corrida")
    tags = [t for t in rs[0]['tags'] if t.startswith(('off:', 'standoff:', 'fire:', 'tier:', 'kite'))
            and t != 'off:morale']
    if tags:
        bits.append('etiquetas ' + ' '.join(sorted(set(tags))[:4]))
    if rs[0]['terrain'] not in ('flat', '?'):
        bits.append(f"terreno {rs[0]['terrain']}")
    return '; '.join(bits) or 'sin rasgo obvio (varianza propia)'


def fmt_key(k):
    rally, kit, tier, nb, red, terr = k[:6]
    s = f"{rally} {nb} [{kit}{(' ' + tier) if tier else ''}] v "
    return s + (f"{k[6]} " if len(k) > 6 else '') + f"{red} · {terr}"


# ---- F111 (v1): probabilidad de victoria. Solo se usa con --v1; la v0 no cambia. ----

def margin(r, params, laws, keyf):
    """Margen final de la v0: vivos azules − vivos rojos, cada uno en fracción de su bando, al acabar la simulación."""
    a, b, _ = params[keyf(r)]
    A, R, _, _ = simulate(r['A0'], r['R0'], a, b, laws[r['bc']], laws['r:' + r['rc']], r['cap'])
    return A / max(1, r['A0']) - R / max(1, r['R0'])


def won(r):
    return 1.0 if r['W'] == 'blue' else 0.0  # empate (tope de tiempo) = no gana


def logistic(k, m):
    z = max(-60.0, min(60.0, k * m))
    return 1.0 / (1.0 + math.exp(-z))


def brier(pairs):
    return sum((p - y) ** 2 for p, y in pairs) / len(pairs) if pairs else float('nan')


def fit_slope(pairs_m):
    """pairs_m = [(margen, y)]. Una sola pendiente k >= 0 (sin término independiente) que minimiza el Brier."""
    best = None
    for i in range(0, 401):
        k = 0.25 * i  # 0 .. 100
        v = brier([(logistic(k, m), y) for m, y in pairs_m])
        if best is None or v < best[0]:
            best = (v, k)
    v0, k0 = best
    for i in range(-50, 51):
        k = max(0.0, k0 + 0.005 * i)
        v = brier([(logistic(k, m), y) for m, y in pairs_m])
        if v < best[0]:
            best = (v, k)
    return best[1]


def majority_ref(train, test, keyf):
    """Referencia: clase mayoritaria (gana / no gana) del emparejamiento en el ajuste, como P = 0 o 1."""
    maj, freq = {}, {}
    for k, rs in grouped(train, keyf).items():
        f = sum(won(r) for r in rs) / len(rs)
        maj[k], freq[k] = (1.0 if f > 0.5 else 0.0), f
    tm = [(maj[keyf(r)], won(r)) for r in test if keyf(r) in maj]
    tf = [(freq[keyf(r)], won(r)) for r in test if keyf(r) in freq]
    return brier(tm), brier(tf)


def calibration(pairs, bins=5):
    rows = []
    for i in range(bins):
        lo, hi = i / bins, (i + 1) / bins
        sub = [(p, y) for p, y in pairs if lo <= p < hi or (i == bins - 1 and p == 1.0)]
        if sub:
            rows.append((lo, hi, len(sub), sum(p for p, _ in sub) / len(sub), sum(y for _, y in sub) / len(sub)))
        else:
            rows.append((lo, hi, 0, float('nan'), float('nan')))
    return rows


def v1_section(train, test, params, laws, small, big, sparams, shared, ev_out, ev_size):
    key = lambda r: r['key']
    skey = lambda r: r['skey']
    tr = [(margin(r, params, laws, key), won(r)) for r in train if key(r) in params]
    k = fit_slope(tr)
    out = [(logistic(k, margin(r, params, laws, key)), won(r)) for r in test if key(r) in params]
    ins = [(logistic(k, m), y) for m, y in tr]
    ref_maj, ref_freq = majority_ref(train, test, key)
    # deja fuera un tamaño: pendiente ajustada en los pequeños (donde se ajustaron a, b), aplicada a los grandes
    sm = [r for r in small if r['skey'] in shared]
    ks = fit_slope([(margin(r, sparams, laws, skey), won(r)) for r in sm if skey(r) in sparams])
    bg = [r for r in big if r['skey'] in shared and skey(r) in sparams]
    size = [(logistic(ks, margin(r, sparams, laws, skey)), won(r)) for r in bg]
    size_maj, size_freq = majority_ref(sm, bg, skey)
    cal = calibration(out)
    worst = max((abs(c[3] - c[4]) for c in cal if c[2] >= 50), default=float('nan'))
    cal_ok = all(abs(c[3] - c[4]) <= 0.10 for c in cal if c[2] >= 50)
    ok = (brier(out) <= ref_maj) and cal_ok
    L = ['', '# F111 · modelo sin entidades v1 (P(azul gana) = logística del margen final de la v0)\n',
         'Mismas filas, claves, exclusiones, leyes y a, b que la v0 de arriba. Margen m = vivos azules/azules iniciales '
         '− vivos rojos/rojos iniciales al final de la simulación v0 (bando a 0 o `capSeconds`). P = 1/(1+e^(−k·m)), '
         'una sola pendiente k global (sin término independiente) que minimiza el Brier en las semillas pares. '
         'Empate (tope de tiempo) = "no gana".\n',
         f'Pendiente ajustada k = {k:.3f} (deja fuera un tamaño: k = {ks:.3f}, ajustada en rojos ≤ 32).\n',
         '## Brier\n',
         '| validación | n | Brier v1 | referencia: clase mayoritaria del emparejamiento (0/1) | frecuencia del emparejamiento (informativo) | moneda |',
         '|---|---|---|---|---|---|',
         f'| dentro de muestra (pares) | {len(ins)} | {brier(ins):.4f} | — | — | 0.25 |',
         f'| fuera de muestra (pares → impares) | {len(out)} | {brier(out):.4f} | {ref_maj:.4f} | {ref_freq:.4f} | 0.25 |',
         f'| deja fuera un tamaño (rojos ≤ 32 → ≥ 48) | {len(size)} | {brier(size):.4f} | {size_maj:.4f} | {size_freq:.4f} | 0.25 |',
         '',
         '## Calibración fuera de muestra (5 tramos de P)\n',
         '| tramo de P | n | P media predicha | frecuencia real de victoria azul | diferencia |',
         '|---|---|---|---|---|']
    for lo, hi, n, pm, fr in cal:
        if n:
            L.append(f'| {lo:.1f}–{hi:.1f} | {n} | {pm:.3f} | {fr:.3f} | {pm - fr:+.3f} |')
        else:
            L.append(f'| {lo:.1f}–{hi:.1f} | 0 | — | — | — |')
    n_o, _, mae_o, _ = summary(ev_out)
    n_s, _, mae_s, _ = summary(ev_size)
    L.append('')
    L.append(f'Error de vivos azules (sin cambio, es el de la v0): fuera de muestra {mae_o:.3f} (n {n_o}); '
             f'deja fuera un tamaño {mae_s:.3f} (n {n_s}).\n')
    L.append(f'Máxima diferencia de calibración en tramos con n ≥ 50: {worst:.3f}.\n')
    L.append(f'Veredicto (regla de F111): **{"APRUEBA" if ok else "NO APRUEBA"}** — Brier v1 {brier(out):.4f} '
             f'{"≤" if brier(out) <= ref_maj else ">"} referencia {ref_maj:.4f}; tramos n ≥ 50 '
             f'{"todos" if cal_ok else "no todos"} a ≤ 0,10.\n')
    return L, {'k': k, 'brier_out': brier(out), 'ref_maj': ref_maj, 'ref_freq': ref_freq, 'brier_size': brier(size),
               'size_maj': size_maj, 'size_freq': size_freq, 'worst': worst, 'ok': ok}


# ---- F113 (v2): término independiente y un factor de daño. Solo se usa con --v2; v0 y v1 no cambian. ----

def margin_d(r, params, laws, keyf, d):
    """Margen de la v0 con el ritmo de bajas que hace el azul (a) multiplicado por d (d = 1: el de la v1)."""
    a, b, _ = params[keyf(r)]
    A, R, _, _ = simulate(r['A0'], r['R0'], a * d, b, laws[r['bc']], laws['r:' + r['rc']], r['cap'])
    return A / max(1, r['A0']) - R / max(1, r['R0'])


def logistic2(k, b, m):
    z = max(-60.0, min(60.0, k * m + b))
    return 1.0 / (1.0 + math.exp(-z))


def argmin_1d(f, lo, hi, scan=40, it=30):
    """Barrido grueso y luego sección áurea entre los vecinos del mejor punto."""
    xs = [lo + (hi - lo) * i / scan for i in range(scan + 1)]
    vs = [f(x) for x in xs]
    i = min(range(len(xs)), key=lambda j: vs[j])
    a, c = xs[max(0, i - 1)], xs[min(scan, i + 1)]
    g = (math.sqrt(5.0) - 1.0) / 2.0
    x1, x2 = c - g * (c - a), a + g * (c - a)
    f1, f2 = f(x1), f(x2)
    for _ in range(it):
        if f1 <= f2:
            c, x2, f2 = x2, x1, f1
            x1 = c - g * (c - a)
            f1 = f(x1)
        else:
            a, x1, f1 = x1, x2, f2
            x2 = a + g * (c - a)
            f2 = f(x2)
    best = min((vs[i], xs[i]), (f1, x1), (f2, x2))
    return best[1]


def fit_kb(pairs_m, fix_b=False):
    """k >= 0 y b (término independiente) que minimizan el Brier; descenso por coordenadas. fix_b: b = 0."""
    k, b = 3.0, 0.0
    for _ in range(1 if fix_b else 5):
        k = argmin_1d(lambda x: brier([(logistic2(x, b, m), y) for m, y in pairs_m]), 0.0, 40.0)
        if fix_b:
            break
        b = argmin_1d(lambda x: brier([(logistic2(k, x, m), y) for m, y in pairs_m]), -6.0, 6.0)
    return k, b


def fit_dkb(rows, params, laws, keyf):
    """Factor de daño d (rejilla log 1/4..4, luego áurea en log) con k, b reajustados para cada d."""
    cache = {}

    def score(ld):
        if ld not in cache:
            pm = [(margin_d(r, params, laws, keyf, math.exp(ld)), won(r)) for r in rows]
            k, b = fit_kb(pm)
            cache[ld] = (brier([(logistic2(k, b, m), y) for m, y in pm]), k, b)
        return cache[ld][0]
    ld = argmin_1d(score, math.log(0.25), math.log(4.0), scan=8, it=12)
    score(ld)
    best = min(cache.items(), key=lambda kv: kv[1][0])
    return math.exp(best[0]), best[1][1], best[1][2]


def blue_frac(r, params, laws, keyf):
    a, b, _ = params[keyf(r)]
    A, _, _, _ = simulate(r['A0'], r['R0'], a, b, laws[r['bc']], laws['r:' + r['rc']], r['cap'])
    return A / max(1, r['A0'])


def fit_scale(fr):
    """fr = [(vivos predichos v0 en fracción, vivos reales en fracción)]. Una escala s que minimiza el error medio."""
    f = lambda s: sum(abs(min(1.0, s * p) - o) for p, o in fr) / len(fr)
    return argmin_1d(f, 0.0, 2.0, scan=40, it=30)


def v2_section(train, test, params, laws, small, big, sparams, shared, v1):
    key = lambda r: r['key']
    skey = lambda r: r['skey']
    tr = [r for r in train if key(r) in params]
    te = [r for r in test if key(r) in params]
    # prueba de vida: b = 0 y d = 1 tiene que dar el Brier de la v1 (+-0,001)
    pm1 = [(margin_d(r, params, laws, key, 1.0), won(r)) for r in tr]
    k1, _ = fit_kb(pm1, fix_b=True)
    life = brier([(logistic2(k1, 0.0, margin_d(r, params, laws, key, 1.0)), won(r)) for r in te])
    life_ok = abs(life - v1['brier_out']) <= 0.001
    d, k, b = fit_dkb(tr, params, laws, key)
    ins = [(logistic2(k, b, margin_d(r, params, laws, key, d)), won(r)) for r in tr]
    out = [(logistic2(k, b, margin_d(r, params, laws, key, d)), won(r)) for r in te]
    sm = [r for r in small if r['skey'] in shared and skey(r) in sparams]
    bg = [r for r in big if r['skey'] in shared and skey(r) in sparams]
    ds, ks, bs = fit_dkb(sm, sparams, laws, skey)
    size = [(logistic2(ks, bs, margin_d(r, sparams, laws, skey, ds)), won(r)) for r in bg]
    cal = calibration(out)
    worst = max((abs(c[3] - c[4]) for c in cal if c[2] >= 50), default=float('nan'))
    # vivos: escala s sobre los vivos azules de la v0, ajustada en pares (y en rojos <= 32 para dejar fuera un tamaño)
    fobs = lambda r: r['A'] / max(1, r['A0'])
    s = fit_scale([(blue_frac(r, params, laws, key), fobs(r)) for r in tr])
    ss = fit_scale([(blue_frac(r, sparams, laws, skey), fobs(r)) for r in sm])
    e0 = sum(abs(blue_frac(r, params, laws, key) - fobs(r)) for r in te) / max(1, len(te))
    e2 = sum(abs(min(1.0, s * blue_frac(r, params, laws, key)) - fobs(r)) for r in te) / max(1, len(te))
    e0s = sum(abs(blue_frac(r, sparams, laws, skey) - fobs(r)) for r in bg) / max(1, len(bg))
    e2s = sum(abs(min(1.0, ss * blue_frac(r, sparams, laws, skey)) - fobs(r)) for r in bg) / max(1, len(bg))
    bo, bsz = brier(out), brier(size)
    if bo <= 0.11 and bsz <= 0.176 and worst <= 0.08:
        verdict = 'APRUEBA'
    elif bo >= 0.115:
        verdict = 'NO'
    else:
        verdict = 'ENTRE MEDIAS'
    L = ['', '# F113 · modelo sin entidades v2 (término independiente + factor de daño azul; vivos con escala)\n',
         'Mismas filas, claves, particiones y a, b que la v0/v1. P = 1/(1+e^(−(k·m + b))), m = margen final de la v0 '
         'con el ritmo de bajas del azul multiplicado por d (un solo d global, nada por emparejamiento). d por rejilla log '
         '1/4..4 + sección áurea; k, b por descenso por coordenadas, minimizando el Brier en pares. Vivos v2 = '
         'min(1, s · vivos v0), una escala global s ajustada en pares (error medio absoluto).\n',
         f'Filas: ajuste (pares) {len(tr)}, prueba (impares) {len(te)}; deja fuera un tamaño: ajuste {len(sm)}, '
         f'prueba {len(bg)}.\n',
         f'Prueba de vida (b = 0, d = 1, k reajustado = {k1:.3f}): Brier fuera {life:.4f} frente a v1 '
         f'{v1["brier_out"]:.4f} → **{"VÁLIDA" if life_ok else "NO VÁLIDA"}** (±0,001).\n',
         f'Parámetros v2: d = {d:.3f}, k = {k:.3f}, b = {b:+.3f} (deja fuera un tamaño: d = {ds:.3f}, k = {ks:.3f}, '
         f'b = {bs:+.3f}). Escala de vivos s = {s:.3f} (deja fuera un tamaño: {ss:.3f}).\n',
         '## Brier\n',
         '| validación | n | v1 | v2 | frecuencia del emparejamiento (informativo) |',
         '|---|---|---|---|---|',
         f'| dentro de muestra (pares) | {len(ins)} | — | {brier(ins):.4f} | — |',
         f'| fuera de muestra (pares → impares) | {len(out)} | {v1["brier_out"]:.4f} | {bo:.4f} | {v1["ref_freq"]:.4f} |',
         f'| deja fuera un tamaño (rojos ≤ 32 → ≥ 48) | {len(size)} | {v1["brier_size"]:.4f} | {bsz:.4f} | {v1["size_freq"]:.4f} |',
         '',
         '## Calibración v2 fuera de muestra (5 tramos de P)\n',
         '| tramo de P | n | P media predicha | frecuencia real de victoria azul | diferencia |',
         '|---|---|---|---|---|']
    for lo, hi, n, pmn, fr in cal:
        if n:
            L.append(f'| {lo:.1f}–{hi:.1f} | {n} | {pmn:.3f} | {fr:.3f} | {pmn - fr:+.3f} |')
        else:
            L.append(f'| {lo:.1f}–{hi:.1f} | 0 | — | — | — |')
    signs = ''.join('+' if c[3] - c[4] > 0 else '−' for c in cal if c[2])
    L.append('')
    L.append(f'Signo de la diferencia por tramo (con n > 0): {signs}. Máxima diferencia con n ≥ 50: {worst:.3f}.\n')
    L.append('## Vivos azules (error medio absoluto, fracción del bando)\n')
    L.append('| validación | n | v0/v1 | v2 (escala s) |')
    L.append('|---|---|---|---|')
    L.append(f'| fuera de muestra (pares → impares) | {len(te)} | {e0:.3f} | {e2:.3f} |')
    L.append(f'| deja fuera un tamaño (rojos ≤ 32 → ≥ 48) | {len(bg)} | {e0s:.3f} | {e2s:.3f} |')
    L.append('')
    L.append(f'Veredicto (regla de F113): **{verdict}** — Brier fuera {bo:.4f} (≤ 0,11 aprueba, ≥ 0,115 NO), dejando '
             f'fuera un tamaño {bsz:.4f} (≤ 0,176), peor tramo n ≥ 50 {worst:.3f} (≤ 0,08). '
             f'**VIVOS {"APRUEBA" if e2 <= 0.12 else "NO APRUEBA"}** — error de vivos v2 fuera {e2:.3f} (≤ 0,12).\n')
    return L, {'brier_out': bo, 'brier_size': bsz, 'worst': worst, 'e2': e2, 'e2s': e2s, 'd': d, 'k': k, 'b': b}


# ---- F437 (v3): nitidez por tamaño y por clase. Solo se usa con --v3; v0, v1 y v2 no cambian. ----
# P = 1/(1+e^(−(k_c · m · (S/16)^γ + b))), m = margen de la v0 con el ritmo azul × d (como la v2), S = A0 + R0.
# Las filas se agrupan en celdas (emparejamiento, A0, R0, tope): dentro de una celda el margen es el mismo, así que el
# Brier se cuenta por celda (n, victorias) y el ajuste es exacto y rápido. γ = 0 con k global es la v2.

V3_SREF = 16.0
V3_TRAMOS = ((0, 16, '≤ 16'), (17, 40, '17–40'), (41, 100, '41–100'), (101, 10 ** 9, '> 100'))


def v3_cells(rows, params, laws, keyf):
    g = collections.OrderedDict()
    for r in rows:
        k = keyf(r)
        if k not in params:
            continue
        ck = (k, r['A0'], r['R0'], r['cap'], r['bc'], r['rc'])
        c = g.get(ck)
        if c is None:
            c = g[ck] = {'key': k, 'A0': r['A0'], 'R0': r['R0'], 'cap': r['cap'], 'bc': r['bc'], 'rc': r['rc'],
                         'cls': f"{r['bc']}×{r['rc']}", 'S': (r['A0'] + r['R0']) / V3_SREF, 'n': 0, 'w': 0.0,
                         'obs': [], 'ys': []}
        c['n'] += 1
        c['w'] += won(r)
        c['ys'].append(won(r))
        c['obs'].append(r['A'] / max(1, r['A0']))
    cells = list(g.values())
    for c in cells:  # vivos de la v0 (d = 1) en fracción, una vez por celda
        a, b, _ = params[c['key']]
        A, _, _, _ = simulate(c['A0'], c['R0'], a, b, laws[c['bc']], laws['r:' + c['rc']], c['cap'])
        c['f0'] = A / max(1, c['A0'])
    return cells


class V3Margins:
    """Margen por celda para un d dado (caché por d)."""
    def __init__(self, cells, params, laws):
        self.cells, self.params, self.laws, self.cache = cells, params, laws, {}

    def at(self, d):
        kd = round(d, 12)
        if kd not in self.cache:
            out = []
            for c in self.cells:
                a, b, _ = self.params[c['key']]
                A, R, _, _ = simulate(c['A0'], c['R0'], a * d, b, self.laws[c['bc']], self.laws['r:' + c['rc']], c['cap'])
                out.append(A / max(1, c['A0']) - R / max(1, c['R0']))
            self.cache[kd] = out
        return self.cache[kd]


def v3_p(c, m, g, k, b):
    return logistic2(k, b, m * (c['S'] ** g))


def v3_brier(cells, ms, g, kof, b):
    """kof(c) -> k de la celda. Brier por celdas: sum(n·p² − 2·p·w + w) / sum(n)."""
    s = n = 0.0
    for c, m in zip(cells, ms):
        p = v3_p(c, m, g, kof(c), b)
        s += c['n'] * p * p - 2.0 * p * c['w'] + c['w']
        n += c['n']
    return s / n if n else float('nan')


def v3_fit_kb(cells, ms, g, rounds=4):
    lk, b = math.log(3.0), 0.0
    for _ in range(rounds):
        lk = argmin_1d(lambda x: v3_brier(cells, ms, g, lambda c: math.exp(x), b), math.log(0.01), math.log(1000.0))
        b = argmin_1d(lambda x: v3_brier(cells, ms, g, lambda c: math.exp(lk), x), -6.0, 6.0)
    return math.exp(lk), b


def v3_fit_a(M, gamma=None):
    """γ (rejilla −0,5..1,5 + áurea; o fijo), d (rejilla log 1/4..4 + áurea), k y b reajustados. -> (brier, γ, d, k, b)."""
    cells = M.cells
    memo = {}

    def inner(g):
        g = round(g, 12)
        if g in memo:
            return memo[g]
        sc = {}

        def score(ld):
            if ld not in sc:
                ms = M.at(math.exp(ld))
                k, b = v3_fit_kb(cells, ms, g)
                sc[ld] = (v3_brier(cells, ms, g, lambda c: k, b), math.exp(ld), k, b)
            return sc[ld][0]
        score(argmin_1d(score, math.log(0.25), math.log(4.0), scan=8, it=12))
        best = min(sc.values())
        memo[g] = (best[0], g, best[1], best[2], best[3])
        return memo[g]
    if gamma is not None:
        return inner(gamma)
    inner(argmin_1d(lambda g: inner(g)[0], -0.5, 1.5, scan=8, it=10))
    return min(memo.values())


def v3_fit_kc(cells, ms, g, kglob, b, minrows=300):
    """v3b: k por clase bc×rc con ≥ minrows filas de ajuste (γ, d, b de la v3a); el resto, el k global."""
    kc, nrows = {}, collections.Counter()
    for c in cells:
        nrows[c['cls']] += c['n']
    for cls, n in nrows.items():
        if n < minrows:
            continue
        sub = [(c, m) for c, m in zip(cells, ms) if c['cls'] == cls]
        sc, sm = [c for c, _ in sub], [m for _, m in sub]
        kc[cls] = math.exp(argmin_1d(lambda x: v3_brier(sc, sm, g, lambda c: math.exp(x), b),
                                     math.log(0.01), math.log(1000.0)))
    return kc, nrows


def v3_pairs(cells, ms, g, kof, b):
    out = []
    for c, m in zip(cells, ms):
        p = v3_p(c, m, g, kof(c), b)
        out.extend((p, y) for y in c['ys'])
    return out


def v3_alive_err(cells, ms, g, kof, b, s, cfloor):
    """E[vivos] = P · max(s · vivos v0, c). Error medio absoluto por fila."""
    t = n = 0.0
    for c, m in zip(cells, ms):
        p = v3_p(c, m, g, kof(c), b)
        e = p * max(s * c['f0'], cfloor)
        t += sum(abs(e - o) for o in c['obs'])
        n += c['n']
    return t / n if n else float('nan')


def v3_fit_alive(cells, ms, g, kof, b):
    s, cf = 1.0, 0.0
    for _ in range(3):
        s = argmin_1d(lambda x: v3_alive_err(cells, ms, g, kof, b, x, cf), 0.0, 2.0)
        cf = argmin_1d(lambda x: v3_alive_err(cells, ms, g, kof, b, s, x), 0.0, 1.0)
    return s, cf


def v3_worst(pairs):
    return max((abs(c[3] - c[4]) for c in calibration(pairs) if c[2] >= 50), default=float('nan'))


def v3_section(train, test, params, laws, small, big, sparams, shared, v2):
    t0 = time.time()
    key = lambda r: r['key']
    skey = lambda r: r['skey']
    Mtr = V3Margins(v3_cells(train, params, laws, key), params, laws)
    Mte = V3Margins(v3_cells(test, params, laws, key), params, laws)
    sm = [r for r in small if r['skey'] in shared]
    bg = [r for r in big if r['skey'] in shared]
    Msm = V3Margins(v3_cells(sm, sparams, laws, skey), sparams, laws)
    Mbg = V3Margins(v3_cells(bg, sparams, laws, skey), sparams, laws)
    ntr, nte = sum(c['n'] for c in Mtr.cells), sum(c['n'] for c in Mte.cells)

    # 1. descomposición del hueco con la v2 de hoy (sus d, k, b): exceso = Brier de la celda − f(1−f)
    freq = {k: sum(won(r) for r in rs) / len(rs) for k, rs in grouped([r for r in train if key(r) in params], key).items()}
    msv2 = Mte.at(v2['d'])
    dec = []
    for c, m in zip(Mte.cells, msv2):
        if c['key'] not in freq:
            continue
        p = v3_p(c, m, 0.0, v2['k'], v2['b'])
        bc_ = (c['n'] * p * p - 2.0 * p * c['w'] + c['w']) / c['n']
        f = freq[c['key']]
        dec.append((bc_ - f * (1.0 - f), c, p, f, bc_))
    ndec = sum(c['n'] for _, c, _, _, _ in dec)
    tot_ex = sum(e * c['n'] for e, c, _, _, _ in dec) / max(1, ndec)
    floor = sum(f * (1 - f) * c['n'] for _, c, _, f, _ in dec) / max(1, ndec)

    # 2-3. v3a (γ global) y v3b (k por clase); prueba de vida: γ = 0 con k global = la v2
    life = v3_fit_a(Mtr, gamma=0.0)
    _, _, dl, kl, bl = life
    life_out = v3_brier(Mte.cells, Mte.at(dl), 0.0, lambda c: kl, bl)
    life_ok = abs(life_out - v2['brier_out']) <= 0.001
    _, g, d, k, b = v3_fit_a(Mtr)
    msa_tr, msa_te = Mtr.at(d), Mte.at(d)
    a_out = v3_brier(Mte.cells, msa_te, g, lambda c: k, b)
    a_pairs = v3_pairs(Mte.cells, msa_te, g, lambda c: k, b)
    kc, nrows = v3_fit_kc(Mtr.cells, msa_tr, g, k, b)
    kofb = lambda c: kc.get(c['cls'], k)
    b_out = v3_brier(Mte.cells, msa_te, g, kofb, b)
    b_pairs = v3_pairs(Mte.cells, msa_te, g, kofb, b)
    # 5. dejando fuera un tamaño: los mismos ajustes en rojos ≤ 32, prueba en ≥ 48
    _, gs, ds, ks, bs = v3_fit_a(Msm)
    mss_tr, mss_te = Msm.at(ds), Mbg.at(ds)
    a_size = v3_brier(Mbg.cells, mss_te, gs, lambda c: ks, bs)
    kcs, _ = v3_fit_kc(Msm.cells, mss_tr, gs, ks, bs)
    b_size = v3_brier(Mbg.cells, mss_te, gs, lambda c: kcs.get(c['cls'], ks), bs)
    # 4. vivos v3 (con la variante de menor Brier fuera)
    use_b = b_out < a_out
    kofv = kofb if use_b else (lambda c: k)
    sv, cv = v3_fit_alive(Mtr.cells, msa_tr, g, kofv, b)
    e_out = v3_alive_err(Mte.cells, msa_te, g, kofv, b, sv, cv)
    kofvs = (lambda c: kcs.get(c['cls'], ks)) if use_b else (lambda c: ks)
    svs, cvs = v3_fit_alive(Msm.cells, mss_tr, gs, kofvs, bs)
    e_size = v3_alive_err(Mbg.cells, mss_te, gs, kofvs, bs, svs, cvs)

    wa, wb = v3_worst(a_pairs), v3_worst(b_pairs)
    meets = lambda bo, bsz, w: bo <= 0.11 and bsz <= 0.176 and w <= 0.08
    v2bo, v2bs = v2['brier_out'], v2['brier_size']
    best_out, best_size = (b_out, b_size) if use_b else (a_out, a_size)
    if meets(a_out, a_size, wa) or meets(b_out, b_size, wb):
        verdict = 'APRUEBA (' + ('v3a' if meets(a_out, a_size, wa) else 'v3b') + ')'
    elif v2bo - best_out < 0.004 or best_size - v2bs > 0.005:
        verdict = 'NO'
    else:
        verdict = 'ERA LA CLASE' if (a_out - b_out) > (v2bo - a_out) else 'ERA EL TAMAÑO'
    L = ['', '# F437 · fuera de vista v3 (nitidez por tamaño y por clase; vivos bimodales)\n',
         'Mismas filas, claves, particiones y a, b que v0/v1/v2. P = 1/(1+e^(−(k_c·m·(S/16)^γ + b))), m = margen v0 con '
         'el ritmo azul × d, S = A0 + R0. v3a: γ, d, k, b globales (γ por rejilla −0,5..1,5 + áurea; para cada γ, d por '
         'rejilla log 1/4..4 + áurea y k (log 0,01..1000), b por descenso por coordenadas), todo en semillas pares. '
         'v3b: v3a + k por clase bc×rc con ≥ 300 filas de ajuste (γ, d, b de la v3a). Vivos v3 = P · max(s · vivos v0, c). '
         'El Brier se cuenta por celda (emparejamiento, A0, R0, tope), que es exacto: dentro de una celda el margen es el mismo.\n',
         f'Filas: ajuste {ntr} ({len(Mtr.cells)} celdas), prueba {nte} ({len(Mte.cells)} celdas); deja fuera un tamaño: '
         f'ajuste {sum(c["n"] for c in Msm.cells)}, prueba {sum(c["n"] for c in Mbg.cells)}.\n',
         f'Prueba de vida (γ = 0, k global, d/k/b reajustados: d = {dl:.3f}, k = {kl:.3f}, b = {bl:+.3f}): Brier fuera '
         f'{life_out:.4f} frente a v2 {v2bo:.4f} → **{"VÁLIDA" if life_ok else "NO VÁLIDA"}** (±0,001).\n',
         '## 1. Descomposición del hueco de la v2 (prueba, por celda)\n',
         f'Exceso = Brier v2 de la celda − f(1−f), f = frecuencia de victoria del emparejamiento en el ajuste. Filas con '
         f'emparejamiento en el ajuste: {ndec}. Brier v2 medio {tot_ex + floor:.4f} = suelo f(1−f) {floor:.4f} + exceso '
         f'{tot_ex:.4f}.\n',
         '| celda (emparejamiento) | n | P v2 | f ajuste | f prueba | Brier v2 | f(1−f) | exceso | exceso × n |',
         '|---|---|---|---|---|---|---|---|---|']
    for e, c, p, f, bc_ in sorted(dec, key=lambda x: -x[0] * x[1]['n'])[:10]:
        L.append(f"| {fmt_key(c['key'])} | {c['n']} | {p:.2f} | {f:.2f} | {c['w'] / c['n']:.2f} | {bc_:.3f} | "
                 f"{f * (1 - f):.3f} | {e:+.3f} | {e * c['n']:+.1f} |")
    L.append('')
    L.append('| tramo A0 + R0 | n | exceso medio | exceso × n / N total |')
    L.append('|---|---|---|---|')
    for lo, hi, name in V3_TRAMOS:
        sub = [(e, c) for e, c, _, _, _ in dec if lo <= c['A0'] + c['R0'] <= hi]
        n = sum(c['n'] for _, c in sub)
        if n:
            ex = sum(e * c['n'] for e, c in sub)
            L.append(f'| {name} | {n} | {ex / n:+.4f} | {ex / ndec:+.4f} |')
    L.append('')
    L.append('| clase bc×rc | n | exceso medio | exceso × n / N total |')
    L.append('|---|---|---|---|')
    bycls = collections.defaultdict(list)
    for e, c, _, _, _ in dec:
        bycls[c['cls']].append((e, c))
    for cls, sub in sorted(bycls.items(), key=lambda kv: -sum(e * c['n'] for e, c in kv[1])):
        n = sum(c['n'] for _, c in sub)
        ex = sum(e * c['n'] for e, c in sub)
        L.append(f'| {cls} | {n} | {ex / n:+.4f} | {ex / ndec:+.4f} |')
    L += ['', '## 2-5. Ajustes v3\n',
          f'v3a: γ = {g:.3f}, d = {d:.3f}, k = {k:.3f}, b = {b:+.3f} (deja fuera un tamaño: γ = {gs:.3f}, d = {ds:.3f}, '
          f'k = {ks:.3f}, b = {bs:+.3f}).\n',
          'v3b, k por clase (filas de ajuste): ' + (', '.join(f'`{c}` {kc[c]:.3f} ({nrows[c]})' for c in sorted(kc))
                                                  or 'ninguna clase con ≥ 300') +
          '; con < 300 (k global): ' + (', '.join(f'`{c}` ({n})' for c, n in sorted(nrows.items()) if c not in kc) or '—')
          + '.\n',
          f'Vivos v3 (con {"v3b" if use_b else "v3a"}): s = {sv:.3f}, c = {cv:.3f} (deja fuera un tamaño: s = {svs:.3f}, '
          f'c = {cvs:.3f}).\n',
          '| medida | v2 hoy | v3a | v3b | meta O10 |',
          '|---|---|---|---|---|',
          f'| Brier fuera (pares → impares) | {v2bo:.4f} | {a_out:.4f} | {b_out:.4f} | ≤ 0,11 |',
          f'| Brier dejando fuera un tamaño (rojos ≤ 32 → ≥ 48) | {v2bs:.4f} | {a_size:.4f} | {b_size:.4f} | ≤ 0,176 |',
          f'| peor tramo de calibración n ≥ 50 | {v2["worst"]:.3f} | {wa:.3f} | {wb:.3f} | ≤ 0,08 |',
          f'| error de vivos fuera | {v2["e2"]:.3f} | {e_out:.3f} ({"v3b" if use_b else "v3a"}) | — | ≤ 0,12 |',
          f'| error de vivos dejando fuera un tamaño | {v2["e2s"]:.3f} | {e_size:.3f} | — | — |',
          '',
          f'Aporte: tamaño (v2 → v3a) {v2bo - a_out:+.4f}; clase (v3a → v3b) {a_out - b_out:+.4f}. Generado en '
          f'{time.time() - t0:.0f} s.\n',
          f'Veredicto (regla de F437): **{verdict}**. **VIVOS {"APRUEBA" if e_out <= 0.12 else "NO APRUEBA"}** '
          f'(error de vivos v3 fuera {e_out:.3f}, ≤ 0,12).\n']
    return L


# ---- F448 (v3c): ordenada al origen por clase. Solo se usa con --v3c; v0, v1, v2 y v3 no cambian. ----
# P = 1/(1+e^(−(k·m + b_c))), m = margen v0 con el ritmo azul × d; d, k, b = los de la v2 (γ = 0). b_c por clase bc×rc
# con ≥ 300 filas de ajuste, reajustado por Brier en el ajuste (d, k fijos) y contraído: (n·b̂_c + 300·b)/(n + 300).

V3C_MIN = 300


def v3c_brier(cells, ms, k, bof):
    s = n = 0.0
    for c, m in zip(cells, ms):
        p = logistic2(k, bof(c), m)
        s += c['n'] * p * p - 2.0 * p * c['w'] + c['w']
        n += c['n']
    return s / n if n else float('nan')


def v3c_pairs(cells, ms, k, bof):
    out = []
    for c, m in zip(cells, ms):
        p = logistic2(k, bof(c), m)
        out.extend((p, y) for y in c['ys'])
    return out


def v3c_fit_bc(cells, ms, k, b, shrink=V3C_MIN):
    """-> (b_c contraída por clase, b̂_c sin contraer, filas por clase). shrink = None: b_c = b (prueba de vida)."""
    nrows = collections.Counter()
    for c in cells:
        nrows[c['cls']] += c['n']
    bc, raw = {}, {}
    for cls, n in nrows.items():
        if n < V3C_MIN:
            continue
        sub = [(c, m) for c, m in zip(cells, ms) if c['cls'] == cls]
        sc, sm = [c for c, _ in sub], [m for _, m in sub]
        raw[cls] = argmin_1d(lambda x: v3c_brier(sc, sm, k, lambda c: x), -8.0, 8.0)
        bc[cls] = b if shrink is None else (n * raw[cls] + shrink * b) / (n + shrink)
    return bc, raw, nrows


def v3c_table(train_cells, test_cells, by):
    """Brier fuera de una tabla de frecuencias de victoria del ajuste, agrupada por by(c) (sin grupo: la global)."""
    w, n = collections.Counter(), collections.Counter()
    for c in train_cells:
        w[by(c)] += c['w']
        n[by(c)] += c['n']
    tot = sum(w.values()) / max(1, sum(n.values()))
    s = m = 0.0
    for c in test_cells:
        f = w[by(c)] / n[by(c)] if n[by(c)] else tot
        s += c['n'] * f * f - 2.0 * f * c['w'] + c['w']
        m += c['n']
    return s / m if m else float('nan')


def v3c_floor(train_cells, test_cells):
    """Suelo f(1−f) de F437: f = frecuencia del emparejamiento (clave) en el ajuste, media sobre las filas de prueba."""
    w, n = collections.Counter(), collections.Counter()
    for c in train_cells:
        w[c['key']] += c['w']
        n[c['key']] += c['n']
    t = m = 0.0
    for c in test_cells:
        if n[c['key']]:
            f = w[c['key']] / n[c['key']]
            t += f * (1.0 - f) * c['n']
            m += c['n']
    return t / m if m else float('nan')


def v3c_run(Mtr, Mte, Msm, Mbg):
    """Ajusta v2 (γ = 0) y v3c en las celdas dadas. -> dict con los números de la meta."""
    _, _, d, k, b = v3_fit_a(Mtr, gamma=0.0)
    mtr, mte = Mtr.at(d), Mte.at(d)
    bc, raw, nrows = v3c_fit_bc(Mtr.cells, mtr, k, b)
    bof = lambda c: bc.get(c['cls'], b)
    _, _, ds, ks, bs = v3_fit_a(Msm, gamma=0.0)
    msm, mbg = Msm.at(ds), Mbg.at(ds)
    bcs, _, _ = v3c_fit_bc(Msm.cells, msm, ks, bs)
    p2 = v3c_pairs(Mte.cells, mte, k, lambda c: b)
    p3 = v3c_pairs(Mte.cells, mte, k, bof)
    return {'d': d, 'k': k, 'b': b, 'bc': bc, 'raw': raw, 'nrows': nrows, 'mte': mte,
            'v2_out': v3c_brier(Mte.cells, mte, k, lambda c: b), 'v3c_out': v3c_brier(Mte.cells, mte, k, bof),
            'v2_size': v3c_brier(Mbg.cells, mbg, ks, lambda c: bs),
            'v3c_size': v3c_brier(Mbg.cells, mbg, ks, lambda c: bcs.get(c['cls'], bs)),
            'v2_worst': v3_worst(p2), 'v3c_worst': v3_worst(p3), 'bof': bof,
            'tab_key': v3c_table(Mtr.cells, Mte.cells, lambda c: c['key']),
            'tab_cls': v3c_table(Mtr.cells, Mte.cells, lambda c: c['cls']),
            'floor': v3c_floor(Mtr.cells, Mte.cells),
            'ntr': sum(c['n'] for c in Mtr.cells), 'nte': sum(c['n'] for c in Mte.cells),
            'nsm': sum(c['n'] for c in Msm.cells), 'nbg': sum(c['n'] for c in Mbg.cells)}


def v3c_section(train, test, params, laws, small, big, sparams, shared, v2):
    t0 = time.time()
    key = lambda r: r['key']
    skey = lambda r: r['skey']
    sm = [r for r in small if r['skey'] in shared]
    bg = [r for r in big if r['skey'] in shared]

    def margins(tr, te, s_, b_):
        return (V3Margins(v3_cells(tr, params, laws, key), params, laws),
                V3Margins(v3_cells(te, params, laws, key), params, laws),
                V3Margins(v3_cells(s_, sparams, laws, skey), sparams, laws),
                V3Margins(v3_cells(b_, sparams, laws, skey), sparams, laws))
    Mtr, Mte, Msm, Mbg = margins(train, test, sm, bg)
    R = v3c_run(Mtr, Mte, Msm, Mbg)
    # prueba de vida: b_c = b para todos (contracción infinita) = la v2 de hoy (±0,001)
    life_bc, _, _ = v3c_fit_bc(Mtr.cells, Mtr.at(R['d']), R['k'], R['b'], shrink=None)
    life = v3c_brier(Mte.cells, R['mte'], R['k'], lambda c: life_bc.get(c['cls'], R['b']))
    life_ok = abs(life - v2['brier_out']) <= 0.001
    # aparte, solo dato: sin las filas de terreno village (entran como campo abierto, sin etiqueta; F437 punto 1)
    nv = lambda rs: [r for r in rs if r['terrain'] != 'village']
    Rv = v3c_run(*margins(nv(train), nv(test), nv(sm), nv(bg)))

    v2bo, v2bs = v2['brier_out'], v2['brier_size']
    o, sz, w = R['v3c_out'], R['v3c_size'], R['v3c_worst']
    if o <= 0.1124 - 0.002 and sz - v2bs <= 0.005:
        verdict = 'APRUEBA'
        if o <= 0.11 and sz <= 0.176 and w <= 0.08:
            verdict += ' y CUMPLE O10 (falta el 2.º lote con las semillas cambiadas de lado)'
    elif v2bo - o >= 0.004 and sz - v2bs <= 0.005:
        verdict = 'MEJORA SIN LLEGAR'
    else:
        verdict = 'NO'
    L = ['', '# F448 · fuera de vista v3c (ordenada al origen por clase, contraída)\n',
         'Mismas filas, claves, particiones y a, b que v0/v1/v2. P = 1/(1+e^(−(k·m + b_c))), m = margen v0 con el ritmo '
         'azul × d; d, k, b = los de la v2 (γ = 0, reajustados por celdas en pares como la prueba de vida de F437). '
         f'b_c por clase bc×rc con ≥ {V3C_MIN} filas de ajuste: b̂_c por Brier en pares (d, k fijos), contraída '
         f'b_c = (n·b̂_c + {V3C_MIN}·b)/(n + {V3C_MIN}); el resto usa la b global. Lectura del ejecutor: «emparejamiento» '
         '= clase azul × clase roja (bc×rc), como dice la ficha entre paréntesis; con la clave completa ninguna llega a 300 filas.\n',
         f'Filas: ajuste {R["ntr"]}, prueba {R["nte"]}; deja fuera un tamaño: ajuste {R["nsm"]}, prueba {R["nbg"]}.\n',
         f'Prueba de vida (b_c = b para todas): Brier fuera {life:.4f} frente a v2 {v2bo:.4f} → '
         f'**{"VÁLIDA" if life_ok else "NO VÁLIDA"}** (±0,001).\n',
         f'v2 (celdas): d = {R["d"]:.3f}, k = {R["k"]:.3f}, b = {R["b"]:+.3f}. b_c por clase (b̂_c sin contraer; filas de '
         'ajuste): ' + (', '.join(f'`{c}` {R["bc"][c]:+.3f} ({R["raw"][c]:+.3f}; {R["nrows"][c]})' for c in sorted(R['bc']))
                       or 'ninguna con ≥ 300') +
         '; con < 300 (b global): ' + (', '.join(f'`{c}` ({n})' for c, n in sorted(R['nrows'].items()) if c not in R['bc'])
                                       or '—') + '.\n',
         '| medida | v2 hoy | v2 (celdas) | v3c | v2 sin village | v3c sin village | meta O10 |',
         '|---|---|---|---|---|---|---|',
         f'| Brier fuera (pares → impares) | {v2bo:.4f} | {R["v2_out"]:.4f} | {o:.4f} | {Rv["v2_out"]:.4f} | '
         f'{Rv["v3c_out"]:.4f} | ≤ 0,11 |',
         f'| Brier dejando fuera un tamaño (rojos ≤ 32 → ≥ 48) | {v2bs:.4f} | {R["v2_size"]:.4f} | {sz:.4f} | '
         f'{Rv["v2_size"]:.4f} | {Rv["v3c_size"]:.4f} | ≤ 0,176 |',
         f'| peor tramo de calibración n ≥ 50 | {v2["worst"]:.3f} | {R["v2_worst"]:.3f} | {w:.3f} | {Rv["v2_worst"]:.3f} | '
         f'{Rv["v3c_worst"]:.3f} | ≤ 0,08 |',
         f'| referencia: tabla por emparejamiento (clave), Brier fuera | — | {R["tab_key"]:.4f} | — | {Rv["tab_key"]:.4f} | — | — |',
         f'| referencia: suelo f(1−f) de F437 (clave) | — | {R["floor"]:.4f} | — | {Rv["floor"]:.4f} | — | — |',
         f'| referencia: tabla por clase bc×rc, Brier fuera | — | {R["tab_cls"]:.4f} | — | {Rv["tab_cls"]:.4f} | — | — |',
         '',
         f'Sin village: filas ajuste {Rv["ntr"]}, prueba {Rv["nte"]} (d, k, b, b_c reajustados; a, b de la v0 los mismos).\n',
         '## Exceso por celda con la v3c (prueba, las 10 peores; f = frecuencia del emparejamiento en el ajuste)\n',
         '| celda (emparejamiento) | n | P v3c | f ajuste | f prueba | Brier v3c | f(1−f) | exceso | exceso × n |',
         '|---|---|---|---|---|---|---|---|---|']
    freq = {k_: sum(won(r) for r in rs) / len(rs) for k_, rs in grouped([r for r in train if key(r) in params], key).items()}
    dec = []
    for c, m in zip(Mte.cells, R['mte']):
        if c['key'] not in freq:
            continue
        p = logistic2(R['k'], R['bof'](c), m)
        bcell = (c['n'] * p * p - 2.0 * p * c['w'] + c['w']) / c['n']
        f = freq[c['key']]
        dec.append((bcell - f * (1.0 - f), c, p, f, bcell))
    for e, c, p, f, bcell in sorted(dec, key=lambda x: -x[0] * x[1]['n'])[:10]:
        L.append(f"| {fmt_key(c['key'])} | {c['n']} | {p:.2f} | {f:.2f} | {c['w'] / c['n']:.2f} | {bcell:.3f} | "
                 f"{f * (1 - f):.3f} | {e:+.3f} | {e * c['n']:+.1f} |")
    L += ['', f'Aporte b_c (v2 celdas → v3c) {R["v2_out"] - o:+.4f}; dejando fuera un tamaño frente a v2 hoy '
          f'{sz - v2bs:+.4f}. Generado en {time.time() - t0:.0f} s.\n',
          f'Veredicto (regla de F448): **{verdict}** — v3c fuera {o:.4f} (APRUEBA ≤ 0,1104; MEJORA si baja ≥ 0,004 '
          f'frente a v2 {v2bo:.4f}), dejando fuera un tamaño {sz:.4f} (no empeorar > 0,005 frente a {v2bs:.4f}), '
          f'peor tramo {w:.3f}.\n']
    return L


# ---- F450 (v3d): la v3c con la ordenada por clase × terreno T ∈ {aldea, resto}. Solo con --v3d. ----
# b_{c,T} por (bc×rc, T) con ≥ 300 filas de ajuste, b̂ por Brier (d, k fijos), contraída hacia la b_c de la v3c:
# (n·b̂ + 300·b_c)/(n + 300); grupos con < 300 filas usan la b_c de la v3c (y esta la b global si su clase no llega).
# T sale de la clave (el terreno es el 6.º campo de la clave y de la clave sin nº rojo): aldea = terrain == 'village'.

def v3d_T(c, life=False):
    return 'resto' if life or c['key'][5] != 'village' else 'aldea'


def v3d_fit_bct(cells, ms, k, b, bc, life=False, shrink=V3C_MIN):
    nrows = collections.Counter()
    for c in cells:
        nrows[(c['cls'], v3d_T(c, life))] += c['n']
    bct, raw = {}, {}
    for ct, n in nrows.items():
        if n < V3C_MIN:
            continue
        sub = [(c, m) for c, m in zip(cells, ms) if (c['cls'], v3d_T(c, life)) == ct]
        sc, sm = [c for c, _ in sub], [m for _, m in sub]
        raw[ct] = argmin_1d(lambda x: v3c_brier(sc, sm, k, lambda c: x), -8.0, 8.0)
        base = bc.get(ct[0], b)
        bct[ct] = (n * raw[ct] + shrink * base) / (n + shrink)
    return bct, raw, nrows


def v3d_run(Mtr, Mte, Msm, Mbg, life=False):
    """v2 (γ = 0), v3c y v3d en las mismas celdas. -> dict con los números de la meta, en total, aldea y resto."""
    _, _, d, k, b = v3_fit_a(Mtr, gamma=0.0)
    mtr, mte = Mtr.at(d), Mte.at(d)
    bc, _, _ = v3c_fit_bc(Mtr.cells, mtr, k, b)
    bct, raw, nrows = v3d_fit_bct(Mtr.cells, mtr, k, b, bc, life)
    _, _, ds, ks, bs = v3_fit_a(Msm, gamma=0.0)
    msm, mbg = Msm.at(ds), Mbg.at(ds)
    bcs, _, _ = v3c_fit_bc(Msm.cells, msm, ks, bs)
    bcts, _, _ = v3d_fit_bct(Msm.cells, msm, ks, bs, bcs, life)
    arms = {'v2': lambda c: b, 'v3c': lambda c: bc.get(c['cls'], b),
            'v3d': lambda c: bct.get((c['cls'], v3d_T(c, life)), bc.get(c['cls'], b))}
    sarms = {'v2': lambda c: bs, 'v3c': lambda c: bcs.get(c['cls'], bs),
             'v3d': lambda c: bcts.get((c['cls'], v3d_T(c, life)), bcs.get(c['cls'], bs))}
    R = {'d': d, 'k': k, 'b': b, 'bc': bc, 'bct': bct, 'raw': raw, 'nrows': nrows, 'mte': mte, 'arms': arms,
         'ntr': sum(c['n'] for c in Mtr.cells), 'nte': sum(c['n'] for c in Mte.cells),
         'nsm': sum(c['n'] for c in Msm.cells), 'nbg': sum(c['n'] for c in Mbg.cells)}
    for T in ('aldea', 'resto'):
        R['nte_' + T] = sum(c['n'] for c in Mte.cells if v3d_T(c, life) == T)
    for a, bof in arms.items():
        R[a + '_out'] = v3c_brier(Mte.cells, mte, k, bof)
        R[a + '_worst'] = v3_worst(v3c_pairs(Mte.cells, mte, k, bof))
        R[a + '_size'] = v3c_brier(Mbg.cells, mbg, ks, sarms[a])
        for T in ('aldea', 'resto'):
            sub = [(c, m) for c, m in zip(Mte.cells, mte) if v3d_T(c, life) == T]
            R[f'{a}_{T}'] = v3c_brier([c for c, _ in sub], [m for _, m in sub], k, bof)
    return R


def v3d_section(train, test, params, laws, small, big, sparams, shared, v2):
    t0 = time.time()
    key = lambda r: r['key']
    skey = lambda r: r['skey']
    sm = [r for r in small if r['skey'] in shared]
    bg = [r for r in big if r['skey'] in shared]
    Ms = (V3Margins(v3_cells(train, params, laws, key), params, laws),
          V3Margins(v3_cells(test, params, laws, key), params, laws),
          V3Margins(v3_cells(sm, sparams, laws, skey), sparams, laws),
          V3Margins(v3_cells(bg, sparams, laws, skey), sparams, laws))
    R = v3d_run(*Ms)
    Rl = v3d_run(*Ms, life=True)  # prueba de vida: T = resto para todas las filas
    life_ok = abs(Rl['v3d_out'] - R['v3c_out']) <= 0.001
    o, sz, w = R['v3d_out'], R['v3d_size'], R['v3d_worst']
    c_o, c_sz = R['v3c_out'], R['v3c_size']
    if o <= 0.110 and sz <= 0.176 and sz - c_sz <= 0.005 and w <= 0.08:
        verdict = 'CUMPLE O10 (1.er lote; falta el 2.º con las semillas cambiadas de lado)'
    elif c_o - o >= 0.004 and sz - c_sz <= 0.005:
        verdict = 'MEJORA SIN LLEGAR'
    else:
        verdict = 'NO'
    fmt = lambda x: f'{x:.4f}' if x == x else '—'
    L = ['', '# F450 · fuera de vista v3d (ordenada al origen por clase × terreno aldea/resto, contraída)\n',
         'La v3c de F448 tal cual (mismas filas, claves, particiones, a, b, d, k, b, b_c) con una sola cosa distinta: la '
         f'ordenada es b_(c,T) con c = bc×rc y T = aldea (`terrain == village`) o resto. Grupos (c, T) con ≥ {V3C_MIN} '
         f'filas de ajuste: b̂ por Brier en pares (d, k fijos), contraída b_(c,T) = (n·b̂ + {V3C_MIN}·b_c)/(n + {V3C_MIN}) '
         'hacia la b_c de la v3c; con menos filas, la b_c de la v3c. Lectura del ejecutor: el umbral de 300 filas por grupo '
         'es «la misma contracción» de la v3c.\n',
         f'Filas: ajuste {R["ntr"]}, prueba {R["nte"]} (aldea {R["nte_aldea"]}, resto {R["nte_resto"]}); deja fuera un '
         f'tamaño: ajuste {R["nsm"]}, prueba {R["nbg"]}.\n',
         f'Prueba de vida (T = resto para todas): v3d fuera {Rl["v3d_out"]:.4f} frente a v3c {c_o:.4f} → '
         f'**{"VÁLIDA" if life_ok else "NO VÁLIDA"}** (±0,001).\n',
         f'd = {R["d"]:.3f}, k = {R["k"]:.3f}, b = {R["b"]:+.3f}. b_(c,T) (b̂ sin contraer; b_c de la v3c; filas): '
         + (', '.join(f'`{c}/{T}` {R["bct"][(c, T)]:+.3f} ({R["raw"][(c, T)]:+.3f}; {R["bc"].get(c, R["b"]):+.3f}; '
                      f'{R["nrows"][(c, T)]})' for c, T in sorted(R['bct'])) or 'ninguno con ≥ 300')
         + '; con < 300: ' + (', '.join(f'`{c}/{T}` ({n})' for (c, T), n in sorted(R['nrows'].items())
                                        if (c, T) not in R['bct']) or '—') + '.\n',
         '| medida | v2 hoy | v2 (celdas) | v3c | v3d | meta O10 |',
         '|---|---|---|---|---|---|',
         f'| Brier fuera (pares → impares), todas | {v2["brier_out"]:.4f} | {fmt(R["v2_out"])} | {fmt(c_o)} | {fmt(o)} | ≤ 0,11 |',
         f'| Brier dejando fuera un tamaño | {v2["brier_size"]:.4f} | {fmt(R["v2_size"])} | {fmt(c_sz)} | {fmt(sz)} | ≤ 0,176 |',
         f'| peor tramo de calibración n ≥ 50 | {v2["worst"]:.3f} | {R["v2_worst"]:.3f} | {R["v3c_worst"]:.3f} | {w:.3f} | ≤ 0,08 |',
         f'| Brier fuera, solo aldea | — | {fmt(R["v2_aldea"])} | {fmt(R["v3c_aldea"])} | {fmt(R["v3d_aldea"])} | — |',
         f'| Brier fuera, solo resto | — | {fmt(R["v2_resto"])} | {fmt(R["v3c_resto"])} | {fmt(R["v3d_resto"])} | — |',
         '',
         '## Exceso por celda con la v3d (prueba, las 10 peores; f = frecuencia del emparejamiento en el ajuste)\n',
         '| celda (emparejamiento) | n | P v3d | f ajuste | f prueba | Brier v3d | f(1−f) | exceso | exceso × n |',
         '|---|---|---|---|---|---|---|---|---|']
    freq = {k_: sum(won(r) for r in rs) / len(rs) for k_, rs in grouped([r for r in train if key(r) in params], key).items()}
    dec = []
    for c, m in zip(Ms[1].cells, R['mte']):
        if c['key'] not in freq:
            continue
        p = logistic2(R['k'], R['arms']['v3d'](c), m)
        bcell = (c['n'] * p * p - 2.0 * p * c['w'] + c['w']) / c['n']
        f = freq[c['key']]
        dec.append((bcell - f * (1.0 - f), c, p, f, bcell))
    for e, c, p, f, bcell in sorted(dec, key=lambda x: -x[0] * x[1]['n'])[:10]:
        L.append(f"| {fmt_key(c['key'])} | {c['n']} | {p:.2f} | {f:.2f} | {c['w'] / c['n']:.2f} | {bcell:.3f} | "
                 f"{f * (1 - f):.3f} | {e:+.3f} | {e * c['n']:+.1f} |")
    L += ['', f'Aporte b_(c,T) (v3c → v3d) {c_o - o:+.4f}; dejando fuera un tamaño frente a v3c {sz - c_sz:+.4f}. '
          f'Generado en {time.time() - t0:.0f} s.\n',
          f'Veredicto (regla de F450): **{verdict}** — v3d fuera {o:.4f} (CUMPLE ≤ 0,110; MEJORA si baja ≥ 0,004 frente a '
          f'v3c {c_o:.4f}), dejando fuera un tamaño {sz:.4f} (≤ 0,176 y no peor que v3c {c_sz:.4f} + 0,005), peor tramo '
          f'{w:.3f} (≤ 0,08).\n']
    return L


# ---- F487 (aldea): tabla empírica aparte y prudente para las peleas de aldea. Solo con --aldea; nada más cambia. ----
# Filas de aldea = las mismas de F450 (`terrain == 'village'` entre las que usa el modelo general). Celda = clase azul ×
# clase roja × tramo de razón de fuerzas A0/R0. p = (w + k·0,5)/(n + k), k ∈ {4, 8, 16, 32} elegido fuera de muestra
# (dejando fuera un lote dentro del ajuste). Prudencia: p' = min(p, Wilson inferior 80 % (z = 1,2816)); celda con
# n < 8: p' = min(0,5, 0,5·p de la v3c). Vivos (fracción, si gana) = media de la celda en las ganadas, encogida igual
# hacia la media de aldea del ajuste. La p de la v3c de cada fila sale de un ajuste cruzado por semilla (pares → impares
# y al revés; las leyes, las de pares), así que nunca es dentro de muestra.

ALDEA_KS = (4, 8, 16, 32)
ALDEA_MIN = 8
ALDEA_Z = 1.2816
ALDEA_TRAMOS = ((0.35, '≤ 1:3'), (0.75, '≈ 1:2'), (1.5, 'parejo'), (float('inf'), 'ventaja azul'))


ALDEA_PARTIDA = False  # F537: solo con --aldea-partida; apagada, aldea_cell es la de F487/F496 tal cual
ALDEA_TAMANOS = False  # F547: solo con --aldea-tamanos; apagada, la prudencia es la de F487/F537 tal cual
ALDEA_ZS = (0.5, 1.0, 1.2816)  # F547: z de la cota entre tamaños, elegido dejando fuera un tamaño dentro del ajuste
ALDEA_SMIN = 4  # F547: un tamaño cuenta en la cota si tiene ≥ 4 corridas en la celda


def aldea_bc(r):
    """F537: con ALDEA_PARTIDA, `cuerpo` -> `escudo` (kit:shield/start ≥ 0,5) o `espada`; sin ningún kit:* sigue `cuerpo`."""
    if not ALDEA_PARTIDA or r['bc'] != 'cuerpo' or not r.get('haskit'):
        return r['bc']
    return 'escudo' if r['shield'] >= 0.5 else 'espada'


def aldea_cell(r):
    ratio = r['A0'] / max(1, r['R0'])
    return (aldea_bc(r), r['rc'], next(n for hi, n in ALDEA_TRAMOS if ratio < hi))


def wilson_lo(w, n, z=ALDEA_Z):
    if n <= 0:
        return 0.0
    f = w / n
    den = 1.0 + z * z / n
    return max(0.0, (f + z * z / (2 * n) - z * math.sqrt(f * (1 - f) / n + z * z / (4 * n * n))) / den)


def aldea_table(rows):
    # n, victorias, n ganadas, suma vivos en ganadas, F547: {tamaño (R0): [n, victorias]}
    t = collections.defaultdict(lambda: [0, 0.0, 0, 0.0, collections.defaultdict(lambda: [0, 0.0])])
    for r in rows:
        c = t[aldea_cell(r)]
        c[0] += 1
        c[1] += won(r)
        if won(r):
            c[2] += 1
            c[3] += r['A'] / max(1, r['A0'])
        z = c[4][r['R0']]  # misma clave de tamaño que la validación "deja fuera un tamaño"
        z[0] += 1
        z[1] += won(r)
    wins = [r['A'] / max(1, r['A0']) for r in rows if won(r)]
    return t, (sum(wins) / len(wins) if wins else 0.0)


def aldea_sizes(cell):
    """F547: tasas por tamaño con ≥ ALDEA_SMIN corridas -> (S, media m, sd n − 1 o None si S < 2)."""
    ps = [w / n for n, w in cell[4].values() if n >= ALDEA_SMIN] if len(cell) > 4 else []
    S = len(ps)
    if S == 0:
        return 0, None, None
    m = sum(ps) / S
    sd = math.sqrt(sum((x - m) ** 2 for x in ps) / (S - 1)) if S >= 2 else None
    return S, m, sd


def aldea_tau(t):
    """F547: τ = mediana de las sd de las celdas del ajuste con S ≥ 3 (un número por ajuste); None si no hay."""
    sds = sorted(sd for S, _, sd in (aldea_sizes(c) for c in t.values()) if S >= 3)
    if not sds:
        return None
    h = len(sds) // 2
    return sds[h] if len(sds) % 2 else (sds[h - 1] + sds[h]) / 2


def aldea_cota(cell, tau, z):
    """F547: cota prudente entre tamaños, m − z·sd_e·sqrt(1 + 1/S); None si no hay tamaños o no hay sd_e."""
    S, m, sd = aldea_sizes(cell)
    if S == 0:
        return None
    sd_e = sd if S >= 3 else (max(sd, tau) if tau is not None else sd) if S == 2 else tau
    if sd_e is None:
        return None
    return m - z * sd_e * math.sqrt(1 + 1 / S)


def aldea_predict(t, pool, k, r, prudent, tz=None):
    """-> (p, vivos si gana, n de la celda en el ajuste). tz = (τ, z) de F547 (solo con --aldea-tamanos)."""
    cell = t.get(aldea_cell(r), (0, 0.0, 0, 0.0))
    n, w, nw, sw = cell[:4]
    p = (w + k * 0.5) / (n + k)
    if prudent:
        if n < ALDEA_MIN:
            p = min(0.5, 0.5 * r['p_v3c'])
        else:
            p = min(p, wilson_lo(w, n))
            cota = aldea_cota(cell, *tz) if tz is not None else None
            if cota is not None:
                p = max(0.0, min(p, cota))
    return p, (sw + k * pool) / (nw + k), n


def aldea_over(pairs):
    cal = [c for c in calibration(pairs) if c[2] >= 30]
    return max((max(0.0, c[3] - c[4]) for c in cal), default=0.0)


def aldea_pick_z(train, k):
    """F547: z fuera de muestra dejando fuera un tamaño dentro del ajuste: el de menor Brier con exceso ≤ 0,05;
    si ninguno, el mayor. τ se recalcula en cada ajuste interno."""
    sizes = sorted({r['R0'] for r in train})
    pr = {z: [] for z in ALDEA_ZS}
    for s_ in sizes:
        t, pool = aldea_table([r for r in train if r['R0'] != s_])
        tau = aldea_tau(t)
        for r in train:
            if r['R0'] == s_:
                for z in ALDEA_ZS:
                    pr[z].append((aldea_predict(t, pool, k, r, True, (tau, z))[0], won(r)))
    ok = [(brier(pr[z]), z) for z in ALDEA_ZS if pr[z] and aldea_over(pr[z]) <= 0.05]
    return min(ok)[1] if ok else max(ALDEA_ZS)


def aldea_pick_k(train, prudent):
    """k fuera de muestra: dejando fuera un lote dentro del ajuste, el k de menor Brier."""
    lotes = sorted({r['lote'] for r in train})
    best = None
    for k in ALDEA_KS:
        pr = []
        for L in lotes:
            t, pool = aldea_table([r for r in train if r['lote'] != L])
            pr += [(aldea_predict(t, pool, k, r, prudent)[0], won(r)) for r in train if r['lote'] == L]
        v = brier(pr)
        if best is None or v < best[0]:
            best = (v, k)
    return best[1] if best else ALDEA_KS[0]


def aldea_eval(folds, arm):
    """folds = [(ajuste, prueba)]. arm ∈ {'v3c', 'tabla', 'prudente'}. -> (Brier, calibración, error vivos, % n<8, ks, huecos)."""
    pairs, alive, ks, empty = [], [], [], collections.Counter()
    zs, taus, Sdist = [], [], collections.Counter()
    nsmall = 0
    for tr, te in folds:
        if arm == 'v3c':
            pairs += [(r['p_v3c'], won(r)) for r in te]
            continue
        prudent = arm == 'prudente'
        k = aldea_pick_k(tr, prudent)
        ks.append(k)
        t, pool = aldea_table(tr)
        tz = None
        if prudent and ALDEA_TAMANOS:  # F547: k como en F537; luego τ y z de este ajuste
            tz = (aldea_tau(t), aldea_pick_z(tr, k))
            taus.append(tz[0])
            zs.append(tz[1])
        for r in te:
            p, s, n = aldea_predict(t, pool, k, r, prudent, tz)
            pairs.append((p, won(r)))
            if tz is not None and n >= ALDEA_MIN:
                S = aldea_sizes(t[aldea_cell(r)])[0]
                Sdist['0' if S == 0 else '1' if S == 1 else '2' if S == 2 else '≥3'] += 1
            if won(r):
                alive.append(abs(s - r['A'] / max(1, r['A0'])))
            if n < ALDEA_MIN:
                nsmall += 1
                empty[aldea_cell(r)] += 1
    cal = [c for c in calibration(pairs) if c[2] >= 30]
    return {'brier': brier(pairs), 'cal': cal, 'over': max((max(0.0, c[3] - c[4]) for c in cal), default=0.0),
            'alive': sum(alive) / len(alive) if alive else float('nan'), 'small': nsmall / max(1, len(pairs)),
            'ks': ks, 'empty': empty, 'n': len(pairs), 'zs': zs, 'taus': taus, 'Sdist': Sdist}


def aldea_v3c(fit_rows, pred_rows, params, laws):
    """v3c (F448) ajustada en fit_rows; pone r['p_v3c'] en las pred_rows cuya clave conoce."""
    key = lambda r: r['key']
    M = V3Margins(v3_cells(fit_rows, params, laws, key), params, laws)
    _, _, d, k, b = v3_fit_a(M, gamma=0.0)
    bc, _, _ = v3c_fit_bc(M.cells, M.at(d), k, b)
    for r in pred_rows:
        if key(r) in params:
            r['p_v3c'] = logistic2(k, bc.get(f"{r['bc']}×{r['rc']}", b), margin_d(r, params, laws, key, d))


def aldea_section(runs, train, test, params, laws, out=None):
    t0 = time.time()
    vil = lambda rs: [r for r in rs if r['terrain'] == 'village']
    aldea_v3c(train, vil(test), params, laws)  # pares → impares (= F448/F450)
    life = brier([(r['p_v3c'], won(r)) for r in vil(test) if 'p_v3c' in r])
    rest = [r for r in test if r['terrain'] != 'village']
    aldea_v3c(train, rest, params, laws)
    life_rest = brier([(r['p_v3c'], won(r)) for r in rest if 'p_v3c' in r])
    params_b = fit_all(test, laws)  # impares → pares (las leyes, las de pares)
    aldea_v3c(test, vil(train), params_b, laws)
    V = [r for r in vil(runs) if 'p_v3c' in r]
    tr_p, te_i = [r for r in V if r['seed'] % 2 == 0], [r for r in V if r['seed'] % 2 == 1]
    lotes = sorted({r['lote'] for r in V})
    sizes = sorted({r['R0'] for r in V})
    vals = {'semillas (pares → impares)': [(tr_p, te_i)],
            f'deja fuera un lote ({len(lotes)})': [([r for r in V if r['lote'] != L], [r for r in V if r['lote'] == L])
                                                   for L in lotes],
            'deja fuera un tamaño (rojos ' + '/'.join(map(str, sizes)) + ')':
                [([r for r in V if r['R0'] != s], [r for r in V if r['R0'] == s]) for s in sizes]}
    arms = (('v3c en aldea', 'v3c'), ('tabla sin prudencia', 'tabla'), ('tabla con prudencia', 'prudente'))
    res = {(vn, a): aldea_eval(f, a) for vn, f in vals.items() for _, a in arms}
    tab, _ = aldea_table(V)
    if out is not None:  # F537: el ejecutor compara los dos brazos sin volver a leer la tabla
        out.update(res=res, vals=list(vals), V=V)
    title = ('# F547 · aldea: F537 con la cota prudente entre tamaños\n' if ALDEA_TAMANOS
             else '# F537 · aldea: la misma tabla con `cuerpo` partido en espada / escudo\n' if ALDEA_PARTIDA
             else '# F487 · aldea: tabla empírica aparte y prudente\n')
    L = ['', title,
         f'Filas de aldea (terrain village) con p de la v3c: {len(V)} de {len(vil(runs))}; lotes {len(lotes)}; tamaños '
         f'(rojos) {sizes}. Prueba de vida v3c pares → impares: aldea {life:.4f}, resto {life_rest:.4f}.\n',
         '| validación | brazo | n | Brier | exceso de promesa máx. (tramos n ≥ 30) | error vivos (si gana) | % filas en celdas n < 8 | k |',
         '|---|---|---|---|---|---|---|---|']
    for vn in vals:
        for an, a in arms:
            e = res[(vn, a)]
            kk = '/'.join(f'{k}×{c}' for k, c in sorted(collections.Counter(e['ks']).items())) or '—'
            L.append(f"| {vn} | {an} | {e['n']} | {e['brier']:.4f} | {e['over']:.3f} | "
                     f"{'—' if a == 'v3c' else format(e['alive'], '.3f')} | "
                     f"{'—' if a == 'v3c' else format(100 * e['small'], '.0f') + ' %'} | {kk} |")
    L += ['', '## Calibración por tramo de p (n ≥ 30): p media / observado (n)\n']
    for vn in vals:
        for an, a in arms:
            L.append(f'- {vn} · {an}: ' + ', '.join(f'[{c[0]:.1f}–{c[1]:.1f}) {c[3]:.2f}/{c[4]:.2f} ({c[2]})'
                                                    for c in res[(vn, a)]['cal']))
    L += ['', '## Celdas (todas las filas de aldea): n, victorias azules\n',
          ', '.join(f'`{"×".join(c)}` {v[0]} ({v[1] / v[0]:.2f})' for c, v in sorted(tab.items(), key=lambda x: -x[1][0]))]
    emp = collections.Counter()
    for vn in vals:
        emp.update(res[(vn, 'prudente')]['empty'])
    L += ['', 'Celdas sin datos (n < 8 en el ajuste) más usadas en prueba, todas las validaciones: '
          + (', '.join(f'`{"×".join(c)}` {n}' for c, n in emp.most_common(6)) or 'ninguna') + '.\n']
    # la regla se aplica en las dos validaciones de la ficha (lote y tamaño); semillas queda como referencia (F450)
    ficha = list(vals)[1:]
    overs = {vn: res[(vn, 'prudente')]['over'] for vn in ficha}
    smalls = {vn: res[(vn, 'prudente')]['small'] for vn in ficha}
    briers = {vn: res[(vn, 'prudente')]['brier'] for vn in ficha}
    flags = []
    if max(overs.values()) > 0.05:
        flags.append('NO')
    if max(smalls.values()) > 0.40:
        flags.append('FALTAN DATOS')
    if not flags:
        flags.append('SIRVE' if max(briers.values()) <= 0.208 else 'NO')
    L.append(f'Veredicto (regla de F487, en lote y tamaño): **{" + ".join(flags)}** — con prudencia, exceso máx. '
             + ', '.join(f'{vn} {overs[vn]:.3f}' for vn in ficha) + ' (≤ 0,05); Brier '
             + ', '.join(f'{vn} {briers[vn]:.4f}' for vn in ficha) + ' (≤ 0,208); % filas en celdas n < 8 '
             + ', '.join(f'{vn} {100 * smalls[vn]:.0f} %' for vn in ficha) + ' (> 40 % = FALTAN DATOS). '
             f'Generado en {time.time() - t0:.0f} s.\n')
    return L


def aldea_partida_report(base, part):
    """F537: prueba de vida (n por clase partida, t509-melee/shield) y veredicto dicho antes en la ficha."""
    V = part['V']
    cnt = collections.Counter(aldea_bc(r) for r in V if r['bc'] == 'cuerpo')
    sc = lambda pre: collections.Counter(aldea_bc(r) for r in V if r['row']['scenario'].startswith(pre))
    L = ['', '## F537 · prueba de vida y veredicto\n',
         f"Filas `cuerpo` de aldea: espada {cnt['espada']}, escudo {cnt['escudo']}, cuerpo sin kit {cnt['cuerpo']}. "
         f"`t509-melee-*` -> {dict(sc('t509-melee-'))}; `t509-shield-*` -> {dict(sc('t509-shield-'))}.\n",
         '| validación | exceso F487 | exceso partida | Brier F487 | Brier partida | % n < 8 F487 | % n < 8 partida |',
         '|---|---|---|---|---|---|---|']
    ficha = part['vals'][1:]
    for vn in part['vals']:
        b, p = base['res'][(vn, 'prudente')], part['res'][(vn, 'prudente')]
        L.append(f"| {vn} | {b['over']:.3f} | {p['over']:.3f} | {b['brier']:.4f} | {p['brier']:.4f} | "
                 f"{100 * b['small']:.0f} % | {100 * p['small']:.0f} % |")
    P = {vn: part['res'][(vn, 'prudente')] for vn in ficha}
    B = {vn: base['res'][(vn, 'prudente')] for vn in ficha}
    if any(P[vn]['small'] > 0.20 for vn in ficha):
        v = 'NO (vacía > 20 % de filas)'
    elif all(P[vn]['over'] <= 0.05 and P[vn]['brier'] <= 0.208 for vn in ficha):
        v = 'SIRVE'
    elif any(P[vn]['over'] < B[vn]['over'] or P[vn]['brier'] < B[vn]['brier'] for vn in ficha):
        v = 'MEJORA, NO BASTA'
    else:
        v = 'NO'
    L.append(f'\nVeredicto F537 (lote y tamaño, con prudencia): **{v}**.\n')
    return L


def aldea_tamanos_report(part, tam):
    """F547: prueba de vida (τ, z por validación, reparto por S) y veredicto dicho antes en la ficha."""
    fmt_t = lambda x: '—' if x is None else f'{x:.3f}'
    L = ['', '## F547 · prueba de vida y veredicto\n']
    for vn in tam['vals']:
        e = tam['res'][(vn, 'prudente')]
        taus = sorted(x for x in e['taus'] if x is not None)
        tt = (f'{fmt_t(taus[0])}–{fmt_t(taus[-1])} (mediana {fmt_t(taus[len(taus) // 2])})' if taus else '—')
        tt += f", sin τ {sum(x is None for x in e['taus'])}" if any(x is None for x in e['taus']) else ''
        zz = '/'.join(f'{z}×{c}' for z, c in sorted(collections.Counter(e['zs']).items()))
        tot = max(1, sum(e['Sdist'].values()))
        sd = ', '.join(f'S={k} {100 * e["Sdist"][k] / tot:.0f} %' for k in ('0', '1', '2', '≥3'))
        L.append(f'- {vn}: τ {tt}; z elegido {zz}; filas de prueba (celdas n ≥ 8) por S: {sd}.')
    L += ['', '| validación | exceso F537 | exceso tamaños | Brier F537 | Brier tamaños | % n < 8 F537 | % n < 8 tamaños |',
          '|---|---|---|---|---|---|---|']
    for vn in tam['vals']:
        b, p = part['res'][(vn, 'prudente')], tam['res'][(vn, 'prudente')]
        L.append(f"| {vn} | {b['over']:.3f} | {p['over']:.3f} | {b['brier']:.4f} | {p['brier']:.4f} | "
                 f"{100 * b['small']:.0f} % | {100 * p['small']:.0f} % |")
    L += ['', '### Observado − promesa por tramo (n ≥ 30), con la cota entre tamaños\n']
    for vn in tam['vals']:
        L.append(f'- {vn}: ' + ', '.join(f'[{c[0]:.1f}–{c[1]:.1f}) {c[4] - c[3]:+.2f} ({c[2]})'
                                         for c in tam['res'][(vn, 'prudente')]['cal']))
    ficha = tam['vals'][1:]
    P = {vn: tam['res'][(vn, 'prudente')] for vn in ficha}
    if any(P[vn]['over'] > 0.05 for vn in ficha):
        v = 'NO'
    elif all(P[vn]['brier'] <= 0.208 for vn in ficha):
        v = 'SIRVE'
    else:
        v = 'TÍMIDA'
    L.append(f'\nVeredicto F547 (lote y tamaño, con prudencia): **{v}**.\n')
    return L


def main():
    t0 = time.time()
    scen = {s['id']: s for s in json.load(open(SCEN, encoding='utf-8'))['scenarios']}
    only = None
    if '--carpetas-de' in sys.argv[1:]:  # F263, prueba de vida: solo las carpetas que había en ese commit
        import subprocess
        ref = sys.argv[sys.argv.index('--carpetas-de') + 1]
        ls = subprocess.run(['git', '-C', ROOT, 'ls-tree', '--name-only', ref, 'tools/torneo-data/'],
                            capture_output=True, text=True, check=True).stdout.split()
        only = {os.path.basename(x) for x in ls}
    raw = load_rows(only)
    ignored = collections.Counter()
    excl = collections.Counter()
    runs = []
    for row in raw:
        if row.get('control') or row.get('stuck') or row.get('retried'):
            ignored['control/stuck/retried'] += 1
            continue
        if row['blue']['start'] <= 0 or row['red']['start'] <= 0:  # F263
            ignored['bando vacío'] += 1
            continue
        sc = scen.get(row['scenario'])
        if sc is None:
            ignored['escenario desconocido'] += 1
            continue
        why_ex = excluded(sc)
        if why_ex:
            excl[why_ex] += 1
            continue
        k, ks = keys(row, sc)
        runs.append({'row': row, 'key': k, 'skey': ks, 'tags': sc.get('tags', []), 'terrain': sc.get('terrain', '?'),
                     'bc': blue_class(row, sc), 'rc': red_class(sc), 'seed': row['seed'],
                     'A0': row['blue']['start'], 'R0': row['red']['start'], 'cap': row.get('capSeconds', 180.0),
                     'A': row['blue']['survivors'], 'R': row['red']['survivors'], 'T': row['seconds'],
                     'W': row['winner'], 'lote': row.get('_lote', '?'),
                     # F537: fracción de escudos y si la fila trae algún kit:* (lotes antiguos no)
                     'shield': row.get('extra', {}).get('kit:shield', 0.0) / max(1, row['blue']['start']),
                     'haskit': any(k.startswith('kit:') for k in row.get('extra', {}))})
    classes = sorted({r['bc'] for r in runs}) + sorted({'r:' + r['rc'] for r in runs})
    laws = {c: 1.5 for c in classes}
    train = [r for r in runs if r['seed'] % 2 == 0]
    test = [r for r in runs if r['seed'] % 2 == 1]

    # leyes por clase: una pasada de descenso por coordenadas sobre las semillas pares
    def class_loss(c, lw):
        sub = [r for r in train if r['bc'] == c or 'r:' + r['rc'] == c]
        return sum(p[2] for p in fit_all(sub, lw).values())
    for c in classes:
        best = None
        for v in LAWS:
            lw = dict(laws)
            lw[c] = v
            s = class_loss(c, lw)
            if best is None or s < best[0]:
                best = (s, v)
        laws[c] = best[1]

    params = fit_all(train, laws)
    if '--aldea' in sys.argv[1:]:  # F487: solo imprime; no reescribe fuera_de_vista.md
        base = {}
        print('\n'.join(aldea_section(runs, train, test, params, laws, base)))
        if '--aldea-partida' in sys.argv[1:]:  # F537
            global ALDEA_PARTIDA
            ALDEA_PARTIDA = True
            part = {}
            print('\n'.join(aldea_section(runs, train, test, params, laws, part)))
            print('\n'.join(aldea_partida_report(base, part)))
            if '--aldea-tamanos' in sys.argv[1:]:  # F547
                global ALDEA_TAMANOS
                ALDEA_TAMANOS = True
                tam = {}
                print('\n'.join(aldea_section(runs, train, test, params, laws, tam)))
                print('\n'.join(aldea_tamanos_report(part, tam)))
        print(f"aldea total {time.time() - t0:.0f} s")
        return 0
    ev_in = evaluate(train, params, laws, lambda r: r['key'])
    ev_out = evaluate(test, params, laws, lambda r: r['key'])

    # deja fuera un tamaño: ajusta con rojos <= 32 y predice rojos >= 48 (misma clave sin número de rojos)
    small = [r for r in runs if r['R0'] <= 32]
    big = [r for r in runs if r['R0'] >= 48]
    shared = {r['skey'] for r in small} & {r['skey'] for r in big}
    sparams = {}
    for sk, rs in grouped([r for r in small if r['skey'] in shared], lambda r: r['skey']).items():
        sparams[sk] = fit(to_groups(rs), laws[rs[0]['bc']], laws['r:' + rs[0]['rc']])
    ev_size = evaluate([r for r in big if r['skey'] in shared], sparams, laws, lambda r: r['skey'])

    secs = time.time() - t0
    L = []
    L.append('# F83 · modelo sin entidades v0 (Lanchester por emparejamiento)\n')
    L.append(f'Generado por `tools/fuera_de_vista.py` en {secs:.0f} s. Filas leídas {len(raw)}; usadas {len(runs)} '
             f'en {len(grouped(runs, lambda r: r["key"]))} emparejamientos.\n')
    L.append('Modelo: dA/dt = −b·R·A^(2−p), dR/dt = −a·A·R^(2−q); p, q = ley del arma del que dispara (1 lineal, '
             '2 cuadrada), pasos de 1 s hasta un bando a 0 o `capSeconds` (empate). a, b por emparejamiento (rejilla '
             'log); clave = Rally/GV, kit azul (fracciones de `extra.kit:*`), tier, nº azul, enemigo (+arma), terreno, nº rojo.\n')
    L.append('Leyes ajustadas: ' + ', '.join(f'`{c}` = {v}' for c, v in laws.items()) + '\n')
    L.append('Excluidas (no campo abierto o jefes): ' + ', '.join(f'{k} {v}' for k, v in excl.most_common())
             + '; ignoradas: ' + ', '.join(f'{k} {v}' for k, v in ignored.items()) + '\n')
    L.append('## Totales\n')
    L.append('| validación | n | ganador acertado | error medio vivos azules (fracción del bando) | (de 8) | error medio segundos |')
    L.append('|---|---|---|---|---|---|')
    for name, ev in (('dentro de muestra (semillas pares)', ev_in), ('fuera de muestra (semillas impares)', ev_out),
                     ('deja fuera un tamaño (rojos ≤ 32 → ≥ 48)', ev_size)):
        n, acc, mae, met = summary(ev)
        L.append(f'| {name} | {n} | {100 * acc:.1f} % | {mae:.3f} | {8 * mae:.2f} | {met:.1f} |')
    # techo: un modelo determinista da un solo ganador por emparejamiento -> como mucho acierta la clase mayoritaria
    maj = sum(collections.Counter(r['W'] for r in rs).most_common(1)[0][1] for rs in grouped(train, lambda r: r['key']).values())
    L.append(f'\nTecho de acierto de ganador de cualquier modelo determinista por emparejamiento (clase mayoritaria, '
             f'semillas pares): {100 * maj / max(1, len(train)):.1f} %.\n')
    L.append('## Por emparejamiento (fuera de muestra)\n')
    L.append('| emparejamiento | n | ganador acertado | error vivos (fracción) | sesgo vivos | error s | sesgo s | a | b |')
    L.append('|---|---|---|---|---|---|---|---|---|')
    scored = []
    for k, es in sorted(ev_out.items(), key=lambda kv: fmt_key(kv[0])):
        n = len(es)
        acc = sum(e['ok'] for e in es) / n
        mae = sum(abs(e['eA']) for e in es) / n
        bias = sum(e['eA'] for e in es) / n
        met = sum(abs(e['eT']) for e in es) / n
        bt = sum(e['eT'] for e in es) / n
        a, b, _ = params[k]
        L.append(f'| {fmt_key(k)} | {n} | {100 * acc:.0f} % | {mae:.2f} | {bias:+.2f} | {met:.0f} | {bt:+.0f} | {a:.2g} | {b:.2g} |')
        scored.append(((1 - acc) + mae, k, acc, mae, [e['r'] for e in es]))
    L.append('')
    L.append('## Los 10 peor predichos (fuera de muestra: (1 − acierto) + error de vivos)\n')
    for s, k, acc, mae, rs in sorted(scored, key=lambda x: -x[0])[:10]:
        allrs = [r for r in runs if r['key'] == k]
        L.append(f'- {fmt_key(k)} — acierto {100 * acc:.0f} %, error {mae:.2f}: {why(allrs)}')
    L.append('')
    if ev_size:
        L.append('## Deja fuera un tamaño, por clave\n')
        L.append('| clave (sin nº rojo) | rojos predichos | n | ganador acertado | error vivos (fracción) |')
        L.append('|---|---|---|---|---|')
        for k, es in sorted(ev_size.items(), key=lambda kv: fmt_key(kv[0])):
            n = len(es)
            L.append(f"| {fmt_key(es[0]['r']['skey'])} | {es[0]['r']['R0']} | {n} | "
                     f"{100 * sum(e['ok'] for e in es) / n:.0f} % | {sum(abs(e['eA']) for e in es) / n:.2f} |")
    if any(o in sys.argv[1:] for o in ('--v1', '--v2', '--v3', '--v3c', '--v3d')):
        V, res = v1_section(train, test, params, laws, small, big, sparams, shared, ev_out, ev_size)
        L.extend(V)
        print('\n'.join(V))
        print(f"v1 total {time.time() - t0:.0f} s")
        if any(o in sys.argv[1:] for o in ('--v2', '--v3', '--v3c', '--v3d')):
            V2, res2 = v2_section(train, test, params, laws, small, big, sparams, shared, res)
            L.extend(V2)
            print('\n'.join(V2))
            print(f"v2 total {time.time() - t0:.0f} s")
            if '--v3' in sys.argv[1:]:
                V3 = v3_section(train, test, params, laws, small, big, sparams, shared, res2)
                L.extend(V3)
                print('\n'.join(V3))
                print(f"v3 total {time.time() - t0:.0f} s")
            if '--v3c' in sys.argv[1:]:
                V3C = v3c_section(train, test, params, laws, small, big, sparams, shared, res2)
                L.extend(V3C)
                print('\n'.join(V3C))
                print(f"v3c total {time.time() - t0:.0f} s")
            if '--v3d' in sys.argv[1:]:
                V3D = v3d_section(train, test, params, laws, small, big, sparams, shared, res2)
                L.extend(V3D)
                print('\n'.join(V3D))
                print(f"v3d total {time.time() - t0:.0f} s")
    out = os.path.join(DATA, 'fuera_de_vista.md')
    with open(out, 'w', encoding='utf-8') as fh:
        fh.write('\n'.join(L) + '\n')
    print('\n'.join(L[:16]))
    print(f'-> {out} ({secs:.0f} s)')


if __name__ == '__main__':
    sys.exit(main())
