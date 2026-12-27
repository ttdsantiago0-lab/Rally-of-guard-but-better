#!/usr/bin/env python3
"""Suite de regresión (PLAN_MAESTRO etapa 0): una fila por comportamiento confirmado del Manual de campo.

  python3 tools/regresion.py presets     escribe los presets reg-* en scenarios.json (no crea escenarios: reusa los
                                         de las rondas que confirmaron cada comportamiento)
  python3 tools/regresion.py ref [RE]    guarda en tools/regresion-ref.json el valor de referencia de cada fila,
                                         tomado del lote más nuevo que la tenga (o del más nuevo cuyo nombre case RE)
  python3 tools/regresion.py ref-faltan [RE]  igual que ref, pero solo guarda las filas que aún no tienen referencia
                                         (las demás no se tocan; F51)
  python3 tools/regresion.py ref-metrica M   rehace solo la métrica M (p. ej. vip) desde el lote de referencia que ya
                                         nombra cada fila (F146; no toca las demás)
  python3 tools/regresion.py check [RE] [PREFIJO]  (PREFIJO: lee copias '<PREFIJO><id>', p. ej. t76-spread-)
  compara el lote reg-* más nuevo (o el que case RE) con la referencia
  python3 tools/regresion.py selftest    F490: una caída real (21 % n=90 -> 0/30) sale roja; 0/8 no

En la CI: preset "regresion" = los cuatro reg-* en paralelo. Una fila cae si empeora más que el ruido
(2,5 errores estándar combinados; en proporciones vip/win, EE de proporciones con la tasa combinada, F490) y más que el margen de la métrica (10 puntos; 1 ola; 25 % más daño recibido).
F346: en las filas de olas, una corrida atascada (marca 'stuck' de la corrida; si no la trae, empate con todos los azules
vivos y <= 1 rojo) no entra en 'waves' (ni en la referencia, que se rehace desde su lote sin atascos): se cuenta aparte
como 'stuck' (a/n), margen absoluto 0,30 sobre la proporción del lote de referencia, y es roja solo si sube más que el
margen en este lote Y en el lote anterior de la misma fila (dos seguidos: la semilla sola no pone rojo).
"""
import json, math, os, re, subprocess, sys

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(HERE)
SCEN = os.path.join(REPO, 'src', 'main', 'resources', 'rallyguard_sim', 'scenarios.json')
REF = os.path.join(HERE, 'regresion-ref.json')
SEEDS = 8

# fila del manual -> (escenario, métricas que vigila)
SUITE = {
    'reg-cuerpo': [  # quemarropa, creepers, escudo arriba bajo fuego, tirar desde donde están, apartarse del creeper
        *[(f't5-final-{m}-{c}-base', ('win', 'alive'))
          for m in ('zombie', 'skeleton', 'creeper') for c in ('mele', 'escudo', 'arco', 'linea', 'cab')],
        ('t11-skeleton-cab-base', ('win', 'alive')), ('t11-creeper-cab-base', ('win', 'alive')),
    ],
    'reg-olas': [  # olas mezcladas con comida y todo el manual; moral que no asusta sin bajas
        ('t8-waves-mixta-linea-comida-base', ('waves', 'alive')),
        ('t8-waves-mixta-arco-comida-base', ('waves', 'alive')),
        ('t8-waves-mixta-escudo-comida-base', ('waves', 'alive')),
        ('t16-moral-linea-nueva', ('waves', 'alive')), ('t16-moral-r0-nueva', ('waves', 'alive')),
    ],
    'reg-escolta': [  # escolta v1 + pantalla, tortuga y carga, escudo contra lo que escupe
        ('t17-escolta-zombis-linea-defender', ('vip',)), ('t17-escolta-esqueletos-linea-defender', ('vip',)),
        ('t17-escolta-mezcla-linea-defender', ('vip',)), ('t17-escolta-esqueletos-escudo-defender', ('vip',)),
        ('t19-testudo-esqueletos-escudo-testudocarga', ('win', 'alive', 'taken')),
        ('t19-testudo-mezcla-escudo-testudocarga', ('win', 'alive', 'taken')),
        ('t20-amenaza-blaze-escudo-base-r6', ('taken',)), ('t20-amenaza-blaze-escudo-base-r10', ('taken',)),
    ],
    'reg-vanilla': [  # ronda 25: donde el manual se nota
        ('t25-vanilla-hordas-husk-base-r40', ('win', 'alive')),
        ('t25-vanilla-raros-wither_skeleton-base-r12', ('win', 'alive')),
        ('t25-vanilla-tiradores-drowned-base-r24', ('win', 'alive')),
        ('t25-vanilla-raros-vindicator-base-r6', ('win', 'alive')),
        ('t25-vanilla-hordas-spider-base-r24', ('win', 'alive')),
        ('t25-vanilla-tiradores-stray-base-r32', ('win', 'alive')),
        # F693: una fila por clave nueva del juego, sin etiqueta que la fuerce (base: lote t693-reg-claves)
        ('t693-avance', ('win', 'alive')),   # [groups] advanceCharge, act:stallCharge
        ('t693-lanza', ('win', 'alive')),    # [items] spearReach, act:spearReach
        ('t693-minas', ('win', 'alive')),    # [items] guardsPlaceMines + mineSparesOwner, minesPlaced / mineFriendSpared
        # F694: routTarget, t652-def con azul 20 (sonda 2/2; base: lote t694-reg-rout). mineSparesOwner sigue sin fila propia
        ('t694-rout', ('win', 'alive')),     # [combat] routTarget, act:routTarget
    ],
}
def _vip(e):
    """F146: 1 si el VIP llegó, 0 si murió (vipDied) o si la corrida trae datos del VIP pero no vipArrived (tiempo
    agotado); None solo si la corrida no tiene VIP. Antes se leía solo vipArrived y el VIP muerto se descartaba."""
    if e.get('vipArrived'):
        return 1.0
    return 0.0 if any(k.startswith('vip') for k in e) else None


def _stuck(r):
    """F346: corrida atascada (no hubo daño en simulation.stuckSeconds). Marca 'stuck' si la trae; si no, empate con
    todos los azules vivos y <= 1 rojo vivo."""
    if 'stuck' in r:
        return bool(r['stuck'])
    return r['winner'] == 'draw' and r['blue']['survivors'] >= r['blue']['start'] and r['red']['survivors'] <= 1


# métrica -> (extractor, mayor es mejor, margen absoluto o relativo)
METRICS = {
    'win': (lambda r: 1.0 if r['winner'] == 'blue' else 0.5 if r['winner'] == 'draw' else 0.0, True, 0.10),
    'alive': (lambda r: r['blue']['survivors'] / max(1, r['blue']['start']), True, 0.10),
    'waves': (lambda r: None if _stuck(r) else r.get('extra', {}).get('wavesCleared'), True, 1.0),  # F346
    'vip': (lambda r: _vip(r.get('extra', {})), True, 0.10),
    'taken': (lambda r: r['red']['damage'], False, 0.25),  # daño que nos hicieron; relativo
}


def git(*a):
    return subprocess.run(['git', '-C', REPO, *a], capture_output=True, text=True).stdout


def batches():
    git('fetch', '-q', 'origin', 'sim-results:refs/remotes/origin/sim-results')
    return sorted(b for b in git('ls-tree', '--name-only', 'origin/sim-results').split() if b[:8].isdigit())


def rows(batch):
    out = []
    for line in git('show', f'origin/sim-results:{batch}/runs.jsonl').splitlines():
        try:
            r = json.loads(line)
        except ValueError:
            continue
        if not r.get('control'):
            out.append(r)
    return out


def stats(rs, metric):
    v = [x for x in (METRICS[metric][0](r) for r in rs) if x is not None]
    if not v:
        return None
    m = sum(v) / len(v)
    se = math.sqrt(sum((x - m) ** 2 for x in v) / (len(v) - 1) / len(v)) if len(v) > 1 else 0.0
    return {'mean': round(m, 4), 'se': round(se, 4), 'n': len(v)}


def collect(pattern=None, prefix=''):
    """Para cada escenario de la suite, las corridas del lote más nuevo que lo tiene. prefix: lee las copias
    '<prefix><id>' (p. ej. F37: t76-spread-<id> = la suite con fire:spread) y las devuelve con el id de la suite."""
    want = {prefix + sid for group in SUITE.values() for sid, _ in group}
    found = {}
    for b in reversed(batches()):
        if pattern and not re.search(pattern, b):
            continue
        if want <= set(found):
            break
        rs = rows(b)
        for sid in {r['scenario'] for r in rs} & want - set(found):
            found[sid] = (b, [r for r in rs if r['scenario'] == sid])
    return {k[len(prefix):]: v for k, v in found.items()}


def cmd_presets():
    d = json.load(open(SCEN, encoding='utf-8'))
    known = {s['id'] for s in d['scenarios']}
    for name, group in SUITE.items():
        ids = [sid for sid, _ in group]
        missing = [i for i in ids if i not in known]
        if missing:
            sys.exit(f'{name}: faltan escenarios {missing}')
        d['presets'][name] = {'scenarios': ids, 'seeds': SEEDS, 'minutes': 12}
    with open(SCEN, 'w', encoding='utf-8', newline='\n') as f:
        f.write(json.dumps(d, ensure_ascii=False, indent=1) + '\n')  # mismo formato que tools/torneo.py
    print('presets:', ','.join(SUITE))


def cmd_ref(pattern=None):
    found = collect(pattern)
    ref = {}
    for group in SUITE.values():
        for sid, metrics in group:
            if sid not in found:
                print('sin datos:', sid)
                continue
            b, rs = found[sid]
            ref[sid] = {'batch': b, **{m: stats(rs, m) for m in metrics}}
    with open(REF, 'w', encoding='utf-8', newline='\n') as f:
        json.dump(ref, f, ensure_ascii=False, indent=1)
        f.write('\n')
    print(f'referencia: {len(ref)} filas -> {os.path.relpath(REF, REPO)}')


def cmd_ref_missing(pattern=None):
    """F51: guarda referencia solo para las filas de la suite que no la tienen; no toca las demás."""
    ref = json.load(open(REF, encoding='utf-8'))
    found = collect(pattern)
    added = []
    for group in SUITE.values():
        for sid, metrics in group:
            if sid in ref:
                continue
            if sid not in found:
                print('sin datos:', sid)
                continue
            b, rs = found[sid]
            ref[sid] = {'batch': b, **{m: stats(rs, m) for m in metrics}}
            added.append(sid)
    with open(REF, 'w', encoding='utf-8', newline='\n') as f:
        json.dump(ref, f, ensure_ascii=False, indent=1)
        f.write('\n')
    print(f'referencia nueva para {len(added)} filas: {", ".join(added) or "-"}')


def cmd_ref_metric(metric):
    """F146: rehace solo la métrica METRIC de las filas que la vigilan, desde el MISMO lote que ya nombra
    regresion-ref.json para cada fila (sin corridas nuevas); las demás filas y métricas no se tocan."""
    ref = json.load(open(REF, encoding='utf-8'))
    for group in SUITE.values():
        for sid, metrics in group:
            if metric not in metrics or sid not in ref:
                continue
            b = ref[sid]['batch']
            rs = [r for bb in ref[sid].get('batches', [b]) for r in rows(bb) if r['scenario'] == sid]  # F490
            old, ref[sid][metric] = ref[sid].get(metric), stats(rs, metric)
            print(f'{sid} ({b}): {old} -> {ref[sid][metric]}')
    with open(REF, 'w', encoding='utf-8', newline='\n') as f:
        json.dump(ref, f, ensure_ascii=False, indent=1)
        f.write('\n')


STUCK_TOL = 0.30  # F346: margen absoluto de la proporción de corridas atascadas


def _batch_rows(batch, sid):
    rs = [r for r in rows(batch) if r['scenario'] == sid] if batch else []
    return rs or None


def _previous(sid, batch, prefix=''):
    """F346: corridas de la fila en el lote anterior (el más nuevo antes de 'batch' que la tiene)."""
    for b in reversed([x for x in batches() if x < batch]):
        rs = _batch_rows(b, prefix + sid)
        if rs:
            return b, rs
    return None, None


def _stuck_frac(rs):
    return sum(_stuck(r) for r in rs) / len(rs) if rs else 0.0


PROPORTIONS = ('vip', 'win')  # F490: métricas 0/1 (win vale 0 / 0,5 / 1: p combinada como cota conservadora)


def _noise(m, a, b):
    """F490: 2,5 EE combinados. En proporciones, EE de proporciones con la tasa combinada de los dos lotes: un lote
    0/8 ya no da EE 0 (antes la fila salía roja por azar con tasas reales del 20-25 %)."""
    if m in PROPORTIONS:
        p = (a['mean'] * a['n'] + b['mean'] * b['n']) / (a['n'] + b['n'])
        return 2.5 * math.sqrt(max(0.0, p * (1 - p)) * (1 / a['n'] + 1 / b['n']))
    return 2.5 * math.hypot(a['se'], b['se'])


def _red(m, a, b):
    _, higher, tol = METRICS[m]
    delta = b['mean'] - a['mean']
    worse = -delta if higher else delta
    return worse > max(_noise(m, a, b), tol * a['mean'] if m == 'taken' else tol)


def cmd_selftest():
    """F490 (b): referencia 21 % n = 90 contra un lote 0/30 debe salir roja; contra 0/8, verde."""
    ref = {'mean': 0.2111, 'se': 0.0432, 'n': 90}
    r30 = _red('vip', ref, {'mean': 0.0, 'se': 0.0, 'n': 30})
    r8 = _red('vip', ref, {'mean': 0.0, 'se': 0.0, 'n': 8})
    print(f'0/30 contra 21 % n=90: {"roja" if r30 else "verde"} (debe ser roja); '
          f'0/8: {"roja" if r8 else "verde"} (debe ser verde)')
    return 0 if r30 and not r8 else 1


def cmd_check(pattern=r'-reg-', prefix=''):
    ref = json.load(open(REF, encoding='utf-8'))
    found = collect(pattern, prefix)
    stuck_notes = []
    bad = 0
    print('| Fila | Métrica | Referencia | Ahora | |')
    print('|---|---|---|---|---|')
    for group in SUITE.values():
        for sid, metrics in group:
            if sid not in found or sid not in ref:
                print(f'| {sid} | — | — | sin datos | ? |')
                continue
            rs = found[sid][1]
            ref_rs = _batch_rows(ref[sid].get('batch'), sid) if 'waves' in metrics else None
            for m in metrics:
                a, b = ref[sid].get(m), stats(rs, m)
                if m == 'waves' and ref_rs:  # F346: la referencia también sin atascos
                    a = stats(ref_rs, m) or a
                if not a or not b:
                    continue
                _, higher, tol = METRICS[m]
                noise = _noise(m, a, b)
                delta = b['mean'] - a['mean']
                margin = tol * a['mean'] if m == 'taken' else tol
                worse = -delta if higher else delta
                flag = '✗' if worse > max(noise, margin) else '✓'
                bad += flag == '✗'
                fmt = (lambda x: f'{x:.0f}') if m == 'taken' else (lambda x: f'{x:.1f}') if m == 'waves' \
                    else (lambda x: f'{x:.0%}')
                print(f"| {sid} | {m} | {fmt(a['mean'])} (n={a['n']}) | {fmt(b['mean'])} (n={b['n']}) | {flag} |")
            if 'waves' in metrics:  # F346: atascos aparte
                k = sum(_stuck(r) for r in rs)
                rf = _stuck_frac(ref_rs) if ref_rs else 0.0
                up = _stuck_frac(rs) - rf > STUCK_TOL
                pb, prs = _previous(sid, found[sid][0], prefix) if up else (None, None)
                prev_up = bool(prs) and _stuck_frac(prs) - rf > STUCK_TOL
                flag = '✗' if up and prev_up else '✓'
                bad += flag == '✗'
                ref_txt = f'{sum(_stuck(r) for r in ref_rs)}/{len(ref_rs)}' if ref_rs else '—'
                print(f'| {sid} | stuck | {ref_txt} | {k}/{len(rs)} | {flag} |')
                if up:
                    stuck_notes.append(f'{sid}: stuck {k}/{len(rs)} sube más de {STUCK_TOL:.0%} sobre la referencia; '
                                       f'lote anterior {pb or "—"}: '
                                       + (f'{sum(_stuck(r) for r in prs)}/{len(prs)}' if prs else 'sin datos')
                                       + (' -> dos seguidos, roja' if prev_up else ' -> solo este lote, no es roja'))
    for n in stuck_notes:
        print('\n' + n)
    print(f'\n{bad} filas empeoran más que el ruido.' if bad else '\nNinguna fila empeora más que el ruido.')
    return bad


if __name__ == '__main__':
    cmd = sys.argv[1] if len(sys.argv) > 1 else 'check'
    arg = sys.argv[2] if len(sys.argv) > 2 else None
    if cmd == 'presets':
        cmd_presets()
    elif cmd == 'ref':
        cmd_ref(arg)
    elif cmd == 'ref-faltan':
        cmd_ref_missing(arg)
    elif cmd == 'ref-metrica':
        cmd_ref_metric(arg)
    elif cmd == 'selftest':
        sys.exit(cmd_selftest())
    elif cmd == 'check':
        sys.exit(1 if cmd_check(arg or r'-reg-', sys.argv[3] if len(sys.argv) > 3 else '') else 0)
    else:
        sys.exit(__doc__)
