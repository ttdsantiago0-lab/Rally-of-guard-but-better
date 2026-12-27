#!/usr/bin/env python3
"""Torneo de doctrinas (docs/TORNEO_DOCTRINAS.md): genera escenarios en el JSON de la simulación y analiza resultados.

  python3 tools/torneo.py gen-cal   <ronda>            # calibración: respuesta base a varios números de rojos
  python3 tools/torneo.py gen-rank  <ronda> <cal.json> # descarte: todas las respuestas al número calibrado
  python3 tools/torneo.py analyze   <runs.jsonl...>    # tabla por (amenaza, composición, respuesta)
  python3 tools/torneo.py gen-duel   <ronda>           # duelos: 1 guardia (espada / pesado sin escudo / escudo) contra k mobs
  python3 tools/torneo.py gen-volea  <ronda> <cal.json> # tiradores: base / quietos / volea, a 30 y a 70 bloques
  python3 tools/torneo.py gen-creeper <ronda>          # creepers: ignorarlos (Guard Villagers) o atacarlos (gv:creepers)
  python3 tools/torneo.py duel     <runs.jsonl...>     # tabla de duelos
  python3 tools/torneo.py groups   <runs.jsonl...>     # tabla genérica por escenario (sin el -r/-d final) con lo que HICIERON

Las ids siguen el patrón  t<ronda>-<fase>-<amenaza>-<comp>-<respuesta>[-r<N>]  para poder agruparlas.
"""
import json, sys, os, math, collections, copy

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SCN = os.path.join(ROOT, 'src/main/resources/rallyguard_sim/scenarios.json')

THREATS = {  # amenaza -> números de rojos a probar en calibración (8 guardias azules)
    # 1ª pasada (6-18 / 4-13 / 3-12): los mobs nativos son mucho más débiles que los "igualados" de antes - 8 arqueros
    # ganaban el 100 % incluso contra 18 zombis o 13 esqueletos. 2ª pasada más arriba; calibrate() junta ambas.
    'zombie': [22, 30, 40],
    'skeleton': [18, 24, 32],
    'creeper': [16, 22, 30],
}
# Ronda 3 = la ronda 1 rehecha (2026-11-04): hasta el commit de este cambio Guard Villagers pisaba el kit de cada
# guardia de la simulación en su primer tick (espada o ballesta, armadura al azar, escudo ~47 %), así que las
# composiciones de t1 eran mezclas al azar. Con los kits de verdad la capacidad cambia: abanico más ancho.
CAL_COUNTS = {3: {'zombie': [8, 16, 24, 32, 40], 'skeleton': [6, 12, 18, 24, 32]},
              # Ronda 7 (2026-11-05): el techo con el manual de campo puesto en el juego (sin comida, como la ronda 3)
              7: {'zombie': [16, 24, 32, 48, 64], 'skeleton': [24, 36, 48, 64, 80]}}
COMPS = {  # nombre corto -> rol del bando azul
    'mele': 'melee',
    'escudo': 'shield',
    'arco': 'archer',
    'linea': 'mix:shield=4,archer=4',
    'cab': 'mix:melee@m=4,archer@m=4',
    'scutum': 'scutum',                  # 2026-11-06: el escudo romano (mismo hierro que 'escudo')
    'lineascutum': 'mix:scutum=4,archer=4',
}
RANGED = {'arco', 'linea', 'cab'}
RESPONSES = {  # nombre -> (tags extra, cambios al bando azul)
    'base': ([], {}),
    'mantener': (['instruction:MANTENER_LINEA'], {}),
    'hostigar': (['instruction:HOSTIGAR'], {}),
    'avanzar': (['instruction:AVANZAR'], {}),
    'flanquear': (['instruction:FLANQUEAR'], {}),
    'circulo': ([], {'formation': 'CIRCLE'}),
    'prudente': (['force', 'unit:8', 'nodrive', 'doctrine:AVOID_CASUALTIES'], {}),
    'hostil': (['force', 'unit:8', 'nodrive', 'doctrine:HARASS'], {}),
    'lineafija': (['force', 'unit:8', 'nodrive', 'op:HOLD_LINE'], {}),
    'volea': ([], {'fireMode': 'VOLLEY'}),        # solo composiciones con rango
    'quietos': ([], {'fireMode': 'STILL'}),       # solo composiciones con rango
    # ronda 3 (2026-11-04): comportamientos medidos, aún sin nombre de doctrina
    'quemarropa': (['clearance:1'], {}),          # tirar aunque haya un amigo a < 5 bloques del blanco (las flechas
                                                  # propias ya atraviesan a los nuestros); solo con rango
    'escudoarriba': (['gv:shieldAlways'], {}),    # escudo arriba siempre que haya blanco; solo con escudos
    # ronda 4 (comer y rotar, David 2026-11-04): con comida. En la mano izquierda la usa Guard Villagers (se aleja
    # del atacante, come y se cura); en la mochila la come Rally en el sitio por debajo del 40 % de vida.
    'comidamano': (['food:offhand'], {}),
    'comidamochila': (['food:pack', 'off:leftHand'], {}),  # off:leftHand: since the field manual Rally moves pack food
                                                           # to a free left hand, which would turn this into comidamano
    # Manual de campo en el juego (2026-11-04): 'base' ya trae las 4 reglas; 'antes' = las 4 apagadas (cómo era).
    'antes': (['off:clearance', 'off:creepers', 'off:shieldUp', 'off:leftHand', 'off:hold', 'off:dodge', 'off:calmEat'], {}),
    'sinesquiva': (['off:dodge'], {}),
    # Sonda de techo (2026-11-08, docs/SONDA_DE_TECHO.md): el guardia con trampa, una trampa cada vez y todas juntas
    'orapunta': (['oracle:aim'], {}), 'oracadencia': (['oracle:cadence'], {}), 'orablanco': (['oracle:target'], {}),
    'orakite': (['oracle:kite'], {}), 'oratodo': (['oracle:all'], {}),
    # Ronda 27 (2026-11-08): apartarse del cuerpo a cuerpo como regla real del manual (la base ya la trae)
    'sinkite': (['off:kite'], {}), 'kitecadencia': (['oracle:cadence'], {}),
    'sinender': (['off:enderman'], {}),  # ronda 27: sin pelear contra endermen enojados (como hace Guard Villagers)  # el manual de hoy sin apartarse de los creepers (para medir solo la esquiva)
}
ONLY = {'volea': RANGED, 'quietos': RANGED, 'quemarropa': RANGED, 'escudoarriba': {'escudo', 'linea'},
        'comidamano': {'mele', 'arco', 'linea', 'cab'}}  # escudos: la mano izquierda está ocupada
BLUE_N = 8


def scenario(sid, threat, comp, resp, reds):
    tags, blue_extra = RESPONSES[resp]
    blue = {'kind': 'guard', 'count': BLUE_N, 'role': COMPS[comp], 'rank': 1}
    blue.update(blue_extra)
    return {'id': sid, 'terrain': 'flat', 'distance': 30, 'position': 'front', 'minutes': 2,
            'tags': ['torneo', 'threat:' + threat, 'comp:' + comp, 'resp:' + resp] + tags,
            'note': f'Torneo: {threat} vs {comp} ({COMPS[comp]}), respuesta {resp}, {reds} rojos',
            # red never inherits blue's knobs (the sim copies unset red fields from blue): before this fix the
            # "circulo" response also made the ZOMBIES spawn in a circle, so its result was confounded.
            'blue': blue, 'red': {'kind': threat, 'count': reds, 'role': 'native', 'rank': 0, 'formation': 'LINE',
                                  'fireMode': 'NORMAL', 'mounted': False}}


# Ronda 2 (2026-11-04, David): primero se MIDE qué comportamiento funciona (duelos, conteos de lo que hicieron:
# disparos por arco, disparos no hechos y por qué, golpes parados con el escudo...) y luego se le pone nombre.
DUEL_ROLES = {'espada': 'melee', 'pesado': 'heavy', 'escudo': 'shield',  # pesado = el hierro del escudo, sin escudo
              'escudoarriba': 'shield'}  # escudo arriba todo el tiempo que haya blanco (GuardRaiseShield de GV)
DUEL_REDS = {'zombie': [1, 2, 3, 4], 'skeleton': [1, 2, 3], 'creeper': [1, 2]}


def red_side(threat, reds):
    return {'kind': threat, 'count': reds, 'role': 'native', 'rank': 0, 'formation': 'LINE', 'fireMode': 'NORMAL',
            'mounted': False}


def gen_duel(rnd, seeds=30, only=None):
    d = load(); new = []; presets = {}
    for t, counts in DUEL_REDS.items():
        ids = []
        for name, role in DUEL_ROLES.items():
            if only and name not in only:
                continue
            for k in counts:
                sid = f't{rnd}-duel-{t}-{name}-r{k}'
                tags = ['torneo', 'duel', 'threat:' + t, 'comp:' + name] + (['gv:creepers'] if t == 'creeper' else []) \
                    + (['gv:shieldAlways'] if name == 'escudoarriba' else [])
                new.append({'id': sid, 'terrain': 'flat', 'distance': 10, 'position': 'front', 'minutes': 2, 'tags': tags,
                            'note': f'Duelo: 1 guardia {name} ({role}) contra {k} {t}',
                            'blue': {'kind': 'guard', 'count': 1, 'role': role, 'rank': 1}, 'red': red_side(t, k)})
                ids.append(sid)
        presets[f't{rnd}-duel-{t}'] = {'scenarios': ids, 'seeds': seeds, 'minutes': 2}
    if only:  # a later addition (e.g. escudoarriba): one preset, the earlier duels stay as they were
        ids = [x for v in presets.values() for x in v['scenarios']]
        presets = {f't{rnd}-duel-{"-".join(only)}': {'scenarios': ids, 'seeds': seeds, 'minutes': 2}}
        d['scenarios'] = [x for x in d['scenarios'] if x['id'] not in ids] + new
        d['presets'].update(presets); save(d)
        print('presets:', ','.join(presets))
        return
    # zombie es el más largo: va solo; esqueleto y creeper juntos
    presets[f't{rnd}-duel-sc'] = {'scenarios': presets.pop(f't{rnd}-duel-skeleton')['scenarios']
                                  + presets.pop(f't{rnd}-duel-creeper')['scenarios'], 'seeds': seeds, 'minutes': 2}
    replace_round(d, f't{rnd}-duel-', new, presets); save(d)
    print('presets:', ','.join(presets))


def gen_volea(rnd, cal_path, seeds=20, dists=(70,)):
    """Ranged comps, base / still / volley at 70 blocks, where only a volley reaches (the descarte already has them at 30)."""
    cal = json.load(open(cal_path))
    d = load(); new = []; presets = {}
    for dist in dists:
        ids = []
        for t in ('zombie', 'skeleton'):
            for c in ('arco', 'linea'):
                n = cal[f'{t}|{c}']['reds']
                for resp in ('base', 'quietos', 'volea'):
                    sid = f't{rnd}-volea-{t}-{c}@{dist}-{resp}'
                    sc = scenario(sid, t, c, resp, n)
                    sc['distance'] = dist
                    new.append(sc); ids.append(sid)
        presets[f't{rnd}-volea-{dist}'] = {'scenarios': ids, 'seeds': seeds, 'minutes': 2}
    replace_round(d, f't{rnd}-volea-', new, presets); save(d)
    print('presets:', ','.join(presets))


def gen_creeper(rnd, seeds=10):
    """Every comp, creepers ignored (GV's default list) or attacked (gv:creepers), at three counts: curve + duel."""
    d = load(); new = []; ids = []
    for c in COMPS:
        for mode in ('ignorar', 'atacar'):
            for n in (12, 24, 40):
                sid = f't{rnd}-creeper-{c}-{mode}-r{n}'
                sc = scenario(sid, 'creeper', c, 'base', n)
                sc['tags'] = [x for x in sc['tags'] if not x.startswith('resp:')] + ['resp:' + mode]
                if mode == 'atacar':
                    sc['tags'].append('gv:creepers')
                new.append(sc); ids.append(sid)
    replace_round(d, f't{rnd}-creeper-', new, {f't{rnd}-creeper': {'scenarios': ids, 'seeds': seeds, 'minutes': 2}})
    save(d)
    print('presets:', f't{rnd}-creeper')


def _mean(v):
    return sum(v) / len(v) if v else float('nan')


def _se(v):
    if len(v) < 2:
        return float('nan')
    m = _mean(v)
    return math.sqrt(sum((x - m) ** 2 for x in v) / (len(v) - 1) / len(v))


def acts(rs):
    """Mean per run of every 'act:' counter (what the guards did)."""
    keys = sorted({k for r in rs for k in r.get('extra', {}) if k.startswith('act:')})
    return {k[4:]: _mean([r['extra'].get(k, 0.0) for r in rs]) for k in keys}


def duel(paths):
    by = collections.defaultdict(list)
    for r in read_runs(paths):
        p = r['scenario'].split('-')
        if len(p) == 5 and p[1] == 'duel':
            by[(p[2], p[3], int(p[4][1:]))].append(r)
    out = ['| Amenaza | Guardia | Rojos | n | Victoria | Vida que le queda | Segundos | Golpes parados | Daño parado | Golpes con escudo bajo |',
           '|---|---|---|---|---|---|---|---|---|---|']
    for (t, g, k), rs in sorted(by.items(), key=lambda x: (x[0][0], x[0][2], list(DUEL_ROLES).index(x[0][1]))):
        w = [win(r) for r in rs]
        hp = [r['blue']['healthLeft'] for r in rs]
        a = acts(rs)
        out.append(f"| {t} | {g} | {k} | {len(rs)} | {_mean(w):.0%} ± {_se(w):.0%} | {_mean(hp):.1f} | "
                   f"{_mean([r['seconds'] for r in rs]):.0f} | {a.get('shieldBlocks', 0):.1f} | {a.get('shieldBlockedDmg', 0):.0f} | "
                   f"{a.get('hitShieldDown', 0):.1f} |")
    return '\n'.join(out)


def groups(paths):
    """Generic table: one row per scenario family (the id without its trailing -r<N>), outcome + behaviour."""
    by = collections.defaultdict(list)
    for r in read_runs(paths):
        by[r['scenario']].append(r)
    out = []
    for sid, rs in sorted(by.items()):
        w = [win(r) for r in rs]
        sh = _mean([r['blue']['shots'] for r in rs]); hi = _mean([r['blue']['hits'] for r in rs])
        a = acts(rs)
        top = ', '.join(f'{k}={v:.1f}' for k, v in sorted(a.items(), key=lambda x: -x[1])[:6])
        out.append(f"{sid:42} n={len(rs):3} win={_mean(w):.0%}±{_se(w):.0%} surv={_mean([r['blue']['survivors'] / max(1, r['blue']['start']) for r in rs]):.0%} "
                   f"redSurv={_mean([r['red']['survivors'] for r in rs]):.1f} shots={sh:.0f} hit%={hi / sh if sh else 0:.0%} | {top}")
    return '\n'.join(out)


# Ronda 6 (2026-11-05, David): oleadas. "Un grupo bien organizado debería sobrevivir varias oleadas; el límite es la
# comida o demasiados a la vez." Cada escenario: hasta WAVES olas, pausa de 20 s entre olas (comer, reagruparse).
WAVES = 10
WAVE_SETS = {'zombie': ('zombie', 12, None),                              # 12 zombis por ola
             'mixta': ('zombie', 10, 'zombie,skeleton,creeper')}          # 10 por ola, alternando el tipo


def gen_waves(rnd, seeds=10, comps=('linea', 'escudo', 'arco')):
    d = load(); new = []; presets = {}
    for wk, (kind, count, kinds) in WAVE_SETS.items():
        for c in comps:
            ids = []
            for food in ('sincomida', 'comida'):
                for resp in ('base', 'antes'):
                    sid = f't{rnd}-waves-{wk}-{c}-{food}-{resp}'
                    sc = scenario(sid, kind, c, resp, count)
                    sc['tags'] += [f'waves:{WAVES}', 'wavePause:20', 'waves'] + ([f'waveKinds:{kinds}'] if kinds else []) \
                        + (['food:pack'] if food == 'comida' else [])
                    sc['minutes'] = 12
                    sc['note'] = f'Oleadas: hasta {WAVES} olas de {count} ({kinds or kind}), {c}, {food}, {resp}'
                    new.append(sc); ids.append(sid)
            presets[f't{rnd}-waves-{wk}-{c}'] = {'scenarios': ids, 'seeds': seeds, 'minutes': 12}
    replace_round(d, f't{rnd}-waves-', new, presets); save(d)
    print('presets:', ','.join(presets))


# Escolta (2026-11-06, docs/ESCOLTA_Y_TESTUDO.md): un aldeano sin IA cruza la arena de oeste a este por delante de los
# rojos, que van a por él. 'defender' = DEFEND con la escolta v1 (order/Escort); 'antes' = el DEFEND de la fase 3H
# (off:escort); 'atacar' = sin escolta, la orden de ataque de siempre mientras el aldeano camina; 'sinpantalla' = la
# escolta v1 sin la pantalla de escudos contra tiradores (off:screen).
ESCORT_SETS = {'zombis': ('zombie', 16, ''), 'esqueletos': ('skeleton', 10, ''),
               'mezcla': ('zombie', 12, 'zombie,skeleton,creeper')}
ESCORT_RESP = {'defender': ['escort:defend'], 'sinpantalla': ['escort:defend', 'off:screen'],
               'antes': ['escort:defend', 'off:escort'], 'atacar': ['escort:attack']}


def gen_escort(rnd, seeds=30, comps=('linea', 'escudo', 'arco')):
    d = load(); new = []; presets = {}
    for wk, (kind, count, kinds) in ESCORT_SETS.items():
        ids = []
        for c in comps:
            for resp, tags in ESCORT_RESP.items():
                sid = f't{rnd}-escolta-{wk}-{c}-{resp}'
                sc = scenario(sid, kind, c, 'base', count)
                sc['tags'] += tags + ['waves:3', 'wavePause:3', 'food:pack'] + ([f'waveKinds:{kinds}'] if kinds else [])
                sc['minutes'] = 4
                sc['note'] = f'Escolta: aldeano que cruza la arena, 3 olas de {count} ({kinds or kind}), {c}, {resp}'
                new.append(sc); ids.append(sid)
        presets[f't{rnd}-escolta-{wk}'] = {'scenarios': ids, 'seeds': seeds, 'minutes': 4}
    replace_round(d, f't{rnd}-escolta-', new, presets); save(d)
    print('presets:', ','.join(presets))


def escort_table(paths):
    """Per escort scenario: how often the villager arrived, its health at the end, who hurt it, guards standing."""
    by = collections.defaultdict(list)
    for r in read_runs(paths):
        if '-escolta-' in r['scenario']:
            by[r['scenario']].append(r)
    out = ['| Amenaza | Comp. | Respuesta | n | Llega vivo | Vida del aldeano al final | Daño de rojos | Daño propio | Guardias en pie | Olas superadas |',
           '|---|---|---|---|---|---|---|---|---|---|']
    for sid, rs in sorted(by.items()):
        p = sid.split('-')
        arrived = [r['extra'].get('vipArrived', 0) for r in rs]
        out.append(f"| {p[2]} | {p[3]} | {p[4]} | {len(rs)} | {_mean(arrived):.0%} ± {_se(arrived):.0%} | "
                   f"{_mean([r['extra'].get('vipHpEnd', 0) for r in rs]):.1f} | {_mean([r['extra'].get('vipDmgRed', 0) for r in rs]):.1f} | "
                   f"{_mean([r['extra'].get('vipDmgBlue', 0) for r in rs]):.1f} | {_mean([r['blue']['survivors'] for r in rs]):.1f} | "
                   f"{_mean([r['extra'].get('wavesCleared', 0) for r in rs]):.1f} |")
    return '\n'.join(out)


# Testudo (2026-11-06, docs/ESCOLTA_Y_TESTUDO.md §4): avanzar en formación contra tiradores. 'base' = el ataque libre
# de siempre; 'marchalinea' = muster en línea y avanzar (AdvanceOrder) hasta el contacto; 'testudo' = lo mismo en
# tortuga (escudos arriba, sin romper filas); 'romano' = tortuga cuyos escudos paran proyectiles por todos lados
# (testudo:anyShield: lo que valdría el escudo romano).
TESTUDO_SETS = {'esqueletos': ('skeleton', 40, '', 1), 'mezcla': ('zombie', 20, 'zombie,skeleton,creeper', 3)}
TESTUDO_RESP = {'base': [], 'marchalinea': ['march:LINE'], 'testudo': ['march:TESTUDO'],
                'romano': ['march:TESTUDO', 'testudo:anyShield']}
# Ronda 19: el escudo romano de verdad (rol 'scutum') y la carga: avanzar en tortuga y romper filas a 6 bloques.
TESTUDO_RESP19 = {'base': [], 'marchalinea': ['march:LINE', 'marchCharge:6'], 'testudo': ['march:TESTUDO'],
                  'testudocarga': ['march:TESTUDO', 'marchCharge:6']}


def gen_testudo(rnd, seeds=30, comps=('escudo', 'linea'), responses=None):
    responses = responses or (TESTUDO_RESP19 if int(rnd) >= 19 else TESTUDO_RESP)
    if int(rnd) >= 19: comps = ('escudo', 'scutum', 'linea', 'lineascutum')
    d = load(); new = []; presets = {}
    for wk, (kind, count, kinds, waves) in TESTUDO_SETS.items():
        ids = []
        for c in comps:
            for resp, tags in responses.items():
                sid = f't{rnd}-testudo-{wk}-{c}-{resp}'
                sc = scenario(sid, kind, c, 'base', count)
                sc['distance'] = 44
                sc['tags'] += tags + (['waves:%d' % waves, 'wavePause:10', 'food:pack'] if waves > 1 else []) \
                    + ([f'waveKinds:{kinds}'] if kinds else [])
                sc['minutes'] = 6 if waves > 1 else 3
                sc['note'] = f'Testudo: {count} {kinds or kind} x{waves}, {c}, {resp}'
                new.append(sc); ids.append(sid)
        presets[f't{rnd}-testudo-{wk}'] = {'scenarios': ids, 'seeds': seeds, 'minutes': 6}
    replace_round(d, f't{rnd}-testudo-', new, presets); save(d)
    print('presets:', ','.join(presets))


def testudo_table(paths):
    by = collections.defaultdict(list)
    for r in read_runs(paths):
        if '-testudo-' in r['scenario'] and not r['control']:
            by[r['scenario']].append(r)
    out = ['| Amenaza | Comp. | Respuesta | n | Victoria azul | Supervivientes | Vida que queda | Olas | Paradas por el techo/flancos | Golpes con el escudo arriba que entraron |',
           '|---|---|---|---|---|---|---|---|---|---|']
    for sid, rs in sorted(by.items()):
        p = sid.split('-')
        w = [win(r) for r in rs]
        sv = [r['blue']['survivors'] / max(1, r['blue']['start']) for r in rs]
        out.append(f"| {p[2]} | {p[3]} | {p[4]} | {len(rs)} | {_mean(w):.0%} ± {_se(w):.0%} | {_mean(sv):.0%} ± {_se(sv):.0%} | "
                   f"{_mean([r['blue']['healthLeft'] for r in rs]):.0f} | {_mean([r['extra'].get('wavesCleared', 0) for r in rs]):.1f} | "
                   f"{_mean([r['extra'].get('act:testudoCover', 0) for r in rs]):.0f} | {_mean([r['extra'].get('act:hitThroughRaisedShield', 0) for r in rs]):.0f} |")
    return '\n'.join(out)


# Ronda 20 (2026-11-06): escudo arriba contra lo que escupe o lanza sin ser "tirador" (#rallyguard:shield_threats,
# veteranía >= 1): blazes. 'base' = la regla nueva; 'sinamenazas' = sin ella (off:threats, como antes).
def gen_threats(rnd, seeds=30, comps=('escudo', 'scutum', 'linea'), counts=(6, 10)):
    d = load(); new = []; presets = {}
    ids = []
    for n in counts:
        for c in comps:
            for resp, tags in {'base': [], 'sinamenazas': ['off:threats']}.items():
                sid = f't{rnd}-amenaza-blaze-{c}-{resp}-r{n}'
                sc = scenario(sid, 'blaze', c, 'base', n)
                sc['tags'] += tags
                sc['minutes'] = 3
                sc['note'] = f'Escudo contra blazes: {n} blazes, {c}, {resp}'
                new.append(sc); ids.append(sid)
    presets[f't{rnd}-amenaza-blaze'] = {'scenarios': ids, 'seeds': seeds, 'minutes': 3}
    replace_round(d, f't{rnd}-amenaza-', new, presets); save(d)
    print('presets:', ','.join(presets))


def waves_table(paths):
    """Waves cleared (mean, and how many runs cleared them all), guards standing, health recovered in the pauses."""
    by = collections.defaultdict(list)
    for r in read_runs(paths):
        if '-waves-' in r['scenario']:
            by[r['scenario']].append(r)
    out = ['| Olas | Comp. | Comida | Manual | n | Olas superadas (media) | Todas | Guardias en pie al final | Vida recuperada por pausa |',
           '|---|---|---|---|---|---|---|---|---|']
    for sid, rs in sorted(by.items()):
        p = sid.split('-')
        cleared = [r['extra'].get('wavesCleared', 0) for r in rs]
        total = max(r['extra'].get('waves', 1) for r in rs)
        rec = []
        for r in rs:
            e = r['extra']
            for i in range(1, int(e.get('wavesCleared', 0)) + 1):
                if f'wave{i}HpNext' in e:
                    rec.append(e[f'wave{i}HpNext'] - e[f'wave{i}HpClear'])
        out.append(f"| {p[2]} | {p[3]} | {p[4]} | {p[5]} | {len(rs)} | {_mean(cleared):.1f} ± {_se(cleared):.1f} | "
                   f"{sum(1 for c in cleared if c >= total)}/{len(rs)} | {_mean([r['blue']['survivors'] for r in rs]):.1f} | "
                   f"{_mean(rec) if rec else 0:+.1f} |")
    return '\n'.join(out)


def _vs_base(paths):
    """(threat, comp, resp) -> {win, surv, kill_s, n, dwin, dwin_se, dsurv, dsurv_se} against that row's base."""
    by = collections.defaultdict(list)
    for r in read_runs(paths):
        p = r['scenario'].split('-')
        if len(p) >= 5 and p[0][0] == 't' and p[1] in ('rank', 'final', 'confirm'):
            by[(p[2], p[3], p[4])].append(r)
    out = {}
    for (t, c, resp), rs in by.items():
        base = by.get((t, c, 'base'))
        if not base:
            continue
        w = [win(r) for r in rs]; wb = [win(r) for r in base]
        sv = [r['blue']['survivors'] / max(1, r['blue']['start']) for r in rs]
        sb = [r['blue']['survivors'] / max(1, r['blue']['start']) for r in base]
        ks = [r['seconds'] for r in rs if r['winner'] == 'blue']
        out[(t, c, resp)] = {'n': len(rs), 'win': _mean(w), 'surv': _mean(sv), 'kill_s': _mean(ks),
                             'dwin': _mean(w) - _mean(wb), 'dwin_se': math.sqrt((_se(w) or 0) ** 2 + (_se(wb) or 0) ** 2),
                             'dsurv': _mean(sv) - _mean(sb), 'dsurv_se': math.sqrt((_se(sv) or 0) ** 2 + (_se(sb) or 0) ** 2)}
    return out


def confirm(final_paths, confirm_paths):
    """A response is CONFIRMADA when it beats its base by > 2 SE (in victory or in survivors) in BOTH batches."""
    a, b = _vs_base(final_paths), _vs_base(confirm_paths)
    out = ['| Amenaza | Comp. | Respuesta | Final: victoria / superv. (Δ vs base) | Confirmación: victoria / superv. (Δ vs base) | Veredicto |',
           '|---|---|---|---|---|---|']
    rows = {}
    for key in sorted(set(a) & set(b)):
        if key[2] == 'base':
            continue
        def sig(x):
            up = x['dwin'] > 2 * x['dwin_se'] or x['dsurv'] > 2 * x['dsurv_se']
            down = -x['dwin'] > 2 * x['dwin_se'] or -x['dsurv'] > 2 * x['dsurv_se']
            return 1 if up and not down else -1 if down and not up else 0
        sa, sb = sig(a[key]), sig(b[key])
        verdict = 'CONFIRMADA' if sa == sb == 1 else 'PEOR (confirmado)' if sa == sb == -1 else 'no confirmada'
        f = lambda x: f"{x['win']:.0%} / {x['surv']:.0%} ({x['dwin']:+.0%} / {x['dsurv']:+.0%})"
        out.append(f'| {key[0]} | {key[1]} | {key[2]} | {f(a[key])} | {f(b[key])} | {verdict} |')
        rows['|'.join(key)] = {'verdict': verdict, 'final': a[key], 'confirm': b[key]}
    return '\n'.join(out), rows


def load():
    return json.loads(open(SCN, encoding='utf-8').read())


def save(d):
    open(SCN, 'w', encoding='utf-8', newline='\n').write(json.dumps(d, ensure_ascii=False, indent=1) + '\n')


def replace_round(d, prefix, new, presets):
    d['scenarios'] = [s for s in d['scenarios'] if not s['id'].startswith(prefix)] + new
    for k in [k for k in d['presets'] if k.startswith(prefix)]:
        del d['presets'][k]
    d['presets'].update(presets)


def gen_cal(rnd, seeds=4):
    d = load(); new = []; presets = {}
    for t, counts in CAL_COUNTS.get(int(rnd), THREATS).items():
        ids = []
        for c in COMPS:
            for n in counts:
                sid = f't{rnd}-cal-{t}-{c}-base-r{n}'
                new.append(scenario(sid, t, c, 'base', n)); ids.append(sid)
        presets[f't{rnd}-cal-{t}'] = {'scenarios': ids, 'seeds': seeds, 'minutes': 2}
    replace_round(d, f't{rnd}-cal-', new, presets); save(d)
    print('presets:', ','.join(presets))


def win(r):
    return 1.0 if r['winner'] == 'blue' else 0.5 if r['winner'] == 'draw' else 0.0


def read_runs(paths):
    out = []
    for p in paths:
        for line in open(p, encoding='utf-8'):
            line = line.strip()
            if line:
                out.append(json.loads(line))
    return out


def calibrate(paths):
    """(threat, comp) -> red count where the base response wins ~50 % (linear interpolation, clamped)."""
    by = collections.defaultdict(lambda: collections.defaultdict(list))
    for r in read_runs(paths):
        p = r['scenario'].split('-')
        if len(p) < 6 or p[1] != 'cal':
            continue
        by[(p[2], p[3])][int(p[-1][1:])].append(win(r))
    cal = {}
    for key, rows in sorted(by.items()):
        pts = sorted((n, sum(v) / len(v)) for n, v in rows.items())
        pick = pts[-1][0]
        for (n0, w0), (n1, w1) in zip(pts, pts[1:]):
            if w0 >= 0.5 >= w1:
                pick = n0 if w0 == w1 else round(n0 + (w0 - 0.5) * (n1 - n0) / (w0 - w1))
                break
        else:
            if pts[0][1] < 0.5:
                pick = max(1, pts[0][0] - 2)
        cal[f'{key[0]}|{key[1]}'] = {'reds': pick, 'curve': pts}
    return cal


def gen_rank(rnd, cal_path):
    cal = json.load(open(cal_path))
    d = load(); new = []; presets = {}
    for t in THREATS:
        ids = []
        for c in COMPS:
            n = cal.get(f'{t}|{c}', {}).get('reds')
            if not n:
                continue
            for resp in RESPONSES:
                if resp in ONLY and c not in ONLY[resp]:
                    continue
                sid = f't{rnd}-rank-{t}-{c}-{resp}'
                new.append(scenario(sid, t, c, resp, n)); ids.append(sid)
        half = (len(ids) + 1) // 2  # two machines per threat (CI runs presets in parallel)
        presets[f't{rnd}-rank-{t}-a'] = {'scenarios': ids[:half], 'seeds': 6, 'minutes': 2}
        presets[f't{rnd}-rank-{t}-b'] = {'scenarios': ids[half:], 'seeds': 6, 'minutes': 2}
    replace_round(d, f't{rnd}-rank-', new, presets); save(d)
    print('presets:', ','.join(presets))


def analyze(paths):
    rows = collections.defaultdict(list)
    for r in read_runs(paths):
        p = r['scenario'].split('-')
        if len(p) < 5 or p[0][0] != 't' or p[1] not in ('rank', 'final'):
            continue
        rows[(p[2], p[3], p[4])].append(r)
    table = []
    for (t, c, resp), rs in sorted(rows.items()):
        n = len(rs)
        w = [win(r) for r in rs]
        surv = [r['blue']['survivors'] / max(1, r['blue']['start']) for r in rs]
        secs = [r['seconds'] for r in rs if r['winner'] == 'blue']
        m = lambda v: sum(v) / len(v) if v else float('nan')
        se = lambda v: (math.sqrt(sum((x - m(v)) ** 2 for x in v) / (len(v) - 1) / len(v)) if len(v) > 1 else float('nan'))
        table.append({'threat': t, 'comp': c, 'resp': resp, 'n': n, 'win': m(w), 'win_se': se(w),
                      'surv': m(surv), 'surv_se': se(surv), 'kill_s': m(secs)})
    return table


def gen_final(rnd, cal_path, paths, seeds=30):
    """Final: per (threat, comp) the base and the 2 best responses of the elimination round, n = seeds."""
    cal = json.load(open(cal_path))
    rows = analyze(paths)
    d = load(); new = []; ids_by_t = collections.defaultdict(list)
    for t in THREATS:
        for c in COMPS:
            rs = [r for r in rows if r['threat'] == t and r['comp'] == c]
            if not rs:
                continue
            cand = sorted((r for r in rs if r['resp'] != 'base'), key=lambda r: (-r['win'], -r['surv']))[:2]
            n = cal[f'{t}|{c}']['reds']
            for resp in ['base'] + [r['resp'] for r in cand]:
                sid = f't{rnd}-final-{t}-{c}-{resp}'
                new.append(scenario(sid, t, c, resp, n)); ids_by_t[t].append(sid)
    presets = {}
    for t, ids in ids_by_t.items():
        half = (len(ids) + 1) // 2
        presets[f't{rnd}-final-{t}-a'] = {'scenarios': ids[:half], 'seeds': seeds, 'minutes': 2}
        presets[f't{rnd}-final-{t}-b'] = {'scenarios': ids[half:], 'seeds': seeds, 'minutes': 2}
    replace_round(d, f't{rnd}-final-', new, presets); save(d)
    print('presets:', ','.join(presets))


def gen_food(rnd, cal_path, seeds=30):
    """Comer y rotar: base / comida en la mochila / comida en la mano, n = seeds, al número calibrado (zombi y esqueleto)."""
    cal = json.load(open(cal_path))
    d = load(); new = []; presets = {}
    for t in ('zombie', 'skeleton'):
        ids = []
        for c in COMPS:
            n = cal.get(f'{t}|{c}', {}).get('reds')
            if not n:
                continue
            for resp in ('base', 'comidamochila', 'comidamano'):
                if resp in ONLY and c not in ONLY[resp]:
                    continue
                sid = f't{rnd}-final-{t}-{c}-{resp}'
                new.append(scenario(sid, t, c, resp, n)); ids.append(sid)
        half = (len(ids) + 1) // 2
        presets[f't{rnd}-food-{t}-a'] = {'scenarios': ids[:half], 'seeds': seeds, 'minutes': 2}
        presets[f't{rnd}-food-{t}-b'] = {'scenarios': ids[half:], 'seeds': seeds, 'minutes': 2}
    d['scenarios'] = [x for x in d['scenarios'] if not x['id'].startswith(f't{rnd}-final-')] + new
    for k in [k for k in d['presets'] if k.startswith(f't{rnd}-food-')]:
        del d['presets'][k]
    d['presets'].update(presets); save(d)
    print('presets:', ','.join(presets))


def gen_check(rnd, cal_path, seeds=30):
    """Field manual in play: new defaults ('base') vs the old rules ('antes'), every threat and composition."""
    cal = json.load(open(cal_path))
    d = load(); new = []; presets = {}
    for t in ('zombie', 'skeleton', 'creeper'):
        ids = []
        for c in COMPS:
            n = 24 if t == 'creeper' else cal.get(f'{t}|{c}', {}).get('reds')
            if not n:
                continue
            for resp in ('base', 'antes'):
                sid = f't{rnd}-final-{t}-{c}-{resp}'
                new.append(scenario(sid, t, c, resp, n)); ids.append(sid)
        presets[f't{rnd}-check-{t}'] = {'scenarios': ids, 'seeds': seeds, 'minutes': 2}
    d['scenarios'] = [x for x in d['scenarios'] if not x['id'].startswith(f't{rnd}-final-')] + new
    for k in [k for k in d['presets'] if k.startswith(f't{rnd}-check-')]:
        del d['presets'][k]
    d['presets'].update(presets); save(d)
    print('presets:', ','.join(presets))


def report(cal_path, paths):
    """Markdown: capacity per composition (from calibration) and, per (threat, comp), responses vs base."""
    cal = json.load(open(cal_path))
    rows = analyze(paths)
    out = ['## Capacidad de cada composición (8 guardias): enemigos con los que la respuesta base gana ≈ 50 %', '',
           '| Amenaza | ' + ' | '.join(COMPS) + ' |', '|---|' + '---|' * len(COMPS)]
    for t in THREATS:
        out.append(f'| {t} | ' + ' | '.join(str(cal.get(f'{t}|{c}', {}).get('reds', '–')) for c in COMPS) + ' |')
    out += ['', '## Respuestas frente a la base (descarte, n por fila; ± = error estándar)', '',
            '| Amenaza | Comp. | Respuesta | n | Victoria | Superv. | Δ victoria vs base | Veredicto |', '|---|---|---|---|---|---|---|---|']
    manual = {}
    for t in THREATS:
        for c in COMPS:
            rs = [r for r in rows if r['threat'] == t and r['comp'] == c]
            base = next((r for r in rs if r['resp'] == 'base'), None)
            if not base:
                continue
            ranked = sorted(rs, key=lambda r: (-r['win'], -r['surv']))
            for r in ranked:
                d = r['win'] - base['win']
                noise = 2 * math.sqrt((r['win_se'] or 0) ** 2 + (base['win_se'] or 0) ** 2)
                verdict = 'base' if r is base else ('MEJOR' if d > noise and d > 0 else 'PEOR' if -d > noise else 'ruido')
                out.append(f"| {t} | {c} | {r['resp']} | {r['n']} | {r['win']:.0%} ± {r['win_se']:.0%} | {r['surv']:.0%} | {d:+.0%} | {verdict} |")
            best = ranked[0]
            manual[f'{t}|{c}'] = {'best': best['resp'], 'win': round(best['win'], 2), 'base_win': round(base['win'], 2),
                                  'top3': [r['resp'] for r in ranked[:3]]}
    return '\n'.join(out), manual


# Ronda 22 (2026-11-08, etapa 1 del PLAN_MAESTRO): bestiario del modpack. Exploratorio: 8 guardias en línea
# (4 escudos + 4 arcos, rango 1, pan en la mochila: lo mejor medido hasta hoy) contra cada mob a varios números, para
# ubicar dónde empata. Necesita los mods en la CI: dispatch con mods=bestiario. Ids de mob leídas en los jar del perfil.
BESTIARY = {
    'melee': {  # cuerpo a cuerpo, pequeños y en grupo
        'iceandfire:dread_thrall': [4, 8, 16], 'alexscaves:vallumraptor': [4, 8, 16], 'cataclysm:deepling': [4, 8, 16],
        'iceandfire:troll': [1, 2, 4], 'cataclysm:deepling_brute': [1, 2, 4], 'alexscaves:forsaken': [1, 2],
    },
    'ranged': {  # tiradores, pistoleros y magos
        'scguns:redcoat': [2, 4, 8], 'scguns:dissident': [2, 4, 8], 'iceandfire:dread_lich': [1, 2, 4],
        'alexscaves:deep_one_mage': [1, 2, 4], 'cataclysm:ignited_revenant': [1, 2, 4],
    },
    'flyers': {  # voladores
        'minecraft:phantom': [2, 4, 8], 'minecraft:vex': [2, 4, 8], 'minecraft:ghast': [1, 2, 4],
        'iceandfire:stymphalian_bird': [2, 4, 8], 'cataclysm:endermaptera': [2, 4, 8],
    },
    'bosses': {  # jefes y grandes
        'cataclysm:netherite_monstrosity': [1], 'cataclysm:ignis': [1], 'cataclysm:the_harbinger': [1],
        'cataclysm:ender_guardian': [1], 'iceandfire:cyclops': [1, 2], 'iceandfire:hydra': [1],
        'minecraft:ravager': [1, 2, 4], 'minecraft:warden': [1],
    },
}


def gen_bestiary(rnd, seeds=4):
    d = load(); new = []; presets = {}
    smoke = []
    for fam, mobs in BESTIARY.items():
        ids = []
        for mob, counts in mobs.items():
            short = mob.split(':')[1]
            for n in counts:
                sid = f't{rnd}-best-{fam}-{short}-r{n}'
                sc = scenario(sid, mob, 'linea', 'base', n)
                sc['tags'] += ['food:pack', 'family:' + fam]
                sc['minutes'] = 3
                sc['note'] = f'Bestiario: 8 en línea con pan contra {n} {mob}'
                new.append(sc); ids.append(sid)
            smoke.append(ids[-len(counts)])
        presets[f't{rnd}-best-{fam}'] = {'scenarios': ids, 'seeds': seeds, 'minutes': 3}
    presets[f't{rnd}-smoke'] = {'scenarios': smoke, 'seeds': 1, 'minutes': 3}
    replace_round(d, f't{rnd}-', new, presets); save(d)
    print('presets:', ','.join(presets))


# Ronda 23 (2026-11-08): sonda de techo, laboratorio A. Rojos en el punto de empate medido en la ronda 7 (sin comida),
# para que una mejora se note. Un preset por respuesta: corren en paralelo en la CI.
CEILING = {  # amenaza -> {composición: número de rojos}
    'zombie': {'arco': 40, 'linea': 38},
    'skeleton': {'arco': 68, 'linea': 80},
    'phantom': {'arco': 10, 'linea': 10},
}
CEILING_RESP = ['base', 'orapunta', 'oracadencia', 'orablanco', 'orakite', 'oratodo']


def gen_ceiling(rnd, seeds=30):
    d = load(); new = []; presets = {}
    for t, comps in CEILING.items():
        for resp in CEILING_RESP:
            ids = []
            for c, n in comps.items():
                sid = f't{rnd}-techo-{t}-{c}-{resp}-r{n}'
                sc = scenario(sid, t, c, resp, n)
                sc['tags'].append('lab:A')
                new.append(sc); ids.append(sid)
            presets[f't{rnd}-techo-{t}-{resp}'] = {'scenarios': ids, 'seeds': seeds if t != 'phantom' else 15, 'minutes': 2}
    replace_round(d, f't{rnd}-', new, presets); save(d)
    print('presets:', ','.join(presets))


# Ronda 24 (2026-11-08): la ronda 23 cayó lejos del empate (Rally de hoy ya ganaba 70–97 % donde la ronda 7 empataba;
# los fantasmas, 100 %): el techo no se veía. Escalera de dos puntos más duros por composición; sin 'orablanco'
# (en la 23 empeoró: elegir al más débil deja libres a los que están encima).
CEILING24 = {
    'zombie': {'arco': [60, 85], 'linea': [55, 75]},
    'skeleton': {'arco': [68, 95], 'linea': [110, 150]},
    'phantom': {'arco': [20, 35], 'linea': [20, 35]},
}
CEILING24_RESP = ['base', 'oracadencia', 'orakite', 'orapunta', 'oratodo']


def gen_ceiling24(rnd, seeds=20):
    d = load(); new = []; presets = {}
    for t, comps in CEILING24.items():
        for resp in CEILING24_RESP:
            ids = []
            for c, counts in comps.items():
                for n in counts:
                    sid = f't{rnd}-techo-{t}-{c}-{resp}-r{n}'
                    sc = scenario(sid, t, c, resp, n)
                    sc['tags'].append('lab:A')
                    sc['minutes'] = 3
                    new.append(sc); ids.append(sid)
            presets[f't{rnd}-techo-{t}-{resp}'] = {'scenarios': ids, 'seeds': seeds, 'minutes': 3}
    replace_round(d, f't{rnd}-', new, presets); save(d)
    print('presets:', ','.join(presets))


# Ronda 25 (2026-11-08): el bestiario vanilla que faltaba (la 22 trae los del modpack más fantasma, vex, ghast,
# devastador y warden). Base contra 'antes' (el manual apagado) para ver qué familias dependen del manual.
# Fuera: piglins y hoglins (en el Overworld se vuelven zombificados a los 15 s), guardianes (solo en agua), Wither y
# dragón del End (rompen la arena).
BESTIARY25 = {
    'hordas': {'minecraft:spider': [12, 24], 'minecraft:cave_spider': [12, 24], 'minecraft:husk': [24, 40],
               'minecraft:silverfish': [16, 32], 'minecraft:slime': [8, 16], 'minecraft:magma_cube': [8, 16]},
    'tiradores': {'minecraft:stray': [16, 32], 'minecraft:bogged': [16, 32], 'minecraft:pillager': [8, 16],
                  'minecraft:drowned': [12, 24], 'minecraft:breeze': [2, 4]},
    'raros': {'minecraft:witch': [4, 8], 'minecraft:vindicator': [6, 12], 'minecraft:evoker': [2, 4],
              'minecraft:enderman': [3, 6], 'minecraft:wither_skeleton': [6, 12]},
}


def gen_bestiary25(rnd, seeds=10):
    d = load(); new = []; presets = {}
    for fam, mobs in BESTIARY25.items():
        for resp in ('base', 'antes'):
            ids = []
            for mob, counts in mobs.items():
                short = mob.split(':')[1]
                for n in counts:
                    sid = f't{rnd}-vanilla-{fam}-{short}-{resp}-r{n}'
                    sc = scenario(sid, mob, 'linea', resp, n)
                    sc['tags'] += ['food:pack', 'family:' + fam]
                    sc['minutes'] = 3
                    sc['note'] = f'Bestiario vanilla: 8 en línea con pan contra {n} {mob} ({resp})'
                    new.append(sc); ids.append(sid)
            presets[f't{rnd}-vanilla-{fam}-{resp}'] = {'scenarios': ids, 'seeds': seeds, 'minutes': 3}
    replace_round(d, f't{rnd}-', new, presets); save(d)
    print('presets:', ','.join(presets))


# Ronda 26 (2026-11-08, David: "quiero que probemos con todo tipo de dragones"): dragones de Ice and Fire por edad
# (AgeTicks = días × 24000: joven 30 días, adulto 60, anciano 90), depredadores de Alex's Mobs y gigantes de Alex's
# Caves e Ice and Fire. Necesita mods=bestiario en el dispatch. Línea (4 escudos + 4 arcos) y 8 arqueros.
DRAGON_AGES = {'joven': 30, 'adulto': 60, 'anciano': 90}
BESTIARY26 = {
    'depredadores': {'alexsmobs:crocodile': [2, 4], 'alexsmobs:komodo_dragon': [2, 4], 'alexsmobs:grizzly_bear': [1, 2],
                     'alexsmobs:tiger': [1, 2], 'alexsmobs:rhinoceros': [1, 2], 'alexsmobs:anaconda': [1, 2],
                     'alexsmobs:tusklin': [1, 2], 'alexsmobs:soul_vulture': [4, 8]},
    'gigantes': {'alexscaves:tremorzilla': [1], 'alexscaves:tremorsaurus': [1, 2], 'alexscaves:luxtructosaurus': [1],
                 'alexsmobs:void_worm': [1], 'alexsmobs:warped_mosco': [1], 'iceandfire:dread_queen': [1],
                 'iceandfire:gorgon': [1], 'iceandfire:cockatrice': [2, 4], 'iceandfire:dread_knight': [2, 4]},
}


def gen_bestiary26(rnd, seeds=6):
    d = load(); new = []; presets = {}
    ids = []
    for dragon in ('fire_dragon', 'ice_dragon', 'lightning_dragon'):
        for age, days in DRAGON_AGES.items():
            for c in ('linea', 'arco'):
                sid = f't{rnd}-dragon-{dragon}-{age}-{c}'
                sc = scenario(sid, 'iceandfire:' + dragon, c, 'base', 1)
                sc['tags'] += ['food:pack', 'family:dragones', 'redNbt:{AgeTicks:%d}' % (days * 24000)]
                sc['minutes'] = 4
                sc['note'] = f'Dragón {dragon} {age} ({days} días) contra 8 ({c})'
                new.append(sc); ids.append(sid)
    presets[f't{rnd}-dragones'] = {'scenarios': ids, 'seeds': seeds, 'minutes': 4}
    for fam, mobs in BESTIARY26.items():
        ids = []
        for mob, counts in mobs.items():
            short = mob.split(':')[1]
            for n in counts:
                for c in ('linea', 'arco'):
                    sid = f't{rnd}-best-{fam}-{short}-{c}-r{n}'
                    sc = scenario(sid, mob, c, 'base', n)
                    sc['tags'] += ['food:pack', 'family:' + fam]
                    sc['minutes'] = 3
                    sc['note'] = f'Bestiario del modpack: 8 ({c}) contra {n} {mob}'
                    new.append(sc); ids.append(sid)
        presets[f't{rnd}-best-{fam}'] = {'scenarios': ids, 'seeds': seeds, 'minutes': 3}
    replace_round(d, f't{rnd}-', new, presets); save(d)
    print('presets:', ','.join(presets))


# Ronda 27 (2026-11-08): "apartarse del cuerpo a cuerpo" ya es regla del manual (combat/FieldManual#kite, sin trampa).
# Base (con la regla) contra 'sinkite' (off:kite) y 'kitecadencia' (la regla + el arco a su cadencia física, todavía
# trampa de simulación) en los puntos de empate de la ronda 24, más fantasmas y creepers para ver que no estorba.
KITE27 = {'zombie': {'arco': [60, 85], 'linea': [55, 75]}, 'skeleton': {'arco': [68], 'linea': [150]},
          'phantom': {'arco': [35], 'linea': [35]}, 'creeper': {'arco': [16], 'linea': [16]},
          'vindicator': {'arco': [8], 'linea': [12]}}
ENDER27 = {'linea': [3, 6], 'escudo': [3], 'arco': [3]}


def gen_kite27(rnd, seeds=20):
    d = load(); new = []; presets = {}
    for t, comps in KITE27.items():
        for resp in ('base', 'sinkite', 'kitecadencia'):
            ids = []
            for c, counts in comps.items():
                for n in counts:
                    sid = f't{rnd}-kite-{t}-{c}-{resp}-r{n}'
                    sc = scenario(sid, t, c, resp, n)
                    sc['minutes'] = 3
                    new.append(sc); ids.append(sid)
            presets[f't{rnd}-kite-{t}-{resp}'] = {'scenarios': ids, 'seeds': seeds, 'minutes': 3}
    for resp in ('base', 'sinender'):
        ids = []
        for c, counts in ENDER27.items():
            for n in counts:
                sid = f't{rnd}-ender-{c}-{resp}-r{n}'
                sc = scenario(sid, 'enderman', c, resp, n)
                sc['minutes'] = 3
                new.append(sc); ids.append(sid)
        presets[f't{rnd}-ender-{resp}'] = {'scenarios': ids, 'seeds': seeds, 'minutes': 3}
    replace_round(d, f't{rnd}-', new, presets); save(d)
    print('presets:', ','.join(presets))


# Ronda 28 (2026-11-08): cuántos guardias hacen falta para cada jefe. En la 22/26, 8 en línea no le hacen nada a los
# jefes de Cataclysm, al warden, al cíclope, a Tremorzilla ni a un dragón anciano. Escalera 16 / 32 / 64 guardias
# (mitad escudos, mitad arcos, rango 1, con pan). Necesita mods=bestiario.
BOSSES28 = {
    'dragonfuego': ('iceandfire:fire_dragon', 'redNbt:{AgeTicks:%d}' % (90 * 24000)),
    'dragonhielo': ('iceandfire:ice_dragon', 'redNbt:{AgeTicks:%d}' % (90 * 24000)),
    'dragonrayo': ('iceandfire:lightning_dragon', 'redNbt:{AgeTicks:%d}' % (90 * 24000)),
    'ignis': ('cataclysm:ignis', None), 'harbinger': ('cataclysm:the_harbinger', None),
    'monstruosidad': ('cataclysm:netherite_monstrosity', None), 'guardianender': ('cataclysm:ender_guardian', None),
    'warden': ('minecraft:warden', None), 'ciclope': ('iceandfire:cyclops', None),
    'tremorzilla': ('alexscaves:tremorzilla', None), 'luxtructosaurio': ('alexscaves:luxtructosaurus', None),
    'gusanovacio': ('alexsmobs:void_worm', None),
}


def gen_bosses28(rnd, seeds=6, sizes=(16, 32, 64)):
    d = load(); new = []; presets = {}
    for name, (mob, extra) in BOSSES28.items():
        ids = []
        for n in sizes:
            sid = f't{rnd}-jefe-{name}-g{n}'
            sc = scenario(sid, mob, 'linea', 'base', 1)
            sc['blue']['count'] = n
            sc['blue']['role'] = 'mix:shield=1,archer=1'
            sc['tags'] += ['food:pack', 'family:jefes'] + ([extra] if extra else [])
            sc['minutes'] = 5
            sc['distance'] = 36
            sc['note'] = f'Jefe {mob} contra {n} guardias (mitad escudos, mitad arcos)'
            new.append(sc); ids.append(sid)
        presets[f't{rnd}-jefe-{name}'] = {'scenarios': ids, 'seeds': seeds, 'minutes': 5}
    replace_round(d, f't{rnd}-', new, presets); save(d)
    print('presets:', ','.join(presets))


# Ronda 29 (2026-11-08, David: "pelear en algunas estructuras, para que no sean inútiles ahí"): las mismas peleas en
# campo abierto (control) y en cuatro estructuras de la arena (SimArena): aldea (casas con puerta, rojos dentro, en la
# calle y en los tejados), pasillos (bloque techado, corredores de 3), fuerte (patio amurallado con una puerta) y
# salón (techo a 5). Amenazas: zombis ×16, esqueletos ×12, vindicadores ×6 (el asalto a una aldea).
STRUCT29 = {'campo': 'flat', 'aldea': 'village', 'pasillos': 'corridors', 'fuerte': 'fort', 'salon': 'hall'}
STRUCT29_THREATS = {'zombie': 16, 'skeleton': 12, 'vindicator': 6}


def gen_struct29(rnd, seeds=10):
    d = load(); new = []; presets = {}
    for tname, terrain in STRUCT29.items():
        ids = []
        for threat, reds in STRUCT29_THREATS.items():
            for comp in ('linea', 'arco'):
                sid = f't{rnd}-estructura-{tname}-{threat}-{comp}'
                sc = scenario(sid, threat, comp, 'base', reds)
                sc['terrain'] = terrain
                sc['distance'] = 36
                sc['minutes'] = 4
                sc['tags'] += ['food:pack', 'family:estructuras', 'terrain:' + tname]
                sc['note'] = f'{threat} ×{reds} contra {comp} en {tname} ({terrain})'
                new.append(sc); ids.append(sid)
        presets[f't{rnd}-estructura-{tname}'] = {'scenarios': ids, 'seeds': seeds, 'minutes': 4}
    replace_round(d, f't{rnd}-', new, presets); save(d)
    print('presets:', ','.join(presets))


# Ronda 30 (2026-11-08, David): "contra un monstruo grande la solución no puede ser 1000 soldados". Mismos 16
# guardias de la ronda 28 contra los jefes que 64 no ganaban, cambiando solo la CALIDAD del equipo: hierro (como
# hoy), diamante, netherita y netherita encantada (Filo V, Poder V, Protección IV). Cadencia de 1 s ya por defecto.
GIANTS30 = ['dragonfuego', 'ignis', 'monstruosidad', 'harbinger', 'guardianender', 'tremorzilla', 'luxtructosaurio']
TIERS30 = {'hierro': [], 'diamante': ['tier:diamond'], 'netherita': ['tier:netherite'], 'netherita+': ['tier:netherite+']}


def gen_giants30(rnd, seeds=6):
    d = load(); new = []; presets = {}
    by = {s['id']: s for s in d['scenarios']}
    for boss in GIANTS30:
        base = by[f't28-jefe-{boss}-g16']
        ids = []
        for tier, tags in TIERS30.items():
            sc = json.loads(json.dumps(base))
            sc['id'] = f't{rnd}-gigante-{boss}-{tier.replace("+", "mas")}'
            sc['tags'] = [t for t in sc['tags'] if not t.startswith('resp:')] + ['resp:' + tier, 'lab:C'] + tags
            sc['note'] = base['note'] + f', equipo {tier}'
            new.append(sc); ids.append(sc['id'])
        presets[f't{rnd}-gigante-{boss}'] = {'scenarios': ids, 'seeds': seeds, 'minutes': 5}
    replace_round(d, f't{rnd}-', new, presets); save(d)
    print('presets:', ','.join(presets))


# Ronda 31 (2026-11-09): qué parte del equipo encantado gana a los jefes (ronda 30: 16 en netherita encantada ganan
# 100 % al dragón de fuego anciano, al Guardián del End, al Harbinger y a la Monstruosidad; 64 en hierro, 0 %).
# Hierro con un solo encantamiento cada vez, y netherita encantada de control. Dice qué debería dar la consagración.
GIANTS31 = ['monstruosidad', 'harbinger', 'guardianender', 'ignis', 'tremorzilla']
TIERS31 = {'hierro': [], 'poder': ['ench:power'], 'filo': ['ench:sharpness'], 'proteccion': ['ench:protection'],
           'netheritamas': ['tier:netherite+']}


def gen_giants31(rnd, seeds=8):
    d = load(); new = []; presets = {}
    by = {s['id']: s for s in d['scenarios']}
    for boss in GIANTS31:
        base = by[f't28-jefe-{boss}-g16']
        ids = []
        for tier, tags in TIERS31.items():
            sc = json.loads(json.dumps(base))
            sc['id'] = f't{rnd}-encanto-{boss}-{tier}'
            sc['tags'] = [t for t in sc['tags'] if not t.startswith('resp:')] + ['resp:' + tier, 'lab:C'] + tags
            sc['note'] = base['note'] + f', {tier}'
            new.append(sc); ids.append(sc['id'])
        presets[f't{rnd}-encanto-{boss}'] = {'scenarios': ids, 'seeds': seeds, 'minutes': 5}
    replace_round(d, f't{rnd}-', new, presets); save(d)
    print('presets:', ','.join(presets))


# Ronda 32 (2026-11-09): táctica contra los jefes que el equipo no basta (Ignis 38 %, Tremorzilla 0 %, Harbinger 75 %
# con 16 en netherita encantada). Mismo equipo; cambia composición, distancia y formación.
GIANTS32 = ['ignis', 'tremorzilla', 'harbinger']
TACTICS32 = {  # nombre -> (rol azul, distancia, cambios al azul, etiquetas)
    'linea': ('mix:shield=1,archer=1', 36, {}, []),
    'arcos': ('archer', 36, {}, []),
    'escudos': ('shield', 36, {}, []),
    'espadas': ('melee', 36, {}, []),
    'volea60': ('mix:shield=1,archer=1', 60, {'fireMode': 'VOLLEY'}, []),
    'tortuga': ('mix:scutum=1,archer=1', 36, {}, ['march:TESTUDO', 'marchCharge:6']),
}


def gen_giants32(rnd, seeds=8):
    d = load(); new = []; presets = {}
    by = {s['id']: s for s in d['scenarios']}
    for boss in GIANTS32:
        base = by[f't28-jefe-{boss}-g16']
        ids = []
        for name, (role, dist, blue_extra, tags) in TACTICS32.items():
            sc = json.loads(json.dumps(base))
            sc['id'] = f't{rnd}-tactica-{boss}-{name}'
            sc['distance'] = dist
            sc['blue']['role'] = role
            sc['blue'].update(blue_extra)
            sc['tags'] = [t for t in sc['tags'] if not t.startswith('resp:') and not t.startswith('comp:')] + \
                ['resp:' + name, 'lab:C', 'tier:netherite+'] + tags
            sc['note'] = base['note'].split(' contra ')[0] + f' contra 16 en netherita encantada, táctica {name}'
            new.append(sc); ids.append(sc['id'])
        presets[f't{rnd}-tactica-{boss}'] = {'scenarios': ids, 'seeds': seeds, 'minutes': 5}
    replace_round(d, f't{rnd}-', new, presets); save(d)
    print('presets:', ','.join(presets))


# Ronda 33 (2026-11-09, David): el muñeco de práctica. Un zombi quieto (sin IA, sin armadura, sin retroceso, 1024 de
# vida) para medir el daño máximo por segundo de un guardia según arma y equipo (extra.dps = daño real / segundos
# vivos). Luego se compara con el daño que hace a cada monstruo (rondas 28–32) y con cuánto duran vivos.
DUMMY_NBT = ('redNbt:{NoAI:1b,Silent:1b,PersistenceRequired:1b,Health:1024.0f,attributes:['
             '{id:"minecraft:generic.max_health",base:1024.0d},{id:"minecraft:generic.armor",base:0.0d},'
             '{id:"minecraft:generic.knockback_resistance",base:1.0d}]}')
DUMMY_COMPS = {1: ['mele', 'arco', 'escudo'], 8: ['mele', 'arco', 'escudo', 'linea', 'cab']}
DUMMY_TIERS = {'hierro': [], 'netheritamas': ['tier:netherite+']}


def gen_dummy(rnd, seeds=6):
    d = load(); new = []; presets = {}
    ids = []
    for n, comps in DUMMY_COMPS.items():
        for c in comps:
            for tier, tags in DUMMY_TIERS.items():
                sid = f't{rnd}-muneco-{c}-{tier}-g{n}'
                sc = scenario(sid, 'zombie', c, 'base', 1)
                sc['blue']['count'] = n
                sc['distance'] = 12
                sc['minutes'] = 2
                sc['tags'] += ['lab:A', 'dummy', DUMMY_NBT] + tags
                sc['note'] = f'Muñeco: {n} guardias {c} en {tier} contra un zombi quieto de 1024 de vida'
                new.append(sc); ids.append(sid)
    presets[f't{rnd}-muneco'] = {'scenarios': ids, 'seeds': seeds, 'minutes': 2}
    replace_round(d, f't{rnd}-', new, presets); save(d)
    print('presets:', ','.join(presets))


# Ronda 34 (2026-11-09): la moral. En las rondas 31–33 el 70–100 % de los guardias se rompe y huye contra cualquier
# jefe (primer roto a los ~20 s); hasta el muñeco de 1024 de vida los asusta ("monstruo"). Se repiten el muñeco y la
# mejor táctica medida contra cada jefe con la moral apagada (off:morale): cuánto les cuesta el miedo.
MORALE34 = ['t32-tactica-harbinger-linea', 't32-tactica-ignis-arcos', 't32-tactica-tremorzilla-escudos',
            't31-encanto-guardianender-netheritamas', 't31-encanto-monstruosidad-netheritamas']


def gen_morale34(rnd, seeds=8):
    d = load(); new = []; presets = {}
    by = {s['id']: s for s in d['scenarios']}
    dummy = []
    for sid0, sc0 in by.items():
        if sid0.startswith('t33-muneco-'):
            sc = json.loads(json.dumps(sc0)); sc['id'] = sid0.replace('t33-', f't{rnd}-') + '-sinmoral'
            sc['tags'].append('off:morale'); new.append(sc); dummy.append(sc['id'])
    presets[f't{rnd}-muneco-sinmoral'] = {'scenarios': dummy, 'seeds': 6, 'minutes': 2}
    for sid0 in MORALE34:
        boss = sid0.split('-')[2]
        ids = []
        for moral, tags in (('conmoral', []), ('sinmoral', ['off:morale'])):
            sc = json.loads(json.dumps(by[sid0])); sc['id'] = f't{rnd}-moral-{boss}-{moral}'
            sc['tags'] += tags; new.append(sc); ids.append(sc['id'])
        presets[f't{rnd}-moral-{boss}'] = {'scenarios': ids, 'seeds': seeds, 'minutes': 5}
    replace_round(d, f't{rnd}-', new, presets); save(d)
    print('presets:', ','.join(presets))


# Ronda 35 (2026-11-09, David: "números lógicos": cuántos guardias por amenaza, que bajen con la calidad). Sin moral
# (David: la funcionalidad primero; en el juego los veteranos ya no temen). Línea mitad escudos, mitad arcos; hierro
# contra netherita encantada; varios tamaños de grupo por amenaza.
NUMBERS35 = {  # nombre -> (tipo de mob, NBT, tamaños)
    'dragonjoven': ('iceandfire:fire_dragon', '{AgeTicks:720000}', [2, 4, 8, 16]),
    'dragonadulto': ('iceandfire:fire_dragon', '{AgeTicks:1440000}', [4, 8, 16, 32]),
    'dragonanciano': ('iceandfire:fire_dragon', '{AgeTicks:2160000}', [8, 16, 32]),
    'ignis': ('cataclysm:ignis', '', [8, 16, 32]),
    'harbinger': ('cataclysm:the_harbinger', '', [4, 8, 16]),
    'monstruosidad': ('cataclysm:netherite_monstrosity', '', [4, 8, 16]),
    'guardianender': ('cataclysm:ender_guardian', '', [4, 8, 16]),
    'tremorzilla': ('alexscaves:tremorzilla', '', [8, 16, 32]),
}


def gen_numbers35(rnd, seeds=5):
    d = load(); new = []; presets = {}
    for name, (kind, nbt, sizes) in NUMBERS35.items():
        ids = []
        for n in sizes:
            for tier, tags in (('hierro', []), ('netheritamas', ['tier:netherite+'])):
                sid = f't{rnd}-numeros-{name}-{tier}-g{n}'
                sc = scenario(sid, kind, 'linea', 'base', 1)
                sc['blue'] = {'kind': 'guard', 'count': n, 'role': 'mix:shield=1,archer=1', 'rank': 1}
                sc['distance'] = 36
                sc['minutes'] = 4
                sc['tags'] += ['food:pack', 'off:morale', 'lab:D'] + tags + ([f'redNbt:{nbt}'] if nbt else [])
                sc['note'] = f'Números: {n} guardias en {tier} contra {name}'
                new.append(sc); ids.append(sid)
        presets[f't{rnd}-numeros-{name}'] = {'scenarios': ids, 'seeds': seeds, 'minutes': 4}
    replace_round(d, f't{rnd}-', new, presets); save(d)
    print('presets:', ','.join(presets))


# Ronda 36 (2026-11-10, David): armas de fuego. Con Scorched Guns, saqueadores, vindicadores y piglins sacan pistolas
# y aparecen sus propios pistoleros. Meta: que los guardias saquen contra ellos resultados parecidos a los de contra
# esqueletos sin tocar el daño de las armas ni la defensa del escudo: por coordinación. Primero la línea base: qué
# composición y qué respuesta ya existente aguanta mejor. Sin moral (la funcionalidad primero).
GUNS36 = {  # nombre -> (mob, mano, números)
    'esqueletos': ('skeleton', '', [16]),
    'casacas': ('scguns:redcoat', '', [8, 16]),
    'disidentes': ('scguns:dissident', '', [8]),
    'saqueadorespax': ('pillager', 'scguns:pax', [8, 16]),
    'vindicadorescallwell': ('vindicator', 'scguns:callwell', [8]),
}
GUN_RESP36 = {  # nombre -> (composiciones, cambios de escenario, cambios al azul, etiquetas)
    'base': (['linea', 'escudo', 'arco', 'lineascutum'], {}, {}, []),
    'volea60': (['linea', 'arco', 'lineascutum'], {'distance': 60}, {'fireMode': 'VOLLEY'}, []),
    'cobertura': (['linea', 'escudo', 'arco', 'lineascutum'], {'terrain': 'cover'}, {}, []),
    'tortuga': (['escudo', 'lineascutum'], {}, {}, ['march:TESTUDO', 'marchCharge:6']),
}


def gen_guns36(rnd, seeds=6):
    d = load(); new = []; presets = {}
    for name, (mob, hand, counts) in GUNS36.items():
        ids = []
        for n in counts:
            for resp, (comps, sc_extra, blue_extra, tags) in GUN_RESP36.items():
                for c in comps:
                    sid = f't{rnd}-fuego-{name}-r{n}-{c}-{resp}'
                    sc = scenario(sid, mob, c, 'base', n)
                    sc.update(sc_extra)
                    sc['blue'].update(blue_extra)
                    sc['tags'] = [t for t in sc['tags'] if not t.startswith('resp:')] + \
                        ['resp:' + resp, 'food:pack', 'off:morale', 'lab:C', 'family:fuego'] + tags + \
                        ([f'redHand:{hand}'] if hand else [])
                    sc['minutes'] = 3
                    sc['note'] = f'Armas de fuego: {n} {mob}{" con " + hand if hand else ""} contra {c}, {resp}'
                    new.append(sc); ids.append(sid)
        presets[f't{rnd}-fuego-{name}'] = {'scenarios': ids, 'seeds': seeds, 'minutes': 3}
    replace_round(d, f't{rnd}-', new, presets); save(d)
    print('presets:', ','.join(presets))


# Noche 2026-11-11 (David: "avanza tanto como quieras, deja tantas simulaciones como sea posible"). Cuatro bloques,
# un preset por máquina. Ver docs/RALLY_TACTICAL_SYSTEM.md (fases 1-3) para el porqué de cada uno.
#  A (t37) armas de fuego: confirmar la volea a 60 contra saqueadores con Pax, barrer la distancia, separar "distancia"
#     de "modo volea", escala, y el pistolero propio de Scorched Guns (hornlin).
#  B (t38) fuego coordinado (combat.FireWindows): repartir disparos (fire:spread) o esperar la ventana de
#     invulnerabilidad (fire:sync) contra hordas, tiradores, saqueadores con Pax, el muñeco y jefes.
#  C (t39) laboratorio de retirada: escapar de dragones (instrucción RETIRARSE contra pelear), a pie y a caballo.
#  D (t40) techo del cerebro contra Tremorzilla e Ignis: oráculo completo con netherita.
FIRE_TAGS = {'base': [], 'reparto': ['fire:spread'], 'sincro': ['fire:sync']}


def _gun(sid, mob, hand, comp, reds, dist=30, mode=None, extra=()):
    sc = scenario(sid, mob, comp, 'base', reds)
    sc['distance'] = dist
    if mode:
        sc['blue']['fireMode'] = mode
    sc['tags'] = [t for t in sc['tags'] if not t.startswith('resp:')] + ['food:pack', 'off:morale', 'lab:C',
                                                                          'family:fuego'] + list(extra) + \
        ([f'redHand:{hand}'] if hand else [])
    sc['minutes'] = 3
    return sc


def gen_night37(seeds=8):
    d = load(); new = []; presets = {}

    def add(preset, sc, note, n=seeds, minutes=3):
        sc['note'] = note; new.append(sc)
        presets.setdefault(preset, {'scenarios': [], 'seeds': n, 'minutes': minutes})['scenarios'].append(sc['id'])

    # A1 confirmación (lanzar con otra semilla base, 1001)
    for c in ('linea', 'arco', 'lineascutum'):
        for resp, dist, mode in (('base', 30, None), ('volea60', 60, 'VOLLEY')):
            add('t37-fuego-confirma', _gun(f't37-confirma-pax16-{c}-{resp}', 'pillager', 'scguns:pax', c, 16, dist, mode),
                f'Confirmación: 16 saqueadores con Pax contra {c}, {resp}', n=20)
    # A2 distancia de apertura y modo
    for c in ('linea', 'arco'):
        for dist in (40, 50, 60, 70, 80):
            add('t37-fuego-distancia', _gun(f't37-dist-pax16-{c}-volea{dist}', 'pillager', 'scguns:pax', c, 16, dist, 'VOLLEY'),
                f'Distancia: 16 Pax contra {c}, volea empezando a {dist}')
        add('t37-fuego-distancia', _gun(f't37-dist-pax16-{c}-normal60', 'pillager', 'scguns:pax', c, 16, 60, None),
            f'Distancia sin volea: 16 Pax contra {c}, fuego normal empezando a 60')
    # A3 escala y otros pistoleros
    for reds in (24, 32):
        for c in ('linea', 'lineascutum'):
            add('t37-fuego-escala', _gun(f't37-escala-pax{reds}-{c}-volea60', 'pillager', 'scguns:pax', c, reds, 60, 'VOLLEY'),
                f'Escala: {reds} Pax contra 8 guardias {c}, volea a 60')
    for mob, hand, reds in (('scguns:hornlin', '', 8), ('vindicator', 'scguns:callwell', 16), ('piglin', 'scguns:winnie', 8)):
        nm = mob.split(':')[-1]
        for c in ('linea', 'escudo', 'arco'):
            for resp, dist, mode in (('base', 30, None), ('volea60', 60, 'VOLLEY')):
                if c == 'escudo' and resp == 'volea60':
                    continue
                add('t37-fuego-otros', _gun(f't37-otros-{nm}{reds}-{c}-{resp}', mob, hand, c, reds, dist, mode),
                    f'Pistoleros: {reds} {mob}{" con " + hand if hand else ""} contra {c}, {resp}', n=6)

    # B fuego coordinado
    for fname, ftags in FIRE_TAGS.items():
        for mob, reds in (('zombie', 24), ('skeleton', 16)):
            for c in ('arco', 'linea'):
                sc = scenario(f't38-coord-{mob}{reds}-{c}-{fname}', mob, c, 'base', reds)
                sc['tags'] += ['food:pack', 'off:morale', 'lab:C'] + ftags
                add('t38-coord-hordas', sc, f'Fuego coordinado {fname}: {reds} {mob} contra {c}')
        for c in ('linea', 'arco'):
            add('t38-coord-pax', _gun(f't38-coord-pax16-{c}-volea60-{fname}', 'pillager', 'scguns:pax', c, 16, 60, 'VOLLEY',
                                      ftags), f'Fuego coordinado {fname}: 16 Pax contra {c}, volea a 60')
        sc = scenario(f't38-coord-muneco-arco-g8-{fname}', 'zombie', 'arco', 'base', 1)
        sc['distance'] = 12; sc['minutes'] = 2
        sc['tags'] += ['lab:A', 'dummy', DUMMY_NBT, 'off:morale'] + ftags
        add('t38-coord-jefes', sc, f'Muñeco, 8 arqueros, {fname}', n=6, minutes=4)
        for name, kind, nbt, tier in (('dragonadulto', 'iceandfire:fire_dragon', '{AgeTicks:1440000}', []),
                                      ('ignis', 'cataclysm:ignis', '', ['tier:netherite+']),
                                      ('harbinger', 'cataclysm:the_harbinger', '', ['tier:netherite+'])):
            sc = scenario(f't38-coord-{name}-g8-{fname}', kind, 'linea', 'base', 1)
            sc['blue'] = {'kind': 'guard', 'count': 8, 'role': 'mix:shield=1,archer=1', 'rank': 1}
            sc['distance'] = 36; sc['minutes'] = 4
            sc['tags'] += ['food:pack', 'off:morale', 'lab:D'] + tier + ftags + ([f'redNbt:{nbt}'] if nbt else [])
            add('t38-coord-jefes', sc, f'Fuego coordinado {fname}: 8 guardias contra {name}', n=6, minutes=4)

    # C retirada
    for dname, nbt in (('joven', '{AgeTicks:720000}'), ('adulto', '{AgeTicks:1440000}')):
        for nd in (1, 3, 5):
            for c, mounted in (('linea', False), ('cab', True)):
                for resp, tags in (('pelear', []), ('retirarse', ['instruction:RETIRARSE'])):
                    sc = scenario(f't39-retirada-{dname}x{nd}-{c}-{resp}', 'iceandfire:fire_dragon', c, 'base', nd)
                    sc['distance'] = 40; sc['minutes'] = 2
                    sc['tags'] += ['food:pack', 'off:morale', 'lab:D', 'measuredist', f'redNbt:{nbt}'] + tags
                    add('t39-retirada', sc, f'Retirada: 8 guardias {c} contra {nd} dragón(es) {dname}, {resp}',
                        n=6, minutes=2)

    # D techo del cerebro
    for name, kind, sizes in (('tremorzilla', 'alexscaves:tremorzilla', (16, 32)), ('ignis', 'cataclysm:ignis', (4, 8))):
        for n in sizes:
            for brain, tags in (('rally', []), ('oraculo', ['oracle:all']), ('sincro', ['fire:sync'])):
                sc = scenario(f't40-techo-{name}-g{n}-{brain}', kind, 'linea', 'base', 1)
                sc['blue'] = {'kind': 'guard', 'count': n, 'role': 'mix:shield=1,archer=1', 'rank': 1}
                sc['distance'] = 36; sc['minutes'] = 4
                sc['tags'] += ['food:pack', 'off:morale', 'lab:A', 'tier:netherite+'] + tags
                add('t40-techo', sc, f'Techo del cerebro: {n} guardias netherita contra {name}, {brain}', n=5, minutes=4)

    for pre in ('t37-', 't38-', 't39-', 't40-'):
        replace_round(d, pre, [x for x in new if x['id'].startswith(pre)], {k: v for k, v in presets.items() if k.startswith(pre)})
    save(d)
    for k, v in presets.items():
        print(k, len(v['scenarios']), 'escenarios x', v['seeds'], '=', len(v['scenarios']) * v['seeds'])


# Ronda 41 (noche 2026-11-11): la regla "mantener distancia contra armas de fuego" (FieldManual.standOff, config
# standOffVsGuns) puesta por defecto tras las rondas 36-37; se mide contra la misma pelea sin ella (off:standoff),
# empezando a 30 bloques como cualquier encuentro del juego.
def gen_standoff41(seeds=10):
    d = load(); new = []; presets = {}
    for mob, hand, reds in (('pillager', 'scguns:pax', 16), ('pillager', 'scguns:pax', 32), ('vindicator', 'scguns:callwell', 16),
                            ('scguns:redcoat', '', 16), ('skeleton', '', 16)):
        nm = mob.split(':')[-1] + (hand.split(':')[-1] if hand else '')
        for c in ('linea', 'arco', 'lineascutum', 'escudo'):
            for regla, tags in (('regla', []), ('sinregla', ['off:standoff'])):
                sc = _gun(f't41-distancia-{nm}{reds}-{c}-{regla}', mob, hand, c, reds, 30, None, tags)
                sc['note'] = f'Regla de distancia: {reds} {mob}{" con " + hand if hand else ""} contra {c}, {regla}'
                new.append(sc)
                presets.setdefault(f't41-distancia-{nm}{reds}', {'scenarios': [], 'seeds': seeds, 'minutes': 3})['scenarios'].append(sc['id'])
    replace_round(d, 't41-', new, presets); save(d)
    for k, v in presets.items():
        print(k, len(v['scenarios']) * v['seeds'])


# Ronda 42 (noche 2026-11-11): la tabla "cuántos guardias hacen falta" (ronda 35) repetida con fuego sincronizado
# (fire:sync: esperar a que termine la invulnerabilidad del blanco en vez de gastar la flecha). Mismos escenarios,
# mismas semillas: cambia solo la etiqueta.
def gen_numbers42(seeds=5):
    d = load(); new = []; presets = {}
    for sc0 in d['scenarios']:
        if not sc0['id'].startswith('t35-numeros-'):
            continue
        sc = json.loads(json.dumps(sc0)); sc['id'] = sc0['id'].replace('t35-', 't42-') + '-sincro'
        sc['tags'].append('fire:sync'); sc['note'] += ', fuego sincronizado'
        new.append(sc)
        name = sc0['id'].split('-')[2]
        presets.setdefault(f't42-numeros-{name}', {'scenarios': [], 'seeds': seeds, 'minutes': 4})['scenarios'].append(sc['id'])
    replace_round(d, 't42-', new, presets); save(d)
    print(','.join(presets))


# Ronda 43 (noche 2026-11-11): el fuego coordinado donde los guardias pierden: los techos de la ronda 24 (zombis,
# esqueletos y fantasmas en masa) y el punto de quiebre de la ronda 10 (olas grandes). Base y sincro en el mismo lote.
def gen_coordceiling43(seeds=8):
    d = load(); new = []; presets = {}
    by = {x['id']: x for x in d['scenarios']}
    groups = {'t43-coord-techo-zombie': [i for i in by if i.startswith('t24-techo-zombie-') and '-base-' in i],
              't43-coord-techo-skeleton': [i for i in by if i.startswith('t24-techo-skeleton-') and '-base-' in i],
              't43-coord-techo-phantom': [i for i in by if i.startswith('t24-techo-phantom-') and '-base-' in i],
              't43-coord-quiebre': [i for i in by if i.startswith('t10-quiebre-')]}
    for pre, ids in groups.items():
        for sid0 in ids:
            for fname, tags in (('base', []), ('sincro', ['fire:sync'])):
                sc = json.loads(json.dumps(by[sid0])); sc['id'] = 't43-' + sid0[4:] + '-' + fname
                sc['tags'] = sc['tags'] + tags; sc['note'] = sc.get('note', '') + f', fuego {fname}'
                new.append(sc)
                presets.setdefault(pre, {'scenarios': [], 'seeds': seeds if 'quiebre' not in pre else 6,
                                         'minutes': 12 if 'quiebre' in pre else 3})['scenarios'].append(sc['id'])
    replace_round(d, 't43-', new, presets); save(d)
    print(','.join(presets))


# Ronda 44 (2026-11-11, David: "hay peleas que perderé; una retirada exitosa es importante, con tanta supervivencia como
# sea posible"): la retirada nueva (RETREAT_FIGHTING: nunca deja de pelear, retrocede por saltos) contra la vieja
# (retreat:old) y contra pelear, en peleas que no se pueden ganar o casi.
RETREAT44 = {  # nombre -> (mob, NBT, cantidad)
    'joven3': ('iceandfire:fire_dragon', '{AgeTicks:720000}', 3),
    'joven5': ('iceandfire:fire_dragon', '{AgeTicks:720000}', 5),
    'adulto1': ('iceandfire:fire_dragon', '{AgeTicks:1440000}', 1),
    'adulto3': ('iceandfire:fire_dragon', '{AgeTicks:1440000}', 3),
    'vindicadores32': ('vindicator', '', 32),
}


def gen_retreat44(seeds=6):
    d = load(); new = []; presets = {}
    for name, (mob, nbt, n) in RETREAT44.items():
        for c in ('linea', 'arco', 'cab'):
            for resp, tags in (('pelear', []), ('vieja', ['instruction:RETIRARSE', 'retreat:old']),
                               ('nueva', ['instruction:RETIRARSE'])):
                sc = scenario(f't44-retirada-{name}-{c}-{resp}', mob, c, 'base', n)
                sc['distance'] = 40; sc['minutes'] = 2
                sc['tags'] += ['food:pack', 'off:morale', 'lab:D', 'measuredist'] + tags + ([f'redNbt:{nbt}'] if nbt else [])
                sc['note'] = f'Retirada: 8 guardias {c} contra {n} {name}, {resp}'
                new.append(sc)
                presets.setdefault(f't44-retirada-{name}', {'scenarios': [], 'seeds': seeds, 'minutes': 2})['scenarios'].append(sc['id'])
    replace_round(d, 't44-', new, presets); save(d)
    print(','.join(presets))


# Ronda 45 (2026-11-11, David: "alejarse con fuego directo y a la distancia correcta; volea solo cuando sea efectiva,
# p. ej. a caballo"): distancia fija 48-56 con tiro largo (la regla de la ronda 41) contra distancia aprendida en batalla
# (standoff:adaptive: empieza a 36, +4 por bala recibida, -1 cada 2 s sin balas; fuego directo dentro del alcance del arco)
# y contra sin regla; también a caballo.
def gen_standoff45(seeds=8):
    d = load(); new = []; presets = {}
    for mob, hand, reds in (('pillager', 'scguns:pax', 16), ('pillager', 'scguns:pax', 32), ('vindicator', 'scguns:callwell', 16)):
        nm = mob + hand.split(':')[-1] + str(reds)
        for c in ('arco', 'linea', 'lineascutum', 'cab'):
            for regla, tags in (('fija', ['standoff:fixed']), ('aprendida', ['standoff:adaptive']), ('sinregla', ['off:standoff'])):
                sc = _gun(f't45-distancia-{nm}-{c}-{regla}', mob, hand, c, reds, 30, None, tags)
                sc['note'] = f'Distancia {regla}: {reds} {mob} con {hand} contra {c}'
                new.append(sc)
                presets.setdefault(f't45-distancia-{nm}', {'scenarios': [], 'seeds': seeds, 'minutes': 3})['scenarios'].append(sc['id'])
    replace_round(d, 't45-', new, presets); save(d)
    print(','.join(presets))


# Ronda 46 = ficha F2 de la cola (claude/RALLY_COLA_POR_MODELO.md, diseño de Fable): caballería, ¿cuerpo o táctica?
# n = 30 por brazo, semillas pareadas (mismo lote de semillas en todos los brazos).
F2_ARMS = {  # brazo -> (rol azul, etiquetas)
    'a-base': ('mix:melee@m=4,archer@m=4', []),
    'b-apie': ('mix:melee=4,archer=4', []),
    'c-caballoinmortal': ('mix:melee@m=4,archer@m=4', ['mount:invulnerable']),
    'd-soloarqueros': ('mix:archer@m=1', []),
    'e-quietos48': ('mix:melee@m=4,archer@m=4', ['rider:standoff']),
    'f-kite': ('mix:melee@m=4,archer@m=4', ['rider:kite']),
    'g-arqueroskite': ('mix:archer@m=1', ['rider:kite']),
}


def gen_cavalry46(seeds=30):
    d = load(); new = []; presets = {}
    for ename, (mob, hand, reds) in {'pax16': ('pillager', 'scguns:pax', 16), 'vindicadores32': ('vindicator', '', 32)}.items():
        for arm, (role, tags) in F2_ARMS.items():
            sc = _gun(f't46-caballeria-{ename}-{arm}', mob, hand, 'cab', reds, 30, None, tags + ['lab:A'])
            sc['blue']['role'] = role
            sc['note'] = f'F2 caballería: 8 guardias ({arm}) contra {reds} {mob}{" con " + hand if hand else ""}'
            new.append(sc)
            half = 'ad' if arm[0] in 'abcd' else 'eg'
            presets.setdefault(f't46-caballeria-{ename}-{half}', {'scenarios': [], 'seeds': seeds, 'minutes': 3})['scenarios'].append(sc['id'])
    replace_round(d, 't46-', new, presets); save(d)
    print(','.join(presets))


# Ronda 47 = ficha F1 de la cola: tabla de atracción por tipo de mob (n = 10 por mob).
ATTR47 = {
    'vanilla1': ['zombie', 'husk', 'skeleton', 'stray', 'spider', 'wither_skeleton'],
    'vanilla2': ['pillager', 'vindicator', 'piglin', 'piglin_brute', 'ravager', 'witch', 'blaze', 'enderman'],
    'grandes': ['iceandfire:fire_dragon', 'cataclysm:ignis', 'cataclysm:the_harbinger', 'cataclysm:netherite_monstrosity',
                'cataclysm:ender_guardian', 'alexscaves:tremorzilla'],
}


def gen_attraction47(seeds=10):
    d = load(); new = []; presets = {}
    for grp, mobs in ATTR47.items():
        for mob in mobs:
            nm = mob.split(':')[-1]
            sc = scenario(f't47-atraccion-{nm}', mob, 'arco', 'base', 1)
            sc['blue']['count'] = 2
            sc['distance'] = 16; sc['minutes'] = 1
            sc['tags'] += ['probe:attraction', 'off:morale', 'lab:A'] + (['redNbt:{AgeTicks:720000}'] if 'dragon' in mob else []) \
                + (['redHand:scguns:pax'] if mob == 'pillager' else [])
            sc['note'] = f'F1 atracción: {mob}'
            new.append(sc)
            presets.setdefault(f't47-atraccion-{grp}', {'scenarios': [], 'seeds': seeds, 'minutes': 1})['scenarios'].append(sc['id'])
    replace_round(d, 't47-', new, presets); save(d)
    print(','.join(presets))


# Ronda 48 (2026-11-11, norma aprobada por David: n = 30 por brazo, semillas pareadas, para todo valor por defecto):
# reconfirmar los tres valores por defecto de hoy, decididos con n = 6-20, y la distancia contra pistoleros también en
# terreno con obstáculos (Fable: "48-56 puede ser un efecto de la arena").
def gen_confirm48(seeds=30):
    d = load(); new = []; presets = {}

    def add(preset, sc):
        new.append(sc)
        presets.setdefault(preset, {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})['scenarios'].append(sc['id'])

    for mob, hand, reds in (('pillager', 'scguns:pax', 16), ('pillager', 'scguns:pax', 32), ('vindicator', 'scguns:callwell', 16)):
        nm = mob + hand.split(':')[-1] + str(reds)
        for terr in ('flat', 'village', 'forest'):
            for c in ('arco', 'linea', 'lineascutum'):
                for regla, tags in (('regla', []), ('sinregla', ['off:standoff'])):
                    sc = _gun(f't48-distancia-{nm}-{terr}-{c}-{regla}', mob, hand, c, reds, 30, None, tags)
                    sc['terrain'] = terr
                    sc['note'] = f'Confirmación distancia ({terr}): {reds} {mob} con {hand} contra {c}, {regla}'
                    add(f't48-distancia-{nm}-{terr}', sc)
    by = {x['id']: x for x in d['scenarios']}
    for sid0 in ('t43-techo-skeleton-arco-base-r95-base', 't43-techo-zombie-linea-base-r75-base',
                 't43-techo-skeleton-arco-base-r68-base', 't38-coord-muneco-arco-g8-base', 't38-coord-ignis-g8-base'):
        for fname, tags in (('sincro', []), ('sinsincro', ['fire:off'])):
            sc = json.loads(json.dumps(by[sid0])); sc['id'] = 't48-sincro-' + sid0[4:] + '-' + fname
            sc['tags'] = [t for t in sc['tags'] if not t.startswith('fire:')] + tags
            add('t48-sincro-' + sid0.split('-')[2], sc)
    for sid0 in [i for i in by if i.startswith('t44-retirada-') and i.split('-')[2] in ('joven5', 'adulto1', 'vindicadores32')
                 and i.split('-')[3] in ('linea', 'cab')]:
        sc = json.loads(json.dumps(by[sid0])); sc['id'] = 't48-' + sid0[4:]
        add('t48-retirada-' + sid0.split('-')[2], sc)
    replace_round(d, 't48-', new, presets); save(d)
    for k, v in presets.items():
        print(k, len(v['scenarios']) * v['seeds'])


# Ronda 49 (2026-11-11): la regla de jinete "kite" (F2 brazo f) contra la de hoy, en más enemigos, n = 30, otra semilla.
def gen_rider49(seeds=30):
    d = load(); new = []; presets = {}
    for ename, (mob, hand, reds) in {'pax16': ('pillager', 'scguns:pax', 16), 'pax32': ('pillager', 'scguns:pax', 32),
                                     'callwell16': ('vindicator', 'scguns:callwell', 16), 'vindicadores32': ('vindicator', '', 32),
                                     'zombis40': ('zombie', '', 40), 'esqueletos16': ('skeleton', '', 16)}.items():
        for arm, tags in (('hoy', []), ('kite', ['rider:kite'])):
            sc = _gun(f't49-jinete-{ename}-{arm}', mob, hand, 'cab', reds, 30, None, tags)
            sc['note'] = f'Regla de jinete {arm}: caballería contra {reds} {mob}{" con " + hand if hand else ""}'
            new.append(sc)
            presets.setdefault(f't49-jinete-{ename}', {'scenarios': [], 'seeds': seeds, 'minutes': 3})['scenarios'].append(sc['id'])
    replace_round(d, 't49-', new, presets); save(d)
    print(','.join(presets))


# Ronda 50 = F2b (David 2026-11-12: "optimizar las monturas es sumamente relevante"): qué mantiene vivo al caballo.
# Con la regla de jinete por defecto (riderKite). n = 30, semillas pareadas.
HORSE50 = {
    '1-sinarmadura': [],
    '2-hierro': ['horseArmor:iron'],
    '3-diamante': ['horseArmor:diamond'],
    '4-superarmadura': ['horseArmor:diamond', 'horseArmorPts:9', 'horseToughness:8'],  # ~ netherita: 20 de armadura, 8 de dureza
    '5-vida50': ['horseHealth:50'],
    '6-diamantevida50': ['horseArmor:diamond', 'horseHealth:50'],
    '7-escudofrontal': ['horse:frontShield'],
    '8-inmortal': ['mount:invulnerable'],
}


def gen_horse50(seeds=30):
    d = load(); new = []; presets = {}
    for ename, (mob, hand, reds) in {'pax16': ('pillager', 'scguns:pax', 16), 'pax32': ('pillager', 'scguns:pax', 32),
                                     'vindicadores32': ('vindicator', '', 32)}.items():
        for cname, role in (('mixta', 'mix:melee@m=4,archer@m=4'), ('arqueros', 'mix:archer@m=1')):
            for arm, tags in HORSE50.items():
                sc = _gun(f't50-caballo-{ename}-{cname}-{arm}', mob, hand, 'cab', reds, 30, None, tags + ['lab:A'])
                sc['blue']['role'] = role
                sc['note'] = f'F2b caballo ({arm}): 8 jinetes {cname} contra {reds} {mob}{" con " + hand if hand else ""}'
                new.append(sc)
                presets.setdefault(f't50-caballo-{ename}-{cname}', {'scenarios': [], 'seeds': seeds, 'minutes': 3})['scenarios'].append(sc['id'])
    replace_round(d, 't50-', new, presets); save(d)
    print(','.join(presets))


# Ronda 51 = F2c: los jinetes con espada. Hoy cargan y se quedan dentro; "golpear y salir" (melee:hitrun) carga, golpea,
# sale 12 bloques 1,5 s y vuelve. Mixta 4 espadas + 4 arcos, y 8 espadas montadas. n = 30.
def gen_melee51(seeds=30):
    d = load(); new = []; presets = {}
    for ename, (mob, hand, reds) in {'vindicadores32': ('vindicator', '', 32), 'zombis40': ('zombie', '', 40),
                                     'pax16': ('pillager', 'scguns:pax', 16), 'esqueletos16': ('skeleton', '', 16)}.items():
        for cname, role in (('mixta', 'mix:melee@m=4,archer@m=4'), ('espadas', 'mix:melee@m=1')):
            for arm, tags in (('hoy', []), ('golpearysalir', ['melee:hitrun'])):
                sc = _gun(f't51-espadas-{ename}-{cname}-{arm}', mob, hand, 'cab', reds, 30, None, tags)
                sc['blue']['role'] = role
                sc['note'] = f'F2c jinetes con espada ({arm}): {cname} contra {reds} {mob}'
                new.append(sc)
                presets.setdefault(f't51-espadas-{ename}', {'scenarios': [], 'seeds': seeds, 'minutes': 3})['scenarios'].append(sc['id'])
    replace_round(d, 't51-', new, presets); save(d)
    print(','.join(presets))


# Ronda 52 = F5 (cola de Fable; David: "hay peleas que perderé, una retirada exitosa es importante"): laboratorio de
# escape real. Arena de 160 sin estorbos, refugio 50 bloques detrás de los azules; la orden llega a los 10 s de pelea.
# Brazos: pelear / retirada que pelea hacia el refugio / huida al refugio sin pelear. Métricas: % vivos, % en el refugio,
# % fuera de contacto (ningún enemigo los tiene de blanco) al final, segundos hasta llegar. n = 30.
ESCAPE52 = {  # nombre -> (mob, NBT, cantidad)
    'vindicadores80': ('vindicator', '', 80),   # v2: enemigos de tierra que no se pueden ganar
    'devastadores8': ('ravager', '', 8),
    'zombis40': ('zombie', '', 40),
    'vindicadores32': ('vindicator', '', 32),
    'devastadores4': ('ravager', '', 4),
    'dragonesjovenes3': ('iceandfire:fire_dragon', '{AgeTicks:720000}', 3),
    'dragonesadultos3': ('iceandfire:fire_dragon', '{AgeTicks:1440000}', 3),
}


def gen_escape52(seeds=30):
    d = load(); new = []; presets = {}
    for name, (mob, nbt, n) in ESCAPE52.items():
        for c in ('linea', 'arco', 'cab'):
            for arm, tags in (('pelear', []), ('retirada', ['instruction:RETIRARSE', 'instructionAt:10']),
                              ('huida', ['instruction:RETIRARSE', 'instructionAt:10', 'retreat:flee'])):
                sc = scenario(f't52-escape-{name}-{c}-{arm}', mob, c, 'base', n)
                sc['distance'] = 30; sc['minutes'] = 2
                sc['tags'] += ['food:pack', 'off:morale', 'lab:D', 'measuredist', 'arena:160', 'refuge:50'] + tags \
                    + ([f'redNbt:{nbt}'] if nbt else [])
                sc['note'] = f'F5 escape: 8 guardias {c} contra {n} {name}, {arm}; refugio a 50'
                new.append(sc)
                presets.setdefault(f't52-escape-{name}', {'scenarios': [], 'seeds': seeds, 'minutes': 2})['scenarios'].append(sc['id'])
    replace_round(d, 't52-', new, presets); save(d)
    print(','.join(presets))


# Ronda 53 = F9: pistoleros entre casas. En la aldea la regla de distancia salvaba a todos pero no remataba (ronda 48).
# Brazo nuevo: soltar la distancia cuando no hay línea de visión (standoff:losRelease) para ir a buscarla. n = 30.
def gen_village53(seeds=30):
    d = load(); new = []; presets = {}
    for mob, hand, reds in (('pillager', 'scguns:pax', 16), ('pillager', 'scguns:pax', 32), ('vindicator', 'scguns:callwell', 16)):
        nm = mob + hand.split(':')[-1] + str(reds)
        for c in ('arco', 'linea', 'lineascutum'):
            for arm, tags in (('regla', []), ('sinregla', ['off:standoff']), ('buscarvista', ['standoff:losRelease'])):
                sc = _gun(f't53-aldea-{nm}-{c}-{arm}', mob, hand, c, reds, 30, None, tags)
                sc['terrain'] = 'village'
                sc['note'] = f'F9 aldea: {reds} {mob} con {hand} contra {c}, {arm}'
                new.append(sc)
                presets.setdefault(f't53-aldea-{nm}', {'scenarios': [], 'seeds': seeds, 'minutes': 3})['scenarios'].append(sc['id'])
    replace_round(d, 't53-', new, presets); save(d)
    print(','.join(presets))


# Ronda 54 = F11, laboratorio de estrategias reales (David 2026-11-13): tácticas históricas traducidas a Minecraft y
# medidas contra la base. Ver docs/LAB_ESTRATEGIAS_REALES.md. n = 30.
#  supresion: arcos con Retroceso II (la "artillería" frena el avance cuerpo a cuerpo).
#  pinza (Cannas): instrucción FLANQUEAR frente a mantener la línea y frente a la base.
def gen_realstrat54(seeds=30):
    d = load(); new = []; presets = {}
    for ename, mob, reds in (('zombis60', 'zombie', 60), ('vindicadores32', 'vindicator', 32), ('devastadores4', 'ravager', 4)):
        for c in ('arco', 'linea'):
            for arm, tags in (('base', []), ('retroceso', ['ench:punch'])):
                sc = scenario(f't54-supresion-{ename}-{c}-{arm}', mob, c, 'base', reds)
                sc['tags'] += ['food:pack', 'off:morale', 'lab:C', 'family:estrategiasreales'] + tags
                sc['minutes'] = 3
                sc['note'] = f'F11 supresión: {reds} {mob} contra {c}, {arm}'
                new.append(sc)
                presets.setdefault(f't54-supresion-{ename}', {'scenarios': [], 'seeds': seeds, 'minutes': 3})['scenarios'].append(sc['id'])
    for ename, mob, hand, reds in (('zombis40', 'zombie', '', 40), ('vindicadores32', 'vindicator', '', 32), ('pax16', 'pillager', 'scguns:pax', 16)):
        for c in ('linea', 'cab'):
            for arm, tags in (('base', []), ('mantener', ['instruction:MANTENER_LINEA']), ('pinza', ['instruction:FLANQUEAR'])):
                sc = scenario(f't54-pinza-{ename}-{c}-{arm}', mob, c, 'base', reds)
                sc['tags'] += ['food:pack', 'off:morale', 'lab:C', 'family:estrategiasreales'] + tags + ([f'redHand:{hand}'] if hand else [])
                sc['blue']['count'] = 16
                sc['tags'].append('unit:4')
                sc['minutes'] = 3
                sc['note'] = f'F11 pinza (Cannas): 16 guardias {c} contra {reds} {mob}, {arm}'
                new.append(sc)
                presets.setdefault(f't54-pinza-{ename}', {'scenarios': [], 'seeds': seeds, 'minutes': 3})['scenarios'].append(sc['id'])
    replace_round(d, 't54-', new, presets); save(d)
    print(','.join(presets))


# Ronda 55 = F15 (F5 v3 paso 1): caballos de relevo. 8 guardias de línea contra 32 vindicadores (ronda 52 v2: pelear 50 %
# vivos, huida 26 %), refugio a 50, orden a los 10 s. Brazos: pelear / huida a pie / huida con relay:8:20 (8 caballos
# mansos y ensillados sin jinete 20 bloques detrás de azul; un guardia a pie que huye y pasa a <= 12 monta). n = 30.
def gen_relay55(seeds=30):
    d = load(); new = []; presets = {}
    flee = ['instruction:RETIRARSE', 'instructionAt:10', 'retreat:flee']
    for arm, tags in (('pelear', []), ('huida', flee), ('relevo', flee + ['relay:8:20'])):
        sc = scenario(f't55-relevo-vindicadores32-linea-{arm}', 'vindicator', 'linea', 'base', 32)
        sc['distance'] = 30; sc['minutes'] = 2
        sc['tags'] += ['food:pack', 'off:morale', 'lab:D', 'measuredist', 'arena:160', 'refuge:50'] + tags
        sc['note'] = f'F15 relevos: 8 guardias linea contra 32 vindicadores, {arm}; refugio a 50'
        new.append(sc)
        presets.setdefault('t55-relevo-vindicadores32', {'scenarios': [], 'seeds': seeds, 'minutes': 2})['scenarios'].append(sc['id'])
    replace_round(d, 't55-', new, presets); save(d)
    print(','.join(presets))


# Ronda 55b = F15b: relevo sin carga. Mismo montaje que la ronda 55; el brazo de relevo lleva ademas relayNoCharge (un
# guardia montado por relevo, con la huida activa y la orden dada, suelta el blanco y el conductor lo lleva a su puesto
# de FALLBACK sin cargar). Brazos pelear / huida / relevo sin carga. n = 30, seed 5501 (las semillas de la ronda 55).
def gen_relay55b(seeds=30):
    d = load(); new = []; presets = {}
    flee = ['instruction:RETIRARSE', 'instructionAt:10', 'retreat:flee']
    for arm, tags in (('pelear', []), ('huida', flee), ('relevonocarga', flee + ['relay:8:20', 'relayNoCharge'])):
        sc = scenario(f't55b-relevo-vindicadores32-linea-{arm}', 'vindicator', 'linea', 'base', 32)
        sc['distance'] = 30; sc['minutes'] = 2
        sc['tags'] += ['food:pack', 'off:morale', 'lab:D', 'measuredist', 'arena:160', 'refuge:50'] + tags
        sc['note'] = f'F15b relevo sin carga: 8 guardias linea contra 32 vindicadores, {arm}; refugio a 50'
        new.append(sc)
        presets.setdefault('t55b-relevo-vindicadores32', {'scenarios': [], 'seeds': seeds, 'minutes': 2})['scenarios'].append(sc['id'])
    replace_round(d, 't55b-', new, presets); save(d)
    print(','.join(presets))


# Ronda 56 = F16 (F12 paso 1): instrucciones por unidad (unitInstr). 16 guardias de línea (2 escudos + 2 arqueros por
# unidad) en 4 unidades de 4 contra 32 vindicadores. Brazos: (a) todos MANTENER_LINEA; (b) U1-U2 RETIRARSE a los 15 s,
# U3-U4 MANTENER_LINEA; (c) U1-U2 MANTENER_LINEA, U3-U4 ESPERAR y FLANQUEAR a los 20 s. Exploración: n = 8, seed 5601.
def gen_units56(seeds=8):
    d = load(); new = []; presets = {}
    hold = 'MANTENER_LINEA'
    arms = (('todos', f'U1={hold}@0,U2={hold}@0,U3={hold}@0,U4={hold}@0'),
            ('retira12', f'U1=RETIRARSE@15,U2=RETIRARSE@15,U3={hold}@0,U4={hold}@0'),
            ('flanco34', f'U1={hold}@0,U2={hold}@0,U3=ESPERAR@0,U3=FLANQUEAR@20,U4=ESPERAR@0,U4=FLANQUEAR@20'))
    for arm, spec in arms:
        sc = scenario(f't56-unidades-vindicadores32-linea-{arm}', 'vindicator', 'linea', 'base', 32)
        sc['blue']['count'] = 16; sc['blue']['role'] = 'mix:shield=2,archer=2'
        sc['distance'] = 30; sc['minutes'] = 2
        sc['tags'] += ['food:pack', 'off:morale', 'lab:D', 'measuredist', 'arena:160', 'unit:4',
                       f'instruction:{hold}', 'unitInstr:' + spec]
        sc['note'] = f'F16 instrucciones por unidad: 16 linea en 4 unidades contra 32 vindicadores, {arm}'
        new.append(sc)
        presets.setdefault('t56-unidades-vindicadores32', {'scenarios': [], 'seeds': seeds, 'minutes': 2})['scenarios'].append(sc['id'])
    replace_round(d, 't56-', new, presets); save(d)
    print(','.join(presets))


# Ronda 56b = F16b: cerrar la capacidad unitInstr. Mismo montaje que la ronda 56, solo el brazo (b) con RETIRARSE a los
# 5 s (a los 15 s el lote ya había terminado). n = 8, seed 5601 (mismas semillas que la ronda 56).
def gen_units56b(seeds=8):
    d = load(); new = []; presets = {}
    hold = 'MANTENER_LINEA'
    spec = f'U1=RETIRARSE@5,U2=RETIRARSE@5,U3={hold}@0,U4={hold}@0'
    sc = scenario('t56b-unidades-vindicadores32-linea-retira12', 'vindicator', 'linea', 'base', 32)
    sc['blue']['count'] = 16; sc['blue']['role'] = 'mix:shield=2,archer=2'
    sc['distance'] = 30; sc['minutes'] = 2
    sc['tags'] += ['food:pack', 'off:morale', 'lab:D', 'measuredist', 'arena:160', 'unit:4',
                   f'instruction:{hold}', 'unitInstr:' + spec]
    sc['note'] = 'F16b retirada por unidad: 16 linea en 4 unidades contra 32 vindicadores, U1-U2 RETIRARSE@5'
    new.append(sc)
    presets['t56b-retira-vindicadores32'] = {'scenarios': [sc['id']], 'seeds': seeds, 'minutes': 2}
    replace_round(d, 't56b-', new, presets); save(d)
    print(','.join(presets))


# Ronda 57 = F17: calibrar la horda para el paso 2 de F12. Control del paso 2 (todos MANTENER_LINEA, 16 linea en
# unit:4, mix:shield=2,archer=2, montaje de la ronda 56) contra 48, 64 y 80 vindicadores. Exploración: n = 8, seed 5701.
def gen_horde57(seeds=8, sizes=(48, 64, 80)):
    d = load(); new = []; presets = {}
    hold = 'MANTENER_LINEA'
    spec = f'U1={hold}@0,U2={hold}@0,U3={hold}@0,U4={hold}@0'
    for reds in sizes:
        sc = scenario(f't57-horda-vindicadores{reds}-linea-todos', 'vindicator', 'linea', 'base', reds)
        sc['blue']['count'] = 16; sc['blue']['role'] = 'mix:shield=2,archer=2'
        sc['distance'] = 30; sc['minutes'] = 2
        sc['tags'] += ['food:pack', 'off:morale', 'lab:D', 'measuredist', 'arena:160', 'unit:4',
                       f'instruction:{hold}', 'unitInstr:' + spec]
        sc['note'] = f'F17 calibrar horda: 16 linea en 4 unidades, todos MANTENER_LINEA, contra {reds} vindicadores'
        new.append(sc)
        presets.setdefault('t57-horda-vindicadores', {'scenarios': [], 'seeds': seeds, 'minutes': 2})['scenarios'].append(sc['id'])
    replace_round(d, 't57-', new, presets); save(d)
    print(','.join(presets))


# Ronda 58 (F18, 2026-11-15): Ignis, ¿dónde se pierde el daño? Misma pelea que dio el 44 % de O6 (t38-coord-ignis-g8-base:
# 8 guardias línea escudo+arco en netherita+, a 36, moral apagada; el fuego sincronizado ya va por defecto). Solo
# telemetría nueva (`ignis:*` en SimCombatStats); ninguna regla cambia.
def gen_ignis58(seeds=8):
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    sc = json.loads(json.dumps(by['t38-coord-ignis-g8-base']))
    sc['id'] = 't58-ignis-g8-telemetria'
    sc['note'] = 'F18: 8 guardias netherita+ contra Ignis, sumideros de daño (escudo, distancia, tope por segundo)'
    presets = {'t58-ignis-g8-telemetria': {'scenarios': [sc['id']], 'seeds': seeds, 'minutes': 4}}
    replace_round(d, 't58-', [sc], presets); save(d)
    print(','.join(presets))


# Ronda 60 (F20, 2026-11-15): O5, cifra de partida con n = 30 contra Tremorzilla. Misma pelea que la ronda 30
# (t30-gigante-tremorzilla-netheritamas: 16 guardias línea escudo+arco en netherita+, a 36) con la moral apagada
# (off:morale, como piden las pruebas de jefes desde la ronda 34). Ninguna regla cambia; solo lectura de SimCombatStats.
def gen_tremor60(seeds=30):
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    sc = json.loads(json.dumps(by['t30-gigante-tremorzilla-netheritamas']))
    sc['id'] = 't60-tremorzilla-g16-netheritamas'
    if 'off:morale' not in sc['tags']:
        sc['tags'].append('off:morale')
    sc['note'] = 'F20: 16 guardias netherita+ contra Tremorzilla, moral apagada, cifra de O5 con n = 30'
    presets = {'t60-tremorzilla-g16-netheritamas': {'scenarios': [sc['id']], 'seeds': seeds, 'minutes': 5}}
    replace_round(d, 't60-', [sc], presets); save(d)
    print(','.join(presets))


# Ronda 61 (F21, 2026-11-16): jefes sin moral, ¿qué composición? Copia exacta de t60 (Tremorzilla, 16) y t58 (Ignis, 8);
# solo cambia blue.role. mixRole reparte por proporción cíclica: 3:1 da 12 + 4 con 16 y 6 + 2 con 8; 1:3 da 2 + 6.
def gen_jefes61(seeds=30):
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    arms = [('t60-tremorzilla-g16-netheritamas', 't61-tremor-comp', 't61-tremor-',
             [('linea', 'mix:shield=1,archer=1'), ('escudos', 'shield'), ('espadas', 'melee'),
              ('3a1', 'mix:shield=3,archer=1')], 5),
            ('t58-ignis-g8-telemetria', 't61-ignis-comp', 't61-ignis-',
             [('linea', 'mix:shield=1,archer=1'), ('arcos', 'archer'), ('1a3', 'mix:shield=1,archer=3'),
              ('3a1', 'mix:shield=3,archer=1')], 4)]
    new, presets = [], {}
    for base, preset, prefix, roles, minutes in arms:
        for name, role in roles:
            sc = json.loads(json.dumps(by[base]))
            sc['id'] = prefix + name
            sc['blue']['role'] = role
            sc['note'] = f'F21: {base} con blue.role = {role} (moral apagada)'
            new.append(sc)
            presets.setdefault(preset, {'scenarios': [], 'seeds': seeds, 'minutes': minutes})['scenarios'].append(sc['id'])
    replace_round(d, 't61-', new, presets); save(d)
    print(','.join(presets))


def gen_jefes62(seeds=30):
    """F22: confirmación de F21 con semillas nuevas (copia exacta de los t61-*) y curva de equipo del muro de escudos."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    arms = [('t62-tremor-conf', 5, [('t62-tremor-linea', 't61-tremor-linea', None),
                                    ('t62-tremor-escudos', 't61-tremor-escudos', None),
                                    ('t62-tremor-escudos-netherita', 't61-tremor-escudos', 'tier:netherite'),
                                    ('t62-tremor-escudos-diamante', 't61-tremor-escudos', 'tier:diamond')]),
            ('t62-ignis-conf', 4, [('t62-ignis-linea', 't61-ignis-linea', None),
                                   ('t62-ignis-1a3', 't61-ignis-1a3', None),
                                   ('t62-ignis-arcos', 't61-ignis-arcos', None)])]
    new, presets = [], {}
    for preset, minutes, rows in arms:
        for sid, base, tier in rows:
            sc = json.loads(json.dumps(by[base]))
            sc['id'] = sid
            if tier:
                sc['tags'] = [tier if t.startswith('tier:') else t for t in sc['tags']]
            sc['note'] = f'F22: copia de {base}' + (f' cambiando solo la etiqueta de equipo a {tier}' if tier else '')
            new.append(sc)
            presets.setdefault(preset, {'scenarios': [], 'seeds': seeds, 'minutes': minutes})['scenarios'].append(sid)
    replace_round(d, 't62-', new, presets); save(d)
    print(','.join(presets))


def gen_o1_63(seeds=30):
    """F24 (O1): ¿el 57 % es el muro de la arena? Copias exactas de t48-distancia-pillagerpax32-flat-arco-regla cambiando
    solo la arena (96 por defecto / arena:160) y el modo de fuego (fire:sync = control, fire:spread, fire:off). El tamaño
    de arena se fija por lote (SimRunner: máximo de las etiquetas arena: del lote), por eso un preset por arena."""
    d = load()
    base = next(s for s in d['scenarios'] if s['id'] == 't48-distancia-pillagerpax32-flat-arco-regla')
    new, presets = [], {}
    for arena in (96, 160):
        preset = f't63-o1-arena{arena}'
        for fire in ('sync', 'spread', 'off'):
            sc = json.loads(json.dumps(base))
            sc['id'] = f't63-o1-a{arena}-{fire}'
            sc['tags'] += ['measuredist'] + ([] if fire == 'sync' else ['fire:' + fire]) + ([f'arena:{arena}'] if arena != 96 else [])
            sc['note'] = f'F24: copia de {base["id"]}, arena {arena}, fuego {fire}' + (' (control, sin etiqueta: valor del juego)' if fire == 'sync' else '')
            new.append(sc)
            presets.setdefault(preset, {'scenarios': [], 'seeds': seeds, 'minutes': base['minutes']})['scenarios'].append(sc['id'])
    replace_round(d, 't63-', new, presets); save(d)
    print(','.join(presets))


def gen_o1o4_67(seeds=30):
    """F28 (O1 y O4): confirmar la arena de 160 con semillas nuevas y ver si la caballería choca con el mismo muro.
    Copias exactas de t63-o1-a96-sync (O1) y t49-jinete-pax32-kite (O4) cambiando solo lo indicado; todas con
    measuredist; un preset por arena (el tamaño se fija por lote, como en gen_o1_63). n = 30, seed 6701."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    o1, cab = by['t63-o1-a96-sync'], by['t49-jinete-pax32-kite']
    arms = {96: (('o1', o1, {}), ('cab', cab, {}), ('cabarcos', cab, {'role': 'mix:archer@m=1'})),
            160: (('o1', o1, {}), ('o1spread', o1, {'tag': 'fire:spread'}), ('o1pax48', o1, {'reds': 48}),
                  ('cab', cab, {}), ('cabarcos', cab, {'role': 'mix:archer@m=1'}))}
    new, presets = [], {}
    for arena, rows in arms.items():
        preset = f't67-arena{arena}'
        for arm, base, ch in rows:
            sc = json.loads(json.dumps(base))
            sc['id'] = f't67-a{arena}-{arm}'
            if 'measuredist' not in sc['tags']:
                sc['tags'].append('measuredist')
            if 'tag' in ch:
                sc['tags'].append(ch['tag'])
            if arena != 96:
                sc['tags'].append(f'arena:{arena}')
            if 'role' in ch:
                sc['blue']['role'] = ch['role']
            if 'reds' in ch:
                sc['red']['count'] = ch['reds']
            sc['note'] = f'F28: copia de {base["id"]}, arena {arena}' + ''.join(f', {k} = {v}' for k, v in ch.items())
            new.append(sc)
            presets.setdefault(preset, {'scenarios': [], 'seeds': seeds, 'minutes': 3})['scenarios'].append(sc['id'])
    replace_round(d, 't67-', new, presets); save(d)
    print(','.join(presets))


def gen_o2_68(seeds=30):
    """F29 (O2): ¿dónde están los Pax que quedan en la aldea? Copias exactas de t53-aldea-pillagerpax16/32-linea-
    buscarvista cambiando solo la etiqueta indicada (nostuck: sin corte por atasco; village:rowB: aldea sin la hilera A).
    La telemetría aldea:* sale sola en terreno village. n = 30, seed 6801, un preset."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    b16, b32 = by['t53-aldea-pillagerpax16-linea-buscarvista'], by['t53-aldea-pillagerpax32-linea-buscarvista']
    arms = (('pax16', b16, None), ('pax16-nostuck', b16, 'nostuck'), ('pax16-rowB', b16, 'village:rowB'),
            ('pax32', b32, None), ('pax32-rowB', b32, 'village:rowB'))
    new, presets = [], {}
    for arm, base, tag in arms:
        sc = json.loads(json.dumps(base))
        sc['id'] = f't68-{arm}'
        if tag:
            sc['tags'].append(tag)
        sc['note'] = f'F29: copia de {base["id"]}' + (f' + {tag}' if tag else ' (control)')
        new.append(sc)
        presets.setdefault('t68-aldea', {'scenarios': [], 'seeds': seeds, 'minutes': 3})['scenarios'].append(sc['id'])
    replace_round(d, 't68-', new, presets); save(d)
    print(','.join(presets))


def gen_cebo64(seeds=30):
    """F25 (F12 paso 2): cebo y pinza contra 80 vindicadores. Montaje de gen_horde57 (16 guardias en unit:4, distancia 30,
    arena 160) con 4 minutos y la composición separada por unidad: mix:shield=8,archer=8 reparte por orden de aparición
    (mixRole: índice % 16; unitSetup: unidad = índice / 4 + 1), así U1 y U2 = 8 escudos y U3 y U4 = 8 arqueros. Solo
    cambia unitInstr entre brazos. n = 30, seed 6401."""
    d = load(); new = []; presets = {}
    hold = 'MANTENER_LINEA'
    pinza = 'U3=ESPERAR@0,U3=FLANQUEAR@12,U4=ESPERAR@0,U4=FLANQUEAR@12'
    arms = (('todos', f'U1={hold}@0,U2={hold}@0,U3={hold}@0,U4={hold}@0'),
            ('cebo', f'U1=RETIRARSE@5,U2=RETIRARSE@5,U3={hold}@0,U4={hold}@0'),
            ('pinza', f'U1={hold}@0,U2={hold}@0,' + pinza),
            ('cebopinza', 'U1=RETIRARSE@5,U2=RETIRARSE@5,' + pinza))
    for arm, spec in arms:
        sc = scenario(f't64-cebo-{arm}', 'vindicator', 'linea', 'base', 80)
        sc['blue']['count'] = 16; sc['blue']['role'] = 'mix:shield=8,archer=8'
        sc['distance'] = 30; sc['minutes'] = 4
        sc['tags'] += ['food:pack', 'off:morale', 'lab:D', 'measuredist', 'arena:160', 'unit:4',
                       f'instruction:{hold}', 'unitInstr:' + spec]
        sc['note'] = f'F25 cebo y pinza: U1-U2 = 8 escudos, U3-U4 = 8 arqueros, contra 80 vindicadores, brazo {arm}'
        new.append(sc)
        presets.setdefault('t64-cebo-vindicadores80', {'scenarios': [], 'seeds': seeds, 'minutes': 4})['scenarios'].append(sc['id'])
    replace_round(d, 't64-', new, presets); save(d)
    print(','.join(presets))


def gen_retaguardia66(seeds=30):
    """F27 (O3 paso 2): retaguardia contra 80 vindicadores. Copia de t52-escape-vindicadores80 (8 guardias, arena 160,
    refugio a 50, 2 minutos) con unit:2 = 4 unidades de 2; solo cambian unitInstr y retreat:flee. Sin instrucción
    general: una unidad sin entrada propia todavía pelea como la base (igual que t52 antes del segundo 10). En línea
    (mix:shield=4,archer=4, por orden de aparición) U1 y U2 = escudos, U3 y U4 = arqueros: la retaguardia son los
    escudos. n = 30, seed 5201 (las de F23)."""
    d = load(); new = []; presets = {}
    hold, flee = 'MANTENER_LINEA@0', 'RETIRARSE@10'
    arms = (('pelear', (hold, hold, hold, hold), False),
            ('huida', (flee, flee, flee, flee), True),
            ('reta2', (hold, flee, flee, flee), True),
            ('reta4', (hold, hold, flee, flee), True))
    for c in ('arco', 'linea'):
        for arm, units, fl in arms:
            sc = scenario(f't66-retaguardia-{c}-{arm}', 'vindicator', c, 'base', 80)
            sc['distance'] = 30; sc['minutes'] = 2
            sc['tags'] += ['food:pack', 'off:morale', 'lab:D', 'measuredist', 'arena:160', 'refuge:50', 'unit:2',
                           'unitInstr:' + ','.join(f'U{k + 1}={u}' for k, u in enumerate(units))] \
                + (['retreat:flee'] if fl else [])
            sc['note'] = f'F27 retaguardia: 8 guardias {c} en 4 unidades de 2 contra 80 vindicadores, {arm}; refugio a 50'
            new.append(sc)
            presets.setdefault('t66-retaguardia-vindicadores80', {'scenarios': [], 'seeds': seeds, 'minutes': 2})['scenarios'].append(sc['id'])
    replace_round(d, 't66-', new, presets); save(d)
    print(','.join(presets))


def gen_tremor65(seeds=30):
    """F26 (O5): por qué se atascan las peleas contra Tremorzilla. Copia exacta de t62-tremor-escudos (control) y el
    brazo 14 escudos + 2 arqueros (mix:shield=14,archer=2: con 16 guardias, índices 0-13 escudo y 14-15 arco). La
    telemetría nueva (boss:*, stuck:*) sale sola en SimCombatStats con cualquier rojo de 100 o más de vida máxima."""
    d = load()
    base = next(s for s in d['scenarios'] if s['id'] == 't62-tremor-escudos')
    new, presets = [], {}
    for sid, role in (('t65-tremor-escudos', None), ('t65-tremor-14a2', 'mix:shield=14,archer=2')):
        sc = json.loads(json.dumps(base))
        sc['id'] = sid
        if role:
            sc['blue']['role'] = role
        sc['note'] = 'F26: copia de t62-tremor-escudos' + (f' con blue.role = {role}' if role else ' (control)')
        new.append(sc)
        presets.setdefault('t65-tremor-atasco', {'scenarios': [], 'seeds': seeds, 'minutes': 5})['scenarios'].append(sid)
    replace_round(d, 't65-', new, presets); save(d)
    print(','.join(presets))


def gen_pinza69(seeds=30):
    """F30 (O7): pinza de arqueros con posición de flanco fija (etiqueta flank:fixed). Montaje de gen_cebo64 (80
    vindicadores, 16 guardias en unit:4, mix:shield=8,archer=8, arena 160, 4 minutos); solo cambian unitInstr y la
    etiqueta. n = 30, seed 6901."""
    d = load(); new = []; presets = {}
    hold = 'MANTENER_LINEA'
    flank = 'U3=FLANQUEAR@0,U4=FLANQUEAR@0'
    arms = (('todos', f'U1={hold}@0,U2={hold}@0,U3={hold}@0,U4={hold}@0', []),
            ('pinza0', f'U1={hold}@0,U2={hold}@0,' + flank, []),
            ('pinzafija', f'U1={hold}@0,U2={hold}@0,' + flank, ['flank:fixed']),
            ('cebopinzafija', 'U1=RETIRARSE@5,U2=RETIRARSE@5,' + flank, ['flank:fixed']))
    for arm, spec, extra in arms:
        sc = scenario(f't69-{arm}', 'vindicator', 'linea', 'base', 80)
        sc['blue']['count'] = 16; sc['blue']['role'] = 'mix:shield=8,archer=8'
        sc['distance'] = 30; sc['minutes'] = 4
        sc['tags'] += ['food:pack', 'off:morale', 'lab:D', 'measuredist', 'arena:160', 'unit:4',
                       f'instruction:{hold}', 'unitInstr:' + spec] + extra
        sc['note'] = f'F30 pinza fija: U1-U2 = 8 escudos, U3-U4 = 8 arqueros, contra 80 vindicadores, brazo {arm}'
        new.append(sc)
        presets.setdefault('t69-pinza', {'scenarios': [], 'seeds': seeds, 'minutes': 4})['scenarios'].append(sc['id'])
    replace_round(d, 't69-', new, presets); save(d)
    print(','.join(presets))


def gen_aldea70(seeds=30):
    """F31 (O2): ¿un guardia cuerpo a cuerpo entra en la casa? Copias exactas de t68-pax16 / t68-pax32 cambiando solo
    lo indicado; nostuck en todos. espadas8 = rol 'melee' (8 espadas A PIE: el rol de la ronda 51 era montado,
    mix:melee@m=1); escudos8 = rol 'shield' (F21). n = 30, seed 7001."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    b16, b32 = by['t68-pax16'], by['t68-pax32']
    arms = (('pax16', b16, {}), ('pax16-sinregla', b16, {'sinregla': True}), ('pax16-espadas8', b16, {'role': 'melee'}),
            ('pax16-escudos8', b16, {'role': 'shield'}), ('pax32', b32, {}), ('pax32-espadas8', b32, {'role': 'melee'}))
    new, presets = [], {}
    for arm, base, ch in arms:
        sc = json.loads(json.dumps(base))
        sc['id'] = f't70-{arm}'
        sc['tags'].append('nostuck')
        if ch.get('sinregla'):
            sc['tags'] = ['off:standoff' if t == 'standoff:losRelease' else t for t in sc['tags']]
        if 'role' in ch:
            sc['blue']['role'] = ch['role']
        sc['note'] = f'F31: copia de {base["id"]} + nostuck' + ''.join(f', {k} = {v}' for k, v in ch.items())
        new.append(sc)
        presets.setdefault('t70-aldea', {'scenarios': [], 'seeds': seeds, 'minutes': 3})['scenarios'].append(sc['id'])
    replace_round(d, 't70-', new, presets); save(d)
    print(','.join(presets))


def gen_cab71(seeds=30):
    """F32 (O4): qué hacen los 4 jinetes con espada. Copias exactas de t67-a160-cab con unit:4 (U1 = índices 0-3 =
    melee@m, U2 = 4-7 = archer@m). Sin unitInstr no hay unidades (unitSetup no corre): en cab y cabarcos unit:4 no
    cambia nada y no hay u1:act:*. pie = mix:melee=4,archer@m=4 (espadas a pie). n = 30, seed 7101."""
    d = load()
    base = next(s for s in d['scenarios'] if s['id'] == 't67-a160-cab')
    arms = (('cab', {}), ('cabarcos', {'role': 'mix:archer@m=1'}),
            ('reserva', {'unitInstr': 'U1=ESPERAR@0,U1=AVANZAR@20'}), ('flanco', {'unitInstr': 'U1=FLANQUEAR@0'}),
            ('pie', {'role': 'mix:melee=4,archer@m=4'}))
    new, presets = [], {}
    for arm, ch in arms:
        sc = json.loads(json.dumps(base))
        sc['id'] = f't71-{arm}'
        sc['tags'].append('unit:4')
        if 'unitInstr' in ch:
            sc['tags'].append('unitInstr:' + ch['unitInstr'])
        if 'role' in ch:
            sc['blue']['role'] = ch['role']
        sc['note'] = 'F32: copia de t67-a160-cab + unit:4' + ''.join(f', {k} = {v}' for k, v in ch.items())
        new.append(sc)
        presets.setdefault('t71-cab160', {'scenarios': [], 'seeds': seeds, 'minutes': 3})['scenarios'].append(sc['id'])
    replace_round(d, 't71-', new, presets); save(d)
    print(','.join(presets))


def gen_tremor72(seeds=30):
    """F33 (O5): qué hace cada guardia en los huecos sin daño. Copia exacta de t65-tremor-escudos (control) y la misma
    con la etiqueta nogrief (mobGriefing apagado durante la corrida). La telemetría gap:* sale sola. n = 30, seed 7201."""
    d = load()
    base = next(s for s in d['scenarios'] if s['id'] == 't65-tremor-escudos')
    new, presets = [], {}
    for sid, tag in (('t72-escudos', None), ('t72-escudos-nogrief', 'nogrief')):
        sc = json.loads(json.dumps(base))
        sc['id'] = sid
        if tag:
            sc['tags'].append(tag)
        sc['note'] = 'F33: copia de t65-tremor-escudos' + (f' + {tag}' if tag else ' (control)')
        new.append(sc)
        presets.setdefault('t72-tremor-hueco', {'scenarios': [], 'seeds': seeds, 'minutes': 5})['scenarios'].append(sid)
    replace_round(d, 't72-', new, presets); save(d)
    print(','.join(presets))


def gen_ignis73(seeds=30):
    """F34 (O6): distancia de retroceso frente a un enemigo grande. Copias exactas de t62-ignis-1a3 (2 escudos + 6
    arcos) y t62-ignis-arcos (8 arcos); solo se añade la etiqueta kite:big=<near>-<far>. n = 30, seed 7301."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    rows = (('t73-2a6', 't62-ignis-1a3', None), ('t73-2a6-k10', 't62-ignis-1a3', 'kite:big=10-16'),
            ('t73-2a6-k14', 't62-ignis-1a3', 'kite:big=14-22'),
            ('t73-arcos', 't62-ignis-arcos', None), ('t73-arcos-k14', 't62-ignis-arcos', 'kite:big=14-22'))
    new, presets = [], {}
    for sid, base, tag in rows:
        sc = json.loads(json.dumps(by[base]))
        sc['id'] = sid
        if tag:
            sc['tags'].append(tag)
        sc['note'] = f'F34: copia de {base}' + (f' + {tag}' if tag else ' (control)')
        new.append(sc)
        presets.setdefault('t73-ignis-kite', {'scenarios': [], 'seeds': seeds, 'minutes': by[base]['minutes']})['scenarios'].append(sid)
    replace_round(d, 't73-', new, presets); save(d)
    print(','.join(presets))


def gen_o1_74(seeds=30):
    """F35 (O1 duro): 8 arqueros contra 48 Pax. Copias exactas de t67-a160-o1pax48; solo cambia la etiqueta.
    standOffAdaptive vale false en RallyConfig, así que el brazo de distancia usa standoff:adaptive. n = 30, seed 7401."""
    d = load()
    base = next(s for s in d['scenarios'] if s['id'] == 't67-a160-o1pax48')
    new, presets = [], {}
    for sid, tags in (('t74-pax48', []), ('t74-pax48-spread', ['fire:spread']), ('t74-pax48-dist', ['standoff:adaptive']),
                      ('t74-pax48-spread-dist', ['fire:spread', 'standoff:adaptive'])):
        sc = json.loads(json.dumps(base))
        sc['id'] = sid
        sc['tags'] += tags
        sc['note'] = 'F35: copia de t67-a160-o1pax48' + (' + ' + ' + '.join(tags) if tags else ' (control: valor del juego)')
        new.append(sc)
        presets.setdefault('t74-o1duro', {'scenarios': [], 'seeds': seeds, 'minutes': 3})['scenarios'].append(sid)
    replace_round(d, 't74-', new, presets); save(d)
    print(','.join(presets))


def _copies(d, rows, prefix, ficha, preset_of, seeds):
    """Copias exactas de escenarios existentes; rows = (id nuevo, id base, cambios). cambios: 'tags' (se añaden),
    'role' (rol azul), 'red' / 'blue' (número), 'redSpec' / 'blueSpec' (dict que se mezcla en el rojo / azul), 'minutes' (tope del escenario), 'distance' (distancia de
    salida azul-rojo; SimRunner la limita a arena.size - 16). preset_of(id nuevo) -> nombre del preset."""
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {}
    for sid, base, ch in rows:
        sc = json.loads(json.dumps(by[base]))
        sc['id'] = sid
        if 'dropTags' in ch:  # F458: prefijos de etiqueta que se quitan de la base antes de añadir las nuevas
            sc['tags'] = [t for t in sc['tags'] if not t.startswith(tuple(ch['dropTags']))]
        sc['tags'] += list(ch.get('tags', ()))
        if 'order3' in ch:  # F566: la orden 3 de la cadena (ordChain:A@t,B@t,C@t,...) pasa a ser otra instrucción, en su sitio
            i = next(k for k, t in enumerate(sc['tags']) if t.startswith('ordChain:'))
            parts = sc['tags'][i][len('ordChain:'):].split(',')
            parts[2] = ch['order3'] + parts[2][parts[2].index('@'):]
            sc['tags'][i] = 'ordChain:' + ','.join(parts)
        if 'role' in ch:
            sc['blue']['role'] = ch['role']
        if 'red' in ch:
            sc['red']['count'] = ch['red']
        if 'redSpec' in ch:  # F160: campos del rojo que cambian (p. ej. kind/role)
            sc['red'].update(ch['redSpec'])
        if 'blue' in ch:
            sc['blue']['count'] = ch['blue']
        if 'blueSpec' in ch:  # F522: campos del azul que cambian (p. ej. rank)
            sc['blue'].update(ch['blueSpec'])
        if 'minutes' in ch:
            sc['minutes'] = ch['minutes']
        if 'distance' in ch:  # F177
            sc['distance'] = ch['distance']
        if 'terrain' in ch:  # F458: SimArena#terrain (river, lava, mountain, forest...)
            sc['terrain'] = ch['terrain']
        sc['note'] = f'{ficha}: copia de {base}' + ''.join(f', {k} = {v}' for k, v in ch.items()) if ch \
            else f'{ficha}: copia de {base} (control)'
        new.append(sc)
        presets.setdefault(preset_of(sid), {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})['scenarios'].append(sid)
    replace_round(d, prefix, new, presets)
    return presets


def gen_ignis75(seeds=30):
    """F36 (O6): confirmar kite:big con semillas nuevas. Copias exactas de los t73 (es decir de t62-ignis-arcos y
    t62-ignis-1a3) y de t62-tremor-linea (no empeora otro jefe); solo se añade la etiqueta. Cada escenario lleva sus
    minutos (Ignis 4, Tremorzilla 5). n = 30."""
    d = load()
    k14, k18 = {'tags': ['kite:big=14-22']}, {'tags': ['kite:big=18-26']}
    rows = (('t75-arcos', 't62-ignis-arcos', {}), ('t75-arcos-k14', 't62-ignis-arcos', k14),
            ('t75-arcos-k18', 't62-ignis-arcos', k18), ('t75-2a6', 't62-ignis-1a3', {}),
            ('t75-2a6-k14', 't62-ignis-1a3', k14),
            ('t75-tremor-linea', 't62-tremor-linea', {}), ('t75-tremor-linea-k14', 't62-tremor-linea', k14))
    presets = _copies(d, rows, 't75-', 'F36', lambda sid: 't75-ignis-conf', seeds)
    save(d); print(','.join(presets))


def gen_o1_76(seeds=30):
    """F37 (O1): confirmar fire:spread. Copias exactas de t67-a160-o1pax48, t67-a160-o1 (32 Pax, arena 160) y
    t67-a96-o1 (32 Pax, arena 96); solo se añade fire:spread. El tamaño de arena se fija por lote (máximo de las
    etiquetas arena: del preset), así que el brazo de arena 96 va en su propio preset t76-o1conf-a96.
    Además t76-reg-*: los presets de tools/regresion.py con fire:spread en cada escenario (ids t76-spread-<id>);
    se comparan con `python3 tools/regresion.py check t76-reg- t76-spread-`."""
    d = load()
    sp = {'tags': ['fire:spread']}
    rows = [('t76-pax48', 't67-a160-o1pax48', {}), ('t76-pax48-spread', 't67-a160-o1pax48', sp),
            ('t76-pax32', 't67-a160-o1', {}), ('t76-pax32-spread', 't67-a160-o1', sp),
            ('t76-a96-pax32', 't67-a96-o1', {}), ('t76-a96-pax32-spread', 't67-a96-o1', sp)]
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    import regresion
    reg_of = {}
    for name, group in regresion.SUITE.items():
        for sid, _ in group:
            rows.append((f't76-spread-{sid}', sid, sp))
            reg_of[f't76-spread-{sid}'] = 't76-' + name
    presets = _copies(d, rows, 't76-', 'F37', lambda sid: reg_of.get(sid) or ('t76-o1conf-a96' if sid.startswith('t76-a96-')
                                                                         else 't76-o1conf'), seeds)
    for name in regresion.SUITE:
        presets['t76-' + name].update(seeds=regresion.SEEDS, minutes=12)
    save(d); print(','.join(presets))


def gen_aldea77(seeds=30):
    """F38 (O2): escudos delante contra 32 Pax. Copias exactas de t70-pax32 / t70-pax16 (nostuck y standoff:losRelease
    incluidos); solo cambia el rol azul. Nota: el control ya es mix:shield=4,archer=4, así que 4e4a
    (mix:shield=1,archer=1) tiene la misma composición y solo cambia el orden (alterno) en la línea. n = 30."""
    d = load()
    rows = (('t77-pax32', 't70-pax32', {}), ('t77-pax32-escudos8', 't70-pax32', {'role': 'shield'}),
            ('t77-pax32-4e4a', 't70-pax32', {'role': 'mix:shield=1,archer=1'}),
            ('t77-pax32-2e6a', 't70-pax32', {'role': 'mix:shield=1,archer=3'}),
            ('t77-pax16', 't70-pax16', {}), ('t77-pax16-4e4a', 't70-pax16', {'role': 'mix:shield=1,archer=1'}))
    presets = _copies(d, rows, 't77-', 'F38', lambda sid: 't77-aldea-escudos', seeds)
    save(d); print(','.join(presets))


def gen_cab78(seeds=30):
    """F39 (O4): ¿el jinete con escudo tiene papel contra balas? Copias exactas de t71-cab (arena 160, unit:4 sin
    unitInstr = sin efecto); solo cambia el rol azul. mixRole admite @m en cualquier rol (shield@m incluido). n = 30."""
    d = load()
    rows = (('t78-cab', 't71-cab', {}), ('t78-cabarcos', 't71-cab', {'role': 'mix:archer@m=1'}),
            ('t78-cab-escudos', 't71-cab', {'role': 'mix:shield@m=4,archer@m=4'}),
            ('t78-escudospie', 't71-cab', {'role': 'mix:shield=4,archer@m=4'}))
    presets = _copies(d, rows, 't78-', 'F39', lambda sid: 't78-cab-escudos', seeds)
    save(d); print(','.join(presets))


def gen_cab79(seeds=30):
    """F40 (O4): confirmar jinetes con escudo y subir a 48 Pax. Copias exactas de t78-* (arena 160); en los p48 solo
    cambia el número de Pax (32 -> 48). escudos8 = mix:shield@m=8 (exploración). n = 30."""
    d = load()
    p48 = {'red': 48}
    rows = (('t79-cab', 't78-cab', {}), ('t79-cab-escudos', 't78-cab-escudos', {}),
            ('t79-p48-cab', 't78-cab', p48), ('t79-p48-cabarcos', 't78-cabarcos', p48),
            ('t79-p48-cab-escudos', 't78-cab-escudos', p48),
            ('t79-p48-escudos8', 't78-cab', {'red': 48, 'role': 'mix:shield@m=8'}))
    presets = _copies(d, rows, 't79-', 'F40', lambda sid: 't79-cab-conf', seeds)
    save(d); print(','.join(presets))


def gen_o1_80(seeds=30):
    """F41 (O1, composición): ¿escudos delante de los arcos en abierto contra 48 Pax? Copias exactas de
    t76-pax48-spread (arena 160, fire:spread); solo cambia el rol azul. n = 30."""
    d = load()
    b = 't76-pax48-spread'
    rows = (('t80-arcos8', b, {}), ('t80-2e6a', b, {'role': 'mix:shield=1,archer=3'}),
            ('t80-4e4a', b, {'role': 'mix:shield=1,archer=1'}), ('t80-escudos8', b, {'role': 'shield'}))
    presets = _copies(d, rows, 't80-', 'F41', lambda sid: 't80-abierto-escudos', seeds)
    save(d); print(','.join(presets))


def gen_aldea81(seeds=30):
    """F42 (O2): confirmar 8 escudos contra 16 y ver si contra 32 el límite es el reloj. Copias exactas de t77-*
    (nostuck y standoff:losRelease incluidos). 5min = tope de 5 min por escenario (el resto 3); escudos12 = 12
    guardias con rol shield. n = 30."""
    d = load()
    rows = (('t81-pax16', 't77-pax16', {}), ('t81-pax16-escudos8', 't77-pax16', {'role': 'shield'}),
            ('t81-pax32', 't77-pax32', {}), ('t81-pax32-escudos8', 't77-pax32-escudos8', {}),
            ('t81-pax32-escudos8-5min', 't77-pax32-escudos8', {'minutes': 5}),
            ('t81-pax32-escudos12', 't77-pax32-escudos8', {'blue': 12}))
    presets = _copies(d, rows, 't81-', 'F42', lambda sid: 't81-aldea-conf', seeds)
    save(d); print(','.join(presets))


def gen_tremor83(seeds=30):
    """F43 (O5): tope de cuerpo a cuerpo para blancos grandes. Copias exactas de t72-escudos; solo se añade la etiqueta
    cap:big=<n> (Engagement.simBigCap, blancos de ancho >= 2). n = 30, seed 8300."""
    d = load()
    rows = (('t83-escudos', 't72-escudos', {}), ('t83-cap12', 't72-escudos', {'tags': ['cap:big=12']}),
            ('t83-cap16', 't72-escudos', {'tags': ['cap:big=16']}))
    presets = _copies(d, rows, 't83-', 'F43', lambda sid: 't83-tremor-cap', seeds)
    save(d); print(','.join(presets))


def gen_aldea84(seeds=30):
    """F44 (O2, diagnóstico): ¿es la puerta cerrada? Copias exactas de t81-*; el brazo -abierta solo añade la etiqueta
    village:openDoors (SimArena coloca las puertas abiertas). n = 30, seed 8300."""
    d = load()
    op = {'tags': ['village:openDoors']}
    rows = (('t84-pax16', 't81-pax16', {}), ('t84-pax16-abierta', 't81-pax16', op),
            ('t84-pax16-escudos8', 't81-pax16-escudos8', {}), ('t84-pax16-escudos8-abierta', 't81-pax16-escudos8', op),
            ('t84-pax32-escudos8', 't81-pax32-escudos8', {}), ('t84-pax32-escudos8-abierta', 't81-pax32-escudos8', op))
    presets = _copies(d, rows, 't84-', 'F44', lambda sid: 't84-aldea-puertas', seeds)
    save(d); print(','.join(presets))


def gen_reg85():
    """F45: la suite de tools/regresion.py con kite:big=14-22 en cada escenario (ids t85-kite-<id>, presets
    t85-reg-*), mismo generador que t76-reg-*. Se compara contra el lote 'regresion' de la misma llamada."""
    d = load()
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    import regresion
    kb = {'tags': ['kite:big=14-22']}
    rows, reg_of = [], {}
    for name, group in regresion.SUITE.items():
        for sid, _ in group:
            rows.append((f't85-kite-{sid}', sid, kb))
            reg_of[f't85-kite-{sid}'] = 't85-' + name
    presets = _copies(d, rows, 't85-', 'F45', lambda sid: reg_of[sid], regresion.SEEDS)
    for name in regresion.SUITE:
        presets['t85-' + name].update(seeds=regresion.SEEDS, minutes=12)
    save(d); print(','.join(presets))


def gen_aldea86(seeds=30):
    """F46 (O2): regla "abrir brecha". Copias exactas de los t84-* con puertas cerradas; el brazo -brecha solo añade la
    etiqueta door:breach (combat/Breach). n = 30, seed 8600."""
    d = load()
    br = {'tags': ['door:breach']}
    rows = (('t86-pax16', 't84-pax16', {}), ('t86-pax16-brecha', 't84-pax16', br),
            ('t86-pax16-escudos8', 't84-pax16-escudos8', {}), ('t86-pax16-escudos8-brecha', 't84-pax16-escudos8', br),
            ('t86-pax32-escudos8', 't84-pax32-escudos8', {}), ('t86-pax32-escudos8-brecha', 't84-pax32-escudos8', br))
    presets = _copies(d, rows, 't86-', 'F46', lambda sid: 't86-aldea-brecha', seeds)
    save(d); print(','.join(presets))


def gen_tremor87(seeds=30):
    """F47 (O5): menos guardias dentro, el resto de relevo. Copias exactas de t83-escudos; solo se añade cap:big=<n>
    (Engagement.simBigCap: sin recorte, vale también bajo 8). n = 30, seed 8600."""
    d = load()
    rows = (('t87-escudos', 't83-escudos', {}), ('t87-cap4', 't83-escudos', {'tags': ['cap:big=4']}),
            ('t87-cap6', 't83-escudos', {'tags': ['cap:big=6']}))
    presets = _copies(d, rows, 't87-', 'F47', lambda sid: 't87-tremor-relevo', seeds)
    save(d); print(','.join(presets))


def gen_def88(seeds=30):
    """F48 (O1, O6): valores por defecto spreadFire y kiteBig. Sin etiqueta = el valor nuevo del juego. Copias exactas de
    t76-pax48 (arena 160) y t75-arcos (Ignis); -sync = fire:sync (el valor anterior), -kiteoff = kite:big=off. El tamaño
    de arena se fija por preset (máximo de las etiquetas arena:), así que Ignis va en su propio preset t88-defecto-ignis
    para no pasar a la arena 160 de los Pax. n = 30, seed 8600."""
    d = load()
    sync = {'tags': ['fire:sync']}
    rows = (('t88-pax48', 't76-pax48', {}), ('t88-pax48-sync', 't76-pax48', sync),
            ('t88-ignis', 't75-arcos', {}), ('t88-ignis-sync', 't75-arcos', sync),
            ('t88-ignis-kiteoff', 't75-arcos', {'tags': ['kite:big=off']}))
    presets = _copies(d, rows, 't88-', 'F48', lambda sid: 't88-defecto-ignis' if 'ignis' in sid else 't88-defecto', seeds)
    save(d); print(','.join(presets))



def gen_aldea89(seeds=30):
    """F49 (O2): confirmar la brecha y cerrar la puerta al acabar. Copias exactas de los t86-* de control (puertas
    cerradas); -brecha = door:breach, -cierra = door:breach + door:close (Breach.closeStep). n = 30, seed 8900."""
    d = load()
    br, cl = {'tags': ['door:breach']}, {'tags': ['door:breach', 'door:close']}
    rows = []
    for b in ('pax16', 'pax16-escudos8', 'pax32-escudos8'):
        rows += [(f't89-{b}', f't86-{b}', {}), (f't89-{b}-brecha', f't86-{b}', br), (f't89-{b}-cierra', f't86-{b}', cl)]
    presets = _copies(d, rows, 't89-', 'F49', lambda sid: 't89-aldea-cierra', seeds)
    save(d); print(','.join(presets))


def gen_refugio90(seeds=30):
    """F50 (O3): el refugio es una casa con puerta. Copias de t52-escape-<enemigo>-arco-pelear (8 arqueros, arena 160,
    2 min) con refuge:50 -> refuge:16 EN SU SITIO (SimScenario.tag devuelve la primera etiqueta refuge:, y SimExtras
    necesita la del número) y nostuck. pelear = control con la casa (mismo terreno); campo = RETIRARSE desde el
    segundo 0 con retreat:flee, sin casa; casa = campo + refuge:house (SimArena.refugeHouse). n = 30."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    flee = ['instruction:RETIRARSE', 'instructionAt:0', 'retreat:flee']
    new, presets = [], {}
    for name in ('vindicadores80', 'devastadores8'):
        base = by[f't52-escape-{name}-arco-pelear']
        for arm, extra in (('pelear', ['refuge:house']), ('campo', flee), ('casa', flee + ['refuge:house'])):
            sc = json.loads(json.dumps(base))
            sc['id'] = f't90-{name}-{arm}'
            sc['tags'] = ['refuge:16' if t == 'refuge:50' else t for t in sc['tags']] + ['nostuck'] + extra
            sc['note'] = f'F50: copia de {base["id"]} con refuge:16, nostuck' + (', ' + ', '.join(extra))
            new.append(sc)
            presets.setdefault('t90-refugio-casa', {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})['scenarios'].append(sc['id'])
    replace_round(d, 't90-', new, presets); save(d)
    print(','.join(presets))


def gen_aldea91(seeds=30):
    """F53 (O2): "abrir brecha" por defecto (config breachDoors, cierre a 24 bloques). Copias exactas de los t89-* de
    control (sin etiquetas de puerta); -off = off:breach (la regla apagada), -defecto = sin etiqueta (el valor nuevo:
    abre y cierra), -noclose = door:noclose (abre, no cierra). n = 30, seed 9100."""
    d = load()
    rows = []
    for b in ('pax16', 'pax16-escudos8', 'pax32-escudos8'):
        rows += [(f't91-{b}-off', f't89-{b}', {'tags': ['off:breach']}), (f't91-{b}-defecto', f't89-{b}', {}),
                 (f't91-{b}-noclose', f't89-{b}', {'tags': ['door:noclose']})]
    presets = _copies(d, rows, 't91-', 'F53', lambda sid: 't91-aldea-defecto', seeds)
    save(d); print(','.join(presets))


def gen_refugio92(seeds=30):
    """F54 (O3): la casa donde pelear pierde (8 de línea) y la forma compacta. Copias de t52-escape-<enemigo>-linea-pelear
    con refuge:50 -> refuge:16 en su sitio (como F50) y nostuck. pelear = control con la casa; casa = RETIRARSE desde
    el segundo 0, retreat:flee, refuge:house; casa-compacta = casa + retreat:compact (huida en TESTUDO). n = 30."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    flee = ['instruction:RETIRARSE', 'instructionAt:0', 'retreat:flee', 'refuge:house']
    new, presets = [], {}
    for name in ('vindicadores80', 'devastadores8'):
        base = by[f't52-escape-{name}-linea-pelear']
        for arm, extra in (('pelear', ['refuge:house']), ('casa', flee), ('casa-compacta', flee + ['retreat:compact'])):
            sc = json.loads(json.dumps(base))
            sc['id'] = f't92-{name}-{arm}'
            sc['tags'] = ['refuge:16' if t == 'refuge:50' else t for t in sc['tags']] + ['nostuck'] + extra
            sc['note'] = f'F54: copia de {base["id"]} con refuge:16, nostuck, ' + ', '.join(extra)
            new.append(sc)
            presets.setdefault('t92-refugio-linea', {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})['scenarios'].append(sc['id'])
    replace_round(d, 't92-', new, presets); save(d)
    print(','.join(presets))


def gen_escala93(seeds=5):
    """F55 (O8): coste a escala hoy. Copias exactas de scale-50/100/200/400 (preset scale), 5 semillas, sin mods."""
    d = load()
    rows = [(f't93-scale-{n}', f'scale-{n}', {}) for n in (50, 100, 200, 400)]
    presets = _copies(d, rows, 't93-', 'F55', lambda sid: 't93-escala', seeds)
    save(d); print(','.join(presets))


def gen_escala94(seeds=5):
    """F56 (O8): coste completo a escala (FIELD_MANUAL, BREACH, SCAN medidos; total del servidor srv_ms). Copias exactas
    de scale-50/100/200/400 y dos de composición a 400 (mirror: el rol vale para los dos bandos). 5 semillas, sin mods.
    Nota: F55 trajo 7-10 corridas por tamaño porque SimRunner reintenta una vez cada corrida "sin enfrentamiento" con
    semilla + 7777 (las 168xx) y sprint añade una corrida de control; aquí pasará igual (se cuentan aparte)."""
    d = load()
    rows = [(f't94-scale-{n}', f'scale-{n}', {}) for n in (50, 100, 200, 400)]
    rows += [('t94-400-melee', 'scale-400', {'role': 'melee'}), ('t94-400-arcos', 'scale-400', {'role': 'archer'})]
    presets = _copies(d, rows, 't94-', 'F56', lambda sid: 't94-escala-total', seeds)
    save(d); print(','.join(presets))


def gen_escala96(seeds=5):
    """F58 (O8): tiempo propio de Rally (sin anidados), percentiles en régimen (sin los 100 primeros ticks), ticks con
    recolección de la JVM aparte, y la curva hasta 800. Copias exactas de los t94-* / scale-*; sinmoral = off:morale.
    Dos presets porque arena:160 agranda la arena de todo el lote: t96-escala-regimen (arena por defecto) y
    t96-escala-800 (scale-800 = 400 por bando, mixed; y scale-400 en la misma arena). 5 semillas, sin mods, seed 9400."""
    d = load()
    reg = lambda sid: 't96-escala-regimen'
    rows = [(f't96-scale-{n}', f'scale-{n}', {}) for n in (100, 200, 400)]
    rows += [('t96-400-arcos', 't94-400-arcos', {}), ('t96-400-melee', 't94-400-melee', {}),
             ('t96-400-sinmoral', 'scale-400', {'tags': ['off:morale']}),
             ('t96-scale-800', 'scale-400', {'blue': 400, 'tags': ['arena:160']}),
             ('t96-400-arena160', 'scale-400', {'tags': ['arena:160']})]
    presets = _copies(d, rows, 't96-', 'F58',
                      lambda sid: 't96-escala-800' if sid in ('t96-scale-800', 't96-400-arena160') else 't96-escala-regimen',
                      seeds)
    save(d); print(','.join(presets))


def gen_fuego95(seeds=30):
    """F57 (O1): ¿spreadFire (por defecto desde F48) vale fuera del llano? Por contexto, -defecto = copia sin etiqueta
    fire:* (el valor del juego) y -sync = fire:sync. Dos presets porque los minutos/arena van por preset: terreno
    (aldea, bosque; 3 min) y horda (vindicadores 80, devastadores 8; arena:160, 2 min). n = 30, mods=bestiario."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    ctx = (('aldea', 't91-pax16-defecto', 't95-fuego-terreno'),
           ('bosque', 't48-distancia-pillagerpax32-forest-arco-regla', 't95-fuego-terreno'),
           ('horda', 't52-escape-vindicadores80-arco-pelear', 't95-fuego-horda'),
           ('vida', 't52-escape-devastadores8-arco-pelear', 't95-fuego-horda'))
    new, presets = [], {}
    for name, base_id, preset in ctx:
        base = by[base_id]
        for arm, extra in (('defecto', []), ('sync', ['fire:sync'])):
            sc = json.loads(json.dumps(base))
            sc['id'] = f't95-{name}-{arm}'
            sc['tags'] = [t for t in sc['tags'] if not t.startswith('fire:')] + extra
            sc['note'] = f'F57: copia de {base_id} sin fire:*' + (', fire:sync' if extra else ' (valor del juego: spreadFire)')
            new.append(sc)
            presets.setdefault(preset, {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})['scenarios'].append(sc['id'])
    replace_round(d, 't95-', new, presets); save(d)
    print(','.join(presets))


def gen_refugio97(seeds=30):
    """F59 (O3): 2.º lote de la casa contra vindicadores y la orden dada tarde. Copias exactas de t92-vindicadores80-
    pelear / -casa; casa-tarde = casa con instructionAt:0 -> instructionAt:15 EN SU SITIO (SimScenario.tag devuelve la
    primera; la unidad son segundos: SimExtras.sample cuenta una muestra por segundo). n = 30, seed 9500, bestiario."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {}
    for arm, base_id, late in (('pelear', 't92-vindicadores80-pelear', False), ('casa', 't92-vindicadores80-casa', False),
                               ('casa-tarde', 't92-vindicadores80-casa', True)):
        sc = json.loads(json.dumps(by[base_id]))
        sc['id'] = f't97-{arm}'
        if late:
            sc['tags'] = ['instructionAt:15' if t == 'instructionAt:0' else t for t in sc['tags']]
        sc['note'] = f'F59: copia de {base_id}' + (', instructionAt:15 (segundos)' if late else ' (control)')
        new.append(sc)
        presets.setdefault('t97-refugio-conf', {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})['scenarios'].append(sc['id'])
    replace_round(d, 't97-', new, presets); save(d)
    print(','.join(presets))


def gen_escala98(seeds=5):
    """F60 (O8): el informe de fuerza repartido en la rebanada (perf:sliceReports -> SituationReports.simSliceReports).
    Copias exactas de t96-scale-400 / t96-scale-800; -on = + perf:sliceReports. Dos presets (arena:160 va por lote).
    5 semillas, sin mods, seed 9500."""
    d = load()
    on = {'tags': ['perf:sliceReports']}
    rows = [('t98-400-off', 't96-scale-400', {}), ('t98-400-on', 't96-scale-400', on),
            ('t98-800-off', 't96-scale-800', {}), ('t98-800-on', 't96-scale-800', on)]
    presets = _copies(d, rows, 't98-', 'F60',
                      lambda sid: 't98-escala-rebanada-800' if '-800-' in sid else 't98-escala-rebanada', seeds)
    save(d); print(','.join(presets))


def gen_escala99(seeds=5):
    """F61 (O8): la experiencia de unidad en una pasada por época (perf:unitXp -> Leadership.simOnePassUnitXp).
    Copias exactas de t98-800-off (arena:160); -on = + perf:unitXp. Un preset, 5 semillas, sin mods, seed 9600."""
    d = load()
    rows = [('t99-800-off', 't98-800-off', {}), ('t99-800-on', 't98-800-off', {'tags': ['perf:unitXp']})]
    presets = _copies(d, rows, 't99-', 'F61', lambda sid: 't99-escala-unitxp', seeds)
    save(d); print(','.join(presets))


def gen_escala100(seeds=10):
    """F62 (O8): índice de unidades por tick + cohesión con la lista en mano (perf:unitIndex -> UnitOrders.simUnitIndex).
    Copias exactas de t99-800-off (arena:160); -xp = + perf:unitXp, -xp-idx = + perf:unitXp + perf:unitIndex.
    Un preset, 10 semillas, sin mods, seed 9700."""
    d = load()
    rows = [('t100-800-off', 't99-800-off', {}), ('t100-800-xp', 't99-800-off', {'tags': ['perf:unitXp']}),
            ('t100-800-xp-idx', 't99-800-off', {'tags': ['perf:unitXp', 'perf:unitIndex']})]
    presets = _copies(d, rows, 't100-', 'F62', lambda sid: 't100-escala-indice', seeds)
    save(d); print(','.join(presets))


def gen_refugio101(seeds=30):
    """F63 (laboratorio de retirada): ¿hasta qué segundo sirve la orden de ir a la casa? Copias exactas de t97-pelear y
    t97-casa; casa-k = casa con instructionAt:0 -> instructionAt:k EN SU SITIO (segundos), k = 0, 3, 6, 9, 12.
    n = 30, seed 9700, mods=bestiario."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {}
    arms = [('pelear', 't97-pelear', None)] + [(f'casa-{k}', 't97-casa', k) for k in (0, 3, 6, 9, 12)]
    for arm, base_id, k in arms:
        sc = json.loads(json.dumps(by[base_id]))
        sc['id'] = f't101-{arm}'
        if k is not None:
            assert 'instructionAt:0' in sc['tags'], base_id
            sc['tags'] = [f'instructionAt:{k}' if t == 'instructionAt:0' else t for t in sc['tags']]
        sc['note'] = f'F63: copia de {base_id}' + (f', instructionAt:{k} (segundos)' if k is not None else ' (control)')
        new.append(sc)
        presets.setdefault('t101-refugio-curva', {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})['scenarios'].append(sc['id'])
    replace_round(d, 't101-', new, presets); save(d)
    print(','.join(presets))


def gen_aldea102(seeds=30):
    """F64 (O2, precio de la brecha): el escudo cruza primero (door:meleeFirst -> Breach.simMeleeFirst). Copias exactas
    de t91-pax16-defecto y t91-pax32-escudos8-defecto con blue.role = mix:shield=4,archer=4 (la de pax32 ya lleva
    comp:linea); -escudoprimero = + door:meleeFirst. n = 30, seed 9700, mods=bestiario."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {}
    for red, base_id in (('pax16', 't91-pax16-defecto'), ('pax32', 't91-pax32-escudos8-defecto')):
        for arm, extra in (('defecto', []), ('escudoprimero', ['door:meleeFirst'])):
            sc = json.loads(json.dumps(by[base_id]))
            sc['id'] = f't102-{red}-{arm}'
            sc['blue']['role'] = 'mix:shield=4,archer=4'
            sc['tags'] = sc['tags'] + extra
            sc['note'] = f'F64: copia de {base_id}, linea mixta' + (', door:meleeFirst' if extra else ' (control)')
            new.append(sc)
            presets.setdefault('t102-aldea-cruce', {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})['scenarios'].append(sc['id'])
    replace_round(d, 't102-', new, presets); save(d)
    print(','.join(presets))


def gen_bosque103(seeds=30):
    """F65 (laboratorio de armas): qué composición vale contra Pax en bosque. Copias exactas de t95-bosque-defecto;
    solo cambian blue.role, la etiqueta comp:* y red.count. arco = control (archer, comp:arco), linea =
    mix:shield=4,archer=4 (comp:linea), escudo = shield (comp:escudo); contra 32 y 16 Pax. n = 30, seed 9700, bestiario."""
    d = load()
    base = {s['id']: s for s in d['scenarios']}['t95-bosque-defecto']
    new, presets = [], {}
    for count in (32, 16):
        for arm, role, comp in (('arco', 'archer', 'comp:arco'), ('linea', 'mix:shield=4,archer=4', 'comp:linea'),
                                ('escudo', 'shield', 'comp:escudo')):
            sc = json.loads(json.dumps(base))
            sc['id'] = f't103-pax{count}-{arm}'
            sc['blue']['role'] = role
            sc['red']['count'] = count
            sc['tags'] = [comp if t.startswith('comp:') else t for t in sc['tags']]
            sc['note'] = f'F65: copia de t95-bosque-defecto, {role} contra {count} Pax'
            new.append(sc)
            presets.setdefault('t103-bosque-comp', {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})['scenarios'].append(sc['id'])
    replace_round(d, 't103-', new, presets); save(d)
    print(','.join(presets))


def gen_aldea104(seeds=30):
    """F66 (O2, precio de la brecha): dónde y cómo muere el arquero (solo medida). Copias exactas de t102-pax16-defecto
    y t102-pax32-defecto + probe:deaths (SimExtras.deathProbe: dk/dlos/din/ddoor/dmove/dsec/dn por papel R|M).
    n = 30, seed 9800, mods=bestiario."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {}
    for red in ('pax16', 'pax32'):
        sc = json.loads(json.dumps(by[f't102-{red}-defecto']))
        sc['id'] = f't104-{red}-defecto'
        sc['tags'] = sc['tags'] + ['probe:deaths']
        sc['note'] = f'F66: copia de t102-{red}-defecto + probe:deaths'
        new.append(sc)
        presets.setdefault('t104-aldea-muertes', {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})['scenarios'].append(sc['id'])
    replace_round(d, 't104-', new, presets); save(d)
    print(','.join(presets))


def gen_bosque105(seeds=30):
    """F67 (laboratorio de armas): techo de la línea mixta en bosque y proporción de escudos. Copias exactas de
    t103-pax32-linea; solo cambian blue.role, red.count y comp:*. n = 30, seed 9800, mods=bestiario."""
    d = load()
    base = {s['id']: s for s in d['scenarios']}['t103-pax32-linea']
    new, presets = [], {}
    for count, arm, role in ((32, 'linea', 'mix:shield=4,archer=4'), (32, '2e6a', 'mix:shield=2,archer=6'),
                             (32, '6e2a', 'mix:shield=6,archer=2'), (48, 'linea', 'mix:shield=4,archer=4'),
                             (48, '6e2a', 'mix:shield=6,archer=2'), (64, 'linea', 'mix:shield=4,archer=4')):
        sc = json.loads(json.dumps(base))
        sc['id'] = f't105-pax{count}-{arm}'
        sc['blue']['role'] = role
        sc['red']['count'] = count
        comp = 'comp:linea' if arm == 'linea' else f'comp:{arm}'
        sc['tags'] = [comp if t.startswith('comp:') else t for t in sc['tags']]
        sc['note'] = f'F67: copia de t103-pax32-linea, {role} contra {count} Pax'
        new.append(sc)
        presets.setdefault('t105-bosque-techo', {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})['scenarios'].append(sc['id'])
    replace_round(d, 't105-', new, presets); save(d)
    print(','.join(presets))


def gen_aldea106(seeds=30):
    """F68 (O2, precio de la brecha): el arquero recula hacia detrás del escudo propio más cercano (standoff:cover ->
    FieldManual.simCover). Copias exactas de t104-pax16-defecto y t104-pax32-defecto (con probe:deaths);
    -cobertura = + standoff:cover. n = 30, seed 9900, mods=bestiario."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {}
    for red in ('pax16', 'pax32'):
        for arm, extra in (('defecto', []), ('cobertura', ['standoff:cover'])):
            sc = json.loads(json.dumps(by[f't104-{red}-defecto']))
            sc['id'] = f't106-{red}-{arm}'
            sc['tags'] = sc['tags'] + extra
            sc['note'] = f'F68: copia de t104-{red}-defecto' + (', standoff:cover' if extra else ' (control)')
            new.append(sc)
            presets.setdefault('t106-aldea-cobertura', {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})['scenarios'].append(sc['id'])
    replace_round(d, 't106-', new, presets); save(d)
    print(','.join(presets))


def gen_refugio107(seeds=30):
    """F70 (laboratorio de retirada): ¿manda el reloj o el margen de distancia? Copias exactas de t101-pelear y
    t101-casa-0; solo cambian distance y, en su sitio, instructionAt:k. distance 60 cabe en arena:160 (azul en
    cz+30, refugio a 16 detrás, mitad 80). n = 30, seed 10000, mods=bestiario."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {}
    arms = [(30, 'pelear', None), (30, 'casa', 0), (45, 'pelear', None), (45, 'casa', 0), (45, 'casa', 3),
            (45, 'casa', 6), (60, 'casa', 6), (60, 'casa', 9)]
    for dist, kind, k in arms:
        base_id = 't101-pelear' if k is None else 't101-casa-0'
        sc = json.loads(json.dumps(by[base_id]))
        sc['id'] = f't107-d{dist}-{kind}' + ('' if k is None else f'-{k}')
        sc['distance'] = dist
        if k is not None:
            assert 'instructionAt:0' in sc['tags'], base_id
            sc['tags'] = [f'instructionAt:{k}' if t == 'instructionAt:0' else t for t in sc['tags']]
        sc['note'] = f'F70: copia de {base_id}, distance {dist}' + ('' if k is None else f', instructionAt:{k}')
        new.append(sc)
        presets.setdefault('t107-refugio-margen', {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})['scenarios'].append(sc['id'])
    replace_round(d, 't107-', new, presets); save(d)
    print(','.join(presets))


def gen_cobertura108(seeds=30):
    """F71 (O2 + auditoría de valor por defecto): 2.º lote de standoff:cover en la aldea y pareja con/sin regla en
    bosque y llano. Aldea: copias exactas de los cuatro t106-* (solo cambia el id). Bosque: copia de t105-pax48-linea
    + probe:deaths. Llano: copia de t48-distancia-pillagerpax32-flat-linea-regla + probe:deaths. -cobertura añade
    standoff:cover. n = 30, seed 10100, mods=bestiario."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {}
    pairs = []
    for red in ('pax16', 'pax32'):
        for arm in ('defecto', 'cobertura'):
            pairs.append((f't106-{red}-{arm}', f't108-aldea-{red}-{arm}', [], f'F71: copia exacta de t106-{red}-{arm}'))
    for ctx, base_id in (('bosque-pax48', 't105-pax48-linea'),
                         ('llano-pax32', 't48-distancia-pillagerpax32-flat-linea-regla')):
        pairs.append((base_id, f't108-{ctx}-defecto', ['probe:deaths'], f'F71: copia de {base_id} + probe:deaths (control)'))
        pairs.append((base_id, f't108-{ctx}-cobertura', ['probe:deaths', 'standoff:cover'],
                      f'F71: copia de {base_id} + probe:deaths, standoff:cover'))
    for base_id, new_id, extra, note in pairs:
        sc = json.loads(json.dumps(by[base_id]))
        sc['id'] = new_id
        sc['tags'] = sc['tags'] + [t for t in extra if t not in sc['tags']]
        sc['note'] = note
        new.append(sc)
        presets.setdefault('t108-cobertura-conf', {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})['scenarios'].append(sc['id'])
    replace_round(d, 't108-', new, presets); save(d)
    print(','.join(presets))


def gen_escala109(seeds=30):
    """F72 (O8): 2.º lote del índice de unidades a 800. Copias exactas de t100-800-off y t100-800-xp-idx (solo cambia el
    id). Un preset, 30 semillas, sin mods, seed 10200."""
    d = load()
    rows = [('t109-800-off', 't100-800-off', {}), ('t109-800-xp-idx', 't100-800-xp-idx', {})]
    presets = _copies(d, rows, 't109-', 'F72', lambda sid: 't109-escala-conf', seeds)
    save(d); print(','.join(presets))


def gen_aldea110(seeds=30):
    """F73 (O2): la aldea tal como corre en el juego con standOffCover por defecto. Copia de t95-aldea-defecto QUITANDO
    standoff:losRelease (no es valor del juego) y añadiendo probe:deaths; -sincob = + off:cover. n = 30, seed 10300,
    mods=bestiario."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {}
    # F82: standOffCover is false by default now - both arms pinned by tag so the preset keeps its meaning
    for sid, extra in (('t110-aldea-juego', ['standoff:cover']), ('t110-aldea-juego-sincob', ['off:cover'])):
        sc = json.loads(json.dumps(by['t95-aldea-defecto']))
        assert 'standoff:losRelease' in sc['tags']
        sc['id'] = sid
        sc['tags'] = [t for t in sc['tags'] if t != 'standoff:losRelease'] + ['probe:deaths'] + extra
        sc['note'] = 'F73: copia de t95-aldea-defecto sin standoff:losRelease, + probe:deaths, ' + extra[0]
        new.append(sc)
        presets.setdefault('t110-aldea-juego', {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})['scenarios'].append(sid)
    replace_round(d, 't110-', new, presets); save(d)
    print(','.join(presets))


def gen_multiplicador111(seeds=30):
    """F75 (O7): multiplicador de fuerza, linea base. Rally = 8 guardias; sin Rally (tag norally: Guard Villagers nativo,
    sin duenio, sin reglas ni orden ni fuego coordinado) = 8, 12, 16, 24 con el mismo equipo. Horda = copia de
    t103-pax32-linea (4 escudos + 4 arcos contra 32 Pax) + arena:160; pistoleros = copia de t88-pax48 (8 arcos contra
    48 Pax). Un preset, n = 30, mods=bestiario, seed 10400."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {'t111-multiplicador': {'scenarios': [], 'seeds': seeds, 'minutes': 3}}
    for name, base, extra in (('horda', 't103-pax32-linea', ['arena:160']), ('pistoleros', 't88-pax48', [])):
        for label, n, nr in (('rally8', 8, False), ('sin8', 8, True), ('sin12', 12, True), ('sin16', 16, True), ('sin24', 24, True)):
            sc = json.loads(json.dumps(by[base]))
            sc['id'] = f't111-{name}-{label}'
            sc['tags'] = [t for t in sc['tags'] if t not in extra] + extra + (['norally'] if nr else [])
            sc['blue']['count'] = n
            sc['note'] = f'F75: copia de {base}' + (f', norally, {n} guardias' if nr else ' (Rally, 8)')
            new.append(sc)
            presets['t111-multiplicador']['scenarios'].append(sc['id'])
            presets['t111-multiplicador']['minutes'] = max(presets['t111-multiplicador']['minutes'], sc['minutes'])
    replace_round(d, 't111-', new, presets); save(d)
    print(','.join(presets))


def gen_gvdispara112(seeds=30):
    """F76 (O7): preset t112-gv-dispara = pistoleros y horda con norally 8/16 + Rally 8 (control) y pistoleros norally 32/48.
    Telemetria extra.blueProj (todo proyectil azul) y extra.guardSeconds."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {'t112-gv-dispara': {'scenarios': [], 'seeds': seeds, 'minutes': 3}}
    for name, base, extra in (('horda', 't103-pax32-linea', ['arena:160']), ('pistoleros', 't88-pax48', [])):
        arms = [('rally8', 8, False), ('sin8', 8, True), ('sin16', 16, True)]
        if name == 'pistoleros':
            arms += [('sin32', 32, True), ('sin48', 48, True)]
        for label, n, nr in arms:
            sc = json.loads(json.dumps(by[base]))
            sc['id'] = f't112-{name}-{label}'
            sc['tags'] = [t for t in sc['tags'] if t not in extra] + extra + (['norally'] if nr else [])
            sc['blue']['count'] = n
            sc['note'] = f'F76: copia de {base}' + (f', norally, {n} guardias' if nr else ' (Rally, 8)')
            new.append(sc)
            presets['t112-gv-dispara']['scenarios'].append(sc['id'])
            presets['t112-gv-dispara']['minutes'] = max(presets['t112-gv-dispara']['minutes'], sc['minutes'])
    replace_round(d, 't112-', new, presets); save(d)
    print(','.join(presets))


def gen_gvimpactos113(seeds=30):
    """F77 (O7): preset t113-gv-impactos = horda (t112-horda-*) Rally 8, norally 8 y 16, con extra.blueProjHit / blueProjDmg.
    Copias de los escenarios de F76 (mismas semillas pareadas)."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {'t113-gv-impactos': {'scenarios': [], 'seeds': seeds, 'minutes': 3}}
    for label in ('rally8', 'sin8', 'sin16'):
        sc = json.loads(json.dumps(by[f't112-horda-{label}']))
        sc['id'] = f't113-horda-{label}'
        sc['note'] = f'F77: copia de t112-horda-{label}'
        new.append(sc)
        presets['t113-gv-impactos']['scenarios'].append(sc['id'])
    replace_round(d, 't113-', new, presets); save(d)
    print(','.join(presets))


def gen_base400_114(seeds=10):
    """F78 (O9): linea base 400 v 400: preset t114-base400 reutiliza t96-scale-400 / t96-400-melee / t96-400-arcos (n = 10)."""
    d = load()
    d['presets']['t114-base400'] = {'scenarios': ['t96-scale-400', 't96-400-melee', 't96-400-arcos'], 'seeds': seeds, 'minutes': 3}
    save(d)
    print('t114-base400')


def gen_ablacion115(seeds=30):
    """F79 (O7): ablacion de la capa de grupo. Copias exactas de t111-horda-rally8 y t111-pistoleros-rally8 (F75);
    -indiv8 = + off:group (sin capitan, formacion, ordenes de unidad, fuerza, ventanas de fuego ni blanco compartido;
    todo lo individual sigue). Un preset t115-ablacion, n = 30, mods=bestiario, seed 10600. Sin espejo (ver F79)."""
    d = load()
    rows = []
    for name in ('horda', 'pistoleros'):
        rows += [(f't115-{name}-rally8', f't111-{name}-rally8', {}),
                 (f't115-{name}-indiv8', f't111-{name}-rally8', {'tags': ['off:group']})]
    presets = _copies(d, rows, 't115-', 'F79', lambda sid: 't115-ablacion', seeds)
    save(d); print(','.join(presets))


def gen_tope116():
    """F80 (O9): barrido del tope tecnico. Copias de t96-scale-800 (espejo, mixed, rango 1) con blue.count = 400 /
    600 / 800 y arena:160 / 224 / 256 (+ maxSide:N por encima de 400, el tope por defecto de la sim). Un preset por tamanio (t116-tope-400 n = 10, -600 n = 8, -800 n = 5), una
    llamada a build.yml por preset. mods=bestiario, seed 10700."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {}
    for n, arena, seeds in ((400, 160, 10), (600, 224, 8), (800, 256, 5)):
        sc = json.loads(json.dumps(by['t96-scale-800']))
        sc['id'] = f't116-tope-{n}'
        sc['tags'] = [t for t in sc['tags'] if not t.startswith('arena:')] + [f'arena:{arena}'] + \
            ([f'maxSide:{n}'] if n > 400 else [])  # maxUnitsPerSide = 400 por defecto: sin esto 600/800 se recortan
        sc['blue']['count'] = n
        sc['note'] = f'F80: copia de t96-scale-800, {n} v {n}, arena:{arena}'
        new.append(sc)
        presets[sc['id']] = {'scenarios': [sc['id']], 'seeds': seeds, 'minutes': sc['minutes']}
    replace_round(d, 't116-', new, presets); save(d)
    print(','.join(presets))


def gen_piezas117(seeds=30):
    """F81 (O7): la capa de grupo pieza a pieza. Copias de t111-horda-rally8 y t111-pistoleros-rally8 (como F79): rally8,
    indiv8 (off:group), sinfuego (off:group:fire), sinblanco (off:group:target), sinforma (off:group:form). Un preset
    t117-piezas, n = 30, mods=bestiario, seed 10800."""
    d = load()
    rows = []
    for name in ('horda', 'pistoleros'):
        for label, tag in (('rally8', None), ('indiv8', 'off:group'), ('sinfuego', 'off:group:fire'),
                           ('sinblanco', 'off:group:target'), ('sinforma', 'off:group:form')):
            rows.append((f't117-{name}-{label}', f't111-{name}-rally8', {'tags': [tag]} if tag else {}))
    presets = _copies(d, rows, 't117-', 'F81', lambda sid: 't117-piezas', seeds)
    save(d); print(','.join(presets))

def gen_retirada118(seeds=30):
    """F69 (O3, laboratorio de retirada): disparador anticipado por margen de distancia. Copias de t107-d30/d45-pelear y
    -casa-0; dano = casa con instructionAt:0 -> retreat:hurt; early-K = casa con instructionAt:0 -> retreat:early:K.
    Control de falsa alarma en d30 contra 16 vindicadores: pelear y early-4. Un preset t118-retirada-disparador,
    n = 30, mods=bestiario, seed 11000."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {}
    arms = []
    for dist in (30, 45):
        arms += [(f'd{dist}-pelear', f't107-d{dist}-pelear', None, None), (f'd{dist}-casa-0', f't107-d{dist}-casa-0', None, None),
                 (f'd{dist}-dano', f't107-d{dist}-casa-0', 'retreat:hurt', None),
                 (f'd{dist}-early-4', f't107-d{dist}-casa-0', 'retreat:early:4', None),
                 (f'd{dist}-early-2', f't107-d{dist}-casa-0', 'retreat:early:2', None)]
    # r16-espera: instruida pero sin orden nunca (instructionAt:9999), como early-4 mientras no dispara: separa la falsa
    # alarma de no ser conducida al enemigo (los brazos instruidos no los conduce la sim, igual que casa-k en F63/F70).
    arms += [('d30-r16-pelear', 't107-d30-pelear', None, 16), ('d30-r16-espera', 't107-d30-casa-0', 'instructionAt:9999', 16),
             ('d30-r16-early-4', 't107-d30-casa-0', 'retreat:early:4', 16)]
    for arm, base_id, trig, red in arms:
        sc = json.loads(json.dumps(by[base_id]))
        sc['id'] = f't118-{arm}'
        if trig:
            assert 'instructionAt:0' in sc['tags'], base_id
            sc['tags'] = [trig if t == 'instructionAt:0' else t for t in sc['tags']]
        if red:
            sc['red']['count'] = red
        sc['note'] = f'F69: copia de {base_id}' + (f', instructionAt:0 -> {trig}' if trig else '') + (f', red {red}' if red else '')
        new.append(sc)
        presets.setdefault('t118-retirada-disparador', {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})['scenarios'].append(sc['id'])
    replace_round(d, 't118-', new, presets); save(d)
    print(','.join(presets))

def gen_foco119(seeds=30):
    """F84 (O7): foco compartido contra pistoleros (2.o lote, se suma a F81) y la capa de grupo contra cuerpo a cuerpo
    real. (a) copias de t111-pistoleros-rally8: rally8, sinblanco (off:group:target), sinfuego (off:group:fire).
    (b) copias de t111-horda-rally8 con red.kind pillager -> vindicator, threat:pillager -> threat:vindicator y SIN
    redHand:scguns:pax (si no, cada vindicador cambiaria el hacha por una pistola): vind-rally8, vind-indiv8 (off:group),
    vind-sinfuego, vind-sinblanco. Mismo numero de rojos (32). Un preset t119-foco, n = 30, mods=bestiario, seed 11100."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {'t119-foco': {'scenarios': [], 'seeds': seeds, 'minutes': 3}}
    arms = [('pistoleros-rally8', 't111-pistoleros-rally8', None, False),
            ('pistoleros-sinblanco', 't111-pistoleros-rally8', 'off:group:target', False),
            ('pistoleros-sinfuego', 't111-pistoleros-rally8', 'off:group:fire', False),
            ('vind-rally8', 't111-horda-rally8', None, True), ('vind-indiv8', 't111-horda-rally8', 'off:group', True),
            ('vind-sinfuego', 't111-horda-rally8', 'off:group:fire', True),
            ('vind-sinblanco', 't111-horda-rally8', 'off:group:target', True)]
    for arm, base, tag, vind in arms:
        sc = json.loads(json.dumps(by[base]))
        sc['id'] = f't119-{arm}'
        if vind:
            assert sc['red']['kind'] == 'pillager' and 'threat:pillager' in sc['tags'], base
            sc['red']['kind'] = 'vindicator'
            sc['tags'] = ['threat:vindicator' if t == 'threat:pillager' else t for t in sc['tags'] if not t.startswith('redHand:')]
        if tag:
            sc['tags'].append(tag)
        sc['note'] = f'F84: copia de {base}' + (', rojo vindicator sin redHand' if vind else '') + (f', {tag}' if tag else ' (control)')
        new.append(sc)
        presets['t119-foco']['scenarios'].append(sc['id'])
        presets['t119-foco']['minutes'] = max(presets['t119-foco']['minutes'], sc['minutes'])
    replace_round(d, 't119-', new, presets); save(d)
    print(','.join(presets))


def gen_espejo120(seeds=30):
    """F85 (O7): espejo 8 v 8, Rally completo contra Rally individual. Copias de mirror-archer-20 (arcos) y
    mirror-melee-50 (cuerpo a cuerpo) con blue.count = 8, rango 1 y off:morale (como F79/F81; el rojo espejo copia al
    azul). Brazos: ambos (control), rojoindiv (off:group:red), azulindiv (off:group). Un preset t120-espejo, n = 30,
    mods=bestiario, seed 11200."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {'t120-espejo': {'scenarios': [], 'seeds': seeds, 'minutes': 3}}
    for comp, base in (('arco', 'mirror-archer-20'), ('melee', 'mirror-melee-50')):
        for arm, tag in (('ambos', None), ('rojoindiv', 'off:group:red'), ('azulindiv', 'off:group')):
            sc = json.loads(json.dumps(by[base]))
            sc['id'] = f't120-espejo-{comp}-{arm}'
            sc['blue']['count'] = 8
            sc['blue']['rank'] = 1
            sc['minutes'] = 3
            sc['tags'] = list(sc.get('tags', [])) + ['off:morale'] + ([tag] if tag else [])
            sc['note'] = f'F85: copia de {base}, 8 v 8, rango 1, off:morale' + (f', {tag}' if tag else ' (control)')
            new.append(sc)
            presets['t120-espejo']['scenarios'].append(sc['id'])
    replace_round(d, 't120-', new, presets); save(d)
    print(','.join(presets))

def gen_espejo126(seeds=60):
    """F92 (O7): espejo 2 x 2 de arqueros con vida a los 20 s. Copia de gen_espejo120 solo arco (mirror-archer-20,
    8 v 8, rango 1, off:morale) con cuatro celdas: ambos, rojoindiv (off:group:red), azulindiv (off:group), ninguno
    (off:group + off:group:red); probe:hp en todas. Un preset t126-espejo2x2, n = 60, mods=bestiario, seed 11700."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {'t126-espejo2x2': {'scenarios': [], 'seeds': seeds, 'minutes': 3}}
    base = 'mirror-archer-20'
    for arm, tags in (('ambos', []), ('rojoindiv', ['off:group:red']), ('azulindiv', ['off:group']),
                      ('ninguno', ['off:group', 'off:group:red'])):
        sc = json.loads(json.dumps(by[base]))
        sc['id'] = f't126-espejo2x2-arco-{arm}'
        sc['blue']['count'] = 8
        sc['blue']['rank'] = 1
        sc['minutes'] = 3
        sc['tags'] = list(sc.get('tags', [])) + ['off:morale', 'probe:hp'] + tags
        sc['note'] = f'F92: copia de {base}, 8 v 8, rango 1, off:morale, probe:hp' + (', ' + ' + '.join(tags) if tags else ' (control)')
        new.append(sc)
        presets['t126-espejo2x2']['scenarios'].append(sc['id'])
    replace_round(d, 't126-', new, presets); save(d)
    print(','.join(presets))

def gen_persecucion121(seeds=30):
    """F87 (O4): caballeria con espada en persecucion. Azul 8 espadas rango 1 (a pie: melee; montado: mix:melee@m=1)
    contra rojo 12 guardias cuerpo a cuerpo rango 0 a 20 bloques, llano, 2 min, off:morale. Con fuga: redflee:10; sin
    fuga: fleemeasure:10 (solo mide desde los 10 s). Medidas: redKilledAfterFlee, redFledAlive, fleeDist0/Max,
    fleeChaseMax/Sec. Un preset t121-persecucion, n = 30, mods=bestiario, seed 11300."""
    d = load()
    new, presets = [], {'t121-persecucion': {'scenarios': [], 'seeds': seeds, 'minutes': 2}}
    for arm, role, tag in (('pie-fuga', 'melee', 'redflee:10'), ('jinete-fuga', 'mix:melee@m=1', 'redflee:10'),
                           ('pie-sinfuga', 'melee', 'fleemeasure:10'), ('jinete-sinfuga', 'mix:melee@m=1', 'fleemeasure:10')):
        sc = {'id': f't121-persecucion-{arm}', 'terrain': 'flat', 'distance': 20, 'position': 'front', 'minutes': 2,
              'tags': ['torneo', 'pursuit', 'off:morale', tag],
              'note': f'F87: 8 espadas rango 1 {"montadas" if "@m" in role else "a pie"} contra 12 guardias melee rango 0, {tag}',
              'blue': {'kind': 'guard', 'count': 8, 'role': role, 'rank': 1},
              'red': {'kind': 'guard', 'count': 12, 'role': 'melee', 'rank': 0}}
        new.append(sc)
        presets['t121-persecucion']['scenarios'].append(sc['id'])
    replace_round(d, 't121-', new, presets); save(d)
    print(','.join(presets))

def gen_tope122():
    """F88 (O9): el barrido de F80 sin mods (solo Guard Villagers). Copia de gen_tope116 con ids t122-tope-400/600/800
    (arena 160 / 224 / 256, maxSide:N en 600 y 800). Un preset por tamanio (n = 10 / 8 / 5), una llamada a build.yml
    por preset, mods= vacio, seed 10700 (pareada con F80)."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {}
    for n, arena, seeds in ((400, 160, 10), (600, 224, 8), (800, 256, 5)):
        sc = json.loads(json.dumps(by['t96-scale-800']))
        sc['id'] = f't122-tope-{n}'
        sc['tags'] = [t for t in sc['tags'] if not t.startswith('arena:')] + [f'arena:{arena}'] + \
            ([f'maxSide:{n}'] if n > 400 else [])
        sc['blue']['count'] = n
        sc['note'] = f'F88: copia de t96-scale-800, {n} v {n}, arena:{arena}, sin mods'
        new.append(sc)
        presets[sc['id']] = {'scenarios': [sc['id']], 'seeds': seeds, 'minutes': sc['minutes']}
    replace_round(d, 't122-', new, presets); save(d)
    print(','.join(presets))


def gen_tope131():
    """F97 (O9): tope sin mods entre 200 y 400 por bando. Copia de gen_tope122 con ids t131-tope-300 y t131-tope-350,
    arena 160 (la del 400 de F88; <= 400, sin maxSide). Un preset por tamanio (n = 10), una llamada a build.yml por
    preset, mods= vacio, seed 10700 (pareada con F88)."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {}
    for n, arena, seeds in ((300, 160, 10), (350, 160, 10)):
        sc = json.loads(json.dumps(by['t96-scale-800']))
        sc['id'] = f't131-tope-{n}'
        sc['tags'] = [t for t in sc['tags'] if not t.startswith('arena:')] + [f'arena:{arena}']
        sc['blue']['count'] = n
        sc['note'] = f'F97: copia de t96-scale-800, {n} v {n}, arena:{arena}, sin mods'
        new.append(sc)
        presets[sc['id']] = {'scenarios': [sc['id']], 'seeds': seeds, 'minutes': sc['minutes']}
    replace_round(d, 't131-', new, presets); save(d)
    print(','.join(presets))


def gen_tope149():
    """F119 (O9): tope CON bestiario a 100/150/200/300 por bando. Copia de gen_tope131 con ids t149-tope-b<n>,
    arena 160, espejo, sin maxSide. Un preset por tamanio (n = 8, 300 v 300 n = 6), una llamada a build.yml por
    preset, mods=bestiario, seed 10700 (pareada con F80/F97)."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {}
    for n, arena, seeds in ((100, 160, 8), (150, 160, 8), (200, 160, 8), (300, 160, 6)):
        sc = json.loads(json.dumps(by['t96-scale-800']))
        sc['id'] = f't149-tope-b{n}'
        sc['tags'] = [t for t in sc['tags'] if not t.startswith('arena:') and not t.startswith('maxSide:')] + \
            [f'arena:{arena}']
        sc['blue']['count'] = n
        sc['note'] = f'F119: copia de t96-scale-800, {n} v {n}, arena:{arena}, con bestiario'
        new.append(sc)
        presets[sc['id']] = {'scenarios': [sc['id']], 'seeds': seeds, 'minutes': sc['minutes']}
    replace_round(d, 't149-', new, presets); save(d)
    print(','.join(presets))


def gen_persecucion123(seeds=30):
    """F89 (O4): 2.o lote de F87 con un azul que gana el choque. Igual que gen_persecucion121 pero rojo 6 guardias melee
    rango 0 (no 12) y redflee:5 / fleemeasure:5 (no 10). Un preset t123-persecucion, n = 30, mods=bestiario, seed 11400."""
    d = load()
    new, presets = [], {'t123-persecucion': {'scenarios': [], 'seeds': seeds, 'minutes': 2}}
    for arm, role, tag in (('pie-fuga', 'melee', 'redflee:5'), ('jinete-fuga', 'mix:melee@m=1', 'redflee:5'),
                           ('pie-sinfuga', 'melee', 'fleemeasure:5'), ('jinete-sinfuga', 'mix:melee@m=1', 'fleemeasure:5')):
        sc = {'id': f't123-persecucion-{arm}', 'terrain': 'flat', 'distance': 20, 'position': 'front', 'minutes': 2,
              'tags': ['torneo', 'pursuit', 'off:morale', tag],
              'note': f'F89: 8 espadas rango 1 {"montadas" if "@m" in role else "a pie"} contra 6 guardias melee rango 0, {tag}',
              'blue': {'kind': 'guard', 'count': 8, 'role': role, 'rank': 1},
              'red': {'kind': 'guard', 'count': 6, 'role': 'melee', 'rank': 0}}
        new.append(sc)
        presets['t123-persecucion']['scenarios'].append(sc['id'])
    replace_round(d, 't123-', new, presets); save(d)
    print(','.join(presets))


def gen_veterania124(seeds=30):
    """F90: veterano contra novato con el mismo equipo. Copias de los dos controles de F84 (t119-pistoleros-rally8,
    t119-vind-rally8) cambiando SOLO blue.rank (0 / 3 / 5); etiquetas iguales (off:morale), family:fuego -> family:veterania, +
    rank:<n> (rank:/family: solo agrupan el informe). Un preset t124-veterania, n = 30, mods=bestiario, seed 11500."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {'t124-veterania': {'scenarios': [], 'seeds': seeds, 'minutes': 3}}
    for ctx, base in (('pist', 't119-pistoleros-rally8'), ('vind', 't119-vind-rally8')):
        for rank in (0, 3, 5):
            sc = json.loads(json.dumps(by[base]))
            assert 'off:morale' in sc['tags'], base
            sc['id'] = f't124-veterania-{ctx}-r{rank}'
            sc['blue']['rank'] = rank
            sc['tags'] = [t for t in sc['tags'] if not t.startswith('family:')] + ['family:veterania', f'rank:{rank}']
            sc['note'] = f'F90: copia de {base}, solo blue.rank = {rank}'
            new.append(sc)
            presets['t124-veterania']['scenarios'].append(sc['id'])
            presets['t124-veterania']['minutes'] = max(presets['t124-veterania']['minutes'], sc['minutes'])
    replace_round(d, 't124-', new, presets); save(d)
    print(','.join(presets))


def gen_persecucion125(seeds=30):
    """F91 (O4): 3.er escenario de F87/F89. Igual que gen_persecucion123 pero el rojo va montado (6 guardias melee rango 0,
    role mix:melee@m=1). Un preset t125-persecucion, n = 30, mods=bestiario, seed 11600."""
    d = load()
    new, presets = [], {'t125-persecucion': {'scenarios': [], 'seeds': seeds, 'minutes': 2}}
    for arm, role, tag in (('pie-fuga', 'melee', 'redflee:5'), ('jinete-fuga', 'mix:melee@m=1', 'redflee:5'),
                           ('pie-sinfuga', 'melee', 'fleemeasure:5'), ('jinete-sinfuga', 'mix:melee@m=1', 'fleemeasure:5')):
        sc = {'id': f't125-persecucion-{arm}', 'terrain': 'flat', 'distance': 20, 'position': 'front', 'minutes': 2,
              'tags': ['torneo', 'pursuit', 'off:morale', tag],
              'note': f'F91: 8 espadas rango 1 {"montadas" if "@m" in role else "a pie"} contra 6 guardias melee rango 0 montados, {tag}',
              'blue': {'kind': 'guard', 'count': 8, 'role': role, 'rank': 1},
              'red': {'kind': 'guard', 'count': 6, 'role': 'mix:melee@m=1', 'rank': 0}}
        new.append(sc)
        presets['t125-persecucion']['scenarios'].append(sc['id'])
    replace_round(d, 't125-', new, presets); save(d)
    print(','.join(presets))


def gen_retirada127(seeds=30):
    """F93 (O3): 2.o lote de F69 con solo los brazos que deciden. Copias exactas de t118 (d45-pelear, d45-casa-0,
    d45-dano, d45-early-4, d30-r16-espera, d30-r16-early-4) con ids t127-. Un preset t127-retirada-conf, n = 30,
    mods=bestiario, seed 12000."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {}
    for arm, base_id in (('d45-pelear', 't118-d45-pelear'), ('d45-casa-0', 't118-d45-casa-0'), ('d45-dano', 't118-d45-dano'),
                         ('d45-early-4', 't118-d45-early-4'), ('r16-espera', 't118-d30-r16-espera'),
                         ('r16-early-4', 't118-d30-r16-early-4')):
        sc = json.loads(json.dumps(by[base_id]))
        sc['id'] = f't127-{arm}'
        sc['note'] = f'F93: copia de {base_id}'
        new.append(sc)
        pr = presets.setdefault('t127-retirada-conf', {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})
        pr['scenarios'].append(sc['id']); pr['minutes'] = max(pr['minutes'], sc['minutes'])
    replace_round(d, 't127-', new, presets); save(d)
    print(','.join(presets))


def gen_veterania128(seeds=30):
    """F94: ablacion de las reglas de rango que estorban en F90. Copias de t124-veterania-{pist,vind}-r{0,3,5};
    offBand = + off:rankBand (quita solo la banda want*1.6 / *1.4), offOutnumbered = + off:outnumbered (quita solo el
    paso 4 de AdvancedCore). Un preset t128-veterania-ablacion, n = 30, mods=bestiario, seed 12100."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {'t128-veterania-ablacion': {'scenarios': [], 'seeds': seeds, 'minutes': 3}}
    for arm, base_id, tag in (('pist-r0', 't124-veterania-pist-r0', None), ('pist-r5', 't124-veterania-pist-r5', None),
                              ('pist-r5-offBand', 't124-veterania-pist-r5', 'off:rankBand'),
                              ('pist-r3-offBand', 't124-veterania-pist-r3', 'off:rankBand'),
                              ('vind-r0', 't124-veterania-vind-r0', None), ('vind-r5', 't124-veterania-vind-r5', None),
                              ('vind-r5-offOutnumbered', 't124-veterania-vind-r5', 'off:outnumbered')):
        sc = json.loads(json.dumps(by[base_id]))
        sc['id'] = f't128-veterania-{arm}'
        if tag:
            sc['tags'].append(tag)
        sc['note'] = f'F94: copia de {base_id}' + (f' + {tag}' if tag else '')
        new.append(sc)
        pr = presets['t128-veterania-ablacion']
        pr['scenarios'].append(sc['id']); pr['minutes'] = max(pr['minutes'], sc['minutes'])
    replace_round(d, 't128-', new, presets); save(d)
    print(','.join(presets))


def gen_veterania138(seeds=30):
    """F106: la otra mitad del hueco de la veteranía contra pistoleros. Copias de t124-veterania-pist-r{0,3,5};
    offBand = + off:rankBand (F94), offFocus = + off:rankFocus (quita solo el peldaño FOCUS_FIRE), offScoot =
    + off:scoot (quita solo SCOOT / PAIR_BOUND). Un preset t138-veterania-foco, n = 30, mods=bestiario, seed 12100."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {'t138-veterania-foco': {'scenarios': [], 'seeds': seeds, 'minutes': 3}}
    for arm, base_id, tags in (('pist-r0', 't124-veterania-pist-r0', []),
                               ('pist-r5-offBand', 't124-veterania-pist-r5', ['off:rankBand']),
                               ('pist-r5-offBand-offFocus', 't124-veterania-pist-r5', ['off:rankBand', 'off:rankFocus']),
                               ('pist-r5-offBand-offScoot', 't124-veterania-pist-r5', ['off:rankBand', 'off:scoot']),
                               ('pist-r3-offBand-offFocus', 't124-veterania-pist-r3', ['off:rankBand', 'off:rankFocus'])):
        sc = json.loads(json.dumps(by[base_id]))
        sc['id'] = f't138-veterania-{arm}'
        sc['tags'].extend(tags)
        sc['note'] = f'F106: copia de {base_id}' + (' + ' + ' + '.join(tags) if tags else '')
        new.append(sc)
        pr = presets['t138-veterania-foco']
        pr['scenarios'].append(sc['id']); pr['minutes'] = max(pr['minutes'], sc['minutes'])
    replace_round(d, 't138-', new, presets); save(d)
    print(','.join(presets))


def gen_caballeria129(seeds=30):
    """F95 (O4): caballeria con espada en espacios pequenos. Azul 8 espadas rango 1 (pie: melee; jinete:
    mix:melee@m=1) contra 12 vindicadores native LINE a 30 bloques, 3 min, terrenos village / corridors / flat
    (control). Un preset t129-caballeria-calles, n = 30, mods=bestiario, seed 12200."""
    d = load()
    new, presets = [], {'t129-caballeria-calles': {'scenarios': [], 'seeds': seeds, 'minutes': 3}}
    for terrain in ('village', 'corridors', 'flat'):
        for arm, role in (('pie', 'melee'), ('jinete', 'mix:melee@m=1')):
            sc = {'id': f't129-caballeria-{terrain}-{arm}', 'terrain': terrain, 'distance': 30, 'position': 'front', 'minutes': 3,
                  'tags': ['torneo', 'off:morale', 'threat:vindicator', 'nostuck', 'family:caballeria'],
                  'note': f'F95: 8 espadas rango 1 {"montadas" if "@m" in role else "a pie"} contra 12 vindicadores, {terrain}',
                  'blue': {'kind': 'guard', 'count': 8, 'role': role, 'rank': 1},
                  'red': {'kind': 'vindicator', 'count': 12, 'role': 'native', 'rank': 0, 'formation': 'LINE',
                          'fireMode': 'NORMAL', 'mounted': False}}
            new.append(sc)
            presets['t129-caballeria-calles']['scenarios'].append(sc['id'])
    replace_round(d, 't129-', new, presets); save(d)
    print(','.join(presets))


def gen_desigual130(seeds=30):
    """F96 (O7): pocos coordinados contra muchos. Copia de gen_espejo126 (mirror-archer-20, azul 8 rango 1, off:morale,
    probe:hp) con el rojo siempre off:group:red y red.count = N (8 / 10 / 12; el resto del rojo se copia del azul).
    capa-N = solo off:group:red; indiv-N = off:group + off:group:red. Un preset t130-desigual, n = 30, mods=bestiario,
    seed 12300."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {'t130-desigual': {'scenarios': [], 'seeds': seeds, 'minutes': 3}}
    base = 'mirror-archer-20'
    for n in (8, 10, 12):
        for arm, tags in (('capa', ['off:group:red']), ('indiv', ['off:group', 'off:group:red'])):
            sc = json.loads(json.dumps(by[base]))
            sc['id'] = f't130-desigual-{arm}-{n}'
            sc['blue']['count'] = 8
            sc['blue']['rank'] = 1
            sc['red'] = {'count': n}
            sc['minutes'] = 3
            sc['tags'] = list(sc.get('tags', [])) + ['off:morale', 'probe:hp'] + tags
            sc['note'] = f'F96: copia de {base}, 8 v {n}, rango 1, off:morale, probe:hp, ' + ' + '.join(tags)
            new.append(sc)
            presets['t130-desigual']['scenarios'].append(sc['id'])
    replace_round(d, 't130-', new, presets); save(d)
    print(','.join(presets))


def gen_porpartes132(seeds=30):
    """F99 (O7): ¿derrotar al enemigo por partes paga? Copia de t118-d30-r16-pelear (flat, arena 160, 8 azules
    mix:shield=4,archer=4 rango 1 contra 16 vindicadores native LINE a 30) sin refugio (refuge:*), 3 min. Brazos:
    once (16 a la vez), w15 / w30 / w60 = redWave:8:S. Un preset t132-por-partes, n = 30, sin mods, seed 12400."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    base = 't118-d30-r16-pelear'
    new, presets = [], {'t132-por-partes': {'scenarios': [], 'seeds': seeds, 'minutes': 3}}
    for arm, tag in (('once', None), ('w15', 'redWave:8:15'), ('w30', 'redWave:8:30'), ('w60', 'redWave:8:60')):
        sc = json.loads(json.dumps(by[base]))
        sc['id'] = f't132-por-partes-{arm}'
        sc['minutes'] = 3
        sc['tags'] = [t for t in sc['tags'] if not t.startswith('refuge:')] + (['family:porpartes'] + ([tag] if tag else []))
        sc['note'] = f'F99: copia de {base} sin refugio, 3 min' + (f' + {tag}' if tag else ' (16 a la vez)')
        new.append(sc)
        presets['t132-por-partes']['scenarios'].append(sc['id'])
    replace_round(d, 't132-', new, presets); save(d)
    print(','.join(presets))


def gen_outnumbered133(seeds=30):
    """F101 (O7): ¿el paso OUTNUMBERED (paso 4 de AdvancedCore) ayuda con algun tamanio de enemigo? Copias de
    t128-veterania-vind-r5 y t128-veterania-vind-r5-offOutnumbered cambiando solo red.count (16/32/48/64). Un preset
    t133-outnumbered (8 brazos), n = 30, mods=bestiario, seed 12500. 3 min en todos (subir a 4 si 64 agota > 50 %)."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {'t133-outnumbered': {'scenarios': [], 'seeds': seeds, 'minutes': 3}}
    for n in (16, 32, 48, 64):
        for arm, base_id in (('r5', 't128-veterania-vind-r5'), ('r5-offOutnumbered', 't128-veterania-vind-r5-offOutnumbered')):
            sc = json.loads(json.dumps(by[base_id]))
            sc['id'] = f't133-outnumbered-{n}-{arm}'
            sc['red']['count'] = n
            sc['note'] = f'F101: copia de {base_id}, red {n}'
            new.append(sc)
            presets['t133-outnumbered']['scenarios'].append(sc['id'])
    replace_round(d, 't133-', new, presets); save(d)
    print(','.join(presets))


def gen_termopilas134(seeds=30):
    """F102 (O7): ¿el paso estrecho multiplica la fuerza? Copia de t132-por-partes-once (flat, 8 azules
    mix:shield=4,archer=4 rango 1, off:morale, distancia 30, 3 min, vindicadores nativos LINE, sin refugio) cambiando
    solo terrain (flat / corridors) y red.count (16 / 32). Un preset t134-termopilas, n = 30, sin mods, seed 12600."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    base = 't132-por-partes-once'
    new, presets = [], {'t134-termopilas': {'scenarios': [], 'seeds': seeds, 'minutes': 3}}
    for n in (16, 32):
        for arm, terrain in (('flat', 'flat'), ('corr', 'corridors')):
            sc = json.loads(json.dumps(by[base]))
            sc['id'] = f't134-termopilas-{arm}-{n}'
            sc['terrain'] = terrain
            sc['red']['count'] = n
            sc['tags'] = [t for t in sc['tags'] if not t.startswith('family:')] + ['family:termopilas']
            sc['note'] = f'F102: copia de {base}, terrain {terrain}, red {n}'
            new.append(sc)
            presets['t134-termopilas']['scenarios'].append(sc['id'])
    replace_round(d, 't134-', new, presets); save(d)
    print(','.join(presets))


def gen_foco135():
    """F103 (O7): foco de fuego abierto. Copia de t130-desigual-capa-N (azul 8 arcos rango 1, off:morale, probe:hp,
    rojo off:group:red) con N = 8 / 10; foco-N = + focus:open. Dos presets lanzados en la misma llamada (mismas
    semillas, pareadas): t135-foco (N = 8, n = 60) y t135-foco-10 (N = 10, n = 30); 180 corridas, mods=bestiario,
    seed 12700."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new = []
    presets = {'t135-foco': {'scenarios': [], 'seeds': 60, 'minutes': 3},
               't135-foco-10': {'scenarios': [], 'seeds': 30, 'minutes': 3}}
    for n, pr in ((8, 't135-foco'), (10, 't135-foco-10')):
        base = f't130-desigual-capa-{n}'
        for arm, tags in (('capa', []), ('foco', ['focus:open'])):
            sc = json.loads(json.dumps(by[base]))
            sc['id'] = f't135-foco-{arm}-{n}'
            sc['tags'] = list(sc['tags']) + tags
            sc['note'] = f'F103: copia de {base}' + (' + focus:open' if tags else '')
            new.append(sc)
            presets[pr]['scenarios'].append(sc['id'])
    replace_round(d, 't135-', new, presets); save(d)
    print(','.join(presets))


def gen_cabvelocidad136(seeds=30):
    """F104 (O4): jinetes con espada, ¿llegan sueltos por la velocidad de cada caballo? Copia de
    t129-caballeria-<terreno>-<pie|jinete> en flat y corridors; jinete-igual = jinete + mount:speed:0.225 (misma
    velocidad base para todos los caballos). Un preset t136-cab-velocidad, n = 30, mods=bestiario, seed 12200 (las de t129)."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {'t136-cab-velocidad': {'scenarios': [], 'seeds': seeds, 'minutes': 3}}
    for terrain in ('flat', 'corridors'):
        for arm, src, tags in (('pie', 'pie', []), ('jinete', 'jinete', []), ('jinete-igual', 'jinete', ['mount:speed:0.225'])):
            base = f't129-caballeria-{terrain}-{src}'
            sc = json.loads(json.dumps(by[base]))
            sc['id'] = f't136-cab-velocidad-{terrain}-{arm}'
            sc['tags'] = [t for t in sc['tags'] if not t.startswith('family:')] + ['family:cabvelocidad'] + tags
            sc['note'] = f'F104: copia de {base}' + (' + mount:speed:0.225' if tags else '')
            new.append(sc)
            presets['t136-cab-velocidad']['scenarios'].append(sc['id'])
    replace_round(d, 't136-', new, presets); save(d)
    print(','.join(presets))


def gen_porpartescorto137(seeds=30):
    """F105 (O7): por partes, ¿cuánto tiene que durar la separación? Copia de t132-por-partes-<once|w15> con
    redWave:8:S para S = 4 / 8 / 12. Un preset t137-por-partes-corto, n = 30, sin mods, seed 12400 (las de F99)."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    base = 't132-por-partes-once'
    new, presets = [], {'t137-por-partes-corto': {'scenarios': [], 'seeds': seeds, 'minutes': 3}}
    for arm, tag in (('once', None), ('w4', 'redWave:8:4'), ('w8', 'redWave:8:8'), ('w12', 'redWave:8:12')):
        sc = json.loads(json.dumps(by[base]))
        sc['id'] = f't137-por-partes-corto-{arm}'
        sc['tags'] = [t for t in sc['tags'] if not t.startswith('redWave:')] + ([tag] if tag else [])
        sc['note'] = f'F105: copia de {base}' + (f' + {tag}' if tag else ' (16 a la vez)')
        new.append(sc)
        presets['t137-por-partes-corto']['scenarios'].append(sc['id'])
    replace_round(d, 't137-', new, presets); save(d)
    print(','.join(presets))


def gen_porpartescalma139(seeds=30):
    """F107 (O7): por partes, ¿el hueco paga porque comen en calma? Copia de t132-por-partes-once con
    redWave:8:S (S = 8 / 12), con y sin off:calmEat. Un preset t139-por-partes-calma, n = 30, sin mods, seed 12400."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    base = 't132-por-partes-once'
    new, presets = [], {'t139-por-partes-calma': {'scenarios': [], 'seeds': seeds, 'minutes': 3}}
    for arm, tags in (('w8', ['redWave:8:8']), ('w8-sincalma', ['redWave:8:8', 'off:calmEat']),
                      ('w12', ['redWave:8:12']), ('w12-sincalma', ['redWave:8:12', 'off:calmEat'])):
        sc = json.loads(json.dumps(by[base]))
        sc['id'] = f't139-por-partes-calma-{arm}'
        sc['tags'] = [t for t in sc['tags'] if not t.startswith('redWave:') and t != 'off:calmEat'] + tags
        sc['note'] = f'F107: copia de {base} + ' + ' + '.join(tags)
        new.append(sc)
        presets['t139-por-partes-calma']['scenarios'].append(sc['id'])
    replace_round(d, 't139-', new, presets); save(d)
    print(','.join(presets))


def gen_retirada140(seeds=30):
    """F109 (O3): falsa alarma de retreat:early:4. Copias de t127-r16-espera / t127-r16-early-4 cambiando solo red.count
    (32 y 48), brazo early-8 = early-4 con retreat:early:8; d45-early-4 / d45-early-8 = copias de t127-d45-early-4
    (80 vindicadores). Ids t140-. Un preset t140-retirada-falsa, n = 30, mods=bestiario, seed 12000 (= F93)."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    arms = []
    for n in (32, 48):
        arms += [(f'r{n}-espera', 't127-r16-espera', n, None), (f'r{n}-early-4', 't127-r16-early-4', n, None),
                 (f'r{n}-early-8', 't127-r16-early-4', n, 'retreat:early:8')]
    arms += [('d45-early-4', 't127-d45-early-4', None, None), ('d45-early-8', 't127-d45-early-4', None, 'retreat:early:8')]
    new, presets = [], {}
    for arm, base_id, count, tag in arms:
        sc = json.loads(json.dumps(by[base_id]))
        sc['id'] = f't140-{arm}'
        if count is not None:
            sc['red']['count'] = count
        if tag is not None:
            sc['tags'] = [tag if t == 'retreat:early:4' else t for t in sc['tags']]
        sc['note'] = f'F109: copia de {base_id}' + (f', red.count = {count}' if count else '') + (f', {tag}' if tag else '')
        new.append(sc)
        pr = presets.setdefault('t140-retirada-falsa', {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})
        pr['scenarios'].append(sc['id']); pr['minutes'] = max(pr['minutes'], sc['minutes'])
    replace_round(d, 't140-', new, presets); save(d)
    print(','.join(presets))


def gen_jefes141(seeds=30):
    """F110 (O6): kiteBig fuera de Ignis. Copias de t88-ignis / t88-ignis-kiteoff cambiando solo red.kind y la
    etiqueta threat: a netherite_monstrosity, tremorzilla y ender_guardian. Ids t141-. Un preset t141-kitebig-jefes,
    n = 30, mods=bestiario, seed 12800."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {}
    for name, kind in (('monstrosity', 'cataclysm:netherite_monstrosity'), ('tremorzilla', 'alexscaves:tremorzilla'),
                       ('enderguardian', 'cataclysm:ender_guardian')):
        for arm, base_id in (('defecto', 't88-ignis'), ('kiteoff', 't88-ignis-kiteoff')):
            sc = json.loads(json.dumps(by[base_id]))
            sc['id'] = f't141-{name}-{arm}'
            sc['red']['kind'] = kind
            sc['tags'] = [f'threat:{kind}' if t.startswith('threat:') else t for t in sc['tags']]
            sc['note'] = f'F110: copia de {base_id}, red.kind = {kind}'
            new.append(sc)
            pr = presets.setdefault('t141-kitebig-jefes', {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})
            pr['scenarios'].append(sc['id']); pr['minutes'] = max(pr['minutes'], sc['minutes'])
    replace_round(d, 't141-', new, presets); save(d)
    print(','.join(presets))


def gen_jefes143(seeds=30):
    """F114 (O6): kiteBig contra el Ender Guardian, 2.º lote. Copias de t141-enderguardian-<defecto|kiteoff>:
    arcos-* sin cambios (otra semilla), mixto-* con blue.role mix:shield=4,archer=4 (mismo kit netherite+ de t141).
    Un preset t143-kitebig-ender, n = 30, mods=bestiario, seed 13000."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {}
    for comp, role in (('arcos', None), ('mixto', 'mix:shield=4,archer=4')):
        for arm in ('defecto', 'kiteoff'):
            base_id = f't141-enderguardian-{arm}'
            sc = json.loads(json.dumps(by[base_id]))
            sc['id'] = f't143-kitebig-ender-{comp}-{arm}'
            if role:
                sc['blue']['role'] = role
            sc['note'] = f'F114: copia de {base_id}' + (f', blue.role = {role}' if role else ' (2.º lote)')
            new.append(sc)
            pr = presets.setdefault('t143-kitebig-ender', {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})
            pr['scenarios'].append(sc['id']); pr['minutes'] = max(pr['minutes'], sc['minutes'])
    replace_round(d, 't143-', new, presets); save(d)
    print(','.join(presets))


def gen_altura144(seeds=30):
    """F115 (O7): ¿tomar la altura paga? Copias de t132-por-partes-once cambiando solo terrain (flat / hill) y, en el
    contexto pill, red.kind = pillager (vanilla, ballesta). Un preset t144-altura, n = 30, sin mods, seed 13100."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    base = 't132-por-partes-once'
    new, presets = [], {'t144-altura': {'scenarios': [], 'seeds': seeds, 'minutes': 3}}
    for ctx, kind in (('vind', 'vindicator'), ('pill', 'pillager')):
        for terrain in ('flat', 'hill'):
            sc = json.loads(json.dumps(by[base]))
            sc['id'] = f't144-altura-{ctx}-{terrain}'
            sc['terrain'] = terrain
            sc['red']['kind'] = kind
            sc['tags'] = [f'threat:{kind}' if t.startswith('threat:') else t for t in sc['tags']
                          if not t.startswith('family:')] + ['family:altura']
            sc['note'] = f'F115: copia de {base}, terrain {terrain}, red {kind}'
            new.append(sc)
            presets['t144-altura']['scenarios'].append(sc['id'])
    replace_round(d, 't144-', new, presets); save(d)
    print(','.join(presets))


def gen_altura146(seeds=30):
    """F116 (O7): mantener la altura con MANTENER_LINEA. Copias de t144-altura-<vind|pill>-<flat|hill> con
    instruction:MANTENER_LINEA en todos; la colina pasa a terrain hillwide (meseta +4 de radio 8: los arcos de la
    orden quedan a -6 del ancla, donde hill solo mide +1) y en el contexto pill red.count = 48. Un preset
    t146-altura-hold, n = 30, sin mods, seed 13300."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {'t146-altura-hold': {'scenarios': [], 'seeds': seeds, 'minutes': 3}}
    for ctx, name, count in (('vind', 'vind', None), ('pill', 'pill48', 48)):
        for terrain in ('flat', 'hill'):
            base_id = f't144-altura-{ctx}-{terrain}'
            sc = json.loads(json.dumps(by[base_id]))
            sc['id'] = f't146-altura-{name}-{terrain}-hold'
            sc['terrain'] = 'hillwide' if terrain == 'hill' else 'flat'
            if count:
                sc['red']['count'] = count
            sc['tags'] = [t for t in sc['tags'] if not t.startswith('instruction:')] + ['instruction:MANTENER_LINEA']
            sc['note'] = (f'F116: copia de {base_id}, instruction:MANTENER_LINEA, terrain {sc["terrain"]}'
                          + (f', red.count = {count}' if count else ''))
            new.append(sc)
            presets['t146-altura-hold']['scenarios'].append(sc['id'])
    replace_round(d, 't146-', new, presets); save(d)
    print(','.join(presets))


def gen_jefes147(seeds=30):
    """F117 (O5): kiteBig contra Tremorzilla (no es Enemy). Copias de t141-tremorzilla-defecto: arcos-* sin cambio de
    kit, mixto-* con blue.role mix:shield=4,archer=4; *-hostil añade la etiqueta kite:hostileBig. Un preset
    t147-kite-hostil, n = 30, mods=bestiario, seed 13400."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    base_id = 't141-tremorzilla-defecto'
    new, presets = [], {}
    for comp, role in (('arcos', None), ('mixto', 'mix:shield=4,archer=4')):
        for arm in ('defecto', 'hostil'):
            sc = json.loads(json.dumps(by[base_id]))
            sc['id'] = f't147-kite-hostil-{comp}-{arm}'
            if role:
                sc['blue']['role'] = role
            if arm == 'hostil':
                sc['tags'] = sc['tags'] + ['kite:hostileBig']
            sc['note'] = (f'F117: copia de {base_id}' + (f', blue.role = {role}' if role else '')
                          + (', + kite:hostileBig' if arm == 'hostil' else ''))
            new.append(sc)
            pr = presets.setdefault('t147-kite-hostil', {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})
            pr['scenarios'].append(sc['id']); pr['minutes'] = max(pr['minutes'], sc['minutes'])
    replace_round(d, 't147-', new, presets); save(d)
    print(','.join(presets))


def gen_altura148(seeds=30):
    """F118 (O7): arco alto desde arriba. Copias de t146-altura-<vind|pill48>-hill-hold; *-noHigh añade la etiqueta
    fire:noHighAbove (sin línea y >= 2 bloques por encima del blanco: no se dispara en arco alto). Un preset
    t148-altura-arco, n = 30, sin mods, seed 13300 (= F116, pareadas)."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {'t148-altura-arco': {'scenarios': [], 'seeds': seeds, 'minutes': 3}}
    for name in ('vind', 'pill48'):
        base_id = f't146-altura-{name}-hill-hold'
        for arm in ('defecto', 'noHigh'):
            sc = json.loads(json.dumps(by[base_id]))
            sc['id'] = f't148-altura-arco-{name}-hill-{arm}'
            if arm == 'noHigh':
                sc['tags'] = sc['tags'] + ['fire:noHighAbove']
            sc['note'] = f'F118: copia de {base_id}' + (', + fire:noHighAbove' if arm == 'noHigh' else '')
            new.append(sc)
            pr = presets['t148-altura-arco']
            pr['scenarios'].append(sc['id']); pr['minutes'] = max(pr['minutes'], sc.get('minutes', 3))
    replace_round(d, 't148-', new, presets); save(d)
    print(','.join(presets))


def gen_municion150(seeds=30):
    """F120 (O7): munición escasa desde la altura. Copias de t146-altura-pill48-hill-hold con ammo:3 / ammo:5 (el azul
    lleva N objetos de munición en total, ranura 0); *-noHigh añade fire:noHighAbove. Un preset t150-municion-altura,
    n = 30, sin mods, seed 13300 (= F116/F118, pareadas)."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    base_id = 't146-altura-pill48-hill-hold'
    new, presets = [], {'t150-municion-altura': {'scenarios': [], 'seeds': seeds, 'minutes': 3}}
    for n in (3, 5):
        for arm in ('defecto', 'noHigh'):
            sc = json.loads(json.dumps(by[base_id]))
            sc['id'] = f't150-municion-pill48-hill-ammo{n}-{arm}'
            sc['tags'] = sc['tags'] + [f'ammo:{n}'] + (['fire:noHighAbove'] if arm == 'noHigh' else [])
            sc['note'] = f'F120: copia de {base_id}, + ammo:{n}' + (', + fire:noHighAbove' if arm == 'noHigh' else '')
            new.append(sc)
            pr = presets['t150-municion-altura']
            pr['scenarios'].append(sc['id']); pr['minutes'] = max(pr['minutes'], sc.get('minutes', 3))
    replace_round(d, 't150-', new, presets); save(d)
    print(','.join(presets))


def gen_municion151(seeds=30):
    """F121 (O7): munición escasa desde la altura, versión dura. Copias de t146-altura-pill48-hill-hold con ammo:3 y
    red.count = 96 / 144; *-noHigh añade fire:noHighAbove. Un preset t151-municion-dura, n = 30, sin mods, seed 13300
    (= F120, pareadas)."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    base_id = 't146-altura-pill48-hill-hold'
    new, presets = [], {'t151-municion-dura': {'scenarios': [], 'seeds': seeds, 'minutes': 3}}
    for n in (96, 144):
        for arm in ('defecto', 'noHigh'):
            sc = json.loads(json.dumps(by[base_id]))
            sc['id'] = f't151-municion-dura-pill{n}-ammo3-{arm}'
            sc['red']['count'] = n
            sc['minutes'] = 5  # F121: 48 pillagers ya tardaban ~80 s en F120; 144 no cabe en 3 min
            sc['tags'] = sc['tags'] + ['ammo:3'] + (['fire:noHighAbove'] if arm == 'noHigh' else [])
            sc['note'] = f'F121: copia de {base_id}, red {n}, + ammo:3' + (', + fire:noHighAbove' if arm == 'noHigh' else '')
            new.append(sc)
            pr = presets['t151-municion-dura']
            pr['scenarios'].append(sc['id']); pr['minutes'] = max(pr['minutes'], sc.get('minutes', 3))
    replace_round(d, 't151-', new, presets); save(d)
    print(','.join(presets))


def gen_porpartes152(seeds=30):
    """F122 (O7): ¿por partes paga también contra tiradores? Copia de t132-por-partes-once con threat:pillager,
    red.kind = pillager, red.count = 32; brazos once / w8 / w15 / w30 = redWave:16:S. Un preset t152-por-partes-pill,
    n = 30, sin mods, seed 13400."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    base = 't132-por-partes-once'
    new, presets = [], {'t152-por-partes-pill': {'scenarios': [], 'seeds': seeds, 'minutes': 3}}
    for arm, tag in (('once', None), ('w8', 'redWave:16:8'), ('w15', 'redWave:16:15'), ('w30', 'redWave:16:30')):
        sc = json.loads(json.dumps(by[base]))
        sc['id'] = f't152-por-partes-pill-{arm}'
        sc['red']['kind'] = 'pillager'
        sc['red']['count'] = 32
        sc['tags'] = [('threat:pillager' if t.startswith('threat:') else t) for t in sc['tags']
                      if not t.startswith('redWave:')] + ([tag] if tag else [])
        sc['note'] = f'F122: copia de {base}, 32 pillagers' + (f' + {tag}' if tag else ' (32 a la vez)')
        new.append(sc)
        presets['t152-por-partes-pill']['scenarios'].append(sc['id'])
    replace_round(d, 't152-', new, presets); save(d)
    print(','.join(presets))


def gen_porpartes155(seeds=30):
    """F125 (O7): por partes contra tiradores, versión dura. Copia de gen_porpartes152 con red.count = 48 / 64 y
    brazos once / w8 / w15 = redWave:(count/2):S. Un preset t155-por-partes-pill-duro, n = 30, sin mods, seed 13400."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    base = 't132-por-partes-once'
    pname = 't155-por-partes-pill-duro'
    new, presets = [], {pname: {'scenarios': [], 'seeds': seeds, 'minutes': 3}}
    for count in (48, 64):
        half = count // 2
        for arm, tag in (('once', None), ('w8', f'redWave:{half}:8'), ('w15', f'redWave:{half}:15')):
            sc = json.loads(json.dumps(by[base]))
            sc['id'] = f'{pname}-pill{count}-{arm}'
            sc['red']['kind'] = 'pillager'
            sc['red']['count'] = count
            sc['tags'] = [('threat:pillager' if t.startswith('threat:') else t) for t in sc['tags']
                          if not t.startswith('redWave:')] + ([tag] if tag else [])
            sc['note'] = f'F125: copia de {base}, {count} pillagers' + (f' + {tag}' if tag else f' ({count} a la vez)')
            new.append(sc)
            presets[pname]['scenarios'].append(sc['id'])
    replace_round(d, 't155-', new, presets); save(d)
    print(','.join(presets))


def gen_lod157(seeds=12):
    """F127 (O9): IA por distancia. Copias de t122-tope-400 (400 v 400 espejo, arena:160, sin mods): ctl, n2
    (lod:ai:2:0), n4 (lod:ai:4:0), d32 (lod:ai:4:32). Un preset t157-lod, n = 12, mods vacio, seed 13600."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    base = 't122-tope-400'
    pname = 't157-lod'
    new, presets = [], {pname: {'scenarios': [], 'seeds': seeds, 'minutes': by[base]['minutes']}}
    for arm, tag in (('ctl', None), ('n2', 'lod:ai:2:0'), ('n4', 'lod:ai:4:0'), ('d32', 'lod:ai:4:32')):
        sc = json.loads(json.dumps(by[base]))
        sc['id'] = f'{pname}-{arm}'
        sc['tags'] = [t for t in sc['tags'] if not t.startswith('lod:')] + ([tag] if tag else [])
        sc['note'] = f'F127: copia de {base}' + (f' + {tag}' if tag else ' (control)')
        new.append(sc)
        presets[pname]['scenarios'].append(sc['id'])
    replace_round(d, 't157-', new, presets); save(d)
    print(','.join(presets))


def gen_porpartes158(seeds=30):
    """F128 (O7): un cebo de 2 arqueros (U4 con unit:2) se lleva a parte del enemigo. Copias de t132-por-partes-once:
    once, w15 (redWave:8:15), mont-sin, cebo-pie, cebo-mont, once-d45, cebo-mont-d45. Un preset
    t158-por-partes-cebo, n = 30, sin mods, seed 13700. riderKite ya es valor por defecto: sin etiqueta rider:*."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    base = 't132-por-partes-once'
    pname = 't158-por-partes-cebo'
    mont = 'mix:shield=4,archer=2,archer@m=2'
    cebo = ['unit:2', 'unitInstr:U4=HOSTIGAR@0', 'lure:2']
    arms = (('once', None, [], 30), ('w15', None, ['redWave:8:15'], 30), ('mont-sin', mont, ['lure:2'], 30),
            ('cebo-pie', None, cebo, 30), ('cebo-mont', mont, cebo, 30), ('once-d45', None, [], 45),
            ('cebo-mont-d45', mont, cebo, 45))
    new, presets = [], {pname: {'scenarios': [], 'seeds': seeds, 'minutes': by[base]['minutes']}}
    for arm, role, tags, dist in arms:
        sc = json.loads(json.dumps(by[base]))
        sc['id'] = f'{pname}-{arm}'
        if role:
            sc['blue']['role'] = role
        sc['distance'] = dist
        sc['tags'] = [t for t in sc['tags'] if not t.startswith(('redWave:', 'unit:', 'unitInstr:', 'lure:'))] + tags
        sc['note'] = f'F128: copia de {base}, brazo {arm}'
        new.append(sc)
        presets[pname]['scenarios'].append(sc['id'])
    replace_round(d, 't158-', new, presets); save(d)
    print(','.join(presets))


def gen_cebo160(seeds=30):
    """F130 (O7): 2.º lote del cebo a pie de F128 + control sin instrucción. Copias de t132-por-partes-once:
    once, w15 (redWave:8:15), cebo-pie (unit:2 + HOSTIGAR@0 + lure:2, = F128), pie-sin (unit:2 + lure:2, sin orden).
    Un preset t160-cebo-pie-2, n = 30, sin mods, seed 13900."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    base = 't132-por-partes-once'
    pname = 't160-cebo-pie-2'
    arms = (('once', []), ('w15', ['redWave:8:15']),
            ('cebo-pie', ['unit:2', 'unitInstr:U4=HOSTIGAR@0', 'lure:2']), ('pie-sin', ['unit:2', 'lure:2']))
    new, presets = [], {pname: {'scenarios': [], 'seeds': seeds, 'minutes': by[base]['minutes']}}
    for arm, tags in arms:
        sc = json.loads(json.dumps(by[base]))
        sc['id'] = f'{pname}-{arm}'
        sc['distance'] = 30
        sc['tags'] = [t for t in sc['tags'] if not t.startswith(('redWave:', 'unit:', 'unitInstr:', 'lure:'))] + tags
        sc['note'] = f'F130: copia de {base}, brazo {arm}'
        new.append(sc)
        presets[pname]['scenarios'].append(sc['id'])
    replace_round(d, 't160-', new, presets); save(d)
    print(','.join(presets))


def gen_cebo161(seeds=30):
    """F131 (O7): dosis del cebo a pie. Copias de t132-por-partes-once a 30: once, cebo-1 (unit:1 + U8=HOSTIGAR@0 +
    lure:1), cebo-2 (unit:2 + U4=HOSTIGAR@0 + lure:2, = F128/F130), cebo-4 (unit:2 + U3,U4=HOSTIGAR@0 + lure:4).
    mix:shield=4,archer=4 aparece en orden 4 escudos y 4 arcos (SimRunner.mixRole), asi que U8 (unit:1) y U3+U4
    (unit:2) son arqueros. Un preset t161-cebo-dosis, n = 30, sin mods, seed 14000."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    base = 't132-por-partes-once'
    pname = 't161-cebo-dosis'
    arms = (('once', []),
            ('cebo-1', ['unit:1', 'unitInstr:U8=HOSTIGAR@0', 'lure:1']),
            ('cebo-2', ['unit:2', 'unitInstr:U4=HOSTIGAR@0', 'lure:2']),
            ('cebo-4', ['unit:2', 'unitInstr:U3=HOSTIGAR@0,U4=HOSTIGAR@0', 'lure:4']))
    new, presets = [], {pname: {'scenarios': [], 'seeds': seeds, 'minutes': by[base]['minutes']}}
    for arm, tags in arms:
        sc = json.loads(json.dumps(by[base]))
        sc['id'] = f'{pname}-{arm}'
        sc['distance'] = 30
        sc['tags'] = [t for t in sc['tags'] if not t.startswith(('redWave:', 'unit:', 'unitInstr:', 'lure:'))] + tags
        sc['note'] = f'F131: copia de {base}, brazo {arm}'
        new.append(sc)
        presets[pname]['scenarios'].append(sc['id'])
    replace_round(d, 't161-', new, presets); save(d)
    print(','.join(presets))


def gen_cebo163(seeds=30):
    """F133 (O7): 2.o lote de la dosis del cebo (seed 14200). Los 4 brazos de F131 identicos + cebo-2u1 (unit:1 +
    U7,U8=HOSTIGAR@0 + lure:2): dos arqueros en dos unidades de 1 (indices 6 y 7 = los 2 ultimos que marca lure:2).
    Un preset t163-cebo-dosis-2, n = 30, sin mods."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    base = 't132-por-partes-once'
    pname = 't163-cebo-dosis-2'
    arms = (('once', []),
            ('cebo-1', ['unit:1', 'unitInstr:U8=HOSTIGAR@0', 'lure:1']),
            ('cebo-2', ['unit:2', 'unitInstr:U4=HOSTIGAR@0', 'lure:2']),
            ('cebo-4', ['unit:2', 'unitInstr:U3=HOSTIGAR@0,U4=HOSTIGAR@0', 'lure:4']),
            ('cebo-2u1', ['unit:1', 'unitInstr:U7=HOSTIGAR@0,U8=HOSTIGAR@0', 'lure:2']))
    new, presets = [], {pname: {'scenarios': [], 'seeds': seeds, 'minutes': by[base]['minutes']}}
    for arm, tags in arms:
        sc = json.loads(json.dumps(by[base]))
        sc['id'] = f'{pname}-{arm}'
        sc['distance'] = 30
        sc['tags'] = [t for t in sc['tags'] if not t.startswith(('redWave:', 'unit:', 'unitInstr:', 'lure:'))] + tags
        sc['note'] = f'F133: copia de {base}, brazo {arm}'
        new.append(sc)
        presets[pname]['scenarios'].append(sc['id'])
    replace_round(d, 't163-', new, presets); save(d)
    print(','.join(presets))


def gen_cebo165(seeds=30):
    """F135 (O7): cebo de 1 arquero contra 16/24/32 vindicadores. Copias de t132-por-partes-once a 30 cambiando solo
    red.count: once-N y cebo1-N (unit:1 + U8=HOSTIGAR@0 + lure:1, = cebo-1 de F133). Un preset t165-cebo-duro,
    n = 30, sin mods, seed 14400."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    base = 't132-por-partes-once'
    pname = 't165-cebo-duro'
    cebo = ['unit:1', 'unitInstr:U8=HOSTIGAR@0', 'lure:1']
    new, presets = [], {pname: {'scenarios': [], 'seeds': seeds, 'minutes': by[base]['minutes']}}
    for n in (16, 24, 32):
        for arm, tags in (('once', []), ('cebo1', cebo)):
            sc = json.loads(json.dumps(by[base]))
            sc['id'] = f'{pname}-{arm}-{n}'
            sc['distance'] = 30
            sc['red']['count'] = n
            sc['tags'] = [t for t in sc['tags']
                          if not t.startswith(('redWave:', 'unit:', 'unitInstr:', 'lure:'))] + tags
            sc['note'] = f'F135: copia de {base}, brazo {arm}, {n} vindicadores'
            new.append(sc)
            presets[pname]['scenarios'].append(sc['id'])
    replace_round(d, 't165-', new, presets); save(d)
    print(','.join(presets))


def gen_foco156(seeds=30):
    """F126 (O7): foco con cupo. t156-foco-cupo-pist = copias de t124-veterania-pist-r3 + off:rankBand (r3-foco,
    r3-sinfoco + off:rankFocus, r3-cupo2/3 + focus:quota:K); t156-foco-cupo-espejo = copias de t135-foco-capa-8
    (capa-8, siembra-8 + focus:open + focus:seed, siembra-cupo3-8 + focus:quota:3). n = 30, mods=bestiario, seed 13500."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new = []
    presets = {'t156-foco-cupo-pist': {'scenarios': [], 'seeds': seeds, 'minutes': 3},
               't156-foco-cupo-espejo': {'scenarios': [], 'seeds': seeds, 'minutes': 3}}
    arms = (('t156-foco-cupo-pist', 'r3-foco', 't124-veterania-pist-r3', ['off:rankBand']),
            ('t156-foco-cupo-pist', 'r3-sinfoco', 't124-veterania-pist-r3', ['off:rankBand', 'off:rankFocus']),
            ('t156-foco-cupo-pist', 'r3-cupo2', 't124-veterania-pist-r3', ['off:rankBand', 'focus:quota:2']),
            ('t156-foco-cupo-pist', 'r3-cupo3', 't124-veterania-pist-r3', ['off:rankBand', 'focus:quota:3']),
            ('t156-foco-cupo-espejo', 'capa-8', 't135-foco-capa-8', []),
            ('t156-foco-cupo-espejo', 'siembra-8', 't135-foco-capa-8', ['focus:open', 'focus:seed']),
            ('t156-foco-cupo-espejo', 'siembra-cupo3-8', 't135-foco-capa-8', ['focus:open', 'focus:seed', 'focus:quota:3']))
    for pname, arm, base_id, tags in arms:
        sc = json.loads(json.dumps(by[base_id]))
        sc['id'] = f'{pname}-{arm}'
        sc['tags'] = list(sc['tags']) + tags
        sc['note'] = f'F126: copia de {base_id}' + (' + ' + ' + '.join(tags) if tags else '')
        new.append(sc)
        pr = presets[pname]
        pr['scenarios'].append(sc['id']); pr['minutes'] = max(pr['minutes'], sc['minutes'])
    replace_round(d, 't156-', new, presets); save(d)
    print(','.join(presets))


def gen_retirada159(seeds=30):
    """F129 (O3): disparador por fuerza (retreat:force:1500) y cabezas con denominador fijo (retreat:early0:5).
    Copias de t140-r32-espera (instructionAt:9999) cambiando red.count / red.kind y la etiqueta; d45-* = copias de
    t140-d45-early-4. Un preset t159-retirada-fuerza, n = 30, mods=bestiario, seed 12000 (= F93/F109)."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    pname = 't159-retirada-fuerza'
    force, early0 = 'retreat:force:1500', 'retreat:early0:5'
    arms = (('r32-espera', 't140-r32-espera', 32, 'vindicator', None),
            ('r32-force', 't140-r32-espera', 32, 'vindicator', force),
            ('r48-espera', 't140-r32-espera', 48, 'vindicator', None),
            ('r48-force', 't140-r32-espera', 48, 'vindicator', force),
            ('r48-early0-5', 't140-r32-espera', 48, 'vindicator', early0),
            ('d45-force', 't140-d45-early-4', None, None, force),
            ('d45-early0-5', 't140-d45-early-4', None, None, early0),
            ('p64-espera', 't140-r32-espera', 64, 'pillager', None),
            ('p64-force', 't140-r32-espera', 64, 'pillager', force),
            ('p64-early0-5', 't140-r32-espera', 64, 'pillager', early0))
    new, presets = [], {pname: {'scenarios': [], 'seeds': seeds, 'minutes': 2}}
    for arm, base_id, count, kind, tag in arms:
        sc = json.loads(json.dumps(by[base_id]))
        sc['id'] = f't159-{arm}'
        if count is not None:
            sc['red']['count'] = count
        if kind is not None:
            sc['red']['kind'] = kind
            sc['tags'] = [f'threat:{kind}' if t.startswith('threat:') else t for t in sc['tags']]
        tags = [t for t in sc['tags'] if not t.startswith(('retreat:early:', 'instructionAt:'))]
        tags += [tag] if tag else ['instructionAt:9999']
        sc['tags'] = tags
        sc['note'] = f'F129: copia de {base_id}, brazo {arm}'
        new.append(sc)
        presets[pname]['scenarios'].append(sc['id']); presets[pname]['minutes'] = max(presets[pname]['minutes'], sc['minutes'])
    replace_round(d, 't159-', new, presets); save(d)
    print(','.join(presets))


def gen_retirada166(seeds=30):
    """F136 (O3): 2.o lote del disparador por fuerza (otra semilla) + brazo T = 1340. Mismas bases que F129
    (gen_retirada159), sin early0-5. Un preset t166-retirada-fuerza-2, n = 30, mods=bestiario, seed 14600."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    pname = 't166-retirada-fuerza-2'
    f15, f13 = 'retreat:force:1500', 'retreat:force:1340'
    arms = (('r32-espera', 't140-r32-espera', 32, 'vindicator', None),
            ('r32-force', 't140-r32-espera', 32, 'vindicator', f15),
            ('r32-force1340', 't140-r32-espera', 32, 'vindicator', f13),
            ('r48-espera', 't140-r32-espera', 48, 'vindicator', None),
            ('r48-force', 't140-r32-espera', 48, 'vindicator', f15),
            ('r48-force1340', 't140-r32-espera', 48, 'vindicator', f13),
            ('d45-force', 't140-d45-early-4', None, None, f15),
            ('p64-espera', 't140-r32-espera', 64, 'pillager', None),
            ('p64-force', 't140-r32-espera', 64, 'pillager', f15),
            ('p64-force1340', 't140-r32-espera', 64, 'pillager', f13))
    new, presets = [], {pname: {'scenarios': [], 'seeds': seeds, 'minutes': 2}}
    for arm, base_id, count, kind, tag in arms:
        sc = json.loads(json.dumps(by[base_id]))
        sc['id'] = f't166-{arm}'
        if count is not None:
            sc['red']['count'] = count
        if kind is not None:
            sc['red']['kind'] = kind
            sc['tags'] = [f'threat:{kind}' if t.startswith('threat:') else t for t in sc['tags']]
        tags = [t for t in sc['tags'] if not t.startswith(('retreat:early:', 'instructionAt:'))]
        tags += [tag] if tag else ['instructionAt:9999']
        sc['tags'] = tags
        sc['note'] = f'F136: copia de {base_id}, brazo {arm}'
        new.append(sc)
        presets[pname]['scenarios'].append(sc['id']); presets[pname]['minutes'] = max(presets[pname]['minutes'], sc['minutes'])
    replace_round(d, 't166-', new, presets); save(d)
    print(','.join(presets))


def gen_dispersion162(seeds=30):
    """F132 (O6): dispersion contra el rayo de Tremorzilla (spread:S -> SimExtras.spreadTick). Copias exactas de
    t147-kite-hostil-mixto-defecto; -spread4 / -spread7 = + spread:4 / spread:7. Un preset t162-tremor-spread,
    n = 30, mods=bestiario, seed 14100."""
    d = load()
    base = 't147-kite-hostil-mixto-defecto'
    rows = (('t162-mixto-defecto', base, {}), ('t162-mixto-spread4', base, {'tags': ['spread:4']}),
            ('t162-mixto-spread7', base, {'tags': ['spread:7']}))
    presets = _copies(d, rows, 't162-', 'F132', lambda sid: 't162-tremor-spread', seeds)
    save(d); print(','.join(presets))


def gen_escala164(seeds=10):
    """F134 (O8): consulta corta de kite salvo enemigo grande cerca (perf:kiteLazy -> FieldManual.simKiteLazy).
    t164-kite-lazy (sin mods): copias de t96-400-arcos (del preset t114-base400); t164-kite-lazy-ignis (bestiario):
    copias de t88-ignis (del preset t88-defecto-ignis). -lazy = + perf:kiteLazy. n = 10, seed 14300."""
    d = load()
    lazy = {'tags': ['perf:kiteLazy']}
    rows = (('t164-arcos', 't96-400-arcos', {}), ('t164-arcos-lazy', 't96-400-arcos', lazy),
            ('t164-ignis', 't88-ignis', {}), ('t164-ignis-lazy', 't88-ignis', lazy))
    presets = _copies(d, rows, 't164-', 'F134',
                      lambda sid: 't164-kite-lazy-ignis' if 'ignis' in sid else 't164-kite-lazy', seeds)
    save(d); print(','.join(presets))


def gen_ladder167(seeds=10):
    """F137 (O8): solo medida, LADDER partido en cinco (Perf.LADDER_*). Sin mods, seed 14700, n = 10.
    t167-ladder: copias exactas de t96-400-arcos y t96-scale-400; t167-ladder-800: copia de t122-tope-400 (arena:160)."""
    d = load()
    rows = (('t167-arcos', 't96-400-arcos', {}), ('t167-mixto', 't96-scale-400', {}),
            ('t167-tope400', 't122-tope-400', {}))
    presets = _copies(d, rows, 't167-', 'F137',
                      lambda sid: 't167-ladder-800' if 'tope' in sid else 't167-ladder', seeds)
    save(d); print(','.join(presets))


def gen_apply171(seeds=10):
    """F141 (O8): solo medida, LADDER_APPLY partido por peldaño (perf_APPLY_<RUNG>, cnt_APPLY_<RUNG>). Como
    gen_ladder167 con prefijo t171, sin mods, seed 14900, n = 10. t171-apply: arcos + mixto; t171-apply-800: tope400."""
    d = load()
    rows = (('t171-arcos', 't96-400-arcos', {}), ('t171-mixto', 't96-scale-400', {}),
            ('t171-tope400', 't122-tope-400', {}))
    presets = _copies(d, rows, 't171-', 'F141',
                      lambda sid: 't171-apply-800' if 'tope' in sid else 't171-apply', seeds)
    save(d); print(','.join(presets))


def gen_dispersion168(seeds=30):
    """F138 (O6): 2.o lote de gen_dispersion162 (mismos brazos, prefijo t168). Un preset t168-tremor-spread, n = 30,
    mods=bestiario, seed 14800."""
    d = load()
    base = 't147-kite-hostil-mixto-defecto'
    rows = (('t168-mixto-defecto', base, {}), ('t168-mixto-spread4', base, {'tags': ['spread:4']}),
            ('t168-mixto-spread7', base, {'tags': ['spread:7']}))
    presets = _copies(d, rows, 't168-', 'F138', lambda sid: 't168-tremor-spread', seeds)
    save(d); print(','.join(presets))


def gen_multiplicador169(seeds=30):
    """F139 (O7): multiplicador de fuerza, 3.er escenario, guardias contra guardias cuerpo a cuerpo. Copias de
    mirror-melee-20 con blue.count = 8, rango 1, off:morale, probe:hp y 3 minutos (como F85). espejo-8 = rojo Rally
    espejo (8); gv-N = rojo Guard Villagers nativo (tag norally:red) con red.count = N. Un preset
    t169-multiplicador-gvg, n = 30, sin mods, seed 15100."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {'t169-multiplicador-gvg': {'scenarios': [], 'seeds': seeds, 'minutes': 3}}
    for label, n in (('espejo-8', None), ('gv-8', 8), ('gv-12', 12), ('gv-16', 16), ('gv-24', 24)):
        sc = json.loads(json.dumps(by['mirror-melee-20']))
        sc['id'] = f't169-gvg-{label}'
        sc['blue']['count'] = 8
        sc['blue']['rank'] = 1
        sc['minutes'] = 3
        sc['tags'] = list(sc.get('tags', [])) + ['off:morale', 'probe:hp'] + (['norally:red'] if n else [])
        if n:
            sc['red'] = {'count': n}
        sc['note'] = 'F139: copia de mirror-melee-20, 8 Rally, rango 1, off:morale, probe:hp' + \
            (f', rojo norally:red x {n}' if n else ', rojo Rally espejo x 8 (control)')
        new.append(sc)
        presets['t169-multiplicador-gvg']['scenarios'].append(sc['id'])
    replace_round(d, 't169-', new, presets); save(d)
    print(','.join(presets))


def gen_dispersion170(seeds=30):
    """F140 (O6): 3.er lote de gen_dispersion162/168, solo defecto y spread7 (prefijo t170). Un preset
    t170-tremor-spread, n = 30, mods=bestiario, seed 15200."""
    d = load()
    base = 't147-kite-hostil-mixto-defecto'
    rows = (('t170-mixto-defecto', base, {}), ('t170-mixto-spread7', base, {'tags': ['spread:7']}))
    presets = _copies(d, rows, 't170-', 'F140', lambda sid: 't170-tremor-spread', seeds)
    save(d); print(','.join(presets))


def gen_fuerza172(seeds=30):
    """F142 (O3): ¿retreat:force:1500 generaliza fuera de los vindicadores? Copias exactas de t88-ignis (8 arcos
    netherita+ contra Ignis, kiteBig por defecto), t88-pax48 (8 arcos contra 48 Pax, arena 160) y, como contexto que
    se pierde, t88-ignis con rol melee y sin tier (= hierro; el manual: ni 64 de hierro ganan a Ignis). A cada una se
    le añade la instrucción en espera RETIRARSE con refugio-casa a 16 como en t140/t166; espera = instructionAt:9999,
    force = retreat:force:1500. Dos presets (la arena se fija por preset): t172-fuerza-ig (ig + pierde, arena 96) y
    t172-fuerza-pax (arena 160). n = 30, mods=bestiario, seed 15300 (pareadas en cada contexto)."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    retreat = ['refuge:16', 'nostuck', 'instruction:RETIRARSE', 'retreat:flee', 'refuge:house']
    ctx = (('ig', 't88-ignis', 't172-fuerza-ig', None),
           ('pierde', 't88-ignis', 't172-fuerza-ig', 'melee'),
           ('pax', 't88-pax48', 't172-fuerza-pax', None))
    new, presets = [], {}
    for name, base_id, pname, role in ctx:
        for arm, tag in (('espera', 'instructionAt:9999'), ('force', 'retreat:force:1500')):
            sc = json.loads(json.dumps(by[base_id]))
            sc['id'] = f't172-{name}-{arm}'
            if role:
                sc['blue']['role'] = role
                sc['tags'] = [t for t in sc['tags'] if not t.startswith('tier:')]
            sc['tags'] = sc['tags'] + [t for t in retreat if t not in sc['tags']] + [tag]
            sc['note'] = f'F142: copia de {base_id}' + (f', rol {role}, sin tier (hierro)' if role else '') + \
                f', RETIRARSE en espera refugio 16, brazo {arm}'
            new.append(sc)
            pr = presets.setdefault(pname, {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})
            pr['scenarios'].append(sc['id']); pr['minutes'] = max(pr['minutes'], sc['minutes'])
    replace_round(d, 't172-', new, presets); save(d)
    print(','.join(presets))


def gen_closer173(seeds=10):
    """F144 (O8): REPOSITION_CLOSER no rehace un camino que ya va a <= 3 bloques del sitio (perf:closerReuse ->
    Tactics.simCloserReuse). Como gen_apply171 con prefijo t173, sin mods, seed 15500, n = 10, semillas pareadas.
    t173-closer: arcos + mixto (hoy / reuse); t173-closer-800: tope400 (hoy / reuse)."""
    d = load()
    reuse = {'tags': ['perf:closerReuse']}
    rows = (('t173-arcos-hoy', 't96-400-arcos', {}), ('t173-arcos-reuse', 't96-400-arcos', reuse),
            ('t173-mixto-hoy', 't96-scale-400', {}), ('t173-mixto-reuse', 't96-scale-400', reuse),
            ('t173-tope400-hoy', 't122-tope-400', {}), ('t173-tope400-reuse', 't122-tope-400', reuse))
    presets = _copies(d, rows, 't173-', 'F144',
                      lambda sid: 't173-closer-800' if 'tope' in sid else 't173-closer', seeds)
    save(d); print(','.join(presets))


def gen_closer177(seeds=10):
    """F149 (O8): de quien es el camino lejano de REPOSITION_CLOSER (closerEndTarget / EndOurs / EndOther, NewTarget,
    Spot3 / SpotFar) con perf:closerReuse. Copia de gen_closer176 con prefijo t177, sin mods, seed 15500 (= F144/F148),
    n = 10. Preset t177-closer."""
    d = load()
    reuse = {'tags': ['perf:closerReuse']}
    rows = (('t177-arcos-reuse', 't96-400-arcos', reuse), ('t177-mixto-reuse', 't96-scale-400', reuse))
    presets = _copies(d, rows, 't177-', 'F149', lambda sid: 't177-closer', seeds)
    save(d); print(','.join(presets))


def gen_aldea180(seeds=30):
    """F152 (O2): aldea del juego contra 32 Pax, solo cambia la composicion de los 8. Copias de t110-aldea-juego-sincob
    con red.count = 32 y el rol azul: e4a4 (control), e6a2, e2a6, s4a4 (scutum). Un preset t180-aldea-pax32, n = 30,
    mods=bestiario, seed 16400."""
    d = load()
    base = 't110-aldea-juego-sincob'
    rows = (('t180-aldea32-e4a4', base, {'red': 32}),
            ('t180-aldea32-e6a2', base, {'red': 32, 'role': 'mix:shield=6,archer=2'}),
            ('t180-aldea32-e2a6', base, {'red': 32, 'role': 'mix:shield=2,archer=6'}),
            ('t180-aldea32-s4a4', base, {'red': 32, 'role': 'mix:scutum=4,archer=4'}))
    presets = _copies(d, rows, 't180-', 'F152', lambda sid: 't180-aldea-pax32', seeds)
    save(d); print(','.join(presets))


def gen_escudos179(seeds=30):
    """F151 (O7): cuando y como mueren los escudos a 4:1. Copias de t132-por-partes-once a 30 bloques, sin
    redWave:/unit:/unitInstr:/lure:, + probe:deaths (F66): once-16 (red.count 16) y once-32 (red.count 32, = once-32
    de F150 + la sonda). Un preset t179-escudos, n = 30, sin mods, seed 16200 (= F150)."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    base = 't132-por-partes-once'
    pname = 't179-escudos'
    new, presets = [], {pname: {'scenarios': [], 'seeds': seeds, 'minutes': by[base]['minutes']}}
    for arm, count in (('once-16', 16), ('once-32', 32)):
        sc = json.loads(json.dumps(by[base]))
        sc['id'] = f'{pname}-{arm}'
        sc['distance'] = 30
        sc['red']['count'] = count
        sc['tags'] = [t for t in sc['tags'] if not t.startswith(('redWave:', 'unit:', 'unitInstr:', 'lure:'))] \
            + ['probe:deaths']
        sc['note'] = f'F151: copia de {base}, {count} vindicadores + probe:deaths'
        new.append(sc)
        presets[pname]['scenarios'].append(sc['id'])
    replace_round(d, 't179-', new, presets); save(d)
    print(','.join(presets))


def gen_cebo178(seeds=30):
    """F150 (O7): dosis del cebo contra 32 vindicadores. Copias de t132-por-partes-once a 30 con red.count = 32:
    once-32, cebo1-32 (unit:1 + U8), cebo2-32 (unit:1 + U7,U8), cebo4-32 (unit:2 + U3,U4). lure:k marca los k
    ultimos azules = los arqueros (indices 4-7 de mix:shield=4,archer=4) de las unidades con orden. Un preset
    t178-cebo-dosis-32, n = 30, sin mods, seed 16200."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    base = 't132-por-partes-once'
    pname = 't178-cebo-dosis-32'
    arms = (('once-32', []),
            ('cebo1-32', ['unit:1', 'unitInstr:U8=HOSTIGAR@0', 'lure:1']),
            ('cebo2-32', ['unit:1', 'unitInstr:U7=HOSTIGAR@0,U8=HOSTIGAR@0', 'lure:2']),
            ('cebo4-32', ['unit:2', 'unitInstr:U3=HOSTIGAR@0,U4=HOSTIGAR@0', 'lure:4']))
    new, presets = [], {pname: {'scenarios': [], 'seeds': seeds, 'minutes': by[base]['minutes']}}
    for arm, tags in arms:
        sc = json.loads(json.dumps(by[base]))
        sc['id'] = f'{pname}-{arm}'
        sc['distance'] = 30
        sc['red']['count'] = 32
        sc['tags'] = [t for t in sc['tags'] if not t.startswith(('redWave:', 'unit:', 'unitInstr:', 'lure:'))] + tags
        sc['note'] = f'F150: copia de {base}, brazo {arm}, 32 vindicadores'
        new.append(sc)
        presets[pname]['scenarios'].append(sc['id'])
    replace_round(d, 't178-', new, presets); save(d)
    print(','.join(presets))


def gen_closer176(seeds=10):
    """F148 (O8): contadores de REPOSITION_CLOSER (closerDone / NoEnd / Far6 / Far12 / FarMax) con perf:closerReuse.
    Como gen_closer173 con prefijo t176, solo brazos reuse, sin mods, seed 15500 (= F144), n = 10. Preset t176-closer."""
    d = load()
    reuse = {'tags': ['perf:closerReuse']}
    rows = (('t176-arcos-reuse', 't96-400-arcos', reuse), ('t176-mixto-reuse', 't96-scale-400', reuse))
    presets = _copies(d, rows, 't176-', 'F148', lambda sid: 't176-closer', seeds)
    save(d); print(','.join(presets))


def gen_zombie174(seeds=30):
    """F145: ¿t5-final-zombie-mele-base regresó o es ruido? Un preset t174-zombie-mele con el escenario ORIGINAL
    (mismo id, sin copia, para parear semilla a semilla con la referencia 20261108-191727-t5-check-zombie, commit
    48bfdbc), n = 30, minutes como t5-check-zombie. Lanzar sin mods, seed 1 (semillas 1-30 como la referencia)."""
    d = load()
    ref = d['presets']['t5-check-zombie']
    presets = {'t174-zombie-mele': {'scenarios': ['t5-final-zombie-mele-base'], 'seeds': seeds,
                                    'minutes': ref['minutes']}}
    replace_round(d, 't174-', [], presets); save(d)
    print(','.join(presets))


def gen_lod175(seeds=20):
    """F147 (O9): LOD simetrico. Copias de t122-tope-400 con red {"count": 320} (400 azul v 320 rojo; el resto del
    rojo hereda del azul) y SIN la etiqueta mirror: ctl, n2 (lod:ai:2:0), n3 (lod:ai:3:0); minutes = 4. Un preset
    t175-lod, n = 20, mods vacio, seed 16000."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    base = 't122-tope-400'
    pname = 't175-lod'
    new, presets = [], {pname: {'scenarios': [], 'seeds': seeds, 'minutes': 4}}
    for arm, tag in (('ctl', None), ('n2', 'lod:ai:2:0'), ('n3', 'lod:ai:3:0')):
        sc = json.loads(json.dumps(by[base]))
        sc['id'] = f'{pname}-{arm}'
        sc['tags'] = [t for t in sc['tags'] if not t.startswith('lod:') and t != 'mirror'] + ([tag] if tag else [])
        sc['red'] = {'count': 320}
        sc['minutes'] = 4
        sc['note'] = f'F147: copia de {base}, 400 v 320, sin mirror' + (f' + {tag}' if tag else ' (control)')
        new.append(sc)
        presets[pname]['scenarios'].append(sc['id'])
    replace_round(d, 't175-', new, presets); save(d)
    print(','.join(presets))


def gen_nostuck181(seeds=20):
    """F153 (O9): 400 v 320, ¿la pelea se para o la corta stuck? Copia de t175-lod-ctl (escenario de F147) + nostuck,
    minutes = 4. Un preset t181-nostuck, n = 20, mods vacio, seed 16000 (pareado con la serie 1 de F147)."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    base = 't175-lod-ctl'
    pname = 't181-nostuck'
    sc = json.loads(json.dumps(by[base]))
    sc['id'] = 't181-ctl-nostuck'
    sc['tags'] = [t for t in sc['tags'] if t != 'nostuck'] + ['nostuck']
    sc['minutes'] = 4
    sc['note'] = f'F153: copia de {base} (400 v 320) + nostuck'
    presets = {pname: {'scenarios': [sc['id']], 'seeds': seeds, 'minutes': 4}}
    replace_round(d, 't181-', [sc], presets); save(d)
    print(','.join(presets))


def gen_gvg182(seeds=30):
    """F155 (O7): ablacion gvg. Copias exactas de t169-gvg-gv-8 (8 Rally rango 1, off:morale, probe:hp, rojo 8
    norally:red, 3 minutos) con una sola etiqueta por brazo: gv8-rally (control), gv8-sinblanco (+ off:group:target),
    gv8-solo (+ off:group). Un preset t182-gvg-ablacion, n = 30, sin mods, seed 15100 (pareada con F139)."""
    d = load()
    base = 't169-gvg-gv-8'
    rows = (('t182-gv8-rally', base, {}),
            ('t182-gv8-sinblanco', base, {'tags': ['off:group:target']}),
            ('t182-gv8-solo', base, {'tags': ['off:group']}))
    presets = _copies(d, rows, 't182-', 'F155', lambda sid: 't182-gvg-ablacion', seeds)
    save(d); print(','.join(presets))


def gen_aldea183(seeds=30):
    """F156 (O2): 2.o lote del scutum en la aldea contra 32 Pax. Copias exactas de t180-aldea32-e4a4 (control) y
    t180-aldea32-s4a4 (F152) sin cambios. Un preset t183-aldea-scutum, n = 30, mods=bestiario, seed 16500."""
    d = load()
    rows = (('t183-aldea32-e4a4', 't180-aldea32-e4a4', {}),
            ('t183-aldea32-s4a4', 't180-aldea32-s4a4', {}))
    presets = _copies(d, rows, 't183-', 'F156', lambda sid: 't183-aldea-scutum', seeds)
    save(d); print(','.join(presets))


def gen_closer185(seeds=30):
    """F158 (O8): REPOSITION_CLOSER cede el camino en curso si ya acaba a <= 3 bloques del blanco (perf:closerYield ->
    Tactics.simCloserYield). Prefijo t185, sin mods, seed 15500 (= F144/F148/F149), n = 30. Preset t185-closer."""
    d = load()
    yld = {'tags': ['perf:closerYield']}
    rows = (('t185-arcos-base', 't96-400-arcos', {}), ('t185-arcos-yield', 't96-400-arcos', yld),
            ('t185-mixto-base', 't96-scale-400', {}), ('t185-mixto-yield', 't96-scale-400', yld))
    presets = _copies(d, rows, 't185-', 'F158', lambda sid: 't185-closer', seeds)
    save(d); print(','.join(presets))


def gen_emboscada184(seeds=30):
    """F157 (O7): emboscada azul (E5, enlace AMBUSH de PlanV2). Copias exactas de planner2-ambush-base (control,
    plan:hold) y planner2-ambush (plan:ambush) a 15 rojos (sin cambios) y a 22 rojos. Un preset t184-emboscada,
    n = 30, sin mods, seed 16600. Cada pareja solo difiere en plan:hold / plan:ambush."""
    d = load()
    rows = (('t184-base-15', 'planner2-ambush-base', {}),
            ('t184-ambush-15', 'planner2-ambush', {}),
            ('t184-base-22', 'planner2-ambush-base', {'red': 22}),
            ('t184-ambush-22', 'planner2-ambush', {'red': 22}))
    presets = _copies(d, rows, 't184-', 'F157', lambda sid: 't184-emboscada', seeds)
    save(d); print(','.join(presets))


def gen_gvg186(seeds=30):
    """F159 (O7): ¿Rally pierde el gvg por la retirada con vida baja? Copias exactas de t169-gvg-gv-8 (control y
    + off:lowRetreat) y de t169-gvg-gv-12 (+ off:lowRetreat). Un preset t186-gvg-retirada, n = 30, sin mods,
    seed 15100 (pareada con F139/F155)."""
    d = load()
    off = {'tags': ['off:lowRetreat']}
    rows = (('t186-gv8-rally', 't169-gvg-gv-8', {}),
            ('t186-gv8-sinretirada', 't169-gvg-gv-8', off),
            ('t186-gv12-sinretirada', 't169-gvg-gv-12', off))
    presets = _copies(d, rows, 't186-', 'F159', lambda sid: 't186-gvg-retirada', seeds)
    save(d); print(','.join(presets))


def gen_emboscada187(seeds=30):
    """F160 (O7): emboscada azul en escenario duro. Copias de planner2-ambush-base (plan:hold) y planner2-ambush
    (plan:ambush) cambiando solo el rojo: 48 zombis, 16 y 24 vindicadores (nativos). Un preset t187-emboscada-dura,
    n = 30, sin mods, seed 16700."""
    d = load()
    vind = {'kind': 'vindicator', 'role': 'native'}
    rows = []
    for name, ch in (('zombi-48', {'red': 48}), ('vind-16', {'red': 16, 'redSpec': vind}),
                     ('vind-24', {'red': 24, 'redSpec': vind})):
        rows.append((f't187-base-{name}', 'planner2-ambush-base', ch))
        rows.append((f't187-ambush-{name}', 'planner2-ambush', ch))
    presets = _copies(d, rows, 't187-', 'F160', lambda sid: 't187-emboscada-dura', seeds)
    save(d); print(','.join(presets))


def gen_split188(seeds=20):
    """F161 (O9): que hacen los supervivientes de 400 v 320 cuando la pelea se para (~63 s). Copia de t181-ctl-nostuck
    (escenario de F153) + probe:split, minutes = 3 (la ficha pide 2,5; minutes es entero en SimScenario). Un preset
    t188-split, n = 20, mods vacio, seed 16000 (pareado con F147 / F153)."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    base = 't181-ctl-nostuck'
    pname = 't188-split'
    sc = json.loads(json.dumps(by[base]))
    sc['id'] = 't188-split'
    sc['tags'] = [t for t in sc['tags'] if t != 'probe:split'] + ['probe:split']
    sc['minutes'] = 3
    sc['note'] = f'F161: copia de {base} (400 v 320, nostuck) + probe:split'
    presets = {pname: {'scenarios': [sc['id']], 'seeds': seeds, 'minutes': 3}}
    replace_round(d, 't188-', [sc], presets); save(d)
    print(','.join(presets))


def gen_gvg189(seeds=30):
    """F162 (O7): ablacion gvg sin la retirada por vida baja. Copias de t169-gvg-gv-8 con off:lowRetreat en los tres
    brazos y una etiqueta mas: gv8-nr (control = t186-gv8-sinretirada), gv8-nr-sinblanco (+ off:group:target),
    gv8-nr-solo (+ off:group). Un preset t189-gvg-grupo, n = 30, sin mods, seed 15100 (pareada con F139/F155/F159)."""
    d = load()
    base = 't169-gvg-gv-8'
    rows = (('t189-gv8-nr', base, {'tags': ['off:lowRetreat']}),
            ('t189-gv8-nr-sinblanco', base, {'tags': ['off:lowRetreat', 'off:group:target']}),
            ('t189-gv8-nr-solo', base, {'tags': ['off:lowRetreat', 'off:group']}))
    presets = _copies(d, rows, 't189-', 'F162', lambda sid: 't189-gvg-grupo', seeds)
    save(d); print(','.join(presets))


def gen_emboscada190(seeds=30):
    """F164 (O7): gen_emboscada187 solo con la dureza vind-24 (2.o lote de vind-24) y la telemetria por unidad de
    SimExtras (u1Dead, u2Dead, u1DeadAtSpring, u2ContactS, u1FirstDeathS, missingCapS). Un preset
    t190-emboscada-unidad, n = 30, sin mods, seed 16900."""
    d = load()
    ch = {'red': 24, 'redSpec': {'kind': 'vindicator', 'role': 'native'}}
    rows = (('t190-vind-24-base', 'planner2-ambush-base', ch), ('t190-vind-24-ambush', 'planner2-ambush', ch))
    presets = _copies(d, rows, 't190-', 'F164', lambda sid: 't190-emboscada-unidad', seeds)
    save(d); print(','.join(presets))


def gen_reorder193(seeds=20):
    """F167 (O9): ¿la pelea 400 v 320 se para porque caduca la orden de ataque a los 60 s? t193-split-ctl = copia de
    t188-split; t193-split-reorder = + reorder:30 (SimRunner.reorderTick). Contadores uo:SOURCE:KIND (UnitOrders).
    Un preset t193-reorder, n = 20, mods vacio, seed 16000 (pareado con F153 / F161), 3 min."""
    d = load()
    rows = (('t193-split-ctl', 't188-split', {}), ('t193-split-reorder', 't188-split', {'tags': ['reorder:30']}))
    presets = _copies(d, rows, 't193-', 'F167', lambda sid: 't193-reorder', seeds)
    save(d); print(','.join(presets))


def gen_closer194(seeds=30):
    """F166 (O8): 2.o lote de perf:closerYield en 2 x 2 con la pelea viva (reorder:30 de F167). Copias de
    t185-arcos-base / t185-arcos-yield, sin y con reorder:30. Un preset t194-closer, n = 30, sin mods, seed 17300."""
    d = load()
    ro = {'tags': ['reorder:30']}
    rows = (('t194-arcos-base', 't185-arcos-base', {}), ('t194-arcos-yield', 't185-arcos-yield', {}),
            ('t194-arcos-base-ro', 't185-arcos-base', ro), ('t194-arcos-yield-ro', 't185-arcos-yield', ro))
    presets = _copies(d, rows, 't194-', 'F166', lambda sid: 't194-closer', seeds)
    save(d); print(','.join(presets))


def gen_emboscada195(seeds=30):
    """F168 (O7): emboscada con punto de espera de verdad. Copias de t190-vind-24-base (plan:hold) y
    t190-vind-24-ambush (plan:ambush) + ambushwait:20:0 (U2 teletransportada 20 bloques a la izquierda al empezar el
    plan), y lo mismo + ambushtrig:SEEN. Un preset t195-emboscada-flanco, n = 30, sin mods, seed 16900 (= F164)."""
    d = load()
    w = ['ambushwait:20:0']
    rows = (('t195-vind-24-base', 't190-vind-24-base', {}),
            ('t195-vind-24-flanco', 't190-vind-24-ambush', {'tags': w}),
            ('t195-vind-24-flanco-visto', 't190-vind-24-ambush', {'tags': w + ['ambushtrig:SEEN']}))
    presets = _copies(d, rows, 't195-', 'F168', lambda sid: 't195-emboscada-flanco', seeds)
    save(d); print(','.join(presets))


def gen_escolta196(seeds=30):
    """F169: ¿t17-escolta-esqueletos-escudo-defender regresó o es ruido? Un preset t196-escolta-esq con el escenario
    ORIGINAL (mismo id, sin copia, para parear semilla a semilla con la referencia
    20261108-191727-t17-escolta-esqueletos, commit 48bfdbc, semillas 1-30), n = 30, minutes como
    t17-escolta-esqueletos. Lanzar sin mods, seed 1."""
    d = load()
    ref = d['presets']['t17-escolta-esqueletos']
    presets = {'t196-escolta-esq': {'scenarios': ['t17-escolta-esqueletos-escudo-defender'], 'seeds': seeds,
                                    'minutes': ref['minutes']}}
    replace_round(d, 't196-', [], presets); save(d)
    print(','.join(presets))


def gen_retirada197(seeds=20):
    """F170 (O3): ¿RETIRARSE aguanta a 100 guardias? Copias de t52-escape-vindicadores80-linea-pelear + instruction:
    RETIRARSE, instructionAt:0, retreat:flee, nostuck; solo cambia el tamaño: azul = rojo = 8 / 25 / 50 / 100
    (mix:shield=N/2,archer=N/2; con N impar el escudo lleva el de más). Un preset t197-retirada-escala, n = 20, sin
    mods, seed 17000."""
    d = load()
    tags = ['instruction:RETIRARSE', 'instructionAt:0', 'retreat:flee', 'nostuck']
    rows = tuple((f't197-ret-b{n}', 't52-escape-vindicadores80-linea-pelear',
                  {'tags': tags, 'blue': n, 'red': n, 'role': f'mix:shield={n - n // 2},archer={n // 2}'})
                 for n in (8, 25, 50, 100))
    presets = _copies(d, rows, 't197-', 'F170', lambda sid: 't197-retirada-escala', seeds)
    save(d); print(','.join(presets))


def gen_norule199(seeds=20):
    """F172 (O9): ¿qué regla FORCE manda el FALLBACK que congela 400 v 320? t199-ctl = copia de t193-split-ctl;
    t199-nofb = + noRule:unit-fallback; t199-nomor = + noRule:unit-morale-fallback (ForceBrain.simNoRules).
    Contadores uoRule:<id> / uoRuleRed:<id> (UnitOrders). Un preset t199-norule, n = 20, sin mods, seed 16000
    (pareado con F167), 3 min."""
    d = load()
    rows = (('t199-ctl', 't193-split-ctl', {}),
            ('t199-nofb', 't193-split-ctl', {'tags': ['noRule:unit-fallback']}),
            ('t199-nomor', 't193-split-ctl', {'tags': ['noRule:unit-morale-fallback']}))
    presets = _copies(d, rows, 't199-', 'F172', lambda sid: 't199-norule', seeds)
    save(d); print(','.join(presets))


def gen_retirada198(seeds=20):
    """F171 (O3): RETIRARSE a escala, ¿falla el tamaño o la presión? Igual que gen_retirada197 pero azul y rojo se
    cruzan en 2 x 2: azul 8 / 100 x rojo 8 / 100. Un preset t198-retirada-cruce, n = 20, sin mods, seed 17000 (=
    F170: b8r8 y b100r100 repiten sus brazos b8 y b100)."""
    d = load()
    tags = ['instruction:RETIRARSE', 'instructionAt:0', 'retreat:flee', 'nostuck']
    rows = tuple((f't198-ret-b{b}r{r}', 't52-escape-vindicadores80-linea-pelear',
                  {'tags': tags, 'blue': b, 'red': r, 'role': f'mix:shield={b - b // 2},archer={b // 2}'})
                 for b in (8, 100) for r in (8, 100))
    presets = _copies(d, rows, 't198-', 'F171', lambda sid: 't198-retirada-cruce', seeds)
    save(d); print(','.join(presets))


def gen_mantener200(seeds=20):
    """F173 (O3): ¿MANTENER_LINEA aguanta a 100 guardias? Igual que gen_retirada197 pero con instruction:
    MANTENER_LINEA, instructionAt:0, nostuck, measuredist (sin retreat:flee); azul = rojo = 8 / 25 / 50 / 100.
    Medidas holdDrift / holdBroken / holdN (SimExtras). Un preset t200-mantener-escala, n = 20, sin mods, seed 17000."""
    d = load()
    tags = ['instruction:MANTENER_LINEA', 'instructionAt:0', 'nostuck', 'measuredist']
    rows = tuple((f't200-man-b{n}', 't52-escape-vindicadores80-linea-pelear',
                  {'tags': tags, 'blue': n, 'red': n, 'role': f'mix:shield={n - n // 2},archer={n // 2}', 'minutes': 2})
                 for n in (8, 25, 50, 100))
    presets = _copies(d, rows, 't200-', 'F173', lambda sid: 't200-mantener-escala', seeds)
    save(d); print(','.join(presets))


def gen_mantener201(seeds=20):
    """F174 (O3): corrige la medida de F173. Copia exacta de gen_mantener200 con solo b8 y b100; SimExtras añade
    hold* por familia (R = arco/ballesta, I = resto), settle* (posición 5 s después de la orden) y post* /
    patrolShare (distancia al puesto de GV). Un preset t201-mantener-medida, n = 20, sin mods, seed 17000."""
    d = load()
    tags = ['instruction:MANTENER_LINEA', 'instructionAt:0', 'nostuck', 'measuredist']
    rows = tuple((f't201-man-b{n}', 't52-escape-vindicadores80-linea-pelear',
                  {'tags': tags, 'blue': n, 'red': n, 'role': f'mix:shield={n - n // 2},archer={n // 2}', 'minutes': 2})
                 for n in (8, 100))
    presets = _copies(d, rows, 't201-', 'F174', lambda sid: 't201-mantener-medida', seeds)
    save(d); print(','.join(presets))


def gen_mantener202(seeds=20):
    """F175 (O3): MANTENER_LINEA asentada, ¿se rompe por el tamaño o por el contacto? Copia exacta de
    gen_mantener201 pero azul y rojo se cruzan en 2 x 2: azul 8 / 100 x rojo 8 / 100 (role por el tamaño azul, como
    gen_retirada198). Un preset t202-mantener-cruce, n = 20, sin mods, seed 17000 (= F173 / F174)."""
    d = load()
    tags = ['instruction:MANTENER_LINEA', 'instructionAt:0', 'nostuck', 'measuredist']
    rows = tuple((f't202-man-b{b}r{r}', 't52-escape-vindicadores80-linea-pelear',
                  {'tags': tags, 'blue': b, 'red': r, 'role': f'mix:shield={b - b // 2},archer={b // 2}', 'minutes': 2})
                 for b in (8, 100) for r in (8, 100))
    presets = _copies(d, rows, 't202-', 'F175', lambda sid: 't202-mantener-cruce', seeds)
    save(d); print(','.join(presets))


def gen_mantener203(seeds=20):
    """F177 (O3): MANTENER_LINEA a 100 sin presión, ¿se asientan si el contacto llega tarde? Copia exacta de
    gen_mantener202 con distance: b100r8 d30 (control F175), b100r8 d100, b8r8 d100 (referencia de tamaño) y
    b100r100 d30 (control F174/F175). Un preset t203-mantener-tarde, n = 20, sin mods, seed 17000."""
    d = load()
    tags = ['instruction:MANTENER_LINEA', 'instructionAt:0', 'nostuck', 'measuredist']
    rows = tuple((f't203-man-b{b}r{r}-d{dist}', 't52-escape-vindicadores80-linea-pelear',
                  {'tags': tags, 'blue': b, 'red': r, 'role': f'mix:shield={b - b // 2},archer={b // 2}', 'minutes': 2,
                   'distance': dist})
                 for b, r, dist in ((100, 8, 30), (100, 8, 100), (8, 8, 100), (100, 100, 30)))
    presets = _copies(d, rows, 't203-', 'F177', lambda sid: 't203-mantener-tarde', seeds)
    save(d); print(','.join(presets))


def gen_avanzar204(seeds=20):
    """F178 (O3): AVANZAR a escala, ¿100 guardias avanzan juntos o se deshilachan? Molde de gen_mantener203 con
    instruction:AVANZAR, instructionAt:0, nostuck, measuredist, redwait:30; distance 100; rojo 8; azul 8 / 100 (role
    mix escudo/arco). Medidas adv10* / adv20* (SimExtras). Un preset t204-avanzar-escala, n = 20, sin mods, seed 17000."""
    d = load()
    tags = ['instruction:AVANZAR', 'instructionAt:0', 'nostuck', 'measuredist', 'redwait:30']
    rows = tuple((f't204-av-b{b}', 't52-escape-vindicadores80-linea-pelear',
                  {'tags': tags, 'blue': b, 'red': 8, 'role': f'mix:shield={b - b // 2},archer={b // 2}', 'minutes': 2,
                   'distance': 100})
                 for b in (8, 100))
    presets = _copies(d, rows, 't204-', 'F178', lambda sid: 't204-avanzar-escala', seeds)
    save(d); print(','.join(presets))


def gen_avanzar205(seeds=20):
    """F179 (O3): AVANZAR a escala a los 20 s. Molde de gen_avanzar204 con redwait:40 (y redwait ya sujeta a los mobs
    rojos, F179). Un preset t205-avanzar-20s, n = 20, sin mods, seed 17000."""
    d = load()
    tags = ['instruction:AVANZAR', 'instructionAt:0', 'nostuck', 'measuredist', 'redwait:40']
    rows = tuple((f't205-av-b{b}', 't52-escape-vindicadores80-linea-pelear',
                  {'tags': tags, 'blue': b, 'red': 8, 'role': f'mix:shield={b - b // 2},archer={b // 2}', 'minutes': 2,
                   'distance': 100})
                 for b in (8, 100))
    presets = _copies(d, rows, 't205-', 'F179', lambda sid: 't205-avanzar-20s', seeds)
    save(d); print(','.join(presets))


def gen_flanquear206(seeds=20):
    """F180 (O3): FLANQUEAR a escala. Molde exacto de gen_avanzar205 (redwait:40) con instruction:FLANQUEAR. Medidas
    flk10* / flk20* (SimExtras). Un preset t206-flanquear-escala, n = 20, sin mods, seed 17000."""
    d = load()
    tags = ['instruction:FLANQUEAR', 'instructionAt:0', 'nostuck', 'measuredist', 'redwait:40']
    rows = tuple((f't206-fl-b{b}', 't52-escape-vindicadores80-linea-pelear',
                  {'tags': tags, 'blue': b, 'red': 8, 'role': f'mix:shield={b - b // 2},archer={b // 2}', 'minutes': 2,
                   'distance': 100})
                 for b in (8, 100))
    presets = _copies(d, rows, 't206-', 'F180', lambda sid: 't206-flanquear-escala', seeds)
    save(d); print(','.join(presets))


def gen_avanzar207(seeds=20):
    """F181 (O3): AVANZAR a escala a los 90 s. Molde exacto de gen_avanzar205 salvo redwait:100 y minutes 3. Medidas
    adv/flk a 10/20/30/60/90 s, instrAlive{m}, act:instrEnd:*, instrEndSec (SimExtras). Un preset t207-avanzar-90s,
    n = 20, sin mods, seed 17000."""
    d = load()
    tags = ['instruction:AVANZAR', 'instructionAt:0', 'nostuck', 'measuredist', 'redwait:100']
    rows = tuple((f't207-av-b{b}', 't52-escape-vindicadores80-linea-pelear',
                  {'tags': tags, 'blue': b, 'red': 8, 'role': f'mix:shield={b - b // 2},archer={b // 2}', 'minutes': 3,
                   'distance': 100})
                 for b in (8, 100))
    presets = _copies(d, rows, 't207-', 'F181', lambda sid: 't207-avanzar-90s', seeds)
    save(d); print(','.join(presets))


def gen_flanquear208(seeds=20):
    """F182 (O3): FLANQUEAR con la medida de angulo. Copias exactas de t206-fl-b8 / t206-fl-b100 (molde de
    gen_flanquear206). Medidas flkAng{m}*, flkAngGuard{m}*, flkAngOpen{m}*, act:flankSpot:* (SimExtras). Un preset
    t208-flanquear-angulo, n = 20, sin mods, seed 17400."""
    d = load()
    rows = (('t208-fl-b8', 't206-fl-b8', {}), ('t208-fl-b100', 't206-fl-b100', {}))
    presets = _copies(d, rows, 't208-', 'F182', lambda sid: 't208-flanquear-angulo', seeds)
    save(d); print(','.join(presets))


def gen_flanquear211(seeds=20):
    """F185 (O3): FLANQUEAR con los arcos en su propia unidad. Copias exactas de t208-fl-b8 / t208-fl-b100 con
    unit:4 / unit:50 (U1 = escudos, U2 = arcos por orden de aparicion), unitInstr:U1=FLANQUEAR@0,U2=FLANQUEAR@0 y
    unitMark (SimExtras.unitTick llama holdMark y anota u{k}Family), SIN instruction:/instructionAt. Un preset
    t211-flanquear-unidades, n = 20, sin mods, seed 17400 (= F182)."""
    d = load()
    ui = 'unitInstr:U1=FLANQUEAR@0,U2=FLANQUEAR@0'
    rows = (('t211-fl-b8', 't208-fl-b8', {'tags': ['unit:4', ui, 'unitMark']}),
            ('t211-fl-b100', 't208-fl-b100', {'tags': ['unit:50', ui, 'unitMark']}))
    presets = _copies(d, rows, 't211-', 'F185', lambda sid: 't211-flanquear-unidades', seeds)
    for sc in d['scenarios']:
        if sc['id'].startswith('t211-'):
            sc['tags'] = [t for t in sc['tags'] if not t.startswith('instruction:') and not t.startswith('instructionAt:')]
    save(d); print(','.join(presets))


def gen_cacescala220(seeds=30):
    """F197 (O7): golpes escalonados a escala. Copias de t189-gv8-nr (= t217-cac-capa) y + melee:sync (= t217-cac-sync)
    con 16 y 32 guardias por bando (azul y rojo iguales), misma arena (96 por defecto; mirror-melee-100 ya cabe).
    Un preset t220-cac-escala, n = 30, sin mods, seed 19000."""
    d = load()
    ms = ['melee:sync']
    rows = tuple((f't220-{n}-{arm}', 't189-gv8-nr', dict({'blue': n, 'red': n}, **({'tags': ms} if arm == 'sync' else {})))
                 for n in (16, 32) for arm in ('capa', 'sync'))
    presets = _copies(d, rows, 't220-', 'F197', lambda sid: 't220-cac-escala', seeds)
    save(d); print(','.join(presets))


def gen_cacsync217(seeds=30):
    """F193 (O7): golpes escalonados (melee:sync, mixin solo-sim). Copias de t189-gv8-nr-solo (cac-solo), t189-gv8-nr
    (cac-capa) y t189-gv8-nr + melee:sync (cac-sync); contexto 8 v 4: t189-gv8-nr con 4 rojos, con y sin melee:sync.
    Un preset t217-cac-sync, n = 30, sin mods, seed 15100 (pareada con F186/F187)."""
    d = load()
    ms = ['melee:sync']
    rows = (('t217-cac-solo', 't189-gv8-nr-solo', {}), ('t217-cac-capa', 't189-gv8-nr', {}),
            ('t217-cac-sync', 't189-gv8-nr', {'tags': ms}),
            ('t217-8v4-capa', 't189-gv8-nr', {'red': 4}), ('t217-8v4-sync', 't189-gv8-nr', {'tags': ms, 'red': 4}))
    presets = _copies(d, rows, 't217-', 'F193', lambda sid: 't217-cac-sync', seeds)
    save(d); print(','.join(presets))


def gen_o8anatomia218(seeds=30):
    """F195 (O8): anatomia del 1 % peor. Copia exacta de t216-400-arcos (= t96-400-arcos + reorder:30), preset
    t218-o8-anatomia, n = 30, sin mods, seed 17800. Solo medida: claves p99Shots, p99Gc, p99Phase, p99Early... (Perf)."""
    d = load()
    rows = (('t218-400-arcos', 't216-400-arcos', {}),)
    presets = _copies(d, rows, 't218-', 'F195', lambda sid: 't218-o8-anatomia', seeds)
    save(d); print(','.join(presets))


def gen_o8rgpartes216(seeds=30):
    """F192 (O8): de qué está hecho RANGED_GOAL. Copia de t96-400-arcos + reorder:30 (= t213-400-arcos), preset
    t216-o8-rgpartes, n = 30, sin mods, seed 17800 (pareada con F183/F188). Solo medida: cubos Perf RG_*."""
    d = load()
    rows = (('t216-400-arcos', 't96-400-arcos', {'tags': ['reorder:30']}),)
    presets = _copies(d, rows, 't216-', 'F192', lambda sid: 't216-o8-rgpartes', seeds)
    save(d); print(','.join(presets))


def gen_o8planmemo215(seeds=30):
    """F190 (O8): 2.o lote del memo, ya por defecto. A = t96-400-arcos + reorder:30 + perf:noPlanMemo; B = t96-400-arcos
    + reorder:30 (memo por defecto). Preset t215-o8-planmemo2, n = 30, sin mods, seed 18400 (nueva)."""
    d = load()
    rows = (('t215-400-arcos-nomemo', 't96-400-arcos', {'tags': ['reorder:30', 'perf:noPlanMemo']}),
            ('t215-400-arcos', 't96-400-arcos', {'tags': ['reorder:30']}))
    presets = _copies(d, rows, 't215-', 'F190', lambda sid: 't215-o8-planmemo2', seeds)
    save(d); print(','.join(presets))


def gen_o8planmemo214(seeds=30):
    """F189 (O8): el plan del arco, una vez por tick. A = t96-400-arcos + reorder:30 (= t213-400-arcos); B = A +
    perf:planMemo. Preset t214-o8-planmemo, n = 30, sin mods, seed 17800 (pareada con F183/F188)."""
    d = load()
    rows = (('t214-400-arcos', 't96-400-arcos', {'tags': ['reorder:30']}),
            ('t214-400-arcos-memo', 't96-400-arcos', {'tags': ['reorder:30', 'perf:planMemo']}))
    presets = _copies(d, rows, 't214-', 'F189', lambda sid: 't214-o8-planmemo', seeds)
    save(d); print(','.join(presets))


def gen_o8partes213(seeds=30):
    """F188 (O8): de qué está hecho el p99 de 400 arcos. Copia de t96-400-arcos + reorder:30 (= t209-400-arcos),
    preset t213-o8-partes, n = 30, sin mods, seed 17800 (pareada con F183). Solo medida: cubos Perf ST_* y RANGED_PLAN."""
    d = load()
    rows = (('t213-400-arcos', 't96-400-arcos', {'tags': ['reorder:30']}),)
    presets = _copies(d, rows, 't213-', 'F188', lambda sid: 't213-o8-partes', seeds)
    save(d); print(','.join(presets))


def gen_o8hoy209(seeds=30, seeds800=10):
    """F183 (O8): coste con la pelea viva y los valores por defecto de hoy. Copias de t96-scale-400, t96-400-arcos
    (preset t209-o8-hoy, n = 30) y t96-scale-800 (arena:160, preset aparte t209-o8-hoy-800, n = 10: un preset lleva
    un solo n), todas + reorder:30. Sin mods, seed 17800, minutes 3; los dos presets en una sola llamada."""
    d = load()
    ro = {'tags': ['reorder:30']}
    rows = (('t209-400-mixto', 't96-scale-400', ro), ('t209-400-arcos', 't96-400-arcos', ro),
            ('t209-800-mixto', 't96-scale-800', ro))
    presets = _copies(d, rows, 't209-', 'F183', lambda sid: 't209-o8-hoy-800' if '800' in sid else 't209-o8-hoy', seeds)
    d['presets']['t209-o8-hoy-800']['seeds'] = seeds800
    save(d); print(','.join(presets))


def gen_avanzar210(seeds=20):
    """F184 (O3): AVANZAR a los 90 s sin fuego. Molde exacto de gen_avanzar207 salvo role shield (todos escudos),
    distance 140 (arena 160), redwait:150 y minutes 3; control t210-av-b8-fin = t210-av-b8 + unitInstr:U1=ESPERAR@45
    (unit por defecto 8: U1 = los 8 guardias; ESPERAR llama a InstructionRunner.release -> end:released a ~45 s).
    Un preset t210-avanzar-90s-sinfuego, n = 20, sin mods, seed 17000."""
    d = load()
    tags = ['instruction:AVANZAR', 'instructionAt:0', 'nostuck', 'measuredist', 'redwait:150']
    rows = tuple((f't210-av-b{b}{suf}', 't52-escape-vindicadores80-linea-pelear',
                  {'tags': tags + extra, 'blue': b, 'red': 8, 'role': 'shield', 'minutes': 3, 'distance': 140})
                 for b, suf, extra in ((8, '', []), (100, '', []), (8, '-fin', ['unitInstr:U1=ESPERAR@45'])))
    presets = _copies(d, rows, 't210-', 'F184', lambda sid: 't210-avanzar-90s-sinfuego', seeds)
    save(d); print(','.join(presets))


def gen_reparto212(seeds=30):
    """F186 (O7): cuanto dano se tira en exceso e i-frames. Copias exactas de los controles de F96 (t130-desigual-capa-8 /
    -indiv-8, arco) y de F162 (t189-gv8-nr / -nr-solo, cuerpo a cuerpo). Medidas overkillDmg, overkillKills, tgtMax,
    tgtTop, tgtNone, tgtN (SimCombatStats). Dos presets (una seed por llamada): t212-reparto-arco (seed 12300) y
    t212-reparto-cac (seed 15100), n = 30, sin mods."""
    d = load()
    rows = (('t212-rep-arco-capa', 't130-desigual-capa-8', {}), ('t212-rep-arco-indiv', 't130-desigual-indiv-8', {}),
            ('t212-rep-cac-capa', 't189-gv8-nr', {}), ('t212-rep-cac-solo', 't189-gv8-nr-solo', {}))
    presets = _copies(d, rows, 't212-', 'F186',
                      lambda sid: 't212-reparto-arco' if '-arco-' in sid else 't212-reparto-cac', seeds)
    save(d); print(','.join(presets))


def gen_duelosync221(seeds=30):
    """F198 (O7): golpes escalonados en duelo directo, los dos bandos con Rally. Copias de t169-gvg-espejo-8 (8 Rally
    por bando, rango 1, off:morale, probe:hp; mismo equipo que t189-gv8-nr pero sin norally:red) + off:lowRetreat (vale
    para los dos bandos: FieldManual.simNoLowRetreat es global). espejo = control; capa-solo = off:group:red;
    sync-solo = melee:sync + off:group:red; sync-sync = melee:sync; 16-sync-solo = sync-solo con 16 por bando.
    Un preset t221-duelo-sync, n = 30, sin mods, seed 19400."""
    d = load()
    base, nr, ms, solo = 't169-gvg-espejo-8', ['off:lowRetreat'], ['melee:sync'], ['off:group:red']
    rows = (('t221-espejo', base, {'tags': nr}),
            ('t221-capa-solo', base, {'tags': nr + solo}),
            ('t221-sync-solo', base, {'tags': nr + ms + solo}),
            ('t221-sync-sync', base, {'tags': nr + ms}),
            ('t221-16-sync-solo', base, {'tags': nr + ms + solo, 'blue': 16, 'red': 16}))
    presets = _copies(d, rows, 't221-', 'F198', lambda sid: 't221-duelo-sync', seeds)
    save(d); print(','.join(presets))


def gen_o8desfase222(seeds=30):
    """F199 (O8): primera andanada desfasada. Copia exacta de t218-400-arcos (t222-base) y + fire:stagger
    (t222-desfase: RangedFireGoal.start usa cooldown = 10 + floorMod(id, 20)). Medidas nuevas en Perf:
    rally_p99_late, rally_worst_late, srv_p99_late (sin los primeros 200 ticks del regimen). Un preset
    t222-o8-desfase, n = 30, sin mods, seed 17800."""
    d = load()
    rows = (('t222-base', 't218-400-arcos', {}), ('t222-desfase', 't218-400-arcos', {'tags': ['fire:stagger']}))
    presets = _copies(d, rows, 't222-', 'F199', lambda sid: 't222-o8-desfase', seeds)
    save(d); print(','.join(presets))


def gen_flanquear223(seeds=20):
    """F200 (O3): FLANQUEAR por unidades con el rojo a la vista. Copias exactas de t211-fl-b8 / t211-fl-b100 con la
    distancia inicial 36 (antes 100; arena:160). Un preset t223-flanquear-vista, n = 20, sin mods, seed 17400."""
    d = load()
    rows = (('t223-fl-b8', 't211-fl-b8', {'distance': 36}), ('t223-fl-b100', 't211-fl-b100', {'distance': 36}))
    presets = _copies(d, rows, 't223-', 'F200', lambda sid: 't223-flanquear-vista', seeds)
    save(d); print(','.join(presets))


def gen_acmuestra224(seeds=8):
    """F201 (O9): muestreo de la pila del servidor con Alex's Caves. Copia exacta de t149-tope-b100 (100 v 100,
    arena:160) + sample:5 (SimSampler). Un preset t224-ac-muestra, n = 8, seed 10700; dos despachos: mods = L +
    alexscaves y mods = L (control), con >= 2 min entre ellos."""
    d = load()
    rows = (('t224-ac-muestra', 't149-tope-b100', {'tags': ['sample:5']}),)
    presets = _copies(d, rows, 't224-', 'F201', lambda sid: 't224-ac-muestra', seeds)
    save(d); print(','.join(presets))

def gen_syncsuperior225(seeds=30):
    """F202 (O7): golpes escalonados con superioridad, Rally contra Rally. Copias de t221-espejo (mirror, off:morale,
    probe:hp, off:lowRetreat) con red = 8 y off:group:red en los cuatro brazos; azul 12 o 16; solo cambia melee:sync.
    Un preset t225-sync-superior, n = 30, sin mods, seed 19800."""
    d = load()
    base, solo, ms = 't221-espejo', ['off:group:red'], ['melee:sync']
    rows = (('t225-12-base', base, {'tags': solo, 'blue': 12, 'red': 8}),
            ('t225-12-sync', base, {'tags': solo + ms, 'blue': 12, 'red': 8}),
            ('t225-16-base', base, {'tags': solo, 'blue': 16, 'red': 8}),
            ('t225-16-sync', base, {'tags': solo + ms, 'blue': 16, 'red': 8}))
    presets = _copies(d, rows, 't225-', 'F202', lambda sid: 't225-sync-superior', seeds)
    save(d); print(','.join(presets))

def gen_acsuelo226(seeds=8):
    """F204 (O9): ¿son los objetos del suelo? Copias de t149-tope-b100 (= t224-ac-muestra con sample:10 en lugar de
    sample:5); el segundo brazo añade noloot (reglas doMobLoot / doEntityDrops en false durante la corrida). Las claves
    items* (SimGround) van en los dos. Un preset t226-ac-suelo, n = 8, seed 10700, mods = lista de AC escrita."""
    d = load()
    rows = (('t226-base', 't149-tope-b100', {'tags': ['sample:10']}),
            ('t226-noloot', 't149-tope-b100', {'tags': ['sample:10', 'noloot']}))
    presets = _copies(d, rows, 't226-', 'F204', lambda sid: 't226-ac-suelo', seeds)
    save(d); print(','.join(presets))

def gen_acsuelo232(seeds=8):
    """F210 (O9): ¿qué objetos caen aún con noloot, y el suelo vacío de verdad? Tres brazos como gen_acsuelo226:
    base, noloot, y nodrop (SimGround cancela la entrada de todo ItemEntity en la caja de la arena; sin noloot). Las
    claves itemTop:* van en los tres. Un preset t232-ac-suelo2, n = 8, seed 10700, mods = lista de AC escrita."""
    d = load()
    rows = (('t232-base', 't149-tope-b100', {'tags': ['sample:10']}),
            ('t232-noloot', 't149-tope-b100', {'tags': ['sample:10', 'noloot']}),
            ('t232-nodrop', 't149-tope-b100', {'tags': ['sample:10', 'nodrop']}))
    presets = _copies(d, rows, 't232-', 'F210', lambda sid: 't232-ac-suelo2', seeds)
    save(d); print(','.join(presets))

def gen_sesgo227(seeds=30):
    """F205 (O7): Rally contra GV sin sesgo de lado. gv-gv = t189-gv8-nr + norally + norally:fight (GV contra GV);
    sync-gv = t217-cac-sync (Rally + melee:sync azul contra GV rojo); gv-sync = t169-gvg-espejo-8 + off:lowRetreat +
    melee:sync + norally + norally:fight (GV azul contra Rally + melee:sync rojo). Un preset t227-sesgo, n = 30, sin
    mods, seed 21000."""
    d = load()
    nf = ['norally', 'norally:fight']
    rows = (('t227-gv-gv', 't189-gv8-nr', {'tags': nf}),
            ('t227-sync-gv', 't217-cac-sync', {}),
            ('t227-gv-sync', 't169-gvg-espejo-8', {'tags': ['off:lowRetreat', 'melee:sync'] + nf}))
    presets = _copies(d, rows, 't227-', 'F205', lambda sid: 't227-sesgo', seeds)
    save(d); print(','.join(presets))

def gen_spreadsuperior228(seeds=30):
    """F206 (O7): repartir el blanco cuerpo a cuerpo sobre melee:sync, Rally contra Rally con superioridad. Copias de
    t221-espejo como gen_syncsuperior225 (red = 8, off:group:red); azul 12 o 16; el brazo spread añade melee:spread.
    Un preset t228-spread-superior, n = 30, sin mods, seed 21400."""
    d = load()
    base, solo, ms = 't221-espejo', ['off:group:red', 'melee:sync'], ['melee:spread']
    rows = (('t228-12-sync', base, {'tags': solo, 'blue': 12, 'red': 8}),
            ('t228-12-spread', base, {'tags': solo + ms, 'blue': 12, 'red': 8}),
            ('t228-16-sync', base, {'tags': solo, 'blue': 16, 'red': 8}),
            ('t228-16-spread', base, {'tags': solo + ms, 'blue': 16, 'red': 8}))
    presets = _copies(d, rows, 't228-', 'F206', lambda sid: 't228-spread-superior', seeds)
    save(d); print(','.join(presets))

def gen_regsync229(seeds=30):
    """F207 (O7): la regresión completa con melee:sync puesto. Como gen_o1_76: por cada preset de tools/regresion.py
    un preset t229-<nombre> con copias exactas t229-sync-<id> de cada escenario y solo melee:sync añadida; semillas
    regresion.SEEDS y minutes 12. Se compara con `python3 tools/regresion.py check t229-reg- t229-sync-`. Seed 21800,
    sin mods, los cuatro presets en una sola llamada."""
    d = load()
    ms = {'tags': ['melee:sync']}
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    import regresion
    rows, reg_of = [], {}
    for name, group in regresion.SUITE.items():
        for sid, _ in group:
            rows.append((f't229-sync-{sid}', sid, ms))
            reg_of[f't229-sync-{sid}'] = 't229-' + name
    presets = _copies(d, rows, 't229-', 'F207', lambda sid: reg_of[sid], seeds)
    for name in regresion.SUITE:
        presets['t229-' + name].update(seeds=regresion.SEEDS, minutes=12)
    save(d); print(','.join(presets))

def gen_flanquear230(seeds=20):
    """F208 (O3): FLANQUEAR a 8 con un rojo que dure. Copias exactas de t223-fl-b8 cambiando solo red.count (8 -> 16
    y 8 -> 24); redwait:40, distancia 36 y arena 160 se quedan. Un preset t230-flanquear-dura, n = 20, sin mods,
    seed 17400 (la de F200)."""
    d = load()
    rows = (('t230-fl-r16', 't223-fl-b8', {'red': 16}), ('t230-fl-r24', 't223-fl-b8', {'red': 24}))
    presets = _copies(d, rows, 't230-', 'F208', lambda sid: 't230-flanquear-dura', seeds)
    save(d); print(','.join(presets))

def gen_spreadsuperior231(seeds=30):
    """F209 (O7): 2.º lote de melee:spread, copia exacta de gen_spreadsuperior228 con prefijo t231- y otra semilla.
    Un preset t231-spread-superior, n = 30, sin mods, seed 22600."""
    d = load()
    base, solo, ms = 't221-espejo', ['off:group:red', 'melee:sync'], ['melee:spread']
    rows = (('t231-12-sync', base, {'tags': solo, 'blue': 12, 'red': 8}),
            ('t231-12-spread', base, {'tags': solo + ms, 'blue': 12, 'red': 8}),
            ('t231-16-sync', base, {'tags': solo, 'blue': 16, 'red': 8}),
            ('t231-16-spread', base, {'tags': solo + ms, 'blue': 16, 'red': 8}))
    presets = _copies(d, rows, 't231-', 'F209', lambda sid: 't231-spread-superior', seeds)
    save(d); print(','.join(presets))

def gen_dueloescala233(seeds=30):
    """F211 (O7): duelo de iguales a escala. Copia de gen_duelosync221 (base t169-gvg-espejo-8 + off:lowRetreat); solo
    cambia el número por bando (32 y 64). espejo = control; sync-solo = melee:sync + off:group:red. Arena por defecto
    (96; t96-scale-400 corre 200 v 200 en ella). Un preset t233-duelo-escala, n = 30, sin mods, seed 23000."""
    d = load()
    base, nr, ms, solo = 't169-gvg-espejo-8', ['off:lowRetreat'], ['melee:sync'], ['off:group:red']
    rows = tuple((f't233-{n}-{arm}', base, {'tags': nr + (ms + solo if arm == 'sync-solo' else []), 'blue': n, 'red': n})
                 for n in (32, 64) for arm in ('espejo', 'sync-solo'))
    presets = _copies(d, rows, 't233-', 'F211', lambda sid: 't233-duelo-escala', seeds)
    save(d); print(','.join(presets))

def gen_flanquear234(seeds=20):
    """F212 (O3): FLANQUEAR a 8 con un rojo de 40 y 56. Copia de gen_flanquear230 cambiando solo red.count (40 y 56);
    redwait:40, distancia 36 y arena 160 se quedan (base t223-fl-b8). Un preset t234-flanquear-masa, n = 20, sin mods,
    seed 17400 (la de F200 / F208)."""
    d = load()
    rows = (('t234-fl-r40', 't223-fl-b8', {'red': 40}), ('t234-fl-r56', 't223-fl-b8', {'red': 56}))
    presets = _copies(d, rows, 't234-', 'F212', lambda sid: 't234-flanquear-masa', seeds)
    save(d); print(','.join(presets))

def gen_dueloescala235(seeds=30):
    """F213 (O7): duelo a escala con los lados cambiados. Copia de gen_dueloescala233 (base t169-gvg-espejo-8 +
    off:lowRetreat, arena por defecto) con un tercer brazo: solo-sync = melee:sync + off:group (azul individual, Rally
    completo en rojo). Un preset t235-duelo-lados, n = 30, sin mods, seed 23100."""
    d = load()
    base, nr = 't169-gvg-espejo-8', ['off:lowRetreat']
    arms = {'espejo': [], 'sync-solo': ['melee:sync', 'off:group:red'], 'solo-sync': ['melee:sync', 'off:group']}
    rows = tuple((f't235-{n}-{arm}', base, {'tags': nr + t, 'blue': n, 'red': n})
                 for n in (32, 64) for arm, t in arms.items())
    presets = _copies(d, rows, 't235-', 'F213', lambda sid: 't235-duelo-lados', seeds)
    save(d); print(','.join(presets))

def gen_costesync236(seeds=30):
    """F214 (O8): coste de melee:sync a 400 cuerpo a cuerpo. Copias de t96-400-melee + reorder:30 (pelea viva, como
    F183), sin y con melee:sync. Un preset t236-o8-sync, n = 30, minutes 3, sin mods, seed 23200."""
    d = load()
    rows = (('t236-400-melee', 't96-400-melee', {'tags': ['reorder:30']}),
            ('t236-400-melee-sync', 't96-400-melee', {'tags': ['reorder:30', 'melee:sync']}))
    presets = _copies(d, rows, 't236-', 'F214', lambda sid: 't236-o8-sync', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_coste600237(seeds=15):
    """F215 (O8): coste a 600 en total (meta de David, 6 x 100). Copias de t96-scale-800 (mirror, mixto, arena:160,
    unit:10) con blue = 300 (300 v 300) + reorder:30 (pelea viva, como F183), sin y con melee:sync. Un preset
    t237-o8-600, n = 15, minutes 3, sin mods, seed 23300."""
    d = load()
    rows = (('t237-600-mixto', 't96-scale-800', {'blue': 300, 'tags': ['reorder:30']}),
            ('t237-600-mixto-sync', 't96-scale-800', {'blue': 300, 'tags': ['reorder:30', 'melee:sync']}))
    presets = _copies(d, rows, 't237-', 'F215', lambda sid: 't237-o8-600', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_tremorsync238(seeds=30):
    """F216 (O5): melee:sync contra un jefe. Copias exactas de t87-escudos (control de F47, tope 8 del juego), sin y
    con melee:sync. Un preset t238-tremor-sync, n = 30, mods=bestiario, seed 23400."""
    d = load()
    rows = (('t238-escudos', 't87-escudos', {}), ('t238-escudos-sync', 't87-escudos', {'tags': ['melee:sync']}))
    presets = _copies(d, rows, 't238-', 'F216', lambda sid: 't238-tremor-sync', seeds)
    save(d); print(','.join(presets))

def gen_aldeasync239(seeds=30):
    """F217 (O2): melee:sync en la aldea contra 32 Pax. Copias exactas de t180-aldea32-e4a4 y -s4a4 (F156), cada una
    con un gemelo + melee:sync. Un preset t239-aldea-sync, n = 30, mods=bestiario, seed 23500."""
    d = load()
    sy = {'tags': ['melee:sync']}
    rows = (('t239-e4a4', 't180-aldea32-e4a4', {}), ('t239-e4a4-sync', 't180-aldea32-e4a4', sy),
            ('t239-s4a4', 't180-aldea32-s4a4', {}), ('t239-s4a4-sync', 't180-aldea32-s4a4', sy))
    presets = _copies(d, rows, 't239-', 'F217', lambda sid: 't239-aldea-sync', seeds)
    save(d); print(','.join(presets))

def gen_tremorsync240(seeds=30):
    """F218 (O5): 2.º lote de melee:sync contra Tremorzilla, copia de gen_tremorsync238 con prefijo t240- y otra
    semilla. Un preset t240-tremor-sync, n = 30, minutes 5, mods=bestiario, seed 23600."""
    d = load()
    rows = (('t240-escudos', 't87-escudos', {}), ('t240-escudos-sync', 't87-escudos', {'tags': ['melee:sync']}))
    presets = _copies(d, rows, 't240-', 'F218', lambda sid: 't240-tremor-sync', seeds)
    for p in presets.values():
        p['minutes'] = 5
    save(d); print(','.join(presets))

def gen_cabsync241(seeds=30):
    """F219 (O4): melee:sync con jinetes de espada. Copias exactas de t136-cab-velocidad-<flat|corridors>-jinete-igual,
    cada una con un gemelo + melee:sync. Un preset t241-cab-sync, n = 30, minutes 3, mods=bestiario, seed 23700."""
    d = load()
    sy = {'tags': ['melee:sync']}
    rows = (('t241-flat-jinete', 't136-cab-velocidad-flat-jinete-igual', {}),
            ('t241-flat-jinete-sync', 't136-cab-velocidad-flat-jinete-igual', sy),
            ('t241-corr-jinete', 't136-cab-velocidad-corridors-jinete-igual', {}),
            ('t241-corr-jinete-sync', 't136-cab-velocidad-corridors-jinete-igual', sy))
    presets = _copies(d, rows, 't241-', 'F219', lambda sid: 't241-cab-sync', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_coste700242(seeds=15):
    """F220 (O8): borde de escala, 700 y 800 en total. Copias de t96-scale-800 (mirror, mixto, arena:160, unit:10) con
    blue = 350 / 400 + reorder:30 (pelea viva), sin melee:sync (sin coste, F214/F215). Un preset t242-o8-borde, n = 15,
    minutes 3, sin mods, seed 23800."""
    d = load()
    rows = (('t242-700-mixto', 't96-scale-800', {'blue': 350, 'tags': ['reorder:30']}),
            ('t242-800-mixto', 't96-scale-800', {'blue': 400, 'tags': ['reorder:30']}))
    presets = _copies(d, rows, 't242-', 'F220', lambda sid: 't242-o8-borde', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_duelomixto243(seeds=30):
    """F221 (O7): duelo a escala con ejercito mixto. Copia de gen_dueloescala235 (base t169-gvg-espejo-8 +
    off:lowRetreat, arena por defecto) con role = mixed en los dos bandos (rojo espejo, puesto tambien explicito).
    Un preset t243-duelo-mixto, n = 30, minutes 3, sin mods, seed 24000."""
    d = load()
    base, nr = 't169-gvg-espejo-8', ['off:lowRetreat']
    arms = {'espejo': [], 'sync-solo': ['melee:sync', 'off:group:red'], 'solo-sync': ['melee:sync', 'off:group']}
    rows = tuple((f't243-{n}-{arm}', base, {'tags': nr + t, 'blue': n, 'red': n, 'role': 'mixed',
                                             'redSpec': {'role': 'mixed'}})
                 for n in (32, 64) for arm, t in arms.items())
    presets = _copies(d, rows, 't243-', 'F221', lambda sid: 't243-duelo-mixto', seeds)
    save(d); print(','.join(presets))

def gen_regsync244(seeds=30):
    """F222 (O7): réplica de gen_regsync229 (F207) con semillas nuevas: por cada preset de tools/regresion.py un preset
    t244-<nombre> con copias exactas t244-sync-<id> de cada escenario y solo melee:sync añadida; semillas
    regresion.SEEDS y minutes 12. Se compara con `python3 tools/regresion.py check t244-reg- t244-sync-`. Seed 24400,
    sin mods, los cuatro presets en una sola llamada."""
    d = load()
    ms = {'tags': ['melee:sync']}
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    import regresion
    rows, reg_of = [], {}
    for name, group in regresion.SUITE.items():
        for sid, _ in group:
            rows.append((f't244-sync-{sid}', sid, ms))
            reg_of[f't244-sync-{sid}'] = 't244-' + name
    presets = _copies(d, rows, 't244-', 'F222', lambda sid: reg_of[sid], seeds)
    for name in regresion.SUITE:
        presets['t244-' + name].update(seeds=regresion.SEEDS, minutes=12)
    save(d); print(','.join(presets))

def gen_dueloarcos245(seeds=30):
    """F223 (O7): duelo a escala solo arcos. Copia exacta de gen_duelomixto243 cambiando solo role = archer en los dos
    bandos. Un preset t245-duelo-arcos, n = 30, minutes 3, sin mods, seed 24600."""
    d = load()
    base, nr = 't169-gvg-espejo-8', ['off:lowRetreat']
    arms = {'espejo': [], 'sync-solo': ['melee:sync', 'off:group:red'], 'solo-sync': ['melee:sync', 'off:group']}
    rows = tuple((f't245-{n}-{arm}', base, {'tags': nr + t, 'blue': n, 'red': n, 'role': 'archer',
                                             'redSpec': {'role': 'archer'}})
                 for n in (32, 64) for arm, t in arms.items())
    presets = _copies(d, rows, 't245-', 'F223', lambda sid: 't245-duelo-arcos', seeds)
    save(d); print(','.join(presets))

def gen_jefessync246(seeds=30):
    """F224 (O5): melee:sync contra Ignis y Netherite Monstrosity. Copias de t88-ignis y t141-monstrosity-defecto
    (netherite+, off:morale, sin kite:*) con role = shield y blue = 16, sin y con melee:sync. Un preset
    t246-jefes-sync, n = 30, minutes 5, mods=bestiario, seed 24800."""
    d = load()
    ch, sy = {'role': 'shield', 'blue': 16, 'minutes': 5}, {'role': 'shield', 'blue': 16, 'minutes': 5, 'tags': ['melee:sync']}
    rows = (('t246-ignis', 't88-ignis', ch), ('t246-ignis-sync', 't88-ignis', sy),
            ('t246-monst', 't141-monstrosity-defecto', ch), ('t246-monst-sync', 't141-monstrosity-defecto', sy))
    presets = _copies(d, rows, 't246-', 'F224', lambda sid: 't246-jefes-sync', seeds)
    save(d); print(','.join(presets))

def gen_escoltasync247(seeds=30):
    """F225 (O7): ¿melee:sync baja al vip en la escolta con escudos contra esqueletos? Copias exactas de
    t17-escolta-esqueletos-escudo-defender, sin y con melee:sync. Un preset t247-escolta-sync, n = 30, minutes como
    t17-escolta-esqueletos (4), sin mods, seed 24700."""
    d = load()
    base = 't17-escolta-esqueletos-escudo-defender'
    rows = (('t247-ctl', base, {}), ('t247-sync', base, {'tags': ['melee:sync']}))
    presets = _copies(d, rows, 't247-', 'F225', lambda sid: 't247-escolta-sync', seeds)
    presets['t247-escolta-sync']['minutes'] = d['presets']['t17-escolta-esqueletos']['minutes']
    save(d); print(','.join(presets))

def gen_duelopiezas248(seeds=30):
    """F226 (O7): ¿qué pieza de la capa de grupo pierde la mezcla a 64? Copia de gen_duelomixto243 con solo N = 64,
    role = mixed en los dos bandos y sin melee:sync; cada brazo apaga una pieza del rojo (etiquetas exactas, F81/F85).
    Un preset t248-duelo-piezas, n = 30, minutes 3, sin mods, seed 24800."""
    d = load()
    base, nr = 't169-gvg-espejo-8', ['off:lowRetreat']
    arms = {'espejo': [], 'todo': ['off:group:red'], 'fuego': ['off:group:red:fire'],
            'blanco': ['off:group:red:target'], 'forma': ['off:group:red:form']}
    rows = tuple((f't248-{arm}', base, {'tags': nr + t, 'blue': 64, 'red': 64, 'role': 'mixed',
                                        'redSpec': {'role': 'mixed'}})
                 for arm, t in arms.items())
    presets = _copies(d, rows, 't248-', 'F226', lambda sid: 't248-duelo-piezas', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_ac600249(seeds=8):
    """F227 (O9): 600 en total con Alex's Caves, base contra suelo vacio. Copias de t96-scale-800 (mirror, mixto,
    arena:160, unit:10) con blue = 300 (300 v 300) + reorder:30 + sample:10, como gen_coste600237 sin melee:sync; el
    segundo brazo anade nodrop. Un preset t249-ac-600, n = 8, minutes 3, seed 24900, mods = lista de AC escrita."""
    d = load()
    t = ['reorder:30', 'sample:10']
    rows = (('t249-600-ac', 't96-scale-800', {'blue': 300, 'tags': t}),
            ('t249-600-ac-nodrop', 't96-scale-800', {'blue': 300, 'tags': t + ['nodrop']}))
    presets = _copies(d, rows, 't249-', 'F227', lambda sid: 't249-ac-600', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_ac800253(seeds=8):
    """F253 (O9): Alex's Caves con suelo vacio a 600 / 700 / 800 en total. Copia de gen_ac600249 con tres filas, todas
    nodrop (blue = 300 / 350 / 400, sin maxSide: 400 por bando es el tope). Un preset t273-ac-800, n = 8, minutes 3,
    seed 27300, mods = lista de AC escrita."""
    d = load()
    t = ['reorder:30', 'sample:10', 'nodrop']
    rows = tuple((f't273-{2 * b}-ac-nodrop', 't96-scale-800', {'blue': b, 'tags': list(t)}) for b in (300, 350, 400))
    presets = _copies(d, rows, 't273-', 'F253', lambda sid: 't273-ac-800', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_acsync261(seeds=8):
    """F261 (O9): 600 con Alex's Caves, ¿la diferencia F227/F253 es meleeSync o la semilla? Copia de gen_ac600249 con
    dos filas nodrop (blue = 300, reorder:30, sample:10), con meleeSync por defecto y con off:meleeSync. Dos presets
    con las mismas filas: t279-ac-sync (mods AC) y t279-nomods-sync (sin mods); n = 8, minutes 3, seed 24900."""
    d = load()
    t = ['reorder:30', 'sample:10', 'nodrop']
    rows = (('t279-600-ac-nodrop', 't96-scale-800', {'blue': 300, 'tags': list(t)}),
            ('t279-600-ac-nodrop-nosync', 't96-scale-800', {'blue': 300, 'tags': t + ['off:meleeSync']}),
            ('t279-600-nomods-nodrop', 't96-scale-800', {'blue': 300, 'tags': list(t)}),
            ('t279-600-nomods-nodrop-nosync', 't96-scale-800', {'blue': 300, 'tags': t + ['off:meleeSync']}))
    presets = _copies(d, rows, 't279-', 'F261',
                      lambda sid: 't279-nomods-sync' if '-nomods-' in sid else 't279-ac-sync', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_coste1000250(seeds=15):
    """F228 (O8): borde de escala, 900 y 1000 en total. Igual que gen_coste700242: copias de t96-scale-800 con
    blue = 450 / 500 + reorder:30, sin melee:sync. Un preset t250-o8-1000, n = 15, minutes 3, sin mods, seed 25000."""
    d = load()
    rows = (('t250-900-mixto', 't96-scale-800', {'blue': 450, 'tags': ['reorder:30']}),
            ('t250-1000-mixto', 't96-scale-800', {'blue': 500, 'tags': ['reorder:30']}))
    presets = _copies(d, rows, 't250-', 'F228', lambda sid: 't250-o8-1000', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_jefessync251(seeds=30):
    """F229 (O5): 2.o lote de melee:sync contra Ignis (copias exactas de t246-ignis / -sync, 16 escudos) y Monstrosity
    con 8 escudos (t246-monst / -sync con blue = 8). Un preset t251-jefes-sync, n = 30, minutes 5, mods=bestiario,
    seed 25100."""
    d = load()
    rows = (('t251-ignis', 't246-ignis', {}), ('t251-ignis-sync', 't246-ignis-sync', {}),
            ('t251-monst8', 't246-monst', {'blue': 8}), ('t251-monst8-sync', 't246-monst-sync', {'blue': 8}))
    presets = _copies(d, rows, 't251-', 'F229', lambda sid: 't251-jefes-sync', seeds)
    for p in presets.values():
        p['minutes'] = 5
    save(d); print(','.join(presets))

def gen_duelosync252(seeds=60):
    """F230 (O7): mixto 64 v 64, ¿la capa de grupo pinta solo con melee:sync? Copia de gen_duelopiezas248 (base
    t169-gvg-espejo-8, off:lowRetreat, role = mixed en los dos bandos) con cuatro brazos: espejo, todo
    (off:group:red), sync-espejo (melee:sync) y sync-todo (melee:sync + off:group:red). Un preset t252-duelo-sync,
    n = 60, minutes 3, sin mods, seed 25200."""
    d = load()
    base, nr = 't169-gvg-espejo-8', ['off:lowRetreat']
    arms = {'espejo': [], 'todo': ['off:group:red'], 'sync-espejo': ['melee:sync'],
            'sync-todo': ['melee:sync', 'off:group:red']}
    rows = tuple((f't252-{arm}', base, {'tags': nr + t, 'blue': 64, 'red': 64, 'role': 'mixed',
                                        'redSpec': {'role': 'mixed'}})
                 for arm, t in arms.items())
    presets = _copies(d, rows, 't252-', 'F230', lambda sid: 't252-duelo-sync', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_sesgoescala253(seeds=30):
    """F231 (O7): Rally contra GV sin sesgo a escala. Copia de gen_sesgo227 (mismas bases y etiquetas) con
    blue = red = N en las tres filas, N = 32 y 64. Un preset t253-sesgo-escala, n = 30, minutes 3, sin mods,
    seed 25300."""
    d = load()
    nf = ['norally', 'norally:fight']
    rows = []
    for n in (32, 64):
        rows += [(f't253-{n}-gv-gv', 't189-gv8-nr', {'tags': nf, 'blue': n, 'red': n}),
                 (f't253-{n}-sync-gv', 't217-cac-sync', {'blue': n, 'red': n}),
                 (f't253-{n}-gv-sync', 't169-gvg-espejo-8',
                  {'tags': ['off:lowRetreat', 'melee:sync'] + nf, 'blue': n, 'red': n})]
    presets = _copies(d, tuple(rows), 't253-', 'F231', lambda sid: 't253-sesgo-escala', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_syncdefecto254(seeds=30):
    """F232 (O7): golpes escalonados por defecto ([combat] meleeSync = true). Fila 8 v 8 de F196 (t189-gv8-nr, Rally
    contra GV sin Rally) con tres brazos: defecto (sin etiqueta = la clave), etiqueta (melee:sync), apagado
    (off:meleeSync). Un preset t254-sync-defecto, n = 30, sin mods, seed 25400."""
    d = load()
    rows = (('t254-defecto', 't189-gv8-nr', {}), ('t254-etiqueta', 't189-gv8-nr', {'tags': ['melee:sync']}),
            ('t254-apagado', 't189-gv8-nr', {'tags': ['off:meleeSync']}))
    presets = _copies(d, rows, 't254-', 'F232', lambda sid: 't254-sync-defecto', seeds)
    save(d); print(','.join(presets))

def gen_salida255(seeds=30):
    """F233 (O3): la salida de cuatro. Base t92-vindicadores80-pelear (casa con puerta de F54) con azul = 2 escudos +
    2 arcos (hierro, rango 1), rojo = 8 saqueadores de vainilla (minecraft:pillager, ballesta), refuge:40 en vez de
    refuge:16, off:morale. Brazos: pelear; retirar (RETIRARSE desde 0 + retreat:flee como F54); retirar-solo (+ off:group);
    retirar-tarde (instructionAt:6). Un preset t255-salida-cuatro, n = 30, sin mods, seed 25500."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    base = by['t92-vindicadores80-pelear']
    flee = ['instruction:RETIRARSE', 'instructionAt:0', 'retreat:flee']
    late = ['instruction:RETIRARSE', 'instructionAt:6', 'retreat:flee']
    arms = (('pelear', []), ('retirar', flee), ('retirar-solo', flee + ['off:group']), ('retirar-tarde', late))
    new, presets = [], {}
    for arm, extra in arms:
        sc = json.loads(json.dumps(base))
        sc['id'] = f't255-{arm}'
        tags = ['refuge:40' if t == 'refuge:16' else 'threat:minecraft:pillager' if t == 'threat:vindicator' else t
                for t in sc['tags']]
        if 'off:morale' not in tags:
            tags.append('off:morale')
        sc['tags'] = tags + extra
        sc['blue'].update({'count': 4, 'role': 'mix:shield=2,archer=2'})
        sc['red'].update({'kind': 'minecraft:pillager', 'count': 8})
        sc['note'] = f'F233: copia de {base["id"]} con azul 2 escudos + 2 arcos, rojo 8 minecraft:pillager, refuge:40' \
            + (', ' + ', '.join(extra) if extra else '')
        new.append(sc)
        presets.setdefault('t255-salida-cuatro', {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})['scenarios'].append(sc['id'])
    replace_round(d, 't255-', new, presets); save(d)
    print(','.join(presets))

def gen_coste1000257(seeds=15):
    """F236 (O8): reintento de F228 con maxSide. Copias de t96-scale-800 + reorder:30, sin etiqueta melee:sync (rige la
    clave por defecto desde F232): 800 de referencia (blue = 400), 900 (blue = 450, maxSide:450) y 1000 (blue = 500,
    maxSide:500) en el mismo lote. Un preset t257-o8-1000, n = 15, minutes 3, sin mods, seed 25700."""
    d = load()
    rows = (('t257-800-mixto', 't96-scale-800', {'blue': 400, 'tags': ['reorder:30']}),
            ('t257-900-mixto', 't96-scale-800', {'blue': 450, 'tags': ['reorder:30', 'maxSide:450']}),
            ('t257-1000-mixto', 't96-scale-800', {'blue': 500, 'tags': ['reorder:30', 'maxSide:500']}))
    presets = _copies(d, rows, 't257-', 'F236', lambda sid: 't257-o8-1000', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_responde256(seeds=20):
    """F235 (O7): ¿cuánto tarda una orden en cumplirse en plena pelea? Copias de t52-escape-vindicadores80-linea-pelear
    (llano, arena:160, distancia 30, off:morale) con refuge:24 en vez de refuge:50 en todas las filas (solo RETIRARSE
    lo usa), instructionAt:10, nostuck y ordResp (medida F235 en SimExtras); instrucción AVANZAR / MANTENER_LINEA /
    RETIRARSE / FLANQUEAR x tamaño 16 / 64 / 100 azules (mix escudo/arco a medias) contra el mismo número de
    vindicadores. Un preset t256-responde, n = 20, sin mods, seed 25600."""
    d = load()
    base = 't52-escape-vindicadores80-linea-pelear'
    rows = tuple((f't256-{ins.lower()}-b{n}', base,
                  {'tags': [f'instruction:{ins}', 'instructionAt:10', 'nostuck', 'ordResp'], 'blue': n, 'red': n,
                   'role': f'mix:shield={n - n // 2},archer={n // 2}'})
                 for ins in ('AVANZAR', 'MANTENER_LINEA', 'RETIRARSE', 'FLANQUEAR') for n in (16, 64, 100))
    # 2.o preset (ejecutor, 29-nov): con el mismo número la pelea acaba a los 10-15 s (prueba de vida falla);
    # t256-responde-r4 = mismas filas con 4 vindicadores por guardia (100 -> 400, el tope por bando)
    rows += tuple((sid + '-r4', b, dict(ch, red=4 * ch['red'])) for sid, b, ch in rows)
    presets = _copies(d, rows, 't256-', 'F235',
                      lambda sid: 't256-responde-r4' if sid.endswith('-r4') else 't256-responde', seeds)
    for sc in d['scenarios']:
        if sc['id'].startswith('t256-'):
            sc['tags'] = ['refuge:24' if t == 'refuge:50' else t for t in sc['tags']]
    save(d); print(','.join(presets))

def gen_place258(seeds=3):
    """F237 (O12 propuesto): ¿puede la sim colocar una estructura de mod y pelear dentro? Azul 8 guardias de Rally
    (cuerpo a cuerpo, rango 1), sin rojo de la sim (rojo = los hostiles que traiga la estructura, vía adoptConverted),
    llano, 2 min, off:morale, fullTime (rojo 0 no acaba la corrida) y nostuck. Brazos: place:iceandfire:graveyard,
    place:alexscaves:underground_cabin, control con la etiqueta struct (mismas medidas sin colocar). Cada brazo es su
    escenario de un solo preset t258-place (una máquina, una arena: el control corre en el mismo sitio después de
    las estructuras, así prueba que la limpieza deja el sitio limpio). n = 3, con mods (lista explícita), seed 25800."""
    d = load()
    arms = (('iaf', ['place:iceandfire:graveyard']), ('ac', ['place:alexscaves:underground_cabin']), ('nada', ['struct']))
    new, presets = [], {}
    for arm, extra in arms:
        sid = f't258-place-{arm}'
        new.append({'id': sid, 'terrain': 'flat', 'distance': 20, 'position': 'front',
                    'tags': ['off:morale', 'fullTime', 'nostuck'] + extra,
                    'blue': {'kind': 'guard', 'count': 8, 'role': 'melee', 'rank': 1},
                    'red': {'kind': 'guard', 'count': 0}, 'minutes': 2,
                    'note': 'F237: estructura de mod en el centro (' + ', '.join(extra) + ')'})
        presets.setdefault('t258-place', {'scenarios': [], 'seeds': seeds, 'minutes': 2})['scenarios'].append(sid)
    replace_round(d, 't258-', new, presets); save(d)
    print(','.join(presets))

def gen_dung263(seeds=3):
    """F242 (O12 propuesto): mazmorras, capacidad 2. Como gen_place258 (llano, distance 20, off:morale, nostuck) pero
    azul 8 guardias de Rally 4 escudos + 4 arcos (rango 1), 3 min, sin fullTime (los guardianes son rojo desde el
    principio). Las medidas struct:* van alrededor del centro real de la pieza (F242). Brazos: iaf = place:
    iceandfire:graveyard + guardians:iceandfire:ghost:6; ac = placeTpl:alexscaves:underground_cabin_3 (la mayor de
    las 7 plantillas sueltas de la cabaña: 11x12x11, 527 bloques no aire) + 6 zombis; nada = control (struct, sin
    estructura, mismos 6 zombis en el centro). Un preset t263-dung (una máquina, una arena: la limpieza se prueba entre
    brazos), n = 3, con mods (lista explícita), seed 26400."""
    d = load()
    arms = (('iaf', ['place:iceandfire:graveyard', 'guardians:iceandfire:ghost:6']),
            ('ac', ['placeTpl:alexscaves:underground_cabin_3', 'guardians:minecraft:zombie:6']),
            ('nada', ['struct', 'guardians:minecraft:zombie:6']))
    new, presets = [], {}
    for arm, extra in arms:
        sid = f't263-dung-{arm}'
        new.append({'id': sid, 'terrain': 'flat', 'distance': 20, 'position': 'front',
                    'tags': ['off:morale', 'nostuck'] + extra,
                    'blue': {'kind': 'guard', 'count': 8, 'role': 'mix:shield=4,archer=4', 'rank': 1},
                    'red': {'kind': 'guard', 'count': 0}, 'minutes': 3,
                    'note': 'F242: mazmorra con guardianes (' + ', '.join(extra) + ')'})
        presets.setdefault('t263-dung', {'scenarios': [], 'seeds': seeds, 'minutes': 3})['scenarios'].append(sid)
    replace_round(d, 't263-', new, presets); save(d)
    print(','.join(presets))

def gen_dung266(seeds=5):
    """F245 (O12 propuesto): mazmorras, capacidad 3, un rojo que pegue. Igual que gen_dung263 (llano, distance 20,
    off:morale, nostuck, azul 8 = 4 escudos + 4 arcos rango 1, 3 min, sin fullTime) con rojos mayores. Brazos:
    iaf-g12 = place:iceandfire:graveyard + 12 iceandfire:ghost; ac-v8 = placeTpl:alexscaves:underground_cabin_3 + 8
    vindicadores; nada-v8 = control (struct, sin estructura) + 8 vindicadores; ac-z16 = cabaña + 16 zombis. Un preset
    t266-dung3, n = 5 (exploración), con mods (lista explícita), seed 26600. Sin Java."""
    d = load()
    arms = (('iaf-g12', ['place:iceandfire:graveyard', 'guardians:iceandfire:ghost:12']),
            ('ac-v8', ['placeTpl:alexscaves:underground_cabin_3', 'guardians:minecraft:vindicator:8']),
            ('nada-v8', ['struct', 'guardians:minecraft:vindicator:8']),
            ('ac-z16', ['placeTpl:alexscaves:underground_cabin_3', 'guardians:minecraft:zombie:16']))
    new, presets = [], {}
    for arm, extra in arms:
        sid = f't266-dung3-{arm}'
        new.append({'id': sid, 'terrain': 'flat', 'distance': 20, 'position': 'front',
                    'tags': ['off:morale', 'nostuck'] + extra,
                    'blue': {'kind': 'guard', 'count': 8, 'role': 'mix:shield=4,archer=4', 'rank': 1},
                    'red': {'kind': 'guard', 'count': 0}, 'minutes': 3,
                    'note': 'F245: mazmorra con guardianes (' + ', '.join(extra) + ')'})
        presets.setdefault('t266-dung3', {'scenarios': [], 'seeds': seeds, 'minutes': 3})['scenarios'].append(sid)
    replace_round(d, 't266-', new, presets); save(d)
    print(','.join(presets))

def gen_sg269(seeds=30, seeds_creeper=8):
    """F249 (O11 propuesto): Shield Grid, fila 0. Azul 8 arcos (rango 1, kit de siempre) dentro de la caja del escudo
    (etiqueta solo-sim shieldgrid:diamond: núcleo + módulo + estabilizador + batería 4 bloques detrás del centro azul,
    AllowMobEntry) contra 8 esqueletos a 20 bloques, llano, 3 min, off:morale, nostuck. Brazos sg-on / sg-off (control
    sg:probe: mismas medidas sin escudo), n = 30, preset t269-sg; exploración t269-sg-creeper (8 arcos contra 4
    creepers, gv:creepers para que les tiren), n = 8. Ambos presets seed 26900 (semillas pareadas), mods=shieldgrid."""
    d = load()
    rows = (('sg-on', 'skeleton', 8, ['shieldgrid:diamond']), ('sg-off', 'skeleton', 8, ['sg:probe']),
            ('sg-on-creeper', 'creeper', 4, ['shieldgrid:diamond', 'gv:creepers']),
            ('sg-off-creeper', 'creeper', 4, ['sg:probe', 'gv:creepers']))
    new, presets = [], {}
    for arm, red, k, extra in rows:
        sid = f't269-{arm}'
        new.append({'id': sid, 'terrain': 'flat', 'distance': 20, 'position': 'front',
                    'tags': ['off:morale', 'nostuck'] + extra,
                    'blue': {'kind': 'guard', 'count': 8, 'role': 'archer', 'rank': 1},
                    'red': red_side(red, k), 'minutes': 3,
                    'note': f'F249: Shield Grid, 8 arcos contra {k} {red} (' + ', '.join(extra) + ')'})
        pid = 't269-sg-creeper' if red == 'creeper' else 't269-sg'
        presets.setdefault(pid, {'scenarios': [], 'seeds': seeds_creeper if red == 'creeper' else seeds,
                                 'minutes': 3})['scenarios'].append(sid)
    replace_round(d, 't269-', new, presets); save(d)
    print(','.join(presets))

def gen_sg272(seeds=30, seeds_creeper=8):
    """F252 (O11 propuesto): Shield Grid, fila 1: rojo duro. Copia de gen_sg269 con el rojo más duro: azul 8 arcos
    (rango 1, kit de siempre) contra 24 esqueletos a 30 bloques (sk24-on shieldgrid:diamond / sk24-off sg:probe),
    n = 30, preset t272-sg; exploración t272-sg-creeper: 2 arcos contra 6 creepers a 12 bloques (gv:creepers), n = 8.
    Llano, 3 min, off:morale, nostuck. Ambos presets seed 27200 (semillas pareadas), mods=shieldgrid."""
    d = load()
    rows = (('sk24-on', 'skeleton', 24, 8, 30, ['shieldgrid:diamond']),
            ('sk24-off', 'skeleton', 24, 8, 30, ['sg:probe']),
            ('cr-on', 'creeper', 6, 2, 12, ['shieldgrid:diamond', 'gv:creepers']),
            ('cr-off', 'creeper', 6, 2, 12, ['sg:probe', 'gv:creepers']))
    new, presets = [], {}
    for arm, red, k, nb, dist, extra in rows:
        sid = f't272-{arm}'
        new.append({'id': sid, 'terrain': 'flat', 'distance': dist, 'position': 'front',
                    'tags': ['off:morale', 'nostuck'] + extra,
                    'blue': {'kind': 'guard', 'count': nb, 'role': 'archer', 'rank': 1},
                    'red': red_side(red, k), 'minutes': 3,
                    'note': f'F252: Shield Grid, {nb} arcos contra {k} {red} a {dist} (' + ', '.join(extra) + ')'})
        pid = 't272-sg-creeper' if red == 'creeper' else 't272-sg'
        presets.setdefault(pid, {'scenarios': [], 'seeds': seeds_creeper if red == 'creeper' else seeds,
                                 'minutes': 3})['scenarios'].append(sid)
    replace_round(d, 't272-', new, presets); save(d)
    print(','.join(presets))

def gen_sg274(seeds=30, seeds_creeper=8):
    """F254 (O11 propuesto): Shield Grid, fila 2: pelea larga con pocos arcos. Copia de gen_sg272 cambiando solo el
    numero de azules y la distancia: a2 = 2 arcos y a4 = 4 arcos (rango 1) contra 24 esqueletos a 40 bloques
    (-on shieldgrid:diamond / -off sg:probe), n = 30, preset t274-sg; exploracion t274-sg-creeper: 1 arco contra
    6 creepers a 6 bloques (gv:creepers), n = 8. Llano, 3 min, off:morale, nostuck. Ambos presets seed 27400
    (semillas pareadas), mods=shieldgrid."""
    d = load()
    rows = (('a2-on', 'skeleton', 24, 2, 40, ['shieldgrid:diamond']),
            ('a2-off', 'skeleton', 24, 2, 40, ['sg:probe']),
            ('a4-on', 'skeleton', 24, 4, 40, ['shieldgrid:diamond']),
            ('a4-off', 'skeleton', 24, 4, 40, ['sg:probe']),
            ('cr1-on', 'creeper', 6, 1, 6, ['shieldgrid:diamond', 'gv:creepers']),
            ('cr1-off', 'creeper', 6, 1, 6, ['sg:probe', 'gv:creepers']))
    new, presets = [], {}
    for arm, red, k, nb, dist, extra in rows:
        sid = f't274-{arm}'
        new.append({'id': sid, 'terrain': 'flat', 'distance': dist, 'position': 'front',
                    'tags': ['off:morale', 'nostuck'] + extra,
                    'blue': {'kind': 'guard', 'count': nb, 'role': 'archer', 'rank': 1},
                    'red': red_side(red, k), 'minutes': 3,
                    'note': f'F254: Shield Grid, {nb} arcos contra {k} {red} a {dist} (' + ', '.join(extra) + ')'})
        pid = 't274-sg-creeper' if red == 'creeper' else 't274-sg'
        presets.setdefault(pid, {'scenarios': [], 'seeds': seeds_creeper if red == 'creeper' else seeds,
                                 'minutes': 3})['scenarios'].append(sid)
    replace_round(d, 't274-', new, presets); save(d)
    print(','.join(presets))

def gen_sg277(seeds=30):
    """F259 (O11 propuesto): Shield Grid, fila 4: fuego de blazes y explosiones de creeper. Copia de gen_sg276
    cambiando solo rojo y azul: a4b8 = 4 arcos (rango 1) contra 8 blaze a 30; m4c8 = 4 melee (rango 1) contra
    8 creeper a 20 con gv:creepers. -on shieldgrid:diamond / -off sg:probe, n = 30, preset t277-sg-fuego. Llano,
    3 min, off:morale, nostuck. Seed 27900 (semillas pareadas), mods=shieldgrid."""
    d = load()
    rows = (('a4b8-on', 'blaze', 8, 'archer', 30, ['shieldgrid:diamond']),
            ('a4b8-off', 'blaze', 8, 'archer', 30, ['sg:probe']),
            ('m4c8-on', 'creeper', 8, 'melee', 20, ['shieldgrid:diamond', 'gv:creepers']),
            ('m4c8-off', 'creeper', 8, 'melee', 20, ['sg:probe', 'gv:creepers']))
    new, presets = [], {}
    for arm, red, k, role, dist, extra in rows:
        sid = f't277-{arm}'
        new.append({'id': sid, 'terrain': 'flat', 'distance': dist, 'position': 'front',
                    'tags': ['off:morale', 'nostuck'] + extra,
                    'blue': {'kind': 'guard', 'count': 4, 'role': role, 'rank': 1},
                    'red': red_side(red, k), 'minutes': 3,
                    'note': f'F259: Shield Grid, 4 {role} contra {k} {red} a {dist} (' + ', '.join(extra) + ')'})
        presets.setdefault('t277-sg-fuego', {'scenarios': [], 'seeds': seeds, 'minutes': 3})['scenarios'].append(sid)
    replace_round(d, 't277-', new, presets); save(d)
    print(','.join(presets))

def gen_sesgomixto278(seeds=30):
    """F260 (O7): Rally contra GV sin sesgo, con arcos. Copia de gen_sesgo227 / gen_sesgoescala253 (mismas bases y
    etiquetas) con role = mixed (el rojo lo hereda del azul: SimScenario.side copia los campos que faltan) y
    blue = red = N, N = 8 y 32. Un preset t278-sesgo-mixto, n = 30, minutes 3, sin mods, seed 28000."""
    d = load()
    nf = ['norally', 'norally:fight']
    rows = []
    for n in (8, 32):
        rows += [(f't278-{n}-gv-gv', 't189-gv8-nr', {'tags': nf, 'role': 'mixed', 'blue': n, 'red': n}),
                 (f't278-{n}-sync-gv', 't217-cac-sync', {'role': 'mixed', 'blue': n, 'red': n}),
                 (f't278-{n}-gv-sync', 't169-gvg-espejo-8',
                  {'tags': ['off:lowRetreat', 'melee:sync'] + nf, 'role': 'mixed', 'blue': n, 'red': n})]
    presets = _copies(d, tuple(rows), 't278-', 'F260', lambda sid: 't278-sesgo-mixto', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_sg276(seeds=30):
    """F256 (O11 propuesto): Shield Grid, fila 3: balas de Pax. Copia de gen_sg274 cambiando solo el rojo: pillager
    con redHand:scguns:pax (como _gun). Azul arcos (rango 1, kit de siempre) a 40 bloques: a4p16 = 4 arcos contra
    16 Pax, a4p8 = 4 arcos contra 8 Pax (-on shieldgrid:diamond / -off sg:probe), n = 30, preset t276-sg-pax. Llano,
    3 min, off:morale, nostuck. Seed 27600 (semillas pareadas), mods=shieldgrid,scorchedguns,framework-neoforge."""
    d = load()
    rows = (('a4p16-on', 16, 4, 40, ['shieldgrid:diamond']),
            ('a4p16-off', 16, 4, 40, ['sg:probe']),
            ('a4p8-on', 8, 4, 40, ['shieldgrid:diamond']),
            ('a4p8-off', 8, 4, 40, ['sg:probe']))
    new, presets = [], {}
    for arm, k, nb, dist, extra in rows:
        sid = f't276-{arm}'
        new.append({'id': sid, 'terrain': 'flat', 'distance': dist, 'position': 'front',
                    'tags': ['off:morale', 'nostuck'] + extra + ['redHand:scguns:pax'],
                    'blue': {'kind': 'guard', 'count': nb, 'role': 'archer', 'rank': 1},
                    'red': red_side('pillager', k), 'minutes': 3,
                    'note': f'F256: Shield Grid, {nb} arcos contra {k} pillager con Pax a {dist} (' + ', '.join(extra) + ')'})
        presets.setdefault('t276-sg-pax', {'scenarios': [], 'seeds': seeds, 'minutes': 3})['scenarios'].append(sid)
    replace_round(d, 't276-', new, presets); save(d)
    print(','.join(presets))

def gen_ordcolas285(seeds=20):
    """F265 (O7): ¿la espera antes del primer paso son las tres colas apiladas? Copias de las filas r4 de F235
    (t256-<ins>-b<n>-r4, con ordResp). AVANZAR y RETIRARSE x 16 y 100: base · ord:now · ord:nodelay · now+nodelay;
    FLANQUEAR x 64 y 100: base · ord:keep · keep+now+nodelay. Partido en tres presets por duración (corren en paralelo
    en una llamada): t285-ordcolas-b16, t285-ordcolas-b100, t285-ordcolas-flanco. n = 20, sin mods, seed 28500."""
    d = load()
    arms = (('base', []), ('now', ['ord:now']), ('nodelay', ['ord:nodelay']), ('now-nodelay', ['ord:now', 'ord:nodelay']))
    flank = (('base', []), ('keep', ['ord:keep']), ('keep-now-nodelay', ['ord:keep', 'ord:now', 'ord:nodelay']))
    rows = tuple((f't285-{ins}-b{n}-{arm}', f't256-{ins}-b{n}-r4', {'tags': t} if t else {})
                 for ins in ('avanzar', 'retirarse') for n in (16, 100) for arm, t in arms)
    rows += tuple((f't285-flanquear-b{n}-{arm}', f't256-flanquear-b{n}-r4', {'tags': t} if t else {})
                  for n in (64, 100) for arm, t in flank)
    presets = _copies(d, rows, 't285-', 'F265', lambda sid: 't285-ordcolas-flanco' if 'flanquear' in sid
                      else 't285-ordcolas-b16' if '-b16-' in sid else 't285-ordcolas-b100', seeds)
    save(d); print(','.join(presets))

def gen_refugiovuelve286(seeds=30):
    """F266 (O3): ¿se van del refugio porque nadie los vuelve a mandar a su puesto? Copias de t255-retirar (F233: 4 contra
    8 saqueadores, refuge:40, casa, RETIRARSE desde 0 + retreat:flee): base · retreat:repath · repath + retreat:deaf; y
    las mismas tres con 8 vindicadores (rojo minecraft:vindicator, threat:vindicator). Un preset t286-refugio-vuelve,
    n = 30, sin mods, seed 25500 (la de F233)."""
    d = load()
    arms = (('base', []), ('repath', ['retreat:repath']), ('repath-deaf', ['retreat:repath', 'retreat:deaf']))
    rows = tuple((f't286-{foe}-{arm}', 't255-retirar',
                  dict({'tags': t} if t else {}, **({'redSpec': {'kind': 'minecraft:vindicator'}} if foe == 'vind' else {})))
                 for foe in ('pill', 'vind') for arm, t in arms)
    presets = _copies(d, rows, 't286-', 'F266', lambda sid: 't286-refugio-vuelve', seeds)
    for sc in d['scenarios']:
        if sc['id'].startswith('t286-vind-'):
            sc['tags'] = ['threat:vindicator' if t == 'threat:minecraft:pillager' else t for t in sc['tags']]
    save(d); print(','.join(presets))

def gen_lodestado287(seeds=30):
    """F267 (O8): freno de IA por estado (solo el mob ocioso). Filas de F264 (t96-scale-800 + reorder:30, blue 500,
    maxSide:500): ctl · lod:ai:2:0 (techo) · lod:ai:2:state:8 · lod:ai:4:state:8 · lod:ai:4:state:16. F264 con 4 filas
    llegó solo a n = 20 en 105 min, así que se parte en cuatro presets de dos filas, cada uno con su ctl (mismo
    escenario t287-1000-ctl): t287-lodestado-2s8, -4s8, -4s16, -techo. minutes 3, sin mods, seed 28700."""
    d = load()
    base = ['reorder:30', 'maxSide:500']
    arms = (('2s8', 'lod:ai:2:state:8'), ('4s8', 'lod:ai:4:state:8'), ('4s16', 'lod:ai:4:state:16'), ('techo', 'lod:ai:2:0'))
    rows = (('t287-1000-ctl', 't96-scale-800', {'blue': 500, 'tags': base}),) + tuple(
        (f't287-1000-{a}', 't96-scale-800', {'blue': 500, 'tags': base + [tag]}) for a, tag in arms)
    presets = _copies(d, rows, 't287-', 'F267', lambda sid: 't287-lodestado-' + sid.split('-')[-1], seeds)
    ctl = presets.pop('t287-lodestado-ctl')['scenarios']
    for p in presets.values():
        p['scenarios'] = ctl + p['scenarios']
        p['minutes'] = 3
    d['presets'].pop('t287-lodestado-ctl', None)
    save(d); print(','.join(presets))

def gen_lodlejos264(seeds=30):
    """F264 (O8): freno de IA solo lejos del observador a 1000. Copia de gen_lod1000262 con cuatro filas, todas
    copias de t96-scale-800 + reorder:30, blue 500, maxSide:500: t284-1000-ctl (sin lod), t284-1000-lod2d0
    (lod:ai:2:0), t284-1000-lod2d48 (lod:ai:2:48) y t284-1000-lod2d96 (lod:ai:2:96). Un preset t284-lodlejos,
    minutes 3, sin mods, seed 28400."""
    d = load()
    base = ['reorder:30', 'maxSide:500']
    rows = (('t284-1000-ctl', 't96-scale-800', {'blue': 500, 'tags': base}),
            ('t284-1000-lod2d0', 't96-scale-800', {'blue': 500, 'tags': base + ['lod:ai:2:0']}),
            ('t284-1000-lod2d48', 't96-scale-800', {'blue': 500, 'tags': base + ['lod:ai:2:48']}),
            ('t284-1000-lod2d96', 't96-scale-800', {'blue': 500, 'tags': base + ['lod:ai:2:96']}))
    presets = _copies(d, rows, 't284-', 'F264', lambda sid: 't284-lodlejos', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_lod1000262(seeds=30):
    """F262 (O8): ¿el freno de IA (lod:ai:2:0, los dos bandos) lleva 1000 a cumplir y abre 1200? Copia de
    gen_coste1000255 con tres filas, todas copias de t96-scale-800 + reorder:30: t282-1000-ctl (blue 500,
    maxSide:500, repite la fila de 1000 de F255), t282-1000-lod2 (igual + lod:ai:2:0) y t282-1200-lod2 (blue 600,
    maxSide:600, lod:ai:2:0). Un preset t282-lod1000, minutes 3, sin mods, seed 27500 (pareada con F255)."""
    d = load()
    rows = (('t282-1000-ctl', 't96-scale-800', {'blue': 500, 'tags': ['reorder:30', 'maxSide:500']}),
            ('t282-1000-lod2', 't96-scale-800', {'blue': 500, 'tags': ['reorder:30', 'maxSide:500', 'lod:ai:2:0']}),
            ('t282-1200-lod2', 't96-scale-800', {'blue': 600, 'tags': ['reorder:30', 'maxSide:600', 'lod:ai:2:0']}))
    presets = _copies(d, rows, 't282-', 'F262', lambda sid: 't282-lod1000', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_coste1000255(seeds=30):
    """F255 (O8): 2.o lote de F236 con n = 30. Copia de gen_coste1000257 sin la fila de 800: 900 (blue = 450,
    maxSide:450) y 1000 (blue = 500, maxSide:500), copias de t96-scale-800 + reorder:30. Un preset t275-o8-2lote,
    minutes 3, sin mods, seed 27500."""
    d = load()
    rows = (('t275-900-mixto', 't96-scale-800', {'blue': 450, 'tags': ['reorder:30', 'maxSide:450']}),
            ('t275-1000-mixto', 't96-scale-800', {'blue': 500, 'tags': ['reorder:30', 'maxSide:500']}))
    presets = _copies(d, rows, 't275-', 'F255', lambda sid: 't275-o8-2lote', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_dung268(seeds=30):
    """F247 (O12 propuesto): mazmorras, 1.a limpieza: ¿paga la capa de grupo dentro de la cabaña? Copia de
    gen_dung266 con solo las filas ac-v8 (placeTpl:alexscaves:underground_cabin_3 + 8 vindicadores) y nada-v8
    (struct, sin estructura, + 8 vindicadores), cada una con y sin capa de grupo (-solo = + off:group). Mismo azul
    8 = 4 escudos + 4 arcos rango 1, llano, distance 20, 3 min, off:morale, nostuck. Un preset t268-dung-grupo,
    n = 30, con mods (lista explícita), seed 26800 pareada. Sin Java."""
    d = load()
    base = (('ac-v8', ['placeTpl:alexscaves:underground_cabin_3', 'guardians:minecraft:vindicator:8']),
            ('nada-v8', ['struct', 'guardians:minecraft:vindicator:8']))
    arms = []
    for arm, extra in base:
        arms += [(arm, extra), (arm + '-solo', extra + ['off:group'])]
    new, presets = [], {}
    for arm, extra in arms:
        sid = f't268-dung-{arm}'
        new.append({'id': sid, 'terrain': 'flat', 'distance': 20, 'position': 'front',
                    'tags': ['off:morale', 'nostuck'] + extra,
                    'blue': {'kind': 'guard', 'count': 8, 'role': 'mix:shield=4,archer=4', 'rank': 1},
                    'red': {'kind': 'guard', 'count': 0}, 'minutes': 3,
                    'note': 'F247: mazmorra con/sin capa de grupo (' + ', '.join(extra) + ')'})
        presets.setdefault('t268-dung-grupo', {'scenarios': [], 'seeds': seeds, 'minutes': 3})['scenarios'].append(sid)
    replace_round(d, 't268-', new, presets); save(d)
    print(','.join(presets))

def _dung_grupo(rnd, prefix, preset, base, seeds, ficha):
    """Comun a gen_llano270 / gen_dung271: filas de gen_dung268 (azul 8 = 4 escudos + 4 arcos rango 1, llano,
    distance 20, 3 min, off:morale, nostuck), cada base con y sin capa de grupo (-solo = + off:group)."""
    d = load()
    arms = []
    for arm, extra in base:
        arms += [(arm, extra), (arm + '-solo', extra + ['off:group'])]
    new, presets = [], {}
    for arm, extra in arms:
        sid = f't{rnd}-{prefix}-{arm}'
        new.append({'id': sid, 'terrain': 'flat', 'distance': 20, 'position': 'front',
                    'tags': ['off:morale', 'nostuck'] + extra,
                    'blue': {'kind': 'guard', 'count': 8, 'role': 'mix:shield=4,archer=4', 'rank': 1},
                    'red': {'kind': 'guard', 'count': 0}, 'minutes': 3,
                    'note': f'{ficha}: mazmorra/llano con/sin capa de grupo (' + ', '.join(extra) + ')'})
        presets.setdefault(preset, {'scenarios': [], 'seeds': seeds, 'minutes': 3})['scenarios'].append(sid)
    replace_round(d, f't{rnd}-', new, presets); save(d)
    print(','.join(presets))

def gen_llano270(seeds=60):
    """F250 (O7): 2.o lote del dato en llano de F247. Copia exacta de las filas nada-v8 / nada-v8-solo de
    gen_dung268 (struct, sin estructura, 8 vindicadores). Un preset t270-llano-grupo, n = 60, seed 27000 pareada,
    mods iceandfire,uranus,jupiter,alexscaves,citadel. Sin Java."""
    _dung_grupo(270, 'llano', 't270-llano-grupo',
                (('nada-v8', ['struct', 'guardians:minecraft:vindicator:8']),), seeds, 'F250')

def gen_dung271(seeds=30):
    """F251 (O12 propuesto): copia de gen_dung268 con 16 vindicadores en vez de 8: ac-v16 (cabana alexscaves) y
    nada-v16 (struct, llano), con y sin capa de grupo. Un preset t271-dung16, n = 30, seed 27100 pareada, mismos
    mods. Sin Java."""
    _dung_grupo(271, 'dung', 't271-dung16',
                (('ac-v16', ['placeTpl:alexscaves:underground_cabin_3', 'guardians:minecraft:vindicator:16']),
                 ('nada-v16', ['struct', 'guardians:minecraft:vindicator:16'])), seeds, 'F251')

def gen_ignishoy264(seeds=30):
    """F243 (O6): ¿se mantiene la cifra de O6 con los valores por defecto de hoy, y qué da un mixto? Copias exactas de
    t88-ignis (8 arcos netherita+, control de O6): a8 = sin cambios, s4a4 = rol mix:shield=4,archer=4, s4a4-nosync =
    igual + off:meleeSync. Un preset t264-ignis-hoy, n = 30, minutes 4 (los de la base), mods=bestiario, seed 26300."""
    d = load()
    mix = 'mix:shield=4,archer=4'
    rows = (('t264-ignis-a8', 't88-ignis', {}), ('t264-ignis-s4a4', 't88-ignis', {'role': mix}),
            ('t264-ignis-s4a4-nosync', 't88-ignis', {'role': mix, 'tags': ['off:meleeSync']}))
    presets = _copies(d, rows, 't264-', 'F243', lambda sid: 't264-ignis-hoy', seeds)
    save(d); print(','.join(presets))

def gen_tremorcurva259(seeds=30):
    """F238 (O5): curva de escudos contra Tremorzilla con meleeSync por defecto (F232). Copias exactas de t87-escudos
    (brazo de 16 de F216) cambiando solo blue = 8 / 12 / 16; sin melee:sync ni off:meleeSync (se mide el defecto).
    Un preset t259-tremor-curva, n = 30, minutes 5, mods=bestiario, seed 25900."""
    d = load()
    rows = tuple((f't259-escudos{n}', 't87-escudos', {'blue': n}) for n in (8, 12, 16))
    presets = _copies(d, rows, 't259-', 'F238', lambda sid: 't259-tremor-curva', seeds)
    for p in presets.values():
        p['minutes'] = 5
    save(d); print(','.join(presets))

def gen_tremorcurva240(seeds=30):
    """F240 (O5): ¿bastan 10 escudos contra Tremorzilla? Copia de gen_tremorcurva259 (base t87-escudos, meleeSync por
    defecto, sin etiquetas de sync) con blue = 10 / 12 (12 = ancla contra F238). Un preset t261-tremor-fina, n = 30,
    minutes 5, mods=bestiario, seed 25900 (las semillas de F238)."""
    d = load()
    rows = tuple((f't261-escudos{n}', 't87-escudos', {'blue': n}) for n in (10, 12))
    presets = _copies(d, rows, 't261-', 'F240', lambda sid: 't261-tremor-fina', seeds)
    for p in presets.values():
        p['minutes'] = 5
    save(d); print(','.join(presets))

def gen_salida239(seeds=30):
    """F239 (O3): la salida de cuatro con más rojo. Copia de gen_salida255 (base t92-vindicadores80-pelear, azul 2
    escudos + 2 arcos, refuge:40, off:morale, mismo tope de 2 min) con dos brazos (pelear; retirar = RETIRARSE desde 0
    + retreat:flee) por rojo: p16 / p24 (minecraft:pillager) y v8 (vindicator, etiqueta threat:vindicator de la base).
    6 escenarios t260-<rojo>-<brazo>, un preset t260-salida-rojo, n = 30, sin mods, seed 26000."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    base = by['t92-vindicadores80-pelear']
    flee = ['instruction:RETIRARSE', 'instructionAt:0', 'retreat:flee']
    reds = (('p16', 'minecraft:pillager', 16), ('p24', 'minecraft:pillager', 24), ('v8', 'vindicator', 8))
    new, presets = [], {}
    for red, kind, n in reds:
        for arm, extra in (('pelear', []), ('retirar', flee)):
            sc = json.loads(json.dumps(base))
            sc['id'] = f't260-{red}-{arm}'
            threat = 'threat:vindicator' if kind == 'vindicator' else f'threat:{kind}'
            tags = ['refuge:40' if t == 'refuge:16' else threat if t == 'threat:vindicator' else t for t in sc['tags']]
            if 'off:morale' not in tags:
                tags.append('off:morale')
            sc['tags'] = tags + extra
            sc['blue'].update({'count': 4, 'role': 'mix:shield=2,archer=2'})
            sc['red'].update({'kind': kind, 'count': n})
            sc['note'] = f'F239: copia de {base["id"]} con azul 2 escudos + 2 arcos, rojo {n} {kind}, refuge:40' \
                + (', ' + ', '.join(extra) if extra else '')
            new.append(sc)
            presets.setdefault('t260-salida-rojo', {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})['scenarios'].append(sc['id'])
    replace_round(d, 't260-', new, presets); save(d)
    print(','.join(presets))

def gen_salida241(seeds=30):
    """F241 (O3): la salida de cuatro con rojo grande. Copia de gen_salida239 (base t92-vindicadores80-pelear, azul 2
    escudos + 2 arcos, refuge:40, off:morale, tope 2 min) con rojos p32 / p48 (minecraft:pillager) y r1 (1 ravager,
    etiqueta threat:ravager como t92-devastadores8). Brazos pelear / retirar (RETIRARSE desde 0 + retreat:flee).
    6 escenarios t262-<rojo>-<brazo>, un preset t262-salida-grande, n = 30, sin mods, seed 26200."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    base = by['t92-vindicadores80-pelear']
    flee = ['instruction:RETIRARSE', 'instructionAt:0', 'retreat:flee']
    reds = (('p32', 'minecraft:pillager', 32), ('p48', 'minecraft:pillager', 48), ('r1', 'ravager', 1))
    new, presets = [], {}
    for red, kind, n in reds:
        for arm, extra in (('pelear', []), ('retirar', flee)):
            sc = json.loads(json.dumps(base))
            sc['id'] = f't262-{red}-{arm}'
            threat = f'threat:{kind}'
            tags = ['refuge:40' if t == 'refuge:16' else threat if t == 'threat:vindicator' else t for t in sc['tags']]
            if 'off:morale' not in tags:
                tags.append('off:morale')
            sc['tags'] = tags + extra
            sc['blue'].update({'count': 4, 'role': 'mix:shield=2,archer=2'})
            sc['red'].update({'kind': kind, 'count': n})
            sc['note'] = f'F241: copia de {base["id"]} con azul 2 escudos + 2 arcos, rojo {n} {kind}, refuge:40' \
                + (', ' + ', '.join(extra) if extra else '')
            new.append(sc)
            presets.setdefault('t262-salida-grande', {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})['scenarios'].append(sc['id'])
    replace_round(d, 't262-', new, presets); save(d)
    print(','.join(presets))

def gen_arma265(seeds=8):
    """F244 (O11 propuesto): arsenal, prueba de capacidad. 8 guardias espada (rango 1) contra 16 zombis, llano, distance
    20, off:morale, 3 min. Brazos: hierro = control (espada de hierro); dragonfuego = blueHand:iceandfire:
    dragonsteel_fire_sword; dragonhielo = blueHand:iceandfire:dragonsteel_ice_sword (ids leídos del jar
    iceandfire-2.0-beta.17). Medidas fx:* (debug/sim/SimArsenal). Un preset t265-arma, n = 8 (exploración),
    mods=iceandfire,uranus,jupiter,citadel, seed 26500."""
    d = load()
    arms = (('hierro', []), ('dragonfuego', ['blueHand:iceandfire:dragonsteel_fire_sword']),
            ('dragonhielo', ['blueHand:iceandfire:dragonsteel_ice_sword']))
    new, presets = [], {}
    for arm, extra in arms:
        sid = f't265-arma-{arm}'
        new.append({'id': sid, 'terrain': 'flat', 'distance': 20, 'position': 'front',
                    'tags': ['off:morale'] + extra,
                    'blue': {'kind': 'guard', 'count': 8, 'role': 'melee', 'rank': 1},
                    'red': {'kind': 'zombie', 'count': 16, 'role': 'melee'}, 'minutes': 3,
                    'note': 'F244: arsenal, 8 espadas vs 16 zombis' + (' (' + ', '.join(extra) + ')' if extra else ' (control hierro)')})
        presets.setdefault('t265-arma', {'scenarios': [], 'seeds': seeds, 'minutes': 3})['scenarios'].append(sid)
    replace_round(d, 't265-', new, presets); save(d)
    print(','.join(presets))

def gen_arma267(seeds=8):
    """F246 (O11 propuesto): arsenal, capacidad 2. Copia de gen_arma265 con otro rojo: 8 guardias espada (rango 1)
    contra 4 devastadores (ravager, 100 de vida, role native), llano, distance 20, off:morale, 3 min. Brazos hierro
    (control), dragonfuego, dragonhielo. Un preset t267-arma, n = 8, mods=iceandfire,uranus,jupiter,citadel, seed 26700."""
    d = load()
    arms = (('hierro', []), ('dragonfuego', ['blueHand:iceandfire:dragonsteel_fire_sword']),
            ('dragonhielo', ['blueHand:iceandfire:dragonsteel_ice_sword']))
    new, presets = [], {}
    for arm, extra in arms:
        sid = f't267-arma-{arm}'
        new.append({'id': sid, 'terrain': 'flat', 'distance': 20, 'position': 'front',
                    'tags': ['off:morale'] + extra,
                    'blue': {'kind': 'guard', 'count': 8, 'role': 'melee', 'rank': 1},
                    'red': {'kind': 'ravager', 'count': 4, 'role': 'native'}, 'minutes': 3,
                    'note': 'F246: arsenal, 8 espadas vs 4 devastadores' + (' (' + ', '.join(extra) + ')' if extra else ' (control hierro)')})
        presets.setdefault('t267-arma', {'scenarios': [], 'seeds': seeds, 'minutes': 3})['scenarios'].append(sid)
    replace_round(d, 't267-', new, presets); save(d)
    print(','.join(presets))

def gen_keepdefecto288(seeds=30):
    """F268 (O7): la cola conserva el turno, a valor por defecto ([command] slotKeepTurn = true). Copias de
    t285-flanquear-b64-base y -b100-base: defecto (sin etiqueta) · etiqueta (ord:keep) · apagado (off:ordKeep).
    Un preset por tamaño (corren en paralelo en una llamada): t288-keep-defecto-b64, t288-keep-defecto-b100.
    n = 30, sin mods, seed 28800."""
    d = load()
    arms = (('defecto', []), ('etiqueta', ['ord:keep']), ('apagado', ['off:ordKeep']))
    rows = tuple((f't288-flanquear-b{n}-{arm}', f't285-flanquear-b{n}-base', {'tags': t} if t else {})
                 for n in (64, 100) for arm, t in arms)
    presets = _copies(d, rows, 't288-', 'F268', lambda sid: 't288-keep-defecto-b' + sid.split('-b')[1].split('-')[0], seeds)
    save(d); print(','.join(presets))

def gen_repathdefecto289(seeds=30):
    """F269 (O3): la retirada ordenada re-encamina, a valor por defecto ([command] retreatRepath = true). Copias de
    t286-pill-base y t286-vind-base: defecto (sin etiqueta) · etiqueta (retreat:repath) · apagado (off:retreatRepath).
    Un preset t289-repath-defecto, n = 30, sin mods, seed 28900."""
    d = load()
    arms = (('defecto', []), ('etiqueta', ['retreat:repath']), ('apagado', ['off:retreatRepath']))
    rows = tuple((f't289-{foe}-{arm}', f't286-{foe}-base', {'tags': t} if t else {})
                 for foe in ('pill', 'vind') for arm, t in arms)
    presets = _copies(d, rows, 't289-', 'F269', lambda sid: 't289-repath-defecto', seeds)
    save(d); print(','.join(presets))

def gen_armaefecto290(seeds=8):
    """F270 (O11 propuesto): arsenal, capacidad 3: Rally llama a Item#hurtEnemy tras el golpe del guardia. Copias de
    t267-arma-{hierro,dragonfuego,dragonhielo} (F246), cada una sin y con arsenal:hurtEnemy. Un preset
    t290-arma-efecto, n = 8, mods=iceandfire,uranus,jupiter,citadel, seed 29000."""
    d = load()
    rows = tuple((f't290-arma-{arm}' + ('-fx' if fx else ''), f't267-arma-{arm}', {'tags': ['arsenal:hurtEnemy']} if fx else {})
                 for arm in ('hierro', 'dragonfuego', 'dragonhielo') for fx in (False, True))
    presets = _copies(d, rows, 't290-', 'F270', lambda sid: 't290-arma-efecto', seeds)
    save(d); print(','.join(presets))

def gen_salidacaido291(seeds=30):
    """F234 (O3): la salida de cuatro con herido y caído. Copias de t286-pill-base y t286-vind-base (F266), todas con
    retreat:repath y wound:1:25: utilitaria (downed) · moralista (downed + carry) · moralista-solo (+ off:group) ·
    sin-caido (control) · y solo contra saqueadores moralista-sorda (moralista + retreat:deaf). Dos presets en la misma
    llamada: t291-salida-caido-pill (5 filas), t291-salida-caido-vind (4). n = 30, sin mods, seed 29100."""
    d = load()
    base = ['retreat:repath', 'wound:1:25']
    arms = (('utilitaria', ['downed']), ('moralista', ['downed', 'carry']),
            ('moralista-solo', ['downed', 'carry', 'off:group']), ('sin-caido', []),
            ('moralista-sorda', ['downed', 'carry', 'retreat:deaf']))
    rows = tuple((f't291-{foe}-{arm}', f't286-{foe}-base', {'tags': base + t})
                 for foe in ('pill', 'vind') for arm, t in arms if not (foe == 'vind' and arm == 'moralista-sorda'))
    presets = _copies(d, rows, 't291-', 'F234', lambda sid: 't291-salida-caido-' + sid.split('-')[1], seeds)
    save(d); print(','.join(presets))

def gen_armaefecto292(seeds=30):
    """F271: arsenal, capacidad 3b: la foto "antes" de SimArsenal.meleeHit se toma antes de hurtEnemy. Copias exactas
    de t290-arma-{dragonfuego,dragonhielo}[-fx] (sin hierro). Un preset t292-arma-efecto, n = 30,
    mods=iceandfire,uranus,jupiter,citadel, seed 29400."""
    d = load()
    rows = tuple((f't292-arma-{arm}' + ('-fx' if fx else ''), f't290-arma-{arm}' + ('-fx' if fx else ''), {})
                 for arm in ('dragonfuego', 'dragonhielo') for fx in (False, True))
    presets = _copies(d, rows, 't292-', 'F271', lambda sid: 't292-arma-efecto', seeds)
    save(d); print(','.join(presets))

def gen_caidoign293(seeds=30):
    """F272 (O3): el caído, capacidad 2: el rojo suelta al caído y no lo puede volver a elegir (downed:ignored, solo
    sim). Copias de t291-vind-{utilitaria,moralista} (retreat:repath + wound:1:25 + downed [+ carry]), cada una sin y
    con downed:ignored. Un preset t293-caido-ign, n = 30, sin mods, seed 29500."""
    d = load()
    rows = tuple((f't293-vind-{arm}' + ('-ign' if ign else ''), f't291-vind-{arm}',
                  {'tags': ['downed:ignored']} if ign else {})
                 for arm in ('utilitaria', 'moralista') for ign in (False, True))
    presets = _copies(d, rows, 't293-', 'F272', lambda sid: 't293-caido-ign', seeds)
    save(d); print(','.join(presets))

def gen_arcopies297(seeds=30):
    """F274 (O7): ¿el arquero frena RETIRARSE porque su meta de tiro le para los pies? Copias de t285-<ins>-b100-base
    (filas r4 de F265 con ordResp, valores por defecto de hoy). RETIRARSE y AVANZAR x 100: base · ord:bowWalk ·
    ord:now + ord:nodelay · now + nodelay + bowWalk. Partido por instrucción (corren en paralelo en una llamada):
    t297-arcopies-retirarse, t297-arcopies-avanzar. n = 30, sin mods, seed 29700."""
    d = load()
    arms = (('base', []), ('bowwalk', ['ord:bowWalk']), ('now-nodelay', ['ord:now', 'ord:nodelay']),
            ('now-nodelay-bowwalk', ['ord:now', 'ord:nodelay', 'ord:bowWalk']))
    rows = tuple((f't297-{ins}-b100-{arm}', f't285-{ins}-b100-base', {'tags': t} if t else {})
                 for ins in ('retirarse', 'avanzar') for arm, t in arms)
    presets = _copies(d, rows, 't297-', 'F274', lambda sid: 't297-arcopies-' + sid.split('-')[1], seeds)
    save(d); print(','.join(presets))

def gen_bowwalkjuego298(seeds=30):
    """F275 (O7): ¿una lectura que el juego tiene (puesto de GuardPosts a > 2 bloques, puesto hace <= 200 ticks) da
    el efecto del oráculo de F274? Copias de t285-<ins>-b100-base (filas r4 de F265, valores por defecto de hoy, sin
    now/nodelay). RETIRARSE y AVANZAR x 100: base · ord:bowWalk (lectura de juego) · ord:bowWalkOracle (lectura de
    F274). Partido por instrucción (una llamada): t298-bowwalk-juego-retirarse, t298-bowwalk-juego-avanzar.
    n = 30, sin mods, seed 29900."""
    d = load()
    arms = (('base', []), ('juego', ['ord:bowWalk']), ('oraculo', ['ord:bowWalkOracle']))
    rows = tuple((f't298-{ins}-b100-{arm}', f't285-{ins}-b100-base', {'tags': t} if t else {})
                 for ins in ('retirarse', 'avanzar') for arm, t in arms)
    presets = _copies(d, rows, 't298-', 'F275', lambda sid: 't298-bowwalk-juego-' + sid.split('-')[1], seeds)
    save(d); print(','.join(presets))

def gen_armageneral298(seeds=30):
    """F276: arsenal, capacidad 4: ¿arsenal:hurtEnemy vale más allá del hielo y el fuego? Copias de
    t292-arma-dragonhielo[-fx] cambiando solo blueHand y el rojo: rayo = iceandfire:dragonsteel_lightning_sword vs
    4 ravager; plata = iceandfire:silver_sword vs 4 iceandfire:dread_thrall (no muerto: #minecraft:undead en IaF CE
    1.21.1). Ids comprobados en IafItems.java (IAFEnvoy/IceAndFire-CE, rama 1.21.1). Prefijo de reemplazo
    't298-arma-' (no 't298-': ahí viven las filas de F275). Un preset t298-arma-general, n = 30,
    mods=iceandfire,uranus,jupiter,citadel, seed 30100."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    arms = (('rayo', 'iceandfire:dragonsteel_lightning_sword', 'ravager'),
            ('plata', 'iceandfire:silver_sword', 'iceandfire:dread_thrall'))
    new, presets = [], {}
    for arm, hand, foe in arms:
        for fx in (False, True):
            base = 't292-arma-dragonhielo' + ('-fx' if fx else '')
            sc = json.loads(json.dumps(by[base]))
            sc['id'] = f't298-arma-{arm}' + ('-fx' if fx else '')
            sc['tags'] = [t for t in sc['tags'] if not t.startswith('blueHand:')] + [f'blueHand:{hand}']
            sc['red']['kind'] = foe
            sc['note'] = f'F276: copia de {base}, blueHand = {hand}, rojo = 4 {foe}'
            new.append(sc)
            presets.setdefault('t298-arma-general', {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})['scenarios'].append(sc['id'])
    replace_round(d, 't298-arma-', new, presets); save(d)
    print(','.join(presets))

def gen_bowwalkescala300(seeds=30):
    """F278 (O7): ¿bowWalk (lectura de juego) ayuda también a 16 y 64? Copias de t256-avanzar-b{16,64}-r4 (las mismas
    bases que t285-*-base de F265/F275, con ordResp). AVANZAR x 16 y 64: off:bowWalk (base, no depende del defecto de
    F277) · ord:bowWalk. Un preset t300-bowwalk-escala, n = 30, sin mods, seed 30300."""
    d = load()
    arms = (('base', ['off:bowWalk']), ('juego', ['ord:bowWalk']))
    rows = tuple((f't300-avanzar-b{n}-{arm}', f't256-avanzar-b{n}-r4', {'tags': t})
                 for n in (16, 64) for arm, t in arms)
    presets = _copies(d, rows, 't300-', 'F278', lambda sid: 't300-bowwalk-escala', seeds)
    save(d); print(','.join(presets))

def gen_ordvigente304(seeds=30):
    """F279 (O7): cifra vigente de las tres órdenes con los defectos de hoy (slotKeepTurn, retreatRepath, bowWalk).
    Copias de t256-{avanzar,retirarse,flanquear}-b{16,64,100}-r4 (ordResp): hoy (sin etiquetas) · ayer (off:bowWalk +
    off:ordKeep + off:retreatRepath; SimExtras líneas 104/190/192 fuerzan las tres claves a FALSE). Un preset por
    instrucción (una llamada): t304-vigente-{avanzar,retirarse,flanquear}. n = 30, sin mods, seed 30400."""
    d = load()
    arms = (('hoy', []), ('ayer', ['off:bowWalk', 'off:ordKeep', 'off:retreatRepath']))
    rows = tuple((f't304-{ins}-b{n}-{arm}', f't256-{ins}-b{n}-r4', {'tags': t} if t else {})
                 for ins in ('avanzar', 'retirarse', 'flanquear') for n in (16, 64, 100) for arm, t in arms)
    presets = _copies(d, rows, 't304-', 'F279', lambda sid: 't304-vigente-' + sid.split('-')[1], seeds)
    save(d); print(','.join(presets))

def gen_armamods305(seeds=30):
    """F280: arsenal, capacidad 5: arsenal:hurtEnemy con armas de Cataclysm 3.33 y Alex's Caves 2.0.10 (leídas con
    javap en los jar de ci/modpack.json; cuerpo a cuerpo, sin use() y con efecto en hurtEnemy que no exige Player):
    cataclysm:infernal_forge (Infernal_forge: sonido + knockback 0,5) y cataclysm:void_forge (Void_forge: igual);
    alexscaves:primitive_club (PrimitiveClubItem: STUNNED al azar) y alexscaves:desolate_dagger (DesolateDaggerItem:
    lanza 1 DesolateDaggerEntity al blanco). Copias de t292-arma-dragonhielo[-fx] cambiando solo blueHand; rojo 4
    ravager como t292. Un preset t305-arma-mods, n = 30, seed 30500,
    mods=cataclysm 1.21.1-3.33,lionfishapi,curios-neoforge,geckolib-neoforge-1.21.1-4.9.2,alexscaves,citadel."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    arms = (('infernalforge', 'cataclysm:infernal_forge'), ('voidforge', 'cataclysm:void_forge'),
            ('club', 'alexscaves:primitive_club'), ('daga', 'alexscaves:desolate_dagger'))
    new, presets = [], {}
    for arm, hand in arms:
        for fx in (False, True):
            base = 't292-arma-dragonhielo' + ('-fx' if fx else '')
            sc = json.loads(json.dumps(by[base]))
            sc['id'] = f't305-arma-{arm}' + ('-fx' if fx else '')
            sc['tags'] = [t for t in sc['tags'] if not t.startswith('blueHand:')] + [f'blueHand:{hand}']
            sc['note'] = f'F280: copia de {base}, blueHand = {hand}, rojo = 4 ravager'
            new.append(sc)
            presets.setdefault('t305-arma-mods', {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})['scenarios'].append(sc['id'])
    replace_round(d, 't305-', new, presets); save(d)
    print(','.join(presets))

def gen_armagrupo306(seeds=30):
    """F281: arsenal x capa de grupo: ¿el empuje (forja infernal) y el aturdir (garrote) cambian lo que vale el foco
    compartido + melee:sync? Copias de t305-arma-{infernalforge,club}[-fx], cada una sin y con off:group (azul
    individual: FireWindows.simOffBlue, apaga también melee:sync, F213). Forja contra 4 ravager (como t305); garrote
    contra 8 ravager (con 4 la fila -fx estaba en el techo). Un preset t306-arma-grupo, n = 30, seed 30600,
    mods=cataclysm 1.21.1-3.33,lionfishapi,curios-neoforge,geckolib-neoforge-1.21.1-4.9.2,alexscaves,citadel."""
    d = load()
    arms = (('forge', 'infernalforge', {}), ('club8', 'club', {'red': 8}))
    rows = []
    for name, src, ch in arms:
        for fx in (False, True):
            for solo in (False, True):
                c = dict(ch)
                if solo:
                    c['tags'] = ['off:group']
                rows.append((f't306-arma-{name}' + ('-fx' if fx else '') + ('-solo' if solo else ''),
                             f't305-arma-{src}' + ('-fx' if fx else ''), c))
    presets = _copies(d, tuple(rows), 't306-', 'F281', lambda sid: 't306-arma-grupo', seeds)
    save(d); print(','.join(presets))

def gen_armagrupo307(seeds=30):
    """F282: copia exacta de las 4 filas forge* de gen_armagrupo306 (t306-arma-forge[-fx][-solo]) con el rojo en 3
    ravager (nada mas cambia): ¿sale forge-solo del suelo y sigue la interaccion efecto x capa de grupo? Un preset
    t307-forja3, n = 30, seed 30700, mods = los de F281."""
    d = load()
    rows = []
    for fx in ('', '-fx'):
        for solo in ('', '-solo'):
            rows.append((f't307-forge3{fx}{solo}', f't306-arma-forge{fx}{solo}', {'red': 3}))
    presets = _copies(d, tuple(rows), 't307-', 'F282', lambda sid: 't307-forja3', seeds)
    save(d); print(','.join(presets))

def gen_llano308(seeds=30):
    """F283 (O7): copias exactas de t270-llano-nada-v8 / -solo (gen_llano270) con el rojo en 12 y en 16 vindicator
    (solo cambia la etiqueta guardians:minecraft:vindicator:N). Un preset t308-llano-duro, n = 30, seed 30800
    pareada, mods iceandfire,uranus,jupiter,alexscaves,citadel. Sin Java."""
    d = load()
    rows = []
    for n in (12, 16):
        for solo in ('', '-solo'):
            rows.append((f't308-v{n}{solo}', f't270-llano-nada-v8{solo}', {'vind': n}))
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {}
    for sid, base, ch in rows:
        sc = json.loads(json.dumps(by[base]))
        sc['id'] = sid
        sc['tags'] = [f"guardians:minecraft:vindicator:{ch['vind']}" if t == 'guardians:minecraft:vindicator:8' else t
                      for t in sc['tags']]
        sc['note'] = f"F283: copia de {base}, rojo = {ch['vind']} vindicator"
        new.append(sc)
        presets.setdefault('t308-llano-duro', {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})['scenarios'].append(sid)
    replace_round(d, 't308-', new, presets); save(d)
    print(','.join(presets))

def gen_aldeawalk309(seeds=30):
    """F284 (O2): copias exactas de t239-e4a4-sync y t239-s4a4-sync (defectos de hoy), cada una con un gemelo
    + off:bowWalk. Un preset t309-aldea-walk, n = 30, seed 30900, mods=bestiario."""
    d = load()
    nw = {'tags': ['off:bowWalk']}
    rows = (('t309-e4a4', 't239-e4a4-sync', {}), ('t309-e4a4-nowalk', 't239-e4a4-sync', nw),
            ('t309-s4a4', 't239-s4a4-sync', {}), ('t309-s4a4-nowalk', 't239-s4a4-sync', nw))
    presets = _copies(d, rows, 't309-', 'F284', lambda sid: 't309-aldea-walk', seeds)
    save(d); print(','.join(presets))

def gen_llano310(seeds=60):
    """F285 (O7): 2.o lote de F283. Copias exactas de t308-v12 y t308-v12-solo (gen_llano308); solo cambia el
    prefijo del id a t310-. Un preset t310-llano12, n = 60, seed 31000 pareada, mods = los de F283. Sin Java."""
    d = load()
    rows = (('t310-v12', 't308-v12', {}), ('t310-v12-solo', 't308-v12-solo', {}))
    presets = _copies(d, rows, 't310-', 'F285', lambda sid: 't310-llano12', seeds)
    save(d); print(','.join(presets))

def gen_mixta311(seeds=30):
    """F286 (O7): ¿paga la capa de grupo a 8 en pelea mixta? Copias de t270-llano-nada-v8 / -solo (bases de F283) con
    guardians:minecraft:vindicator:N (como gen_llano308) y el rojo = P minecraft:pillager (native, rango 0, como
    t286-pill-base). Brazos v8p4 y v10p6, completo y -solo. Un preset t311-llano-mixta, n = 30, seed 31100 pareada,
    mods iceandfire,uranus,jupiter,alexscaves,citadel. Sin Java."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {}
    for n, p in ((8, 4), (10, 6)):
        for solo in ('', '-solo'):
            base = f't270-llano-nada-v8{solo}'
            sc = json.loads(json.dumps(by[base]))
            sc['id'] = f't311-v{n}p{p}{solo}'
            sc['tags'] = [f'guardians:minecraft:vindicator:{n}' if t == 'guardians:minecraft:vindicator:8' else t
                          for t in sc['tags']]
            sc['red'].update({'kind': 'minecraft:pillager', 'count': p, 'role': 'native', 'rank': 0})
            sc['note'] = f'F286: copia de {base}, guardianes = {n} vindicator, rojo = {p} pillager'
            new.append(sc)
            presets.setdefault('t311-llano-mixta', {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})['scenarios'].append(sc['id'])
    replace_round(d, 't311-', new, presets); save(d)
    print(','.join(presets))

def gen_sordera312(seeds=60):
    """F287 (O3): 2.o lote de retreat:deaf sobre el re-encaminado por defecto (F269). Copias de t286-pill-base:
    t312-pill (control exacto) · t312-pill-deaf (+ retreat:deaf). Un preset t312-sordera, n = 60, seed 31200
    pareada, sin mods. Sin Java."""
    d = load()
    rows = (('t312-pill', 't286-pill-base', {}), ('t312-pill-deaf', 't286-pill-base', {'tags': ['retreat:deaf']}))
    presets = _copies(d, rows, 't312-', 'F287', lambda sid: 't312-sordera', seeds)
    save(d); print(','.join(presets))

def gen_caidopuesto313(seeds=30):
    """F288 (O3): el caído, capacidad 3: el portador mueve su PUESTO al caído (GuardModes.postAndMove; la navegación
    de GV no camina un camino dado sobre el propio puesto). Copias exactas de t293-vind-{utilitaria,moralista}-ign
    (el cambio está en SimDowned bajo downed + carry). Un preset t313-caido-puesto, n = 30, seed 31300 pareada, sin mods."""
    d = load()
    rows = tuple((f't313-vind-{arm}-ign', f't293-vind-{arm}-ign', {}) for arm in ('utilitaria', 'moralista'))
    presets = _copies(d, rows, 't313-', 'F288', lambda sid: 't313-caido-puesto', seeds)
    save(d); print(','.join(presets))

def gen_mixta314(seeds=30):
    """F289 (O7): idéntico a gen_mixta311 salvo las cargas: (6, 8) y (4, 12) (vindicadores de la estructura,
    saqueadores del rojo), para que el rojo dispare a los arcos. Un preset t314-llano-tiradores, n = 30, seed 31400
    pareada, mods iceandfire,uranus,jupiter,alexscaves,citadel. Sin Java."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {}
    for n, p in ((6, 8), (4, 12)):
        for solo in ('', '-solo'):
            base = f't270-llano-nada-v8{solo}'
            sc = json.loads(json.dumps(by[base]))
            sc['id'] = f't314-v{n}p{p}{solo}'
            sc['tags'] = [f'guardians:minecraft:vindicator:{n}' if t == 'guardians:minecraft:vindicator:8' else t
                          for t in sc['tags']]
            sc['red'].update({'kind': 'minecraft:pillager', 'count': p, 'role': 'native', 'rank': 0})
            sc['note'] = f'F289: copia de {base}, guardianes = {n} vindicator, rojo = {p} pillager'
            new.append(sc)
            presets.setdefault('t314-llano-tiradores', {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})['scenarios'].append(sc['id'])
    replace_round(d, 't314-', new, presets); save(d)
    print(','.join(presets))

def gen_sordera315(seeds=60):
    """F290 (O3): 3.er lote de retreat:deaf. Copias exactas de t312-pill y t312-pill-deaf (solo cambia el prefijo a
    t315-). Un preset t315-sordera, n = 60, seed 31500 pareada, sin mods. Sin Java."""
    d = load()
    rows = (('t315-pill', 't312-pill', {}), ('t315-pill-deaf', 't312-pill-deaf', {}))
    presets = _copies(d, rows, 't315-', 'F290', lambda sid: 't315-sordera', seeds)
    save(d); print(','.join(presets))

def gen_aldeagrupo316(seeds=30):
    """F291 (O2, O7): ablación de la capa de grupo en la aldea dura. Copias exactas de t239-e4a4-sync y
    t239-s4a4-sync (bases de F284), cada una con un gemelo + off:group. Un preset t316-aldea-grupo, n = 30,
    seed 31600 pareada, mods=bestiario. Sin Java."""
    d = load()
    og = {'tags': ['off:group']}
    rows = (('t316-e4a4', 't239-e4a4-sync', {}), ('t316-e4a4-solo', 't239-e4a4-sync', og),
            ('t316-s4a4', 't239-s4a4-sync', {}), ('t316-s4a4-solo', 't239-s4a4-sync', og))
    presets = _copies(d, rows, 't316-', 'F291', lambda sid: 't316-aldea-grupo', seeds)
    save(d); print(','.join(presets))

def gen_pinzarojo317(seeds=30):
    """F292 (O7): copia exacta de gen_mixta314 con la carga (6, 8) solamente y sc['position'] = rear o flank (los
    saqueadores salen 12 bloques a la espalda del azul, o por el flanco; SimRunner l. 650-657). Brazos t317-rear,
    t317-rear-solo, t317-flank, t317-flank-solo. Un preset t317-llano-espalda, n = 30, seed 31700 pareada, mods
    iceandfire,uranus,jupiter,alexscaves,citadel. Sin Java."""
    d = load()
    by = {s['id']: s for s in d['scenarios']}
    new, presets = [], {}
    n, p = 6, 8
    for pos in ('rear', 'flank'):
        for solo in ('', '-solo'):
            base = f't270-llano-nada-v8{solo}'
            sc = json.loads(json.dumps(by[base]))
            sc['id'] = f't317-{pos}{solo}'
            sc['tags'] = [f'guardians:minecraft:vindicator:{n}' if t == 'guardians:minecraft:vindicator:8' else t
                          for t in sc['tags']]
            sc['red'].update({'kind': 'minecraft:pillager', 'count': p, 'role': 'native', 'rank': 0})
            sc['position'] = pos
            sc['note'] = f'F292: copia de {base}, guardianes = {n} vindicator, rojo = {p} pillager, position = {pos}'
            new.append(sc)
            presets.setdefault('t317-llano-espalda', {'scenarios': [], 'seeds': seeds, 'minutes': sc['minutes']})['scenarios'].append(sc['id'])
    replace_round(d, 't317-', new, presets); save(d)
    print(','.join(presets))

def gen_candado318(seeds=30):
    """F293: el candado de navegación de GV con el azul apostado. Copias de t5-final-creeper-linea-base (8 = 4 escudos
    + 4 arcos contra 24 creeper): t318-libre (copia exacta) · t318-apostado (+ instruction:MANTENER_LINEA +
    instructionAt:0: blueInstructed() hace que engage() no llame a GuardModes.free y la orden HOLD aposta al azul).
    Contadores act:moveLocked:*, act:dodgePosted, act:dodgeMoved10/N en FieldManual. Un preset t318-candado, n = 30,
    seed 31800 pareada, sin mods."""
    d = load()
    rows = (('t318-libre', 't5-final-creeper-linea-base', {}),
            ('t318-apostado', 't5-final-creeper-linea-base', {'tags': ['instruction:MANTENER_LINEA', 'instructionAt:0']}))
    presets = _copies(d, rows, 't318-', 'F293', lambda sid: 't318-candado', seeds)
    save(d); print(','.join(presets))

def gen_aldeagrupo319(seeds=30):
    """F294 (O2): 2.º lote de la ablación de la capa de grupo en la aldea dura. Copia exacta de gen_aldeagrupo316
    cambiando solo los ids (t319-*). Un preset t319-aldea-grupo, n = 30, seed 31900 pareada, mods=bestiario. Sin Java."""
    d = load()
    og = {'tags': ['off:group']}
    rows = (('t319-e4a4', 't239-e4a4-sync', {}), ('t319-e4a4-solo', 't239-e4a4-sync', og),
            ('t319-s4a4', 't239-s4a4-sync', {}), ('t319-s4a4-solo', 't239-s4a4-sync', og))
    presets = _copies(d, rows, 't319-', 'F294', lambda sid: 't319-aldea-grupo', seeds)
    save(d); print(','.join(presets))

def gen_ordretira320(seeds=30):
    """F295 (responsividad): RETIRARSE sin espera sobre los defectos de hoy. Copias exactas de
    t304-retirarse-b{64,100}-hoy: hoy (copia) · nodelay (+ ord:nodelay, SlotQueue.simNoDelay) · ya (+ ord:now +
    ord:nodelay, InstructionRunner.simOrdNow; SimExtras l. 188/191). Un preset t320-retira-ya, n = 30, seed 32000
    pareada, sin mods. Sin Java."""
    d = load()
    arms = (('hoy', {}), ('nodelay', {'tags': ['ord:nodelay']}), ('ya', {'tags': ['ord:now', 'ord:nodelay']}))
    rows = tuple((f't320-retirarse-b{n}-{arm}', f't304-retirarse-b{n}-hoy', ch) for n in (64, 100) for arm, ch in arms)
    presets = _copies(d, rows, 't320-', 'F295', lambda sid: 't320-retira-ya', seeds)
    save(d); print(','.join(presets))

def gen_cabpareja321(seeds=30):
    """F296 (O4): caballería con espada en pelea pareja. Copias de t136-cab-velocidad-corridors-jinete-igual con 6 u 8
    vindicadores; cada tamaño con un gemelo + off:meleeSync (sync es el defecto desde F232). Un preset t321-cab-pareja,
    n = 30, minutes 3, mods=bestiario, seed 32100."""
    d = load()
    base = 't136-cab-velocidad-corridors-jinete-igual'
    rows = tuple((f't321-r{n}{suf}', base, dict({'red': n}, **ch)) for n in (6, 8)
                 for suf, ch in (('', {}), ('-nosync', {'tags': ['off:meleeSync']})))
    presets = _copies(d, rows, 't321-', 'F296', lambda sid: 't321-cab-pareja', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_ordmantener322(seeds=30):
    """F297 (O7): cifra vigente de MANTENER_LINEA con los defectos de hoy. Mismo patrón que gen_ordvigente304:
    copias de t256-mantener_linea-b{16,64,100}-r4: hoy (sin etiquetas) · ayer (off:bowWalk + off:ordKeep +
    off:retreatRepath). Un preset t322-vigente-mantener, n = 30, sin mods, seed 32200. Sin Java."""
    d = load()
    arms = (('hoy', []), ('ayer', ['off:bowWalk', 'off:ordKeep', 'off:retreatRepath']))
    rows = tuple((f't322-mantener_linea-b{n}-{arm}', f't256-mantener_linea-b{n}-r4', {'tags': t} if t else {})
                 for n in (16, 64, 100) for arm, t in arms)
    presets = _copies(d, rows, 't322-', 'F297', lambda sid: 't322-vigente-mantener', seeds)
    save(d); print(','.join(presets))

def gen_cabhoy323(seeds=30):
    """F298 (O4): cifra vigente de la caballería mixta (4 escudos + 4 arcos montados) con los defectos de hoy.
    Copias exactas de t79-cab-escudos (32 Pax) y t79-p48-cab-escudos (48 Pax): hoy (sin etiquetas) · nosync
    (+ off:meleeSync). Un preset t323-cab-hoy, n = 30, mods=bestiario, seed 32300. Sin Java."""
    d = load()
    ns = {'tags': ['off:meleeSync']}
    rows = (('t323-p32-hoy', 't79-cab-escudos', {}), ('t323-p32-nosync', 't79-cab-escudos', ns),
            ('t323-p48-hoy', 't79-p48-cab-escudos', {}), ('t323-p48-nosync', 't79-p48-cab-escudos', ns))
    presets = _copies(d, rows, 't323-', 'F298', lambda sid: 't323-cab-hoy', seeds)
    save(d); print(','.join(presets))

def gen_aldeagrupo324(seeds=30):
    """F299 (O2): 3.er lote de la ablación de la capa de grupo en la aldea dura. Copia exacta de gen_aldeagrupo319
    cambiando solo los ids (t324-*). Un preset t324-aldea-grupo, n = 30, seed 32400 pareada, mods=bestiario. Sin Java."""
    d = load()
    og = {'tags': ['off:group']}
    rows = (('t324-e4a4', 't239-e4a4-sync', {}), ('t324-e4a4-solo', 't239-e4a4-sync', og),
            ('t324-s4a4', 't239-s4a4-sync', {}), ('t324-s4a4-solo', 't239-s4a4-sync', og))
    presets = _copies(d, rows, 't324-', 'F299', lambda sid: 't324-aldea-grupo', seeds)
    save(d); print(','.join(presets))

def gen_retescala325(seeds=30):
    """F300 (O3): RETIRARSE a 100 con los defectos de hoy (re-encaminado F269). Copias exactas de t197-ret-b{8,100}:
    hoy (las etiquetas de t197 tal cual) · deaf (+ retreat:deaf). Un preset t325-retirada-escala, n = 30, seed 32500
    pareada, sin mods. Sin Java."""
    d = load()
    arms = (('hoy', {}), ('deaf', {'tags': ['retreat:deaf']}))
    rows = tuple((f't325-b{n}-{arm}', f't197-ret-b{n}', ch) for n in (8, 100) for arm, ch in arms)
    presets = _copies(d, rows, 't325-', 'F300', lambda sid: 't325-retirada-escala', seeds)
    save(d); print(','.join(presets))

def gen_cabdura326(seeds=30):
    """F301 (O4): caballería mixta en escenario más duro. Copias exactas de t79-p48-cab-escudos (arena 160,
    mods=bestiario); solo cambia el número de Pax (64 / 80) y, en pie, el rol (mix:shield=4,archer=4, sin @m; el
    resto de etiquetas, incluidas comp:cab y rider:kite, quedan iguales). Un preset t326-cab-dura, n = 30,
    seed 32600 pareada. Sin Java."""
    d = load()
    arms = (('cab', {}), ('pie', {'role': 'mix:shield=4,archer=4'}))
    rows = tuple((f't326-p{n}-{arm}', 't79-p48-cab-escudos', dict({'red': n}, **ch)) for n in (64, 80)
                 for arm, ch in arms)
    presets = _copies(d, rows, 't326-', 'F301', lambda sid: 't326-cab-dura', seeds)
    save(d); print(','.join(presets))

def gen_equivale327(seeds=30):
    """F302 (O7): guardias contra guardias, ¿cuántos guardias vale la coordinación a 32? Copia de gen_dueloescala235
    (base t169-gvg-espejo-8 + off:lowRetreat + melee:sync, arena por defecto) cambiando solo los tamaños: completo
    32 contra 32/40/48 individuales, en azul (off:group:red) y en rojo (off:group). Un preset t327-equivale, n = 30,
    minutes 3, sin mods, seed 32700 pareada. Sin Java."""
    d = load()
    base, nr = 't169-gvg-espejo-8', ['off:lowRetreat', 'melee:sync']
    rows = tuple((f't327-c32-s{m}', base, {'tags': nr + ['off:group:red'], 'blue': 32, 'red': m}) for m in (32, 40, 48))
    rows += tuple((f't327-s{m}-c32', base, {'tags': nr + ['off:group'], 'blue': m, 'red': 32}) for m in (32, 40, 48))
    presets = _copies(d, rows, 't327-', 'F302', lambda sid: 't327-equivale', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t327-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_dung328(seeds=30):
    """F303 (O12 propuesto): mazmorras con rojo que aguante. Copia de gen_dung268 cambiando solo
    guardians:minecraft:vindicator:8 -> :16 (cabaña ac-v16 y llano nada-v16, con y sin capa de grupo). Un preset
    t328-dung-v16, n = 30, seed 33000 pareada, mods iceandfire,uranus,jupiter,alexscaves,citadel. Sin Java."""
    _dung_grupo(328, 'dung', 't328-dung-v16',
                (('ac-v16', ['placeTpl:alexscaves:underground_cabin_3', 'guardians:minecraft:vindicator:16']),
                 ('nada-v16', ['struct', 'guardians:minecraft:vindicator:16'])), seeds, 'F303')

def gen_cabdura329(seeds=30):
    """F304 (O4): caballería mixta aún más dura. Copia exacta de gen_cabdura326 cambiando solo los tamaños
    (64/80 -> 112/144). Un preset t329-cab-dura2, n = 30, seed 33100 pareada, mods=bestiario. Sin Java."""
    d = load()
    arms = (('cab', {}), ('pie', {'role': 'mix:shield=4,archer=4'}))
    rows = tuple((f't329-p{n}-{arm}', 't79-p48-cab-escudos', dict({'red': n}, **ch)) for n in (112, 144)
                 for arm, ch in arms)
    presets = _copies(d, rows, 't329-', 'F304', lambda sid: 't329-cab-dura2', seeds)
    save(d); print(','.join(presets))

def gen_equivale330(seeds=30):
    """F305 (O7): ¿cuántos arqueros vale la coordinación a 32? Copia de gen_equivale327 con role = archer en los dos
    bandos (como gen_dueloarcos245) y M = 32/36/40; más dos filas cuerpo a cuerpo M = 36 (copia exacta de t327).
    Un preset t330-equivale-arcos, n = 30, minutes 3, sin mods, seed 33200 pareada. Sin Java."""
    d = load()
    base, nr = 't169-gvg-espejo-8', ['off:lowRetreat', 'melee:sync']
    arc = {'role': 'archer', 'redSpec': {'role': 'archer'}}
    rows = tuple((f't330-a-c32-s{m}', base, dict({'tags': nr + ['off:group:red'], 'blue': 32, 'red': m}, **arc))
                 for m in (32, 36, 40))
    rows += tuple((f't330-a-s{m}-c32', base, dict({'tags': nr + ['off:group'], 'blue': m, 'red': 32}, **arc))
                  for m in (32, 36, 40))
    rows += (('t330-m-c32-s36', base, {'tags': nr + ['off:group:red'], 'blue': 32, 'red': 36}),
             ('t330-m-s36-c32', base, {'tags': nr + ['off:group'], 'blue': 36, 'red': 32}))
    presets = _copies(d, rows, 't330-', 'F305', lambda sid: 't330-equivale-arcos', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t330-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_equivale331(seeds=30):
    """F306 (O7): ¿el factor de la coordinación cambia con el tamaño? Copia de gen_equivale327 (base t169-gvg-espejo-8
    + off:lowRetreat + melee:sync, arena por defecto, minutes 3) cambiando solo los tamaños: completo 8 contra 8/10/12
    y completo 64 contra 64/72/80, en azul (off:group:red) y en rojo (off:group). Presets t331-equivale8 y
    t331-equivale64, n = 30, sin mods, seed 33300 pareada. Sin Java."""
    d = load()
    base, nr = 't169-gvg-espejo-8', ['off:lowRetreat', 'melee:sync']
    rows = ()
    for n, ms in ((8, (8, 10, 12)), (64, (64, 72, 80))):
        rows += tuple((f't331-c{n}-s{m}', base, {'tags': nr + ['off:group:red'], 'blue': n, 'red': m}) for m in ms)
        rows += tuple((f't331-s{m}-c{n}', base, {'tags': nr + ['off:group'], 'blue': m, 'red': n}) for m in ms)
    small = {f't331-{a}' for a in ('c8-s8', 'c8-s10', 'c8-s12', 's8-c8', 's10-c8', 's12-c8')}
    presets = _copies(d, rows, 't331-', 'F306',
                      lambda sid: 't331-equivale8' if sid in small else 't331-equivale64', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t331-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_ignis332(seeds=30):
    """F307 (O6): ¿cuántos arqueros netherita+ hacen falta contra Ignis? Copias exactas de t264-ignis-a8 (F243)
    cambiando solo blue = 4 / 6 / 8 (8 = control). Un preset t332-ignis-curva, n = 30, minutes 4 (los de la base),
    mods=bestiario, seed 33400 pareada. Sin Java."""
    d = load()
    rows = tuple((f't332-ignis-a{n}', 't264-ignis-a8', {'blue': n}) for n in (4, 6, 8))
    presets = _copies(d, rows, 't332-', 'F307', lambda sid: 't332-ignis-curva', seeds)
    save(d); print(','.join(presets))

def gen_equivale333(seeds=30):
    """F308 (O7): ¿cuántos guardias GV sin Rally empatan con 32 de Rally? Copia de gen_sesgoescala253 (mismas bases y
    etiquetas) con Rally 32 fijo y GV M = 40/48/64, Rally en azul (t217-cac-sync) y en rojo (t169-gvg-espejo-8 +
    off:lowRetreat + melee:sync + norally + norally:fight). Un preset t333-equivale-gv, n = 30, minutes 3, sin mods,
    seed 33500 pareada. Sin Java."""
    d = load()
    nf = ['norally', 'norally:fight']
    rows = []
    for m in (40, 48, 64):
        rows += [(f't333-r32-gv{m}', 't217-cac-sync', {'blue': 32, 'red': m}),
                 (f't333-gv{m}-r32', 't169-gvg-espejo-8',
                  {'tags': ['off:lowRetreat', 'melee:sync'] + nf, 'blue': m, 'red': 32})]
    presets = _copies(d, tuple(rows), 't333-', 'F308', lambda sid: 't333-equivale-gv', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t333-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_equivale334(seeds=30):
    """F309 (O7): ¿cuántos guardias mixtos vale la coordinación a 32? Copia de gen_equivale330 con role = mixed en los
    dos bandos (como gen_duelomixto243) y M = 32/36/40, sin las filas cuerpo a cuerpo. Un preset t334-equivale-mixto,
    n = 30, minutes 3, sin mods, seed 33600 pareada. Sin Java."""
    d = load()
    base, nr = 't169-gvg-espejo-8', ['off:lowRetreat', 'melee:sync']
    mix = {'role': 'mixed', 'redSpec': {'role': 'mixed'}}
    rows = tuple((f't334-x-c32-s{m}', base, dict({'tags': nr + ['off:group:red'], 'blue': 32, 'red': m}, **mix))
                 for m in (32, 36, 40))
    rows += tuple((f't334-x-s{m}-c32', base, dict({'tags': nr + ['off:group'], 'blue': m, 'red': 32}, **mix))
                  for m in (32, 36, 40))
    presets = _copies(d, rows, 't334-', 'F309', lambda sid: 't334-equivale-mixto', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t334-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_holdfirm335(seeds=30):
    """F310 (O7): MANTENER firme. Copias de t256-mantener_linea-b{16,100}-r4 y b100-r1 (la de 100 con 100
    vindicadores) x brazos base (sin etiquetas) · firme (hold:firm) · firme-nokite (hold:firm, hold:nokite).
    Un preset t335-mantener-firme, n = 30, sin mods, seed 33700 pareada."""
    d = load()
    scen = (('b16-r4', 't256-mantener_linea-b16-r4', {}), ('b100-r4', 't256-mantener_linea-b100-r4', {}),
            ('b100-r1', 't256-mantener_linea-b100-r4', {'red': 100}))
    arms = (('base', []), ('firme', ['hold:firm']), ('firme-nokite', ['hold:firm', 'hold:nokite']))
    rows = tuple((f't335-{sn}-{arm}', base, dict(ch, **({'tags': t} if t else {})))
                 for sn, base, ch in scen for arm, t in arms)
    presets = _copies(d, rows, 't335-', 'F310', lambda sid: 't335-mantener-firme', seeds)
    save(d); print(','.join(presets))

def gen_retcompacta336(seeds=30):
    """F311 (O3): RETIRARSE a 100 con la forma compacta. Copias de t197-ret-b{8,100}: hoy (tal cual) · compacta
    (+ retreat:compact, F54). Un preset t336-retirada-compacta, n = 30, sin mods, seed 33800 pareada. Sin Java."""
    d = load()
    arms = (('hoy', {}), ('compacta', {'tags': ['retreat:compact']}))
    rows = tuple((f't336-b{n}-{arm}', f't197-ret-b{n}', ch) for n in (8, 100) for arm, ch in arms)
    presets = _copies(d, rows, 't336-', 'F311', lambda sid: 't336-retirada-compacta', seeds)
    save(d); print(','.join(presets))

def gen_aldeacurva337(seeds=30):
    """F312 (O2): aldea dura, ¿cuántos guardias contra 32 Pax? Copias exactas de t180-aldea32-s4a4 cambiando solo
    blue.count y blue.role: s4a4 (control, 8) · s5a5 (10) · s6a6 (12). Un preset t337-aldea-curva, n = 30,
    mods=bestiario, seed 34000 pareada. Sin Java."""
    d = load()
    rows = tuple((f't337-aldea32-s{k}a{k}', 't180-aldea32-s4a4',
                  {'blue': 2 * k, 'role': f'mix:scutum={k},archer={k}'}) for k in (4, 5, 6))
    presets = _copies(d, rows, 't337-', 'F312', lambda sid: 't337-aldea-curva', seeds)
    save(d); print(','.join(presets))

def gen_cabvindi338(seeds=30):
    """F313 (O4): caballería mixta contra vindicadores. Copia de gen_cabdura326 (base t79-p48-cab-escudos, arena 160)
    cambiando solo el rojo: kind vindicator, 32 / 48, sin redHand:scguns:pax, threat:pillager -> threat:vindicator.
    pie = mix:shield=4,archer=4. Un preset t338-cab-vindi, n = 30, seed 34100 pareada, mods=bestiario. Sin Java."""
    d = load()
    arms = (('cab', {}), ('pie', {'role': 'mix:shield=4,archer=4'}))
    rows = tuple((f't338-v{n}-{arm}', 't79-p48-cab-escudos', dict({'red': n, 'redSpec': {'kind': 'vindicator'}}, **ch))
                 for n in (32, 48) for arm, ch in arms)
    presets = _copies(d, rows, 't338-', 'F313', lambda sid: 't338-cab-vindi', seeds)
    for sc in d['scenarios']:
        if sc['id'].startswith('t338-'):
            sc['tags'] = ['threat:vindicator' if t == 'threat:pillager' else t
                          for t in sc['tags'] if t != 'redHand:scguns:pax']
    save(d); print(','.join(presets))

def gen_holdfirm339(seeds=30):
    """F314 (O7): MANTENER firme, 2.º lote. Copia de gen_holdfirm335 con dos brazos base · firme (hold:firm) y la
    tercera fila b100-r2 (la de 100 con 200 vindicadores). Un preset t339-mantener-firme2, n = 30, sin mods,
    seed 34300 pareada. Sin Java."""
    d = load()
    scen = (('b16-r4', 't256-mantener_linea-b16-r4', {}), ('b100-r4', 't256-mantener_linea-b100-r4', {}),
            ('b100-r2', 't256-mantener_linea-b100-r4', {'red': 200}))
    arms = (('base', []), ('firme', ['hold:firm']))
    rows = tuple((f't339-{sn}-{arm}', base, dict(ch, **({'tags': t} if t else {})))
                 for sn, base, ch in scen for arm, t in arms)
    presets = _copies(d, rows, 't339-', 'F314', lambda sid: 't339-mantener-firme2', seeds)
    save(d); print(','.join(presets))

def gen_aldealejos340(seeds=30):
    """F315 (O2): aldea dura, brecha a 48 bloques. Copias de t180-aldea32-s4a4 con 8 (s4a4) y 12 (s6a6, como F312)
    x base · lejos (door:far, alcance de Breach 16 -> 48). Un preset t340-aldea-lejos, n = 30, mods=bestiario,
    seed 34200 pareada. Java solo sim (door:far)."""
    d = load()
    arms = (('base', {}), ('lejos', {'tags': ['door:far']}))
    rows = tuple((f't340-aldea32-s{k}a{k}-{arm}', 't180-aldea32-s4a4',
                  dict({'blue': 2 * k, 'role': f'mix:scutum={k},archer={k}'}, **ch))
                 for k in (4, 6) for arm, ch in arms)
    presets = _copies(d, rows, 't340-', 'F315', lambda sid: 't340-aldea-lejos', seeds)
    save(d); print(','.join(presets))

def gen_retsorda341(seeds=30):
    """F316 (O3): retirada compacta y sorda. Copias de t197-ret-b{8,100}: compacta (retreat:compact) · compacta-sorda
    (retreat:compact, retreat:deaf). Un preset t341-retirada-sorda, n = 30, sin mods, seed 34400 pareada. Sin Java."""
    d = load()
    arms = (('compacta', {'tags': ['retreat:compact']}), ('compacta-sorda', {'tags': ['retreat:compact', 'retreat:deaf']}))
    rows = tuple((f't341-b{n}-{arm}', f't197-ret-b{n}', ch) for n in (8, 100) for arm, ch in arms)
    presets = _copies(d, rows, 't341-', 'F316', lambda sid: 't341-retirada-sorda', seeds)
    save(d); print(','.join(presets))

def gen_cabkite342(seeds=30):
    """F317 (O4): caballería contra vindicadores, ¿kiteo o ir montado? Copias de t338-v{32,48}-cab (misma base y
    etiquetas que F313): cab (control) · nokite (rider:kite -> rider:off) · escpie (mix:shield=4,archer@m=4) ·
    pie (mix:shield=4,archer=4). Un preset t342-cab-kite, n = 30, seed 34500 pareada, mods=bestiario. Sin Java."""
    d = load()
    arms = (('cab', {}), ('nokite', {}), ('escpie', {'role': 'mix:shield=4,archer@m=4'}),
            ('pie', {'role': 'mix:shield=4,archer=4'}))
    rows = tuple((f't342-v{n}-{arm}', f't338-v{n}-cab', ch) for n in (32, 48) for arm, ch in arms)
    presets = _copies(d, rows, 't342-', 'F317', lambda sid: 't342-cab-kite', seeds)
    for sc in d['scenarios']:
        if sc['id'].startswith('t342-') and sc['id'].endswith('-nokite'):
            sc['tags'] = ['rider:off' if t == 'rider:kite' else t for t in sc['tags']]
            sc['note'] = sc['note'].replace('(control)', '(rider:kite -> rider:off)')
    save(d); print(','.join(presets))

def gen_aldealejos343(seeds=30):
    """F318 (O2): brecha lejana, 2.º lote. Copias tal cual de t340-aldea32-s4a4-{base,lejos} (8 contra 32 Pax) y de
    t110-aldea-juego-sincob (aldea de O2, 16 Pax, off:cover): juego-base (control) · juego-lejos (+ door:far). Un preset
    t343-aldea-lejos2, n = 30, mods=bestiario, seed 34600 pareada. Sin Java (door:far existe desde F315)."""
    d = load()
    rows = (('t343-aldea32-s4a4-base', 't340-aldea32-s4a4-base', {}),
            ('t343-aldea32-s4a4-lejos', 't340-aldea32-s4a4-lejos', {}),
            ('t343-juego-base', 't110-aldea-juego-sincob', {}),
            ('t343-juego-lejos', 't110-aldea-juego-sincob', {'tags': ['door:far']}))
    presets = _copies(d, rows, 't343-', 'F318', lambda sid: 't343-aldea-lejos2', seeds)
    save(d); print(','.join(presets))

def gen_cabreves344(seeds=30):
    """F319 (O4): caballería al revés. Copias de t338-v{32,48}-cab (vindicadores) y t79-p48-cab-escudos (48 Pax):
    cab (control) · pie (mix:shield=4,archer=4) · escmont (mix:shield@m=4,archer=4). Un preset t344-cab-reves,
    n = 30, seed 34700 pareada, mods=bestiario. Sin Java."""
    d = load()
    arms = (('cab', {}), ('pie', {'role': 'mix:shield=4,archer=4'}), ('escmont', {'role': 'mix:shield@m=4,archer=4'}))
    ctx = (('v32', 't338-v32-cab'), ('v48', 't338-v48-cab'), ('p48', 't79-p48-cab-escudos'))
    rows = tuple((f't344-{c}-{arm}', base, ch) for c, base in ctx for arm, ch in arms)
    presets = _copies(d, rows, 't344-', 'F319', lambda sid: 't344-cab-reves', seeds)
    save(d); print(','.join(presets))

def gen_escmont345(seeds=30):
    """F321 (O4): escudos montados + arcos a pie al techo de Pax y 2.º lote contra vindicadores. Copias tal cual de
    t329-p{112,144}-cab y t338-v48-cab cambiando solo role: cab (control) · escmont (mix:shield@m=4,archer=4) ·
    pie (mix:shield=4,archer=4, solo v48). Un preset t345-escmont-techo, n = 30, seed 35100 pareada, mods=bestiario.
    Sin Java."""
    d = load()
    esc, pie = {'role': 'mix:shield@m=4,archer=4'}, {'role': 'mix:shield=4,archer=4'}
    rows = (('t345-p112-cab', 't329-p112-cab', {}), ('t345-p112-escmont', 't329-p112-cab', esc),
            ('t345-p144-cab', 't329-p144-cab', {}), ('t345-p144-escmont', 't329-p144-cab', esc),
            ('t345-v48-pie', 't338-v48-cab', pie), ('t345-v48-escmont', 't338-v48-cab', esc))
    presets = _copies(d, rows, 't345-', 'F321', lambda sid: 't345-escmont-techo', seeds)
    save(d); print(','.join(presets))

def gen_holdfirm2_347(seeds=30):
    """F322 (O7): MANTENER firme, 2.º lote. Copias tal cual de t335-b{16,100}-r4-{base,firme} y b100-r2 = las de
    b100-r4 con 200 vindicadores. Sin hold:nokite. Un preset t347-mantener-firme2, n = 30, sin mods, seed 35200
    pareada. Sin Java."""
    d = load()
    scen = (('b16-r4', 't335-b16-r4', {}), ('b100-r4', 't335-b100-r4', {}), ('b100-r2', 't335-b100-r4', {'red': 200}))
    rows = tuple((f't347-{sn}-{arm}', f'{base}-{arm}', ch) for sn, base, ch in scen for arm in ('base', 'firme'))
    presets = _copies(d, rows, 't347-', 'F322', lambda sid: 't347-mantener-firme2', seeds)
    save(d); print(','.join(presets))

def gen_retcomp2_348(seeds=30):
    """F323 (O3): RETIRARSE compacta, 2.º lote + casa de O3. t348-retcomp2 (sin mods) = copias tal cual de las 4
    filas de t336; t348b-o3-compacta (mods=bestiario) = t97-casa tal cual y + retreat:compact. n = 30, seed 35300
    pareada en los dos presets. Sin Java."""
    d = load()
    rows = tuple((f't348-b{n}-{arm}', f't336-b{n}-{arm}', {}) for n in (8, 100) for arm in ('hoy', 'compacta'))
    presets = _copies(d, rows, 't348-', 'F323', lambda sid: 't348-retcomp2', seeds)
    rows = (('t348b-casa', 't97-casa', {}), ('t348b-casa-compacta', 't97-casa', {'tags': ['retreat:compact']}))
    presets.update(_copies(d, rows, 't348b-', 'F323', lambda sid: 't348b-o3-compacta', seeds))
    save(d); print(','.join(presets))

def gen_topehoy349(seeds=10):
    """F325 (O9): tope sin mods con los defectos de hoy. Copias exactas de t131-tope-350 a 350 / 400 / 450 por bando
    (mirror: el rojo copia al azul); 450 lleva maxSide:450 (el tope del sim es 400 por bando). Un preset
    t349-tope-hoy, n = 10, seed 35600 pareada, sin mods. Sin Java."""
    d = load()
    rows = (('t349-tope-350', 't131-tope-350', {}), ('t349-tope-400', 't131-tope-350', {'blue': 400}),
            ('t349-tope-450', 't131-tope-350', {'blue': 450, 'tags': ['maxSide:450']}))
    presets = _copies(d, rows, 't349-', 'F325', lambda sid: 't349-tope-hoy', seeds)
    save(d); print(','.join(presets))

def gen_culatazo350(seeds=30):
    """F326: culatazo propio de Rally (gun:butt, Java solo-sim). 8 pistoleros (rol gunner con gunItem:scguns:callwell:
    en CI simulation.gunItem está vacío y el rol caería a ballesta) contra 16 / 24 vindicadores a 24 bloques, llano,
    off:morale; base vs gun:butt. Un preset t350-culatazo, n = 30, seed 35700 pareada, mods=bestiario (trae
    Scorched Guns)."""
    d = load(); new = []; ids = []
    for n in (16, 24):
        for arm in ('base', 'butt'):
            sid = f't350-v{n}-{arm}'
            tags = ['torneo', 'threat:vindicator', 'off:morale', 'measuredist', 'gunItem:scguns:callwell']
            if arm == 'butt':
                tags.append('gun:butt')
            new.append({'id': sid, 'terrain': 'flat', 'distance': 24, 'position': 'front', 'minutes': 3, 'tags': tags,
                        'note': f'F326: 8 pistoleros (callwell) contra {n} vindicadores, {arm}',
                        'blue': {'kind': 'guard', 'count': 8, 'role': 'gunner', 'rank': 1},
                        'red': {'kind': 'vindicator', 'count': n, 'role': 'native', 'rank': 0, 'formation': 'LINE',
                                'fireMode': 'NORMAL', 'mounted': False}})
            ids.append(sid)
    presets = {'t350-culatazo': {'scenarios': ids, 'seeds': seeds, 'minutes': 3}}
    replace_round(d, 't350-', new, presets)
    save(d); print(','.join(presets))

def gen_pelealarga351(seeds=8):
    """F327 (O7): pelea pareja larga. Copias de t182-gv8-rally (mirror, off:morale, probe:hp, norally:red, rango 1)
    con rol mixed: 16 v 16 y 100 v 100, distancia 20 y 48, 4 min. Un preset t351-pelea-larga, n = 8, seed 35800
    pareada, sin mods. Sin Java."""
    d = load()
    rows = tuple((f't351-b{n}-d{dist}', 't182-gv8-rally', {'blue': n, 'red': n, 'role': 'mixed', 'distance': dist,
                                                           'minutes': 4})
                 for n in (16, 100) for dist in (20, 48))
    presets = _copies(d, rows, 't351-', 'F327', lambda sid: 't351-pelea-larga', seeds)
    save(d); print(','.join(presets))

def gen_culatazovida352(seeds=5):
    """F328: prueba de vida del culatazo (Java solo-sim: contadores butt:* por salida de tryButt). Copias tal cual de
    t350-v16-{base,butt} (16 vindicadores). Un preset t352-culatazo-vida, n = 5, seed 35700 pareada, mods=bestiario."""
    d = load()
    rows = tuple((f't352-v16-{arm}', f't350-v16-{arm}', {}) for arm in ('base', 'butt'))
    presets = _copies(d, rows, 't352-', 'F328', lambda sid: 't352-culatazo-vida', seeds)
    save(d); print(','.join(presets))

def gen_pelealarga2_353(seeds=8):
    """F329 (O7): pelea pareja larga, v2. Copias de t351-b{16,100}-d48 (mirror, off:morale, probe:hp, mixed, rango 1,
    4 min, distancia 48): rr16 / rr100 = espejo Rally contra Rally (se quitan norally:red y off:group:red);
    gv2-16 / gv2-100 = Rally contra el doble de GV nativo (norally:red se queda). Rojo <= 400: sin maxSide. Un preset
    t353-pelea-larga2, n = 8, seed 35900 pareada, sin mods. Sin Java."""
    d = load()
    rows = (('t353-rr16', 't351-b16-d48', {}), ('t353-rr100', 't351-b100-d48', {}),
            ('t353-gv2-16', 't351-b16-d48', {'red': 32}), ('t353-gv2-100', 't351-b100-d48', {'red': 200}))
    presets = _copies(d, rows, 't353-', 'F329', lambda sid: 't353-pelea-larga2', seeds)
    for sc in d['scenarios']:
        if sc['id'] in ('t353-rr16', 't353-rr100'):
            sc['tags'] = [t for t in sc['tags'] if t not in ('norally:red', 'off:group:red')]
            sc['note'] += ', rojo con Rally (sin norally:red)'
    save(d); print(','.join(presets))

def gen_monstcurva355(seeds=30):
    """F330 (O5): ¿cuántos escudos netherita+ bastan contra Monstrosity? Copias exactas de t251-monst8-sync (16 -> 8
    escudos, melee:sync, netherite+, off:morale) cambiando solo blue = 3/4/6/8. Un preset t355-monst-curva, n = 30,
    minutes 5 (como la base), mods=bestiario, seed 36000 pareada. Sin Java."""
    d = load()
    rows = tuple((f't355-monst-b{n}', 't251-monst8-sync', {'blue': n}) for n in (3, 4, 6, 8))
    presets = _copies(d, rows, 't355-', 'F330', lambda sid: 't355-monst-curva', seeds)
    for p in presets.values():
        p['minutes'] = 5
    save(d); print(','.join(presets))

def gen_equivalearcos356(seeds=30):
    """F331 (O7): ¿cuántos arqueros vale la coordinación a 32? Copia de gen_equivale327 (base t169-gvg-espejo-8 +
    off:lowRetreat + melee:sync) cambiando solo role = archer en los dos bandos (como gen_dueloarcos245); M =
    32/36/40. Réplica con semillas nuevas de las filas t330-a-* de F305. Un preset t356-equivale-arcos, n = 30,
    minutes 3, sin mods, seed 36100 pareada. Sin Java."""
    d = load()
    base, nr = 't169-gvg-espejo-8', ['off:lowRetreat', 'melee:sync']
    arc = {'role': 'archer', 'redSpec': {'role': 'archer'}}
    rows = tuple((f't356-c32-s{m}', base, dict({'tags': nr + ['off:group:red'], 'blue': 32, 'red': m}, **arc))
                 for m in (32, 36, 40))
    rows += tuple((f't356-s{m}-c32', base, dict({'tags': nr + ['off:group'], 'blue': m, 'red': 32}, **arc))
                  for m in (32, 36, 40))
    presets = _copies(d, rows, 't356-', 'F331', lambda sid: 't356-equivale-arcos', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t356-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_monstsuelo357(seeds=30):
    """F332 (O5): el suelo contra Monstrosity. Copias exactas de t355-monst-b3 (t251-monst8-sync con blue = 3)
    cambiando solo blue = 1/2/3 (b3 = control, debe repetir F330). Un preset t357-monst-suelo, n = 30, minutes 5,
    mods=bestiario, seed 36200 pareada. Sin Java."""
    d = load()
    rows = tuple((f't357-monst-b{n}', 't355-monst-b3', {'blue': n} if n != 3 else {}) for n in (1, 2, 3))
    presets = _copies(d, rows, 't357-', 'F332', lambda sid: 't357-monst-suelo', seeds)
    for p in presets.values():
        p['minutes'] = 5
    save(d); print(','.join(presets))

def gen_topelod358(seeds=10):
    """F334 (O9): ¿el freno de IA lod:ai:2:0 sube el tope sin mods? Copias de t131-tope-350 (como gen_topehoy349):
    450 control, 450 + lod:ai:2:0, 500 + lod:ai:2:0 (maxSide:N porque el tope del sim es 400 por bando). Un preset
    t358-tope-lod, n = 10, seed 36400 pareada, sin mods. Sin Java."""
    d = load()
    rows = (('t358-450-ctl', 't131-tope-350', {'blue': 450, 'tags': ['maxSide:450']}),
            ('t358-450-lod2', 't131-tope-350', {'blue': 450, 'tags': ['maxSide:450', 'lod:ai:2:0']}),
            ('t358-500-lod2', 't131-tope-350', {'blue': 500, 'tags': ['maxSide:500', 'lod:ai:2:0']}))
    presets = _copies(d, rows, 't358-', 'F334', lambda sid: 't358-tope-lod', seeds)
    save(d); print(','.join(presets))

def gen_llano359(seeds=30):
    """F335 (O7): mixto a 16. Copias exactas de t308-v12 / t308-v12-solo (gen_llano308) cambiando solo blue.count
    8 -> 16, role mix:shield=8,archer=8 y la etiqueta guardians:minecraft:vindicator:12 -> :24. Un preset
    t359-mixto16, n = 30, seed 36500 pareada, mods iceandfire,uranus,jupiter,alexscaves,citadel. Sin Java."""
    d = load()
    rows = tuple((f't359-b16-v24{solo}', f't308-v12{solo}', {'blue': 16, 'role': 'mix:shield=8,archer=8'})
                 for solo in ('', '-solo'))
    presets = _copies(d, rows, 't359-', 'F335', lambda sid: 't359-mixto16', seeds)
    for sc in d['scenarios']:
        if sc['id'].startswith('t359-'):
            sc['tags'] = ['guardians:minecraft:vindicator:24' if t == 'guardians:minecraft:vindicator:12' else t
                          for t in sc['tags']]
            sc['note'] += ', rojo = 24 vindicator'
    save(d); print(','.join(presets))

def gen_equivale360(seeds=30):
    """F336 (O7): fijar M* cuerpo a cuerpo a 32 sin interpolar. Copia exacta de gen_equivale327 (base
    t169-gvg-espejo-8 + off:lowRetreat + melee:sync, arena por defecto, minutes 3) cambiando solo M = 34/36/38. Un
    preset t360-equivale-cac, n = 30, sin mods, seed 36600 pareada. Sin Java."""
    d = load()
    base, nr = 't169-gvg-espejo-8', ['off:lowRetreat', 'melee:sync']
    rows = tuple((f't360-c32-s{m}', base, {'tags': nr + ['off:group:red'], 'blue': 32, 'red': m}) for m in (34, 36, 38))
    rows += tuple((f't360-s{m}-c32', base, {'tags': nr + ['off:group'], 'blue': m, 'red': 32}) for m in (34, 36, 38))
    presets = _copies(d, rows, 't360-', 'F336', lambda sid: 't360-equivale-cac', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t360-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_endercurva361(seeds=30):
    """F337 (O5): ¿cuántos escudos netherita+ bastan contra el Ender Guardian? Copias de t141-enderguardian-defecto
    cambiando solo blue.role = shield, blue.count = 2/3/4/6, minutes = 5 y añadiendo melee:sync (como t251-monst8-sync,
    base de F330). Un preset t361-ender-curva, n = 30, mods=bestiario, seed 36700 pareada. Sin Java."""
    d = load()
    rows = tuple((f't361-ender-b{n}', 't141-enderguardian-defecto',
                  {'role': 'shield', 'blue': n, 'minutes': 5, 'tags': ['melee:sync']}) for n in (2, 3, 4, 6))
    presets = _copies(d, rows, 't361-', 'F337', lambda sid: 't361-ender-curva', seeds)
    for p in presets.values():
        p['minutes'] = 5
    save(d); print(','.join(presets))

def gen_armapropia362(seeds=30):
    """F338: ¿corre el goal de Rally o el de Scorched Guns? Copias exactas de t350-v16-base (8 pistoleros callwell
    contra 16 vindicadores, llano, off:morale): base / own (gun:own, Java solo-sim: quita el GunAttackGoal crudo) /
    own-butt (gun:own + gun:butt). Un preset t362-arma-propia, n = 30, seed 36800 pareada, mods=bestiario."""
    d = load()
    rows = (('t362-base', 't350-v16-base', {}), ('t362-own', 't350-v16-base', {'tags': ['gun:own']}),
            ('t362-own-butt', 't350-v16-base', {'tags': ['gun:own', 'gun:butt']}))
    presets = _copies(d, rows, 't362-', 'F338', lambda sid: 't362-arma-propia', seeds)
    save(d); print(','.join(presets))

def gen_armapropia2_363(seeds=30):
    """F339: 2.º lote de gun:own + culatazo. Contexto V = copias exactas de las 3 filas de gen_armapropia362 (base
    t350-v16-base). Contexto P: no existe fila de 8 pistoleros contra 16 Pax, así que la base es t350-v16-base con el
    rojo = 16 pillager + redHand:scguns:pax (threat:pillager); mismas 3 variantes. Un preset t363-arma-propia2, n = 30,
    seed 37000 pareada, mods=bestiario. Sin Java."""
    d = load()
    pax = {'redSpec': {'kind': 'pillager'}}
    rows = ()
    for ctx, extra in (('v', {}), ('p', pax)):
        for arm, tags in (('base', []), ('own', ['gun:own']), ('own-butt', ['gun:own', 'gun:butt'])):
            ch = dict(extra)
            t = tags + (['redHand:scguns:pax'] if ctx == 'p' else [])
            if t:
                ch['tags'] = t
            rows += ((f't363-{ctx}-{arm}', 't350-v16-base', ch),)
    presets = _copies(d, rows, 't363-', 'F339', lambda sid: 't363-arma-propia2', seeds)
    for sc in d['scenarios']:
        if sc['id'].startswith('t363-p-'):
            sc['tags'] = ['threat:pillager' if t == 'threat:vindicator' else t for t in sc['tags']]
    save(d); print(','.join(presets))

def gen_topelod364(seeds=10):
    """F340 (O9): ¿el freno lod:ai:2:0 llega a 600 por bando sin mods, y sesga? Copias de t131-tope-350 como
    gen_topelod358: 550 + lod2, 600 + lod2, 600 control. Un preset t364-tope-lod, n = 10, seed 37100 pareada, sin
    mods. Sin Java."""
    d = load()
    rows = (('t364-550-lod2', 't131-tope-350', {'blue': 550, 'tags': ['maxSide:550', 'lod:ai:2:0']}),
            ('t364-600-lod2', 't131-tope-350', {'blue': 600, 'tags': ['maxSide:600', 'lod:ai:2:0']}),
            ('t364-600-ctl', 't131-tope-350', {'blue': 600, 'tags': ['maxSide:600']}))
    presets = _copies(d, rows, 't364-', 'F340', lambda sid: 't364-tope-lod', seeds)
    save(d); print(','.join(presets))

def gen_topefase385(seeds=20):
    """F363 (O9): ¿el sesgo del freno lod:ai:2:0 es la fase por bando? Copia de gen_topelod364 con tres filas a 600
    por bando: control, lod2 y lod2 con fase por guardia (:mix). Un preset t385-tope-fase, n = 20, seed 39500
    pareada, sin mods. Java solo sim (SimAiLod)."""
    d = load()
    rows = (('t385-600-ctl', 't131-tope-350', {'blue': 600, 'tags': ['maxSide:600']}),
            ('t385-600-lod2', 't131-tope-350', {'blue': 600, 'tags': ['maxSide:600', 'lod:ai:2:0']}),
            ('t385-600-mix', 't131-tope-350', {'blue': 600, 'tags': ['maxSide:600', 'lod:ai:2:0:mix']}))
    presets = _copies(d, rows, 't385-', 'F363', lambda sid: 't385-tope-fase', seeds)
    save(d); print(','.join(presets))

def gen_llano365(seeds=30):
    """F341 (O7): mixto 16 contra 18 y 20 vindicadores. Copias exactas de gen_llano359 (t308-v12 / -solo con blue 16,
    mix:shield=8,archer=8) con la etiqueta guardians:minecraft:vindicator:12 -> :18 / :20. Un preset t365-mixto16b,
    n = 30, seed 37200 pareada, mods iceandfire,uranus,jupiter,alexscaves,citadel. Sin Java."""
    d = load()
    rows = tuple((f't365-r{r}{solo}', f't308-v12{solo}', {'blue': 16, 'role': 'mix:shield=8,archer=8'})
                 for r in (18, 20) for solo in ('', '-solo'))
    presets = _copies(d, rows, 't365-', 'F341', lambda sid: 't365-mixto16b', seeds)
    for sc in d['scenarios']:
        if sc['id'].startswith('t365-'):
            r = sc['id'].split('-')[1][1:]
            sc['tags'] = [f'guardians:minecraft:vindicator:{r}' if t == 'guardians:minecraft:vindicator:12' else t
                          for t in sc['tags']]
            sc['note'] += f', rojo = {r} vindicator'
    save(d); print(','.join(presets))

def gen_endersuelo366(seeds=30):
    """F342 (O5): ¿basta 1 escudo netherita+ contra el Ender Guardian? Copias de las filas de gen_endercurva361
    (t141-enderguardian-defecto, role shield, minutes 5, melee:sync) con blue = 1 y 2 (control de F337). Un preset
    t366-ender-suelo, n = 30, mods=bestiario, seed 37300 pareada. Sin Java."""
    d = load()
    rows = tuple((f't366-b{n}', 't141-enderguardian-defecto',
                  {'role': 'shield', 'blue': n, 'minutes': 5, 'tags': ['melee:sync']}) for n in (1, 2))
    presets = _copies(d, rows, 't366-', 'F342', lambda sid: 't366-ender-suelo', seeds)
    for p in presets.values():
        p['minutes'] = 5
    save(d); print(','.join(presets))

def gen_mixto16c_367(seeds=30):
    """F343 (O7): 2.º lote de F341 fila 20. Copia exacta de las 2 filas 20 de gen_llano365 (t308-v12 / -solo con
    blue 16, mix:shield=8,archer=8, guardians:minecraft:vindicator:20). Un preset t367-mixto16c, n = 30, seed 37500
    pareada, mods iceandfire,uranus,jupiter,alexscaves,citadel. Sin Java."""
    d = load()
    rows = tuple((f't367-r20{solo}', f't308-v12{solo}', {'blue': 16, 'role': 'mix:shield=8,archer=8'})
                 for solo in ('', '-solo'))
    presets = _copies(d, rows, 't367-', 'F343', lambda sid: 't367-mixto16c', seeds)
    for sc in d['scenarios']:
        if sc['id'].startswith('t367-'):
            sc['tags'] = ['guardians:minecraft:vindicator:20' if t == 'guardians:minecraft:vindicator:12' else t
                          for t in sc['tags']]
            sc['note'] += ', rojo = 20 vindicator'
    save(d); print(','.join(presets))

def gen_buttraw_368(seeds=30):
    """F344: culatazo sin el goal propio (gun:buttRaw, Java solo-sim) junto al goal crudo de Scorched Guns. V = copias
    de t350-v16-base como gen_armapropia2_363 (base, own-butt de referencia, buttraw). P = t350-v16-base con rojo = 8
    pillager + redHand:scguns:pax (threat:pillager): base, buttraw. Un preset t368-culata-cruda, n = 30, seed 37600
    pareada, mods=bestiario."""
    d = load()
    pax = {'redSpec': {'kind': 'pillager'}, 'red': 8}
    rows = (('t368-v-base', 't350-v16-base', {}),
            ('t368-v-own-butt', 't350-v16-base', {'tags': ['gun:own', 'gun:butt']}),
            ('t368-v-buttraw', 't350-v16-base', {'tags': ['gun:buttRaw']}),
            ('t368-p-base', 't350-v16-base', dict(pax, tags=['redHand:scguns:pax'])),
            ('t368-p-buttraw', 't350-v16-base', dict(pax, tags=['gun:buttRaw', 'redHand:scguns:pax'])))
    presets = _copies(d, rows, 't368-', 'F344', lambda sid: 't368-culata-cruda', seeds)
    for sc in d['scenarios']:
        if sc['id'].startswith('t368-p-'):
            sc['tags'] = ['threat:pillager' if t == 'threat:vindicator' else t for t in sc['tags']]
    save(d); print(','.join(presets))

def gen_gundist369(seeds=30):
    """F345: ¿por qué gun:own hace menos daño? Medida (Java solo-sim gun:shots/shotsAimed/shotDist/firstShotT/hits/
    hitDmgX10). P8 = copias de t368-p-base (8 pillager + redHand:scguns:pax): base, own; preset t369-gun-p8, n = 30.
    P16 = copias de t363-p-base / t363-p-own (16 Pax); preset t369-gun-p16, n = 15. Seed 37800 pareada,
    mods=bestiario."""
    d = load()
    rows = (('t369-p-base', 't368-p-base', {}),
            ('t369-p-own', 't368-p-base', {'tags': ['gun:own']}),
            ('t369-p16-base', 't363-p-base', {}),
            ('t369-p16-own', 't363-p-own', {}))
    presets = _copies(d, rows, 't369-', 'F345', lambda sid: 't369-gun-p16' if '-p16-' in sid else 't369-gun-p8', seeds)
    presets['t369-gun-p16']['seeds'] = 15
    save(d); print(','.join(presets))

def gen_buttraw2_370(seeds=30):
    """F347: 2.º lote de gun:buttRaw. Copias exactas de t368-v-base, t368-v-buttraw, t368-p-base, t368-p-buttraw
    (sin la fila own-butt). Un preset t370-culata-cruda2, n = 30, seed 37900 pareada, mods=bestiario. Sin Java."""
    d = load()
    rows = tuple((f't370-{r}', f't368-{r}', {}) for r in ('v-base', 'v-buttraw', 'p-base', 'p-buttraw'))
    presets = _copies(d, rows, 't370-', 'F347', lambda sid: 't370-culata-cruda2', seeds)
    save(d); print(','.join(presets))

def gen_harbcurva371(seeds=30):
    """F348 (O5): ¿cuántos escudos netherita+ bastan contra el Harbinger? Como gen_endercurva361: copias de
    t141-enderguardian-defecto con red.kind = cataclysm:the_harbinger (id de t28-jefe-harbinger) y
    threat:cataclysm:the_harbinger en vez de la del Ender Guardian; blue.role = shield, blue.count = 2/3/4/6,
    minutes = 5, melee:sync. Un preset t371-harb-curva, n = 30, mods=bestiario, seed 38000 pareada. Sin Java."""
    d = load()
    harb = {'kind': 'cataclysm:the_harbinger'}
    rows = tuple((f't371-harb-b{n}', 't141-enderguardian-defecto',
                  {'role': 'shield', 'blue': n, 'minutes': 5, 'redSpec': harb, 'tags': ['melee:sync']})
                 for n in (2, 3, 4, 6))
    presets = _copies(d, rows, 't371-', 'F348', lambda sid: 't371-harb-curva', seeds)
    for p in presets.values():
        p['minutes'] = 5
    for sc in d['scenarios']:
        if sc['id'].startswith('t371-'):
            sc['tags'] = ['threat:cataclysm:the_harbinger' if t == 'threat:cataclysm:ender_guardian' else t
                          for t in sc['tags']]
    save(d); print(','.join(presets))

def gen_harbsuelo372(seeds=30):
    """F349 (O5): ¿basta 1 escudo netherita+ contra el Harbinger? Copia exacta de gen_harbcurva371 cambiando solo
    blue = 1 y 2 (la 2 se repite con semilla nueva para el par). Un preset t372-harb-suelo, n = 30, mods=bestiario,
    seed 38100 pareada. Sin Java."""
    d = load()
    harb = {'kind': 'cataclysm:the_harbinger'}
    rows = tuple((f't372-harb-b{n}', 't141-enderguardian-defecto',
                  {'role': 'shield', 'blue': n, 'minutes': 5, 'redSpec': harb, 'tags': ['melee:sync']})
                 for n in (1, 2))
    presets = _copies(d, rows, 't372-', 'F349', lambda sid: 't372-harb-suelo', seeds)
    for p in presets.values():
        p['minutes'] = 5
    for sc in d['scenarios']:
        if sc['id'].startswith('t372-'):
            sc['tags'] = ['threat:cataclysm:the_harbinger' if t == 'threat:cataclysm:ender_guardian' else t
                          for t in sc['tags']]
    save(d); print(','.join(presets))

def gen_equivalemix373(seeds=30):
    """F350 (O7): M* mixto a 32. Copia exacta de gen_equivale360 (base t169-gvg-espejo-8 + off:lowRetreat +
    melee:sync, minutes 3, M = 34/36/38) añadiendo solo role = mixed en los dos bandos (como gen_duelomixto243). Un
    preset t373-equivale-mix, n = 30, sin mods, seed 38200 pareada. Sin Java."""
    d = load()
    base, nr = 't169-gvg-espejo-8', ['off:lowRetreat', 'melee:sync']
    mix = {'role': 'mixed', 'redSpec': {'role': 'mixed'}}
    rows = tuple((f't373-c32-s{m}', base, dict({'tags': nr + ['off:group:red'], 'blue': 32, 'red': m}, **mix))
                 for m in (34, 36, 38))
    rows += tuple((f't373-s{m}-c32', base, dict({'tags': nr + ['off:group'], 'blue': m, 'red': 32}, **mix))
                  for m in (34, 36, 38))
    presets = _copies(d, rows, 't373-', 'F350', lambda sid: 't373-equivale-mix', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t373-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_luxcurva374(seeds=30):
    """F352 (O5): ¿cuántos escudos netherita+ bastan contra el Luxtructosaurus? Copia exacta de gen_harbcurva371
    cambiando solo redSpec = alexscaves:luxtructosaurus, la etiqueta threat:alexscaves:luxtructosaurus (en vez de la
    del Ender Guardian) y blue = 2/4/6/8. Un preset t374-lux-curva, n = 30, mods=bestiario, seed 38400 pareada. Sin
    Java."""
    d = load()
    lux = {'kind': 'alexscaves:luxtructosaurus'}
    rows = tuple((f't374-lux-b{n}', 't141-enderguardian-defecto',
                  {'role': 'shield', 'blue': n, 'minutes': 5, 'redSpec': lux, 'tags': ['melee:sync']})
                 for n in (2, 4, 6, 8))
    presets = _copies(d, rows, 't374-', 'F352', lambda sid: 't374-lux-curva', seeds)
    for p in presets.values():
        p['minutes'] = 5
    for sc in d['scenarios']:
        if sc['id'].startswith('t374-'):
            sc['tags'] = ['threat:alexscaves:luxtructosaurus' if t == 'threat:cataclysm:ender_guardian' else t
                          for t in sc['tags']]
    save(d); print(','.join(presets))

def gen_equivale64_375(seeds=30):
    """F353 (O7): M* cuerpo a cuerpo a 64. Copia exacta de gen_equivale360 (base t169-gvg-espejo-8 + off:lowRetreat +
    melee:sync, arena por defecto, minutes 3, sentidos c-s y s-c) cambiando solo el bando completo a 64 y
    M = 68/72/76. Un preset t375-equivale-c64, n = 30, sin mods, seed 38500 pareada. Sin Java."""
    d = load()
    base, nr = 't169-gvg-espejo-8', ['off:lowRetreat', 'melee:sync']
    rows = tuple((f't375-c64-s{m}', base, {'tags': nr + ['off:group:red'], 'blue': 64, 'red': m}) for m in (68, 72, 76))
    rows += tuple((f't375-s{m}-c64', base, {'tags': nr + ['off:group'], 'blue': m, 'red': 64}) for m in (68, 72, 76))
    presets = _copies(d, rows, 't375-', 'F353', lambda sid: 't375-equivale-c64', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t375-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_equivalemix64_376(seeds=30):
    """F354 (O7): M* mixto a 64. Copia exacta de gen_equivalemix373 (base t169-gvg-espejo-8 + off:lowRetreat +
    melee:sync, role = mixed en los dos bandos, minutes 3, sentidos c-s y s-c) cambiando solo el bando completo a 64 y
    M = 66/68/70. Un preset t376-equivale-mix64, n = 30, sin mods, seed 38600 pareada. Sin Java."""
    d = load()
    base, nr = 't169-gvg-espejo-8', ['off:lowRetreat', 'melee:sync']
    mix = {'role': 'mixed', 'redSpec': {'role': 'mixed'}}
    rows = tuple((f't376-c64-s{m}', base, dict({'tags': nr + ['off:group:red'], 'blue': 64, 'red': m}, **mix))
                 for m in (66, 68, 70))
    rows += tuple((f't376-s{m}-c64', base, dict({'tags': nr + ['off:group'], 'blue': m, 'red': 64}, **mix))
                  for m in (66, 68, 70))
    presets = _copies(d, rows, 't376-', 'F354', lambda sid: 't376-equivale-mix64', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t376-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_topectl377(seeds=20):
    """F355 (O9): tope sin freno entre 450 y 600. Copia exacta de la fila t364-600-ctl de gen_topelod364 (base
    t131-tope-350, sin lod:ai) cambiando solo blue y maxSide a 500 y 550. Un preset t377-tope-ctl, n = 20, sin mods,
    seed 38700 pareada. Sin Java."""
    d = load()
    rows = tuple((f't377-{n}-ctl', 't131-tope-350', {'blue': n, 'tags': [f'maxSide:{n}']}) for n in (500, 550))
    presets = _copies(d, rows, 't377-', 'F355', lambda sid: 't377-tope-ctl', seeds)
    save(d); print(','.join(presets))

def gen_remnantcurva378(seeds=30):
    """F356 (O5): ¿cuántos escudos netherita+ bastan contra el Ancient Remnant? Copia de gen_luxcurva374 cambiando
    solo redSpec = cataclysm:ancient_remnant y la etiqueta threat:cataclysm:ancient_remnant; blue = 2/4/6/8. Un preset
    t378-remnant-curva, n = 30, mods=bestiario, seed 38800 pareada. Sin Java."""
    d = load()
    rem = {'kind': 'cataclysm:ancient_remnant'}
    rows = tuple((f't378-rem-b{n}', 't141-enderguardian-defecto',
                  {'role': 'shield', 'blue': n, 'minutes': 5, 'redSpec': rem, 'tags': ['melee:sync']})
                 for n in (2, 4, 6, 8))
    presets = _copies(d, rows, 't378-', 'F356', lambda sid: 't378-remnant-curva', seeds)
    for p in presets.values():
        p['minutes'] = 5
    for sc in d['scenarios']:
        if sc['id'].startswith('t378-'):
            sc['tags'] = ['threat:cataclysm:ancient_remnant' if t == 'threat:cataclysm:ender_guardian' else t
                          for t in sc['tags']]
    save(d); print(','.join(presets))

def gen_equivalearcos64_379(seeds=30):
    """F357 (O7): M* con arcos a 64. Copia exacta de gen_equivalearcos356 (base t169-gvg-espejo-8 + off:lowRetreat +
    melee:sync, role = archer en los dos bandos, minutes 3, sentidos c-s y s-c) cambiando solo el bando completo a 64
    y M = 68/72/76 (las filas de F353). Un preset t379-equivale-arcos64, n = 30, sin mods, seed 38900 pareada. Sin
    Java."""
    d = load()
    base, nr = 't169-gvg-espejo-8', ['off:lowRetreat', 'melee:sync']
    arc = {'role': 'archer', 'redSpec': {'role': 'archer'}}
    rows = tuple((f't379-c64-s{m}', base, dict({'tags': nr + ['off:group:red'], 'blue': 64, 'red': m}, **arc))
                 for m in (68, 72, 76))
    rows += tuple((f't379-s{m}-c64', base, dict({'tags': nr + ['off:group'], 'blue': m, 'red': 64}, **arc))
                  for m in (68, 72, 76))
    presets = _copies(d, rows, 't379-', 'F357', lambda sid: 't379-equivale-arcos64', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t379-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_luxarcos380(seeds=30):
    """F358 (O5): ¿ráfaga con arcos contra el Luxtructosaurus? Copia exacta de gen_luxcurva374 cambiando solo
    role = archer (en vez de shield) y blue = 4/8/12/16. Un preset t380-lux-arcos, n = 30, mods=bestiario, seed 39000
    pareada. Sin Java."""
    d = load()
    lux = {'kind': 'alexscaves:luxtructosaurus'}
    rows = tuple((f't380-lux-a{n}', 't141-enderguardian-defecto',
                  {'role': 'archer', 'blue': n, 'minutes': 5, 'redSpec': lux, 'tags': ['melee:sync']})
                 for n in (4, 8, 12, 16))
    presets = _copies(d, rows, 't380-', 'F358', lambda sid: 't380-lux-arcos', seeds)
    for p in presets.values():
        p['minutes'] = 5
    for sc in d['scenarios']:
        if sc['id'].startswith('t380-'):
            sc['tags'] = ['threat:alexscaves:luxtructosaurus' if t == 'threat:cataclysm:ender_guardian' else t
                          for t in sc['tags']]
    save(d); print(','.join(presets))

def gen_equivale16_381(seeds=30):
    """F359 (O7): M* cuerpo a cuerpo a 16. Copia exacta de gen_equivale360 / gen_equivale64_375 (base
    t169-gvg-espejo-8 + off:lowRetreat + melee:sync, minutes 3, sentidos c-s y s-c) cambiando solo el bando completo
    a 16 y M = 17/18/19/20. Un preset t381-equivale-c16, n = 30, sin mods, seed 39100 pareada. Sin Java."""
    d = load()
    base, nr = 't169-gvg-espejo-8', ['off:lowRetreat', 'melee:sync']
    rows = tuple((f't381-c16-s{m}', base, {'tags': nr + ['off:group:red'], 'blue': 16, 'red': m}) for m in (17, 18, 19, 20))
    rows += tuple((f't381-s{m}-c16', base, {'tags': nr + ['off:group'], 'blue': m, 'red': 16}) for m in (17, 18, 19, 20))
    presets = _copies(d, rows, 't381-', 'F359', lambda sid: 't381-equivale-c16', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t381-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_buttrawp16_382(seeds=30):
    """F360: ¿gun:buttRaw estorba contra 16 Pax pistoleros? Copias exactas de t370-p-base y t370-p-buttraw cambiando
    solo el rojo a 16 (pillager + redHand:scguns:pax). Un preset t382-culata-p16, n = 30, seed 39200 pareada,
    mods=bestiario. Sin Java."""
    d = load()
    rows = (('t382-p16-base', 't370-p-base', {'red': 16}), ('t382-p16-buttraw', 't370-p-buttraw', {'red': 16}))
    presets = _copies(d, rows, 't382-', 'F360', lambda sid: 't382-culata-p16', seeds)
    save(d); print(','.join(presets))

def gen_remnantsync383(seeds=30):
    """F361 (O5): ¿meleeSync causa los cortes stuck junto al Ancient Remnant? Copia exacta de gen_remnantcurva378
    con blue = 4/8 y, por cada N, dos filas: -sync (tag melee:sync, como F356) y -off (tag off:meleeSync en lugar de
    melee:sync). Un preset t383-remnant-sync, n = 30, minutes 5, mods=bestiario, seed 39300 pareada. Sin Java."""
    d = load()
    rem = {'kind': 'cataclysm:ancient_remnant'}
    rows = tuple((f't383-rem-b{n}-{arm}', 't141-enderguardian-defecto',
                  {'role': 'shield', 'blue': n, 'minutes': 5, 'redSpec': rem, 'tags': [tag]})
                 for n in (4, 8) for arm, tag in (('sync', 'melee:sync'), ('off', 'off:meleeSync')))
    presets = _copies(d, rows, 't383-', 'F361', lambda sid: 't383-remnant-sync', seeds)
    for p in presets.values():
        p['minutes'] = 5
    for sc in d['scenarios']:
        if sc['id'].startswith('t383-'):
            sc['tags'] = ['threat:cataclysm:ancient_remnant' if t == 'threat:cataclysm:ender_guardian' else t
                          for t in sc['tags']]
    save(d); print(','.join(presets))

def gen_equivalearcos16_384(seeds=30):
    """F362 (O7): M* con arcos a 16. Copia exacta de gen_equivale16_381 (F359) añadiendo solo role = archer en los
    dos bandos (como gen_equivalearcos356); M = 17/18/19/20. Un preset t384-equivale-arcos16, n = 30, minutes 3, sin
    mods, seed 39400 pareada. Sin Java."""
    d = load()
    base, nr = 't169-gvg-espejo-8', ['off:lowRetreat', 'melee:sync']
    arc = {'role': 'archer', 'redSpec': {'role': 'archer'}}
    rows = tuple((f't384-c16-s{m}', base, dict({'tags': nr + ['off:group:red'], 'blue': 16, 'red': m}, **arc))
                 for m in (17, 18, 19, 20))
    rows += tuple((f't384-s{m}-c16', base, dict({'tags': nr + ['off:group'], 'blue': m, 'red': 16}, **arc))
                  for m in (17, 18, 19, 20))
    presets = _copies(d, rows, 't384-', 'F362', lambda sid: 't384-equivale-arcos16', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t384-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_equivale16b_386(seeds=30):
    """F364 (O7): espejo a 16. Copia exacta de gen_equivale16_381 (cuerpo a cuerpo) y gen_equivalearcos16_384
    (arcos) cambiando solo M = 14/15/16. Un preset t386-equivale16b (12 filas), n = 30, minutes 3, sin mods, seed
    39600 pareada. Sin Java."""
    d = load()
    base, nr = 't169-gvg-espejo-8', ['off:lowRetreat', 'melee:sync']
    arc = {'role': 'archer', 'redSpec': {'role': 'archer'}}
    ms = (14, 15, 16)
    rows = tuple((f't386-c16-s{m}', base, {'tags': nr + ['off:group:red'], 'blue': 16, 'red': m}) for m in ms)
    rows += tuple((f't386-s{m}-c16', base, {'tags': nr + ['off:group'], 'blue': m, 'red': 16}) for m in ms)
    rows += tuple((f't386-a-c16-s{m}', base, dict({'tags': nr + ['off:group:red'], 'blue': 16, 'red': m}, **arc))
                  for m in ms)
    rows += tuple((f't386-a-s{m}-c16', base, dict({'tags': nr + ['off:group'], 'blue': m, 'red': 16}, **arc))
                  for m in ms)
    presets = _copies(d, rows, 't386-', 'F364', lambda sid: 't386-equivale16b', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t386-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_culatazomid_387(seeds=30):
    """F365: gun:buttRaw contra un rojo intermedio de Pax. Copia exacta de gen_buttrawp16_382 cambiando solo el rojo
    a 11 y 13. Un preset t387-culata-pmid, n = 30, seed 39700 pareada, mods=bestiario. Sin Java."""
    d = load()
    rows = tuple((f't387-p{n}-{arm}', f't370-p-{arm}', {'red': n}) for n in (11, 13) for arm in ('base', 'buttraw'))
    presets = _copies(d, rows, 't387-', 'F365', lambda sid: 't387-culata-pmid', seeds)
    save(d); print(','.join(presets))

def gen_luxsync388(seeds=30):
    """F366 (O5): ¿fire:sync saca daño útil al Luxtructosaurus? Copia exacta de gen_luxarcos380 con solo blue = 16 y
    tres brazos de etiqueta: def (fuego por defecto), sync (+ fire:sync), off (+ fire:off). Un preset t388-lux-sync,
    n = 30, minutes 5, mods=bestiario, seed 39800 pareada. Sin Java."""
    d = load()
    lux = {'kind': 'alexscaves:luxtructosaurus'}
    rows = tuple((f't388-lux-a16-{arm}', 't141-enderguardian-defecto',
                  {'role': 'archer', 'blue': 16, 'minutes': 5, 'redSpec': lux, 'tags': ['melee:sync'] + extra})
                 for arm, extra in (('def', []), ('sync', ['fire:sync']), ('off', ['fire:off'])))
    presets = _copies(d, rows, 't388-', 'F366', lambda sid: 't388-lux-sync', seeds)
    for p in presets.values():
        p['minutes'] = 5
    for sc in d['scenarios']:
        if sc['id'].startswith('t388-'):
            sc['tags'] = ['threat:alexscaves:luxtructosaurus' if t == 'threat:cataclysm:ender_guardian' else t
                          for t in sc['tags']]
    save(d); print(','.join(presets))

def gen_equivale8_389(seeds=30):
    """F367 (O7): espejo a 8. Copia exacta de gen_equivale16b_386 cambiando solo el completo a 8 y M = 7/8. Un preset
    t389-equivale8 (8 filas), n = 30, minutes 3, sin mods, seed 39900 pareada. Sin Java."""
    d = load()
    base, nr = 't169-gvg-espejo-8', ['off:lowRetreat', 'melee:sync']
    arc = {'role': 'archer', 'redSpec': {'role': 'archer'}}
    ms = (7, 8)
    rows = tuple((f't389-c8-s{m}', base, {'tags': nr + ['off:group:red'], 'blue': 8, 'red': m}) for m in ms)
    rows += tuple((f't389-s{m}-c8', base, {'tags': nr + ['off:group'], 'blue': m, 'red': 8}) for m in ms)
    rows += tuple((f't389-a-c8-s{m}', base, dict({'tags': nr + ['off:group:red'], 'blue': 8, 'red': m}, **arc))
                  for m in ms)
    rows += tuple((f't389-a-s{m}-c8', base, dict({'tags': nr + ['off:group'], 'blue': m, 'red': 8}, **arc))
                  for m in ms)
    presets = _copies(d, rows, 't389-', 'F367', lambda sid: 't389-equivale8', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t389-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_equivalegv8_391(seeds=30):
    """F369 (O7): ¿cuántos guardias GV sin Rally empatan con 8 de Rally? Copia de gen_equivale333 (mismas bases y
    etiquetas) con Rally 8 fijo y GV M = 8/10/12, Rally en azul (t217-cac-sync) y en rojo (t169-gvg-espejo-8 +
    off:lowRetreat + melee:sync + norally + norally:fight). Un preset t391-equivale-gv8, n = 30, minutes 3, sin mods,
    seed 40100 pareada. Sin Java."""
    d = load()
    nf = ['norally', 'norally:fight']
    rows = []
    for m in (8, 10, 12):
        rows += [(f't391-r8-gv{m}', 't217-cac-sync', {'blue': 8, 'red': m}),
                 (f't391-gv{m}-r8', 't169-gvg-espejo-8',
                  {'tags': ['off:lowRetreat', 'melee:sync'] + nf, 'blue': m, 'red': 8})]
    presets = _copies(d, tuple(rows), 't391-', 'F369', lambda sid: 't391-equivale-gv8', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t391-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_equivalegv8b_392(seeds=30):
    """F370 (O7): Rally 8 contra GV sin Rally M = 8/10/12, mixto y arcos. Copia exacta de gen_equivalegv8_391 (F369)
    con un dict de rol en los dos bandos (como gen_equivale334): mixto (t392-x-*) y arcos (t392-a-*). Un preset
    t392-equivale-gv8b, n = 30, minutes 3, sin mods, seed 40200 pareada. Sin Java."""
    d = load()
    nf = ['norally', 'norally:fight']
    fams = (('x', {'role': 'mixed', 'redSpec': {'role': 'mixed'}}),
            ('a', {'role': 'archer', 'redSpec': {'role': 'archer'}}))
    rows = []
    for f, rl in fams:
        for m in (8, 10, 12):
            rows += [(f't392-{f}-r8-gv{m}', 't217-cac-sync', dict({'blue': 8, 'red': m}, **rl)),
                     (f't392-{f}-gv{m}-r8', 't169-gvg-espejo-8',
                      dict({'tags': ['off:lowRetreat', 'melee:sync'] + nf, 'blue': m, 'red': 8}, **rl))]
    presets = _copies(d, tuple(rows), 't392-', 'F370', lambda sid: 't392-equivale-gv8b', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t392-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_equivalegv8c_393(seeds=30):
    """F371 (O7): copia exacta de gen_equivalegv8b_392 (F370) con la etiqueta bow:gv en todas las filas (Rally dispara
    la flecha de GV: velocidad 1,6, sin crítico; en el bando GV no hace nada). Filas t393-x-* (mixto) y t393-a-*
    (arcos), M = 8/10/12, preset t393-equivale-gv8c, n = 30, minutes 3, sin mods, seed 40200 (pareada con t392)."""
    d = load()
    nf = ['norally', 'norally:fight']
    fams = (('x', {'role': 'mixed', 'redSpec': {'role': 'mixed'}}),
            ('a', {'role': 'archer', 'redSpec': {'role': 'archer'}}))
    rows = []
    for f, rl in fams:
        for m in (8, 10, 12):
            rows += [(f't393-{f}-r8-gv{m}', 't217-cac-sync', dict({'tags': ['bow:gv'], 'blue': 8, 'red': m}, **rl)),
                     (f't393-{f}-gv{m}-r8', 't169-gvg-espejo-8',
                      dict({'tags': ['off:lowRetreat', 'melee:sync'] + nf + ['bow:gv'], 'blue': m, 'red': 8}, **rl))]
    presets = _copies(d, tuple(rows), 't393-', 'F371', lambda sid: 't393-equivale-gv8c', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t393-'):
            sc['minutes'] = 3
    # prueba de vida del ejecutor (F371): una fila de arcos por lado, 2 semillas; el analista la ignora
    d['presets']['t393-prueba'] = {'scenarios': ['t393-a-r8-gv8', 't393-a-gv8-r8'], 'seeds': 2, 'minutes': 3}
    save(d); print(','.join(presets))

def gen_equivalegv32_394(seeds=30):
    """F372 (O7): copia de gen_equivalegv8c_393 (F371): bow:gv en todas las filas, rol en los dos bandos, Rally azul
    (t217-cac-sync) y Rally rojo (t169-gvg-espejo-8 + off:lowRetreat + melee:sync + norally + norally:fight). Bloque
    a 32: Rally 32 contra GV M = 32/40/48 (t394-x-*, t394-a-*); cierre a 8: Rally 8 contra GV M = 14/16 (t394-x8-*,
    t394-a8-*). Un preset t394-equivale-gv32, 20 filas, n = 30, minutes 3, sin mods, seed 40200. Sin Java."""
    d = load()
    nf = ['norally', 'norally:fight']
    fams = (('x', {'role': 'mixed', 'redSpec': {'role': 'mixed'}}),
            ('a', {'role': 'archer', 'redSpec': {'role': 'archer'}}))
    rows = []
    for r, suf, ms in ((32, '', (32, 40, 48)), (8, '8', (14, 16))):
        for f, rl in fams:
            for m in ms:
                rows += [(f't394-{f}{suf}-r{r}-gv{m}', 't217-cac-sync',
                          dict({'tags': ['bow:gv'], 'blue': r, 'red': m}, **rl)),
                         (f't394-{f}{suf}-gv{m}-r{r}', 't169-gvg-espejo-8',
                          dict({'tags': ['off:lowRetreat', 'melee:sync'] + nf + ['bow:gv'], 'blue': m, 'red': r},
                               **rl))]
    presets = _copies(d, tuple(rows), 't394-', 'F372', lambda sid: 't394-equivale-gv32', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t394-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_topectl395(seeds=20):
    """F373 (O9): tope sin freno, 400/450/500 en el mismo lote. Copia exacta de gen_topectl377 (base t131-tope-350,
    blue y maxSide:N, sin lod:ai) con N = 400/450/500. Un preset t395-tope-ctl, n = 20, sin mods, seed 38700 (la fila
    500 se parea con t377). Sin Java."""
    d = load()
    rows = tuple((f't395-{n}-ctl', 't131-tope-350', {'blue': n, 'tags': [f'maxSide:{n}']}) for n in (400, 450, 500))
    presets = _copies(d, rows, 't395-', 'F373', lambda sid: 't395-tope-ctl', seeds)
    save(d); print(','.join(presets))

def gen_equivalegv32b_396(seeds=30):
    """F374 (O7): copia de gen_equivalegv32_394 (F372) con gv:noFriendlyCheck (GV FriendlyFire apagado: su arquero ya
    no suelta la cuerda por tener un guard, aliado o enemigo, en la linea de tiro) en todas las filas. Solo arcos (a) y
    mixto (x): a 32 Rally 32 contra GV M = 32/40/48 (t396-{x,a}-*), a 8 Rally 8 contra GV M = 12/14/16 (t396-{x,a}8-*),
    las dos orientaciones -> 24 filas. Preset t396-equivale-gvff, n = 30, minutes 3, sin mods, seed 40200 (pareado con
    t393 y t394). Prueba de vida t396-prueba: 2 filas de arcos a 32 (M = 32), 2 semillas; el analista la ignora."""
    d = load()
    nf = ['norally', 'norally:fight']
    ff = ['bow:gv', 'gv:noFriendlyCheck']
    fams = (('x', {'role': 'mixed', 'redSpec': {'role': 'mixed'}}),
            ('a', {'role': 'archer', 'redSpec': {'role': 'archer'}}))
    rows = []
    for r, suf, ms in ((32, '', (32, 40, 48)), (8, '8', (12, 14, 16))):
        for f, rl in fams:
            for m in ms:
                rows += [(f't396-{f}{suf}-r{r}-gv{m}', 't217-cac-sync',
                          dict({'tags': list(ff), 'blue': r, 'red': m}, **rl)),
                         (f't396-{f}{suf}-gv{m}-r{r}', 't169-gvg-espejo-8',
                          dict({'tags': ['off:lowRetreat', 'melee:sync'] + nf + ff, 'blue': m, 'red': r}, **rl))]
    presets = _copies(d, tuple(rows), 't396-', 'F374', lambda sid: 't396-equivale-gvff', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t396-'):
            sc['minutes'] = 3
    d['presets']['t396-prueba'] = {'scenarios': ['t396-a-r32-gv32', 't396-a-gv32-r32'], 'seeds': 2, 'minutes': 3}
    save(d); print(','.join(presets))

def gen_equivalegv32c_397(seeds=30):
    """F375 (O7): copia exacta de gen_equivalegv32b_396 (F374): bow:gv + gv:noFriendlyCheck en todas las filas, mismas
    bases (Rally azul t217-cac-sync; Rally rojo t169-gvg-espejo-8 + off:lowRetreat + melee:sync + norally +
    norally:fight), sin el bloque a 8 ni el mixto: solo arcos, Rally 32 contra GV M = 56/64/72, las dos orientaciones
    -> 6 filas t397-a-*. Preset t397-equivale-gvff-arcos, n = 30, minutes 3, sin mods, seed 40200 (pareado con t396 y
    t394). Sin Java."""
    d = load()
    nf = ['norally', 'norally:fight']
    ff = ['bow:gv', 'gv:noFriendlyCheck']
    rl = {'role': 'archer', 'redSpec': {'role': 'archer'}}
    rows = []
    for m in (56, 64, 72):
        rows += [(f't397-a-r32-gv{m}', 't217-cac-sync', dict({'tags': list(ff), 'blue': 32, 'red': m}, **rl)),
                 (f't397-a-gv{m}-r32', 't169-gvg-espejo-8',
                  dict({'tags': ['off:lowRetreat', 'melee:sync'] + nf + ff, 'blue': m, 'red': 32}, **rl))]
    presets = _copies(d, tuple(rows), 't397-', 'F375', lambda sid: 't397-equivale-gvff-arcos', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t397-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_cabseca398(seeds=30):
    """F377 (O4): el arquero montado sin flechas, con o sin espada de repuesto. Copias exactas de t79-cab-escudos
    (4 escudos + 4 arcos montados contra 32 Pax, arena 160): lleno (control) · seco (+ ammo:2 = 8 disparos por arquero)
    · espada (+ ammo:2, sidearm:sword = espada de hierro en la ranura 3 de la mochila). Preset t398-cab-seca, n = 30,
    mods=bestiario, seed 40400. Java solo sim (SimRunner: sidearm:sword, act:swordMountedSec / act:swordFootSec)."""
    d = load()
    rows = (('t398-p32-lleno', 't79-cab-escudos', {}),
            ('t398-p32-seco', 't79-cab-escudos', {'tags': ['ammo:2']}),
            ('t398-p32-espada', 't79-cab-escudos', {'tags': ['ammo:2', 'sidearm:sword']}))
    presets = _copies(d, rows, 't398-', 'F377', lambda sid: 't398-cab-seca', seeds)
    save(d); print(','.join(presets))

def gen_pieseca399(seeds=30):
    """F378 (O1, O2): arqueros a pie sin flechas, con o sin espada de repuesto (sigue a F377, que fue a caballo).
    Copias exactas de t88-pax48 (abierto: 8 arcos contra 48 Pax, arena 160) y t110-aldea-juego-sincob (aldea: 4 escudos
    + 4 arcos contra 16 Pax): lleno (control) · seco (+ ammo:2) · espada (+ ammo:2, sidearm:sword). Preset t399-pie-seca,
    n = 30, mods=bestiario, seed 40500. Sin Java (etiqueta sidearm:sword de F377)."""
    d = load()
    rows = []
    for ctx, base in (('o1', 't88-pax48'), ('o2', 't110-aldea-juego-sincob')):
        rows += [(f't399-{ctx}-lleno', base, {}),
                 (f't399-{ctx}-seco', base, {'tags': ['ammo:2']}),
                 (f't399-{ctx}-espada', base, {'tags': ['ammo:2', 'sidearm:sword']})]
    presets = _copies(d, tuple(rows), 't399-', 'F378', lambda sid: 't399-pie-seca', seeds)
    save(d); print(','.join(presets))

def gen_quick400(seeds=30):
    """F379 (O7, O1): ¿la dilución del mixto es el medio ciclo perdido al cambiar de blanco? Copias exactas + la
    misma fila con fire:quickRetarget (tras un noShot iframeRetarget el arquero espera 2 ticks, no 10). Preset
    t400-quick (sin mods, 20 filas): mixto 64 (t376-c64-s66/s66-c64/c64-s70/s70-c64), mixto 32 (t373-c32-s36/s36-c32),
    arcos 64 (t379-c64-s76/s76-c64) y mixto 16 contra 16 (t373-c32-s36 / t373-s36-c32 con 16 por bando). Preset
    t400-quick-o1 (mods=bestiario): t88-pax48 base y con la etiqueta. n = 30, seed 40600 pareada. Java solo-sim."""
    d = load()
    q = ['fire:quickRetarget']
    fams = (('m64-c64-s66', 't376-c64-s66', {}), ('m64-s66-c64', 't376-s66-c64', {}),
            ('m64-c64-s70', 't376-c64-s70', {}), ('m64-s70-c64', 't376-s70-c64', {}),
            ('m32-c32-s36', 't373-c32-s36', {}), ('m32-s36-c32', 't373-s36-c32', {}),
            ('a64-c64-s76', 't379-c64-s76', {}), ('a64-s76-c64', 't379-s76-c64', {}),
            ('m16-c16-s16', 't373-c32-s36', {'blue': 16, 'red': 16}),
            ('m16-s16-c16', 't373-s36-c32', {'blue': 16, 'red': 16}),
            ('o1-pax48', 't88-pax48', {}))
    rows = []
    for name, base, ch in fams:
        rows += [(f't400-{name}', base, dict(ch)), (f't400-{name}-q', base, dict(ch, tags=q))]
    presets = _copies(d, tuple(rows), 't400-', 'F379',
                      lambda sid: 't400-quick-o1' if sid.startswith('t400-o1-') else 't400-quick', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_parejas401(seeds=30):
    """F380 (O7): parejas cuerpo a cuerpo (melee:pair). Copias exactas + la misma fila con melee:pair. Preset
    t401-parejas (sin mods, 22 filas): a 8 t389-c8-s8 / t389-s8-c8 y las mismas con el individual en 9; a 16
    t386-c16-s16 / t386-s16-c16 y las mismas con el individual en 17 y 18; contra mobs t308-v12. n = 30, seed 40700
    pareada. Java solo-sim."""
    d = load()
    fams = [('c8-s8', 't389-c8-s8', {}), ('s8-c8', 't389-s8-c8', {}),
            ('c8-s9', 't389-c8-s8', {'red': 9}), ('s9-c8', 't389-s8-c8', {'blue': 9})]
    fams += [('c16-s16', 't386-c16-s16', {}), ('s16-c16', 't386-s16-c16', {})]
    for m in (17, 18):
        fams += [(f'c16-s{m}', 't386-c16-s16', {'red': m}), (f's{m}-c16', 't386-s16-c16', {'blue': m})]
    fams += [('v12', 't308-v12', {})]
    rows = []
    for name, base, ch in fams:
        rows += [(f't401-{name}', base, dict(ch)), (f't401-{name}-p', base, dict(ch, tags=['melee:pair']))]
    presets = _copies(d, tuple(rows), 't401-', 'F380', lambda sid: 't401-parejas', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_quick402(seeds=30):
    """F381 (O7): 2.º lote de fire:quickRetarget (F379), seed 41200 pareada. Preset t402-quick (sin mods, 16 filas):
    réplica de gen_quick400 sin m16 ni o1, base y -q. Preset t402-escalera (6 filas, solo con la etiqueta): copias de
    t376-c64-s70 / t376-s70-c64 con el individual en 74, 78 y 82. Presets t402-reg-* : por cada preset de
    tools/regresion.py copias t402-q-<id> con solo fire:quickRetarget añadida, semillas regresion.SEEDS, minutes 12
    (`python3 tools/regresion.py check t402-reg- t402-q-`). Sin Java."""
    d = load()
    q = ['fire:quickRetarget']
    fams = (('m64-c64-s66', 't376-c64-s66'), ('m64-s66-c64', 't376-s66-c64'),
            ('m64-c64-s70', 't376-c64-s70'), ('m64-s70-c64', 't376-s70-c64'),
            ('m32-c32-s36', 't373-c32-s36'), ('m32-s36-c32', 't373-s36-c32'),
            ('a64-c64-s76', 't379-c64-s76'), ('a64-s76-c64', 't379-s76-c64'))
    rows, pre = [], {}
    for name, base in fams:
        for sid, ch in ((f't402-{name}', {}), (f't402-{name}-q', {'tags': q})):
            rows.append((sid, base, ch)); pre[sid] = 't402-quick'
    for m in (74, 78, 82):
        for sid, base, ch in ((f't402-m64-c64-s{m}-q', 't376-c64-s70', {'red': m, 'tags': q}),
                              (f't402-m64-s{m}-c64-q', 't376-s70-c64', {'blue': m, 'tags': q})):
            rows.append((sid, base, ch)); pre[sid] = 't402-escalera'
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    import regresion
    for name, group in regresion.SUITE.items():
        for sid, _ in group:
            rows.append((f't402-q-{sid}', sid, {'tags': q})); pre[f't402-q-{sid}'] = 't402-' + name
    presets = _copies(d, tuple(rows), 't402-', 'F381', lambda sid: pre[sid], seeds)
    for k in ('t402-quick', 't402-escalera'):
        presets[k]['minutes'] = 3
    for name in regresion.SUITE:
        presets['t402-' + name].update(seeds=regresion.SEEDS, minutes=12)
    save(d); print(','.join(presets))

def gen_qrdefecto403(seeds=30):
    """F382 (O7): fire:quickRetarget pasa a valor por defecto (clave [combat] quickRetarget). Preset t403-qr-defecto
    (sin mods, 6 filas): t376-c64-s66 / t376-s66-c64 con tres brazos: defecto (sin etiqueta), -q (fire:quickRetarget),
    -off (off:quickRetarget). Preset t403-escalera (6 filas, sin etiqueta = defecto): t376-c64-s70 / t376-s70-c64 con el
    individual en 76, 78 y 82. n = 30, minutes 3, seed 41800 pareada. Regresion: preset regresion tal cual."""
    d = load()
    rows, pre = [], {}
    for name, base in (('m64-c64-s66', 't376-c64-s66'), ('m64-s66-c64', 't376-s66-c64')):
        for suf, ch in (('', {}), ('-q', {'tags': ['fire:quickRetarget']}), ('-off', {'tags': ['off:quickRetarget']})):
            rows.append((f't403-{name}{suf}', base, ch)); pre[f't403-{name}{suf}'] = 't403-qr-defecto'
    for m in (76, 78, 82):
        for sid, base, ch in ((f't403-m64-c64-s{m}', 't376-c64-s70', {'red': m}),
                              (f't403-m64-s{m}-c64', 't376-s70-c64', {'blue': m})):
            rows.append((sid, base, ch)); pre[sid] = 't403-escalera'
    presets = _copies(d, tuple(rows), 't403-', 'F382', lambda sid: pre[sid], seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_qr404(seeds=30):
    """F383 (O2) + F384 (O4): quickRetarget por defecto en la aldea de 32 Pax y en el techo de caballería. Copias
    exactas (brazo defecto, sin etiqueta) y las mismas con off:quickRetarget (brazo -off). Preset t404-qr-aldea:
    t324-e4a4 / t324-s4a4. Preset t404-qr-cab: t329-p112-cab / t329-p144-cab. n = 30, minutes 3, seed 42200
    pareada, mods=bestiario. Sin Java."""
    d = load()
    rows, pre = [], {}
    for name, base, preset in (('e4a4', 't324-e4a4', 't404-qr-aldea'), ('s4a4', 't324-s4a4', 't404-qr-aldea'),
                               ('p112-cab', 't329-p112-cab', 't404-qr-cab'),
                               ('p144-cab', 't329-p144-cab', 't404-qr-cab')):
        for suf, ch in (('', {}), ('-off', {'tags': ['off:quickRetarget']})):
            rows.append((f't404-{name}{suf}', base, ch)); pre[f't404-{name}{suf}'] = preset
    presets = _copies(d, tuple(rows), 't404-', 'F383/F384', lambda sid: pre[sid], seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_topeqr405(seeds=20):
    """F385 (O9): ¿cuesta tick quickRetarget por defecto en el tope de 400? t405-400-def = copia exacta de t395-400-ctl
    (base t131-tope-350, blue 400, maxSide:400, sin lod:ai) y t405-400-off = la misma con off:quickRetarget. Preset
    t405-tope-qr, n = 20, sin mods, seed 42600 pareada. Sin Java."""
    d = load()
    t = ['maxSide:400']
    rows = (('t405-400-def', 't131-tope-350', {'blue': 400, 'tags': t}),
            ('t405-400-off', 't131-tope-350', {'blue': 400, 'tags': t + ['off:quickRetarget']}))
    presets = _copies(d, rows, 't405-', 'F385', lambda sid: 't405-tope-qr', seeds)
    save(d); print(','.join(presets))

def gen_qr406(seeds=30):
    """F386 (O7): 2.a semilla del mixto a 32 y a 16 con quickRetarget por defecto. Copias exactas de las familias
    m32-c32-s36, m32-s36-c32, m16-c16-s16, m16-s16-c16 de gen_quick400 en dos brazos: t406-<fam> (sin etiqueta =
    defecto) y t406-<fam>-off (off:quickRetarget). Preset t406-qr-mixto, n = 30, minutes 3, sin mods, seed 42900
    pareada. Sin Java."""
    d = load()
    fams = (('m32-c32-s36', 't373-c32-s36', {}), ('m32-s36-c32', 't373-s36-c32', {}),
            ('m16-c16-s16', 't373-c32-s36', {'blue': 16, 'red': 16}),
            ('m16-s16-c16', 't373-s36-c32', {'blue': 16, 'red': 16}))
    rows = []
    for name, base, ch in fams:
        rows += [(f't406-{name}', base, dict(ch)), (f't406-{name}-off', base, dict(ch, tags=['off:quickRetarget']))]
    presets = _copies(d, tuple(rows), 't406-', 'F386', lambda sid: 't406-qr-mixto', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_qrescalera407(seeds=30):
    """F387 (O7): escalera M* del mixto a 32 con quickRetarget por defecto. Copias exactas de las familias m32-c32-s36 /
    m32-s36-c32 de gen_qr406 (bases t373-c32-s36 / t373-s36-c32, sin etiqueta = defecto) con el bando individual a
    M = 40/44/48 -> t407-c32-s{M} y t407-s{M}-c32. Preset t407-qr-escalera32, n = 30, minutes 3, sin mods, seed 42900
    pareada con t406. Sin Java."""
    d = load()
    rows = []
    for m in (40, 44, 48):
        rows += [(f't407-c32-s{m}', 't373-c32-s36', {'red': m}), (f't407-s{m}-c32', 't373-s36-c32', {'blue': m})]
    presets = _copies(d, tuple(rows), 't407-', 'F387', lambda sid: 't407-qr-escalera32', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_qrgv408(seeds=30):
    """F388 (O7): Rally contra GV sin sesgos, mixto a 32 con quickRetarget por defecto. Copia exacta de las filas mixto
    a 32 de gen_equivalegv32b_396 (familia x: Rally azul t217-cac-sync; Rally rojo t169-gvg-espejo-8 + off:lowRetreat +
    melee:sync + norally + norally:fight; bow:gv + gv:noFriendlyCheck; role y redSpec.role = mixed) con M = 48 en dos
    brazos (defecto t408-r32-gv48 / t408-gv48-r32 y apagado ...-off con off:quickRetarget) y M = 56/64 solo defecto.
    8 filas, preset t408-qr-gv32, n = 30, minutes 3, sin mods, seed 40200 (pareada con t396/t394). Sin Java."""
    d = load()
    nf = ['norally', 'norally:fight']
    ff = ['bow:gv', 'gv:noFriendlyCheck']
    rl = {'role': 'mixed', 'redSpec': {'role': 'mixed'}}
    rows = []
    for m, arms in ((48, ('', '-off')), (56, ('',)), (64, ('',))):
        for a in arms:
            q = ['off:quickRetarget'] if a else []
            rows += [(f't408-r32-gv{m}{a}', 't217-cac-sync', dict({'tags': ff + q, 'blue': 32, 'red': m}, **rl)),
                     (f't408-gv{m}-r32{a}', 't169-gvg-espejo-8',
                      dict({'tags': ['off:lowRetreat', 'melee:sync'] + nf + ff + q, 'blue': m, 'red': 32}, **rl))]
    presets = _copies(d, tuple(rows), 't408-', 'F388', lambda sid: 't408-qr-gv32', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t408-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_qrescalera409(seeds=30):
    """F389 (O7): escalera M* del mixto a 16 con quickRetarget por defecto. Copias exactas de las familias m16-c16-s16 /
    m16-s16-c16 de gen_qr406 (bases t373-c32-s36 / t373-s36-c32, blue/red 16, sin etiqueta = defecto) con el bando
    individual a M = 18/20/22 -> t409-c16-s{M} (blue 16, red M) y t409-s{M}-c16 (blue M, red 16). Preset
    t409-qr-escalera16, n = 30, minutes 3, sin mods, seed 42900 pareada con t406. Sin Java."""
    d = load()
    rows = []
    for m in (18, 20, 22):
        rows += [(f't409-c16-s{m}', 't373-c32-s36', {'blue': 16, 'red': m}),
                 (f't409-s{m}-c16', 't373-s36-c32', {'blue': m, 'red': 16})]
    presets = _copies(d, tuple(rows), 't409-', 'F389', lambda sid: 't409-qr-escalera16', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_qrgv410(seeds=30):
    """F390 (O7): Rally contra GV, mixto a 8 con quickRetarget por defecto. Copia exacta de las filas mixto a 8 de
    gen_equivalegv32_394 (familia x8: Rally azul t217-cac-sync con bow:gv; Rally rojo t169-gvg-espejo-8 +
    off:lowRetreat + melee:sync + norally + norally:fight + bow:gv; role y redSpec.role = mixed; sin
    gv:noFriendlyCheck) con M = 12 en dos brazos (defecto t410-r8-gv12 / t410-gv12-r8 y apagado ...-off con
    off:quickRetarget) y M = 14/16 solo defecto. 8 filas, preset t410-qr-gv8, n = 30, minutes 3, sin mods, seed 40200
    (pareada con t393 y t394-x8). Sin Java."""
    d = load()
    nf = ['norally', 'norally:fight']
    rl = {'role': 'mixed', 'redSpec': {'role': 'mixed'}}
    rows = []
    for m, arms in ((12, ('', '-off')), (14, ('',)), (16, ('',))):
        for a in arms:
            q = ['off:quickRetarget'] if a else []
            rows += [(f't410-r8-gv{m}{a}', 't217-cac-sync', dict({'tags': ['bow:gv'] + q, 'blue': 8, 'red': m}, **rl)),
                     (f't410-gv{m}-r8{a}', 't169-gvg-espejo-8',
                      dict({'tags': ['off:lowRetreat', 'melee:sync'] + nf + ['bow:gv'] + q, 'blue': m, 'red': 8},
                           **rl))]
    presets = _copies(d, tuple(rows), 't410-', 'F390', lambda sid: 't410-qr-gv8', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t410-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_qrarcos411(seeds=30):
    """F391 (O7): arcos a 16 y a 32 con quickRetarget por defecto. Copia exacta de las filas de gen_equivalearcos356
    (base t169-gvg-espejo-8 + off:lowRetreat + melee:sync, role/redSpec.role = archer; c-s con off:group:red, s-c con
    off:group) cambiando solo tamanos y el brazo apagado (+ off:quickRetarget, sufijo -off): a 32 con M = 36/40
    (t411-a32-c32-s{M} / t411-a32-s{M}-c32) y a 16 en espejo (t411-a16-c16-s16 / t411-a16-s16-c16), dos brazos cada
    una. 12 filas, preset t411-qr-arcos, n = 30, minutes 3, sin mods, seed 42900 pareada. Sin Java."""
    d = load()
    base, nr = 't169-gvg-espejo-8', ['off:lowRetreat', 'melee:sync']
    arc = {'role': 'archer', 'redSpec': {'role': 'archer'}}
    rows = []
    for c, m in ((32, 36), (32, 40), (16, 16)):
        for a in ('', '-off'):
            q = ['off:quickRetarget'] if a else []
            rows += [(f't411-a{c}-c{c}-s{m}{a}', base,
                      dict({'tags': nr + ['off:group:red'] + q, 'blue': c, 'red': m}, **arc)),
                     (f't411-a{c}-s{m}-c{c}{a}', base,
                      dict({'tags': nr + ['off:group'] + q, 'blue': m, 'red': c}, **arc))]
    presets = _copies(d, tuple(rows), 't411-', 'F391', lambda sid: 't411-qr-arcos', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t411-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_qrgv412(seeds=30):
    """F392 (O7): Rally contra GV sin sesgos, mixto a 16 con quickRetarget por defecto. Copia exacta de las filas de
    gen_qrgv408 (familia x: Rally azul t217-cac-sync; Rally rojo t169-gvg-espejo-8 + off:lowRetreat + melee:sync +
    norally + norally:fight; bow:gv + gv:noFriendlyCheck; role y redSpec.role = mixed) con Rally = 16 y GV = M =
    16/20/24/28, solo defecto (t412-r16-gv{M} / t412-gv{M}-r16). 8 filas, preset t412-qr-gv16, n = 30, minutes 3,
    sin mods, seed 40200 pareada. Sin Java."""
    d = load()
    nf = ['norally', 'norally:fight']
    ff = ['bow:gv', 'gv:noFriendlyCheck']
    rl = {'role': 'mixed', 'redSpec': {'role': 'mixed'}}
    rows = []
    for m in (16, 20, 24, 28):
        rows += [(f't412-r16-gv{m}', 't217-cac-sync', dict({'tags': list(ff), 'blue': 16, 'red': m}, **rl)),
                 (f't412-gv{m}-r16', 't169-gvg-espejo-8',
                  dict({'tags': ['off:lowRetreat', 'melee:sync'] + nf + ff, 'blue': m, 'red': 16}, **rl))]
    presets = _copies(d, tuple(rows), 't412-', 'F392', lambda sid: 't412-qr-gv16', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t412-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_qrarcos413(seeds=30):
    """F393 (O7): arcos a 32 con quickRetarget por defecto, M = 44/48. Copia exacta de las filas a 32 del brazo defecto
    de gen_qrarcos411 (base t169-gvg-espejo-8 + off:lowRetreat + melee:sync, role/redSpec.role = archer; c-s con
    off:group:red, s-c con off:group; sin off:quickRetarget) -> t413-a32-c32-s{M} / t413-a32-s{M}-c32. 4 filas,
    preset t413-qr-arcos32, n = 30, minutes 3, sin mods, seed 42900 pareada con t411. Sin Java."""
    d = load()
    base, nr = 't169-gvg-espejo-8', ['off:lowRetreat', 'melee:sync']
    arc = {'role': 'archer', 'redSpec': {'role': 'archer'}}
    rows = []
    for m in (44, 48):
        rows += [(f't413-a32-c32-s{m}', base, dict({'tags': nr + ['off:group:red'], 'blue': 32, 'red': m}, **arc)),
                 (f't413-a32-s{m}-c32', base, dict({'tags': nr + ['off:group'], 'blue': m, 'red': 32}, **arc))]
    presets = _copies(d, tuple(rows), 't413-', 'F393', lambda sid: 't413-qr-arcos32', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t413-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_qrgv414(seeds=30):
    """F394 (O7): Rally contra GV sin sesgos, arcos a 16 con los defectos de hoy. Copia exacta de las filas de arcos de
    gen_equivalegv32c_397 (Rally azul t217-cac-sync; Rally rojo t169-gvg-espejo-8 + off:lowRetreat + melee:sync +
    norally + norally:fight; bow:gv + gv:noFriendlyCheck en todas; role y redSpec.role = archer) con Rally = 16 y
    GV = M = 24/28/32/36/40, solo defecto (t414-a-r16-gv{M} / t414-a-gv{M}-r16). 10 filas, preset t414-qr-gvarcos16,
    n = 30, minutes 3, sin mods, seed 40200 pareada. Sin Java."""
    d = load()
    nf = ['norally', 'norally:fight']
    ff = ['bow:gv', 'gv:noFriendlyCheck']
    rl = {'role': 'archer', 'redSpec': {'role': 'archer'}}
    rows = []
    for m in (24, 28, 32, 36, 40):
        rows += [(f't414-a-r16-gv{m}', 't217-cac-sync', dict({'tags': list(ff), 'blue': 16, 'red': m}, **rl)),
                 (f't414-a-gv{m}-r16', 't169-gvg-espejo-8',
                  dict({'tags': ['off:lowRetreat', 'melee:sync'] + nf + ff, 'blue': m, 'red': 16}, **rl))]
    presets = _copies(d, tuple(rows), 't414-', 'F394', lambda sid: 't414-qr-gvarcos16', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t414-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_qrgv415(seeds=30):
    """F395 (O7): Rally contra GV sin sesgos, arcos a 32 con los defectos de hoy. Copia exacta de
    gen_equivalegv32c_397 (F375: Rally azul t217-cac-sync; Rally rojo t169-gvg-espejo-8 + off:lowRetreat + melee:sync +
    norally + norally:fight; bow:gv + gv:noFriendlyCheck en todas; role y redSpec.role = archer) con Rally = 32 y
    GV = M = 72/88/104, solo defecto (t415-a-r32-gv{M} / t415-a-gv{M}-r32). 6 filas, preset t415-qr-gvarcos32,
    n = 30, minutes 3, sin mods, seed 40200 pareada con t397. Sin Java."""
    d = load()
    nf = ['norally', 'norally:fight']
    ff = ['bow:gv', 'gv:noFriendlyCheck']
    rl = {'role': 'archer', 'redSpec': {'role': 'archer'}}
    rows = []
    for m in (72, 88, 104):
        rows += [(f't415-a-r32-gv{m}', 't217-cac-sync', dict({'tags': list(ff), 'blue': 32, 'red': m}, **rl)),
                 (f't415-a-gv{m}-r32', 't169-gvg-espejo-8',
                  dict({'tags': ['off:lowRetreat', 'melee:sync'] + nf + ff, 'blue': m, 'red': 32}, **rl))]
    presets = _copies(d, tuple(rows), 't415-', 'F395', lambda sid: 't415-qr-gvarcos32', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t415-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_qrarcos416(seeds=30):
    """F396 (O7): arcos a 64, Rally completo contra solo individual, escalera con los defectos de hoy. Copias exactas
    de t379-c64-s76 / t379-s76-c64 (bases de la familia a64 de gen_quick402) sin etiqueta (= defecto, quickRetarget
    incluido) con el individual en M = 76/80/84/88 (red en c-s, blue en s-c) -> t416-a64-c64-s{M} / t416-a64-s{M}-c64.
    8 filas, preset t416-qr-arcos64, n = 30, minutes 3, sin mods, seed 41200 pareada con t402. Sin Java."""
    d = load()
    rows = []
    for m in (76, 80, 84, 88):
        rows += [(f't416-a64-c64-s{m}', 't379-c64-s76', {'red': m}),
                 (f't416-a64-s{m}-c64', 't379-s76-c64', {'blue': m})]
    presets = _copies(d, tuple(rows), 't416-', 'F396', lambda sid: 't416-qr-arcos64', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_tope417(seeds=20):
    """F397 (O9): tope sin freno con los defectos de hoy. Copias exactas de t405-400-def / t405-400-off (base
    t131-tope-350, maxSide:N, sin lod:ai): t417-350-def (blue 350, maxSide:350), t417-400-def (blue 400, maxSide:400),
    t417-400-off (+ off:quickRetarget). Preset t417-tope-hoy, n = 20, sin mods, seed 38700 pareada con t395. Sin Java."""
    d = load()
    rows = (('t417-350-def', 't131-tope-350', {'blue': 350, 'tags': ['maxSide:350']}),
            ('t417-400-def', 't131-tope-350', {'blue': 400, 'tags': ['maxSide:400']}),
            ('t417-400-off', 't131-tope-350', {'blue': 400, 'tags': ['maxSide:400', 'off:quickRetarget']}))
    presets = _copies(d, rows, 't417-', 'F397', lambda sid: 't417-tope-hoy', seeds)
    save(d); print(','.join(presets))

def gen_qrgv418(seeds=30):
    """F398 (O7): Rally contra GV sin sesgos, arcos a 32, escalera alta. Copia exacta de gen_qrgv415 con GV = M =
    120/136/152 (t418-a-r32-gv{M} / t418-a-gv{M}-r32). 6 filas, preset t418-qr-gvarcos32b, n = 30, minutes 3, sin mods,
    seed 40200 pareada con t415/t397. Sin Java."""
    d = load()
    nf = ['norally', 'norally:fight']
    ff = ['bow:gv', 'gv:noFriendlyCheck']
    rl = {'role': 'archer', 'redSpec': {'role': 'archer'}}
    rows = []
    for m in (120, 136, 152):
        rows += [(f't418-a-r32-gv{m}', 't217-cac-sync', dict({'tags': list(ff), 'blue': 32, 'red': m}, **rl)),
                 (f't418-a-gv{m}-r32', 't169-gvg-espejo-8',
                  dict({'tags': ['off:lowRetreat', 'melee:sync'] + nf + ff, 'blue': m, 'red': 32}, **rl))]
    presets = _copies(d, tuple(rows), 't418-', 'F398', lambda sid: 't418-qr-gvarcos32b', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t418-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_qrmixto419(seeds=30):
    """F399 (O7): mixto a 8, Rally completo contra solo individual, escalera M = 8/9/10. Como gen_qrescalera409:
    copias de t373-c32-s36 (blue 8, red M) -> t419-c8-s{M} y de t373-s36-c32 (blue M, red 8) -> t419-s{M}-c8, sin
    etiqueta (= defecto, quickRetarget incluido). 6 filas, preset t419-qr-mixto8, n = 30, minutes 3, sin mods, seed
    42900 pareada con t406/t409. Sin Java."""
    d = load()
    rows = []
    for m in (8, 9, 10):
        rows += [(f't419-c8-s{m}', 't373-c32-s36', {'blue': 8, 'red': m}),
                 (f't419-s{m}-c8', 't373-s36-c32', {'blue': m, 'red': 8})]
    presets = _copies(d, tuple(rows), 't419-', 'F399', lambda sid: 't419-qr-mixto8', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_qrmixto420(seeds=30):
    """F400 (O7): mixto a 8, 2.a semilla de F399. Copia exacta de gen_qrmixto419 con M = 8 y 9 solamente ->
    t420-c8-s{M} / t420-s{M}-c8, 4 filas, preset t420-qr-mixto8b, n = 30, minutes 3, sin mods, seed 44000. Sin Java."""
    d = load()
    rows = []
    for m in (8, 9):
        rows += [(f't420-c8-s{m}', 't373-c32-s36', {'blue': 8, 'red': m}),
                 (f't420-s{m}-c8', 't373-s36-c32', {'blue': m, 'red': 8})]
    presets = _copies(d, tuple(rows), 't420-', 'F400', lambda sid: 't420-qr-mixto8b', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_dung421(seeds=30):
    """F401 (O7): copia de gen_dung328 cambiando solo guardians:minecraft:vindicator:16 -> :24 (cabaña ac-v24 y
    llano nada-v24, con y sin capa de grupo). Un preset t421-dung-v24, n = 30, seed 44200 pareada, mods
    iceandfire,uranus,jupiter,alexscaves,citadel. Sin Java."""
    _dung_grupo(421, 'dung', 't421-dung-v24',
                (('ac-v24', ['placeTpl:alexscaves:underground_cabin_3', 'guardians:minecraft:vindicator:24']),
                 ('nada-v24', ['struct', 'guardians:minecraft:vindicator:24'])), seeds, 'F401')

def gen_dungkl453(seeds=30):
    """F433 (O7): el arquero no retrocede de un enemigo que no ve. Filas de gen_dung421 SIN -solo (capa de grupo
    puesta): ac-v24 / nada-v24 (control) y ac-v24-kl / nada-v24-kl (+ kite:los, Java F433). Un preset t453-dung-kl,
    n = 30, 3 min, seed 52100 pareada, mods iceandfire,uranus,jupiter,alexscaves,citadel."""
    d = load()
    base = (('ac-v24', ['placeTpl:alexscaves:underground_cabin_3', 'guardians:minecraft:vindicator:24']),
            ('nada-v24', ['struct', 'guardians:minecraft:vindicator:24']))
    arms = []
    for arm, extra in base:
        arms += [(arm, extra), (arm + '-kl', extra + ['kite:los'])]
    new, presets = [], {}
    for arm, extra in arms:
        sid = f't453-dung-{arm}'
        new.append({'id': sid, 'terrain': 'flat', 'distance': 20, 'position': 'front',
                    'tags': ['off:morale', 'nostuck'] + extra,
                    'blue': {'kind': 'guard', 'count': 8, 'role': 'mix:shield=4,archer=4', 'rank': 1},
                    'red': {'kind': 'guard', 'count': 0}, 'minutes': 3,
                    'note': 'F433: mazmorra/llano con/sin kite:los (' + ', '.join(extra) + ')'})
        presets.setdefault('t453-dung-kl', {'scenarios': [], 'seeds': seeds, 'minutes': 3})['scenarios'].append(sid)
    replace_round(d, 't453-', new, presets); save(d)
    print(','.join(presets))

def gen_dungrango454(seeds=30):
    """F434 (O7): mazmorras con una medida que se mueve: cabaña alexscaves con 10 / 12 / 14 vindicadores, todas con
    kite:los (F433), con y sin capa de grupo (-solo = + off:group). Un preset t454-dung-rango, n = 30, 3 min,
    seed 52300 pareada, mods iceandfire,uranus,jupiter,alexscaves,citadel. Sin Java."""
    _dung_grupo(454, 'dung', 't454-dung-rango',
                tuple((f'ac-v{n}', ['placeTpl:alexscaves:underground_cabin_3', f'guardians:minecraft:vindicator:{n}',
                                    'kite:los']) for n in (10, 12, 14)), seeds, 'F434')

def gen_ordespejo455(seeds=30):
    """F435 (O7): órdenes en plena pelea pareja. Copias de t353-rr100 (espejo Rally contra Rally, 100 v 100,
    distancia 48, 4 min) con las etiquetas de F235: instruction:<I>, instructionAt:10, ordResp, nostuck, refuge:24
    para AVANZAR / MANTENER_LINEA / RETIRARSE / FLANQUEAR, y nada = solo ordResp + nostuck (control). Un preset
    t455-ord-espejo, n = 30, sin mods, seed 52500 pareada. Sin Java."""
    d = load()
    rows = tuple((f't455-rr100-{ins.lower()}', 't353-rr100',
                  {'tags': [f'instruction:{ins}', 'instructionAt:10', 'ordResp', 'nostuck', 'refuge:24']})
                 for ins in ('AVANZAR', 'MANTENER_LINEA', 'RETIRARSE', 'FLANQUEAR'))
    rows += (('t455-rr100-nada', 't353-rr100', {'tags': ['ordResp', 'nostuck']}),)
    presets = _copies(d, rows, 't455-', 'F435', lambda sid: 't455-ord-espejo', seeds)
    save(d); print(','.join(presets))

def gen_ordespejo457(seeds=30):
    """F457 (O7): ¿quitar las esperas de F265 en el espejo 100 v 100? Copia de gen_ordespejo455 con dos brazos por
    instrucción: t457-rr100-<i>-base (etiquetas de F435 tal cual) y t457-rr100-<i>-rapido (+ ord:now, ord:nodelay,
    ord:keep), para AVANZAR / MANTENER_LINEA / RETIRARSE / FLANQUEAR. Sin fila nada. Preset t457-ord-rapido, n = 30,
    4 min, sin mods, seed 56300 pareada. Sin Java."""
    d = load()
    rows = ()
    for ins in ('AVANZAR', 'MANTENER_LINEA', 'RETIRARSE', 'FLANQUEAR'):
        tags = [f'instruction:{ins}', 'instructionAt:10', 'ordResp', 'nostuck', 'refuge:24']
        rows += ((f't457-rr100-{ins.lower()}-base', 't353-rr100', {'tags': tags}),
                 (f't457-rr100-{ins.lower()}-rapido', 't353-rr100', {'tags': tags + ['ord:now', 'ord:nodelay', 'ord:keep']}))
    presets = _copies(d, rows, 't457-', 'F457', lambda sid: 't457-ord-rapido', seeds)
    save(d); print(','.join(presets))

def gen_retplantarse456(seeds=30):
    """F436 (O3): retirada grande, al llegar con el enemigo encima plantarse (retreat:arriveHold, Java solo sim).
    t456-ret-plantarse (sin mods) = copias de t348-b{8,100}-compacta: huye (tal cual) · planta (+ retreat:arriveHold) ·
    pelea (sin la retirada: se quitan instruction:*, instructionAt:*, refuge:*, retreat:*; pelean desde el principio).
    t456b-o3-planta (mods=bestiario) = t348b-casa-compacta tal cual y + retreat:arriveHold. n = 30, seed 52700 pareada."""
    d = load()
    rows = tuple((f't456-b{n}-{arm}', f't348-b{n}-compacta', ch) for n in (8, 100)
                 for arm, ch in (('huye', {}), ('planta', {'tags': ['retreat:arriveHold']}), ('pelea', {})))
    presets = _copies(d, rows, 't456-', 'F436', lambda sid: 't456-ret-plantarse', seeds)
    for sc in d['scenarios']:
        if sc['id'].startswith('t456-') and sc['id'].endswith('-pelea'):
            sc['tags'] = [t for t in sc['tags'] if not t.startswith(('instruction:', 'instructionAt:', 'refuge:', 'retreat:'))]
            sc['note'] = sc['note'].replace('(control)', '(sin retirada: pelean desde el principio)')
    rows = (('t456b-casa-compacta', 't348b-casa-compacta', {}),
            ('t456b-casa-planta', 't348b-casa-compacta', {'tags': ['retreat:arriveHold']}))
    presets.update(_copies(d, rows, 't456b-', 'F436', lambda sid: 't456b-o3-planta', seeds))
    save(d); print(','.join(presets))

def gen_retplantalos449(seeds=30):
    """F449 (O3): plantarse al llegar solo si el enemigo se ve (retreat:arriveHold:los, Java solo sim). Copias exactas
    de F436: t469-ret-plantalos (sin mods) = t456-b{8,100}-planta tal cual y con retreat:arriveHold:los en vez de
    retreat:arriveHold; t469b-o3-plantalos (mods=bestiario) = t456b-casa-compacta / t456b-casa-planta (con la etiqueta
    nueva). n = 30, seed 54900 pareada."""
    d = load()
    rows = tuple((f't469-b{n}-{arm}', f't456-b{n}-planta', {}) for n in (8, 100) for arm in ('planta', 'plantalos'))
    presets = _copies(d, rows, 't469-', 'F449', lambda sid: 't469-ret-plantalos', seeds)
    rows = (('t469b-casa-compacta', 't456b-casa-compacta', {}), ('t469b-casa-plantalos', 't456b-casa-planta', {}))
    presets.update(_copies(d, rows, 't469b-', 'F449', lambda sid: 't469b-o3-plantalos', seeds))
    for sc in d['scenarios']:
        if sc['id'].startswith(('t469-', 't469b-')) and sc['id'].endswith('-plantalos'):
            sc['tags'] = ['retreat:arriveHold:los' if t == 'retreat:arriveHold' else t for t in sc['tags']]
            sc['note'] = sc['note'].replace('(control)', '(retreat:arriveHold -> retreat:arriveHold:los)')
    save(d); print(','.join(presets))

def gen_dungrango2_458(seeds=30):
    """F438 (O7): 2.o lote de F434. Filas ac-v12 / ac-v14 de gen_dungrango454 idénticas (cabaña alexscaves,
    kite:los), con y sin capa de grupo (-solo = + off:group). Un preset t458-dung-rango2, n = 30, 3 min,
    seed 52900 pareada, mods iceandfire,uranus,jupiter,alexscaves,citadel. Sin Java."""
    _dung_grupo(458, 'dung', 't458-dung-rango2',
                tuple((f'ac-v{n}', ['placeTpl:alexscaves:underground_cabin_3', f'guardians:minecraft:vindicator:{n}',
                                    'kite:los']) for n in (12, 14)), seeds, 'F438')

def gen_topedos459(seeds=14):
    """F439 (O9): dos palancas juntas. Copias de t358-500-lod2 (F334): t459-500-lod2 (control), t459-500-lod2ttl
    (+ arrows:ttl:20), t459-550-lod2ttl y t459-600-lod2ttl (blue.count y maxSide:N acordes). Rojo espejo. Preset
    t459-tope-dos, n = 14, minutes 3, sin mods, seed 53100 pareada. Sin Java."""
    d = load()
    t = {'tags': ['arrows:ttl:20']}
    rows = (('t459-500-lod2', 't358-500-lod2', {}), ('t459-500-lod2ttl', 't358-500-lod2', t),
            ('t459-550-lod2ttl', 't358-500-lod2', {'blue': 550, 'tags': ['arrows:ttl:20']}),
            ('t459-600-lod2ttl', 't358-500-lod2', {'blue': 600, 'tags': ['arrows:ttl:20']}))
    presets = _copies(d, rows, 't459-', 'F439', lambda sid: 't459-tope-dos', seeds)
    for sc in d['scenarios']:
        if sc['id'].startswith('t459-'):
            n = sc['blue']['count']
            sc['tags'] = [f'maxSide:{n}' if x.startswith('maxSide:') else x for x in sc['tags']]
            if sc['red']:
                raise SystemExit('F439: el rojo dejó de ser espejo; no se guarda nada')
    save(d); print(','.join(presets))

def gen_ordtam460(seeds=30):
    """F440 (O7): ¿ordT90 crece con N? Como gen_ordespejo455 sobre t353-rr16 y una copia de t353-rr100 con 64 por
    bando: t460-rr{16,64}-{nada,avanzar,retirarse,flanquear} (instruction:<I>, instructionAt:10, ordResp, nostuck,
    refuge:24; nada = ordResp + nostuck). Preset t460-ord-tam, n = 30, 4 min, sin mods, seed 53300 pareada. Sin Java."""
    d = load()
    rows = ()
    for n, base, size in ((16, 't353-rr16', {}), (64, 't353-rr100', {'blue': 64, 'red': 64})):
        rows += ((f't460-rr{n}-nada', base, dict(size, tags=['ordResp', 'nostuck'])),)
        rows += tuple((f't460-rr{n}-{ins.lower()}', base,
                       dict(size, tags=[f'instruction:{ins}', 'instructionAt:10', 'ordResp', 'nostuck', 'refuge:24']))
                      for ins in ('AVANZAR', 'RETIRARSE', 'FLANQUEAR'))
    presets = _copies(d, rows, 't460-', 'F440', lambda sid: 't460-ord-tam', seeds)
    save(d); print(','.join(presets))

def gen_escaleraaj461(seeds=30):
    """F441 (O7): escalera M* del mixto a 8 con ajedrezado en los dos bandos. Copia de gen_escaleraaj447 (bases
    t373-c32-s36 / t373-s36-c32) cambiando solo los tamaños: completo 8 en aj(8), individual M = 8/10/12/14 en aj(M)
    (ancho 16, una fila). Se fijan blue y red. 8 filas, preset t461-escalera8-aj, n = 30, minutes 3, sin mods,
    seed 53500 pareada. Sin Java."""
    d = load()
    cs, sc = 't373-c32-s36', 't373-s36-c32'
    aj8 = _ajw_seq(8)
    if not _ajw_check(8, aj8):
        raise SystemExit('F441: aj(8) no pasa la comprobación; no se guarda nada')
    rows = []
    for m in (8, 10, 12, 14):
        s = _ajw_seq(m)
        if not _ajw_check(m, s):
            raise SystemExit(f'F441: aj({m}) no pasa la comprobación; no se guarda nada')
        rows.append((f't461-c8-s{m}', cs, {'blue': 8, 'red': m, 'redSpec': {'role': _mix(s)}, 'role': _mix(aj8)}))
        rows.append((f't461-s{m}-c8', sc, {'blue': m, 'red': 8, 'role': _mix(s), 'redSpec': {'role': _mix(aj8)}}))
    presets = _copies(d, tuple(rows), 't461-', 'F441', lambda sid: 't461-escalera8-aj', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc_ in d['scenarios']:
        if sc_['id'].startswith('t461-'):
            sc_['minutes'] = 3
    save(d); print(','.join(presets))

def gen_dungrango3_462(seeds=30):
    """F442 (O7): copia de gen_dungrango2_458 con n = 14 / 16 (cabaña alexscaves, kite:los), con y sin capa de grupo
    (-solo = + off:group). Un preset t462-dung-rango3, n = 30, 3 min, seed 53700 pareada, mods
    iceandfire,uranus,jupiter,alexscaves,citadel. Sin Java."""
    _dung_grupo(462, 'dung', 't462-dung-rango3',
                tuple((f'ac-v{n}', ['placeTpl:alexscaves:underground_cabin_3', f'guardians:minecraft:vindicator:{n}',
                                    'kite:los']) for n in (14, 16)), seeds, 'F442')

def gen_cabseca422(seeds=30):
    """F402 (O4): como gen_cabseca398 pero contra 48 Pax (base t79-p48-cab-escudos: 4 escudos + 4 arcos montados,
    arena 160): lleno (control) · seco (+ ammo:2) · espada (+ ammo:2, sidearm:sword). Preset t422-cab-seca48, n = 30,
    mods=bestiario, seed 45200. Sin Java (etiquetas de F377)."""
    d = load()
    rows = (('t422-p48-lleno', 't79-p48-cab-escudos', {}),
            ('t422-p48-seco', 't79-p48-cab-escudos', {'tags': ['ammo:2']}),
            ('t422-p48-espada', 't79-p48-cab-escudos', {'tags': ['ammo:2', 'sidearm:sword']}))
    presets = _copies(d, rows, 't422-', 'F402', lambda sid: 't422-cab-seca48', seeds)
    save(d); print(','.join(presets))

def gen_qrgv423(seeds=30):
    """F403 (O7): copia exacta de las filas de gen_qrgv412 con Rally = 64 y GV = M = 96/104/112/120, solo defecto
    (t423-r64-gv{M} / t423-gv{M}-r64). 8 filas, preset t423-qr-gv64, n = 30, minutes 3, sin mods, seed 40200
    pareada. Sin Java."""
    d = load()
    nf = ['norally', 'norally:fight']
    ff = ['bow:gv', 'gv:noFriendlyCheck']
    rl = {'role': 'mixed', 'redSpec': {'role': 'mixed'}}
    rows = []
    for m in (96, 104, 112, 120):
        rows += [(f't423-r64-gv{m}', 't217-cac-sync', dict({'tags': list(ff), 'blue': 64, 'red': m}, **rl)),
                 (f't423-gv{m}-r64', 't169-gvg-espejo-8',
                  dict({'tags': ['off:lowRetreat', 'melee:sync'] + nf + ff, 'blue': m, 'red': 64}, **rl))]
    presets = _copies(d, tuple(rows), 't423-', 'F403', lambda sid: 't423-qr-gv64', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t423-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_asedio424(seeds=30):
    """F404 (O2): asedio parado. Copias exactas de t324-e4a4, t324-s4a4 (O2 duro, 32 Pax), t110-aldea-juego-sincob
    (O2 del juego, 16 Pax) y t88-pax48 (abierto, control) x 3 brazos: base, -los (+standoff:losRelease), -stale
    (+standoff:stale). 12 filas, preset t424-asedio, n = 30, mods bestiario, seed 45600 pareada. Java solo-sim."""
    d = load()
    rows = []
    for name, base in (('e4a4', 't324-e4a4'), ('s4a4', 't324-s4a4'), ('juego', 't110-aldea-juego-sincob'),
                       ('pax48', 't88-pax48')):
        rows += [(f't424-{name}', base, {}),
                 (f't424-{name}-los', base, {'tags': ['standoff:losRelease']}),
                 (f't424-{name}-stale', base, {'tags': ['standoff:stale']})]
    presets = _copies(d, tuple(rows), 't424-', 'F404', lambda sid: 't424-asedio', seeds)
    save(d); print(','.join(presets))

def gen_parejas425(seeds=30):
    """F405 (O7): parejas v2 (melee:pair por cercanía). Copias exactas de las filas t401-* base y -p de c8-s8,
    s8-c8, c16-s16, s16-c16, c16-s17, s17-c16 y v12 -> t425-*. 14 filas, preset t425-parejas2, n = 30, minutes 3,
    sin mods, seed 40700 (la de F380). Java solo-sim."""
    d = load()
    rows = []
    for name in ('c8-s8', 's8-c8', 'c16-s16', 's16-c16', 'c16-s17', 's17-c16', 'v12'):
        rows += [(f't425-{name}', f't401-{name}', {}), (f't425-{name}-p', f't401-{name}-p', {})]
    presets = _copies(d, tuple(rows), 't425-', 'F405', lambda sid: 't425-parejas2', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_flechas426(seeds=20):
    """F406 (O9): ¿el coste de las flechas a escala es la flecha clavada? Copias exactas de t405-400-def (control),
    la misma con arrows:ttl:100 y con arrows:ttl:20, y t405-400-off (referencia de quickRetarget). Preset
    t426-flechas, 4 filas, n = 20, sin mods, seed 42600 pareada con F385. Java solo-sim (debug/sim/SimArrows)."""
    d = load()
    rows = (('t426-400-def', 't405-400-def', {}),
            ('t426-400-ttl100', 't405-400-def', {'tags': ['arrows:ttl:100']}),
            ('t426-400-ttl20', 't405-400-def', {'tags': ['arrows:ttl:20']}),
            ('t426-400-off', 't405-400-off', {}))
    presets = _copies(d, rows, 't426-', 'F406', lambda sid: 't426-flechas', seeds)
    save(d); print(','.join(presets))

def gen_asedio428(seeds=30):
    """F408 (O2): 2.o lote de standoff:stale y espera de 400 ticks. Copias exactas de t324-e4a4, t324-s4a4 (O2 duro,
    32 Pax) y t110-aldea-juego-sincob (16 Pax) x 3 brazos: base, -stale (+standoff:stale, 200), -stale400
    (+standoff:stale:400). 9 filas, preset t428-asedio2, n = 30, mods bestiario, seed 46200 pareada. Java solo-sim."""
    d = load()
    rows = []
    for name, base in (('e4a4', 't324-e4a4'), ('s4a4', 't324-s4a4'), ('juego', 't110-aldea-juego-sincob')):
        rows += [(f't428-{name}', base, {}),
                 (f't428-{name}-stale', base, {'tags': ['standoff:stale']}),
                 (f't428-{name}-stale400', base, {'tags': ['standoff:stale:400']})]
    presets = _copies(d, tuple(rows), 't428-', 'F408', lambda sid: 't428-asedio2', seeds)
    save(d); print(','.join(presets))

def _mix(seq):
    """F407: rol mix: que da a cada índice el arma de seq (una entrada por guardia; periodo = len(seq))."""
    return 'mix:' + ','.join(f'{r}=1' for r in seq)

def gen_despliegue427(seeds=30):
    """F407 (O7): ¿la escalera del mixto a 64 es el despliegue (qué arma queda detrás de cuál)? Copias exactas de
    t376-c64-s70 / t376-s70-c64 (las bases de t403-m64-*) cambiando el número y solo el rol del bando indicado.
    A: réplica 76/78 + c64-s78-rep (mix:melee=1,archer=1 = mixed). B: 78 con la última fila alineada (al) y 76 con la
    última fila cruzada (cr). C: individual 64 en columnas (col), ajedrezado (aj) y espadas delante (ed). D: el
    completo en aj / ed contra individual en columnas. 19 filas, preset t427-despliegue, n = 30, minutes 3, sin mods,
    seed 41800 pareada con t403-escalera. Sin Java."""
    d = load()
    ma, am = ['melee', 'archer'], ['archer', 'melee']
    rep = 'mix:melee=1,archer=1'
    al78 = _mix(ma * 32 + am * 7)       # 64 alternando espada, arco; los 14 últimos arco, espada
    cr76 = _mix(ma * 32 + am * 6)       # 64 alternando espada, arco; los 12 últimos arco, espada
    aj = _mix(ma * 8 + am * 8)          # filas 1 y 3 espada-arco, filas 2 y 4 arco-espada (periodo 32)
    ed = 'mix:melee=32,archer=32'       # espadas delante
    cs, sc = 't376-c64-s70', 't376-s70-c64'   # c-s: azul completo, rojo individual; s-c al revés

    def ind_red(m, role=None):
        ch = {'red': m}
        if role: ch['redSpec'] = {'role': role}
        return ch

    def ind_blue(m, role=None):
        ch = {'blue': m}
        if role: ch['role'] = role
        return ch
    rows = [
        # A
        ('t427-c64-s76', cs, ind_red(76)), ('t427-s76-c64', sc, ind_blue(76)),
        ('t427-c64-s78', cs, ind_red(78)), ('t427-s78-c64', sc, ind_blue(78)),
        ('t427-c64-s78-rep', cs, ind_red(78, rep)),
        # B
        ('t427-c64-s78al', cs, ind_red(78, al78)), ('t427-s78al-c64', sc, ind_blue(78, al78)),
        ('t427-c64-s76cr', cs, ind_red(76, cr76)), ('t427-s76cr-c64', sc, ind_blue(76, cr76)),
        # C
        ('t427-c64-s64col', cs, ind_red(64)), ('t427-s64col-c64', sc, ind_blue(64)),
        ('t427-c64-s64aj', cs, ind_red(64, aj)), ('t427-s64aj-c64', sc, ind_blue(64, aj)),
        ('t427-c64-s64ed', cs, ind_red(64, ed)), ('t427-s64ed-c64', sc, ind_blue(64, ed)),
        # D: el completo desplegado (azul en c-s, rojo en s-c), el individual en columnas
        ('t427-c64aj-s64', cs, {'red': 64, 'role': aj}), ('t427-s64-c64aj', sc, {'blue': 64, 'redSpec': {'role': aj}}),
        ('t427-c64ed-s64', cs, {'red': 64, 'role': ed}), ('t427-s64-c64ed', sc, {'blue': 64, 'redSpec': {'role': ed}}),
    ]
    presets = _copies(d, tuple(rows), 't427-', 'F407', lambda sid: 't427-despliegue', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def _aj_seq(m, width=16):
    """F409: ajedrezado de m guardias en LINE (ancho 16 para m <= 85). Filas de 16; la última (r = m mod 16) centrada,
    su guardia j en la columna j + (16 - r)/2. Arma de (fila k, columna c) = espada si k + c es par (periodo 32 de F407);
    así ninguna columna repite arma en dos filas seguidas, también en la fila incompleta."""
    seq, k = [], 0
    while len(seq) < m:
        n = min(width, m - len(seq))
        off = (width - n) // 2
        seq += ['melee' if (k + j + off) % 2 == 0 else 'archer' for j in range(n)]
        k += 1
    return seq

def _aj_check(m, seq, width=16):
    """F409: comprueba columnas sin arma repetida en filas seguidas y m/2 espadas, m/2 arcos."""
    grid, i, k = {}, 0, 0
    while i < m:
        n = min(width, m - i)
        off = (width - n) // 2
        for j in range(n):
            grid[(k, j + off)] = seq[i + j]
        i += n; k += 1
    ok_cols = all(grid[(r, c)] != grid[(r - 1, c)] for (r, c) in grid if r > 0 and (r - 1, c) in grid)
    ok_n = seq.count('melee') == m // 2 and seq.count('archer') == m // 2 and m % 2 == 0
    print(f'F409 aj({m}): filas {k}, última {m - (k - 1) * width}, columnas ok {ok_cols}, '
          f'espadas {seq.count("melee")}, arcos {seq.count("archer")}')
    return ok_cols and ok_n

def gen_escaleraaj429(seeds=30):
    """F409 (O7): escalera M* del mixto a 64 con despliegue fijo: ajedrezado (aj) en los dos bandos, también la fila
    incompleta cruzada. Copias de t376-c64-s70 / t376-s70-c64 (como gen_despliegue427): completo 64 en aj(64),
    individual M = 64..84 en aj(M). 12 filas, preset t429-escalera-aj, n = 30, minutes 3, sin mods, seed 41800 pareada
    con F407 / F382. Sin Java."""
    d = load()
    cs, sc = 't376-c64-s70', 't376-s70-c64'
    aj64 = _aj_seq(64)
    if not _aj_check(64, aj64):
        raise SystemExit('F409: aj(64) no pasa la comprobación; no se guarda nada')
    rows = []
    for m in (64, 68, 72, 76, 80, 84):
        s = _aj_seq(m)
        if not _aj_check(m, s):
            print(f'F409: aj({m}) falla; fila omitida'); continue
        rows.append((f't429-c64-s{m}', cs, {'red': m, 'redSpec': {'role': _mix(s)}, 'role': _mix(aj64)}))
        rows.append((f't429-s{m}-c64', sc, {'blue': m, 'role': _mix(s), 'redSpec': {'role': _mix(aj64)}}))
    presets = _copies(d, tuple(rows), 't429-', 'F409', lambda sid: 't429-escalera-aj', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def _line_w(m):
    """F410: ancho real de LINE (formation/FormationShape.java): max(16, ceil(sqrt(3m)))."""
    return max(16, math.ceil(math.sqrt(m * 3.0)))

def _ajw_seq(m):
    """F410: ajedrezado de m guardias con el ancho real de LINE. Filas de w; la última (n) centrada, desfase (w - n)/2.
    Espada si k + columna es par; si el desfase es medio bloque, se alterna empezando por la espada si k es par."""
    w = _line_w(m)
    seq, k = [], 0
    while len(seq) < m:
        n = min(w, m - len(seq))
        off = (w - n) // 2 if (w - n) % 2 == 0 else 0
        seq += ['melee' if (k + j + off) % 2 == 0 else 'archer' for j in range(n)]
        k += 1
    return seq

def _ajw_check(m, seq):
    """F410: columnas sin arma repetida en filas seguidas (solo filas con desfase entero) y m/2 espadas, m/2 arcos."""
    w = _line_w(m)
    grid, i, k = {}, 0, 0
    while i < m:
        n = min(w, m - i)
        if (w - n) % 2 == 0:
            off = (w - n) // 2
            for j in range(n):
                grid[(k, j + off)] = seq[i + j]
        i += n; k += 1
    ok_cols = all(grid[(r, c)] != grid[(r - 1, c)] for (r, c) in grid if r > 0 and (r - 1, c) in grid)
    ok_n = seq.count('melee') == m // 2 and seq.count('archer') == m // 2 and m % 2 == 0
    print(f'F410 aj({m}): ancho {w}, filas {k}, última {m - (k - 1) * w}, columnas ok {ok_cols}, '
          f'espadas {seq.count("melee")}, arcos {seq.count("archer")}')
    return ok_cols and ok_n

def gen_qrgvaj430(seeds=30):
    """F410 (O7): copia exacta de las filas de gen_qrgv423 (Rally 64 contra GV M) con ajedrezado en los dos bandos:
    Rally = mix(aj(64)), GV = mix(aj(M)) con el ancho real de LINE. M = 100/104/108/116/120 (t430-r64-gv{M} /
    t430-gv{M}-r64). 10 filas, preset t430-qr-gv64aj, n = 30, minutes 3, sin mods, seed 40200 pareada. Sin Java."""
    d = load()
    nf = ['norally', 'norally:fight']
    ff = ['bow:gv', 'gv:noFriendlyCheck']
    r64 = _ajw_seq(64)
    if not _ajw_check(64, r64):
        raise SystemExit('F410: aj(64) no pasa la comprobación; no se guarda nada')
    rows = []
    for m in (100, 104, 108, 116, 120):
        g = _ajw_seq(m)
        if not _ajw_check(m, g):
            raise SystemExit(f'F410: aj({m}) no pasa la comprobación; no se guarda nada')
        rows += [(f't430-r64-gv{m}', 't217-cac-sync',
                  {'tags': list(ff), 'blue': 64, 'red': m, 'role': _mix(r64), 'redSpec': {'role': _mix(g)}}),
                 (f't430-gv{m}-r64', 't169-gvg-espejo-8',
                  {'tags': ['off:lowRetreat', 'melee:sync'] + nf + ff, 'blue': m, 'red': 64,
                   'role': _mix(g), 'redSpec': {'role': _mix(r64)}})]
    presets = _copies(d, tuple(rows), 't430-', 'F410', lambda sid: 't430-qr-gv64aj', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t430-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_escaleraaj431(seeds=30):
    """F411 (O7): escalera M* del mixto a 32 con ajedrezado en los dos bandos. Copias de t373-c32-s36 / t373-s36-c32
    (bases de F387): completo 32 en aj(32), individual M = 32..48 en aj(M) (ancho 16). 10 filas, preset
    t431-escalera32-aj, n = 30, minutes 3, sin mods, seed 42900 pareada con F387. Sin Java."""
    d = load()
    cs, sc = 't373-c32-s36', 't373-s36-c32'
    aj32 = _ajw_seq(32)
    if not _ajw_check(32, aj32):
        raise SystemExit('F411: aj(32) no pasa la comprobación; no se guarda nada')
    rows = []
    for m in (32, 36, 40, 44, 48):
        s = _ajw_seq(m)
        if not _ajw_check(m, s):
            raise SystemExit(f'F411: aj({m}) no pasa la comprobación; no se guarda nada')
        rows.append((f't431-c32-s{m}', cs, {'red': m, 'redSpec': {'role': _mix(s)}, 'role': _mix(aj32)}))
        rows.append((f't431-s{m}-c32', sc, {'blue': m, 'role': _mix(s), 'redSpec': {'role': _mix(aj32)}}))
    presets = _copies(d, tuple(rows), 't431-', 'F411', lambda sid: 't431-escalera32-aj', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc_ in d['scenarios']:
        if sc_['id'].startswith('t431-'):
            sc_['minutes'] = 3
    save(d); print(','.join(presets))

def gen_escaleraaj432(seeds=30):
    """F412 (O7): 2.º lote de la escalera M* del mixto a 64 con ajedrezado: copia exacta de gen_escaleraaj429 (mismas
    bases t376-*, mismo aj(M), mismas 12 filas) con prefijo t432- y preset t432-escalera-aj2. n = 30, minutes 3, sin
    mods, seed 47800 (nueva, pareada entre filas). Sin Java."""
    d = load()
    cs, sc = 't376-c64-s70', 't376-s70-c64'
    aj64 = _aj_seq(64)
    if not _aj_check(64, aj64):
        raise SystemExit('F412: aj(64) no pasa la comprobación; no se guarda nada')
    rows = []
    for m in (64, 68, 72, 76, 80, 84):
        s = _aj_seq(m)
        if not _aj_check(m, s):
            raise SystemExit(f'F412: aj({m}) no pasa la comprobación; no se guarda nada')
        rows.append((f't432-c64-s{m}', cs, {'red': m, 'redSpec': {'role': _mix(s)}, 'role': _mix(aj64)}))
        rows.append((f't432-s{m}-c64', sc, {'blue': m, 'role': _mix(s), 'redSpec': {'role': _mix(aj64)}}))
    presets = _copies(d, tuple(rows), 't432-', 'F412', lambda sid: 't432-escalera-aj2', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_qrgvaj433(seeds=30):
    """F413 (O7): copia de gen_qrgvaj430 con Rally 32 (aj(32)) contra GV M = 32/40/48/56/64 (aj(M), ancho 16).
    Filas t433-r32-gv{M} / t433-gv{M}-r32, preset t433-qr-gv32aj, n = 30, minutes 3, sin mods, seed 47400. Sin Java."""
    d = load()
    nf = ['norally', 'norally:fight']
    ff = ['bow:gv', 'gv:noFriendlyCheck']
    r32 = _ajw_seq(32)
    if not _ajw_check(32, r32):
        raise SystemExit('F413: aj(32) no pasa la comprobación; no se guarda nada')
    rows = []
    for m in (32, 40, 48, 56, 64):
        g = _ajw_seq(m)
        if not _ajw_check(m, g):
            raise SystemExit(f'F413: aj({m}) no pasa la comprobación; no se guarda nada')
        rows += [(f't433-r32-gv{m}', 't217-cac-sync',
                  {'tags': list(ff), 'blue': 32, 'red': m, 'role': _mix(r32), 'redSpec': {'role': _mix(g)}}),
                 (f't433-gv{m}-r32', 't169-gvg-espejo-8',
                  {'tags': ['off:lowRetreat', 'melee:sync'] + nf + ff, 'blue': m, 'red': 32,
                   'role': _mix(g), 'redSpec': {'role': _mix(r32)}})]
    presets = _copies(d, tuple(rows), 't433-', 'F413', lambda sid: 't433-qr-gv32aj', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t433-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_escaleraaj434(seeds=30):
    """F414 (O7): 2.º lote de la escalera M* del mixto a 32 con ajedrezado: copia exacta de gen_escaleraaj431 (mismas
    bases t373-*, mismo aj(M), mismas 10 filas) con prefijo t434- y preset t434-escalera32-aj2. n = 30, minutes 3, sin
    mods, seed 48100 (nueva, pareada entre filas). Sin Java."""
    d = load()
    cs, sc = 't373-c32-s36', 't373-s36-c32'
    aj32 = _ajw_seq(32)
    if not _ajw_check(32, aj32):
        raise SystemExit('F414: aj(32) no pasa la comprobación; no se guarda nada')
    rows = []
    for m in (32, 36, 40, 44, 48):
        s = _ajw_seq(m)
        if not _ajw_check(m, s):
            raise SystemExit(f'F414: aj({m}) no pasa la comprobación; no se guarda nada')
        rows.append((f't434-c32-s{m}', cs, {'red': m, 'redSpec': {'role': _mix(s)}, 'role': _mix(aj32)}))
        rows.append((f't434-s{m}-c32', sc, {'blue': m, 'role': _mix(s), 'redSpec': {'role': _mix(aj32)}}))
    presets = _copies(d, tuple(rows), 't434-', 'F414', lambda sid: 't434-escalera32-aj2', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc_ in d['scenarios']:
        if sc_['id'].startswith('t434-'):
            sc_['minutes'] = 3
    save(d); print(','.join(presets))

def gen_qrgvaj435(seeds=30):
    """F415 (O7): 2.º lote de Rally 32 mixto contra GV con ajedrezado: copia exacta de gen_qrgvaj433 (mismas bases y
    etiquetas, Rally 32 aj(32), GV M = 32/40/48/56/64) con prefijo t435- y preset t435-qr-gv32aj2. n = 30, minutes 3,
    sin mods, seed 48300 (nueva, pareada entre filas). Sin Java."""
    d = load()
    nf = ['norally', 'norally:fight']
    ff = ['bow:gv', 'gv:noFriendlyCheck']
    r32 = _ajw_seq(32)
    if not _ajw_check(32, r32):
        raise SystemExit('F415: aj(32) no pasa la comprobación; no se guarda nada')
    rows = []
    for m in (32, 40, 48, 56, 64):
        g = _ajw_seq(m)
        if not _ajw_check(m, g):
            raise SystemExit(f'F415: aj({m}) no pasa la comprobación; no se guarda nada')
        rows += [(f't435-r32-gv{m}', 't217-cac-sync',
                  {'tags': list(ff), 'blue': 32, 'red': m, 'role': _mix(r32), 'redSpec': {'role': _mix(g)}}),
                 (f't435-gv{m}-r32', 't169-gvg-espejo-8',
                  {'tags': ['off:lowRetreat', 'melee:sync'] + nf + ff, 'blue': m, 'red': 32,
                   'role': _mix(g), 'redSpec': {'role': _mix(r32)}})]
    presets = _copies(d, tuple(rows), 't435-', 'F415', lambda sid: 't435-qr-gv32aj2', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t435-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_flechas436(seeds=20):
    """F416 (O9): 2.o lote de arrows:ttl:20 a 400 / 450 / 500. Copias exactas de t405-400-def cambiando solo
    blue.count y maxSide:N (se quita la maxSide:400 de la base), cada tamaño con y sin arrows:ttl:20. Rojo espejo.
    Preset t436-flechas-tope, 6 filas, n = 20, minutes 3, sin mods, seed 48900 pareada. Sin Java."""
    d = load()
    rows = []
    for n in (400, 450, 500):
        rows += [(f't436-{n}-def', 't405-400-def', {'blue': n}),
                 (f't436-{n}-ttl20', 't405-400-def', {'blue': n, 'tags': ['arrows:ttl:20']})]
    presets = _copies(d, tuple(rows), 't436-', 'F416', lambda sid: 't436-flechas-tope', seeds)
    for sc in d['scenarios']:
        if sc['id'].startswith('t436-'):
            n = sc['blue']['count']
            sc['tags'] = [t for t in sc['tags'] if not t.startswith('maxSide:')]
            sc['tags'].insert(len(sc['tags']) - ('arrows:ttl:20' in sc['tags']), f'maxSide:{n}')
            sc['note'] += f', maxSide:{n} (sin maxSide:400)'
            if sc['red']:
                raise SystemExit('F416: el rojo dejó de ser espejo; no se guarda nada')
    save(d); print(','.join(presets))

def gen_equivale437(seeds=30):
    """F417 (O7): cuerpo a cuerpo a 32, escalera fina 32-40, 2.a semilla con los defectos de hoy. Copia de
    gen_equivale327 cambiando solo los tamaños: completo 32 contra M = 32/34/36/38/40, en azul (off:group:red) y en
    rojo (off:group). Preset t437-equivale-cac, 10 filas, n = 30, minutes 3, sin mods, seed 49100 pareada. Sin Java."""
    d = load()
    ms = (32, 34, 36, 38, 40)
    base, nr = 't169-gvg-espejo-8', ['off:lowRetreat', 'melee:sync']
    rows = tuple((f't437-c32-s{m}', base, {'tags': nr + ['off:group:red'], 'blue': 32, 'red': m}) for m in ms)
    rows += tuple((f't437-s{m}-c32', base, {'tags': nr + ['off:group'], 'blue': m, 'red': 32}) for m in ms)
    presets = _copies(d, rows, 't437-', 'F417', lambda sid: 't437-equivale-cac', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t437-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_equivalegv438(seeds=30):
    """F418 (O7): Rally 32 cuerpo a cuerpo contra GV, malla fina 32-44, 2.a semilla. Copia de gen_equivale333 (mismas
    bases y etiquetas) con GV M = 32/36/40/44 (t438-r32-gv{M} / t438-gv{M}-r32). Preset t438-equivale-gv-cac, 8 filas,
    n = 30, minutes 3, sin mods, seed 49300 pareada. Sin Java."""
    d = load()
    nf = ['norally', 'norally:fight']
    rows = []
    for m in (32, 36, 40, 44):
        rows += [(f't438-r32-gv{m}', 't217-cac-sync', {'blue': 32, 'red': m}),
                 (f't438-gv{m}-r32', 't169-gvg-espejo-8',
                  {'tags': ['off:lowRetreat', 'melee:sync'] + nf, 'blue': m, 'red': 32})]
    presets = _copies(d, tuple(rows), 't438-', 'F418', lambda sid: 't438-equivale-gv-cac', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t438-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_qrarcos439(seeds=30):
    """F419 (O7): arcos a 64, 2.a semilla de la escalera M* en malla fina. Copia exacta de gen_qrarcos416 (bases
    t379-c64-s76 / t379-s76-c64, sin etiqueta = defectos de hoy) con M = 76/78/80/82/84 -> t439-a64-c64-s{M} /
    t439-a64-s{M}-c64. 10 filas, preset t439-arcos64-2, n = 30, minutes 3, sin mods, seed 49500 pareada. Sin Java."""
    d = load()
    rows = []
    for m in (76, 78, 80, 82, 84):
        rows += [(f't439-a64-c64-s{m}', 't379-c64-s76', {'red': m}),
                 (f't439-a64-s{m}-c64', 't379-s76-c64', {'blue': m})]
    presets = _copies(d, tuple(rows), 't439-', 'F419', lambda sid: 't439-arcos64-2', seeds)
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_equivalegv440(seeds=30):
    """F420 (O7): Rally 64 cuerpo a cuerpo contra GV, escalera 64-84. Copia de gen_equivalegv438 (mismas bases y
    etiquetas) con Rally 64 y GV M = 64/68/72/76/80/84 (t440-r64-gv{M} / t440-gv{M}-r64). Preset
    t440-equivale-gv-cac64, 12 filas, n = 30, minutes 3, sin mods, seed 49700 pareada. Sin Java."""
    d = load()
    nf = ['norally', 'norally:fight']
    rows = []
    for m in (64, 68, 72, 76, 80, 84):
        rows += [(f't440-r64-gv{m}', 't217-cac-sync', {'blue': 64, 'red': m}),
                 (f't440-gv{m}-r64', 't169-gvg-espejo-8',
                  {'tags': ['off:lowRetreat', 'melee:sync'] + nf, 'blue': m, 'red': 64})]
    presets = _copies(d, tuple(rows), 't440-', 'F420', lambda sid: 't440-equivale-gv-cac64', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t440-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_equivalegv441(seeds=30):
    """F421 (O7): Rally 64 cuerpo a cuerpo contra GV, 2.a semilla, malla 64-76. Copia exacta de gen_equivalegv440
    (mismas bases y etiquetas) con GV M = 64/68/70/72/74/76 (t441-r64-gv{M} / t441-gv{M}-r64). Preset
    t441-equivale-gv-cac64-2, 12 filas, n = 30, minutes 3, sin mods, seed 49900 pareada. Sin Java."""
    d = load()
    nf = ['norally', 'norally:fight']
    rows = []
    for m in (64, 68, 70, 72, 74, 76):
        rows += [(f't441-r64-gv{m}', 't217-cac-sync', {'blue': 64, 'red': m}),
                 (f't441-gv{m}-r64', 't169-gvg-espejo-8',
                  {'tags': ['off:lowRetreat', 'melee:sync'] + nf, 'blue': m, 'red': 64})]
    presets = _copies(d, tuple(rows), 't441-', 'F421', lambda sid: 't441-equivale-gv-cac64-2', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t441-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_equivale442(seeds=30):
    """F422 (O7): cuerpo a cuerpo a 64, completo 64 contra solo individual M = 64/68/72/76/80. Copia de
    gen_equivale437 cambiando solo los tamaños (t442-c64-s{M} con off:group:red / t442-s{M}-c64 con off:group).
    Preset t442-equivale-cac64, 10 filas, n = 30, minutes 3, sin mods, seed 50100 pareada. Sin Java."""
    d = load()
    ms = (64, 68, 72, 76, 80)
    base, nr = 't169-gvg-espejo-8', ['off:lowRetreat', 'melee:sync']
    rows = tuple((f't442-c64-s{m}', base, {'tags': nr + ['off:group:red'], 'blue': 64, 'red': m}) for m in ms)
    rows += tuple((f't442-s{m}-c64', base, {'tags': nr + ['off:group'], 'blue': m, 'red': 64}) for m in ms)
    presets = _copies(d, rows, 't442-', 'F422', lambda sid: 't442-equivale-cac64', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t442-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_equivale443(seeds=30):
    """F423 (O7): 2.a semilla de F422. Copia exacta de gen_equivale442 cambiando solo la malla
    M = 68/70/72/74/76/78 (t443-c64-s{M} con off:group:red / t443-s{M}-c64 con off:group).
    Preset t443-equivale-cac64-2, 12 filas, n = 30, minutes 3, sin mods, seed 50300 pareada. Sin Java."""
    d = load()
    ms = (68, 70, 72, 74, 76, 78)
    base, nr = 't169-gvg-espejo-8', ['off:lowRetreat', 'melee:sync']
    rows = tuple((f't443-c64-s{m}', base, {'tags': nr + ['off:group:red'], 'blue': 64, 'red': m}) for m in ms)
    rows += tuple((f't443-s{m}-c64', base, {'tags': nr + ['off:group'], 'blue': m, 'red': 64}) for m in ms)
    presets = _copies(d, rows, 't443-', 'F423', lambda sid: 't443-equivale-cac64-2', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t443-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_qrttl444(seeds=20):
    """F424 (O9): ¿con arrows:ttl:20 deja de costar quickRetarget a 400? Copias exactas de t417-400-def /
    t417-400-off, cada una con y sin arrows:ttl:20 (al final de las etiquetas, como en gen_flechas436). 4 filas,
    preset t444-qr-ttl, n = 20, minutes 3, sin mods, seed 50500 pareada. Rojo espejo. Sin Java."""
    d = load()
    t = {'tags': ['arrows:ttl:20']}
    rows = (('t444-def', 't417-400-def', {}), ('t444-off', 't417-400-off', {}),
            ('t444-def-ttl20', 't417-400-def', t), ('t444-off-ttl20', 't417-400-off', t))
    presets = _copies(d, rows, 't444-', 'F424', lambda sid: 't444-qr-ttl', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t444-'):
            sc['minutes'] = 3
            if sc['red']:
                raise SystemExit('F424: el rojo dejó de ser espejo; no se guarda nada')
    save(d); print(','.join(presets))

def gen_cabhoy445(seeds=30):
    """F425 (O4): caballería mixta a 112 / 144 Pax con los defectos de hoy. Copia exacta de las filas cab de
    gen_cabdura329 (base t79-p48-cab-escudos, red 112 / 144), tal cual (def) y con off:quickRetarget (off).
    4 filas, preset t445-cab-hoy, n = 30, mods=bestiario, seed 50700 pareada. Sin Java."""
    d = load()
    rows = []
    for n in (112, 144):
        rows += [(f't445-p{n}-def', 't79-p48-cab-escudos', {'red': n}),
                 (f't445-p{n}-off', 't79-p48-cab-escudos', {'red': n, 'tags': ['off:quickRetarget']})]
    presets = _copies(d, tuple(rows), 't445-', 'F425', lambda sid: 't445-cab-hoy', seeds)
    save(d); print(','.join(presets))

def gen_escaleraaj447(seeds=30):
    """F427 (O7): escalera M* del mixto a 16 con ajedrezado en los dos bandos. Copia de gen_escaleraaj431 (bases
    t373-c32-s36 / t373-s36-c32) cambiando solo los tamaños: completo 16 en aj(16), individual M = 16/18/20/22 en
    aj(M) (ancho 16). Se fijan los dos tamaños (las bases traen 32 / 36). 8 filas, preset t447-escalera16-aj, n = 30,
    minutes 3, sin mods, seed 42900 pareada con F389. Sin Java."""
    d = load()
    cs, sc = 't373-c32-s36', 't373-s36-c32'
    aj16 = _ajw_seq(16)
    if not _ajw_check(16, aj16):
        raise SystemExit('F427: aj(16) no pasa la comprobación; no se guarda nada')
    rows = []
    for m in (16, 18, 20, 22):
        s = _ajw_seq(m)
        if not _ajw_check(m, s):
            raise SystemExit(f'F427: aj({m}) no pasa la comprobación; no se guarda nada')
        rows.append((f't447-c16-s{m}', cs, {'blue': 16, 'red': m, 'redSpec': {'role': _mix(s)}, 'role': _mix(aj16)}))
        rows.append((f't447-s{m}-c16', sc, {'blue': m, 'red': 16, 'role': _mix(s), 'redSpec': {'role': _mix(aj16)}}))
    presets = _copies(d, tuple(rows), 't447-', 'F427', lambda sid: 't447-escalera16-aj', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc_ in d['scenarios']:
        if sc_['id'].startswith('t447-'):
            sc_['minutes'] = 3
    save(d); print(','.join(presets))

def gen_escaleraaj448(seeds=30):
    """F428 (O7): 2.ª semilla de la escalera M* del mixto a 16 con ajedrezado: copia exacta de gen_escaleraaj447
    (mismas bases t373-c32-s36 / t373-s36-c32, aj(16) y aj(M), M = 16/18/20/22, blue y red fijados) con prefijo t448- y
    preset t448-escalera16-aj2. 8 filas, n = 30, minutes 3, sin mods, seed 51100 (nueva, pareada entre filas). Sin Java."""
    d = load()
    cs, sc = 't373-c32-s36', 't373-s36-c32'
    aj16 = _ajw_seq(16)
    if not _ajw_check(16, aj16):
        raise SystemExit('F428: aj(16) no pasa la comprobación; no se guarda nada')
    rows = []
    for m in (16, 18, 20, 22):
        s = _ajw_seq(m)
        if not _ajw_check(m, s):
            raise SystemExit(f'F428: aj({m}) no pasa la comprobación; no se guarda nada')
        rows.append((f't448-c16-s{m}', cs, {'blue': 16, 'red': m, 'redSpec': {'role': _mix(s)}, 'role': _mix(aj16)}))
        rows.append((f't448-s{m}-c16', sc, {'blue': m, 'red': 16, 'role': _mix(s), 'redSpec': {'role': _mix(aj16)}}))
    presets = _copies(d, tuple(rows), 't448-', 'F428', lambda sid: 't448-escalera16-aj2', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc_ in d['scenarios']:
        if sc_['id'].startswith('t448-'):
            sc_['minutes'] = 3
    save(d); print(','.join(presets))

def gen_qrgvaj449(seeds=30):
    """F429 (O7): copia de gen_qrgvaj433 con Rally 16 (aj(16)) contra GV M = 16/20/24/28/32 (aj(M), ancho 16). Mismas
    bases y etiquetas. Filas t449-r16-gv{M} / t449-gv{M}-r16, preset t449-qr-gv16aj, n = 30, minutes 3, sin mods,
    seed 51300 (nueva, pareada entre filas). Sin Java."""
    d = load()
    nf = ['norally', 'norally:fight']
    ff = ['bow:gv', 'gv:noFriendlyCheck']
    r16 = _ajw_seq(16)
    if not _ajw_check(16, r16):
        raise SystemExit('F429: aj(16) no pasa la comprobación; no se guarda nada')
    rows = []
    for m in (16, 20, 24, 28, 32):
        g = _ajw_seq(m)
        if not _ajw_check(m, g):
            raise SystemExit(f'F429: aj({m}) no pasa la comprobación; no se guarda nada')
        rows += [(f't449-r16-gv{m}', 't217-cac-sync',
                  {'tags': list(ff), 'blue': 16, 'red': m, 'role': _mix(r16), 'redSpec': {'role': _mix(g)}}),
                 (f't449-gv{m}-r16', 't169-gvg-espejo-8',
                  {'tags': ['off:lowRetreat', 'melee:sync'] + nf + ff, 'blue': m, 'red': 16,
                   'role': _mix(g), 'redSpec': {'role': _mix(r16)}})]
    presets = _copies(d, tuple(rows), 't449-', 'F429', lambda sid: 't449-qr-gv16aj', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t449-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_qrarcos450(seeds=30):
    """F430 (O7): 2.ª semilla de la escalera M* de arcos a 32. Copia exacta del brazo defecto de gen_qrarcos411 /
    gen_qrarcos413 (base t169-gvg-espejo-8 + off:lowRetreat + melee:sync, role/redSpec.role = archer; c-s con
    off:group:red, s-c con off:group; sin off:quickRetarget) con completo 32 y M = 36/40/44/48 ->
    t450-a32-c32-s{M} / t450-a32-s{M}-c32. 8 filas, preset t450-arcos32-2, n = 30, minutes 3, sin mods,
    seed 51900 (nueva, pareada entre filas). Sin Java."""
    d = load()
    base, nr = 't169-gvg-espejo-8', ['off:lowRetreat', 'melee:sync']
    arc = {'role': 'archer', 'redSpec': {'role': 'archer'}}
    rows = []
    for m in (36, 40, 44, 48):
        rows += [(f't450-a32-c32-s{m}', base, dict({'tags': nr + ['off:group:red'], 'blue': 32, 'red': m}, **arc)),
                 (f't450-a32-s{m}-c32', base, dict({'tags': nr + ['off:group'], 'blue': m, 'red': 32}, **arc))]
    presets = _copies(d, tuple(rows), 't450-', 'F430', lambda sid: 't450-arcos32-2', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t450-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_qrgvaj451(seeds=30):
    """F431 (O7): 2.ª semilla de gen_qrgvaj449: copia exacta (bases t217-cac-sync / t169-gvg-espejo-8, mismas
    etiquetas, Rally 16 en aj(16) contra GV M = 16/20/24/28/32 en aj(M)) con prefijo t451- y preset t451-qr-gv16aj2.
    10 filas, n = 30, minutes 3, sin mods, seed 51500 (nueva, pareada entre filas). Sin Java."""
    d = load()
    nf = ['norally', 'norally:fight']
    ff = ['bow:gv', 'gv:noFriendlyCheck']
    r16 = _ajw_seq(16)
    if not _ajw_check(16, r16):
        raise SystemExit('F431: aj(16) no pasa la comprobación; no se guarda nada')
    rows = []
    for m in (16, 20, 24, 28, 32):
        g = _ajw_seq(m)
        if not _ajw_check(m, g):
            raise SystemExit(f'F431: aj({m}) no pasa la comprobación; no se guarda nada')
        rows += [(f't451-r16-gv{m}', 't217-cac-sync',
                  {'tags': list(ff), 'blue': 16, 'red': m, 'role': _mix(r16), 'redSpec': {'role': _mix(g)}}),
                 (f't451-gv{m}-r16', 't169-gvg-espejo-8',
                  {'tags': ['off:lowRetreat', 'melee:sync'] + nf + ff, 'blue': m, 'red': 16,
                   'role': _mix(g), 'redSpec': {'role': _mix(r16)}})]
    presets = _copies(d, tuple(rows), 't451-', 'F431', lambda sid: 't451-qr-gv16aj2', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t451-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_cabcomp452(seeds=30):
    """F432 (O4): caballería a 144 Pax por composición. Copias exactas de t79-p48-cab-escudos con red = 144 (como
    t445-p144-def) cambiando solo el rol azul: t452-e4a4 = mix:shield@m=4,archer@m=4 (control), t452-e2a6 =
    mix:shield@m=2,archer@m=6, t452-a8 = mix:archer@m=8. 3 filas, preset t452-cab-comp144, n = 30,
    mods=bestiario, seed 51700 pareada. Sin Java."""
    d = load()
    rows = tuple((f't452-{k}', 't79-p48-cab-escudos', {'red': 144, 'role': r}) for k, r in (
        ('e4a4', 'mix:shield@m=4,archer@m=4'), ('e2a6', 'mix:shield@m=2,archer@m=6'), ('a8', 'mix:archer@m=8')))
    presets = _copies(d, rows, 't452-', 'F432', lambda sid: 't452-cab-comp144', seeds)
    save(d); print(','.join(presets))

def gen_escaleraaj463(seeds=30):
    """F443 (O7): 2.ª semilla de gen_escaleraaj461 (bases t373-c32-s36 / t373-s36-c32, completo aj(8), individual
    aj(M)) con M = 8/10/12 (sin 14; M = 9 imposible con aj, m par). 6 filas, preset t463-escalera8-aj2, n = 30,
    minutes 3, sin mods, seed 53900 pareada. Sin Java."""
    d = load()
    cs, sc = 't373-c32-s36', 't373-s36-c32'
    aj8 = _ajw_seq(8)
    if not _ajw_check(8, aj8):
        raise SystemExit('F443: aj(8) no pasa la comprobación; no se guarda nada')
    rows = []
    for m in (8, 10, 12):
        s = _ajw_seq(m)
        if not _ajw_check(m, s):
            raise SystemExit(f'F443: aj({m}) no pasa la comprobación; no se guarda nada')
        rows.append((f't463-c8-s{m}', cs, {'blue': 8, 'red': m, 'redSpec': {'role': _mix(s)}, 'role': _mix(aj8)}))
        rows.append((f't463-s{m}-c8', sc, {'blue': m, 'red': 8, 'role': _mix(s), 'redSpec': {'role': _mix(aj8)}}))
    presets = _copies(d, tuple(rows), 't463-', 'F443', lambda sid: 't463-escalera8-aj2', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc_ in d['scenarios']:
        if sc_['id'].startswith('t463-'):
            sc_['minutes'] = 3
    save(d); print(','.join(presets))

def gen_qrgvaj464(seeds=30):
    """F444 (O7): copia exacta de gen_qrgvaj451 (bases t217-cac-sync / t169-gvg-espejo-8, mismas etiquetas) con
    Rally 8 en aj(8) contra GV M = 8/10/12/14/16 en aj(M): t464-r8-gv{M} / t464-gv{M}-r8. 10 filas, preset
    t464-qr-gv8aj, n = 30, minutes 3, sin mods, seed 54100 pareada. Sin Java."""
    d = load()
    nf = ['norally', 'norally:fight']
    ff = ['bow:gv', 'gv:noFriendlyCheck']
    r8 = _ajw_seq(8)
    if not _ajw_check(8, r8):
        raise SystemExit('F444: aj(8) no pasa la comprobación; no se guarda nada')
    rows = []
    for m in (8, 10, 12, 14, 16):
        g = _ajw_seq(m)
        if not _ajw_check(m, g):
            raise SystemExit(f'F444: aj({m}) no pasa la comprobación; no se guarda nada')
        rows += [(f't464-r8-gv{m}', 't217-cac-sync',
                  {'tags': list(ff), 'blue': 8, 'red': m, 'role': _mix(r8), 'redSpec': {'role': _mix(g)}}),
                 (f't464-gv{m}-r8', 't169-gvg-espejo-8',
                  {'tags': ['off:lowRetreat', 'melee:sync'] + nf + ff, 'blue': m, 'red': 8,
                   'role': _mix(g), 'redSpec': {'role': _mix(r8)}})]
    presets = _copies(d, tuple(rows), 't464-', 'F444', lambda sid: 't464-qr-gv8aj', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t464-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_cabcomp465(seeds=30):
    """F445 (O4): copia exacta de gen_cabcomp452 (t79-p48-cab-escudos, red = 144) cambiando solo el rol azul:
    t465-e4a4 (control), t465-e6a2 = mix:shield@m=6,archer@m=2, t465-e8 = mix:shield@m=8. 3 filas, preset
    t465-cab-comp144b, n = 30, mods=bestiario, seed 54300 pareada. Sin Java."""
    d = load()
    rows = tuple((f't465-{k}', 't79-p48-cab-escudos', {'red': 144, 'role': r}) for k, r in (
        ('e4a4', 'mix:shield@m=4,archer@m=4'), ('e6a2', 'mix:shield@m=6,archer@m=2'), ('e8', 'mix:shield@m=8')))
    presets = _copies(d, rows, 't465-', 'F445', lambda sid: 't465-cab-comp144b', seeds)
    save(d); print(','.join(presets))

def gen_cabcomp467(seeds=30):
    """F447 (O4): 2.ª semilla de F445; copia exacta de gen_cabcomp465 cambiando solo las filas:
    t467-e4a4 (control), t467-e5a3 = mix:shield@m=5,archer@m=3, t467-e6a2 = mix:shield@m=6,archer@m=2. 3 filas,
    preset t467-cab-comp144c, n = 30, mods=bestiario, seed 54700 pareada. Sin Java."""
    d = load()
    rows = tuple((f't467-{k}', 't79-p48-cab-escudos', {'red': 144, 'role': r}) for k, r in (
        ('e4a4', 'mix:shield@m=4,archer@m=4'), ('e5a3', 'mix:shield@m=5,archer@m=3'),
        ('e6a2', 'mix:shield@m=6,archer@m=2')))
    presets = _copies(d, rows, 't467-', 'F447', lambda sid: 't467-cab-comp144c', seeds)
    save(d); print(','.join(presets))

def gen_cabcomp471(seeds=30):
    """F451 (O4): techo de 6 + 2; copia exacta de gen_cabcomp467 cambiando solo las filas:
    t471-e4a4-176 (control, red 176), t471-e6a2-176 = mix:shield@m=6,archer@m=2 (red 176), t471-e6a2-208 (red 208).
    3 filas, preset t471-cab-techo62, n = 30, mods=bestiario, seed 55100 pareada. Sin Java."""
    d = load()
    rows = tuple((f't471-{k}', 't79-p48-cab-escudos', {'red': n, 'role': r}) for k, r, n in (
        ('e4a4-176', 'mix:shield@m=4,archer@m=4', 176), ('e6a2-176', 'mix:shield@m=6,archer@m=2', 176),
        ('e6a2-208', 'mix:shield@m=6,archer@m=2', 208)))
    presets = _copies(d, rows, 't471-', 'F451', lambda sid: 't471-cab-techo62', seeds)
    save(d); print(','.join(presets))

def gen_cabcomp473(seeds=30):
    """F454 (O4): punto exacto del techo de 6 + 2; copia exacta de gen_cabcomp471 cambiando solo las filas:
    t473-e6a2-160 = mix:shield@m=6,archer@m=2 (red 160), t473-e6a2-176 (igual que F451, red 176).
    2 filas, preset t473-cab-techo160, n = 30, mods=bestiario, seed 55700 pareada. Sin Java."""
    d = load()
    rows = tuple((f't473-{k}', 't79-p48-cab-escudos', {'red': n, 'role': r}) for k, r, n in (
        ('e6a2-160', 'mix:shield@m=6,archer@m=2', 160), ('e6a2-176', 'mix:shield@m=6,archer@m=2', 176)))
    presets = _copies(d, rows, 't473-', 'F454', lambda sid: 't473-cab-techo160', seeds)
    save(d); print(','.join(presets))

def gen_vado474(seeds=30):
    """F458 (O7): laboratorio de terreno, río delante de arqueros que mantienen la línea. Base t146-altura-vind-flat-hold
    (8 de Rally rango 1 contra 16 vindicadores nativos, distancia 30, off:morale, nostuck, MANTENER_LINEA) con blue.role
    archer (8 arcos, el kit a pie de las filas de O1, sin sidearm), instructionAt:0 (lo más temprano: la orden se da antes
    de start), minutes 4: rio-mantiene (terrain river: agua de 5 de ancho y 1 de hondo en el centro, a 13 del azul) ·
    llano-mantiene (flat) · rio-libre (river, sin instruction:*). Preset t474-vado, n = 30, sin mods, seed 57100."""
    d = load()
    base = 't146-altura-vind-flat-hold'
    drop = ('instruction:', 'instructionAt:', 'family:')
    hold = ['instruction:MANTENER_LINEA', 'instructionAt:0', 'family:terreno']
    rows = (('t474-rio-mantiene', base, {'terrain': 'river', 'role': 'archer', 'dropTags': drop, 'tags': hold, 'minutes': 4}),
            ('t474-llano-mantiene', base, {'terrain': 'flat', 'role': 'archer', 'dropTags': drop, 'tags': hold, 'minutes': 4}),
            ('t474-rio-libre', base, {'terrain': 'river', 'role': 'archer', 'dropTags': drop, 'tags': ['family:terreno'],
                                      'minutes': 4}))
    presets = _copies(d, rows, 't474-', 'F458', lambda sid: 't474-vado', seeds)
    save(d); print(','.join(presets))

def gen_puente475(seeds=30):
    """F459 (O7): Termópilas. Base t146-altura-vind-flat-hold (8 de Rally s4a4 = mix:shield=4,archer=4, rango 1,
    off:morale, nostuck) contra 32 vindicadores nativos, distancia 10: SimRunner pone al azul a cz + 5 y el canal de lava
    (SimArena#terrain lava: bordes en cz +- 2, lava en cz -1..+1, puente de piedra de 5 en x = cx +- 2) queda con el borde a
    3 bloques y la lava a 4 de la línea azul. instructionAt:0, minutes 4. puente-mantiene (lava, MANTENER_LINEA) ·
    llano-mantiene (flat, misma distancia) · puente-avanza (lava, AVANZAR). Preset t475-termopilas, n = 30, sin mods,
    seed 57200."""
    d = load()
    base = 't146-altura-vind-flat-hold'
    drop = ('instruction:', 'instructionAt:', 'family:')
    ch = {'role': 'mix:shield=4,archer=4', 'red': 32, 'distance': 10, 'minutes': 4, 'dropTags': drop}
    rows = tuple((f't475-{k}', base, dict(ch, terrain=t, tags=[f'instruction:{i}', 'instructionAt:0', 'family:terreno']))
                 for k, t, i in (('puente-mantiene', 'lava', 'MANTENER_LINEA'), ('llano-mantiene', 'flat', 'MANTENER_LINEA'),
                                 ('puente-avanza', 'lava', 'AVANZAR')))
    presets = _copies(d, rows, 't475-', 'F459', lambda sid: 't475-termopilas', seeds)
    save(d); print(','.join(presets))

def gen_terrenoaj476(seeds=30):
    """F460 (O7): copia de gen_escaleraaj463 (bases t373-c32-s36 / t373-s36-c32) solo con M = 8: completo aj(8) contra
    individual aj(8), las dos orientaciones, en tres terrenos: flat (control, repite F443), mountain (cresta de 5 que
    corta la vista), forest (árboles con Random(job.seed()): mismo bosque en cada pareja de semilla). 6 filas, preset
    t476-terreno-aj, n = 30, minutes 3, sin mods, seed 57300 pareada. Sin Java."""
    d = load()
    cs, sc = 't373-c32-s36', 't373-s36-c32'
    aj8 = _ajw_seq(8)
    if not _ajw_check(8, aj8):
        raise SystemExit('F460: aj(8) no pasa la comprobación; no se guarda nada')
    rows = []
    for t in ('flat', 'mountain', 'forest'):
        rows.append((f't476-{t}-c8-s8', cs, {'terrain': t, 'blue': 8, 'red': 8, 'redSpec': {'role': _mix(aj8)},
                                              'role': _mix(aj8), 'minutes': 3}))
        rows.append((f't476-{t}-s8-c8', sc, {'terrain': t, 'blue': 8, 'red': 8, 'role': _mix(aj8),
                                              'redSpec': {'role': _mix(aj8)}, 'minutes': 3}))
    presets = _copies(d, tuple(rows), 't476-', 'F460', lambda sid: 't476-terreno-aj', seeds)
    save(d); print(','.join(presets))

def gen_vado477(seeds=30):
    """F461 (O7): terreno 2. Copia exacta de gen_vado474 con red 40 en vez de 16 (nada más): t477-rio-mantiene,
    t477-llano-mantiene, t477-rio-libre. Preset t477-vado40, 4 min, n = 30, sin mods, seed 57600 pareada. Sin Java."""
    d = load()
    base = 't146-altura-vind-flat-hold'
    drop = ('instruction:', 'instructionAt:', 'family:')
    hold = ['instruction:MANTENER_LINEA', 'instructionAt:0', 'family:terreno']
    rows = (('t477-rio-mantiene', base, {'terrain': 'river', 'role': 'archer', 'red': 40, 'dropTags': drop, 'tags': hold, 'minutes': 4}),
            ('t477-llano-mantiene', base, {'terrain': 'flat', 'role': 'archer', 'red': 40, 'dropTags': drop, 'tags': hold, 'minutes': 4}),
            ('t477-rio-libre', base, {'terrain': 'river', 'role': 'archer', 'red': 40, 'dropTags': drop, 'tags': ['family:terreno'],
                                      'minutes': 4}))
    presets = _copies(d, rows, 't477-', 'F461', lambda sid: 't477-vado40', seeds)
    save(d); print(','.join(presets))

def gen_puente478(seeds=30):
    """F462 (O7): Termópilas 2. Copia exacta de gen_puente475 con distance 16 (azul en cz + 8, borde de la lava a 6
    bloques) en las tres filas: t478-puente-mantiene, t478-llano-mantiene, t478-puente-avanza. Preset t478-termopilas16,
    4 min, n = 30, sin mods, seed 57700 pareada. Sin Java (las muertes rojas death:* ya se cuentan por bando)."""
    d = load()
    base = 't146-altura-vind-flat-hold'
    drop = ('instruction:', 'instructionAt:', 'family:')
    ch = {'role': 'mix:shield=4,archer=4', 'red': 32, 'distance': 16, 'minutes': 4, 'dropTags': drop}
    rows = tuple((f't478-{k}', base, dict(ch, terrain=t, tags=[f'instruction:{i}', 'instructionAt:0', 'family:terreno']))
                 for k, t, i in (('puente-mantiene', 'lava', 'MANTENER_LINEA'), ('llano-mantiene', 'flat', 'MANTENER_LINEA'),
                                 ('puente-avanza', 'lava', 'AVANZAR')))
    presets = _copies(d, rows, 't478-', 'F462', lambda sid: 't478-termopilas16', seeds)
    save(d); print(','.join(presets))

def gen_ordespejo479(seeds=30):
    """F463 (O7): ¿cuál de las dos esperas da la velocidad y cuál el pico de tick? Copia de gen_ordespejo457 solo con
    AVANZAR y FLANQUEAR y cuatro brazos: base (etiquetas de F435), now (+ord:now, ord:keep), nodelay (+ord:nodelay,
    ord:keep), rapido (+ord:now, ord:nodelay, ord:keep, como F457). Filas t479-rr100-<i>-<brazo>. Preset
    t479-ord-esperas, 4 min, n = 30, sin mods, seed 57800 pareada. Sin Java."""
    d = load()
    rows = ()
    for ins in ('AVANZAR', 'FLANQUEAR'):
        tags = [f'instruction:{ins}', 'instructionAt:10', 'ordResp', 'nostuck', 'refuge:24']
        for arm, extra in (('base', []), ('now', ['ord:now', 'ord:keep']), ('nodelay', ['ord:nodelay', 'ord:keep']),
                           ('rapido', ['ord:now', 'ord:nodelay', 'ord:keep'])):
            rows += ((f't479-rr100-{ins.lower()}-{arm}', 't353-rr100', {'tags': tags + extra}),)
    presets = _copies(d, rows, 't479-', 'F463', lambda sid: 't479-ord-esperas', seeds)
    save(d); print(','.join(presets))

def gen_terrenoaj480(seeds=30):
    """F464 (O7): 2.ª semilla de F460 solo con flat y mountain. Copia exacta de gen_terrenoaj476 (bases t373-c32-s36 /
    t373-s36-c32, aj(8) contra aj(8), las dos orientaciones). 4 filas t480-*, preset t480-monte-aj, minutes 3, n = 30,
    sin mods, seed 58000 pareada. Sin Java."""
    d = load()
    cs, sc = 't373-c32-s36', 't373-s36-c32'
    aj8 = _ajw_seq(8)
    if not _ajw_check(8, aj8):
        raise SystemExit('F464: aj(8) no pasa la comprobación; no se guarda nada')
    rows = []
    for t in ('flat', 'mountain'):
        rows.append((f't480-{t}-c8-s8', cs, {'terrain': t, 'blue': 8, 'red': 8, 'redSpec': {'role': _mix(aj8)},
                                              'role': _mix(aj8), 'minutes': 3}))
        rows.append((f't480-{t}-s8-c8', sc, {'terrain': t, 'blue': 8, 'red': 8, 'role': _mix(aj8),
                                              'redSpec': {'role': _mix(aj8)}, 'minutes': 3}))
    presets = _copies(d, tuple(rows), 't480-', 'F464', lambda sid: 't480-monte-aj', seeds)
    save(d); print(','.join(presets))

def gen_qrgvaj466(seeds=30):
    """F446 (O7): 2.ª semilla de F444; copia exacta de gen_qrgvaj464 con GV M = 8/10/12/14 (sin la fila 16):
    t466-r8-gv{M} / t466-gv{M}-r8. 8 filas, preset t466-qr-gv8aj2, n = 30, minutes 3, sin mods, seed 54500
    pareada. Sin Java."""
    d = load()
    nf = ['norally', 'norally:fight']
    ff = ['bow:gv', 'gv:noFriendlyCheck']
    r8 = _ajw_seq(8)
    if not _ajw_check(8, r8):
        raise SystemExit('F446: aj(8) no pasa la comprobación; no se guarda nada')
    rows = []
    for m in (8, 10, 12, 14):
        g = _ajw_seq(m)
        if not _ajw_check(m, g):
            raise SystemExit(f'F446: aj({m}) no pasa la comprobación; no se guarda nada')
        rows += [(f't466-r8-gv{m}', 't217-cac-sync',
                  {'tags': list(ff), 'blue': 8, 'red': m, 'role': _mix(r8), 'redSpec': {'role': _mix(g)}}),
                 (f't466-gv{m}-r8', 't169-gvg-espejo-8',
                  {'tags': ['off:lowRetreat', 'melee:sync'] + nf + ff, 'blue': m, 'red': 8,
                   'role': _mix(g), 'redSpec': {'role': _mix(r8)}})]
    presets = _copies(d, tuple(rows), 't466-', 'F446', lambda sid: 't466-qr-gv8aj2', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t466-'):
            sc['minutes'] = 3
    save(d); print(','.join(presets))

def gen_montepiezas481(seeds=30):
    """F465 (O7): ablación por pieza de la capa de grupo en monte. Copia de gen_terrenoaj480 solo la orientación c-s
    (base t373-c32-s36: azul completo, rojo individual por off:group:red), en flat y mountain, con 4 brazos: full
    (control), nofire (+ off:group:fire), notarget (+ off:group:target), noform (+ off:group:form); las tres etiquetas
    solo tocan al azul. Filas t481-<terreno>-<brazo>, preset t481-monte-piezas, minutes 3, n = 30, sin mods, seed 58200
    pareada. Sin Java."""
    d = load()
    cs = 't373-c32-s36'
    aj8 = _ajw_seq(8)
    if not _ajw_check(8, aj8):
        raise SystemExit('F465: aj(8) no pasa la comprobación; no se guarda nada')
    rows = []
    for t in ('flat', 'mountain'):
        for arm, extra in (('full', []), ('nofire', ['off:group:fire']), ('notarget', ['off:group:target']),
                           ('noform', ['off:group:form'])):
            rows.append((f't481-{t}-{arm}', cs, {'terrain': t, 'blue': 8, 'red': 8, 'redSpec': {'role': _mix(aj8)},
                                                 'role': _mix(aj8), 'minutes': 3, 'tags': extra}))
    presets = _copies(d, tuple(rows), 't481-', 'F465', lambda sid: 't481-monte-piezas', seeds)
    for sc in d['scenarios']:
        if sc['id'].startswith('t481-'):
            if len(set(sc['tags'])) != len(sc['tags']) or 'off:group:red' not in sc['tags']:
                raise SystemExit(f'F465: etiquetas mal en {sc["id"]}; no se guarda nada')
    save(d); print(','.join(presets))

def gen_topelod482(seeds=14):
    """F466 (O9): freno de IA más fuerte. Copias de t459-600-lod2ttl con lod:ai:2:0 (control), lod:ai:3:0 y
    lod:ai:4:0, y de t459-550-lod2ttl con lod:ai:3:0 (SimAiLod acepta cualquier N >= 1). Rojo espejo. Preset
    t482-tope-lod, n = 14, minutes 3, sin mods, seed 58400 pareada. Sin Java."""
    d = load()
    rows = (('t482-600-lod2ttl', 't459-600-lod2ttl', {}), ('t482-600-lod3ttl', 't459-600-lod2ttl', {}),
            ('t482-600-lod4ttl', 't459-600-lod2ttl', {}), ('t482-550-lod3ttl', 't459-550-lod2ttl', {}))
    presets = _copies(d, rows, 't482-', 'F466', lambda sid: 't482-tope-lod', seeds)
    for sc in d['scenarios']:
        if sc['id'].startswith('t482-'):
            n = int(sc['id'].split('-lod')[1][0])
            if 'lod:ai:2:0' not in sc['tags'] or sc['red']:
                raise SystemExit('F466: base sin lod:ai:2:0 o rojo no espejo; no se guarda nada')
            sc['tags'] = [f'lod:ai:{n}:0' if x == 'lod:ai:2:0' else x for x in sc['tags']]
            if n != 2:
                sc['note'] = sc['note'].replace('(control)', f'(lod:ai:2:0 -> lod:ai:{n}:0)')
    save(d); print(','.join(presets))

def gen_vadocal483(seeds=5):
    """F467 (O7): calibración del vado. Copia de la fila llano-mantiene de gen_vado477 (8 azules, MANTENER_LINEA,
    flat) con role mix:shield=4,archer=4 y red 40 / 80 / 120: t483-llano-s4a4-r{40,80,120}. Preset t483-vado-cal,
    4 min, n = 5, sin mods, seed 58600. Sin Java."""
    d = load()
    base = 't146-altura-vind-flat-hold'
    drop = ('instruction:', 'instructionAt:', 'family:')
    hold = ['instruction:MANTENER_LINEA', 'instructionAt:0', 'family:terreno']
    rows = tuple((f't483-llano-s4a4-r{r}', base, {'terrain': 'flat', 'role': 'mix:shield=4,archer=4', 'red': r,
                                                   'dropTags': drop, 'tags': hold, 'minutes': 4}) for r in (40, 80, 120))
    presets = _copies(d, rows, 't483-', 'F467', lambda sid: 't483-vado-cal', seeds)
    save(d); print(','.join(presets))

def gen_vado484(seeds=30):
    """F468 (O7): terreno 3. Copia de gen_vado477 (red 40) con el kit s4a4 de gen_vadocal483 (role
    mix:shield=4,archer=4), nada más: t484-rio-mantiene, t484-llano-mantiene, t484-rio-libre. Preset t484-vado-s4a4,
    4 min, n = 30, sin mods, seed 58800 pareada. Sin Java."""
    d = load()
    base = 't146-altura-vind-flat-hold'
    drop = ('instruction:', 'instructionAt:', 'family:')
    hold = ['instruction:MANTENER_LINEA', 'instructionAt:0', 'family:terreno']
    kit = 'mix:shield=4,archer=4'
    rows = (('t484-rio-mantiene', base, {'terrain': 'river', 'role': kit, 'red': 40, 'dropTags': drop, 'tags': hold, 'minutes': 4}),
            ('t484-llano-mantiene', base, {'terrain': 'flat', 'role': kit, 'red': 40, 'dropTags': drop, 'tags': hold, 'minutes': 4}),
            ('t484-rio-libre', base, {'terrain': 'river', 'role': kit, 'red': 40, 'dropTags': drop, 'tags': ['family:terreno'],
                                      'minutes': 4}))
    presets = _copies(d, rows, 't484-', 'F468', lambda sid: 't484-vado-s4a4', seeds)
    save(d); print(','.join(presets))

def gen_ordtope485(seeds=30):
    """F469 (O7): ¿acortar la espera (no quitarla) baja el pico de flanquear? Copia de gen_ordespejo479 con brazos base,
    nodelay (+ord:nodelay), cap10 (+ord:delaycap:10), cap20 (+ord:delaycap:20), stag10 (+ord:stagger:10); ord:keep en
    los no base como en F463. AVANZAR y FLANQUEAR. Filas t485-rr100-<i>-<brazo>. Preset t485-ord-tope, 4 min, n = 30,
    sin mods, seed 59000 pareada. Java solo-sim (SlotQueue.simDelayCap / simStagger)."""
    d = load()
    rows = ()
    for ins in ('AVANZAR', 'FLANQUEAR'):
        tags = [f'instruction:{ins}', 'instructionAt:10', 'ordResp', 'nostuck', 'refuge:24']
        for arm, extra in (('base', []), ('nodelay', ['ord:nodelay', 'ord:keep']),
                           ('cap10', ['ord:delaycap:10', 'ord:keep']), ('cap20', ['ord:delaycap:20', 'ord:keep']),
                           ('stag10', ['ord:stagger:10', 'ord:keep'])):
            rows += ((f't485-rr100-{ins.lower()}-{arm}', 't353-rr100', {'tags': tags + extra}),)
    presets = _copies(d, rows, 't485-', 'F469', lambda sid: 't485-ord-tope', seeds)
    save(d); print(','.join(presets))

def gen_vado486(seeds=30):
    """F470 (O7): terreno 4, 2.ª semilla de F468. Copia exacta de gen_vado484 con solo dos filas (sin rio-libre):
    t486-rio-mantiene, t486-llano-mantiene. Preset t486-vado-s4a4-2, 4 min, n = 30, sin mods, seed 59200 pareada.
    Sin Java."""
    d = load()
    base = 't146-altura-vind-flat-hold'
    drop = ('instruction:', 'instructionAt:', 'family:')
    hold = ['instruction:MANTENER_LINEA', 'instructionAt:0', 'family:terreno']
    kit = 'mix:shield=4,archer=4'
    rows = (('t486-rio-mantiene', base, {'terrain': 'river', 'role': kit, 'red': 40, 'dropTags': drop, 'tags': hold, 'minutes': 4}),
            ('t486-llano-mantiene', base, {'terrain': 'flat', 'role': kit, 'red': 40, 'dropTags': drop, 'tags': hold, 'minutes': 4}))
    presets = _copies(d, rows, 't486-', 'F470', lambda sid: 't486-vado-s4a4-2', seeds)
    save(d); print(','.join(presets))

def gen_cabgrupo487(seeds=30):
    """F471 (O4): ablación de la capa de grupo montada. Copia de la fila t329-p112-cab de gen_cabdura329
    (t79-p48-cab-escudos, red 112) con tres brazos que solo añaden etiqueta al azul: t487-full (nada), t487-indiv
    (off:group), t487-nofire (off:group:fire). Preset t487-cab-grupo, n = 30, mods=bestiario, seed 59400 pareada.
    Sin Java."""
    d = load()
    rows = tuple((f't487-{arm}', 't79-p48-cab-escudos', dict({'red': 112}, **({'tags': [t]} if t else {})))
                 for arm, t in (('full', None), ('indiv', 'off:group'), ('nofire', 'off:group:fire')))
    presets = _copies(d, rows, 't487-', 'F471', lambda sid: 't487-cab-grupo', seeds)
    save(d); print(','.join(presets))

def gen_vado488(seeds=30):
    """F472 (O7): terreno 5, ¿paga la capa de grupo en el vado? Copia de gen_vado486 con cuatro filas; solo cambia
    la etiqueta del azul: t488-rio-full / t488-rio-indiv (off:group) / t488-llano-full / t488-llano-indiv (off:group),
    misma etiqueta off:group que F471. Preset t488-vado-grupo, 4 min, n = 30, sin mods, seed 59600 pareada. Sin Java."""
    d = load()
    base = 't146-altura-vind-flat-hold'
    drop = ('instruction:', 'instructionAt:', 'family:')
    hold = ['instruction:MANTENER_LINEA', 'instructionAt:0', 'family:terreno']
    kit = 'mix:shield=4,archer=4'
    rows = tuple((f't488-{name}-{arm}', base, {'terrain': terr, 'role': kit, 'red': 40, 'dropTags': drop,
                                               'tags': hold + extra, 'minutes': 4})
                 for name, terr in (('rio', 'river'), ('llano', 'flat'))
                 for arm, extra in (('full', []), ('indiv', ['off:group'])))
    presets = _copies(d, rows, 't488-', 'F472', lambda sid: 't488-vado-grupo', seeds)
    save(d); print(','.join(presets))

def gen_cabgrupo489(seeds=30):
    """F473 (O4): 2.ª semilla de F471. Copia exacta de gen_cabgrupo487; solo cambian los nombres de fila: t489-full,
    t489-indiv (off:group), t489-nofire (off:group:fire). Preset t489-cab-grupo-2, n = 30, mods=bestiario, seed 59800
    pareada. Sin Java."""
    d = load()
    rows = tuple((f't489-{arm}', 't79-p48-cab-escudos', dict({'red': 112}, **({'tags': [t]} if t else {})))
                 for arm, t in (('full', None), ('indiv', 'off:group'), ('nofire', 'off:group:fire')))
    presets = _copies(d, rows, 't489-', 'F473', lambda sid: 't489-cab-grupo-2', seeds)
    save(d); print(','.join(presets))

def gen_vado490(seeds=30):
    """F474 (O7): terreno 6, 2.ª semilla de F472 con segundos como principal. Copia exacta de gen_vado488; solo cambian
    los nombres de fila: t490-rio-full / t490-rio-indiv / t490-llano-full / t490-llano-indiv. Preset t490-vado-grupo-2,
    4 min, n = 30, sin mods, seed 60000 pareada. Sin Java."""
    d = load()
    base = 't146-altura-vind-flat-hold'
    drop = ('instruction:', 'instructionAt:', 'family:')
    hold = ['instruction:MANTENER_LINEA', 'instructionAt:0', 'family:terreno']
    kit = 'mix:shield=4,archer=4'
    rows = tuple((f't490-{name}-{arm}', base, {'terrain': terr, 'role': kit, 'red': 40, 'dropTags': drop,
                                               'tags': hold + extra, 'minutes': 4})
                 for name, terr in (('rio', 'river'), ('llano', 'flat'))
                 for arm, extra in (('full', []), ('indiv', ['off:group'])))
    presets = _copies(d, rows, 't490-', 'F474', lambda sid: 't490-vado-grupo-2', seeds)
    save(d); print(','.join(presets))

def _check_copias(d, pares, ficha):
    """F475/F476: cada fila nueva debe ser igual a su base salvo id/note; si no, no se guarda nada."""
    by = {s['id']: s for s in d['scenarios']}
    for sid, base in pares:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = {k: v for k, v in by[base].items() if k not in ('id', 'note')}
        if a != b:
            raise SystemExit(f'{ficha}: {sid} difiere de {base}; no se guarda nada')

def gen_replica491(seeds=30):
    """F475 (O9): réplica de 600 con dos palancas y ancla 500. Copias exactas de t459-600-lod2ttl y t459-500-lod2ttl;
    solo cambian id/note: t491-600-lod2ttl, t491-500-lod2ttl. Preset t491-replica-600, n = 30, 3 min, sin mods,
    seed 60200 pareada. Sin Java."""
    d = load()
    pares = (('t491-600-lod2ttl', 't459-600-lod2ttl'), ('t491-500-lod2ttl', 't459-500-lod2ttl'))
    presets = _copies(d, tuple((a, b, {}) for a, b in pares), 't491-', 'F475', lambda sid: 't491-replica-600', seeds)
    _check_copias(d, pares, 'F475')
    save(d); print(','.join(presets))

def gen_vado492(seeds=30):
    """F476 (O7): terreno 7, 3.ª semilla del vado. Copias exactas de las filas t490 (gen_vado490); solo cambian
    id/note: t492-rio-full / t492-rio-indiv / t492-llano-full / t492-llano-indiv. Preset t492-vado-grupo-3, 4 min,
    n = 30, sin mods, seed 60400 pareada. Sin Java."""
    d = load()
    pares = tuple((f't492-{n}-{a}', f't490-{n}-{a}') for n in ('rio', 'llano') for a in ('full', 'indiv'))
    presets = _copies(d, tuple((a, b, {}) for a, b in pares), 't492-', 'F476', lambda sid: 't492-vado-grupo-3', seeds)
    _check_copias(d, pares, 'F476')
    save(d); print(','.join(presets))

def _check_piezas(d, filas, ficha):
    """F477/F478: cada fila = su base salvo id/note y las etiquetas añadidas (al final); si no, no se guarda nada."""
    by = {s['id']: s for s in d['scenarios']}
    for sid, base, extra in filas:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = json.loads(json.dumps({k: v for k, v in by[base].items() if k not in ('id', 'note')}))
        b['tags'] = b['tags'] + list(extra)
        if a != b:
            raise SystemExit(f'{ficha}: {sid} difiere de {base} + {extra}; no se guarda nada')

def gen_vado494(seeds=30):
    """F477 (O7): terreno 6, ¿qué pieza del grupo acorta el río? Copias de t488-rio-full (gen_vado488: base
    t146-altura-vind-flat-hold, kit s4a4, red 40, MANTENER_LINEA, 4 min) cambiando solo la etiqueta del azul:
    t494-rio-full / -indiv (off:group) / -nofire (off:group:fire) / -notarget (off:group:target) / -noform
    (off:group:form). Preset t494-vado-piezas, n = 30, sin mods, seed 60600 pareada. Sin Java."""
    d = load()
    arms = (('full', []), ('indiv', ['off:group']), ('nofire', ['off:group:fire']),
            ('notarget', ['off:group:target']), ('noform', ['off:group:form']))
    filas = tuple((f't494-rio-{arm}', 't488-rio-full', extra) for arm, extra in arms)
    presets = _copies(d, tuple((a, b, {'tags': e} if e else {}) for a, b, e in filas), 't494-', 'F477',
                      lambda sid: 't494-vado-piezas', seeds)
    _check_piezas(d, filas, 'F477')
    save(d); print(','.join(presets))

def gen_piezas495(seeds=30):
    """F478 (O7): espejo cuerpo a cuerpo 32 contra 32, ¿qué pieza vale el +24 pp? Copias de t437-c32-s32 (azul
    completo, off:group:red) y t437-s32-c32 (rojo completo, off:group) (gen_equivale437: base t169-gvg-espejo-8,
    off:lowRetreat + melee:sync, 3 min) con la pieza P apagada en el lado completo: t495-c32-s32-P (off:group:P) y
    t495-s32-c32-P (off:group:red:P), P = full (nada) / nofire / notarget / noform. Preset t495-gvg-piezas, 8 filas,
    n = 30, sin mods, seed 60800 pareada. Sin Java."""
    d = load()
    arms = (('full', None), ('nofire', 'fire'), ('notarget', 'target'), ('noform', 'form'))
    filas = []
    for arm, p in arms:
        filas += [(f't495-c32-s32-{arm}', 't437-c32-s32', [f'off:group:{p}'] if p else []),
                  (f't495-s32-c32-{arm}', 't437-s32-c32', [f'off:group:red:{p}'] if p else [])]
    filas = tuple(filas)
    presets = _copies(d, tuple((a, b, {'tags': e} if e else {}) for a, b, e in filas), 't495-', 'F478',
                      lambda sid: 't495-gvg-piezas', seeds)
    _check_piezas(d, filas, 'F478')
    save(d); print(','.join(presets))

def gen_volea496(seeds=30):
    """F480 (O2): el tope de voleas por reloj de pared. Copias exactas de t404-e4a4, t404-s4a4 (O2 duro, 32 Pax) y
    t428-juego (16 Pax), cada una sin (control) y con volley:gameTime (tope por segundo de juego, Java solo-sim).
    6 filas, preset t496-volea-reloj, n = 30, minutes 3, mods bestiario, seed 61500 pareada."""
    d = load()
    rows = []
    for name, base in (('e4a4', 't404-e4a4'), ('s4a4', 't404-s4a4'), ('juego', 't428-juego')):
        rows += [(f't496-{name}', base, {}), (f't496-{name}-reloj', base, {'tags': ['volley:gameTime']})]
    presets = _copies(d, tuple(rows), 't496-', 'F480', lambda sid: 't496-volea-reloj', seeds)
    for p in presets.values():
        p['minutes'] = 3
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, base, ch in rows:  # control del generador: fila = base + etiqueta
        a, b = dict(by[sid]), dict(by[base])
        ta, tb = a.pop('tags'), b.pop('tags')
        a.pop('id'); b.pop('id'); a.pop('note', None); b.pop('note', None)
        assert a == b and ta == tb + list(ch.get('tags', ())), sid
    save(d); print(','.join(presets))

def gen_cabpiezas497(seeds=30):
    """F481 (O4): caballería, ¿qué pieza del grupo da el resto (no fuego)? Copias de t489-full (gen_cabgrupo489: base
    t79-p48-cab-escudos, red 112, montados) cambiando solo la etiqueta del azul: t497-full / -indiv (off:group) /
    -nofire (off:group:fire) / -notarget (off:group:target) / -noform (off:group:form). Preset t497-cab-piezas,
    n = 30, mods=bestiario, seed 61700 pareada. Sin Java."""
    d = load()
    arms = (('full', []), ('indiv', ['off:group']), ('nofire', ['off:group:fire']),
            ('notarget', ['off:group:target']), ('noform', ['off:group:form']))
    filas = tuple((f't497-{arm}', 't489-full', extra) for arm, extra in arms)
    presets = _copies(d, tuple((a, b, {'tags': e} if e else {}) for a, b, e in filas), 't497-', 'F481',
                      lambda sid: 't497-cab-piezas', seeds)
    _check_piezas(d, filas, 'F481')
    save(d); print(','.join(presets))

def gen_cabpiezas506(seeds=30):
    """F493 (O4): 2.ª semilla de F481 solo con full / notarget / noform. Copias exactas de t497-full,
    t497-notarget, t497-noform (mismas etiquetas, base t489-full); solo cambia el id. Preset t506-cab-piezas-2,
    3 min, n = 30, mods=bestiario como F481, seed 63300 pareada. Sin Java."""
    d = load()
    filas = tuple((f't506-{arm}', f't497-{arm}', []) for arm in ('full', 'notarget', 'noform'))
    presets = _copies(d, tuple((a, b, {}) for a, b, _ in filas), 't506-', 'F493',
                      lambda sid: 't506-cab-piezas-2', seeds)
    for p in presets.values():
        p['minutes'] = 3
    _check_piezas(d, filas, 'F493')
    save(d); print(','.join(presets))

def gen_vado498(seeds=30):
    """F482 (O7): terreno 6, 2.ª semilla de F477. Copia exacta de gen_vado494 (copias de t488-rio-full); solo cambian
    los nombres de fila: t498-rio-full / -indiv / -nofire / -notarget / -noform. Preset t498-vado-piezas-2, n = 30,
    sin mods, seed 61900 pareada. Sin Java."""
    d = load()
    arms = (('full', []), ('indiv', ['off:group']), ('nofire', ['off:group:fire']),
            ('notarget', ['off:group:target']), ('noform', ['off:group:form']))
    filas = tuple((f't498-rio-{arm}', 't488-rio-full', extra) for arm, extra in arms)
    presets = _copies(d, tuple((a, b, {'tags': e} if e else {}) for a, b, e in filas), 't498-', 'F482',
                      lambda sid: 't498-vado-piezas-2', seeds)
    _check_piezas(d, filas, 'F482')
    save(d); print(','.join(presets))

def gen_volea499(seeds=30):
    """F484 (O2): 2.ª semilla de F480. Copia exacta de gen_volea496 (t404-e4a4, t404-s4a4, t428-juego, sin / con
    volley:gameTime); solo cambian los nombres: t499-*, preset t499-volea-reloj-2. 6 filas, n = 30, minutes 3,
    mods bestiario, seed 62100 pareada. Sin Java."""
    d = load()
    rows = []
    for name, base in (('e4a4', 't404-e4a4'), ('s4a4', 't404-s4a4'), ('juego', 't428-juego')):
        rows += [(f't499-{name}', base, {}), (f't499-{name}-reloj', base, {'tags': ['volley:gameTime']})]
    presets = _copies(d, tuple(rows), 't499-', 'F484', lambda sid: 't499-volea-reloj-2', seeds)
    for p in presets.values():
        p['minutes'] = 3
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, base, ch in rows:  # control del generador: fila = base + etiqueta, y fila t499 = fila t496 salvo id/nota
        a, b = dict(by[sid]), dict(by[base])
        ta, tb = a.pop('tags'), b.pop('tags')
        a.pop('id'); b.pop('id'); a.pop('note', None); b.pop('note', None)
        assert a == b and ta == tb + list(ch.get('tags', ())), sid
        old = sid.replace('t499-', 't496-')
        if old in by:
            c = dict(by[old]); tc = c.pop('tags'); c.pop('id'); c.pop('note', None)
            assert c == a and tc == ta, sid
    save(d); print(','.join(presets))

def gen_anillo503(seeds=30):
    """F489 (O4): anillo de hostigamiento (indicación 24, círculo cántabro). 8 arqueros montados (mix:archer@m=8),
    filas pareadas kite (rider:kite, el juego) / ring (rider:ring, Java solo-sim) en tres contextos: C1 vind80 = copia
    de t52-escape-vindicadores80-cab-pelear (80 vindicadores, arena 160, 2 min); C2 pax32 = copia de
    t50-caballo-pax32-arqueros-1-sinarmadura (32 Pax, 3 min; kite hoy ~65 % vivos); C3 gvmelee = copia de
    t169-gvg-espejo-8 con rojo role melee (8 guardias GV a pie con espada, 3 min). Filas t503-<ctx>-<brazo>, preset
    t503-anillo, n = 30, mods bestiario, seed 63100 pareada."""
    d = load()
    ctx = (('vind80', 't52-escape-vindicadores80-cab-pelear', {}),
           ('pax32', 't50-caballo-pax32-arqueros-1-sinarmadura', {}),
           ('gvmelee', 't169-gvg-espejo-8', {'redSpec': {'role': 'melee'}}))
    rows = []
    for name, base, extra in ctx:
        for arm in ('kite', 'ring'):
            rows.append((f't503-{name}-{arm}', base, dict(extra, role='mix:archer@m=8', tags=[f'rider:{arm}'])))
    presets = _copies(d, tuple(rows), 't503-', 'F489', lambda sid: 't503-anillo', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, base, ch in rows:  # control: fila = base + rol + etiqueta (+ rojo melee en C3)
        a, b = json.loads(json.dumps(by[sid])), json.loads(json.dumps(by[base]))
        for x in (a, b):
            x.pop('id'); x.pop('note', None)
        b['tags'] = b['tags'] + ch['tags']
        b['blue']['role'] = ch['role']
        b['red'].update(ch.get('redSpec', {}))
        assert a == b, sid
        assert sum(t.startswith('rider:') for t in a['tags']) == 1, sid
    save(d); print(','.join(presets))

def gen_anillo603(seeds=30):
    """F603 (O4): anillo con parada para disparar (indicación 24, círculo cántabro). Copia de gen_anillo503 con dos
    contextos (C1 vind80, C2 pax32; C3 fuera, estaba en el techo) y tres brazos: kite (el juego) / ring (F489) /
    ringStop (Java solo-sim: parada 40 ticks + paso de giro 20 ticks dentro de la banda). 8 arqueros montados
    (mix:archer@m=8). Filas t603-<ctx>-<brazo>, preset t603-anillo2, n = 30, mods bestiario, seed 83800 pareada."""
    d = load()
    ctx = (('vind80', 't52-escape-vindicadores80-cab-pelear', {}),
           ('pax32', 't50-caballo-pax32-arqueros-1-sinarmadura', {}))
    rows = []
    for name, base, extra in ctx:
        for arm in ('kite', 'ring', 'ringStop'):
            rows.append((f't603-{name}-{arm}', base, dict(extra, role='mix:archer@m=8', tags=[f'rider:{arm}'])))
    presets = _copies(d, tuple(rows), 't603-', 'F603', lambda sid: 't603-anillo2', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, base, ch in rows:  # control: fila = base + rol + etiqueta
        a, b = json.loads(json.dumps(by[sid])), json.loads(json.dumps(by[base]))
        for x in (a, b):
            x.pop('id'); x.pop('note', None)
        b['tags'] = b['tags'] + ch['tags']
        b['blue']['role'] = ch['role']
        assert a == b, sid
        assert sum(t.startswith('rider:') for t in a['tags']) == 1, sid
    save(d); print(','.join(presets))

CADENA486 = 'AVANZAR@10,MANTENER_LINEA@25,RETIRARSE@40,AVANZAR@55,MANTENER_LINEA@70'

def gen_cadena486(seeds=20):
    """F486 (O7): cadena de 5 órdenes al mismo bando azul (ordChain, Java solo-sim de medida). Mixto mitad escudos mitad
    arcos, hierro, rango 1, off:morale (como el laboratorio de órdenes t353 / F235), refuge:24, nostuck. calma = sin
    rojo (fullTime, como t258-place-nada); pelea = olas de zombis sin pausa (waves:50, wavePause:0: siempre hay rojos).
    Filas t500-calma-16 / -64, t500-pelea-16 / -64. Preset t500-cadena, 2 min, n = 20, sin mods, seed 62700 pareada."""
    d = load()
    base_tags = ['off:morale', 'nostuck', 'refuge:24', f'ordChain:{CADENA486}', 'family:cadena']
    new, presets = [], {}
    for kind in ('calma', 'pelea'):
        for n in (16, 64):
            sid = f't500-{kind}-{n}'
            blue = {'kind': 'guard', 'count': n, 'role': f'mix:shield={n // 2},archer={n // 2}', 'rank': 1}
            if kind == 'calma':
                red, tags, dist = {'kind': 'guard', 'count': 0}, base_tags + ['fullTime'], 20
            else:
                w = 16 if n == 16 else 48
                red = {'kind': 'zombie', 'count': w, 'role': 'native', 'rank': 0, 'formation': 'LINE',
                       'fireMode': 'NORMAL', 'mounted': False}
                tags, dist = base_tags + ['waves:50', 'wavePause:0', 'waveKinds:zombie'], 30
            new.append({'id': sid, 'terrain': 'flat', 'distance': dist, 'position': 'front', 'minutes': 2,
                        'tags': tags, 'blue': blue, 'red': red,
                        'note': f'F486: cadena de 5 órdenes ({CADENA486}), {kind}, {n} azules'})
            presets.setdefault('t500-cadena', {'scenarios': [], 'seeds': seeds, 'minutes': 2})['scenarios'].append(sid)
    replace_round(d, 't500-', new, presets)
    save(d); print(','.join(presets))

def gen_ref488(seeds=30):
    """F488 (O7): la prueba de David. 15 diamante, rango 5, Rally completo contra 20 netherita, rango 0, off:group:red
    (solo individual). Copias de t376-c64-s70 (base de F409: azul completo, rojo off:group:red) con el ajedrezado aj de
    F409 en los dos bandos (aj(15) tiene 8 espadas y 7 arcos: 15 es impar). Se quita off:morale (la ficha: moral por
    defecto en los dos bandos); el resto de etiquetas de la base se queda. Material: tier:<mat> azul, redTier:netherite
    rojo (F491). Rango por bando: blue.rank / red.rank (el rojo hereda el del azul si no se pone: va explícito a 0).
    5 filas, preset t501-referencia, n = 30, minutes 3, sin mods, seed 62900. Sin Java (aparte de F491)."""
    d = load()
    base = 't376-c64-s70'
    aj15, aj20 = _mix(_aj_seq(15)), _mix(_aj_seq(20))
    _aj_check(15, _aj_seq(15)); _aj_check(20, _aj_seq(20))

    def row(sid, blue, red, tier, rank, extra=()):
        return (sid, base, {'dropTags': ['off:morale'], 'tags': [f'tier:{tier}', 'redTier:netherite', *extra],
                            'blue': blue, 'red': red, 'role': _mix(_aj_seq(blue)),
                            'redSpec': {'role': _mix(_aj_seq(red)), 'rank': 0}})
    rows = [row('t501-ref', 15, 20, 'diamond', 5),
            row('t501-sinvet', 15, 20, 'diamond', 0),
            row('t501-sincoord', 15, 20, 'diamond', 5, ('off:group',)),
            row('t501-mismo-material', 15, 20, 'netherite', 5),
            row('t501-mismo-numero', 15, 15, 'diamond', 5)]
    ranks = {r[0]: (5 if r[0] != 't501-sinvet' else 0) for r in rows}
    presets = _copies(d, tuple(rows), 't501-', 'F488', lambda sid: 't501-referencia', seeds)
    for sc in d['scenarios']:
        if sc['id'] in ranks:
            sc['blue']['rank'] = ranks[sc['id']]
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_ttl504(seeds=30):
    """F492 (O9): ¿el valor que va al juego (arrows:ttl:100) cumple a 400 igual que el 20? Copias exactas de
    t405-400-def (base de F406/F416) cambiando solo la etiqueta al final: t504-400-def (control), t504-400-ttl20,
    t504-400-ttl100. Preset t504-ttl-juego, 3 filas, n = 30, minutes 3, sin mods, seed 63100 pareada. Sin Java."""
    d = load()
    filas = (('t504-400-def', 't405-400-def', ()),
             ('t504-400-ttl20', 't405-400-def', ('arrows:ttl:20',)),
             ('t504-400-ttl100', 't405-400-def', ('arrows:ttl:100',)))
    presets = _copies(d, tuple((a, b, {'tags': list(e)} if e else {}) for a, b, e in filas), 't504-', 'F492',
                      lambda sid: 't504-ttl-juego', seeds)
    _check_piezas(d, filas, 'F492')
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_ttl508(seeds=30):
    """F501 (O9): escala de gen_ttl504 a 500 por bando. Copias exactas de t436-500-def (base de F416, maxSide:500)
    cambiando solo la etiqueta al final: t508-500-def (control), t508-500-ttl20, t508-500-ttl100. Prefijo
    t508-500- (t508- ya lo usa F495). Preset t508-ttl-500, 3 filas, n = 30, minutes 3, sin mods, seed 65100
    pareada. Sin Java."""
    d = load()
    filas = (('t508-500-def', 't436-500-def', ()),
             ('t508-500-ttl20', 't436-500-def', ('arrows:ttl:20',)),
             ('t508-500-ttl100', 't436-500-def', ('arrows:ttl:100',)))
    presets = _copies(d, tuple((a, b, {'tags': list(e)} if e else {}) for a, b, e in filas), 't508-500-', 'F501',
                      lambda sid: 't508-ttl-500', seeds)
    _check_piezas(d, filas, 'F501')
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_regpaq507(seeds=30):
    """F507 (O2): regresión con el paquete aprobado en #5 encendido. Copia de gen_regsync244 cambiando solo el prefijo
    y las etiquetas: por cada preset de tools/regresion.py un preset t507-<nombre> (t507-reg-*) con copias exactas
    t507-paq-<id> + standoff:stale, arrows:game, hold:firm, retreat:deaf. Semillas regresion.SEEDS, minutes 12.
    Prefijo de reemplazo t507-paq- (t507- ya lo usa F494: t507-sin/coord/espejo). Se compara con
    `python3 tools/regresion.py check t507-reg- t507-paq-`. Seed 66100, sin mods, los cuatro presets en una llamada."""
    d = load()
    paq = ['standoff:stale', 'arrows:game', 'hold:firm', 'retreat:deaf']
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    import regresion
    rows, reg_of = [], {}
    for name, group in regresion.SUITE.items():
        for sid, _ in group:
            rows.append((f't507-paq-{sid}', sid, {'tags': paq}))
            reg_of[f't507-paq-{sid}'] = 't507-' + name
    presets = _copies(d, rows, 't507-paq-', 'F507', lambda sid: reg_of[sid], seeds)
    _check_piezas(d, tuple((a, b, paq) for a, b, _ in rows), 'F507')
    for name in regresion.SUITE:
        presets['t507-' + name].update(seeds=regresion.SEEDS, minutes=12)
    save(d); print(','.join(presets))

def gen_regfresh520(seeds=30):
    """F520 (O7): regresión con ord:fresh y el paquete de #5 encendidos. Copia exacta de gen_regpaq507 cambiando solo
    el prefijo y las etiquetas: por cada preset de tools/regresion.py un preset t520-<nombre> (t520-reg-*) con copias
    exactas t520-frp-<id> + ord:fresh, standoff:stale, arrows:game, hold:firm, retreat:deaf. Semillas
    regresion.SEEDS, minutes 12. Prefijo t520- libre en scenarios.json. Se compara con
    `python3 tools/regresion.py check t520-reg- t520-frp-`. Seed 69700, sin mods, los cuatro presets en una llamada."""
    d = load()
    paq = ['ord:fresh', 'standoff:stale', 'arrows:game', 'hold:firm', 'retreat:deaf']
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    import regresion
    rows, reg_of = [], {}
    for name, group in regresion.SUITE.items():
        for sid, _ in group:
            rows.append((f't520-frp-{sid}', sid, {'tags': paq}))
            reg_of[f't520-frp-{sid}'] = 't520-' + name
    presets = _copies(d, rows, 't520-frp-', 'F520', lambda sid: reg_of[sid], seeds)
    _check_piezas(d, tuple((a, b, paq) for a, b, _ in rows), 'F520')
    for name in regresion.SUITE:
        presets['t520-' + name].update(seeds=regresion.SEEDS, minutes=12)
    save(d); print(','.join(presets))

def gen_regpaq535(seeds=30):
    """F535 (O7): regresión con el paquete de seis de #5 (el de F520 + outnum:hurt). Copia exacta de gen_regfresh520
    cambiando solo el prefijo y las etiquetas: por cada preset de tools/regresion.py un preset t535-<nombre> (t535-reg-*)
    con copias exactas t535-pqh-<id> + ord:fresh, standoff:stale, arrows:game, hold:firm, retreat:deaf, outnum:hurt.
    Semillas regresion.SEEDS, minutes 12. Prefijo t535- libre en scenarios.json. Se compara con
    `python3 tools/regresion.py check t535-reg- t535-pqh-`. Seed 73700, sin mods, los cuatro presets en una llamada."""
    d = load()
    paq = ['ord:fresh', 'standoff:stale', 'arrows:game', 'hold:firm', 'retreat:deaf', 'outnum:hurt']
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    import regresion
    rows, reg_of = [], {}
    for name, group in regresion.SUITE.items():
        for sid, _ in group:
            rows.append((f't535-pqh-{sid}', sid, {'tags': paq}))
            reg_of[f't535-pqh-{sid}'] = 't535-' + name
    presets = _copies(d, rows, 't535-pqh-', 'F535', lambda sid: reg_of[sid], seeds)
    _check_piezas(d, tuple((a, b, paq) for a, b, _ in rows), 'F535')
    for name in regresion.SUITE:
        presets['t535-' + name].update(seeds=regresion.SEEDS, minutes=12)
    save(d); print(','.join(presets))

def gen_vetprio522(seeds=30):
    """F522 (O7): ¿quitar el salto por prioridad (off:rankPriority) daña a los veteranos en la suite de regresión? Sobre
    gen_regfresh520: por cada fila de regresion.SUITE dos copias exactas con blue.rank = 5 (blueSpec): t522-r5-<id>
    (control) y t522-sp-<id> (+ off:rankPriority). Presets t522-<nombre de la suite> con las dos copias juntas.
    Semillas regresion.SEEDS, minutes 12. Prefijo t522- libre. Se compara con
    `python3 tools/regresion.py check t522-r5- t522-sp-`. Seed 70100, sin mods, todos los presets en una llamada."""
    d = load()
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    import regresion
    r5 = {'blueSpec': {'rank': 5}}
    sp = {'blueSpec': {'rank': 5}, 'tags': ['off:rankPriority']}
    rows, reg_of = [], {}
    for name, group in regresion.SUITE.items():
        for sid, _ in group:
            for arm, ch in (('r5', r5), ('sp', sp)):
                rows.append((f't522-{arm}-{sid}', sid, ch))
                reg_of[f't522-{arm}-{sid}'] = 't522-' + name
    presets = _copies(d, rows, 't522-', 'F522', lambda sid: reg_of[sid], seeds)
    by = {s['id']: s for s in d['scenarios']}
    for name, group in regresion.SUITE.items():
        for sid, _ in group:
            base = json.loads(json.dumps({k: v for k, v in by[sid].items() if k not in ('id', 'note')}))
            base['blue']['rank'] = 5
            a = {k: v for k, v in by[f't522-r5-{sid}'].items() if k not in ('id', 'note')}
            if a != base or 'off:rankPriority' in a['tags']:
                raise SystemExit(f'F522: t522-r5-{sid} difiere de {sid} con rango 5; no se guarda nada')
    _check_piezas(d, tuple((f't522-sp-{sid}', f't522-r5-{sid}', ['off:rankPriority'])
                           for g in regresion.SUITE.values() for sid, _ in g), 'F522')
    for name in regresion.SUITE:
        presets['t522-' + name].update(seeds=regresion.SEEDS, minutes=12)
    save(d); print(','.join(presets))

def gen_rankmele523(seeds=30):
    """F523 (O7): veteranos en cuerpo a cuerpo, ¿desde qué rango se hunden? Sobre gen_vetprio522 (blueSpec): 4 filas de
    la suite copiadas exactas (t5-final-zombie-mele-base, t5-final-skeleton-mele-base, t5-final-zombie-escudo-base,
    t11-skeleton-cab-base) con blue.rank = R, R = 1..5: t523-r{R}-<id>. Preset t523-rank-mele (20 filas), n = 30,
    minutes 12, sin mods, seed 70300 pareada. Prefijo t523- libre. Entre brazos solo cambia blue.rank. Sin Java."""
    d = load()
    if any(s['id'].startswith('t523-') for s in d['scenarios']) or any(k.startswith('t523-') for k in d['presets']):
        raise SystemExit('F523: prefijo t523- ocupado; no se guarda nada')
    bases = ('t5-final-zombie-mele-base', 't5-final-skeleton-mele-base', 't5-final-zombie-escudo-base',
             't11-skeleton-cab-base')
    rows = tuple((f't523-r{r}-{sid}', sid, {'blueSpec': {'rank': r}}) for r in range(1, 6) for sid in bases)
    presets = _copies(d, rows, 't523-', 'F523', lambda sid: 't523-rank-mele', seeds)
    by = {s['id']: s for s in d['scenarios']}
    for sid, base, ch in rows:
        b = json.loads(json.dumps({k: v for k, v in by[base].items() if k not in ('id', 'note')}))
        b['blue']['rank'] = ch['blueSpec']['rank']
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        if a != b:
            raise SystemExit(f'F523: {sid} difiere de {base} con rango {b["blue"]["rank"]}; no se guarda nada')
    presets['t523-rank-mele'].update(seeds=seeds, minutes=12)
    save(d); print(','.join(presets))

def gen_outnum524(seeds=30):
    """F524 (O7): veteranos en cuerpo a cuerpo, ¿es la retirada OUTNUMBERED de AdvancedCore? Sobre gen_rankmele523:
    las mismas 4 bases x brazos r1 (blue.rank 1), r5 (blue.rank 5), r5o (blue.rank 5 + off:outnumbered):
    t524-<brazo>-<id>. Preset t524-outnum (12 filas), n = 30, minutes 12, sin mods, seed 70500 pareada. Prefijo t524-
    libre. Entre r5 y r5o solo cambia la etiqueta; entre r1 y r5 solo blue.rank. Sin Java."""
    d = load()
    if any(s['id'].startswith('t524-') for s in d['scenarios']) or any(k.startswith('t524-') for k in d['presets']):
        raise SystemExit('F524: prefijo t524- ocupado; no se guarda nada')
    bases = ('t5-final-zombie-mele-base', 't5-final-skeleton-mele-base', 't5-final-zombie-escudo-base',
             't11-skeleton-cab-base')
    arms = (('r1', 1, []), ('r5', 5, []), ('r5o', 5, ['off:outnumbered']))
    rows = tuple((f't524-{arm}-{sid}', sid, dict({'blueSpec': {'rank': r}}, **({'tags': t} if t else {})))
                 for arm, r, t in arms for sid in bases)
    presets = _copies(d, rows, 't524-', 'F524', lambda sid: 't524-outnum', seeds)
    by = {s['id']: s for s in d['scenarios']}
    for sid, base, ch in rows:
        b = json.loads(json.dumps({k: v for k, v in by[base].items() if k not in ('id', 'note')}))
        b['blue']['rank'] = ch['blueSpec']['rank']
        b['tags'] = b['tags'] + list(ch.get('tags', ()))
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        if a != b:
            raise SystemExit(f'F524: {sid} difiere de {base} con rango {b["blue"]["rank"]}; no se guarda nada')
    for sid in bases:
        r1, r5, r5o = (by[f't524-{a}-{sid}'] for a in ('r1', 'r5', 'r5o'))
        if 'off:outnumbered' in r5['tags'] or 'off:outnumbered' in r1['tags']:
            raise SystemExit(f'F524: {sid} ya trae off:outnumbered; no se guarda nada')
        x5 = {k: v for k, v in r5.items() if k not in ('id', 'note')}
        x5o = {k: v for k, v in r5o.items() if k not in ('id', 'note')}
        if dict(x5o, tags=[t for t in x5o['tags'] if t != 'off:outnumbered']) != x5:
            raise SystemExit(f'F524: r5o y r5 de {sid} difieren en algo más que la etiqueta; no se guarda nada')
        x1 = json.loads(json.dumps({k: v for k, v in r1.items() if k not in ('id', 'note')}))
        x1['blue']['rank'] = 5
        if x1 != x5:
            raise SystemExit(f'F524: r1 y r5 de {sid} difieren en algo más que blue.rank; no se guarda nada')
    presets['t524-outnum'].update(seeds=seeds, minutes=12)
    save(d); print(','.join(presets))

def gen_outnum525(seeds=30):
    """F525 (O7): arreglo del paso 4 de AdvancedCore. Sobre gen_outnum524: las mismas 4 bases x brazos r5 (blue.rank 5),
    r5o (+ off:outnumbered, techo), r5h (+ outnum:hurt: además salud < 0,5), r5a (+ outnum:alone: además sin aliados
    cerca): t525-<brazo>-<id>. Preset t525-outnum-fix (16 filas), n = 30, minutes 12, sin mods, seed 70700 pareada.
    Prefijo t525- libre. Entre brazos solo cambia la etiqueta (Java solo-sim F525)."""
    d = load()
    if any(s['id'].startswith('t525-') for s in d['scenarios']) or any(k.startswith('t525-') for k in d['presets']):
        raise SystemExit('F525: prefijo t525- ocupado; no se guarda nada')
    bases = ('t5-final-zombie-mele-base', 't5-final-skeleton-mele-base', 't5-final-zombie-escudo-base',
             't11-skeleton-cab-base')
    arms = (('r5', []), ('r5o', ['off:outnumbered']), ('r5h', ['outnum:hurt']), ('r5a', ['outnum:alone']))
    rows = tuple((f't525-{arm}-{sid}', sid, dict({'blueSpec': {'rank': 5}}, **({'tags': t} if t else {})))
                 for arm, t in arms for sid in bases)
    presets = _copies(d, rows, 't525-', 'F525', lambda sid: 't525-outnum-fix', seeds)
    by = {s['id']: s for s in d['scenarios']}
    nuevas = ('off:outnumbered', 'outnum:hurt', 'outnum:alone')
    for sid, base, ch in rows:
        if any(t in by[base]['tags'] for t in nuevas):
            raise SystemExit(f'F525: {base} ya trae una etiqueta del paso 4; no se guarda nada')
        b = json.loads(json.dumps({k: v for k, v in by[base].items() if k not in ('id', 'note')}))
        b['blue']['rank'] = 5
        b['tags'] = b['tags'] + list(ch.get('tags', ()))
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        if a != b:
            raise SystemExit(f'F525: {sid} difiere de {base} con rango 5 + su etiqueta; no se guarda nada')
    for sid in bases:
        x5 = {k: v for k, v in by[f't525-r5-{sid}'].items() if k not in ('id', 'note')}
        for arm, t in arms[1:]:
            xa = {k: v for k, v in by[f't525-{arm}-{sid}'].items() if k not in ('id', 'note')}
            if dict(xa, tags=[g for g in xa['tags'] if g not in t]) != x5:
                raise SystemExit(f'F525: {arm} y r5 de {sid} difieren en algo más que la etiqueta; no se guarda nada')
    presets['t525-outnum-fix'].update(seeds=seeds, minutes=12)
    save(d); print(','.join(presets))

def gen_outnum526(seeds=30):
    """F526 (O7): 2.º lote de outnum:hurt (otra semilla) y filas a distancia. Copia de gen_outnum525 con brazos r5
    (blue.rank 5), r5o (+ off:outnumbered, techo), r5h (+ outnum:hurt) -- sin r5a -- y 8 bases: las 4 de F525 + 4 nuevas
    (zombie-arco, skeleton-arco, zombie-linea, creeper-mele): t526-<brazo>-<id>. Preset t526-outnum-2 (24 filas),
    n = 30, minutes 12, sin mods, seed 71100 pareada. Prefijo t526- libre. Entre brazos solo cambia la etiqueta. Sin Java."""
    d = load()
    if any(s['id'].startswith('t526-') for s in d['scenarios']) or any(k.startswith('t526-') for k in d['presets']):
        raise SystemExit('F526: prefijo t526- ocupado; no se guarda nada')
    bases = ('t5-final-zombie-mele-base', 't5-final-skeleton-mele-base', 't5-final-zombie-escudo-base',
             't11-skeleton-cab-base', 't5-final-zombie-arco-base', 't5-final-skeleton-arco-base',
             't5-final-zombie-linea-base', 't5-final-creeper-mele-base')
    arms = (('r5', []), ('r5o', ['off:outnumbered']), ('r5h', ['outnum:hurt']))
    by0 = {s['id']: s for s in d['scenarios']}
    nuevas = ('off:outnumbered', 'outnum:hurt', 'outnum:alone')
    for base in bases:
        if any(t in by0[base]['tags'] for t in nuevas):
            raise SystemExit(f'F526: {base} ya trae una etiqueta del paso 4; no se guarda nada')
    rows = tuple((f't526-{arm}-{sid}', sid, dict({'blueSpec': {'rank': 5}}, **({'tags': t} if t else {})))
                 for arm, t in arms for sid in bases)
    presets = _copies(d, rows, 't526-', 'F526', lambda sid: 't526-outnum-2', seeds)
    by = {s['id']: s for s in d['scenarios']}
    for sid, base, ch in rows:
        b = json.loads(json.dumps({k: v for k, v in by[base].items() if k not in ('id', 'note')}))
        b['blue']['rank'] = 5
        b['tags'] = b['tags'] + list(ch.get('tags', ()))
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        if a != b:
            raise SystemExit(f'F526: {sid} difiere de {base} con rango 5 + su etiqueta; no se guarda nada')
    for sid in bases:
        x5 = {k: v for k, v in by[f't526-r5-{sid}'].items() if k not in ('id', 'note')}
        for arm, t in arms[1:]:
            xa = {k: v for k, v in by[f't526-{arm}-{sid}'].items() if k not in ('id', 'note')}
            if dict(xa, tags=[g for g in xa['tags'] if g not in t]) != x5:
                raise SystemExit(f'F526: {arm} y r5 de {sid} difieren en algo más que la etiqueta; no se guarda nada')
    presets['t526-outnum-2'].update(seeds=seeds, minutes=12)
    save(d); print(','.join(presets))

def gen_vet527(seeds=30):
    """F527 (O2, O4): veteranos de rango 5 en la aldea y en la caballería, ¿les cuesta la retirada OUTNUMBERED? Copias
    exactas de t110-aldea-juego-sincob (aldea, 3 min) y t506-full (caballería, 3 min), ambas con blue.rank 1 en la
    base, que pasa a 5 en los tres brazos: r5 (nada más), r5o (+ off:outnumbered, techo), r5h (+ outnum:hurt).
    Filas t527-{aldea,cab}-{r5,r5o,r5h}; presets t527-vet-aldea y t527-vet-cab (mods=bestiario). 6 filas, n = 30,
    seed 71500 pareada. Entre brazos solo cambia la etiqueta. Sin Java."""
    d = load()
    if any(s['id'].startswith('t527-') for s in d['scenarios']) or any(k.startswith('t527-') for k in d['presets']):
        raise SystemExit('F527: prefijo t527- ocupado; no se guarda nada')
    bases = (('aldea', 't110-aldea-juego-sincob'), ('cab', 't506-full'))
    arms = (('r5', []), ('r5o', ['off:outnumbered']), ('r5h', ['outnum:hurt']))
    by0 = {s['id']: s for s in d['scenarios']}
    for _, base in bases:
        if any(t == 'off:outnumbered' or t.startswith('outnum:') for t in by0[base]['tags']):
            raise SystemExit(f'F527: {base} ya trae una etiqueta del paso 4; no se guarda nada')
    rows = tuple((f't527-{sn}-{arm}', base, dict({'blueSpec': {'rank': 5}}, **({'tags': t} if t else {})))
                 for sn, base in bases for arm, t in arms)
    presets = _copies(d, rows, 't527-', 'F527', lambda sid: 't527-vet-' + sid.split('-')[1], seeds)
    by = {s['id']: s for s in d['scenarios']}
    for sid, base, ch in rows:
        b = json.loads(json.dumps({k: v for k, v in by[base].items() if k not in ('id', 'note')}))
        b['blue']['rank'] = 5
        b['tags'] = b['tags'] + list(ch.get('tags', ()))
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        if a != b:
            raise SystemExit(f'F527: {sid} difiere de {base} con rango 5 + su etiqueta; no se guarda nada')
    for sn, _ in bases:
        x5 = {k: v for k, v in by[f't527-{sn}-r5'].items() if k not in ('id', 'note')}
        for arm, t in arms[1:]:
            xa = {k: v for k, v in by[f't527-{sn}-{arm}'].items() if k not in ('id', 'note')}
            if dict(xa, tags=[g for g in xa['tags'] if g not in t]) != x5:
                raise SystemExit(f'F527: {arm} y r5 de {sn} difieren en algo más que la etiqueta; no se guarda nada')
    for k in ('t527-vet-aldea', 't527-vet-cab'):
        assert len(presets[k]['scenarios']) == 3 and presets[k]['minutes'] == 3, k
    save(d); print(','.join(presets))

def gen_paqctx508(seeds=30):
    """F508 (O2): el paquete de #5 en su contexto, ¿cada regla sigue actuando y pagando con las otras tres? Copias
    exactas de t335-b16-r4-base, t335-b100-r4-base, t286-pill-base (retreatRepath ya es true por defecto) y t324-e4a4
    x brazos def (sin etiquetas nuevas) · paq (standoff:stale, arrows:game, hold:firm, retreat:deaf, como F507).
    Prefijo t508-paq- (t508- ya lo usan F495/F501): presets t508-paq-sinmods (hold + ret-pill, sin mods) y
    t508-paq-aldea (e4a4, mods=bestiario). 8 filas, n = 30, seed 66500 pareada. Sin Java."""
    d = load()
    paq = ['standoff:stale', 'arrows:game', 'hold:firm', 'retreat:deaf']
    scen = (('hold-b16-r4', 't335-b16-r4-base'), ('hold-b100-r4', 't335-b100-r4-base'),
            ('ret-pill', 't286-pill-base'), ('e4a4', 't324-e4a4'))
    filas = tuple((f't508-paq-{sn}-{arm}', base, extra) for sn, base in scen for arm, extra in (('def', []), ('paq', paq)))
    presets = _copies(d, tuple((a, b, {'tags': list(e)} if e else {}) for a, b, e in filas), 't508-paq-', 'F508',
                      lambda sid: 't508-paq-aldea' if '-e4a4-' in sid else 't508-paq-sinmods', seeds)
    _check_piezas(d, filas, 'F508')
    save(d); print(','.join(presets))

def gen_paqfuera509(seeds=30):
    """F509 (O2): el paquete de #5 fuera de su contexto. Copias exactas de t110-aldea-juego-sincob, t332-ignis-a6 y
    t506-full x brazos def (sin etiquetas nuevas) · paq (standoff:stale, arrows:game, hold:firm, retreat:deaf, como
    F507/F508). Prefijo t509-paq- (t509- ya lo usan F496/F504; t509-paq- libre). Presets t509-paq-aldea (3 min),
    t509-paq-ignis (4 min), t509-paq-cab (3 min), los tres con mods=bestiario. 6 filas, n = 30, seed 66900 pareada.
    Sin Java."""
    d = load()
    paq = ['standoff:stale', 'arrows:game', 'hold:firm', 'retreat:deaf']
    scen = (('aldea', 't110-aldea-juego-sincob', 'aldea'), ('ignis-a6', 't332-ignis-a6', 'ignis'),
            ('cab', 't506-full', 'cab'))
    filas = tuple((f't509-paq-{sn}-{arm}', base, extra) for sn, base, _ in scen for arm, extra in (('def', []), ('paq', paq)))
    preset = {f't509-paq-{sn}-{arm}': f't509-paq-{pr}' for sn, _, pr in scen for arm in ('def', 'paq')}
    presets = _copies(d, tuple((a, b, {'tags': list(e)} if e else {}) for a, b, e in filas), 't509-paq-', 'F509',
                      lambda sid: preset[sid], seeds)
    _check_piezas(d, filas, 'F509')
    for k, m in (('t509-paq-aldea', 3), ('t509-paq-ignis', 4), ('t509-paq-cab', 3)):
        assert presets[k]['minutes'] == m, k
    save(d); print(','.join(presets))

def gen_paqfuera530(seeds=30):
    """F530 (O3/O1): el paquete de #5 en O3 (retirada a la casa) y O1 (armas en abierto). Copia de gen_paqfuera509:
    copias exactas de t97-casa, t97-pelear y t88-pax48 x brazos def (sin etiquetas nuevas) · paq (standoff:stale,
    arrows:game, hold:firm, retreat:deaf). Prefijo t530-paq-. Presets t530-paq-casa (2 min) y t530-paq-o1 (3 min),
    los dos con mods=bestiario. 6 filas, n = 30, seed 72300 pareada. Sin Java."""
    d = load()
    paq = ['standoff:stale', 'arrows:game', 'hold:firm', 'retreat:deaf']
    scen = (('casa', 't97-casa', 'casa'), ('pelear', 't97-pelear', 'casa'), ('pax48', 't88-pax48', 'o1'))
    filas = tuple((f't530-paq-{sn}-{arm}', base, extra) for sn, base, _ in scen for arm, extra in (('def', []), ('paq', paq)))
    preset = {f't530-paq-{sn}-{arm}': f't530-paq-{pr}' for sn, _, pr in scen for arm in ('def', 'paq')}
    presets = _copies(d, tuple((a, b, {'tags': list(e)} if e else {}) for a, b, e in filas), 't530-paq-', 'F530',
                      lambda sid: preset[sid], seeds)
    _check_piezas(d, filas, 'F530')
    for k, m in (('t530-paq-casa', 2), ('t530-paq-o1', 3)):
        assert presets[k]['minutes'] == m, k
    save(d); print(','.join(presets))

def gen_paqgvg533(seeds=30):
    """F533 (O7): el paquete de #5 en guardias contra guardias. Copia de gen_paqfuera530: copias exactas de
    t169-gvg-gv-8 y t169-gvg-gv-12 x brazos def (sin etiquetas nuevas) · paq (standoff:stale, arrows:game, hold:firm,
    retreat:deaf). Prefijo t533-paq- (t533- libre). Preset t533-paq-gvg, 3 min, sin mods. 4 filas, n = 30, seed 73100
    pareada. Sin Java."""
    d = load()
    paq = ['standoff:stale', 'arrows:game', 'hold:firm', 'retreat:deaf']
    by = {s['id']: s for s in d['scenarios']}
    for b in ('t169-gvg-gv-8', 't169-gvg-gv-12'):
        if set(paq) & set(by[b]['tags']):
            raise SystemExit(f'F533: {b} ya trae etiquetas del paquete; no se guarda nada')
    scen = (('gv8', 't169-gvg-gv-8'), ('gv12', 't169-gvg-gv-12'))
    filas = tuple((f't533-paq-{sn}-{arm}', base, extra) for sn, base in scen for arm, extra in (('def', []), ('paq', paq)))
    presets = _copies(d, tuple((a, b, {'tags': list(e)} if e else {}) for a, b, e in filas), 't533-paq-', 'F533',
                      lambda sid: 't533-paq-gvg', seeds)
    _check_piezas(d, filas, 'F533')
    assert presets['t533-paq-gvg']['minutes'] == 3 and len(presets['t533-paq-gvg']['scenarios']) == 4
    save(d); print(','.join(presets))

def gen_equivale540(seeds=30):
    """F540 (O7): la fila M = 36 de la equivalencia, con los defectos de hoy. Copia de gen_equivale327 cambiando solo
    los tamaños (32/36) y el prefijo t540-: completo 32 contra M en azul (off:group:red) y en rojo (off:group). Preset
    t540-equivale, 4 filas, n = 30, minutes 3, sin mods, seed 74500 pareada. Sin Java."""
    d = load()
    base, nr = 't169-gvg-espejo-8', ['off:lowRetreat', 'melee:sync']
    rows = tuple((f't540-c32-s{m}', base, {'tags': nr + ['off:group:red'], 'blue': 32, 'red': m}) for m in (32, 36))
    rows += tuple((f't540-s{m}-c32', base, {'tags': nr + ['off:group'], 'blue': m, 'red': 32}) for m in (32, 36))
    presets = _copies(d, rows, 't540-', 'F540', lambda sid: 't540-equivale', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t540-'):
            sc['minutes'] = 3
    # entre filas solo cambian tamaños y off:group*
    by = {s['id']: s for s in d['scenarios']}
    def _core(sc):
        c = json.loads(json.dumps({k: v for k, v in sc.items() if k not in ('id', 'note')}))
        c['blue'].pop('count', None); c['red'].pop('count', None)
        c['tags'] = [t for t in c['tags'] if not t.startswith('off:group')]
        return c
    ids = [r[0] for r in rows]
    for sid in ids[1:]:
        if _core(by[sid]) != _core(by[ids[0]]):
            raise SystemExit(f'F540: {sid} difiere de {ids[0]} en algo más que tamaños y off:group*; no se guarda nada')
    for sid, _, ch in rows:
        sc = by[sid]
        assert (sc['blue']['count'], sc['red']['count']) == (ch['blue'], ch['red']), sid
        assert sc['tags'][-3:] == ch['tags'] and sc['minutes'] == 3, sid
    assert presets['t540-equivale']['minutes'] == 3 and len(presets['t540-equivale']['scenarios']) == 4
    save(d); print(','.join(presets))

def gen_ttl505(seeds=30):
    """F505 (O9): escala de gen_ttl508 a 450 por bando. Copias exactas de t436-450-def (maxSide:450) cambiando
    solo la etiqueta al final: t505-450-def (control), t505-450-ttl20, t505-450-ttl100. Prefijo t505-450-.
    Preset t505-ttl-450, 3 filas, n = 30, minutes 3, sin mods, seed 65700 pareada. Sin Java."""
    d = load()
    filas = (('t505-450-def', 't436-450-def', ()),
             ('t505-450-ttl20', 't436-450-def', ('arrows:ttl:20',)),
             ('t505-450-ttl100', 't436-450-def', ('arrows:ttl:100',)))
    presets = _copies(d, tuple((a, b, {'tags': list(e)} if e else {}) for a, b, e in filas), 't505-450-', 'F505',
                      lambda sid: 't505-ttl-450', seeds)
    _check_piezas(d, filas, 'F505')
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_ttl518(seeds=30):
    """F518 (O9): ¿cumple 475 por bando con el bucle de flechas del juego? Como gen_flechas436 + gen_ttl505: copias
    exactas de t405-400-def con blue 475 y maxSide:475 (se quita maxSide:400), rojo espejo, y la etiqueta al final:
    t518-475-def (control), t518-475-ttl100 (arrows:ttl:100), t518-475-game (arrows:game). Prefijo t518-475-.
    Preset t518-ttl-475, 3 filas, n = 30, minutes 3, sin mods, seed 69300 pareada. Sin Java."""
    d = load()
    arms = (('def', ()), ('ttl100', ('arrows:ttl:100',)), ('game', ('arrows:game',)))
    rows = tuple((f't518-475-{a}', 't405-400-def',
                  {'blue': 475, 'dropTags': ['maxSide:'], 'tags': ['maxSide:475'] + list(e)}) for a, e in arms)
    presets = _copies(d, rows, 't518-475-', 'F518', lambda sid: 't518-ttl-475', seeds)
    for p in presets.values():
        p['minutes'] = 3
    _check_piezas(d, tuple((f't518-475-{a}', 't518-475-def', e) for a, e in arms), 'F518')
    by = {s['id']: s for s in d['scenarios']}
    for a, _ in arms:
        sc = by[f't518-475-{a}']
        assert sc['blue']['count'] == 475 and not sc['red'] and sc['minutes'] == 3, a
        assert [t for t in sc['tags'] if t.startswith('maxSide:')] == ['maxSide:475'], a
    save(d); print(','.join(presets))

def gen_ttl509(seeds=30):
    """F504 (O9): equivalencia del bucle de juego (clave [scale] arrowTtlTicks, perf ArrowCleanup) con la etiqueta.
    Copias exactas de t436-500-def (500 por bando, maxSide:500) cambiando solo la etiqueta al final:
    t509-500-ttl100 (arrows:ttl:100, poda de SimArrows) y t509-500-game (arrows:game, bucle de juego a 100 ticks).
    Prefijo t509-500- (t509- ya lo usa F496). Preset t509-ttl-juego, 2 filas, n = 30, minutes 3, sin mods, seed
    65500 pareada."""
    d = load()
    filas = (('t509-500-ttl100', 't436-500-def', ('arrows:ttl:100',)),
             ('t509-500-game', 't436-500-def', ('arrows:game',)))
    presets = _copies(d, tuple((a, b, {'tags': list(e)} if e else {}) for a, b, e in filas), 't509-500-', 'F504',
                      lambda sid: 't509-ttl-juego', seeds)
    _check_piezas(d, filas, 'F504')
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_espejo507(seeds=30):
    """F494 (O7): espejo exacto. Copias de t501-mismo-numero (15 contra 15, aj(15) en los dos bandos, off:group:red)
    con netherita en los dos bandos (tier:netherite + redTier:netherite) y rojo rango 0: t507-sin (+ off:group, azul
    rango 0), t507-coord (azul rango 0), t507-coord-r5 (azul rango 5). Preset t507-espejo, 3 filas, n = 30,
    minutes 3, sin mods, seed 63500 pareada. Sin Java."""
    d = load()
    base = 't501-mismo-numero'
    mat = ['tier:netherite', 'redTier:netherite']
    filas = (('t507-sin', ['off:group'], 0), ('t507-coord', [], 0), ('t507-coord-r5', [], 5))
    presets = _copies(d, tuple((sid, base, {'dropTags': ['tier:', 'redTier:'], 'tags': mat + extra})
                               for sid, extra, _ in filas), 't507-', 'F494', lambda sid: 't507-espejo', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, _, rank in filas:
        by[sid]['blue']['rank'] = rank
    for p in presets.values():
        p['minutes'] = 3
    # control del generador: entre filas solo cambian off:group y blue.rank; igualdad completa entre bandos
    def sin_(sc, tag=None):
        x = json.loads(json.dumps({k: v for k, v in sc.items() if k not in ('id', 'note')}))
        x['blue'].pop('rank')
        if tag:
            x['tags'].remove(tag)
        return x
    assert sin_(by['t507-sin'], 'off:group') == sin_(by['t507-coord']) == sin_(by['t507-coord-r5']), 'F494 filas'
    b0 = json.loads(json.dumps(by[base])); b0['tags'] = [t for t in b0['tags'] if not t.startswith(('tier:', 'redTier:'))] + mat
    assert sin_(by['t507-coord']) == sin_(dict(b0, id='x')), 'F494 base'
    for sid, _, rank in filas:
        sc = by[sid]
        assert sc['blue']['count'] == sc['red']['count'] == 15 and sc['blue']['role'] == sc['red']['role'], sid
        assert sc['red']['rank'] == 0 and sc['blue']['rank'] == rank and 'off:group:red' in sc['tags'], sid
        assert [t for t in sc['tags'] if t.startswith(('tier:', 'redTier:'))] == mat, sid
    save(d); print(','.join(presets))

def gen_espejo508(seeds=30):
    """F495 (O7): ¿R5 pierde en espejo con otra semilla, y también contra R5? Copias de t507-coord (azul R0, rojo R0),
    t507-coord-r5 (azul R5, rojo R0) y t507-coord con azul y rojo rango 5 (t508-r5r5). Preset t508-espejo-r5, 3 filas,
    n = 30, minutes 3, sin mods, seed 63700 pareada. Sin Java."""
    d = load()
    filas = (('t508-coord', 't507-coord', 0, 0), ('t508-coord-r5', 't507-coord-r5', 5, 0),
             ('t508-r5r5', 't507-coord', 5, 5))
    presets = _copies(d, tuple((sid, base, {}) for sid, base, _, _ in filas), 't508-', 'F495',
                      lambda sid: 't508-espejo-r5', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, _, br, rr in filas:
        by[sid]['blue']['rank'] = br
        by[sid]['red']['rank'] = rr
    for p in presets.values():
        p['minutes'] = 3
    # control del generador: entre filas solo cambian blue.rank / red.rank; igualdad completa entre bandos
    def sin_(sc):
        x = json.loads(json.dumps({k: v for k, v in sc.items() if k not in ('id', 'note')}))
        x['blue'].pop('rank'); x['red'].pop('rank')
        return x
    assert sin_(by['t508-coord']) == sin_(by['t508-coord-r5']) == sin_(by['t508-r5r5']) == sin_(by['t507-coord']), 'F495 filas'
    for sid, _, br, rr in filas:
        sc = by[sid]
        assert sc['blue']['count'] == sc['red']['count'] == 15 and sc['blue']['role'] == sc['red']['role'], sid
        assert sc['blue']['rank'] == br and sc['red']['rank'] == rr and 'off:group:red' in sc['tags'], sid
        assert 'off:group' not in sc['tags'], sid
        assert [t for t in sc['tags'] if t.startswith(('tier:', 'redTier:'))] == ['tier:netherite', 'redTier:netherite'], sid
    save(d); print(','.join(presets))

def gen_fresh510(seeds=30):
    """F510 (O7): ¿la 2.ª orden muere porque la versión de la directiva suelta vuelve a 1? Copias exactas de las 4 filas
    de t500-cadena (F486) en dos brazos: def (control) y fresh (+ ord:fresh, Java solo sim). Preset t510-cadena-fresh,
    8 filas, n = 30, minutes 2, sin mods, seed 67100 pareada."""
    d = load()
    filas = tuple((f't510-{k}-{n}-{arm}', f't500-{k}-{n}', {'tags': ['ord:fresh']} if arm == 'fresh' else {})
                  for k in ('calma', 'pelea') for n in (16, 64) for arm in ('def', 'fresh'))
    presets = _copies(d, filas, 't510-', 'F510', lambda sid: 't510-cadena-fresh', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    def sin_(sc, tag=None):
        x = json.loads(json.dumps({k: v for k, v in sc.items() if k not in ('id', 'note')}))
        if tag:
            x['tags'].remove(tag)
        return x
    for sid, base, ch in filas:  # control: entre brazos solo cambia la etiqueta
        assert sin_(by[sid], 'ord:fresh' if ch else None) == sin_(by[base]), sid
        assert ('ord:fresh' in by[sid]['tags']) == bool(ch), sid
    save(d); print(','.join(presets))

def gen_squad515(seeds=30):
    """F515 (O7): ¿falla también la 2.ª orden si los azules tienen escuadra? Copias exactas de t500-calma-16 y
    t500-pelea-16 (F486) en tres brazos: def (control), squad (+ ord:squad: todos los azules en la escuadra SimBlue
    con su fuerza, Java solo sim) y squad-fresh (+ ord:squad + ord:fresh). Preset t515-cadena-squad, 6 filas, n = 30,
    minutes 2, sin mods, seed 68300 pareada."""
    d = load()
    arms = {'def': [], 'squad': ['ord:squad'], 'squad-fresh': ['ord:squad', 'ord:fresh']}
    filas = tuple((f't515-{k}-16-{arm}', f't500-{k}-16', {'tags': list(t)} if t else {})
                  for k in ('calma', 'pelea') for arm, t in arms.items())
    presets = _copies(d, filas, 't515-', 'F515', lambda sid: 't515-cadena-squad', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    def sin_(sc, tags=()):
        x = json.loads(json.dumps({k: v for k, v in sc.items() if k not in ('id', 'note')}))
        for t in tags:
            x['tags'].remove(t)
        return x
    for sid, base, ch in filas:  # control: entre brazos solo cambian las etiquetas
        assert sin_(by[sid], ch.get('tags', ())) == sin_(by[base]), sid
        assert not any(t in by[base]['tags'] for t in ('ord:squad', 'ord:fresh')), sid
    save(d); print(','.join(presets))

def gen_huecos546(seeds=30):
    """F546 (O7, O9): ¿MANTENER_LINEA a 128 / 256 se rompe por el ancla de la sim, por el reparto de huecos o por el
    camino? Copias exactas de t521-calma-128-fresh, t521-calma-256-fresh y t521-pelea-128-fresh añadiendo solo
    etiquetas (Java solo sim): base (control), centro (+ ord:anchorCentre), plan (+ slots:plan), near (+ slots:near),
    centro-near (+ ord:anchorCentre, slots:near). n = 30, minutes 2, sin mods, seed 75700 pareada. Partido por fila
    (t546-huecos-calma128 / -calma256 / -pelea128) por tiempo de CI, sin recortar n ni brazos."""
    d = load()
    arms = {'base': [], 'centro': ['ord:anchorCentre'], 'plan': ['slots:plan'], 'near': ['slots:near'],
            'centro-near': ['ord:anchorCentre', 'slots:near']}
    filas = tuple((f't546-{k}-{n}-{arm}', f't521-{k}-{n}-fresh', {'tags': list(t)} if t else {})
                  for k, n in (('calma', 128), ('calma', 256), ('pelea', 128)) for arm, t in arms.items())
    presets = _copies(d, filas, 't546-', 'F546', lambda sid: 't546-huecos-' + ''.join(sid.split('-')[1:3]), seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    new = ('ord:anchorCentre', 'slots:plan', 'slots:near')
    def sin_(sc, tags=()):
        x = json.loads(json.dumps({k: v for k, v in sc.items() if k not in ('id', 'note')}))
        for t in tags:
            x['tags'].remove(t)
        return x
    for sid, base, ch in filas:  # entre brazos solo cambian las etiquetas
        assert sin_(by[sid], ch.get('tags', ())) == sin_(by[base]), sid
        assert 'ord:fresh' in by[sid]['tags'], sid
        assert not any(t in by[base]['tags'] for t in new), sid
        assert [t for t in by[sid]['tags'] if t in new] == ch.get('tags', []), sid
    save(d); print(','.join(presets))

def gen_huecos548(seeds=30):
    """F548 (O7, O9): 2.a semilla de F546. ¿Se confirma ord:anchorCentre y slots:plan encima del ancla centrada
    abarata sin tocar huecos? Copias exactas de t521-calma-256-fresh y t521-pelea-128-fresh añadiendo solo etiquetas:
    base (control), centro (+ ord:anchorCentre), centro-plan (+ ord:anchorCentre, slots:plan). n = 30, minutes 2,
    sin mods, seed 76100 pareada. Partido por fila (t548-huecos-calma256 / -pelea128), como F546."""
    d = load()
    arms = {'base': [], 'centro': ['ord:anchorCentre'], 'centro-plan': ['ord:anchorCentre', 'slots:plan']}
    filas = tuple((f't548-{k}-{n}-{arm}', f't521-{k}-{n}-fresh', {'tags': list(t)} if t else {})
                  for k, n in (('calma', 256), ('pelea', 128)) for arm, t in arms.items())
    presets = _copies(d, filas, 't548-', 'F548', lambda sid: 't548-huecos-' + ''.join(sid.split('-')[1:3]), seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    new = ('ord:anchorCentre', 'slots:plan', 'slots:near')
    def sin_(sc, tags=()):
        x = json.loads(json.dumps({k: v for k, v in sc.items() if k not in ('id', 'note')}))
        for t in tags:
            x['tags'].remove(t)
        return x
    for sid, base, ch in filas:  # entre brazos solo cambian las etiquetas
        assert sin_(by[sid], ch.get('tags', ())) == sin_(by[base]), sid
        assert 'ord:fresh' in by[sid]['tags'], sid
        assert not any(t in by[base]['tags'] for t in new), sid
        assert [t for t in by[sid]['tags'] if t in new] == ch.get('tags', []), sid
    save(d); print(','.join(presets))

def gen_pared551(seeds=30):
    """F551 + F552 (O7, O9): ¿ES EL CAMINO de los arqueros es el muro de la arena de 96? ¿y el ancla que encaja la
    formación (ord:anchorFit)? Copias exactas de t548-calma-256-centro y t548-pelea-128-centro añadiendo solo
    etiquetas: a96 (control, sin etiqueta), a160 (+ arena:160), fit (+ arena:160, ord:anchorFit). arena:N agranda la
    arena de todo el lote: t551-pared-a96 (a96) y t551-pared-a160 (a160 + fit). n = 30, minutes 2, sin mods,
    seed 76900 pareada en los dos presets. Java solo sim para fit (F552)."""
    d = load()
    arms = {'a96': [], 'a160': ['arena:160'], 'fit': ['arena:160', 'ord:anchorFit']}
    filas = tuple((f't551-{k}-{n}-{arm}', f't548-{k}-{n}-centro', {'tags': list(t)} if t else {})
                  for k, n in (('calma', 256), ('pelea', 128)) for arm, t in arms.items())
    presets = _copies(d, filas, 't551-', 'F551', lambda sid: 't551-pared-' + ('a96' if sid.endswith('-a96') else 'a160'),
                      seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    def sin_(sc, tags=()):
        x = json.loads(json.dumps({k: v for k, v in sc.items() if k not in ('id', 'note')}))
        for t in tags:
            x['tags'].remove(t)
        return x
    for sid, base, ch in filas:  # entre brazos solo cambian las etiquetas
        assert sin_(by[sid], ch.get('tags', ())) == sin_(by[base]), sid
        assert 'ord:anchorCentre' in by[sid]['tags'], sid
        assert not any(t.startswith('arena:') or t == 'ord:anchorFit' for t in by[base]['tags']), sid
    for k, n in (('calma', 256), ('pelea', 128)):  # fit = a160 + ord:anchorFit
        assert sin_(by[f't551-{k}-{n}-fit'], ['ord:anchorFit']) == sin_(by[f't551-{k}-{n}-a160']), k
    assert all(not any(t.startswith('arena:') for t in by[i]['tags']) for i in presets['t551-pared-a96']['scenarios'])
    assert all('arena:160' in by[i]['tags'] for i in presets['t551-pared-a160']['scenarios'])
    save(d); print(','.join(presets))

def gen_aldea553(seeds=30):
    """F553 (O10): tabla de aldea, los tamaños que faltan en mixto×pistola×<= 1:3. Copias exactas de t509-mix-pax28
    (F496) cambiando solo red.count a 24, 36 y 40. Preset t553-aldea-tamanos, n = 30, mods=bestiario como t70-aldea,
    seed 77300. Sin Java."""
    d = load()
    filas = tuple((f't553-mix-pax{n}', 't509-mix-pax28', {'red': n}) for n in (24, 36, 40))
    presets = _copies(d, filas, 't553-', 'F553', lambda sid: 't553-aldea-tamanos', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    def sin_(sc):
        x = json.loads(json.dumps({k: v for k, v in sc.items() if k not in ('id', 'note')}))
        x['red'].pop('count')
        return x
    for sid, base, ch in filas:  # solo cambia red.count
        assert sin_(by[sid]) == sin_(by[base]) and by[sid]['red']['count'] == ch['red'], sid
        assert by[sid]['blue']['role'] == 'mix:shield=4,archer=4' and 'redHand:scguns:pax' in by[sid]['tags'], sid
    save(d); print(','.join(presets))

def gen_regplan549(seeds=30):
    """F549 (O8): slots:plan como optimización. Copia exacta de gen_regpaq535 cambiando solo el prefijo y las
    etiquetas: por cada preset de tools/regresion.py un preset t549-<nombre> (t549-reg-*) con copias exactas
    t549-pqp-<id> + las seis de F535 + slots:plan. Semillas regresion.SEEDS, minutes 12. Prefijo t549- libre. Se
    compara con `python3 tools/regresion.py check t549-reg- t549-pqp-`. Seed 76300, sin mods, una llamada."""
    d = load()
    paq = ['ord:fresh', 'standoff:stale', 'arrows:game', 'hold:firm', 'retreat:deaf', 'outnum:hurt', 'slots:plan']
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    import regresion
    rows, reg_of = [], {}
    for name, group in regresion.SUITE.items():
        for sid, _ in group:
            rows.append((f't549-pqp-{sid}', sid, {'tags': paq}))
            reg_of[f't549-pqp-{sid}'] = 't549-' + name
    presets = _copies(d, rows, 't549-pqp-', 'F549', lambda sid: reg_of[sid], seeds)
    _check_piezas(d, tuple((a, b, paq) for a, b, _ in rows), 'F549')
    for name in regresion.SUITE:
        presets['t549-' + name].update(seeds=regresion.SEEDS, minutes=12)
    save(d); print(','.join(presets))

def gen_cabtecho550(seeds=30):
    """F550 (O4): caballería en su techo con el paquete de #5. Copias exactas de t329-p112-cab y t329-p144-cab x
    brazos def (sin etiquetas nuevas) · paq (las seis de F535). Prefijo t550-cab- libre. Preset t550-cab-techo,
    4 filas, n = 30, minutes 3 (como t329), mods = bestiario, seed 76700 pareada. Sin Java."""
    d = load()
    paq = ['ord:fresh', 'standoff:stale', 'arrows:game', 'hold:firm', 'retreat:deaf', 'outnum:hurt']
    filas = tuple((f't550-cab-p{n}-{arm}', f't329-p{n}-cab', extra)
                  for n in (112, 144) for arm, extra in (('def', []), ('paq', paq)))
    presets = _copies(d, tuple((a, b, {'tags': list(e)} if e else {}) for a, b, e in filas), 't550-cab-', 'F550',
                      lambda sid: 't550-cab-techo', seeds)
    _check_piezas(d, filas, 'F550')
    assert presets['t550-cab-techo']['minutes'] == 3
    save(d); print(','.join(presets))

def gen_cadena521(seeds=30):
    """F521 (O7): ¿aguanta ord:fresh la cadena de 5 órdenes con 128 y 256 guardias sueltos? Copias exactas de
    t500-calma-64 (calma-128, calma-256) y t500-pelea-64 (pelea-128, rojo = 3/4 de N = 96) cambiando solo blue.count,
    role (mix:shield=N/2,archer=N/2) y, en pelea, red.count. Brazos def (control) y fresh (+ ord:fresh, Java solo sim).
    Preset t521-cadena-escala, 6 filas, n = 30, minutes 2, sin mods, seed 69900 pareada."""
    d = load()
    filas = tuple((f't521-{k}-{n}-{arm}', f't500-{k}-64',
                   dict({'blue': n, 'role': f'mix:shield={n // 2},archer={n // 2}'},
                        **({'red': n * 3 // 4} if k == 'pelea' else {}),
                        **({'tags': ['ord:fresh']} if arm == 'fresh' else {})))
                  for k, n in (('calma', 128), ('calma', 256), ('pelea', 128)) for arm in ('def', 'fresh'))
    presets = _copies(d, filas, 't521-', 'F521', lambda sid: 't521-cadena-escala', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    def sin_(sc, tag=None):
        x = json.loads(json.dumps({k: v for k, v in sc.items() if k not in ('id', 'note')}))
        if tag:
            x['tags'].remove(tag)
        x['blue'].pop('count'); x['blue'].pop('role'); x['red'].pop('count')
        return x
    for sid, base, ch in filas:  # entre brazos solo cambia la etiqueta; entre filas solo count/role
        assert sin_(by[sid], 'ord:fresh' if 'tags' in ch else None) == sin_(by[base]), sid
        assert ('ord:fresh' in by[sid]['tags']) == ('tags' in ch), sid
        assert 'ord:fresh' not in by[base]['tags'], sid
        n = ch['blue']
        assert by[sid]['blue']['count'] == n and by[sid]['blue']['role'] == f'mix:shield={n // 2},archer={n // 2}', sid
        assert by[sid]['red']['count'] == (n * 3 // 4 if 'pelea' in sid else by[base]['red']['count']), sid
    assert by['t500-pelea-64']['red']['count'] == 48  # 3/4 de 64, la proporción que se escala
    save(d); print(','.join(presets))

def gen_prio511(seeds=30):
    """F511 (O7): ¿el rango 5 pierde contra guardias porque todo guardia enemigo cuenta como prioridad (Guard implementa
    RangedAttackMob)? Copias de t508-coord (azul R0) y t508-coord-r5 (azul R5): t511-r0, t511-r5, t511-r5-real
    (+ prio:real), t511-r5-sinprio (+ off:rankPriority). 15 contra 15 netherita, off:group:red, rojo rango 0.
    Preset t511-r5-prio, 4 filas, n = 30, minutes 3, sin mods, seed 67300 pareada."""
    d = load()
    filas = (('t511-r0', 't508-coord', 0, None), ('t511-r5', 't508-coord-r5', 5, None),
             ('t511-r5-real', 't508-coord-r5', 5, 'prio:real'),
             ('t511-r5-sinprio', 't508-coord-r5', 5, 'off:rankPriority'))
    presets = _copies(d, tuple((sid, base, {'tags': [t]} if t else {}) for sid, base, _, t in filas), 't511-', 'F511',
                      lambda sid: 't511-r5-prio', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for p in presets.values():
        p['minutes'] = 3
    def sin_(sc, tag=None):
        x = json.loads(json.dumps({k: v for k, v in sc.items() if k not in ('id', 'note')}))
        x['blue'].pop('rank')
        if tag:
            x['tags'].remove(tag)
        return x
    ref = sin_(by['t511-r0'])
    for sid, _, rank, tag in filas:  # control: entre filas solo cambian blue.rank y la etiqueta
        sc = by[sid]
        assert sin_(sc, tag) == ref, sid
        assert sc['blue']['rank'] == rank and sc['red']['rank'] == 0 and 'off:group:red' in sc['tags'], sid
        assert sc['blue']['count'] == sc['red']['count'] == 15 and sc['minutes'] == 3, sid
        assert [t for t in sc['tags'] if t.startswith(('tier:', 'redTier:'))] == ['tier:netherite', 'redTier:netherite'], sid
    save(d); print(','.join(presets))

def gen_prio512(seeds=30):
    """F512 (O7): 2.º lote de F511 + la prueba de David (F488) con y sin off:rankPriority. Copias exactas de t511-r0,
    t511-r5, t511-r5-sinprio (15v15 netherita) y de t501-ref (15 diamante R5 contra 20 netherita R0, off:group:red);
    t512-ref-sinprio = t501-ref + off:rankPriority. Preset t512-prio-2, 5 filas, n = 30, minutes 3, sin mods,
    seed 67700 pareada. Sin Java."""
    d = load()
    filas = (('t512-r0', 't511-r0', {}), ('t512-r5', 't511-r5', {}),
             ('t512-r5-sinprio', 't511-r5-sinprio', {}),
             ('t512-ref', 't501-ref', {}), ('t512-ref-sinprio', 't501-ref', {'tags': ['off:rankPriority']}))
    presets = _copies(d, filas, 't512-', 'F512', lambda sid: 't512-prio-2', seeds)
    for p in presets.values():
        p['minutes'] = 3
    by = {sc['id']: sc for sc in d['scenarios']}
    def sin_(sc, tag=None):
        x = json.loads(json.dumps({k: v for k, v in sc.items() if k not in ('id', 'note')}))
        if tag:
            x['tags'].remove(tag)
        return x
    for sid, base, ch in filas[:4]:  # copias exactas salvo el id
        assert sin_(by[sid]) == sin_(by[base]), sid
    assert sin_(by['t512-ref-sinprio'], 'off:rankPriority') == sin_(by['t512-ref'])
    for sid, _, _ in filas:
        sc = by[sid]
        assert sc['minutes'] == 3 and sc['blue']['rank'] == (0 if sid == 't512-r0' else 5), sid
        assert ('off:rankPriority' in sc['tags']) == sid.endswith('-sinprio'), sid
    save(d); print(','.join(presets))

def gen_mobprio513(seeds=30):
    """F513 (O7): ¿quitar el salto por prioridad (off:rankPriority) cuesta contra mobs? scenario(sid, amenaza, 'linea',
    'base', n) (8 guardias, 4 escudos + 4 arcos), blue.rank = 5, minutes 3; amenazas blaze 8, skeleton 24, creeper 22
    (GV por defecto: sin gv:creepers, como pide la ficha). Brazos base / sinprio. Preset t513-mob-prio, 6 filas, n = 30,
    sin mods, seed 67900 pareada. Sin Java."""
    d = load()
    new, ids = [], []
    for threat, short, n in (('blaze', 'blaze', 8), ('skeleton', 'skel', 24), ('creeper', 'creeper', 22)):
        pair = []
        for arm in ('base', 'sinprio'):
            sid = f't513-{short}-{arm}'
            sc = scenario(sid, threat, 'linea', 'base', n)
            sc['blue']['rank'] = 5
            sc['minutes'] = 3
            if arm == 'sinprio':
                sc['tags'].append('off:rankPriority')
            sc['note'] = f'F513: {n} {threat} contra linea (4 escudos + 4 arcos) rango 5, {arm}'
            new.append(sc); ids.append(sid); pair.append(sc)
        a = json.loads(json.dumps({k: v for k, v in pair[0].items() if k not in ('id', 'note')}))
        b = json.loads(json.dumps({k: v for k, v in pair[1].items() if k not in ('id', 'note')}))
        b['tags'].remove('off:rankPriority')
        assert a == b and 'off:rankPriority' not in a['tags'], threat
    presets = {'t513-mob-prio': {'scenarios': ids, 'seeds': seeds, 'minutes': 3}}
    replace_round(d, 't513-', new, presets)
    save(d); print(','.join(presets))

def gen_aldea509(seeds=30):
    """F496 (O10): tabla de aldea, el lote que falta. Copias exactas de t70-pax16 (terreno village, mismas etiquetas,
    distancia, minutos, rango 1) cambiando solo blue.role (melee / shield / mix:shield=4,archer=4) y red.count
    (8, 10, 20, 28). 12 filas t509-<rol>-pax<n>, preset t509-aldea-tabla, n = 30, mods=bestiario como t70-aldea,
    seed 63900 pareada. Sin Java."""
    d = load()
    roles = (('melee', 'melee'), ('shield', 'shield'), ('mix', 'mix:shield=4,archer=4'))
    filas = tuple((f't509-{nm}-pax{n}', 't70-pax16', {'role': role, 'red': n})
                  for nm, role in roles for n in (8, 10, 20, 28))
    presets = _copies(d, filas, 't509-', 'F496', lambda sid: 't509-aldea-tabla', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    base = by['t70-pax16']
    # control del generador: respecto a la base solo cambian blue.role y red.count
    def sin_(sc):
        x = json.loads(json.dumps({k: v for k, v in sc.items() if k not in ('id', 'note')}))
        x['blue'].pop('role'); x['red'].pop('count')
        return x
    for sid, _, ch in filas:
        sc = by[sid]
        assert sin_(sc) == sin_(base), sid
        assert sc['blue']['role'] == ch['role'] and sc['red']['count'] == ch['red'], sid
        assert sc['terrain'] == 'village' and 'redHand:scguns:pax' in sc['tags'] and sc['blue']['rank'] == 1, sid
    assert len(presets['t509-aldea-tabla']['scenarios']) == 12
    save(d); print(','.join(presets))

def gen_mobprio516(seeds=30):
    """F516 (O7): F513 más dura. Copia de gen_mobprio513 (scenario(sid, amenaza, 'linea', 'base', n), 8 guardias,
    4 escudos + 4 arcos, blue.rank = 5, minutes 3) sin blaze y con más rojos: skeleton 48, skeleton 72, creeper 44
    (+gv:creepers). Brazos base / sinprio (off:rankPriority). Preset t516-mob-prio-duro, 6 filas, n = 30, sin mods,
    seed 68700 pareada. Sin Java. 72 cabe en el tope por bando (100)."""
    d = load()
    new, ids = [], []
    for threat, short, n in (('skeleton', 'skel48', 48), ('skeleton', 'skel72', 72), ('creeper', 'creeper44', 44)):
        pair = []
        for arm in ('base', 'sinprio'):
            sid = f't516-{short}-{arm}'
            sc = scenario(sid, threat, 'linea', 'base', n)
            sc['blue']['rank'] = 5
            sc['minutes'] = 3
            if threat == 'creeper':
                sc['tags'].append('gv:creepers')
            if arm == 'sinprio':
                sc['tags'].append('off:rankPriority')
            sc['note'] = f'F516: {n} {threat} contra linea (4 escudos + 4 arcos) rango 5, {arm}'
            new.append(sc); ids.append(sid); pair.append(sc)
        a = json.loads(json.dumps({k: v for k, v in pair[0].items() if k not in ('id', 'note')}))
        b = json.loads(json.dumps({k: v for k, v in pair[1].items() if k not in ('id', 'note')}))
        b['tags'].remove('off:rankPriority')
        assert a == b and 'off:rankPriority' not in a['tags'], short
        assert a['red']['count'] == n and a['blue']['rank'] == 5, short
    presets = {'t516-mob-prio-duro': {'scenarios': ids, 'seeds': seeds, 'minutes': 3}}
    replace_round(d, 't516-', new, presets)
    save(d); print(','.join(presets))

def gen_puente517(seeds=30):
    """F517 (O7): Termópilas 3. Copia exacta de gen_puente478 con distance 24 (azul en cz + 12, borde de la lava a 10
    bloques) en las tres filas: t517-puente-mantiene, t517-llano-mantiene, t517-puente-avanza. Preset
    t517-termopilas24, 4 min, n = 30, sin mods, seed 68900 pareada. Java solo sim: deathRed:* en SimExtras."""
    d = load()
    base = 't146-altura-vind-flat-hold'
    drop = ('instruction:', 'instructionAt:', 'family:')
    ch = {'role': 'mix:shield=4,archer=4', 'red': 32, 'distance': 24, 'minutes': 4, 'dropTags': drop}
    rows = tuple((f't517-{k}', base, dict(ch, terrain=t, tags=[f'instruction:{i}', 'instructionAt:0', 'family:terreno']))
                 for k, t, i in (('puente-mantiene', 'lava', 'MANTENER_LINEA'), ('llano-mantiene', 'flat', 'MANTENER_LINEA'),
                                 ('puente-avanza', 'lava', 'AVANZAR')))
    presets = _copies(d, rows, 't517-', 'F517', lambda sid: 't517-termopilas24', seeds)
    save(d); print(','.join(presets))

def gen_mobprio519(seeds=30):
    """F519 (O7): otro eje tras F516 (sin discriminación). Copia de gen_mobprio516 (scenario(sid, amenaza, 'linea',
    'base', n), blue.rank = 5, minutes 3, sin mods) con dos ejes: 4 guardias (mix:shield=2,archer=2) contra skeleton 48
    y 72, y 8 guardias (como F516) contra wither_skeleton 16. Brazos base / sinprio (off:rankPriority). Preset
    t519-mob-prio-eje, 6 filas, n = 30, seed 69500 pareada. Sin Java."""
    d = load()
    new, ids = [], []
    for threat, short, n, blues in (('skeleton', 'skel48-4g', 48, 4), ('skeleton', 'skel72-4g', 72, 4),
                                    ('wither_skeleton', 'wskel16-8g', 16, 8)):
        pair = []
        for arm in ('base', 'sinprio'):
            sid = f't519-{short}-{arm}'
            sc = scenario(sid, threat, 'linea', 'base', n)
            sc['blue']['rank'] = 5
            sc['minutes'] = 3
            if blues == 4:
                sc['blue']['count'] = 4
                sc['blue']['role'] = 'mix:shield=2,archer=2'
            if arm == 'sinprio':
                sc['tags'].append('off:rankPriority')
            sc['note'] = f'F519: {n} {threat} contra {blues} guardias ({sc["blue"]["role"]}) rango 5, {arm}'
            new.append(sc); ids.append(sid); pair.append(sc)
        a = json.loads(json.dumps({k: v for k, v in pair[0].items() if k not in ('id', 'note')}))
        b = json.loads(json.dumps({k: v for k, v in pair[1].items() if k not in ('id', 'note')}))
        b['tags'].remove('off:rankPriority')
        assert a == b and 'off:rankPriority' not in a['tags'], short
        assert a['red']['count'] == n and a['blue']['count'] == blues and a['blue']['rank'] == 5, short
    assert len(ids) == 6
    presets = {'t519-mob-prio-eje': {'scenarios': ids, 'seeds': seeds, 'minutes': 3}}
    replace_round(d, 't519-', new, presets)
    save(d); print(','.join(presets))

def gen_equivalegv543(seeds=30):
    """F543 (O7): Rally contra GV sin sesgo de arco, 2.a semilla y M = 14/16. Copia exacta de gen_equivalegv8c_393
    (F371: bow:gv en todas las filas, rol en los dos bandos, Rally azul t217-cac-sync, Rally rojo t169-gvg-espejo-8 +
    off:lowRetreat + melee:sync + norally + norally:fight) cambiando solo M = 12/14/16 y el prefijo t543-. Sin la
    prueba de vida aparte. Preset t543-equivale-gv-sinsesgo, 12 filas, n = 30, minutes 3, sin mods, seed 75100. Las
    filas a 12 se comprueban iguales a las t393 a 12 salvo id/note. Sin Java."""
    d = load()
    nf = ['norally', 'norally:fight']
    fams = (('x', {'role': 'mixed', 'redSpec': {'role': 'mixed'}}),
            ('a', {'role': 'archer', 'redSpec': {'role': 'archer'}}))
    rows = []
    for f, rl in fams:
        for m in (12, 14, 16):
            rows += [(f't543-{f}-r8-gv{m}', 't217-cac-sync', dict({'tags': ['bow:gv'], 'blue': 8, 'red': m}, **rl)),
                     (f't543-{f}-gv{m}-r8', 't169-gvg-espejo-8',
                      dict({'tags': ['off:lowRetreat', 'melee:sync'] + nf + ['bow:gv'], 'blue': m, 'red': 8}, **rl))]
    presets = _copies(d, tuple(rows), 't543-', 'F543', lambda sid: 't543-equivale-gv-sinsesgo', seeds)
    for p in presets.values():
        p['minutes'] = 3
    for sc in d['scenarios']:
        if sc['id'].startswith('t543-'):
            sc['minutes'] = 3
    by = {s['id']: s for s in d['scenarios']}
    for f in ('x', 'a'):
        for a, b in ((f't543-{f}-r8-gv12', f't393-{f}-r8-gv12'), (f't543-{f}-gv12-r8', f't393-{f}-gv12-r8')):
            pa = {k: v for k, v in by[a].items() if k not in ('id', 'note')}
            pb = {k: v for k, v in by[b].items() if k not in ('id', 'note')}
            if pa != pb:
                raise SystemExit(f'F543: {a} difiere de {b}; no se guarda nada')
    assert len(presets['t543-equivale-gv-sinsesgo']['scenarios']) == 12
    save(d); print(','.join(presets))

def gen_ref544(seeds=30):
    """F544 (O7): la prueba de David (D-0036) con el paquete de seis de #5. Copias exactas de t501-ref y
    t501-mismo-numero (gen_ref488) sin y con ord:fresh, standoff:stale, arrows:game, hold:firm, retreat:deaf,
    outnum:hurt en tags (etiquetas de partida, los dos bandos, como F535). Filas t544-ref, t544-ref-paq, t544-num,
    t544-num-paq. Preset t544-referencia-paq, n = 30, minutes 3, sin mods, seed 75300. Sin Java."""
    d = load()
    paq = ['ord:fresh', 'standoff:stale', 'arrows:game', 'hold:firm', 'retreat:deaf', 'outnum:hurt']
    filas = (('t544-ref', 't501-ref', ()), ('t544-ref-paq', 't501-ref', tuple(paq)),
             ('t544-num', 't501-mismo-numero', ()), ('t544-num-paq', 't501-mismo-numero', tuple(paq)))
    presets = _copies(d, tuple((a, b, {'tags': list(e)} if e else {}) for a, b, e in filas), 't544-', 'F544',
                      lambda sid: 't544-referencia-paq', seeds)
    _check_piezas(d, filas, 'F544')
    _check_piezas(d, (('t544-ref-paq', 't544-ref', paq), ('t544-num-paq', 't544-num', paq)), 'F544')
    by = {s['id']: s for s in d['scenarios']}
    for sid in ('t544-ref', 't544-num'):
        assert by[sid]['blue']['rank'] == 5 and by[sid]['red']['rank'] == 0, sid
        assert not any(t in by[sid]['tags'] for t in paq), sid
    for p in presets.values():
        p['minutes'] = 3
    save(d); print(','.join(presets))

def gen_fitcalm556(seeds=30):
    """F556 (O7, O9): ¿fitAnchor solo sin rojo cerca conserva la calma de F552 sin el daño en pelea? Copias exactas de
    t551-calma-256-{a160,fit} y t551-pelea-128-{a160,fit}, más un brazo calm = fit + ord:anchorFitCalm (sin ajuste si
    hay un rojo vivo a <= 32 bloques del centro). Preset t556-fitcalm, n = 30, minutes 2, sin mods, seed 78100.
    Java solo sim (SimExtras.chainSample)."""
    d = load()
    filas = tuple((f't556-{k}-{n}-{arm}', f't551-{k}-{n}-{src}', {'tags': list(t)} if t else {})
                  for k, n in (('calma', 256), ('pelea', 128))
                  for arm, src, t in (('a160', 'a160', ()), ('fit', 'fit', ()), ('calm', 'fit', ('ord:anchorFitCalm',))))
    presets = _copies(d, filas, 't556-', 'F556', lambda sid: 't556-fitcalm', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    def sin_(sc, tags=()):
        x = json.loads(json.dumps({k: v for k, v in sc.items() if k not in ('id', 'note')}))
        for t in tags:
            x['tags'].remove(t)
        return x
    for sid, base, ch in filas:  # copias exactas salvo la etiqueta nueva
        assert sin_(by[sid], ch.get('tags', ())) == sin_(by[base]), sid
    for k, n in (('calma', 256), ('pelea', 128)):
        assert sin_(by[f't556-{k}-{n}-calm'], ['ord:anchorFitCalm']) == sin_(by[f't556-{k}-{n}-fit']), k
        assert sin_(by[f't556-{k}-{n}-fit'], ['ord:anchorFit']) == sin_(by[f't556-{k}-{n}-a160']), k
        assert 'ord:anchorCentre' in by[f't556-{k}-{n}-calm']['tags'], k
    save(d); print(','.join(presets))

def gen_noadv558(seeds=30):
    """F558 (O7, O9): ¿sobra el ajuste del ancla en las órdenes que avanzan? Copias exactas de
    t556-{calma-256,pelea-128}-{a160,calm} más un brazo noadv = calm + ord:anchorFitNoAdvance (sin ajuste si el modo
    de la orden es ADVANCE / ADVANCE_TURNS / FLANK_ADVANCE). Preset t558-noadv, n = 30, minutes 2, sin mods, seed 78700.
    Java solo sim (SimExtras.chainSample)."""
    d = load()
    filas = tuple((f't558-{k}-{n}-{arm}', f't556-{k}-{n}-{src}', {'tags': list(t)} if t else {})
                  for k, n in (('calma', 256), ('pelea', 128))
                  for arm, src, t in (('a160', 'a160', ()), ('calm', 'calm', ()), ('noadv', 'calm', ('ord:anchorFitNoAdvance',))))
    presets = _copies(d, filas, 't558-', 'F558', lambda sid: 't558-noadv', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    def sin_(sc, tags=()):
        x = json.loads(json.dumps({k: v for k, v in sc.items() if k not in ('id', 'note')}))
        for t in tags:
            x['tags'].remove(t)
        return x
    for sid, base, ch in filas:  # copias exactas salvo la etiqueta nueva
        assert sin_(by[sid], ch.get('tags', ())) == sin_(by[base]), sid
    for k, n in (('calma', 256), ('pelea', 128)):
        assert sin_(by[f't558-{k}-{n}-noadv'], ['ord:anchorFitNoAdvance']) == sin_(by[f't558-{k}-{n}-calm']), k
        assert sin_(by[f't558-{k}-{n}-calm'], ['ord:anchorFitCalm', 'ord:anchorFit']) == sin_(by[f't558-{k}-{n}-a160']), k
        assert 'ord:anchorCentre' in by[f't558-{k}-{n}-noadv']['tags'], k
    save(d); print(','.join(presets))

def gen_tope559(seeds=30):
    """F559 (O2): tope de flechas altas por escuadra y segundo de juego. Las 3 filas de gen_volea496 (t404-e4a4,
    t404-s4a4, t428-juego) x 4 brazos: pared (sin etiquetas, la sim de hoy), g10 (volley:gameTime, el juego de hoy),
    g2 / g1 (+ volley:cap:2 / volley:cap:1). Ids t559-<fila>-<brazo>, preset t559-tope, n = 30, minutes 3, mods
    bestiario, seed 78900 pareada. Java solo sim (RangedFire.simVolleyCap)."""
    d = load()
    arms = (('pared', ()), ('g10', ('volley:gameTime',)), ('g2', ('volley:gameTime', 'volley:cap:2')),
            ('g1', ('volley:gameTime', 'volley:cap:1')))
    filas = tuple((f't559-{name}-{arm}', base, {'tags': list(t)} if t else {})
                  for name, base in (('e4a4', 't404-e4a4'), ('s4a4', 't404-s4a4'), ('juego', 't428-juego'))
                  for arm, t in arms)
    presets = _copies(d, filas, 't559-', 'F559', lambda sid: 't559-tope', seeds)
    for p in presets.values():
        p['minutes'] = 3
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, base, ch in filas:  # control del generador: fila = base + etiquetas, nada más cambia
        a, b = dict(by[sid]), dict(by[base])
        ta, tb = a.pop('tags'), b.pop('tags')
        a.pop('id'); b.pop('id'); a.pop('note', None); b.pop('note', None)
        assert a == b and ta == tb + list(ch.get('tags', ())), sid
    save(d); print(','.join(presets))

def gen_tope561(seeds=30):
    """F561 (O2): F559 rehecha con el tope contado por dueño (volley:perOwner; en la sim el squadKey sin escuadra es el
    UUID del guardia). Las 3 filas de F559 (t404-e4a4, t404-s4a4, t428-juego) x 4 brazos, todos con volley:gameTime:
    g10 (el juego de hoy), o4 / o2 / o1 (+ volley:perOwner + volley:cap:4 / 2 / 1). Ids t561-<fila>-<brazo>, preset
    t561-tope, n = 30, minutes 3, mods bestiario, seed 79300 pareada. Java solo sim (RangedFire.simVolleyPerOwner)."""
    d = load()
    arms = (('g10', ('volley:gameTime',)),) + tuple(
        (f'o{n}', ('volley:gameTime', 'volley:perOwner', f'volley:cap:{n}')) for n in (4, 2, 1))
    filas = tuple((f't561-{name}-{arm}', base, {'tags': list(t)})
                  for name, base in (('e4a4', 't404-e4a4'), ('s4a4', 't404-s4a4'), ('juego', 't428-juego'))
                  for arm, t in arms)
    presets = _copies(d, filas, 't561-', 'F561', lambda sid: 't561-tope', seeds)
    for p in presets.values():
        p['minutes'] = 3
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, base, ch in filas:  # control del generador: fila = base + etiquetas, nada más cambia
        a, b = dict(by[sid]), dict(by[base])
        ta, tb = a.pop('tags'), b.pop('tags')
        a.pop('id'); b.pop('id'); a.pop('note', None); b.pop('note', None)
        assert a == b and ta == tb + list(ch.get('tags', ())), sid
    save(d); print(','.join(presets))

def gen_huida562(seeds=30):
    """F562 (O7): RETIRARSE en contacto dentro de una cadena: ¿repliegue peleando o huida al refugio? Copia exacta de
    t558-pelea-128-noadv (brazo rf, control) y dos brazos que solo añaden etiquetas: flee (+ retreat:flee) y fleeDeaf
    (+ retreat:flee + retreat:deaf). Ids t562-pelea-128-<rf|flee|fleeDeaf>, preset t562-huida, n = 30, minutes 2,
    sin mods, seed 79700 pareada. Sin Java."""
    d = load()
    base = 't558-pelea-128-noadv'
    filas = tuple((f't562-pelea-128-{arm}', base, {'tags': list(t)} if t else {})
                  for arm, t in (('rf', ()), ('flee', ('retreat:flee',)), ('fleeDeaf', ('retreat:flee', 'retreat:deaf'))))
    presets = _copies(d, filas, 't562-', 'F562', lambda sid: 't562-huida', seeds)
    for p in presets.values():
        p['minutes'] = 2
    by = {sc['id']: sc for sc in d['scenarios']}
    assert not any(t in by[base]['tags'] for t in ('retreat:flee', 'retreat:deaf', 'off:retreatDeaf')), base
    for sid, b, ch in filas:  # control del generador: fila = base + etiquetas, nada más cambia
        a, c = dict(by[sid]), dict(by[b])
        ta, tc = a.pop('tags'), c.pop('tags')
        a.pop('id'); c.pop('id'); a.pop('note', None); c.pop('note', None)
        assert a == c and ta == tc + list(ch.get('tags', ())), sid
    assert len(presets['t562-huida']['scenarios']) == 3
    save(d); print(','.join(presets))

def gen_huir566(seeds=30):
    """F566 (O7): la orden HUIR del juego contra la huida por etiqueta de F562. Copia exacta de t558-pelea-128-noadv
    (como t562-huida) con tres brazos: rf (RETIRARSE, control), flee (+ retreat:flee) y huir (la orden 3 de la cadena
    es HUIR, sin etiqueta). Ids t566-pelea-128-<rf|flee|huir>, preset t566-huir, n = 30, minutes 2, sin mods, seed
    80500 pareada. Java del juego (instrucción HUIR, clave [orders] fleeOrder)."""
    d = load()
    base = 't558-pelea-128-noadv'
    filas = (('t566-pelea-128-rf', base, {}),
             ('t566-pelea-128-flee', base, {'tags': ['retreat:flee']}),
             ('t566-pelea-128-huir', base, {'order3': 'HUIR'}))
    presets = _copies(d, filas, 't566-', 'F566', lambda sid: 't566-huir', seeds)
    for p in presets.values():
        p['minutes'] = 2
    by = {sc['id']: sc for sc in d['scenarios']}
    assert not any(t in by[base]['tags'] for t in ('retreat:flee', 'retreat:deaf', 'off:retreatDeaf')), base
    chain = lambda sc: next(t for t in sc['tags'] if t.startswith('ordChain:'))
    assert chain(by[base]).split(',')[2].startswith('RETIRARSE@'), base
    assert chain(by['t566-pelea-128-huir']) == chain(by[base]).replace('RETIRARSE@', 'HUIR@'), 'huir'
    for sid, b, ch in filas:  # control del generador: fila = base + etiquetas (y la orden 3), nada más cambia
        a, c = dict(by[sid]), dict(by[b])
        ta, tc = a.pop('tags'), c.pop('tags')
        a.pop('id'); c.pop('id'); a.pop('note', None); c.pop('note', None)
        if 'order3' in ch:
            tc = [chain(by[sid]) if t.startswith('ordChain:') else t for t in tc]
        assert a == c and ta == tc + list(ch.get('tags', ())), sid
    assert len(presets['t566-huir']['scenarios']) == 3
    save(d); print(','.join(presets))

def gen_arma567(seeds=30):
    """F567 (O11): el efecto del arma (Item#hurtEnemy) pasa al juego con la clave [combat] weaponOnHit (true) y la lista
    weaponOnHitExclude (rayo del dragonacero). Copias SIN la etiqueta arsenal:hurtEnemy de t298-arma-rayo,
    t298-arma-plata (F276) y t292-arma-dragonhielo (F271), cada una sin etiqueta (juego: la clave) y con
    off:weaponOnHit. Ids t567-arma-<rayo|plata|hielo>-<juego|off>, preset t567-arma, n = 30, minutes 3, mods
    iceandfire,uranus,jupiter,citadel, seed 80700 pareada."""
    d = load()
    bases = (('rayo', 't298-arma-rayo'), ('plata', 't298-arma-plata'), ('hielo', 't292-arma-dragonhielo'))
    by = {sc['id']: sc for sc in d['scenarios']}
    for _, b in bases:
        assert 'arsenal:hurtEnemy' not in by[b]['tags'] and 'off:weaponOnHit' not in by[b]['tags'], b
    filas = tuple((f't567-arma-{w}-{arm}', b, {'tags': t} if t else {})
                  for w, b in bases for arm, t in (('juego', []), ('off', ['off:weaponOnHit'])))
    presets = _copies(d, filas, 't567-', 'F567', lambda sid: 't567-arma', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, b, ch in filas:  # control del generador: fila = base + etiquetas, nada más cambia
        a, c = dict(by[sid]), dict(by[b])
        ta, tc = a.pop('tags'), c.pop('tags')
        for x in (a, c):
            x.pop('id'); x.pop('note', None)
        assert a == c and ta == tc + list(ch.get('tags', ())), sid
    assert len(presets['t567-arma']['scenarios']) == 6
    save(d); print(','.join(presets))

def gen_culata569(seeds=30):
    """F569: el culatazo (ButtGoal sin flags, F344) pasa al juego con la clave [combat] gunButt (true). Copias SIN
    etiqueta de t370-v-base (16 vindicadores) y t370-p-base (8 Pax): juego (la clave) y off:gunButt. Ids
    t569-<v|p>-<juego|off>, preset t569-culata, n = 30, mods = bestiario, seed 80800 pareada."""
    d = load()
    by = {sc['id']: sc for sc in d['scenarios']}
    bases = (('v', 't370-v-base'), ('p', 't370-p-base'))
    for _, b in bases:
        assert 'gun:buttRaw' not in by[b]['tags'] and 'off:gunButt' not in by[b]['tags'], b
    filas = tuple((f't569-{w}-{arm}', b, {'tags': t} if t else {})
                  for w, b in bases for arm, t in (('juego', []), ('off', ['off:gunButt'])))
    presets = _copies(d, filas, 't569-', 'F569', lambda sid: 't569-culata', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, b, ch in filas:  # control del generador: fila = base + etiquetas, nada más cambia
        a, c = dict(by[sid]), dict(by[b])
        ta, tc = a.pop('tags'), c.pop('tags')
        for x in (a, c):
            x.pop('id'); x.pop('note', None)
        assert a == c and ta == tc + list(ch.get('tags', ())), sid
    assert len(presets['t569-culata']['scenarios']) == 4
    save(d); print(','.join(presets))

def _check_copies(d, filas):
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, b, ch in filas:  # control del generador: fila = base + etiquetas, nada más cambia
        a, c = dict(by[sid]), dict(by[b])
        ta, tc = a.pop('tags'), c.pop('tags')
        for x in (a, c):
            x.pop('id'); x.pop('note', None)
        assert a == c and ta == tc + list(ch.get('tags', ())), sid
    return by

def gen_aa573(seeds=30):
    """F573 (método): prueba A/A del orden de filas. Cuatro copias SIN etiquetas añadidas, mismo orden que F569:
    t573-v-a, t573-v-b (t370-v-base), t573-p-a, t573-p-b (t370-p-base). Entre -a y -b solo cambia el id. Preset
    t573-aa, n = 30, mods = bestiario, seed 80800 (la de F569, a propósito). Sin Java."""
    d = load()
    filas = tuple((f't573-{w}-{x}', b, {}) for w, b in (('v', 't370-v-base'), ('p', 't370-p-base')) for x in 'ab')
    presets = _copies(d, filas, 't573-', 'F573', lambda sid: 't573-aa', seeds)
    by = _check_copies(d, filas)
    for w in 'vp':  # -a y -b idénticas salvo el id
        a, b = dict(by[f't573-{w}-a']), dict(by[f't573-{w}-b'])
        for x in (a, b):
            x.pop('id'); x.pop('note', None)
        assert a == b, w
    assert len(presets['t573-aa']['scenarios']) == 4
    save(d); print(','.join(presets))

def gen_culata574(seeds=30):
    """F574: 2.º lote del culatazo en V (regla de unión con F569). Copias de t370-v-base en este orden: t574-v-raw
    (+gun:buttRaw, fuerza el culatazo con la clave en false) y t574-v-off (sin etiqueta: la clave). Preset
    t574-culata, n = 30, mods = bestiario, seed 81300 pareada. Sin Java."""
    d = load()
    b = 't370-v-base'
    filas = (('t574-v-raw', b, {'tags': ['gun:buttRaw']}), ('t574-v-off', b, {}))
    presets = _copies(d, filas, 't574-', 'F574', lambda sid: 't574-culata', seeds)
    by = _check_copies(d, filas)
    for sid, _, _ in filas:
        assert 'off:gunButt' not in by[sid]['tags'], sid
    assert 'gun:buttRaw' not in by[b]['tags']
    assert len(presets['t574-culata']['scenarios']) == 2
    save(d); print(','.join(presets))

def gen_espera571(seeds=30):
    """F571 (O7): la espera del líder en las instrucciones del jugador pasa a la clave [orders] leaderWait (stagger 10
    por defecto). Copia de gen_ordtope485 (t353-rr100, AVANZAR y FLANQUEAR a 100) con tres brazos sin etiquetas de
    espera salvo la que fuerza el modo: stagger (nada: la clave), delay (+off:leaderWait), none (+ord:nodelay).
    Filas t571-<avanzar|flanquear>-<brazo>, preset t571-espera, 4 min, n = 30, sin mods, seed 81000 pareada."""
    d = load()
    rows = ()
    for ins in ('AVANZAR', 'FLANQUEAR'):
        tags = [f'instruction:{ins}', 'instructionAt:10', 'ordResp', 'nostuck', 'refuge:24']
        for arm, extra in (('delay', ['off:leaderWait']), ('none', ['ord:nodelay']), ('stagger', [])):
            rows += ((f't571-{ins.lower()}-{arm}', 't353-rr100', {'tags': tags + extra}),)
    presets = _copies(d, rows, 't571-', 'F571', lambda sid: 't571-espera', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, _, _ in rows:  # control: ninguna otra etiqueta de espera
        assert not any(t.startswith(('ord:stagger', 'ord:delaycap', 'ord:keep')) for t in by[sid]['tags']), sid
    assert len(presets['t571-espera']['scenarios']) == 6
    save(d); print(','.join(presets))

def gen_orden580(seeds=30):
    """F580 (O7): las cuatro órdenes a 100 con los valores del juego (leaderWait = stagger, sin etiqueta). Copias de
    t571-avanzar-stagger cambiando solo instruction:<X> (en su sitio) y el tamaño (azul y rojo): t580-<orden>-100
    (AVANZAR, FLANQUEAR, RETIRARSE, MANTENER_LINEA) y t580-<retirarse|avanzar>-16 (16 contra 16). Preset
    t580-ordenes, n = 30, sin mods, seed 82200 pareada. Sin Java."""
    d = load()
    src = 't571-avanzar-stagger'
    filas = tuple((f't580-{k}-{n}', src, {'blue': n, 'red': n}) for k, n in
                  (('avanzar', 100), ('flanquear', 100), ('retirarse', 100), ('mantener', 100),
                   ('retirarse', 16), ('avanzar', 16)))
    ins = {'avanzar': 'AVANZAR', 'flanquear': 'FLANQUEAR', 'retirarse': 'RETIRARSE', 'mantener': 'MANTENER_LINEA'}
    presets = _copies(d, filas, 't580-', 'F580', lambda sid: 't580-ordenes', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    base = by[src]
    for sid, _, ch in filas:  # la instrucción se cambia en su sitio; control: solo instruction: y count difieren
        sc = by[sid]
        sc['tags'] = [f'instruction:{ins[sid.split("-")[1]]}' if t.startswith('instruction:') else t for t in sc['tags']]
        sc['note'] = f'F580: copia de {src}, instruction:{ins[sid.split("-")[1]]}, count = {ch["blue"]} v {ch["red"]}'
        assert not any(t == 'off:leaderWait' or t.startswith('ord:') for t in sc['tags']), sid
        a, b = json.loads(json.dumps(sc)), json.loads(json.dumps(base))
        for x in (a, b):
            for k in ('id', 'note'):
                x.pop(k, None)
            x['blue'].pop('count'); x['red'].pop('count')
            x['tags'] = [t for t in x['tags'] if not t.startswith('instruction:')]
        assert a == b, sid
        assert sum(t.startswith('instruction:') for t in sc['tags']) == 1, sid
    assert len(presets['t580-ordenes']['scenarios']) == 6
    save(d); print(','.join(presets))

def gen_camello581(seeds=30):
    """F581 (O4): ¿lleva un guardia un camello a la pelea? Copias de t323-p32-hoy (F298, 4 escudos + 4 arcos montados
    contra 32 Pax): t581-caballo (igual), t581-camello (+mount:camel, Java solo sim), t581-pie (mismo rol sin @m).
    Preset t581-camello, n = 30, mods = bestiario, seed 82300 pareada."""
    d = load()
    b = 't323-p32-hoy'
    by0 = {sc['id']: sc for sc in d['scenarios']}
    pie = by0[b]['blue']['role'].replace('@m', '')
    filas = (('t581-caballo', b, {}), ('t581-camello', b, {'tags': ['mount:camel']}),
             ('t581-pie', b, {'blueSpec': {'role': pie}}))
    presets = _copies(d, filas, 't581-', 'F581', lambda sid: 't581-camello', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    assert '@m' not in by['t581-pie']['blue']['role'] and by['t581-pie']['blue']['role'] == 'mix:shield=4,archer=4'
    assert by['t581-camello']['tags'] == by[b]['tags'] + ['mount:camel'] and 'mount:camel' not in by[b]['tags']
    assert by['t581-caballo']['tags'] == by[b]['tags'] and by['t581-caballo']['blue'] == by[b]['blue']
    assert len(presets['t581-camello']['scenarios']) == 3
    save(d); print(','.join(presets))

def gen_o2juego572(seeds=30):
    """F572 (O2): O2 duro con la clave [combat] standoffStale (F564), sin etiqueta. Copia de gen_asedio428 con
    t324-e4a4, t324-s4a4 (32 Pax) y t110-aldea-juego-sincob (16 Pax) x 2 brazos: -juego (sin etiqueta de stand-off)
    y -off (+off:standoffStale). 6 filas, preset t572-o2juego, n = 30, mods bestiario, seed 81100 pareada. Sin Java."""
    d = load()
    rows = []
    for name, base in (('e4a4', 't324-e4a4'), ('s4a4', 't324-s4a4'), ('juego', 't110-aldea-juego-sincob')):
        rows += [(f't572-{name}-juego', base, {}),
                 (f't572-{name}-off', base, {'tags': ['off:standoffStale']})]
    presets = _copies(d, tuple(rows), 't572-', 'F572', lambda sid: 't572-o2juego', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, _, _ in rows:  # control: sin standoff:stale en ningún brazo
        assert not any(t.startswith('standoff:stale') for t in by[sid]['tags']), sid
    assert len(presets['t572-o2juego']['scenarios']) == 6
    save(d); print(','.join(presets))

def gen_vida564(seeds=8):
    """F564 (O2, O9, O7): prueba de vida del paquete por defecto, SIN ninguna etiqueta del paquete (lo que da la
    configuración del juego). Copias: t564-cadena-256 = t558-calma-256-noadv sin las etiquetas ord:* (cadena en calma a
    256, ancla y órdenes frescas por defecto); t564-b100 = t149-tope-b100 (100 v 100 con arcos, arrowTtlTicks = 100);
    t564-aldea-e4a4 = t428-e4a4 (fila base de F408, aldea O2 dura, 32 Pax; lleva mods bestiario). Presets t564-vida
    (sin mods) y t564-vida-aldea (mods bestiario), n = 8, seed 80150. Java del juego (F564)."""
    d = load()
    paq = ('ord:', 'standoff:stale', 'arrows:', 'hold:firm', 'retreat:deaf', 'outnum:hurt', 'slots:', 'off:')
    filas = (('t564-cadena-256', 't558-calma-256-noadv', {'dropTags': ['ord:']}),
             ('t564-b100', 't149-tope-b100', {}),
             ('t564-aldea-e4a4', 't428-e4a4', {}))
    presets = _copies(d, filas, 't564-', 'F564',
                      lambda sid: 't564-vida-aldea' if 'aldea' in sid else 't564-vida', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, base, ch in filas:
        tags = by[sid]['tags']
        bad = [x for x in tags if x.startswith(paq) and x not in ('off:morale', 'off:cover')]
        assert not bad, (sid, bad)
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note', 'tags')}
        b = {k: v for k, v in by[base].items() if k not in ('id', 'note', 'tags')}
        assert a == b, sid
    assert [x for x in by['t564-cadena-256']['tags']] == [x for x in by['t558-calma-256-noadv']['tags'] if not x.startswith('ord:')]
    assert any(x.startswith('ordChain:') for x in by['t564-cadena-256']['tags'])
    presets['t564-vida']['minutes'] = 3
    presets['t564-vida-aldea']['minutes'] = 3
    assert len(presets['t564-vida']['scenarios']) == 2 and len(presets['t564-vida-aldea']['scenarios']) == 1
    save(d); print(','.join(presets))

def gen_confianza582(seeds=30):
    """F582 (O7): moral desde el motor, paso 2: la serie cruda conf:raw:* (Java solo sim, solo mide, bajo conf:probe).
    Copias exactas de las 6 filas de F565 (t565-ref, -num, -espejo, -pelear, -pax48, -ignis) + t308-v12 (F283, 8
    contra 12 vindicadores, Rally completo) y t62-tremor-escudos (O5, 16 escudos netherita+ contra Tremorzilla), estas
    dos + conf:probe. Presets t582-confianza (sin mods) y t582-confianza-mods (bestiario), n = 30, dos lanzamientos
    con seed 82400 (ajuste) y 82450 (validación)."""
    d = load()
    rows = tuple((f't582-{k}', f't565-{k}', {}) for k in ('ref', 'num', 'espejo', 'pelear', 'pax48', 'ignis')) + \
        (('t582-v12', 't308-v12', {'tags': ['conf:probe']}), ('t582-tremor', 't62-tremor-escudos', {'tags': ['conf:probe']}))
    mods = ('t582-pax48', 't582-ignis', 't582-v12', 't582-tremor')
    presets = _copies(d, rows, 't582-', 'F582',
                      lambda sid: 't582-confianza-mods' if sid in mods else 't582-confianza', seeds)
    _check_piezas(d, tuple((sid, base, tuple(ch.get('tags', ()))) for sid, base, ch in rows), 'F582')
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, _, _ in rows:
        assert 'conf:probe' in by[sid]['tags'], sid
    presets['t582-confianza']['minutes'] = 4
    presets['t582-confianza-mods']['minutes'] = 4
    assert len(presets['t582-confianza']['scenarios']) == 4 and len(presets['t582-confianza-mods']['scenarios']) == 4
    save(d); print(','.join(presets))

def gen_moral601(seeds=30):
    """F601 (O7): moral desde el motor, paso 3: la confianza ACTÚA (Java solo sim, etiqueta morale:conf:<w>,
    debug/sim/SimMoraleConf). Copias exactas (assert) de t583-p-ref, t583-p-linea40, t591-g6 y t582-pax48 (todas ya con
    conf:probe), cada una en off (sin etiqueta), m50 (morale:conf:0.5) y m75 (morale:conf:0.75). t582-pax48 lleva
    off:morale: con la moral apagada Morale.breakUnit no hace nada, así que sus TRES brazos la quitan (pareados; el off
    de pax48 es entonces la moral de hoy encendida) y van al preset t601-moral-mods (bestiario: redHand:scguns:pax pide
    Scorched Guns, como t582-confianza-mods). El resto en t601-moral (sin mods). n = 30, 3 min, seed 83600 pareada."""
    d = load()
    bases = (('p-ref', 't583-p-ref'), ('p-linea40', 't583-p-linea40'), ('g6', 't591-g6'), ('pax48', 't582-pax48'))
    arms = (('off', []), ('m50', ['morale:conf:0.5']), ('m75', ['morale:conf:0.75']))
    rows = []
    for k, base in bases:
        for arm, tags in arms:
            ch = {'tags': tags} if tags else {}
            if k == 'pax48':
                ch = dict(ch, dropTags=['off:morale'])
            rows.append((f't601-{k}-{arm}', base, ch))
    presets = _copies(d, tuple(rows), 't601-', 'F601',
                      lambda sid: 't601-moral-mods' if '-pax48-' in sid else 't601-moral', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, base, ch in rows:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = json.loads(json.dumps({k: v for k, v in by[base].items() if k not in ('id', 'note')}))
        b['tags'] = [t for t in b['tags'] if t not in ch.get('dropTags', ())] + list(ch.get('tags', ()))
        if a != b:
            raise SystemExit(f'F601: {sid} difiere de {base} + {ch}; no se guarda nada')
        assert 'conf:probe' in a['tags'] and 'off:morale' not in a['tags'], sid
        assert sum(t.startswith('morale:conf:') for t in a['tags']) == (0 if sid.endswith('-off') else 1), sid
    assert 'off:morale' in by['t582-pax48']['tags']
    for p in presets:
        presets[p]['minutes'] = 3
    assert len(presets['t601-moral']['scenarios']) == 9 and len(presets['t601-moral-mods']['scenarios']) == 3
    save(d); print(','.join(presets))

def gen_moral604(seeds=30):
    """F604 (O7): el empate de F601 tras el quiebre, ¿es del detector stuck? Copias exactas (assert) de
    t601-p-linea40-off y t601-p-linea40-m75 con UNA etiqueta más: nostuck. Preset t604-nostuck, 2 filas, n = 30, 3 min,
    sin mods, seed 83600 (pareada con F601). Sin Java."""
    d = load()
    rows = (('t604-off-ns', 't601-p-linea40-off', {'tags': ['nostuck']}),
            ('t604-m75-ns', 't601-p-linea40-m75', {'tags': ['nostuck']}))
    presets = _copies(d, rows, 't604-', 'F604', lambda sid: 't604-nostuck', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, base, ch in rows:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = json.loads(json.dumps({k: v for k, v in by[base].items() if k not in ('id', 'note')}))
        assert 'nostuck' not in b['tags'], base
        b['tags'] += ['nostuck']
        if a != b:
            raise SystemExit(f'F604: {sid} difiere de {base} + nostuck; no se guarda nada')
        sc = by[sid]
        sc['minutes'] = 3
    assert by['t604-m75-ns']['tags'].count('morale:conf:0.75') == 1
    assert not any(t.startswith('morale:conf:') for t in by['t604-off-ns']['tags'])
    presets['t604-nostuck']['minutes'] = 3
    assert len(presets['t604-nostuck']['scenarios']) == 2
    save(d); print(','.join(presets))

def gen_fuga609(seeds=30):
    """F609 (O7): F608 rehecha con Java solo sim. Etiqueta blueforce (SimRunner: setupForces solo para el azul, aunque
    haya off:group:red; extra.blueForce = 1). Copias exactas (assert) de t604-m75-ns: ctl = tal cual; bf = + blueforce
    + unit:3 (la fuerza sola); plan = + blueforce + unit:3 + plan:assault; noscn = lo mismo + noscn. Con unit:3 y la
    mezcla alterna salen U1/U3/U5 de cuerpo (ANVIL, SCREEN, FLANK; lectura de F608). Preset t609-fuga, 4 filas,
    n = 30, 3 min, sin mods, seed 83600 (pareada con F601/F604)."""
    d = load()
    base = 't604-m75-ns'
    force = ['blueforce', 'unit:3']
    rows = (('t609-ctl', base, {}),
            ('t609-bf', base, {'tags': force}),
            ('t609-plan', base, {'tags': force + ['plan:assault']}),
            ('t609-noscn', base, {'tags': force + ['plan:assault', 'noscn']}))
    presets = _copies(d, rows, 't609-', 'F609', lambda sid: 't609-fuga', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, b0, ch in rows:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = json.loads(json.dumps({k: v for k, v in by[b0].items() if k not in ('id', 'note')}))
        for t in ch.get('tags', ()):
            assert t not in b['tags'], (b0, t)
        b['tags'] += list(ch.get('tags', ()))
        if a != b:
            raise SystemExit(f'F609: {sid} difiere de {b0} + {ch}; no se guarda nada')
        assert 'off:group:red' in a['tags'] and 'force' not in a['tags'], sid
        assert a['minutes'] == 3, sid
    presets['t609-fuga']['minutes'] = 3
    assert len(presets['t609-fuga']['scenarios']) == 4
    save(d); print(','.join(presets))

def gen_rem605(seeds=30):
    """F605 (O5): los empates de b8 contra el Ancient Remnant, ¿se resuelven con tiempo? Copias exactas (assert) de
    t378-rem-b4 y t378-rem-b8 con UNA etiqueta más: nostuck. Preset t605-rem-ns, 2 filas, n = 30, 5 min,
    mods=bestiario, seed 74300 (pareada con F599). Sin Java."""
    d = load()
    rows = (('t605-b4-ns', 't378-rem-b4', {'tags': ['nostuck']}),
            ('t605-b8-ns', 't378-rem-b8', {'tags': ['nostuck']}))
    presets = _copies(d, rows, 't605-', 'F605', lambda sid: 't605-rem-ns', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, base, ch in rows:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = json.loads(json.dumps({k: v for k, v in by[base].items() if k not in ('id', 'note')}))
        assert 'nostuck' not in b['tags'], base
        b['tags'] += ['nostuck']
        if a != b:
            raise SystemExit(f'F605: {sid} difiere de {base} + nostuck; no se guarda nada')
        assert a['minutes'] == 5 and a['red']['kind'] == 'cataclysm:ancient_remnant', sid
    presets['t605-rem-ns']['minutes'] = 5
    assert len(presets['t605-rem-ns']['scenarios']) == 2
    save(d); print(','.join(presets))

def gen_cebo602(seeds=30):
    """F602 (O7): cebo de arqueros contra guardias sin capa de grupo. Base t583-p-linea40 (MANTENER_LINEA + hold:firm a
    40, off:group:red); el azul pasa a mix:melee=8,archer=7 en las tres filas (mixRole: índices 0-7 espada, 8-14 arco,
    así lure:N = los últimos N = arqueros) + unit:1 (cada guardia es su unidad; sin unitInstr no hace nada). c0 = control
    con lure:2 solo para medir; c2 = U14,U15 HOSTIGAR@0 + lure:2; c4 = U12-U15 HOSTIGAR@0 + lure:4. Las unidades sin
    entrada propia siguen la instrucción general (MANTENER_LINEA), como en t56. Preset t602-cebo-d36, n = 30, 3 min,
    sin mods, seed 83700. Sin Java."""
    d = load()
    mix = 'mix:melee=8,archer=7'
    rows = (('t602-c0', 't583-p-linea40', {'tags': ['unit:1', 'lure:2'], 'blueSpec': {'role': mix}}),
            ('t602-c2', 't583-p-linea40', {'tags': ['unit:1', 'unitInstr:U14=HOSTIGAR@0,U15=HOSTIGAR@0', 'lure:2'],
                                           'blueSpec': {'role': mix}}),
            ('t602-c4', 't583-p-linea40', {'tags': ['unit:1', 'unitInstr:U12=HOSTIGAR@0,U13=HOSTIGAR@0,U14=HOSTIGAR@0,'
                                                    'U15=HOSTIGAR@0', 'lure:4'], 'blueSpec': {'role': mix}}))
    presets = _copies(d, rows, 't602-', 'F602', lambda sid: 't602-cebo-d36', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, base, ch in rows:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = json.loads(json.dumps({k: v for k, v in by[base].items() if k not in ('id', 'note')}))
        b['tags'] += ch['tags']
        b['blue']['role'] = mix
        if a != b:
            raise SystemExit(f'F602: {sid} difiere de {base} + {ch}; no se guarda nada')
        assert a['blue']['count'] == 15 and a['distance'] == 40 and 'off:group:red' in a['tags'], sid
        assert 'instruction:MANTENER_LINEA' in a['tags'] and 'hold:firm' in a['tags'] and 'ordResp' in a['tags'], sid
    presets['t602-cebo-d36']['minutes'] = 3
    assert len(presets['t602-cebo-d36']['scenarios']) == 3
    save(d); print(','.join(presets))

def gen_gap589(seeds=30):
    """F589 (O7): D-0036 por partes, curva de segundos entre tandas. Copias exactas (assert) de t583-p-partes cambiando
    SOLO los segundos de redWave:10:S (g2, g4, g6, g8 = t583-p-partes) y g-ref = copia exacta de t583-p-ref. Preset
    t589-gap, 5 filas, n = 30, 3 min, sin mods, seed 82750 pareada. Sin Java."""
    d = load()
    rows = (('t589-g-ref', 't583-p-ref', {}),) + tuple((f't589-g{s}', 't583-p-partes', {}) for s in (2, 4, 6, 8))
    presets = _copies(d, rows, 't589-', 'F589', lambda sid: 't589-gap', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for s in (2, 4, 6, 8):
        sc = by[f't589-g{s}']
        i = sc['tags'].index('redWave:10:8')
        sc['tags'][i] = f'redWave:10:{s}'
    for sid, base, _ in rows:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = json.loads(json.dumps({k: v for k, v in by[base].items() if k not in ('id', 'note')}))
        if sid != 't589-g-ref':
            b['tags'] = [f'redWave:10:{sid[len("t589-g"):]}' if t == 'redWave:10:8' else t for t in b['tags']]
        if a != b:
            raise SystemExit(f'F589: {sid} difiere de {base}; no se guarda nada')
        assert 'conf:probe' in by[sid]['tags'], sid
    assert not any(t.startswith('redWave') for t in by['t589-g-ref']['tags'])
    assert sum(t.startswith('redWave') for t in by['t589-g2']['tags']) == 1 and 'redWave:10:2' in by['t589-g2']['tags']
    assert by['t589-g8']['tags'] == by['t583-p-partes']['tags']
    presets['t589-gap']['minutes'] = 3
    assert len(presets['t589-gap']['scenarios']) == 5
    save(d); print(','.join(presets))

def gen_gap591(seeds=30):
    """F591 (O7): 2.ª semilla del umbral entre tandas (4-7 s). Copias exactas (assert) de t589-gap: g-ref = t589-g-ref,
    g4 = t589-g4, g6 = t589-g6, g5 / g7 = t589-g6 cambiando SOLO los segundos de redWave:10:6. Preset t591-gap,
    5 filas, n = 30, 3 min, sin mods, seed 82800 pareada. Sin Java."""
    d = load()
    rows = (('t591-g-ref', 't589-g-ref', {}), ('t591-g4', 't589-g4', {}), ('t591-g5', 't589-g6', {}),
            ('t591-g6', 't589-g6', {}), ('t591-g7', 't589-g6', {}))
    presets = _copies(d, rows, 't591-', 'F591', lambda sid: 't591-gap', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for s in (5, 7):
        sc = by[f't591-g{s}']
        i = sc['tags'].index('redWave:10:6')
        sc['tags'][i] = f'redWave:10:{s}'
    for sid, base, _ in rows:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = json.loads(json.dumps({k: v for k, v in by[base].items() if k not in ('id', 'note')}))
        if sid in ('t591-g5', 't591-g7'):
            b['tags'] = [f'redWave:10:{sid[len("t591-g"):]}' if t == 'redWave:10:6' else t for t in b['tags']]
        if a != b:
            raise SystemExit(f'F591: {sid} difiere de {base}; no se guarda nada')
        assert 'conf:probe' in by[sid]['tags'], sid
    assert not any(t.startswith('redWave') for t in by['t591-g-ref']['tags'])
    for s in (4, 5, 6, 7):
        tags = by[f't591-g{s}']['tags']
        assert sum(t.startswith('redWave') for t in tags) == 1 and f'redWave:10:{s}' in tags, s
    presets['t591-gap']['minutes'] = 3
    assert len(presets['t591-gap']['scenarios']) == 5
    save(d); print(','.join(presets))

def gen_plan587(seeds=30):
    """F587 (O7): 2.º lote de D-0036 con plan. Copias exactas (assert) de t583-p-ref, t583-p-linea40 y t583-p-partes
    (gen_plan583, incluida conf:probe), sin añadir ni quitar nada. Preset t587-plan2, 3 filas, n = 30, 3 min, sin
    mods, seed 82550 pareada. Sin Java."""
    d = load()
    rows = tuple((f't587-{k}', f't583-{k}', {}) for k in ('p-ref', 'p-linea40', 'p-partes'))
    presets = _copies(d, rows, 't587-', 'F587', lambda sid: 't587-plan2', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, base, _ in rows:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = {k: v for k, v in by[base].items() if k not in ('id', 'note')}
        if a != b:
            raise SystemExit(f'F587: {sid} difiere de {base}; no se guarda nada')
        assert 'conf:probe' in by[sid]['tags'], sid
    assert 'redWave:10:8' in by['t587-p-partes']['tags'] and by['t587-p-linea40']['distance'] == 40
    presets['t587-plan2']['minutes'] = 3
    assert len(presets['t587-plan2']['scenarios']) == 3
    save(d); print(','.join(presets))

def gen_plan583(seeds=30):
    """F583 (O7): D-0036 con plan. Cada fila = t501-ref + conf:probe + UNA diferencia (solo etiquetas y terrenos que ya
    existen): p-ref (control), p-linea (MANTENER_LINEA + hold:firm), p-linea40 (lo mismo, distance 40), p-pasillo
    (terreno corridors como t134-termopilas-corr-16, azul manteniendo en la boca), p-partes (redWave:10:8, mecanismo de
    F105). Las filas con instrucción llevan ordResp (solo mide: holdIn* = la orden sigue viva). p-fuerte NO se arma:
    el terreno fort amuralla la salida del ROJO (SimArena), no hay etiqueta que meta al azul dentro.
    Preset t583-ref-plan, 5 filas, n = 30, 3 min, sin mods, seed 82500 pareada. Sin Java."""
    d = load()
    hold = ['conf:probe', 'instruction:MANTENER_LINEA', 'hold:firm', 'ordResp']
    rows = (('t583-p-ref', 't501-ref', {'tags': ['conf:probe']}),
            ('t583-p-linea', 't501-ref', {'tags': hold}),
            ('t583-p-linea40', 't501-ref', {'tags': hold, 'distance': 40}),
            ('t583-p-pasillo', 't501-ref', {'tags': hold, 'terrain': 'corridors'}),
            ('t583-p-partes', 't501-ref', {'tags': ['conf:probe', 'redWave:10:8']}))
    presets = _copies(d, rows, 't583-', 'F583', lambda sid: 't583-ref-plan', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    base = by['t501-ref']
    assert not any(t.startswith(('instruction:', 'hold:', 'redWave', 'conf:', 'ordResp')) for t in base['tags'])
    for sid, _, ch in rows:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = json.loads(json.dumps({k: v for k, v in base.items() if k not in ('id', 'note')}))
        b['tags'] = b['tags'] + list(ch['tags'])
        for k in ('distance', 'terrain'):
            if k in ch:
                b[k] = ch[k]
        if a != b:
            raise SystemExit(f'F583: {sid} difiere de t501-ref + {ch}; no se guarda nada')
    presets['t583-ref-plan']['minutes'] = 3
    assert len(presets['t583-ref-plan']['scenarios']) == 5
    save(d); print(','.join(presets))

def gen_confianza565(seeds=30):
    """F565 (O7): ¿sabe el motor quién va ganando? Copias exactas + la etiqueta conf:probe (Java solo sim, solo mide):
    ref = t501-ref, num = t501-mismo-numero, espejo = t512-r5-sinprio, pelear = t97-pelear (8 contra 80
    vindicadores, la fila pelear de O3 / F499), pax48 = t88-pax48 (O1, mods), ignis = t332-ignis-a8 (8 arcos de
    t332-ignis-curva, O6, mods). Presets t565-confianza (sin mods: ref, num, espejo, pelear) y t565-confianza-mods
    (mods bestiario: pax48, ignis), n = 30, seed 80300 pareada en los dos."""
    d = load()
    rows = (('ref', 't501-ref'), ('num', 't501-mismo-numero'), ('espejo', 't512-r5-sinprio'), ('pelear', 't97-pelear'),
            ('pax48', 't88-pax48'), ('ignis', 't332-ignis-a8'))
    filas = tuple((f't565-{k}', base, {'tags': ['conf:probe']}) for k, base in rows)
    presets = _copies(d, filas, 't565-', 'F565',
                      lambda sid: 't565-confianza-mods' if sid in ('t565-pax48', 't565-ignis') else 't565-confianza', seeds)
    _check_piezas(d, tuple((sid, base, ('conf:probe',)) for sid, base, _ in filas), 'F565')
    by = {sc['id']: sc for sc in d['scenarios']}
    for _, base, _ in filas:
        assert 'conf:probe' not in by[base]['tags'], base
    presets['t565-confianza']['minutes'] = 4
    presets['t565-confianza-mods']['minutes'] = 4
    assert len(presets['t565-confianza']['scenarios']) == 4 and len(presets['t565-confianza-mods']['scenarios']) == 2
    save(d); print(','.join(presets))

def gen_blazeprio554(seeds=30):
    """F554 (O7): ¿paga marcar los blazes como prioridad cuando llegan a media pelea? scenario(sid, 'zombie', 'linea',
    'base', N), blue.rank = 5, minutes 3, tags redWave:K:8 + redWaveKind:blaze (Java solo sim). Filas z24b8 (N = 32,
    K = 8) y z32b12 (N = 44, K = 12); brazos base / prio (+ prio:shield, Java solo sim). Preset t554-blaze-prio,
    4 filas, n = 30, sin mods, seed 77500 pareada."""
    d = load()
    new, ids = [], []
    for short, n, k in (('z24b8', 32, 8), ('z32b12', 44, 12)):
        pair = []
        for arm in ('base', 'prio'):
            sid = f't554-{short}-{arm}'
            sc = scenario(sid, 'zombie', 'linea', 'base', n)
            sc['blue']['rank'] = 5
            sc['minutes'] = 3
            sc['tags'] += [f'redWave:{k}:8', 'redWaveKind:blaze']
            if arm == 'prio':
                sc['tags'].append('prio:shield')
            sc['note'] = f'F554: {n - k} zombis + {k} blazes a los 8 s contra {sc["blue"]["count"]} guardias rango 5, {arm}'
            new.append(sc); ids.append(sid); pair.append(sc)
        a = json.loads(json.dumps({x: v for x, v in pair[0].items() if x not in ('id', 'note')}))
        b = json.loads(json.dumps({x: v for x, v in pair[1].items() if x not in ('id', 'note')}))
        b['tags'].remove('prio:shield')
        assert a == b and 'prio:shield' not in a['tags'], short
        assert a['red']['count'] == n and a['red']['kind'] == 'zombie' and a['blue']['rank'] == 5, short
    assert len(ids) == 4
    presets = {'t554-blaze-prio': {'scenarios': ids, 'seeds': seeds, 'minutes': 3}}
    replace_round(d, 't554-', new, presets)
    save(d); print(','.join(presets))

def gen_causa597(seeds=30):
    """F597 (O3): ¿de dónde viene la mejora en casa (F594)? Copias exactas de t530-paq-casa-def: casa-def (tal cual),
    casa-offlw (+ off:leaderWait, F571), casa-offwh (+ off:weaponOnHit, F567). Preset t597-causa, 3 filas, n = 30,
    2 min, mods=bestiario, seed 72300 pareada (la de F590). Sin Java."""
    d = load()
    rows = (('t597-casa-def', 't530-paq-casa-def', {}),
            ('t597-casa-offlw', 't530-paq-casa-def', {'tags': ['off:leaderWait']}),
            ('t597-casa-offwh', 't530-paq-casa-def', {'tags': ['off:weaponOnHit']}))
    presets = _copies(d, rows, 't597-', 'F597', lambda sid: 't597-causa', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    base = by['t530-paq-casa-def']
    assert not any(t.startswith('off:') and t != 'off:morale' for t in base['tags'])
    for sid, _, ch in rows:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = json.loads(json.dumps({k: v for k, v in base.items() if k not in ('id', 'note')}))
        b['tags'] = b['tags'] + list(ch.get('tags', ()))
        if a != b:
            raise SystemExit(f'F597: {sid} difiere de t530-paq-casa-def + {ch}; no se guarda nada')
    presets['t597-causa']['minutes'] = 2
    assert len(presets['t597-causa']['scenarios']) == 3
    save(d); print(','.join(presets))

def gen_o3juego606(seeds=30):
    """F606 (O3): ¿la orden HUIR del juego salva lo mismo que RETIRARSE + retreat:flee? Copias exactas de
    t597-casa-def: casa-flee (tal cual, control), casa-huir (instruction:RETIRARSE -> instruction:HUIR, sin
    retreat:flee, en su sitio) y casa-rf (sin retreat:flee: el RETIRARSE del juego). Preset t606-o3juego, 3 filas,
    n = 30, 2 min, mods=bestiario, seed 72300 pareada (la de F590 / F597). Sin Java."""
    d = load()
    base = 't597-casa-def'
    rows = (('t606-casa-flee', base, {}), ('t606-casa-huir', base, {}), ('t606-casa-rf', base, {}))
    presets = _copies(d, rows, 't606-', 'F606', lambda sid: 't606-o3juego', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    bt = by[base]['tags']
    assert bt.count('instruction:RETIRARSE') == 1 and bt.count('retreat:flee') == 1, base
    assert not any(t.startswith('ordChain:') for t in bt), base
    huir, rf = by['t606-casa-huir'], by['t606-casa-rf']
    huir['tags'] = ['instruction:HUIR' if t == 'instruction:RETIRARSE' else t for t in huir['tags'] if t != 'retreat:flee']
    huir['note'] = f'F606: copia de {base}, instruction:RETIRARSE -> instruction:HUIR, sin retreat:flee'
    rf['tags'] = [t for t in rf['tags'] if t != 'retreat:flee']
    rf['note'] = f'F606: copia de {base}, sin retreat:flee (RETIRARSE del juego)'
    want = {'t606-casa-flee': list(bt),
            't606-casa-huir': ['instruction:HUIR' if t == 'instruction:RETIRARSE' else t for t in bt if t != 'retreat:flee'],
            't606-casa-rf': [t for t in bt if t != 'retreat:flee']}
    for sid, tags in want.items():  # control del generador: fila = base con esas etiquetas, nada más cambia
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = json.loads(json.dumps({k: v for k, v in by[base].items() if k not in ('id', 'note')}))
        b['tags'] = tags
        if a != b:
            raise SystemExit(f'F606: {sid} difiere de {base} + cambio pedido; no se guarda nada')
    assert 'retreat:flee' not in huir['tags'] and 'instruction:HUIR' in huir['tags'], 'huir'
    presets['t606-o3juego']['minutes'] = 2
    assert len(presets['t606-o3juego']['scenarios']) == 3
    save(d); print(','.join(presets))

def gen_donde610(seeds=30):
    """F610 (O3): ¿dónde paga RETIRARSE? Copias exactas de t606-casa-huir (huir), t606-casa-rf (rf) y
    t606-casa-rf sin instruction:RETIRARSE ni instructionAt:0 (pelea; = t530-paq-pelear-def, se comprueba), cambiando
    solo red.count en {16, 32, 80}. Preset t610-donde, 9 filas, n = 30, 2 min, mods=bestiario, seed 73300 pareada
    (2.º lote de F606 en r80). Sin Java."""
    d = load()
    by0 = {sc['id']: sc for sc in d['scenarios']}
    pelea_tags = [t for t in by0['t606-casa-rf']['tags'] if t not in ('instruction:RETIRARSE', 'instructionAt:0')]
    assert len(pelea_tags) == len(by0['t606-casa-rf']['tags']) - 2
    p530 = {k: v for k, v in by0['t530-paq-pelear-def'].items() if k not in ('id', 'note')}
    prf = json.loads(json.dumps({k: v for k, v in by0['t606-casa-rf'].items() if k not in ('id', 'note')}))
    prf['tags'] = pelea_tags
    assert p530 == prf, 'F610: t530-paq-pelear-def ya no es t606-casa-rf sin la instrucción'
    rows = []
    for r in (16, 32, 80):
        rows += [(f't610-r{r}-huir', 't606-casa-huir', {'red': r}), (f't610-r{r}-rf', 't606-casa-rf', {'red': r}),
                 (f't610-r{r}-pelea', 't606-casa-rf', {'red': r})]
    presets = _copies(d, tuple(rows), 't610-', 'F610', lambda sid: 't610-donde', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for r in (16, 32, 80):
        pe = by[f't610-r{r}-pelea']
        pe['tags'] = list(pelea_tags)
        pe['note'] = f'F610: copia de t606-casa-rf sin instruction:RETIRARSE ni instructionAt:0 (= t530-paq-pelear-def), red = {r}'
    for sid, base, ch in rows:  # control del generador: fila = base con red.count (y en pelea sin la instrucción)
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = json.loads(json.dumps({k: v for k, v in by[base].items() if k not in ('id', 'note')}))
        b['red']['count'] = ch['red']
        if sid.endswith('-pelea'):
            b['tags'] = list(pelea_tags)
        if a != b:
            raise SystemExit(f'F610: {sid} difiere de {base} + cambio pedido; no se guarda nada')
    assert by['t610-r80-huir']['red']['count'] == 80 and by['t610-r16-rf']['red']['count'] == 16
    presets['t610-donde']['minutes'] = 2
    assert len(presets['t610-donde']['scenarios']) == 9
    save(d); print(','.join(presets))

def gen_stand611(seeds=30):
    """F611 (O3): RETIRARSE con retreat:stand (replegarse al refugio con FALLBACK y plantarse en él con HOLD_FIRM).
    Copias exactas (assert) de F610 para R en {16, 32, 80}: pelea = t610-rR-pelea, huir = t610-rR-huir,
    stand = t610-rR-rf + retreat:stand + retreat:compact (la casa mide 5 bloques por dentro: la LINE de 8 quedaría
    fuera del muro; con compact el HOLD de llegada es un TESTUDO 4 x 2). Preset t611-stand, 9 filas, n = 30, 2 min,
    mods=bestiario, seed 73300 (pareada con F610)."""
    d = load()
    rows = []
    for r in (16, 32, 80):
        rows += [(f't611-r{r}-pelea', f't610-r{r}-pelea', {}), (f't611-r{r}-huir', f't610-r{r}-huir', {}),
                 (f't611-r{r}-stand', f't610-r{r}-rf', {'tags': ['retreat:stand', 'retreat:compact']})]
    presets = _copies(d, tuple(rows), 't611-', 'F611', lambda sid: 't611-stand', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, base, ch in rows:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = json.loads(json.dumps({k: v for k, v in by[base].items() if k not in ('id', 'note')}))
        for t in ch.get('tags', ()):
            assert t not in b['tags'], (base, t)
        b['tags'] += list(ch.get('tags', ()))
        if a != b:
            raise SystemExit(f'F611: {sid} difiere de {base} + {ch}; no se guarda nada')
        assert a['minutes'] == 2 and 'refuge:house' in a['tags'], sid
    assert 'instruction:RETIRARSE' in by['t611-r16-stand']['tags'] and 'instruction:RETIRARSE' not in by['t611-r16-pelea']['tags']
    assert by['t611-r80-stand']['red']['count'] == 80
    presets['t611-stand']['minutes'] = 2
    assert len(presets['t611-stand']['scenarios']) == 9
    save(d); print(','.join(presets))

def gen_rout612(seeds=30):
    """F612 (O11): el guardia enemigo roto sigue siendo blanco (rout:target, Java solo sim). Copias exactas (assert) de
    t604-m75-ns: ctl = tal cual; rout = + rout:target; avz = + unit:15 + unitInstr:U1=AVANZAR@15 (sin Java);
    rout-avz = las dos. Preset t612-rout, 4 filas, n = 30, 3 min, sin mods, seed 83600 (pareada con F601/F604/F609)."""
    d = load()
    base = 't604-m75-ns'
    avz = ['unit:15', 'unitInstr:U1=AVANZAR@15']
    rows = (('t612-ctl', base, {}),
            ('t612-rout', base, {'tags': ['rout:target']}),
            ('t612-avz', base, {'tags': avz}),
            ('t612-rout-avz', base, {'tags': ['rout:target'] + avz}))
    presets = _copies(d, rows, 't612-', 'F612', lambda sid: 't612-rout', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, b0, ch in rows:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = json.loads(json.dumps({k: v for k, v in by[b0].items() if k not in ('id', 'note')}))
        for t in ch.get('tags', ()):
            assert not any(x.split(':')[0] == t.split(':')[0] for x in b['tags']), (b0, t)
        b['tags'] += list(ch.get('tags', ()))
        if a != b:
            raise SystemExit(f'F612: {sid} difiere de {b0} + {ch}; no se guarda nada')
        assert a['minutes'] == 3 and 'instruction:MANTENER_LINEA' in a['tags'], sid
    presets['t612-rout']['minutes'] = 3
    assert len(presets['t612-rout']['scenarios']) == 4
    save(d); print(','.join(presets))

def gen_rout613(seeds=30):
    """F613 (O11): rematar al roto, versión de juego (memoria de hostilidad de 60 s, [combat] routTarget / rout:game).
    Copias exactas (assert) de t604-m75-ns: ctl = tal cual; sim = + rout:target (F612, sin memoria); game = + rout:game.
    Preset t613-rout, 3 filas, n = 30, 3 min, sin mods, seed 84700 (nueva; la misma en las 3 filas)."""
    d = load()
    base = 't604-m75-ns'
    rows = (('t613-ctl', base, {}),
            ('t613-sim', base, {'tags': ['rout:target']}),
            ('t613-game', base, {'tags': ['rout:game']}))
    presets = _copies(d, rows, 't613-', 'F613', lambda sid: 't613-rout', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, b0, ch in rows:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = json.loads(json.dumps({k: v for k, v in by[b0].items() if k not in ('id', 'note')}))
        for t in ch.get('tags', ()):
            assert not any(x.split(':')[0] == t.split(':')[0] for x in b['tags']), (b0, t)
        b['tags'] += list(ch.get('tags', ()))
        if a != b:
            raise SystemExit(f'F613: {sid} difiere de {b0} + {ch}; no se guarda nada')
        assert a['minutes'] == 3 and 'instruction:MANTENER_LINEA' in a['tags'], sid
    presets['t613-rout']['minutes'] = 3
    assert len(presets['t613-rout']['scenarios']) == 3
    save(d); print(','.join(presets))

def gen_vida652(seeds=8):
    """F652 (O11): prueba de vida de [combat] routTarget = true por defecto. Copias exactas (assert) de t613-game sin la
    etiqueta rout:game (es decir t613-ctl / t604-m75-ns tal cual: la regla por la clave del juego) y la misma con
    off:routTarget. Preset t652-vida, 2 filas, n = 8, 3 min, sin mods, seed 90750."""
    d = load()
    base = 't613-game'
    rows = (('t652-def', base, {'dropTags': ['rout:game']}),
            ('t652-off', base, {'dropTags': ['rout:game'], 'tags': ['off:routTarget']}))
    presets = _copies(d, rows, 't652-', 'F652', lambda sid: 't652-vida', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    ctl = {k: v for k, v in by['t613-ctl'].items() if k not in ('id', 'note')}
    for sid, b0, ch in rows:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = json.loads(json.dumps(ctl))
        b['tags'] += list(ch.get('tags', ()))
        if a != b:
            raise SystemExit(f'F652: {sid} difiere de t613-ctl + {ch}; no se guarda nada')
        assert 'rout:game' not in a['tags'] and a['minutes'] == 3, sid
    assert len(presets['t652-vida']['scenarios']) == 2
    save(d); print(','.join(presets))

def gen_guerra656(seeds=30):
    """F656 (O11): guerra declarada en el cebo. Copias (assert) que solo añaden war:foreign (F641, ya en SimRunner):
    avz-sc-enf = t636-avz-sc-enf (control), avz-sc-w = t636-avz-sc + war:foreign, avz-sc-enf-w = t636-avz-sc-enf +
    war:foreign, m80 = t623-m80, m80-w = t623-m80 + war:foreign. Preset t656-guerra, n = 30, sin mods, seed 87300.
    El preset t656-reg-w no se genera: ninguna fila de la regresión (tools/regresion.py) tiene guardias de dos dueños
    (todas son mobs contra azul), así que war:foreign no las cambia."""
    d = load()
    rows = (('t656-avz-sc-enf', 't636-avz-sc-enf', {}),
            ('t656-avz-sc-w', 't636-avz-sc', {'tags': ['war:foreign']}),
            ('t656-avz-sc-enf-w', 't636-avz-sc-enf', {'tags': ['war:foreign']}),
            ('t656-m80', 't623-m80', {}),
            ('t656-m80-w', 't623-m80', {'tags': ['war:foreign']}))
    by0 = {sc['id']: sc for sc in d['scenarios']}
    for _, b0, _ in rows:
        assert b0 in by0, b0
        assert 'war:foreign' not in by0[b0]['tags'], b0
    presets = _copies(d, rows, 't656-', 'F656', lambda sid: 't656-guerra', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    strip = lambda sc: {k: v for k, v in sc.items() if k not in ('id', 'note')}
    for sid, b0, ch in rows:
        b = json.loads(json.dumps(strip(by[b0])))
        b['tags'] = b['tags'] + list(ch.get('tags', ()))
        if strip(by[sid]) != b:
            raise SystemExit(f'F656: {sid} difiere de {b0} + {ch}; no se guarda nada')
        assert ('war:foreign' in by[sid]['tags']) == sid.endswith('-w'), sid
    assert len(presets['t656-guerra']['scenarios']) == 5
    save(d); print(','.join(presets))

def gen_puerta616(seeds=30):
    """F616 (O3): RETIRARSE a la puerta con correa de verdad (stand:leash, Java solo sim: correa 3 para el cuerpo a
    cuerpo plantado, sin blanco fuera de la vista, punto 2 bloques dentro de la puerta, puerta abierta). Copias exactas
    (assert) de F611 para R en {16, 32, 80}: pelea = t611-rR-pelea, huir = t611-rR-huir, puerta = t611-rR-stand +
    stand:leash + hold:nokite. Preset t616-puerta, 9 filas, n = 30, 2 min, mods=bestiario, seed 73300."""
    d = load()
    rows = []
    for r in (16, 32, 80):
        rows += [(f't616-r{r}-pelea', f't611-r{r}-pelea', {}), (f't616-r{r}-huir', f't611-r{r}-huir', {}),
                 (f't616-r{r}-puerta', f't611-r{r}-stand', {'tags': ['stand:leash', 'hold:nokite']})]
    presets = _copies(d, tuple(rows), 't616-', 'F616', lambda sid: 't616-puerta', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, base, ch in rows:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = json.loads(json.dumps({k: v for k, v in by[base].items() if k not in ('id', 'note')}))
        for t in ch.get('tags', ()):
            assert t not in b['tags'], (base, t)
        b['tags'] += list(ch.get('tags', ()))
        if a != b:
            raise SystemExit(f'F616: {sid} difiere de {base} + {ch}; no se guarda nada')
        assert a['minutes'] == 2 and 'refuge:house' in a['tags'], sid
    assert 'retreat:stand' in by['t616-r16-puerta']['tags'] and 'stand:leash' not in by['t616-r16-pelea']['tags']
    assert by['t616-r80-puerta']['red']['count'] == 80
    presets['t616-puerta']['minutes'] = 2
    assert len(presets['t616-puerta']['scenarios']) == 9
    save(d); print(','.join(presets))

def gen_hueco620(seeds=30):
    """F620 (O3): RETIRARSE a un hueco sin puerta (stand:gap, Java solo sim: las dos casillas de la puerta del refugio
    quedan en aire). Copias exactas (assert) de F616 para R en {16, 32, 80}: pelea = t616-rR-pelea, huir =
    t616-rR-huir, hueco = t616-rR-puerta + stand:gap. Preset t620-hueco, 9 filas, n = 30, 2 min, mods=bestiario,
    seed 73300 (pareada con F611/F616)."""
    d = load()
    rows = []
    for r in (16, 32, 80):
        rows += [(f't620-r{r}-pelea', f't616-r{r}-pelea', {}), (f't620-r{r}-huir', f't616-r{r}-huir', {}),
                 (f't620-r{r}-hueco', f't616-r{r}-puerta', {'tags': ['stand:gap']})]
    presets = _copies(d, tuple(rows), 't620-', 'F620', lambda sid: 't620-hueco', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, base, ch in rows:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = json.loads(json.dumps({k: v for k, v in by[base].items() if k not in ('id', 'note')}))
        for t in ch.get('tags', ()):
            assert t not in b['tags'], (base, t)
        b['tags'] += list(ch.get('tags', ()))
        if a != b:
            raise SystemExit(f'F620: {sid} difiere de {base} + {ch}; no se guarda nada')
        assert a['minutes'] == 2 and 'refuge:house' in a['tags'], sid
    assert 'stand:leash' in by['t620-r16-hueco']['tags'] and 'stand:gap' not in by['t620-r16-pelea']['tags']
    assert by['t620-r80-hueco']['red']['count'] == 80
    presets['t620-hueco']['minutes'] = 2
    assert len(presets['t620-hueco']['scenarios']) == 9
    save(d); print(','.join(presets))

def gen_cebo621(seeds=30):
    """F621 (O11): un cebo montado que empieza adelantado. Copias (assert) de t583-p-linea40 con distance 80, unit:1,
    lure:4 y azul mix:melee=8,archer=3,archer@m=4 (mixRole: 0-7 espada, 8-10 arco, 11-14 arco a caballo = U12-U15 =
    lure:4). m0 = control; m-fila = U12-U15 HOSTIGAR@0; m-fwd = + lure:fwd:45 (Java solo sim: los lure:N nacen 45
    bloques por delante, hacia el rojo); p-fwd = m-fwd con los 4 a pie (archer=7). Preset t621-cebo-fwd, n = 30,
    3 min, sin mods, seed 85100."""
    d = load()
    base = 't583-p-linea40'
    mm, mp = 'mix:melee=8,archer=3,archer@m=4', 'mix:melee=8,archer=7'
    hos = 'unitInstr:U12=HOSTIGAR@0,U13=HOSTIGAR@0,U14=HOSTIGAR@0,U15=HOSTIGAR@0'
    rows = (('t621-m0', base, {'tags': ['unit:1', 'lure:4'], 'blueSpec': {'role': mm}, 'distance': 80}),
            ('t621-m-fila', base, {'tags': ['unit:1', hos, 'lure:4'], 'blueSpec': {'role': mm}, 'distance': 80}),
            ('t621-m-fwd', base, {'tags': ['unit:1', hos, 'lure:4', 'lure:fwd:45'], 'blueSpec': {'role': mm},
                                  'distance': 80}),
            ('t621-p-fwd', base, {'tags': ['unit:1', hos, 'lure:4', 'lure:fwd:45'], 'blueSpec': {'role': mp},
                                  'distance': 80}))
    presets = _copies(d, rows, 't621-', 'F621', lambda sid: 't621-cebo-fwd', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, b0, ch in rows:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = json.loads(json.dumps({k: v for k, v in by[b0].items() if k not in ('id', 'note')}))
        for t in ch['tags']:
            assert not any(x.startswith('lure:') or x.startswith('unit') for x in b['tags']), (b0, t)
        b['tags'] += ch['tags']
        b['blue']['role'] = ch['blueSpec']['role']
        b['distance'] = 80
        if a != b:
            raise SystemExit(f'F621: {sid} difiere de {b0} + {ch}; no se guarda nada')
        assert a['blue']['count'] == 15 and 'off:group:red' in a['tags'] and a['minutes'] == 3, sid
        assert 'instruction:MANTENER_LINEA' in a['tags'] and 'hold:firm' in a['tags'] and 'ordResp' in a['tags'], sid
    presets['t621-cebo-fwd']['minutes'] = 3
    assert len(presets['t621-cebo-fwd']['scenarios']) == 4
    save(d); print(','.join(presets))

def gen_dist623(seeds=30):
    """F623 (O11): ¿gana el control de F621 por la distancia o por los caballos? 2x2 con 2.a semilla. Copias (assert)
    de t583-p-linea40 con unit:1 + lure:4 (solo mide): m80 = distance 80 + mix:melee=8,archer=3,archer@m=4 (= t621-m0,
    assert salvo id/nota); p80 = distance 80 + mix:melee=8,archer=7; m40 / p40 = lo mismo con la distance 40 de la
    base (sin tocar). Preset t623-dist-caballo, n = 30, 3 min, sin mods, seed 85900. Sin Java."""
    d = load()
    base = 't583-p-linea40'
    mm, mp = 'mix:melee=8,archer=3,archer@m=4', 'mix:melee=8,archer=7'
    rows = (('t623-m80', base, {'tags': ['unit:1', 'lure:4'], 'blueSpec': {'role': mm}, 'distance': 80}),
            ('t623-p80', base, {'tags': ['unit:1', 'lure:4'], 'blueSpec': {'role': mp}, 'distance': 80}),
            ('t623-m40', base, {'tags': ['unit:1', 'lure:4'], 'blueSpec': {'role': mm}}),
            ('t623-p40', base, {'tags': ['unit:1', 'lure:4'], 'blueSpec': {'role': mp}}))
    presets = _copies(d, rows, 't623-', 'F623', lambda sid: 't623-dist-caballo', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    assert by[base]['distance'] == 40, base
    for sid, b0, ch in rows:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = json.loads(json.dumps({k: v for k, v in by[b0].items() if k not in ('id', 'note')}))
        assert not any(x.startswith('lure:') or x.startswith('unit') for x in b['tags']), b0
        b['tags'] += ch['tags']
        b['blue']['role'] = ch['blueSpec']['role']
        if 'distance' in ch:
            b['distance'] = ch['distance']
        if a != b:
            raise SystemExit(f'F623: {sid} difiere de {b0} + {ch}; no se guarda nada')
        assert a['blue']['count'] == 15 and 'off:group:red' in a['tags'] and a['minutes'] == 3, sid
        assert 'instruction:MANTENER_LINEA' in a['tags'] and 'hold:firm' in a['tags'] and 'ordResp' in a['tags'], sid
    m0 = {k: v for k, v in by['t621-m0'].items() if k not in ('id', 'note')}
    m80 = {k: v for k, v in by['t623-m80'].items() if k not in ('id', 'note')}
    if m0 != m80:
        raise SystemExit('F623: t623-m80 difiere de t621-m0; no se guarda nada')
    assert by['t623-m40']['distance'] == 40 and by['t623-p40']['distance'] == 40
    presets['t623-dist-caballo']['minutes'] = 3
    assert len(presets['t623-dist-caballo']['scenarios']) == 4
    save(d); print(','.join(presets))

def gen_rojo631(seeds=30):
    """F631 (O11, D-0036): ¿se sostiene m80 si el rojo avanza con una orden del juego y no con drive()? Copias (assert)
    de t623-m80: drv = sin cambios (control, rojo por drive()); avz = off:group:red -> redInstruction:AVANZAR (Java solo
    sim: los guardias rojos, una unidad con la instrucción por el mismo camino que la azul; drive() salta el rojo).
    Preset t631-rojo-orden, n = 30, 3 min, sin mods, seed 86900."""
    d = load()
    base = 't623-m80'
    rows = (('t631-drv', base, {}),
            ('t631-avz', base, {'dropTags': ['off:group:red'], 'tags': ['redInstruction:AVANZAR']}))
    presets = _copies(d, rows, 't631-', 'F631', lambda sid: 't631-rojo-orden', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    strip = lambda sc: {k: v for k, v in sc.items() if k not in ('id', 'note')}
    if strip(by['t631-drv']) != strip(by[base]):
        raise SystemExit('F631: t631-drv difiere de t623-m80; no se guarda nada')
    a, b = strip(by['t631-avz']), json.loads(json.dumps(strip(by[base])))
    assert b['tags'].count('off:group:red') == 1 and not any(t.startswith('off:group:red:') for t in b['tags']), base
    b['tags'] = [t for t in b['tags'] if t != 'off:group:red'] + ['redInstruction:AVANZAR']
    if a != b:
        raise SystemExit('F631: t631-avz difiere de t623-m80 + redInstruction:AVANZAR - off:group:red; no se guarda nada')
    assert a['distance'] == 80 and a['minutes'] == 3 and a['blue']['count'] == 15 and a['red']['count'] == 20
    assert 'instruction:MANTENER_LINEA' in a['tags'] and 'hold:firm' in a['tags']
    presets['t631-rojo-orden']['minutes'] = 3
    assert len(presets['t631-rojo-orden']['scenarios']) == 2
    save(d); print(','.join(presets))

def gen_rojo632(seeds=30):
    """F632 (O11, D-0036): reintento de F631 con la unidad roja viva. Copias (assert) de t631-*: drv = t631-drv +
    nostuck; avz = t631-drv + redInstruction:AVANZAR + nostuck (vuelve off:group:red: lo que terminaba la unidad roja
    era el ATTACK de la capa de grupo roja en SimRunner.engage; además engage salta el rojo con redInstructed()).
    Tope 3 min (177 s de pelea >= 150). Preset t632-rojo-orden, n = 30, sin mods, seed 87300."""
    d = load()
    rows = (('t632-drv', 't631-drv', {'tags': ['nostuck']}),
            ('t632-avz', 't631-drv', {'tags': ['redInstruction:AVANZAR', 'nostuck']}))
    presets = _copies(d, rows, 't632-', 'F632', lambda sid: 't632-rojo-orden', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    strip = lambda sc: {k: v for k, v in sc.items() if k not in ('id', 'note')}
    b = json.loads(json.dumps(strip(by['t631-drv'])))
    b['tags'] = b['tags'] + ['nostuck']
    if strip(by['t632-drv']) != b:
        raise SystemExit('F632: t632-drv difiere de t631-drv + nostuck; no se guarda nada')
    a = strip(by['t632-avz'])
    b['tags'] = b['tags'][:-1] + ['redInstruction:AVANZAR', 'nostuck']
    if a != b:
        raise SystemExit('F632: t632-avz difiere de t631-drv + redInstruction:AVANZAR + nostuck; no se guarda nada')
    a631 = strip(by['t631-avz'])
    assert sorted(a['tags']) == sorted(a631['tags'] + ['off:group:red', 'nostuck']), 'F632: avz != t631-avz + off:group:red + nostuck'
    assert a['distance'] == 80 and a['minutes'] == 3 and a['blue']['count'] == 15 and a['red']['count'] == 20
    assert 'off:group:red' in a['tags'] and 'instruction:MANTENER_LINEA' in a['tags'] and 'hold:firm' in a['tags']
    presets['t632-rojo-orden']['minutes'] = 3
    assert len(presets['t632-rojo-orden']['scenarios']) == 2
    save(d); print(','.join(presets))

def gen_avanza633(seeds=30):
    """F633 (O11): AVANZAR se planta y nadie dispara. Copias (assert) de t632-*: drv = t632-drv, avz = t632-avz (las dos
    con la telemetria nueva redFamily/redMode/redGap*/redAct, que no lleva etiqueta), avz-sc = t632-avz + adv:stallCharge
    (Java solo sim: la unidad en AVANZAR que no avanza y no pelea en max(2, cycle) s carga al centro enemigo).
    Preset t633-avanza, n = 30, 3 min, sin mods, seed 87300 (pareada con F632)."""
    d = load()
    rows = (('t633-drv', 't632-drv', {}),
            ('t633-avz', 't632-avz', {}),
            ('t633-avz-sc', 't632-avz', {'tags': ['adv:stallCharge']}))
    presets = _copies(d, rows, 't633-', 'F633', lambda sid: 't633-avanza', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    strip = lambda sc: {k: v for k, v in sc.items() if k not in ('id', 'note')}
    if strip(by['t633-drv']) != strip(by['t632-drv']):
        raise SystemExit('F633: t633-drv difiere de t632-drv; no se guarda nada')
    if strip(by['t633-avz']) != strip(by['t632-avz']):
        raise SystemExit('F633: t633-avz difiere de t632-avz; no se guarda nada')
    b = json.loads(json.dumps(strip(by['t632-avz'])))
    b['tags'] = b['tags'] + ['adv:stallCharge']
    if strip(by['t633-avz-sc']) != b:
        raise SystemExit('F633: t633-avz-sc difiere de t632-avz + adv:stallCharge; no se guarda nada')
    a = strip(by['t633-avz-sc'])
    assert a['distance'] == 80 and a['minutes'] == 3 and a['blue']['count'] == 15 and a['red']['count'] == 20
    assert 'redInstruction:AVANZAR' in a['tags'] and 'nostuck' in a['tags'] and 'off:group:red' in a['tags']
    presets['t633-avanza']['minutes'] = 3
    assert len(presets['t633-avanza']['scenarios']) == 3
    save(d); print(','.join(presets))

def gen_linea634(seeds=30):
    """F634 (O11): la linea en MANTENER_LINEA no dispara al rojo que se acerca. Copias (assert) de t633-*: avz = t633-avz,
    avz-sc = t633-avz-sc (las dos con la telemetria nueva blueTgt30/60/90 y blueNoTgt:<causa>, sin etiqueta), avz-en =
    avz + hold:engageNear, avz-sc-en = avz-sc + hold:engageNear (Java solo sim: cada paso de una unidad HOLD da a cada
    miembro con arma de proyectil sin blanco vivo el enemigo vivo mas cercano a su alcance). Preset t634-linea, n = 30,
    3 min, sin mods, seed 87300 (pareada con F633)."""
    d = load()
    rows = (('t634-avz', 't633-avz', {}),
            ('t634-avz-sc', 't633-avz-sc', {}),
            ('t634-avz-en', 't633-avz', {'tags': ['hold:engageNear']}),
            ('t634-avz-sc-en', 't633-avz-sc', {'tags': ['hold:engageNear']}))
    presets = _copies(d, rows, 't634-', 'F634', lambda sid: 't634-linea', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    strip = lambda sc: {k: v for k, v in sc.items() if k not in ('id', 'note')}
    for new, old in (('t634-avz', 't633-avz'), ('t634-avz-sc', 't633-avz-sc')):
        if strip(by[new]) != strip(by[old]):
            raise SystemExit('F634: %s difiere de %s; no se guarda nada' % (new, old))
    for new, old in (('t634-avz-en', 't633-avz'), ('t634-avz-sc-en', 't633-avz-sc')):
        b = json.loads(json.dumps(strip(by[old])))
        b['tags'] = b['tags'] + ['hold:engageNear']
        if strip(by[new]) != b:
            raise SystemExit('F634: %s difiere de %s + hold:engageNear; no se guarda nada' % (new, old))
    a = strip(by['t634-avz-sc-en'])
    assert a['distance'] == 80 and a['minutes'] == 3 and a['blue']['count'] == 15 and a['red']['count'] == 20
    assert 'adv:stallCharge' in a['tags'] and 'instruction:MANTENER_LINEA' in a['tags'] and 'hold:firm' in a['tags']
    assert 'adv:stallCharge' not in strip(by['t634-avz-en'])['tags']
    presets['t634-linea']['minutes'] = 3
    assert len(presets['t634-linea']['scenarios']) == 4
    save(d); print(','.join(presets))

def gen_pie635(seeds=30):
    """F635 (O11): hold:engageNear quema el cebo montado; que abran fuego solo los arqueros a pie. Copias (assert) de
    t634-*: avz-sc = t634-avz-sc (control), avz-sc-en = t634-avz-sc-en, avz-sc-enf = avz-sc + hold:engageNear:foot,
    avz-enf = t634-avz-en con hold:engageNear:foot en vez de hold:engageNear (Java solo sim: engageNear saltando a todo
    miembro montado, isPassenger; act:engageNearSkipMounted). Preset t635-pie, n = 30, 3 min, sin mods, seed 87300
    (pareada con F633/F634)."""
    d = load()
    rows = (('t635-avz-sc', 't634-avz-sc', {}),
            ('t635-avz-sc-en', 't634-avz-sc-en', {}),
            ('t635-avz-sc-enf', 't634-avz-sc', {'tags': ['hold:engageNear:foot']}),
            ('t635-avz-enf', 't634-avz-en', {'dropTags': ['hold:engageNear'], 'tags': ['hold:engageNear:foot']}))
    presets = _copies(d, rows, 't635-', 'F635', lambda sid: 't635-pie', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    strip = lambda sc: {k: v for k, v in sc.items() if k not in ('id', 'note')}
    for new, old in (('t635-avz-sc', 't634-avz-sc'), ('t635-avz-sc-en', 't634-avz-sc-en')):
        if strip(by[new]) != strip(by[old]):
            raise SystemExit('F635: %s difiere de %s; no se guarda nada' % (new, old))
    b = json.loads(json.dumps(strip(by['t634-avz-sc'])))
    b['tags'] = b['tags'] + ['hold:engageNear:foot']
    if strip(by['t635-avz-sc-enf']) != b:
        raise SystemExit('F635: t635-avz-sc-enf difiere de t634-avz-sc + hold:engageNear:foot; no se guarda nada')
    b = json.loads(json.dumps(strip(by['t634-avz-en'])))
    assert b['tags'].count('hold:engageNear') == 1
    b['tags'] = [t for t in b['tags'] if t != 'hold:engageNear'] + ['hold:engageNear:foot']
    if strip(by['t635-avz-enf']) != b:
        raise SystemExit('F635: t635-avz-enf difiere de t634-avz-en con hold:engageNear:foot; no se guarda nada')
    for sid in ('t635-avz-sc-enf', 't635-avz-enf'):
        assert 'hold:engageNear' not in by[sid]['tags'] and 'hold:engageNear:foot' in by[sid]['tags'], sid
    a = strip(by['t635-avz-sc-enf'])
    assert a['distance'] == 80 and a['minutes'] == 3 and a['blue']['count'] == 15 and a['red']['count'] == 20
    assert 'adv:stallCharge' in a['tags'] and 'instruction:MANTENER_LINEA' in a['tags'] and 'hold:firm' in a['tags']
    assert 'adv:stallCharge' not in strip(by['t635-avz-enf'])['tags']
    presets['t635-pie']['minutes'] = 3
    assert len(presets['t635-pie']['scenarios']) == 4
    save(d); print(','.join(presets))

def gen_cerca636(seeds=30):
    """F636 (O11): la línea abre fuego solo de cerca. Copias (assert) de t635-*: avz-sc = t635-avz-sc (control sin
    fuego), avz-sc-enf = t635-avz-sc-enf (cebo quemado), avz-sc-enf16 / avz-sc-enf24 = avz-sc + hold:engageNear:foot:R
    (Java solo sim: engageNear:foot con alcance de blanco min(arma, R) desde el propio guardia; lure:firstBlueShotS).
    Preset t636-cerca, n = 30, 3 min, sin mods, seed 87300 (pareada con F633-F635)."""
    d = load()
    rows = (('t636-avz-sc', 't635-avz-sc', {}),
            ('t636-avz-sc-enf', 't635-avz-sc-enf', {}),
            ('t636-avz-sc-enf16', 't635-avz-sc', {'tags': ['hold:engageNear:foot:16']}),
            ('t636-avz-sc-enf24', 't635-avz-sc', {'tags': ['hold:engageNear:foot:24']}))
    presets = _copies(d, rows, 't636-', 'F636', lambda sid: 't636-cerca', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    strip = lambda sc: {k: v for k, v in sc.items() if k not in ('id', 'note')}
    for new, old in (('t636-avz-sc', 't635-avz-sc'), ('t636-avz-sc-enf', 't635-avz-sc-enf')):
        if strip(by[new]) != strip(by[old]):
            raise SystemExit('F636: %s difiere de %s; no se guarda nada' % (new, old))
    for r in (16, 24):
        b = json.loads(json.dumps(strip(by['t635-avz-sc'])))
        b['tags'] = b['tags'] + ['hold:engageNear:foot:%d' % r]
        if strip(by['t636-avz-sc-enf%d' % r]) != b:
            raise SystemExit('F636: t636-avz-sc-enf%d difiere de t635-avz-sc + hold:engageNear:foot:%d' % (r, r))
        t = by['t636-avz-sc-enf%d' % r]['tags']
        assert 'hold:engageNear' not in t and 'hold:engageNear:foot' not in t, r
    assert 'hold:engageNear' not in by['t636-avz-sc']['tags']
    a = strip(by['t636-avz-sc-enf16'])
    assert a['distance'] == 80 and a['minutes'] == 3 and a['blue']['count'] == 15 and a['red']['count'] == 20
    assert 'adv:stallCharge' in a['tags'] and 'instruction:MANTENER_LINEA' in a['tags'] and 'hold:firm' in a['tags']
    presets['t636-cerca']['minutes'] = 3
    assert len(presets['t636-cerca']['scenarios']) == 4
    save(d); print(','.join(presets))

def gen_plan637(seeds=30):
    """F637 (O7, plan 1 "sostener y luego avanzar"): ¿llega AVANZAR al contacto contra guardias? Copias (assert) de
    t633-avz con: azul ordChain:MANTENER_LINEA@0,AVANZAR@20 (sin instruction:), rojo redInstruction:MANTENER_LINEA,
    redTier:diamond (igual equipo que el azul), distancia 60. g16 = 16 v 16 (mix:melee=10,archer=6, azul rango 5, rojo
    rango 0); g64 = 64 v 64 (mix:melee=40,archer=24), 5 min; h16 = azul 16 igual contra 24 zombis (sin redInstruction,
    redTier, off:group:red ni mirror). Cada fila sin / con adv:stallCharge (-sc). Preset t637-plan1, n = 30, 3 min (g64:
    5 min por escenario), sin mods, seed 89300."""
    d = load()
    base = 't633-avz'
    chain = 'ordChain:MANTENER_LINEA@0,AVANZAR@20'
    g_drop = ['instruction:', 'redInstruction:', 'redTier:']
    g_tags = [chain, 'redInstruction:MANTENER_LINEA', 'redTier:diamond']
    zombie = {'kind': 'zombie', 'role': 'native', 'rank': 0, 'formation': 'LINE', 'fireMode': 'NORMAL', 'mounted': False}
    rows = []
    for sc in ('', '-sc'):
        extra = ['adv:stallCharge'] if sc else []
        rows.append(('t637-g16' + sc, base, {'dropTags': g_drop, 'tags': g_tags + extra, 'distance': 60, 'blue': 16, 'red': 16,
                     'blueSpec': {'role': 'mix:melee=10,archer=6', 'rank': 5}, 'redSpec': {'role': 'mix:melee=10,archer=6', 'rank': 0}}))
        rows.append(('t637-g64' + sc, base, {'dropTags': g_drop, 'tags': g_tags + extra, 'distance': 60, 'blue': 64, 'red': 64,
                     'minutes': 5, 'blueSpec': {'role': 'mix:melee=40,archer=24', 'rank': 5},
                     'redSpec': {'role': 'mix:melee=40,archer=24', 'rank': 0}}))
        rows.append(('t637-h16' + sc, base, {'dropTags': g_drop + ['off:group:red', 'mirror'], 'tags': [chain] + extra,
                     'distance': 60, 'blue': 16, 'red': 24, 'blueSpec': {'role': 'mix:melee=10,archer=6', 'rank': 5},
                     'redSpec': zombie}))
    presets = _copies(d, rows, 't637-', 'F637', lambda sid: 't637-plan1', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    strip = lambda sc: {k: v for k, v in sc.items() if k not in ('id', 'note')}
    b0 = strip(by[base])
    keep = [t for t in b0['tags'] if not t.startswith(tuple(g_drop))]
    assert len(b0['tags']) - len(keep) == 3, 'F637: t633-avz no tiene instruction/redInstruction/redTier una vez'
    for k in ('g16', 'g64', 'h16'):
        a, s = strip(by['t637-' + k]), strip(by['t637-' + k + '-sc'])
        t = list(a['tags'])
        if s['tags'] != t + ['adv:stallCharge'] or {**s, 'tags': t} != a:
            raise SystemExit('F637: t637-%s-sc difiere de t637-%s + adv:stallCharge; no se guarda nada' % (k, k))
        assert 'adv:stallCharge' not in t and t.count(chain) == 1 and a['distance'] == 60
        assert not any(x.startswith('instruction:') for x in t)
        assert a['blue']['kind'] == 'guard' and a['blue']['rank'] == 5 and a['terrain'] == b0['terrain']
        if k == 'h16':
            assert t == [x for x in keep if x not in ('off:group:red', 'mirror')] + [chain]
            assert a['red']['kind'] == 'zombie' and a['red']['count'] == 24 and a['minutes'] == 3
            assert not any(x.startswith(('redInstruction:', 'redTier:')) for x in t)
        else:
            assert t == keep + g_tags
            n = 16 if k == 'g16' else 64
            assert a['blue']['count'] == n and a['red']['count'] == n and a['red']['rank'] == 0
            assert a['red']['role'] == a['blue']['role'] and a['minutes'] == (3 if n == 16 else 5)
            assert 'tier:diamond' in t and 'redTier:diamond' in t and 'nostuck' in t and 'off:group:red' in t
            assert {k2: v for k2, v in a['red'].items() if k2 not in ('count', 'role', 'rank')} == \
                {k2: v for k2, v in b0['red'].items() if k2 not in ('count', 'role', 'rank')}
    presets['t637-plan1']['minutes'] = 3
    assert len(presets['t637-plan1']['scenarios']) == 6
    save(d); print(','.join(presets))

def gen_pinza642(seeds=30):
    """F642 (O7, pinza con guerra declarada y tiempo para maniobrar): copias con assert de t641-g-asalto-w /
    t641-g-pinza-w cambiando solo distance 30 -> 60 y minutes 3 -> 4; y las mismas con rojo 14 (role
    mix:melee=4,archer=3: el ciclo de mixRole da 8 melee + 6 arqueros; con melee=6,archer=4 daria 10 + 4).
    Preset t642-pinza60, n = 30, sin mods, seed 89900 (pareada con F640/F641)."""
    d = load()
    by = {sc['id']: sc for sc in d['scenarios']}
    new = []
    for arm in ('asalto', 'pinza'):
        src = by['t641-g-%s-w' % arm]
        assert 'war:foreign' in src['tags'] and 'plan:%s' % ('assault' if arm == 'asalto' else 'pincer') in src['tags']
        assert src['distance'] == 30 and src['minutes'] == 3, (src['distance'], src['minutes'])
        assert src['blue']['count'] == 16 and src['red']['count'] == 10 and src['red']['role'] == 'mix:melee=6,archer=4'
        for ctx, red in (('d60', None), ('d60r14', {'count': 14, 'role': 'mix:melee=4,archer=3'})):
            sc = json.loads(json.dumps(src))
            sc['id'] = 't642-%s-%s' % (ctx, arm)
            sc['distance'] = 60
            sc['minutes'] = 4
            if red:
                sc['red'].update(red)
            sc['note'] = 'F642: copia de t641-g-%s-w con distancia 60, 4 min%s' % (arm, ', rojo 14 (8 melee + 6 arqueros)' if red else '')
            new.append(sc)
    ids = ['t642-d60-asalto', 't642-d60-pinza', 't642-d60r14-asalto', 't642-d60r14-pinza']
    new.sort(key=lambda x: ids.index(x['id']))
    assert [x['id'] for x in new] == ids
    presets = {'t642-pinza60': {'scenarios': ids, 'seeds': seeds, 'minutes': 4}}
    replace_round(d, 't642-', new, presets)
    save(d); print(','.join(presets))

def gen_pinza643(seeds=30):
    """F643 (O7, pinza que sostiene su orden): copias con assert de t642-d60r14-asalto (control) y t642-d60r14-pinza
    (sin y con pincer:hold: Plans.simPincerHold, el ala en fase 1 recupera su MOVE si otra orden lo piso y "both"
    mide contra los puntos fijados en la fase 0). Preset t643-pinzahold, n = 30, sin mods, seed 89900 (pareada con
    F640-F642), 4 min, war:foreign, distancia 60, rojo 14."""
    d = load()
    by = {sc['id']: sc for sc in d['scenarios']}
    new = []
    for arm, src_id, extra in (('asalto', 't642-d60r14-asalto', []), ('pinza', 't642-d60r14-pinza', []),
                               ('pinza-hold', 't642-d60r14-pinza', ['pincer:hold'])):
        src = by[src_id]
        assert 'war:foreign' in src['tags'] and 'blueforce' in src['tags'], src['tags']
        assert src['distance'] == 60 and src['minutes'] == 4 and src['red']['count'] == 14
        assert src['blue']['count'] == 16
        assert 'pincer:hold' not in src['tags']
        sc = json.loads(json.dumps(src))
        sc['id'] = 't643-%s' % arm
        sc['tags'] = src['tags'] + extra
        sc['note'] = 'F643: copia de %s%s' % (src_id, ' con pincer:hold' if extra else '')
        new.append(sc)
    ids = ['t643-asalto', 't643-pinza', 't643-pinza-hold']
    assert [x['id'] for x in new] == ids
    assert 'plan:pincer' in new[2]['tags'] and 'pincer:hold' in new[2]['tags'] and new[2]['blue']['count'] == 16
    presets = {'t643-pinzahold': {'scenarios': ids, 'seeds': seeds, 'minutes': 4}}
    replace_round(d, 't643-', new, presets)
    save(d); print(','.join(presets))

def gen_pinza644(seeds=30):
    """F644 (O7, ala en marcha que no se para a pelear): copias con assert de t643-asalto (control), t643-pinza-hold
    (= F643 -hold, control) y t643-pinza-hold + pincer:march (Plans.simPincerMarch: en la fase 1 un guardia del ala a
    mas de 7 bloques de su punto queda en alto el fuego, levantado a 7, en el golpe y al empezar la corrida siguiente).
    Preset t644-pinzamarcha, n = 30, sin mods, seed 89900 (pareada con F640-F643), 4 min, war:foreign, distancia 60,
    rojo 14, azul 16."""
    d = load()
    by = {sc['id']: sc for sc in d['scenarios']}
    new = []
    for arm, src_id, extra in (('asalto', 't643-asalto', []), ('pinza-hold', 't643-pinza-hold', []),
                               ('pinza-march', 't643-pinza-hold', ['pincer:march'])):
        src = by[src_id]
        assert 'war:foreign' in src['tags'] and 'blueforce' in src['tags'], src['tags']
        assert src['distance'] == 60 and src['minutes'] == 4 and src['red']['count'] == 14
        assert src['blue']['count'] == 16
        assert 'pincer:march' not in src['tags']
        sc = json.loads(json.dumps(src))
        sc['id'] = 't644-%s' % arm
        sc['tags'] = src['tags'] + extra
        sc['note'] = 'F644: copia de %s%s' % (src_id, ' con pincer:march' if extra else '')
        new.append(sc)
    ids = ['t644-asalto', 't644-pinza-hold', 't644-pinza-march']
    assert [x['id'] for x in new] == ids
    assert 'plan:assault' in new[0]['tags'] or 'plan:pincer' not in new[0]['tags']
    for x in new[1:]:
        assert 'plan:pincer' in x['tags'] and 'pincer:hold' in x['tags'] and x['blue']['count'] == 16
    assert 'pincer:march' in new[2]['tags'] and 'pincer:march' not in new[1]['tags']
    presets = {'t644-pinzamarcha': {'scenarios': ids, 'seeds': seeds, 'minutes': 4}}
    replace_round(d, 't644-', new, presets)
    save(d); print(','.join(presets))

def gen_pinza645(seeds=30):
    """F645 (O7, pinza que llega contra un rojo que no tira): copias con assert de t644-asalto, t644-pinza-hold y
    t644-pinza-march cambiando solo el rojo a role = melee, en dos tamanos (m14 = 14, m20 = 20). Todo lo demas igual
    (war:foreign, distancia 60, 4 min, azul 16, redInstruction:MANTENER_LINEA, nostuck). Preset t645-pinzarojomelee,
    n = 30, sin mods, seed 89900 (pareada con F640-F644)."""
    d = load()
    by = {sc['id']: sc for sc in d['scenarios']}
    new = []
    for ctx, count in (('m14', 14), ('m20', 20)):
        for arm in ('asalto', 'pinza-hold', 'pinza-march'):
            src_id = 't644-%s' % arm
            src = by[src_id]
            assert 'war:foreign' in src['tags'] and 'blueforce' in src['tags'] and 'nostuck' in src['tags'], src['tags']
            assert 'redInstruction:MANTENER_LINEA' in src['tags']
            assert src['distance'] == 60 and src['minutes'] == 4 and src['red']['count'] == 14
            assert src['blue']['count'] == 16
            sc = json.loads(json.dumps(src))
            sc['id'] = 't645-%s-%s' % (ctx, arm)
            sc['red']['role'] = 'melee'
            sc['red']['count'] = count
            sc['note'] = 'F645: copia de %s con rojo role = melee, count = %d' % (src_id, count)
            new.append(sc)
    ids = ['t645-%s-%s' % (c, a) for c in ('m14', 'm20') for a in ('asalto', 'pinza-hold', 'pinza-march')]
    assert [x['id'] for x in new] == ids
    for x in new:
        assert x['blue']['count'] == 16 and x['red']['role'] == 'melee' and x['red']['count'] in (14, 20)
        assert ('pincer:march' in x['tags']) == x['id'].endswith('-march'), x['id']
        assert ('plan:pincer' in x['tags']) == ('pinza' in x['id']), x['id']
    presets = {'t645-pinzarojomelee': {'scenarios': ids, 'seeds': seeds, 'minutes': 4}}
    replace_round(d, 't645-', new, presets)
    save(d); print(','.join(presets))

def gen_pinza646(seeds=30):
    """F646 (O7, pinza que marcha pero se defiende): copias con assert de t645-m20-asalto / t645-m20-pinza-march
    (rojo melee 20) y t644-asalto / t644-pinza-march (rojo 14 mixto con arqueros); las -march-guard anaden
    pincer:march:guard (Plans.simPincerMarchGuard: un guardia del ala golpeado en los ultimos 40 ticks no se retiene en
    alto el fuego; si lo estaba se le levanta, contador pincerMarchSelfDef). Preset t646-pinzadefensa, n = 30, sin
    mods, seed 89900 (pareada con F640-F645), 4 min, war:foreign, distancia 60, azul 16."""
    d = load()
    by = {sc['id']: sc for sc in d['scenarios']}
    new = []
    for ctx, src_a, src_m, rcount, rrole in (('m20', 't645-m20-asalto', 't645-m20-pinza-march', 20, 'melee'),
                                            ('r14', 't644-asalto', 't644-pinza-march', 14, None)):
        for arm, src_id, extra in (('asalto', src_a, []), ('march', src_m, []), ('march-guard', src_m, ['pincer:march:guard'])):
            src = by[src_id]
            assert 'war:foreign' in src['tags'] and 'blueforce' in src['tags'] and 'nostuck' in src['tags'], src['tags']
            assert src['distance'] == 60 and src['minutes'] == 4 and src['red']['count'] == rcount
            assert src['blue']['count'] == 16
            assert (src['red'].get('role') == 'melee') == (rrole == 'melee'), src['red']
            assert 'pincer:march:guard' not in src['tags']
            assert ('pincer:march' in src['tags']) == (arm != 'asalto'), src_id
            sc = json.loads(json.dumps(src))
            sc['id'] = 't646-%s-%s' % (ctx, arm)
            sc['tags'] = src['tags'] + extra
            sc['note'] = 'F646: copia de %s%s' % (src_id, ' con pincer:march:guard' if extra else '')
            new.append(sc)
    ids = ['t646-%s-%s' % (c, a) for c in ('m20', 'r14') for a in ('asalto', 'march', 'march-guard')]
    assert [x['id'] for x in new] == ids
    for x in new:
        assert x['blue']['count'] == 16
        assert ('pincer:march:guard' in x['tags']) == x['id'].endswith('-march-guard'), x['id']
        assert ('plan:pincer' in x['tags']) == ('march' in x['id']), x['id']
        if 'march' in x['id']:
            assert 'pincer:hold' in x['tags'] and 'pincer:march' in x['tags'], x['id']
    presets = {'t646-pinzadefensa': {'scenarios': ids, 'seeds': seeds, 'minutes': 4}}
    replace_round(d, 't646-', new, presets)
    save(d); print(','.join(presets))

def gen_yunque647(seeds=30):
    """F647 (O7, plan 2: la linea aguanta y dos alas escondidas saltan a la vez): azul 24 guardias mix:melee=1,archer=1
    rango 5 en 3 unidades de 8 (unit:8), blueforce, noscn, tier:diamond, mirror, nostuck, nodrive (nodrive solo aparta
    al azul de SimRunner.drive: el rojo se conduce igual salvo con redInstruction). Tres planes: plan:assault,
    plan:hold y plan:anvil2 + ambushwait:20:0 (SimExtras#planJson: HOLD + dos AMBUSH desde U1, U2 LEFT y U3 RIGHT,
    CONTACT 4 s). Contexto v = rojo 24 vindicadores; g = rojo 20 guardias melee rango 0, redTier:diamond,
    off:group:red, war:foreign, sin redInstruction. Preset t647-yunque, n = 30, sin mods, seed 90100, distancia 30,
    4 min."""
    d = load()
    base = ['blueforce', 'unit:8', 'noscn', 'tier:diamond', 'mirror', 'nostuck', 'nodrive']
    blue = {'kind': 'guard', 'count': 24, 'role': 'mix:melee=1,archer=1', 'rank': 5}
    ctxs = (('v', {'kind': 'vindicator', 'count': 24, 'role': 'melee'}, []),
            ('g', {'count': 20, 'role': 'melee', 'rank': 0}, ['off:group:red', 'war:foreign', 'redTier:diamond']))
    arms = (('asalto', ['plan:assault']), ('linea', ['plan:hold']), ('yunque', ['plan:anvil2', 'ambushwait:20:0']))
    new = []
    for ctx, red, extra in ctxs:
        for arm, plan in arms:
            new.append({'id': 't647-%s-%s' % (ctx, arm), 'terrain': 'flat', 'distance': 30, 'position': 'front',
                        'minutes': 4, 'tags': base + extra + plan,
                        'note': 'F647: plan 2 (linea + dos alas AMBUSH) frente a asalto y linea, rojo %s' % ctx,
                        'blue': dict(blue), 'red': dict(red)})
    ids = ['t647-%s-%s' % (c, a) for c in ('v', 'g') for a in ('asalto', 'linea', 'yunque')]
    assert [x['id'] for x in new] == ids
    for x in new:
        assert x['blue']['count'] == 24
        assert ('plan:anvil2' in x['tags']) == x['id'].endswith('-yunque'), x['id']
        assert ('ambushwait:20:0' in x['tags']) == x['id'].endswith('-yunque'), x['id']
        assert not any(t.startswith('redInstruction:') for t in x['tags'])
        assert sum(t.startswith('plan:') for t in x['tags']) == 1
    presets = {'t647-yunque': {'scenarios': ids, 'seeds': seeds, 'minutes': 4}}
    replace_round(d, 't647-', new, presets)
    save(d); print(','.join(presets))

def gen_yunque648(seeds=30):
    """F648 (O7, plan 2 contra un rojo superior): copias con assert de t647-g-asalto / -linea / -yunque; el rojo pasa a
    rango 5 (igual que el azul) y a 32 o 40 guardias melee (redTier:diamond, off:group:red, war:foreign como F647).
    Sin contexto v. Azul identico a F647 (24, unit:8, rango 5, diamante, nodrive). Preset t648-yunque-sup, n = 30,
    sin mods, seed 90200, 5 min. Ids t648-r32-<brazo> y t648-r40-<brazo>."""
    import copy
    d = load()
    src = {x['id']: x for x in d['scenarios'] if x['id'].startswith('t647-g-')}
    arms = ('asalto', 'linea', 'yunque')
    assert sorted(src) == sorted('t647-g-' + a for a in arms), sorted(src)
    new = []
    for size in (32, 40):
        for arm in arms:
            x = copy.deepcopy(src['t647-g-' + arm])
            assert x['blue'] == {'kind': 'guard', 'count': 24, 'role': 'mix:melee=1,archer=1', 'rank': 5}, x['blue']
            assert x['red'] == {'count': 20, 'role': 'melee', 'rank': 0}, x['red']
            for t in ('off:group:red', 'war:foreign', 'redTier:diamond', 'unit:8', 'tier:diamond', 'nodrive'):
                assert t in x['tags'], (x['id'], t)
            x['id'] = 't648-r%d-%s' % (size, arm)
            x['red'] = {'count': size, 'role': 'melee', 'rank': 5}
            x['minutes'] = 5
            x['note'] = 'F648: plan 2 (linea + dos alas AMBUSH) contra rojo superior %d guardias rango 5, brazo %s' % (
                size, arm)
            new.append(x)
    ids = ['t648-r%d-%s' % (s, a) for s in (32, 40) for a in arms]
    assert [x['id'] for x in new] == ids
    for x in new:
        assert x['blue']['count'] == 24 and x['blue']['rank'] == 5
        assert x['red']['rank'] == 5 and x['red']['count'] in (32, 40)
        assert ('plan:anvil2' in x['tags']) == x['id'].endswith('-yunque'), x['id']
        assert ('ambushwait:20:0' in x['tags']) == x['id'].endswith('-yunque'), x['id']
        assert not any(t.startswith('redInstruction:') for t in x['tags'])
        assert sum(t.startswith('plan:') for t in x['tags']) == 1
    presets = {'t648-yunque-sup': {'scenarios': ids, 'seeds': seeds, 'minutes': 5}}
    replace_round(d, 't648-', new, presets)
    save(d); print(','.join(presets))

def gen_guerra641(seeds=30):
    """F641 (O7, guerra declarada): copias con assert de t640-g-asalto / t640-g-pinza (azul 16 en 2 alas con blueforce,
    rojo 10 guardias MANTENER_LINEA), sin etiqueta (control) y con war:foreign (CommandTargeting.simWarForeign: un
    guardia de otro dueño no aliado es hostil desde el principio, los dos bandos). Preset t641-guerra, n = 30, sin mods,
    seed 89900 (pareada con F640). Las filas -v- no se repiten."""
    d = load()
    by = {sc['id']: sc for sc in d['scenarios']}
    new = []
    for arm in ('asalto', 'pinza'):
        src = by['t640-g-%s' % arm]
        assert 'blueforce' in src['tags'] and 'redInstruction:MANTENER_LINEA' in src['tags'], src['tags']
        assert src['blue']['count'] == 16 and src['red']['count'] == 10 and src['red'].get('kind', 'guard') == 'guard'
        assert 'war:foreign' not in src['tags']
        for suf, extra in (('', []), ('-w', ['war:foreign'])):
            sc = json.loads(json.dumps(src))
            sc['id'] = 't641-g-%s%s' % (arm, suf)
            sc['tags'] = src['tags'] + extra
            sc['note'] = 'F641: copia de t640-g-%s%s' % (arm, ' con war:foreign' if extra else ' (control)')
            new.append(sc)
    ids = ['t641-g-asalto', 't641-g-pinza', 't641-g-asalto-w', 't641-g-pinza-w']
    new.sort(key=lambda x: ids.index(x['id']))
    presets = {'t641-guerra': {'scenarios': ids, 'seeds': seeds, 'minutes': 3}}
    replace_round(d, 't641-', new, presets)
    save(d); print(','.join(presets))


def gen_pinza640(seeds=30):
    """F640 (O7, plan 3 "dos grupos atacan a la vez desde dos lados"): enlace PINCER de PlanV2 (plan:pincer, caso nuevo
    de SimExtras#planJson) frente a plan:assault con el mismo azul. Base planner2-ambush (unit:8, nodrive, noscn), azul
    16 guardias mix:melee=1,archer=1 rango 5, tier:diamond, distancia 30, 3 min. -g = rojo 10 guardias
    mix:melee=6,archer=4 rango 0 con las etiquetas del rojo de t637-g16 (mirror, off:group:red,
    redInstruction:MANTENER_LINEA, redTier:diamond, nostuck); como off:group:red apaga 'force' (SimRunner#noGroup), esas
    filas usan blueforce (F609, la fuerza azul sola). -v = rojo 12 vindicadores con force. Preset t640-pinza, n = 30,
    sin mods, seed 89900."""
    d = load()
    by = {sc['id']: sc for sc in d['scenarios']}
    base = by['planner2-ambush']
    g16 = by['t637-g16']
    keep = [t for t in base['tags'] if not t.startswith(('plan:', 'unit:', 'force'))]
    assert keep == ['nodrive', 'noscn'], keep
    red_tags = ['mirror', 'off:group:red', 'redInstruction:MANTENER_LINEA', 'redTier:diamond', 'nostuck']
    assert all(t in g16['tags'] for t in red_tags)
    blue = {'kind': 'guard', 'count': 16, 'role': 'mix:melee=1,archer=1', 'rank': 5}
    red_g = dict(g16['red'], count=10, role='mix:melee=6,archer=4', rank=0)
    red_v = {'kind': 'vindicator', 'count': 12, 'role': 'melee'}
    new = []
    for ctx, red, force, extra in (('g', red_g, 'blueforce', red_tags), ('v', red_v, 'force', [])):
        for arm, plan in (('asalto', 'assault'), ('pinza', 'pincer')):
            new.append({'id': 't640-%s-%s' % (ctx, arm), 'terrain': base['terrain'], 'distance': 30,
                        'position': base['position'], 'minutes': 3,
                        'tags': [force, 'unit:8'] + keep + ['tier:diamond'] + extra + ['plan:' + plan],
                        'note': 'F640: plan 3 PINCER frente a asalto, base planner2-ambush, rojo %s' % ctx,
                        'blue': dict(blue), 'red': dict(red)})
    for ctx in ('g', 'v'):
        a, b = [next(x for x in new if x['id'] == 't640-%s-%s' % (ctx, arm)) for arm in ('asalto', 'pinza')]
        assert a['tags'][:-1] == b['tags'][:-1] and a['red'] == b['red'] and a['blue'] == b['blue']
    presets = {'t640-pinza': {'scenarios': [x['id'] for x in new], 'seeds': seeds, 'minutes': 3}}
    replace_round(d, 't640-', new, presets)
    save(d); print(','.join(presets))

def gen_vida639(seeds=8):
    """F639 (O7): prueba de vida de [groups] advanceCharge = true (valor por defecto) SIN etiqueta adv:*. Copias exactas
    (assert) de t637-g16 y t637-g64 (las filas sin -sc: ya no llevan adv:stallCharge) + g16-off = t637-g16 +
    off:advanceCharge (debe comportarse como la g16 vieja). Preset t639-vida, n = 8, 3 min (g64: 5 min), sin mods,
    seed 89750."""
    d = load()
    rows = [('t639-g16', 't637-g16', {}), ('t639-g64', 't637-g64', {}),
            ('t639-g16-off', 't637-g16', {'tags': ['off:advanceCharge']})]
    presets = _copies(d, rows, 't639-', 'F639', lambda sid: 't639-vida', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    strip = lambda sc: {k: v for k, v in sc.items() if k not in ('id', 'note')}
    for new, base in (('t639-g16', 't637-g16'), ('t639-g64', 't637-g64')):
        assert strip(by[new]) == strip(by[base]), 'F639: %s no es copia exacta de %s' % (new, base)
        assert not any(t.startswith(('adv:', 'off:advanceCharge')) for t in by[new]['tags'])
    off, g16 = strip(by['t639-g16-off']), strip(by['t637-g16'])
    assert off['tags'] == g16['tags'] + ['off:advanceCharge'] and {**off, 'tags': g16['tags']} == g16
    presets['t639-vida']['minutes'] = 3
    assert len(presets['t639-vida']['scenarios']) == 3 and presets['t639-vida']['seeds'] == 8
    save(d); print(','.join(presets))

def gen_caido622(seeds=30):
    """F622 (O3): el caído con la puerta abierta. Copias exactas (assert) de t313: util = t313-vind-utilitaria-ign,
    mor = t313-vind-moralista-ign (control: F288 + medidas nuevas carrierNoPath / carrierPostLost / carryDoor*),
    mor-gap = mor + stand:gap (hueco sin puerta de F620), mor-v2 = mor + carry:v2 (Java solo sim: puerta abierta cada
    10 ticks con portador, orden de moverse cada 10 ticks, cargado en la posición del portador, sin IN_WALL al
    cargado). Preset t622-caido-puerta, n = 30, 2 min, sin mods, seed 31300 (pareada con F288)."""
    d = load()
    rows = (('t622-util', 't313-vind-utilitaria-ign', {}),
            ('t622-mor', 't313-vind-moralista-ign', {}),
            ('t622-mor-gap', 't313-vind-moralista-ign', {'tags': ['stand:gap']}),
            ('t622-mor-v2', 't313-vind-moralista-ign', {'tags': ['carry:v2']}))
    presets = _copies(d, rows, 't622-', 'F622', lambda sid: 't622-caido-puerta', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, base, ch in rows:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = json.loads(json.dumps({k: v for k, v in by[base].items() if k not in ('id', 'note')}))
        for t in ch.get('tags', ()):
            assert t not in b['tags'], (base, t)
        b['tags'] += list(ch.get('tags', ()))
        if a != b:
            raise SystemExit(f'F622: {sid} difiere de {base} + {ch}; no se guarda nada')
        assert a['minutes'] == 2 and 'refuge:house' in a['tags'] and 'downed' in a['tags'], sid
    assert 'carry' not in by['t622-util']['tags'] and 'carry' in by['t622-mor-v2']['tags']
    presets['t622-caido-puerta']['minutes'] = 2
    assert len(presets['t622-caido-puerta']['scenarios']) == 4
    save(d); print(','.join(presets))

def gen_caido625(seeds=30):
    """F625 (O3): el destino del portador cuando el caído está en la puerta. Copias exactas (assert) de t622:
    mor = t622-mor (control F288), mor-v2 = t622-mor-v2, mor-v3 = t622-mor-v2 + carry:v3 (Java solo sim: el portador
    va a la celda WALKABLE más cercana al caído, no a su bloque). Medidas nuevas en toda fila con carry:
    carrierNullPath, carrierPartial, carryTargetLifted, downedInDoor; con carry:v3 carryTargetMoved. Preset
    t625-caido-destino, n = 30, 2 min, sin mods, seed 31300 (pareada con F622 y F288)."""
    d = load()
    rows = (('t625-mor', 't622-mor', {}),
            ('t625-mor-v2', 't622-mor-v2', {}),
            ('t625-mor-v3', 't622-mor-v2', {'tags': ['carry:v3']}))
    presets = _copies(d, rows, 't625-', 'F625', lambda sid: 't625-caido-destino', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, base, ch in rows:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = json.loads(json.dumps({k: v for k, v in by[base].items() if k not in ('id', 'note')}))
        for t in ch.get('tags', ()):
            assert t not in b['tags'], (base, t)
        b['tags'] += list(ch.get('tags', ()))
        if a != b:
            raise SystemExit(f'F625: {sid} difiere de {base} + {ch}; no se guarda nada')
        assert a['minutes'] == 2 and 'refuge:house' in a['tags'] and 'downed' in a['tags'] and 'carry' in a['tags'], sid
    assert 'carry:v2' not in by['t625-mor']['tags'] and 'carry:v3' in by['t625-mor-v3']['tags']
    assert 'carry:v2' in by['t625-mor-v3']['tags']
    presets['t625-caido-destino']['minutes'] = 2
    assert len(presets['t625-caido-destino']['scenarios']) == 3
    save(d); print(','.join(presets))

def gen_caido626(seeds=30):
    """F626 (O3): el portador no recibe objetivo. Copias exactas (assert) de t625: mor = t625-mor (control F288),
    mor-v2 = t625-mor-v2, mor-v4 = t625-mor-v2 + carry:v4 (Java solo sim: se cancela todo objetivo no nulo de un
    portador). Medidas nuevas en toda fila con carry: carrierTargetSet, carrierPathStolen; con carry:v4
    carrierTargetRefused. Preset t626-caido-objetivo, n = 30, 2 min, sin mods, seed 31300 (pareada con F625/F622/F288)."""
    d = load()
    rows = (('t626-mor', 't625-mor', {}),
            ('t626-mor-v2', 't625-mor-v2', {}),
            ('t626-mor-v4', 't625-mor-v2', {'tags': ['carry:v4']}))
    presets = _copies(d, rows, 't626-', 'F626', lambda sid: 't626-caido-objetivo', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, base, ch in rows:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = json.loads(json.dumps({k: v for k, v in by[base].items() if k not in ('id', 'note')}))
        for t in ch.get('tags', ()):
            assert t not in b['tags'], (base, t)
        b['tags'] += list(ch.get('tags', ()))
        if a != b:
            raise SystemExit(f'F626: {sid} difiere de {base} + {ch}; no se guarda nada')
        assert a['minutes'] == 2 and 'refuge:house' in a['tags'] and 'downed' in a['tags'] and 'carry' in a['tags'], sid
    assert 'carry:v2' not in by['t626-mor']['tags'] and 'carry:v4' in by['t626-mor-v4']['tags']
    assert 'carry:v2' in by['t626-mor-v4']['tags'] and 'carry:v3' not in by['t626-mor-v4']['tags']
    presets['t626-caido-objetivo']['minutes'] = 2
    assert len(presets['t626-caido-objetivo']['scenarios']) == 3
    save(d); print(','.join(presets))

def gen_calma657(seeds=30):
    """F657 (O3): el caído se recoge solo en calma. Copias (assert) de t625-mor-v2: mor-v2 (control), mor-c12 = +
    carry:calm:12 (Java solo sim en SimDowned: no se elige portador con rojo vivo a <= 12 del caído o del candidato; el
    que aún no carga y ve rojo vuelve a su puesto; calmWaitTicks, calmAborts, calmFirstPickS), y las dos con 4 min
    (el campo minutes de la fila manda sobre el del preset). Preset t657-calma, n = 30, sin mods, seed 31300
    (pareada con F622-F626)."""
    d = load()
    base = 't625-mor-v2'
    rows = (('t657-mor-v2', base, {}),
            ('t657-mor-c12', base, {'tags': ['carry:calm:12']}),
            ('t657-mor-v2-4m', base, {'minutes': 4}),
            ('t657-mor-c12-4m', base, {'tags': ['carry:calm:12'], 'minutes': 4}))
    presets = _copies(d, rows, 't657-', 'F657', lambda sid: 't657-calma', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, b0, ch in rows:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = json.loads(json.dumps({k: v for k, v in by[b0].items() if k not in ('id', 'note')}))
        for t in ch.get('tags', ()):
            assert t not in b['tags'], (b0, t)
        b['tags'] += list(ch.get('tags', ()))
        if 'minutes' in ch:
            b['minutes'] = ch['minutes']
        if a != b:
            raise SystemExit(f'F657: {sid} difiere de {b0} + {ch}; no se guarda nada')
        assert 'carry:v2' in a['tags'] and 'carry' in a['tags'] and 'downed' in a['tags'], sid
        assert 'carry:v3' not in a['tags'] and 'carry:v4' not in a['tags'], sid
        assert a['minutes'] == (4 if sid.endswith('-4m') else 2), sid
        assert ('carry:calm:12' in a['tags']) == ('-c12' in sid), sid
    presets['t657-calma']['minutes'] = 4
    assert len(presets['t657-calma']['scenarios']) == 4
    save(d); print(','.join(presets))

def gen_doblez658(seeds=30):
    """F658 (O7, la linea que se dobla): copias con assert de t648-r40-asalto / -linea / -yunque (rojo 40 guardias rango
    5, 5 min) + t658-r40-doblez = -yunque con ambushwait:L:0 en lugar de ambushwait:20:0. L contigua = media linea U1
    (LINE de 8, Formation.DEFAULT_SPACING 2,5: 7 x 2,5 / 2 = 8,75) + medio ala (SimExtras#teleportWing: bloque de 3
    columnas a 1,5 = 3 de ancho, la mitad 1,5; luego el ala espera en COLUMN de una sola fila, ancho lateral 0) + 1 =
    11,25. Medida nueva solo sim: wingGap0. Preset t658-doblez, n = 30, sin mods, seed 90200 pareada con F648."""
    import copy
    d = load()
    L = 7 * 2.5 / 2 + 3 / 2 + 1
    assert L == 11.25
    by = {x['id']: x for x in d['scenarios']}
    arms = ('asalto', 'linea', 'yunque')
    new = []
    for arm in arms:
        x = copy.deepcopy(by['t648-r40-' + arm])
        assert x['blue'] == {'kind': 'guard', 'count': 24, 'role': 'mix:melee=1,archer=1', 'rank': 5}, x['blue']
        assert x['red'] == {'count': 40, 'role': 'melee', 'rank': 5}, x['red']
        assert x['minutes'] == 5 and 'unit:8' in x['tags']
        x['id'] = 't658-r40-' + arm
        x['note'] = 'F658: copia de t648-r40-%s' % arm
        new.append(x)
    x = copy.deepcopy(by['t648-r40-yunque'])
    i = x['tags'].index('ambushwait:20:0')
    x['tags'][i] = 'ambushwait:%s:0' % L
    x['id'] = 't658-r40-doblez'
    x['note'] = 'F658: copia de t648-r40-yunque con las alas pegadas a la linea (ambushwait:%s:0)' % L
    new.append(x)
    ids = ['t658-r40-' + a for a in arms + ('doblez',)]
    assert [x['id'] for x in new] == ids
    for x in new[:3]:
        a = {k: v for k, v in x.items() if k not in ('id', 'note')}
        b = {k: v for k, v in by['t648-r40-' + x['id'].split('-')[-1]].items() if k not in ('id', 'note')}
        assert a == b, x['id']
    for x in new:
        assert x['blue']['count'] == 24 and x['red']['count'] == 40 and x['red']['rank'] == 5
        assert ('plan:anvil2' in x['tags']) == x['id'].endswith(('-yunque', '-doblez')), x['id']
        assert sum(t.startswith('ambushwait:') for t in x['tags']) == (1 if x['id'].endswith(('-yunque', '-doblez')) else 0)
    assert 'ambushwait:11.25:0' in new[3]['tags'] and 'ambushwait:20:0' not in new[3]['tags']
    presets = {'t658-doblez': {'scenarios': ids, 'seeds': seeds, 'minutes': 5}}
    replace_round(d, 't658-', new, presets)
    save(d); print(','.join(presets))

def gen_calma660(seeds=30):
    """F660 (O3, rescate en calma con una pelea que termina): copias con assert de t657-mor-v2-4m y t657-mor-c12-4m
    (4 min) sin instruction:RETIRARSE, instructionAt:0, retreat:flee ni retreat:repath (el azul pelea; refugio y carry
    siguen) y con rojo de 3 o 5 vindicadores. carry no necesita la instruccion: el portador lleva al caido al puesto
    GV que tenia antes de la tarea (CommandTargeting.postOf; la retirada lo ponia en el refugio). Ids
    t660-r<3|5>-<v2|c12>, preset t660-calma-fin, n = 30, sin mods, seed 31300 pareada con F657."""
    drop = ('instruction:RETIRARSE', 'instructionAt:0', 'retreat:flee', 'retreat:repath')
    d = load()
    by = {x['id']: x for x in d['scenarios']}
    for b in ('t657-mor-v2-4m', 't657-mor-c12-4m'):
        for t in drop:
            assert t in by[b]['tags'], (b, t)
        assert by[b]['minutes'] == 4 and by[b]['red']['count'] == 8 and by[b]['blue']['count'] == 4, b
    new = []
    for size in (3, 5):
        for arm, b in (('v2', 't657-mor-v2-4m'), ('c12', 't657-mor-c12-4m')):
            x = json.loads(json.dumps(by[b]))
            x['tags'] = [t for t in x['tags'] if t not in drop]
            x['red']['count'] = size
            x['id'] = 't660-r%d-%s' % (size, arm)
            x['note'] = 'F660: copia de %s sin retirada (el azul pelea), rojo %d vindicadores' % (b, size)
            new.append(x)
    ids = ['t660-r%d-%s' % (s, a) for s in (3, 5) for a in ('v2', 'c12')]
    assert [x['id'] for x in new] == ids
    for x in new:
        assert not any(t in x['tags'] for t in drop) and not any(t.startswith(('instruction', 'retreat:')) for t in x['tags'])
        assert 'carry' in x['tags'] and 'carry:v2' in x['tags'] and 'downed' in x['tags'] and 'refuge:house' in x['tags']
        assert ('carry:calm:12' in x['tags']) == x['id'].endswith('-c12'), x['id']
        assert x['minutes'] == 4 and x['blue']['count'] == 4 and x['red']['kind'] == 'minecraft:vindicator'
    for s in (3, 5):  # v2 y c12 solo difieren en carry:calm:12
        a = {k: v for k, v in new[ids.index('t660-r%d-v2' % s)].items() if k not in ('id', 'note')}
        c = json.loads(json.dumps({k: v for k, v in new[ids.index('t660-r%d-c12' % s)].items() if k not in ('id', 'note')}))
        c['tags'].remove('carry:calm:12')
        assert a == c, s
    presets = {'t660-calma-fin': {'scenarios': ids, 'seeds': seeds, 'minutes': 4}}
    replace_round(d, 't660-', new, presets)
    save(d); print(','.join(presets))

def gen_calma662(seeds=30):
    """F662 (O3, rescate en calma con una pelea dura): copias con assert de t660-r5-v2 y t660-r5-c12 cambiando solo el
    tamano del rojo a 6 u 8 vindicadores. Ids t662-r<6|8>-<v2|c12>, preset t662-calma-dura, n = 30, sin mods, seed
    31300 pareada con F660."""
    d = load()
    by = {x['id']: x for x in d['scenarios']}
    for b in ('t660-r5-v2', 't660-r5-c12'):
        assert b in by and by[b]['red']['count'] == 5 and by[b]['minutes'] == 4, b
    new = []
    for size in (6, 8):
        for arm in ('v2', 'c12'):
            b = 't660-r5-%s' % arm
            x = json.loads(json.dumps(by[b]))
            x['red']['count'] = size
            x['id'] = 't662-r%d-%s' % (size, arm)
            x['note'] = 'F662: copia de %s con rojo %d vindicadores' % (b, size)
            new.append(x)
    ids = ['t662-r%d-%s' % (s, a) for s in (6, 8) for a in ('v2', 'c12')]
    assert [x['id'] for x in new] == ids
    for x in new:
        base = json.loads(json.dumps(by['t660-r5-' + x['id'].split('-')[-1]]))
        a = {k: v for k, v in x.items() if k not in ('id', 'note')}
        base = {k: v for k, v in base.items() if k not in ('id', 'note')}
        base['red']['count'] = x['red']['count']
        assert a == base, x['id']
        assert ('carry:calm:12' in x['tags']) == x['id'].endswith('-c12'), x['id']
        assert x['blue']['count'] == 4 and x['red']['kind'] == 'minecraft:vindicator'
    presets = {'t662-calma-dura': {'scenarios': ids, 'seeds': seeds, 'minutes': 4}}
    replace_round(d, 't662-', new, presets)
    save(d); print(','.join(presets))

def gen_rendicion663(seeds=30):
    """F663 (O3, rendicion del rodeado): guardias contra guardias con la moral encendida (sin off:morale). Fuerza roja
    de mirror-melee-20 (guardias Rally cuerpo a cuerpo, rango 0) con 8 en el centro (posicion ring, formacion CIRCLE);
    azul 24 del mismo kit y rango en anillo a 20 b. Brazos t663-off (regla apagada) y t663-on (surrender:on). Preset
    t663-rendicion, n = 30, 3 min, sin mods, seed 91300 pareada."""
    d = load()
    by = {x['id']: x for x in d['scenarios']}
    b = by['mirror-melee-20']
    assert b['blue'] == {'kind': 'guard', 'count': 20, 'role': 'melee', 'rank': 0} and b['tags'] == ['mirror'], b
    new = []
    for arm in ('off', 'on'):
        x = {'id': 't663-%s' % arm, 'terrain': 'flat', 'distance': 20, 'position': 'ring', 'minutes': 3,
             'tags': ['torneo'] + (['surrender:on'] if arm == 'on' else []),
             'note': 'F663: rojo de mirror-melee-20 (8 Rally melee rango 0, centro) contra 24 en anillo a 20 b, moral on',
             'blue': dict(b['blue'], count=24),
             'red': {'kind': 'guard', 'count': 8, 'role': 'melee', 'rank': 0, 'formation': 'CIRCLE'}}
        new.append(x)
    a, c = (json.loads(json.dumps({k: v for k, v in x.items() if k not in ('id', 'note')})) for x in new)
    c['tags'].remove('surrender:on')
    assert a == c
    for x in new:
        assert 'off:morale' not in x['tags'] and x['red']['rank'] < 3 and x['blue']['rank'] < 3
    presets = {'t663-rendicion': {'scenarios': [x['id'] for x in new], 'seeds': seeds, 'minutes': 3}}
    replace_round(d, 't663-', new, presets)
    save(d); print(','.join(presets))

def gen_rendicion668(seeds=30):
    """F668 (O3): repite F663 con un rojo que si se rompe. Copias exactas (assert) de t663-off / t663-on + morale:conf:0.75
    en los dos brazos, y las mismas con el azul en 16 (solo cambia blue.count). Ids t668-<off|on>-b24 / -b16, preset
    t668-rendicion, n = 30, 3 min, sin mods, seed 91300 pareada con F663."""
    d = load()
    by = {x['id']: x for x in d['scenarios']}
    new = []
    for size in (24, 16):
        for arm in ('off', 'on'):
            b = by['t663-%s' % arm]
            assert b['blue']['count'] == 24 and b['red']['count'] == 8, b
            assert not any(t.startswith('morale:conf:') for t in b['tags']), b
            x = json.loads(json.dumps(b))
            x['id'] = 't668-%s-b%d' % (arm, size)
            x['tags'] = x['tags'] + ['morale:conf:0.75']
            x['blue']['count'] = size
            x['note'] = 'F668: t663-%s + morale:conf:0.75, azul %d' % (arm, size)
            new.append(x)
    strip = lambda x: {k: v for k, v in x.items() if k not in ('id', 'note')}
    for x in new:
        arm = x['id'].split('-')[1]
        y = json.loads(json.dumps(strip(x)))
        y['tags'].remove('morale:conf:0.75'); y['blue']['count'] = 24
        assert y == strip(by['t663-%s' % arm]), x['id']
        assert x['tags'].count('morale:conf:0.75') == 1 and ('surrender:on' in x['tags']) == (arm == 'on')
        assert 'off:morale' not in x['tags']
    presets = {'t668-rendicion': {'scenarios': [x['id'] for x in new], 'seeds': seeds, 'minutes': 3}}
    replace_round(d, 't668-', new, presets)
    save(d); print(','.join(presets))

def gen_firme664(seeds=30):
    """F664 (O11): la linea que aguanta pelea mas lejos de su puesto. Copias (assert) que solo anaden hold:firmMelee:R
    (Java solo sim: en Tactics.holdFirm el cuerpo a cuerpo conserva un blanco a <= R bloques del puesto, no 4):
    avz-sc-enf = t636-avz-sc-enf (control), avz-sc-enf-r8/-r10 = idem + hold:firmMelee:8/10, m80 = t623-m80,
    m80-r8 = t623-m80 + hold:firmMelee:8. Preset t664-firme, n = 30, sin mods, seed 87300 pareada con F633-F656."""
    d = load()
    rows = (('t664-avz-sc-enf', 't636-avz-sc-enf', {}),
            ('t664-avz-sc-enf-r8', 't636-avz-sc-enf', {'tags': ['hold:firmMelee:8']}),
            ('t664-avz-sc-enf-r10', 't636-avz-sc-enf', {'tags': ['hold:firmMelee:10']}),
            ('t664-m80', 't623-m80', {}),
            ('t664-m80-r8', 't623-m80', {'tags': ['hold:firmMelee:8']}))
    by0 = {sc['id']: sc for sc in d['scenarios']}
    for _, b0, _ in rows:
        assert b0 in by0, b0
        assert not any(t.startswith('hold:firmMelee') for t in by0[b0]['tags']), b0
    presets = _copies(d, rows, 't664-', 'F664', lambda sid: 't664-firme', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    strip = lambda sc: {k: v for k, v in sc.items() if k not in ('id', 'note')}
    for sid, b0, ch in rows:
        b = json.loads(json.dumps(strip(by[b0])))
        b['tags'] = b['tags'] + list(ch.get('tags', ()))
        if strip(by[sid]) != b:
            raise SystemExit(f'F664: {sid} difiere de {b0} + {ch}; no se guarda nada')
        assert any(t.startswith('hold:firmMelee:') for t in by[sid]['tags']) == ('-r' in sid), sid
    assert len(presets['t664-firme']['scenarios']) == 5
    save(d); print(','.join(presets))

def gen_doblez666(seeds=30):
    """F666 (O7, la linea que se dobla contra un rojo que rompe al asalto): copias con assert de t658-r40-asalto /
    -linea / -doblez cambiando solo red.count a 52 o 64 (rango 5, mismo kit, 5 min). Ids t666-r<52|64>-<brazo>, preset
    t666-doblez-dura (6 filas), n = 30, sin mods, seed 90200 pareada con F648/F658."""
    d = load()
    by = {x['id']: x for x in d['scenarios']}
    arms = ('asalto', 'linea', 'doblez')
    strip = lambda sc: {k: v for k, v in sc.items() if k not in ('id', 'note')}
    for a in arms:
        b = by['t658-r40-' + a]
        assert b['blue']['count'] == 24 and b['red'] == {'count': 40, 'role': 'melee', 'rank': 5} and b['minutes'] == 5, a
    new = []
    for size in (52, 64):
        for a in arms:
            x = json.loads(json.dumps(by['t658-r40-' + a]))
            x['red']['count'] = size
            x['id'] = 't666-r%d-%s' % (size, a)
            x['note'] = 'F666: copia de t658-r40-%s con rojo %d guardias rango 5' % (a, size)
            new.append(x)
    ids = ['t666-r%d-%s' % (s, a) for s in (52, 64) for a in arms]
    assert [x['id'] for x in new] == ids
    for x in new:
        base = json.loads(json.dumps(strip(by['t658-r40-' + x['id'].split('-')[-1]])))
        base['red']['count'] = x['red']['count']
        assert strip(x) == base, x['id']
        assert x['blue']['count'] == 24 and x['red']['count'] in (52, 64) and x['red']['rank'] == 5
        dob = x['id'].endswith('-doblez')
        assert ('plan:anvil2' in x['tags']) == dob and ('ambushwait:11.25:0' in x['tags']) == dob, x['id']
    presets = {'t666-doblez-dura': {'scenarios': ids, 'seeds': seeds, 'minutes': 5}}
    replace_round(d, 't666-', new, presets)
    save(d); print(','.join(presets))

def gen_doblez687(seeds=30):
    """F687 (O7, la linea que se dobla en el tamano que discrimina): copias con assert de t658-r40-asalto / -linea /
    -doblez cambiando solo red.count a 44, 46 o 48 (rango 5, mismo kit, 5 min). Ids t687-r<44|46|48>-<brazo>, preset
    t687-doblez-media (9 filas), n = 30, sin mods, seed 90200 pareada con F648/F658/F666."""
    d = load()
    by = {x['id']: x for x in d['scenarios']}
    arms = ('asalto', 'linea', 'doblez')
    sizes = (44, 46, 48)
    strip = lambda sc: {k: v for k, v in sc.items() if k not in ('id', 'note')}
    for a in arms:
        b = by['t658-r40-' + a]
        assert b['blue']['count'] == 24 and b['red'] == {'count': 40, 'role': 'melee', 'rank': 5} and b['minutes'] == 5, a
    new = []
    for size in sizes:
        for a in arms:
            x = json.loads(json.dumps(by['t658-r40-' + a]))
            x['red']['count'] = size
            x['id'] = 't687-r%d-%s' % (size, a)
            x['note'] = 'F687: copia de t658-r40-%s con rojo %d guardias rango 5' % (a, size)
            new.append(x)
    ids = ['t687-r%d-%s' % (s, a) for s in sizes for a in arms]
    assert [x['id'] for x in new] == ids and len(ids) == 9
    for x in new:
        base = json.loads(json.dumps(strip(by['t658-r40-' + x['id'].split('-')[-1]])))
        base['red']['count'] = x['red']['count']
        assert strip(x) == base, x['id']
        assert x['blue']['count'] == 24 and x['red']['count'] in sizes and x['red']['rank'] == 5
        dob = x['id'].endswith('-doblez')
        assert ('plan:anvil2' in x['tags']) == dob and ('ambushwait:11.25:0' in x['tags']) == dob, x['id']
    presets = {'t687-doblez-media': {'scenarios': ids, 'seeds': seeds, 'minutes': 5}}
    replace_round(d, 't687-', new, presets)
    save(d); print(','.join(presets))

def gen_calma667(seeds=30):
    """F667 (O3, rescate en calma con tiempo para recoger y un rojo que remata): copias con assert de t662-r8-v2 y
    t662-r8-c12 con fullTime anadido (SimRunner F237: rojo a 0 no termina la corrida), en dos bloques: ign (con
    downed:ignored) y rem (sin downed:ignored: el rojo puede rematar). Ids t667-<ign|rem>-<v2|c12>, preset
    t667-calma-remata, n = 30, sin mods, seed 31300 pareada con F660/F662."""
    d = load()
    by = {x['id']: x for x in d['scenarios']}
    strip = lambda sc: {k: v for k, v in sc.items() if k not in ('id', 'note')}
    for a in ('v2', 'c12'):
        b = by['t662-r8-' + a]
        assert b['minutes'] == 4 and b['blue']['count'] == 4 and b['red']['count'] == 8, a
        assert b['red']['kind'] == 'minecraft:vindicator' and 'downed:ignored' in b['tags'] and 'fullTime' not in b['tags']
    new = []
    for blk in ('ign', 'rem'):
        for a in ('v2', 'c12'):
            x = json.loads(json.dumps(by['t662-r8-' + a]))
            x['tags'].append('fullTime')
            if blk == 'rem':
                x['tags'].remove('downed:ignored')
            x['id'] = 't667-%s-%s' % (blk, a)
            x['note'] = 'F667: copia de t662-r8-%s + fullTime%s' % (a, '' if blk == 'ign' else ', sin downed:ignored')
            new.append(x)
    ids = ['t667-%s-%s' % (b, a) for b in ('ign', 'rem') for a in ('v2', 'c12')]
    assert [x['id'] for x in new] == ids
    for x in new:
        blk, a = x['id'].split('-')[1:]
        base = json.loads(json.dumps(strip(by['t662-r8-' + a])))
        base['tags'].append('fullTime')
        if blk == 'rem':
            base['tags'].remove('downed:ignored')
        assert strip(x) == base, x['id']
        assert 'fullTime' in x['tags'] and ('downed:ignored' in x['tags']) == (blk == 'ign')
        assert ('carry:calm:12' in x['tags']) == (a == 'c12')
        assert x['blue']['count'] == 4 and x['red']['count'] == 8 and x['minutes'] == 4
    presets = {'t667-calma-remata': {'scenarios': ids, 'seeds': seeds, 'minutes': 4}}
    replace_round(d, 't667-', new, presets)
    save(d); print(','.join(presets))

def gen_escena627(seeds=30):
    """F627 (O3): ensayo de la escena 1 (sales con 4, uno herido, ordenas retirada). Copias exactas (assert) de
    t260-p24-pelear, t260-v8-pelear y t262-p48-pelear + wound:1:30 (el primer arquero al 30 %); el brazo huir añade
    instruction:HUIR e instructionAt:0. 6 filas t627-<rojo>-<brazo>, preset t627-escena1, n = 30, 2 min, sin mods,
    seed 87100 pareada. Sin Java (wound actúa sin downed; HUIR sin retreat:flee)."""
    d = load()
    w = ['wound:1:30']
    h = w + ['instruction:HUIR', 'instructionAt:0']
    rows = []
    for rojo, base in (('p24', 't260-p24-pelear'), ('v8', 't260-v8-pelear'), ('p48', 't262-p48-pelear')):
        rows.append((f't627-{rojo}-pelear', base, {'tags': w}))
        rows.append((f't627-{rojo}-huir', base, {'tags': h}))
    rows = tuple(rows)
    presets = _copies(d, rows, 't627-', 'F627', lambda sid: 't627-escena1', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, base, ch in rows:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = json.loads(json.dumps({k: v for k, v in by[base].items() if k not in ('id', 'note')}))
        for t in ch['tags']:
            assert not any(x.split(':')[0] == t.split(':')[0] for x in b['tags']), (base, t)
        b['tags'] += list(ch['tags'])
        if a != b:
            raise SystemExit(f'F627: {sid} difiere de {base} + {ch}; no se guarda nada')
        assert a['minutes'] == 2 and 'refuge:house' in a['tags'] and 'downed' not in a['tags'], sid
        assert 'retreat:flee' not in a['tags'] and a['blue']['count'] == 4, sid
    presets['t627-escena1']['minutes'] = 2
    assert len(presets['t627-escena1']['scenarios']) == 6
    save(d); print(','.join(presets))

def gen_escena628(seeds=30):
    """F628 (O3): escena 1 con el herido en primera línea. Copias exactas (assert) de las 6 filas t627-<rojo>-<brazo>
    cambiando solo wound:1:30 -> wound:1:30:melee (Java solo sim: SimDowned.wound pone primero a los guardias sin arma
    de proyectil; extra woundMelee). Preset t628-escena1-escudo, 6 filas t628-<rojo>-<brazo>, n = 30, 2 min, sin mods,
    seed 87100 pareada con F627."""
    d = load()
    rows = []
    for rojo in ('p24', 'v8', 'p48'):
        for brazo in ('pelear', 'huir'):
            rows.append((f't628-{rojo}-{brazo}', f't627-{rojo}-{brazo}', {'dropTags': ['wound:'], 'tags': ['wound:1:30:melee']}))
    rows = tuple(rows)
    presets = _copies(d, rows, 't628-', 'F628', lambda sid: 't628-escena1-escudo', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, base, ch in rows:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = json.loads(json.dumps({k: v for k, v in by[base].items() if k not in ('id', 'note')}))
        assert b['tags'].count('wound:1:30') == 1, base
        b['tags'][b['tags'].index('wound:1:30')] = 'wound:1:30:melee'
        if sorted(a['tags']) != sorted(b['tags']) or {k: v for k, v in a.items() if k != 'tags'} != {k: v for k, v in b.items() if k != 'tags'}:
            raise SystemExit(f'F628: {sid} difiere de {base} salvo wound; no se guarda nada')
        assert a['minutes'] == 2 and 'shield=2' in a['blue']['role'] and a['blue']['count'] == 4, sid
    presets['t628-escena1-escudo']['minutes'] = 2
    assert len(presets['t628-escena1-escudo']['scenarios']) == 6
    save(d); print(','.join(presets))

def gen_escena629(seeds=30):
    """F629 (O3): 2.º lote de la escena 1 contra v8 con otra semilla. Copias exactas (assert) de t628-v8-pelear y
    t628-v8-huir sin cambiar etiquetas. Preset t629-escena1-v8, 2 filas t629-v8-<brazo>, n = 30, 2 min, sin mods,
    seed 88100 (nueva, pareada entre brazos). Sin Java."""
    d = load()
    assert 't628-escena1-escudo' in d['presets'], 'F629: falta el preset t628-escena1-escudo'
    t628 = d['presets']['t628-escena1-escudo']['scenarios']
    rows = tuple((f't629-v8-{brazo}', f't628-v8-{brazo}', {}) for brazo in ('pelear', 'huir'))
    for _, base, _ in rows:
        assert base in t628, base
    presets = _copies(d, rows, 't629-', 'F629', lambda sid: 't629-escena1-v8', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, base, _ in rows:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = {k: v for k, v in by[base].items() if k not in ('id', 'note')}
        if a != b:
            raise SystemExit(f'F629: {sid} difiere de {base}; no se guarda nada')
        assert a['minutes'] == 2 and 'wound:1:30:melee' in a['tags'] and a['blue']['count'] == 4, sid
    assert 'instruction:HUIR' in by['t629-v8-huir']['tags'] and 'instruction:HUIR' not in by['t629-v8-pelear']['tags']
    presets['t629-escena1-v8']['minutes'] = 2
    assert len(presets['t629-escena1-v8']['scenarios']) == 2
    save(d); print(','.join(presets))

def gen_tributo676(seeds=8):
    """F676 (tributo mínimo): prueba de vida del arma consagrada. Copias exactas (assert) de t33-muneco-arco-hierro-g1
    con 4 arqueros de rango 0 contra el muñeco y off:morale en todos; brazos sin / con la etiqueta consecrated (Java solo sim: SimRunner
    consagra el arma de cada azul al crearlo; maestría completa mientras dura) / decae (consecrated:400 = 20 s, prueba de
    que el componente se quita: extra consecratedLeft). Preset t676-tributo, 3 filas t676-<brazo>, n = 8 (exploración),
    2 min, sin mods, seed 92700 (nueva, pareada entre brazos). Métrica: disparos por minuto y arquero
    (shots[0] / (ticks / 1200) / 4); daño por impacto (damage[0] / hits[0]) no debe subir."""
    d = load()
    base = 't33-muneco-arco-hierro-g1'
    # off:morale en los tres brazos (como t34-muneco-sinmoral y las pruebas de jefes): en el ensayo local los 4 de rango 0
    # quedaban ROTOS frente al muñeco hacia los 30 s y la moral, no la cadencia, limitaba los disparos.
    spec = {'blue': 4, 'blueSpec': {'rank': 0}}
    rows = (('t676-sin', base, dict(spec, tags=['off:morale'])),
            ('t676-con', base, dict(spec, tags=['off:morale', 'consecrated'])),
            ('t676-decae', base, dict(spec, tags=['off:morale', 'consecrated:400'])))
    presets = _copies(d, rows, 't676-', 'F676', lambda sid: 't676-tributo', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, b0, ch in rows:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = json.loads(json.dumps({k: v for k, v in by[b0].items() if k not in ('id', 'note')}))
        b['tags'] += list(ch.get('tags', ()))
        b['blue']['count'] = 4
        b['blue']['rank'] = 0
        if a != b:
            raise SystemExit(f'F676: {sid} difiere de {b0} salvo la etiqueta; no se guarda nada')
        assert a['minutes'] == 2 and a['blue']['role'] == 'archer' and 'dummy' in a['tags'], sid
    presets['t676-tributo']['minutes'] = 2
    assert len(presets['t676-tributo']['scenarios']) == 3
    save(d); print(','.join(presets))

def gen_seguir689(seeds=30):
    """F689: el mismo escenario que gen_escudo677 (retirada ordenada bajo ballestas, hornAt:10, seed 93100 pareada con
    F677), con y sin el FollowShieldGuards de GV durante la retirada (mixin GuardFollowShieldMixin, tag retreat:noFollow,
    como la clave followShieldDuringRetreat = false). Brazos t689-con (hoy), t689-nofollow, t689-nofollow-noshield
    (+ retreat:noShield). Preset t689-seguir-retirada, n = 30, sin mods."""
    d = load()
    src = [x for x in d['scenarios'] if x.get('id') == 't677-con']
    assert len(src) == 1, 'falta t677-con: corre gen-escudo677 antes'
    base = {k: v for k, v in src[0].items() if k not in ('id', 'note')}
    new = []
    for arm, extra in (('con', []), ('nofollow', ['retreat:noFollow']),
                       ('nofollow-noshield', ['retreat:noFollow', 'retreat:noShield'])):
        x = json.loads(json.dumps(base))
        x['id'] = 't689-' + arm
        x['tags'] += extra
        x['note'] = 'F689: retirada ordenada bajo ballestas, FollowShieldGuards, brazo ' + arm
        new.append(x)
    for x in new:
        y = {k: v for k, v in x.items() if k not in ('id', 'note')}
        y['tags'] = [t for t in y['tags'] if t not in ('retreat:noFollow', 'retreat:noShield')]
        assert y == base
    presets = {'t689-seguir-retirada': {'scenarios': [x['id'] for x in new], 'seeds': seeds, 'minutes': 2}}
    replace_round(d, 't689-', new, presets)
    save(d); print(','.join(presets))


def gen_puerta691(seeds=30):
    """F691: el mismo escenario que gen_escudo677 (retirada ordenada bajo ballestas, hornAt:10, seed 93100 pareada con
    F677 y F689), con y sin la puerta del blanco en la retirada (tag retreat:gate, como la clave retreatTargetGate = true:
    ningun blanco a mas de 3 b mientras RetreatPlanner.retreating). Brazos t691-con (hoy), t691-puerta, t691-noshield
    (retreat:noShield, referencia). Preset t691-puerta-retirada, n = 30, sin mods."""
    d = load()
    src = [x for x in d['scenarios'] if x.get('id') == 't677-con']
    assert len(src) == 1, 'falta t677-con: corre gen-escudo677 antes'
    base = {k: v for k, v in src[0].items() if k not in ('id', 'note')}
    new = []
    for arm, extra in (('con', []), ('puerta', ['retreat:gate']), ('noshield', ['retreat:noShield'])):
        x = json.loads(json.dumps(base))
        x['id'] = 't691-' + arm
        x['tags'] += extra
        x['note'] = 'F691: retirada ordenada bajo ballestas, puerta del blanco, brazo ' + arm
        new.append(x)
    for x in new:
        y = {k: v for k, v in x.items() if k not in ('id', 'note')}
        y['tags'] = [t for t in y['tags'] if t not in ('retreat:gate', 'retreat:noShield')]
        assert y == base
    presets = {'t691-puerta-retirada': {'scenarios': [x['id'] for x in new], 'seeds': seeds, 'minutes': 2}}
    replace_round(d, 't691-', new, presets)
    save(d); print(','.join(presets))


def gen_escudo677(seeds=30):
    """F677: retirada ordenada (RetreatPlanner, la del cuerno / R / botón Retirada) bajo fuego de ballesta, con y sin el
    escudo de doctrina mientras dura. 12 azules (6 espada+escudo, 6 arqueros, rango 1), 6 saqueadores nativos a 17 b;
    refugio (casa) a 30 b detrás; hornAt:10 (Java solo sim: a los 10 s de pelea todos a la escuadra de la sim, cuartel
    en el refugio, RetreatPlanner.retreat; mide hornIn20 / hornLancersIn20 / hornArchersIn20 / hornDead20 / hornDmg20 /
    hornSecs / hornDead40 y termina a +40 s). fullTime + nostuck: la corrida no acaba al morir el rojo. Saqueadores con
    120 de vida (redNbt): con 24 morían antes del cuerno en la prueba de vida y nadie disparaba durante la retirada. Brazos t677-con
    (como hoy) y t677-sin (+ retreat:noShield, como la clave shieldDuringRetreat = false). Preset t677-escudo-retirada,
    n = 30, sin mods, seed 93100 pareada."""
    d = load()
    base = {'terrain': 'flat', 'distance': 17, 'position': 'front', 'minutes': 2,
            'tags': ['torneo', 'threat:pillager', 'food:pack', 'arena:160', 'refuge:30', 'refuge:house', 'nostuck',
                     'fullTime', 'hornAt:10', 'redNbt:{attributes:[{id:"minecraft:generic.max_health",base:120.0d}]}'],
            'blue': {'kind': 'guard', 'count': 12, 'role': 'mix:shield=6,archer=6', 'rank': 1},
            'red': {'kind': 'pillager', 'count': 6, 'role': 'native', 'rank': 0, 'formation': 'LINE',
                    'fireMode': 'NORMAL', 'mounted': False}}
    new = []
    for arm, extra in (('con', []), ('sin', ['retreat:noShield'])):
        x = json.loads(json.dumps(base))
        x['id'] = 't677-' + arm
        x['tags'] += extra
        x['note'] = 'F677: retirada ordenada bajo ballestas, brazo ' + arm
        new.append(x)
    strip = lambda x: {k: v for k, v in x.items() if k not in ('id', 'note')}
    a, b = strip(new[0]), strip(new[1])
    b['tags'] = [t for t in b['tags'] if t != 'retreat:noShield']
    assert a == b and 'retreat:noShield' in new[1]['tags']
    presets = {'t677-escudo-retirada': {'scenarios': [x['id'] for x in new], 'seeds': seeds, 'minutes': 2}}
    replace_round(d, 't677-', new, presets)
    save(d); print(','.join(presets))

def gen_lanza679(seeds=8):
    """F679 (demo, item 3): la lanza da alcance a los guardias. 4 azules rango 0 (rol melee: espada de hierro, casco y
    peto de hierro) contra 6 zombis nativos a 16 b. Brazos t679-lanza (blueHand:rallyguard:spear, clave [items]
    spearReach por defecto = encendida), t679-espada (como hoy) y t679-lanza-off (lanza + off:spearReach = la clave
    apagada). Prueba de vida y métrica: extra meleeHitDist (media de la distancia centro a centro del golpe azul que
    GV va a dar; meleeHitN = golpes). La ficha decía redHand: el lado de los guardias es el azul, así que blueHand.
    Preset t679-lanza, n = 8, 2 min, sin mods, seed 94100 pareada."""
    d = load()
    base = {'terrain': 'flat', 'distance': 16, 'position': 'front', 'minutes': 2,
            'tags': ['torneo', 'arena:96'],
            'blue': {'kind': 'guard', 'count': 4, 'role': 'melee', 'rank': 0},
            'red': {'kind': 'zombie', 'count': 6, 'role': 'native', 'rank': 0, 'formation': 'LINE',
                    'fireMode': 'NORMAL', 'mounted': False}}
    new = []
    for arm, extra in (('lanza', ['blueHand:rallyguard:spear']), ('espada', []),
                       ('lanza-off', ['blueHand:rallyguard:spear', 'off:spearReach'])):
        x = json.loads(json.dumps(base))
        x['id'] = 't679-' + arm
        x['tags'] += extra
        x['note'] = 'F679: alcance de la lanza, brazo ' + arm
        new.append(x)
    strip = lambda x: {k: v for k, v in x.items() if k not in ('id', 'note', 'tags')}
    assert strip(new[0]) == strip(new[1]) == strip(new[2])
    assert new[1]['tags'] == base['tags'] and new[2]['tags'] == new[0]['tags'] + ['off:spearReach']
    presets = {'t679-lanza': {'scenarios': [x['id'] for x in new], 'seeds': seeds, 'minutes': 2}}
    replace_round(d, 't679-', new, presets)
    save(d); print(','.join(presets))

def gen_minas680(seeds=8):
    """F680 (demo, item 1): los guardias ponen minas en su puesto. 4 azules rango 0 (rol melee) en HOLD (la puesta en
    puesto de la apertura de la sim, SimRunner#organize = HOLD) contra 8 zombis nativos que cargan desde 20 b.
    Brazos t680-minas (blueMines:2 = 2 minas en la mochila), t680-sin (sin minas) y t680-off (blueMines:2 +
    off:guardMines = la clave [items] guardsPlaceMines apagada). Medidas minesPlaced / minesTriggered (por corrida) y
    hurt:explosion (daño de explosión en azul). Preset t680-minas, n = 8, 2 min, sin mods, seed 94300 pareada."""
    d = load()
    base = {'terrain': 'flat', 'distance': 20, 'position': 'front', 'minutes': 2,
            'tags': ['torneo', 'arena:96'],
            'blue': {'kind': 'guard', 'count': 4, 'role': 'melee', 'rank': 0},
            'red': {'kind': 'zombie', 'count': 8, 'role': 'native', 'rank': 0, 'formation': 'LINE',
                    'fireMode': 'NORMAL', 'mounted': False}}
    new = []
    for arm, extra in (('minas', ['blueMines:2']), ('sin', []), ('off', ['blueMines:2', 'off:guardMines'])):
        x = json.loads(json.dumps(base))
        x['id'] = 't680-' + arm
        x['tags'] += extra
        x['note'] = 'F680: minas de los guardias, brazo ' + arm
        new.append(x)
    strip = lambda x: {k: v for k, v in x.items() if k not in ('id', 'note', 'tags')}
    assert strip(new[0]) == strip(new[1]) == strip(new[2])
    assert new[1]['tags'] == base['tags'] and new[2]['tags'] == new[0]['tags'] + ['off:guardMines']
    presets = {'t680-minas': {'scenarios': [x['id'] for x in new], 'seeds': seeds, 'minutes': 2}}
    replace_round(d, 't680-', new, presets)
    save(d); print(','.join(presets))

def gen_minas682(seeds=16):
    """F682: la explosion de una mina con dueño no daña al dueño, a sus guardias ni a sus mascotas ([items]
    mineSparesOwner). Mismo montaje que gen_minas680 (4 azules rango 0 melee en HOLD con 2 minas, 8 zombis desde 20 b).
    Brazos t682-minas (blueMines:2, clave encendida = valor por defecto), t682-minas-off (blueMines:2 + off:mineSpares =
    como F680) y t682-sin (sin minas). Medidas minesPlaced / minesTriggered / mineFriendSpared. Preset t682-minas,
    n = 16, 2 min, sin mods, seed 94300 pareada."""
    d = load()
    base = {'terrain': 'flat', 'distance': 20, 'position': 'front', 'minutes': 2,
            'tags': ['torneo', 'arena:96'],
            'blue': {'kind': 'guard', 'count': 4, 'role': 'melee', 'rank': 0},
            'red': {'kind': 'zombie', 'count': 8, 'role': 'native', 'rank': 0, 'formation': 'LINE',
                    'fireMode': 'NORMAL', 'mounted': False}}
    new = []
    for arm, extra in (('minas', ['blueMines:2']), ('minas-off', ['blueMines:2', 'off:mineSpares']), ('sin', [])):
        x = json.loads(json.dumps(base))
        x['id'] = 't682-' + arm
        x['tags'] += extra
        x['note'] = 'F682: la mina propia no daña a los nuestros, brazo ' + arm
        new.append(x)
    strip = lambda x: {k: v for k, v in x.items() if k not in ('id', 'note', 'tags')}
    assert strip(new[0]) == strip(new[1]) == strip(new[2])
    assert new[2]['tags'] == base['tags'] and new[1]['tags'] == new[0]['tags'] + ['off:mineSpares']
    presets = {'t682-minas': {'scenarios': [x['id'] for x in new], 'seeds': seeds, 'minutes': 2}}
    replace_round(d, 't682-', new, presets)
    save(d); print(','.join(presets))

def gen_rendicion684(seeds=30):
    """F684 (O3): que condicion del cerco falla. Copias exactas (assert) de t668-on-b24 / -b16 (morale:conf:0.75 +
    surrender:on) con surrender:ratio:2 (allies * 2 < enemies, Java solo sim) y surrender:hold:20 (racha 1 s). Brazos
    on (hoy) / on-r2 / on-r2h20 por tamano azul 24 y 16. Contadores surr:ok / failQuads / failRatio / failNoOwner /
    streakReset por segundo de guardia roto. Preset t684-rendicion, n = 30, 3 min, sin mods, seed 95100 pareada."""
    d = load()
    by = {x['id']: x for x in d['scenarios']}
    new = []
    for size in (24, 16):
        b = by['t668-on-b%d' % size]
        assert b['blue']['count'] == size and 'surrender:on' in b['tags'] and 'morale:conf:0.75' in b['tags'], b
        for arm, extra in (('on', []), ('on-r2', ['surrender:ratio:2']), ('on-r2h20', ['surrender:ratio:2', 'surrender:hold:20'])):
            x = json.loads(json.dumps(b))
            x['id'] = 't684-%s-b%d' % (arm, size)
            x['tags'] = x['tags'] + extra
            x['note'] = 'F684: t668-on-b%d + %s' % (size, ' '.join(extra) or 'nada (hoy)')
            new.append(x)
    strip = lambda x: {k: v for k, v in x.items() if k not in ('id', 'note', 'tags')}
    for x in new:
        size = int(x['id'].rsplit('-b', 1)[1])
        assert strip(x) == strip(by['t668-on-b%d' % size]), x['id']
        assert x['tags'][:len(by['t668-on-b%d' % size]['tags'])] == by['t668-on-b%d' % size]['tags']
        assert 'off:morale' not in x['tags']
    presets = {'t684-rendicion': {'scenarios': [x['id'] for x in new], 'seeds': seeds, 'minutes': 3}}
    replace_round(d, 't684-', new, presets)
    save(d); print(','.join(presets))

def gen_saco685(seeds=30):
    """F685 (O2): una fila de sacos de arena (terreno sandbags, Java solo sim: SimArena) a 2 b delante de 8 arqueros
    rango 1 contra 12 / 16 saqueadores nativos (ballesta), distance 24, arena 96. Brazos flat / sandbags por tamano rojo.
    Medidas sandbagStops (Red / Blue), redShots, sandbagBlueAhead. Preset t685-saco, n = 30, 3 min, sin mods, seed 95300
    pareada; t685-control = las 2 filas de 12 con 1 semilla (comprobar sacos en su sitio). La pareja de 24 la anadio el
    ejecutor: en el control local (12 corridas) los saqueadores de 12/16 morian en ~7 s con 0-2 disparos."""
    d = load()
    new = []
    for reds in (12, 16, 24):  # 24: anadida por el ejecutor (control local: con 12/16 el rojo casi no dispara)
        for terrain in ('flat', 'sandbags'):
            new.append({'id': 't685-%s-r%d' % (terrain, reds), 'terrain': terrain, 'distance': 24, 'position': 'front',
                        'minutes': 3, 'tags': ['torneo', 'arena:96'],
                        'note': 'F685: 8 arqueros rango 1 contra %d saqueadores, terreno %s' % (reds, terrain),
                        'blue': {'kind': 'guard', 'count': 8, 'role': 'archer', 'rank': 1},
                        'red': {'kind': 'pillager', 'count': reds, 'role': 'native', 'rank': 0, 'formation': 'LINE',
                                'fireMode': 'NORMAL', 'mounted': False}})
    strip = lambda x: {k: v for k, v in x.items() if k not in ('id', 'note', 'terrain')}
    for i in (0, 2, 4):
        assert strip(new[i]) == strip(new[i + 1])
    presets = {'t685-saco': {'scenarios': [x['id'] for x in new], 'seeds': seeds, 'minutes': 3},
               't685-control': {'scenarios': [new[0]['id'], new[1]['id']], 'seeds': 1, 'minutes': 3}}
    replace_round(d, 't685-', new, presets)
    save(d); print(','.join(presets))

def gen_minas686(seeds=30):
    """F686 (O11): minas de los guardias contra una carga. 8 azules rango 0 melee en HOLD (la puesta en puesto de la
    apertura de la sim) contra 12 / 20 vindicadores nativos en LINE desde 32 b, arena 96. Brazos minas (blueMines:2),
    off (blueMines:2 + off:guardMines = mismo kit sin poner) y sin. Medidas minesPlaced / minesTriggered /
    mineFriendSpared. Preset t686-minas, n = 30, 2 min, sin mods, seed 95500 pareada. Solo generador."""
    d = load()
    new = []
    for reds in (12, 20):
        for arm, extra in (('minas', ['blueMines:2']), ('off', ['blueMines:2', 'off:guardMines']), ('sin', [])):
            new.append({'id': 't686-%s-r%d' % (arm, reds), 'terrain': 'flat', 'distance': 32, 'position': 'front',
                        'minutes': 2, 'tags': ['torneo', 'arena:96'] + extra,
                        'note': 'F686: 8 guardias en HOLD contra carga de %d vindicadores, brazo %s' % (reds, arm),
                        'blue': {'kind': 'guard', 'count': 8, 'role': 'melee', 'rank': 0},
                        'red': {'kind': 'vindicator', 'count': reds, 'role': 'native', 'rank': 0, 'formation': 'LINE',
                                'fireMode': 'NORMAL', 'mounted': False}})
    strip = lambda x: {k: v for k, v in x.items() if k not in ('id', 'note', 'tags')}
    for i in (0, 3):
        assert strip(new[i]) == strip(new[i + 1]) == strip(new[i + 2])
        assert new[i + 1]['tags'] == new[i]['tags'] + ['off:guardMines'] and new[i + 2]['tags'] == ['torneo', 'arena:96']
    presets = {'t686-minas': {'scenarios': [x['id'] for x in new], 'seeds': seeds, 'minutes': 2}}
    replace_round(d, 't686-', new, presets)
    save(d); print(','.join(presets))

def gen_minas688(seeds=30):
    """F688 (O11): rehace F686 (NO MIDE: 0 pisadas, el melee sale a buscar la carga). 8 arqueros rango 0 en HOLD (no
    salen al encuentro) contra 10 / 12 / 14 vindicadores nativos en LINE desde 32 b (eran 4 / 6 / 9; ajuste tras la sonda), arena 96. Brazos minas (blueMines:2),
    off (blueMines:2 + off:guardMines = mismo kit sin poner) y sin. Medidas minesPlaced / minesTriggered /
    mineFriendSpared. Preset t688-minas, n = 30, 2 min, sin mods, seed 95700 pareada; t688-sonda = minas y off, 3
    semillas (sonda local antes de lanzar). Solo generador."""
    d = load()
    new = []
    sizes = (10, 12, 14)  # ajuste unico del ejecutor: con 4/6/9 la sonda local (3 semillas) dio 100 % azul, 0 pisadas
    for reds in sizes:
        for arm, extra in (('minas', ['blueMines:2']), ('off', ['blueMines:2', 'off:guardMines']), ('sin', [])):
            new.append({'id': 't688-%s-r%d' % (arm, reds), 'terrain': 'flat', 'distance': 32, 'position': 'front',
                        'minutes': 2, 'tags': ['torneo', 'arena:96'] + extra,
                        'note': 'F688: 8 arqueros en HOLD contra carga de %d vindicadores, brazo %s' % (reds, arm),
                        'blue': {'kind': 'guard', 'count': 8, 'role': 'archer', 'rank': 0},
                        'red': {'kind': 'vindicator', 'count': reds, 'role': 'native', 'rank': 0, 'formation': 'LINE',
                                'fireMode': 'NORMAL', 'mounted': False}})
    strip = lambda x: {k: v for k, v in x.items() if k not in ('id', 'note', 'tags')}
    for i in range(0, len(new), 3):
        assert strip(new[i]) == strip(new[i + 1]) == strip(new[i + 2])
        assert new[i + 1]['tags'] == new[i]['tags'] + ['off:guardMines'] and new[i + 2]['tags'] == ['torneo', 'arena:96']
    presets = {'t688-minas': {'scenarios': [x['id'] for x in new], 'seeds': seeds, 'minutes': 2},
               't688-sonda': {'scenarios': [x['id'] for x in new if '-sin-' not in x['id']], 'seeds': 3, 'minutes': 2}}
    replace_round(d, 't688-', new, presets)
    save(d); print(','.join(presets))

def gen_minas690(seeds=30):
    """F690 (O11): rehace F688 (NO MIDE: 8 arqueros matan <= 14 vindicadores antes de la franja de minas). Mismo todo:
    8 arqueros rango 0 en HOLD contra 44 / 50 / 56 vindicadores nativos en LINE desde 32 b (eran 24 / 32 / 40; ajuste tras la sonda), arena 96. Brazos minas
    (blueMines:2), off (blueMines:2 + off:guardMines) y sin. Preset t690-minas, n = 30, 2 min, sin mods, seed 95900
    pareada; t690-sonda = minas y off, 3 semillas (sonda local antes de lanzar). Solo generador."""
    d = load()
    new = []
    sizes = (44, 50, 56)  # ajuste unico del ejecutor: con 24/32/40 la sonda (3 semillas) dio off 100 % azul, 8/8 vivos
    for reds in sizes:
        for arm, extra in (('minas', ['blueMines:2']), ('off', ['blueMines:2', 'off:guardMines']), ('sin', [])):
            new.append({'id': 't690-%s-r%d' % (arm, reds), 'terrain': 'flat', 'distance': 32, 'position': 'front',
                        'minutes': 2, 'tags': ['torneo', 'arena:96'] + extra,
                        'note': 'F690: 8 arqueros en HOLD contra carga de %d vindicadores, brazo %s' % (reds, arm),
                        'blue': {'kind': 'guard', 'count': 8, 'role': 'archer', 'rank': 0},
                        'red': {'kind': 'vindicator', 'count': reds, 'role': 'native', 'rank': 0, 'formation': 'LINE',
                                'fireMode': 'NORMAL', 'mounted': False}})
    strip = lambda x: {k: v for k, v in x.items() if k not in ('id', 'note', 'tags')}
    for i in range(0, len(new), 3):
        assert strip(new[i]) == strip(new[i + 1]) == strip(new[i + 2])
        assert new[i + 1]['tags'] == new[i]['tags'] + ['off:guardMines'] and new[i + 2]['tags'] == ['torneo', 'arena:96']
    presets = {'t690-minas': {'scenarios': [x['id'] for x in new], 'seeds': seeds, 'minutes': 2},
               't690-sonda': {'scenarios': [x['id'] for x in new if '-sin-' not in x['id']], 'seeds': 3, 'minutes': 2}}
    replace_round(d, 't690-', new, presets)
    save(d); print(','.join(presets))

def gen_claves693(seeds=30):
    """F693: la regresión pisa las claves nuevas del juego. Una fila por clave, copia exacta (assert) del escenario de su
    ficha, sin etiquetas que fuercen la regla (la clave queda como en el juego): avance = t639-g16 ([groups]
    advanceCharge, act:stallCharge), quiebre = t652-def ([combat] routTarget, act:routTarget), lanza = t679-lanza
    ([items] spearReach, act:spearReach), minas = t682-minas ([items] guardsPlaceMines, minesPlaced), perdona =
    t686-minas-r20 ([items] mineSparesOwner, mineFriendSpared; 20 zombis pisan más minas que los 8 de t682). Preset
    t693-reg-claves (n = 30, seeds 96100 y 96600; el nombre casa '-reg-' de tools/regresion.py) y t693-sonda (2
    semillas, sonda local). Las filas entran también en reg-vanilla (tools/regresion.py SUITE). Sin mods."""
    d = load()
    # Sonda local (2 semillas, 96100-96101): quiebre (act:routTarget 0/2, gana el rojo sin quiebre) y perdona
    # (mineFriendSpared 0/2, gana el rojo y no se pisa mina) no pasan y quedan fuera; t693-minas lleva también
    # mineFriendSpared (3 en 96100), así que cubre mineSparesOwner.
    rows = (('t693-avance', 't639-g16', {}), ('t693-lanza', 't679-lanza', {}), ('t693-minas', 't682-minas', {}))
    forcing = ('adv:stallCharge', 'off:advanceCharge', 'rout:', 'off:routTarget', 'spear:reach', 'off:spearReach',
               'off:guardMines', 'off:mineSpares')
    presets = _copies(d, rows, 't693-', 'F693', lambda sid: 't693-reg-claves', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, base, _ in rows:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = {k: v for k, v in by[base].items() if k not in ('id', 'note')}
        assert a == b, sid
        assert not [t for t in a['tags'] if t.startswith(forcing)], sid
    presets['t693-reg-claves']['minutes'] = 3
    presets['t693-sonda'] = {'scenarios': list(presets['t693-reg-claves']['scenarios']), 'seeds': 2, 'minutes': 3}
    d['presets'].update(presets)
    save(d); print(','.join(presets))

F694_CHOSEN = 'b20'  # sonda local 97100-97101: b20 azul 2/2, act:routTarget 78 y 70; rd (rojo/empate) y r16 (1 derrota, rout 0) no pasan

def gen_claves694(seeds=30):
    """F694 (O11): fila de regresión que pise [combat] routTarget. Candidatas, copias (assert) de t652-def que cambian UNA
    cosa: b20 = azul count 20, rd = redTier:diamond (en vez de netherite), r16 = rojo count 16 (reparto recortado a los
    16 primeros). Sin etiquetas que fuercen la regla. Preset t694-sonda (2 semillas, 97100-97101, sonda local). Con
    F694_CHOSEN: brazos t694-rout (tal cual) y t694-rout-off (+ off:routTarget), preset t694-reg-rout (n = 30, 3 min,
    seed 97100; el nombre casa '-reg-'); t694-rout entra en reg-vanilla (tools/regresion.py SUITE). Sin mods."""
    d = load()
    by = {sc['id']: sc for sc in d['scenarios']}
    base = by['t652-def']
    assert 'redTier:netherite' in base['tags'] and base['blue']['count'] == 15 and base['red']['count'] == 20
    red16 = 'mix:' + ','.join(base['red']['role'][4:].split(',')[:16])
    tags_rd = [t for t in base['tags'] if not t.startswith('redTier:')] + ['redTier:diamond']
    cands = {'b20': {'blue': 20}, 'rd': {'dropTags': ['redTier:'], 'tags': ['redTier:diamond']},
             'r16': {'red': 16, 'redSpec': {'role': red16}}}
    rows = [(f't694-{k}', 't652-def', ch) for k, ch in cands.items()]
    if F694_CHOSEN:
        ch = cands[F694_CHOSEN]
        rows += [('t694-rout', 't652-def', ch),
                 ('t694-rout-off', 't652-def', dict(ch, tags=list(ch.get('tags', ())) + ['off:routTarget']))]
    presets = _copies(d, rows, 't694-', 'F694',
                      lambda sid: 't694-reg-rout' if sid.startswith('t694-rout') else 't694-sonda', seeds)
    presets['t694-sonda']['seeds'] = 2
    by = {sc['id']: sc for sc in d['scenarios']}
    strip = lambda s: {k: v for k, v in s.items() if k not in ('id', 'note')}
    ref = strip(base)
    forcing = ('rout:', 'off:routTarget')
    for sid, _, _ in rows:
        a = strip(by[sid])
        diff = sorted(k for k in set(a) | set(ref) if a.get(k) != ref.get(k))
        assert diff in (['blue'], ['red'], ['tags']) or sid == 't694-rout-off', (sid, diff)
        assert not [t for t in a['tags'] if t.startswith(forcing)] or sid == 't694-rout-off', sid
    assert by['t694-b20']['blue'] == dict(base['blue'], count=20)
    assert strip(by['t694-rd'])['tags'] == tags_rd
    assert by['t694-r16']['red'] == dict(base['red'], count=16, role=red16)
    if F694_CHOSEN:
        assert strip(by['t694-rout']) == strip(by[f't694-{F694_CHOSEN}'])
        off = strip(by['t694-rout-off'])
        assert off['tags'] == by['t694-rout']['tags'] + ['off:routTarget']
        assert dict(off, tags=None) == dict(strip(by['t694-rout']), tags=None)
        presets['t694-reg-rout']['minutes'] = 3
        assert presets['t694-reg-rout']['scenarios'] == ['t694-rout', 't694-rout-off']
        rv = d['presets']['reg-vanilla']['scenarios']
        if 't694-rout' not in rv:
            rv.append('t694-rout')
    d['presets'].update(presets)
    save(d); print(','.join(presets))

def gen_limpia617(seeds=30):
    """F617 (O11): ¿se cuela estado de una corrida a la siguiente? sim:clean (Java solo sim: InstructionRunner.simReset
    al empezar y al terminar la corrida). Copias exactas (assert) de t604-m75-ns, filas en este orden (la CI corre las
    filas del preset en orden para cada semilla): ctl, ctl-c, unit-c, avz-c, rout-unit-c, rout-avz-c, avz (sucia),
    rout-avz (sucia, justo detrás de avz como en F612). Preset t617-limpia, 8 filas, n = 30, 3 min, sin mods,
    seed 83600 (pareada con F601/F604/F609/F612)."""
    d = load()
    base = 't604-m75-ns'
    c = ['sim:clean']
    unit = ['unit:15', 'unitInstr:U1=MANTENER_LINEA@0']
    avz = ['unit:15', 'unitInstr:U1=AVANZAR@15']
    rows = (('t617-ctl', base, {}),
            ('t617-ctl-c', base, {'tags': c}),
            ('t617-unit-c', base, {'tags': c + unit}),
            ('t617-avz-c', base, {'tags': c + avz}),
            ('t617-rout-unit-c', base, {'tags': c + unit + ['rout:target']}),
            ('t617-rout-avz-c', base, {'tags': c + avz + ['rout:target']}),
            ('t617-avz', base, {'tags': avz}),
            ('t617-rout-avz', base, {'tags': avz + ['rout:target']}))
    presets = _copies(d, rows, 't617-', 'F617', lambda sid: 't617-limpia', seeds)
    by = {sc['id']: sc for sc in d['scenarios']}
    for sid, b0, ch in rows:
        a = {k: v for k, v in by[sid].items() if k not in ('id', 'note')}
        b = json.loads(json.dumps({k: v for k, v in by[b0].items() if k not in ('id', 'note')}))
        for t in ch.get('tags', ()):
            assert not any(x.split(':')[0] == t.split(':')[0] for x in b['tags']), (b0, t)
        b['tags'] += list(ch.get('tags', ()))
        if a != b:
            raise SystemExit(f'F617: {sid} difiere de {b0} + {ch}; no se guarda nada')
        assert a['minutes'] == 3 and 'instruction:MANTENER_LINEA' in a['tags'], sid
    # las filas sucias 7 y 8 son las de F612 (avz, rout-avz) salvo el id
    for mine, old in (('t617-avz', 't612-avz'), ('t617-rout-avz', 't612-rout-avz')):
        if old in by:
            assert sorted(by[mine]['tags']) == sorted(by[old]['tags']), (mine, old)
    presets['t617-limpia']['minutes'] = 3
    assert presets['t617-limpia']['scenarios'] == [r[0] for r in rows]
    save(d); print(','.join(presets))

if __name__ == '__main__':
    cmd = sys.argv[1]
    for _n, _f in (('gen-ordmantener322', gen_ordmantener322), ('gen-cabhoy323', gen_cabhoy323),
                   ('gen-aldeagrupo324', gen_aldeagrupo324), ('gen-retescala325', gen_retescala325),
                   ('gen-cabdura326', gen_cabdura326), ('gen-equivale327', gen_equivale327),
                   ('gen-dung328', gen_dung328), ('gen-cabdura329', gen_cabdura329),
                   ('gen-equivale330', gen_equivale330), ('gen-equivale331', gen_equivale331),
                   ('gen-ignis332', gen_ignis332), ('gen-equivale333', gen_equivale333),
                   ('gen-equivale334', gen_equivale334), ('gen-holdfirm335', gen_holdfirm335),
                   ('gen-retcompacta336', gen_retcompacta336), ('gen-aldeacurva337', gen_aldeacurva337),
                   ('gen-cabvindi338', gen_cabvindi338), ('gen-holdfirm339', gen_holdfirm339),
                   ('gen-aldealejos340', gen_aldealejos340), ('gen-retsorda341', gen_retsorda341),
                   ('gen-cabkite342', gen_cabkite342), ('gen-aldealejos343', gen_aldealejos343),
                   ('gen-cabreves344', gen_cabreves344), ('gen-escmont345', gen_escmont345),
                   ('gen-holdfirm2-347', gen_holdfirm2_347), ('gen-retcomp2-348', gen_retcomp2_348),
                   ('gen-topehoy349', gen_topehoy349), ('gen-culatazo350', gen_culatazo350),
                   ('gen-pelealarga351', gen_pelealarga351), ('gen-culatazovida352', gen_culatazovida352),
                   ('gen-pelealarga2-353', gen_pelealarga2_353),
                   ('gen-monstcurva355', gen_monstcurva355), ('gen-equivalearcos356', gen_equivalearcos356),
                   ('gen-monstsuelo357', gen_monstsuelo357), ('gen-topelod358', gen_topelod358),
                   ('gen-llano359', gen_llano359), ('gen-equivale360', gen_equivale360),
                   ('gen-endercurva361', gen_endercurva361), ('gen-armapropia362', gen_armapropia362),
                   ('gen-armapropia2-363', gen_armapropia2_363), ('gen-topelod364', gen_topelod364),
                   ('gen-llano365', gen_llano365), ('gen-endersuelo366', gen_endersuelo366),
                   ('gen-mixto16c-367', gen_mixto16c_367), ('gen-buttraw-368', gen_buttraw_368),
                   ('gen-gundist369', gen_gundist369), ('gen-buttraw2-370', gen_buttraw2_370),
                   ('gen-harbcurva371', gen_harbcurva371), ('gen-harbsuelo372', gen_harbsuelo372),
                   ('gen-equivalemix373', gen_equivalemix373),
                   ('gen-luxcurva374', gen_luxcurva374), ('gen-equivale64-375', gen_equivale64_375),
                   ('gen-equivalemix64-376', gen_equivalemix64_376), ('gen-topectl377', gen_topectl377),
                   ('gen-remnantcurva378', gen_remnantcurva378),
                   ('gen-equivalearcos64-379', gen_equivalearcos64_379), ('gen-luxarcos380', gen_luxarcos380),
                   ('gen-equivale16-381', gen_equivale16_381), ('gen-buttrawp16-382', gen_buttrawp16_382),
                   ('gen-remnantsync383', gen_remnantsync383), ('gen-equivalearcos16-384', gen_equivalearcos16_384),
                   ('gen-topefase385', gen_topefase385),
                   ('gen-equivale16b-386', gen_equivale16b_386), ('gen-culatazomid-387', gen_culatazomid_387),
                   ('gen-luxsync388', gen_luxsync388), ('gen-equivale8-389', gen_equivale8_389),
                   ('gen-equivalegv8-391', gen_equivalegv8_391),
                   ('gen-equivalegv8b-392', gen_equivalegv8b_392),
                   ('gen-equivalegv8c-393', gen_equivalegv8c_393),
                   ('gen-equivalegv32-394', gen_equivalegv32_394), ('gen-topectl395', gen_topectl395),
                   ('gen-equivalegv32b-396', gen_equivalegv32b_396),
                   ('gen-equivalegv32c-397', gen_equivalegv32c_397),
                   ('gen-cabseca398', gen_cabseca398), ('gen-pieseca399', gen_pieseca399),
                   ('gen-quick400', gen_quick400), ('gen-parejas401', gen_parejas401),
                   ('gen-quick402', gen_quick402), ('gen-qrdefecto403', gen_qrdefecto403),
                   ('gen-qr404', gen_qr404), ('gen-topeqr405', gen_topeqr405),
                   ('gen-qr406', gen_qr406), ('gen-qrescalera407', gen_qrescalera407),
                   ('gen-qrgv408', gen_qrgv408), ('gen-qrescalera409', gen_qrescalera409),
                   ('gen-qrgv410', gen_qrgv410), ('gen-qrarcos411', gen_qrarcos411),
                   ('gen-qrgv412', gen_qrgv412), ('gen-qrarcos413', gen_qrarcos413),
                   ('gen-qrgv414', gen_qrgv414), ('gen-qrgv415', gen_qrgv415),
                   ('gen-qrarcos416', gen_qrarcos416), ('gen-tope417', gen_tope417),
                   ('gen-qrgv418', gen_qrgv418), ('gen-qrmixto419', gen_qrmixto419),
                   ('gen-qrmixto420', gen_qrmixto420), ('gen-dung421', gen_dung421),
                   ('gen-cabseca422', gen_cabseca422), ('gen-qrgv423', gen_qrgv423),
                   ('gen-asedio424', gen_asedio424), ('gen-parejas425', gen_parejas425),
                   ('gen-flechas426', gen_flechas426), ('gen-despliegue427', gen_despliegue427),
                   ('gen-asedio428', gen_asedio428), ('gen-escaleraaj429', gen_escaleraaj429),
                   ('gen-qrgvaj430', gen_qrgvaj430), ('gen-escaleraaj431', gen_escaleraaj431),
                   ('gen-escaleraaj432', gen_escaleraaj432), ('gen-qrgvaj433', gen_qrgvaj433),
                   ('gen-escaleraaj434', gen_escaleraaj434), ('gen-qrgvaj435', gen_qrgvaj435),
                   ('gen-flechas436', gen_flechas436), ('gen-equivale437', gen_equivale437),
                   ('gen-equivalegv438', gen_equivalegv438), ('gen-qrarcos439', gen_qrarcos439),
                   ('gen-equivalegv440', gen_equivalegv440), ('gen-equivalegv441', gen_equivalegv441),
                   ('gen-equivale442', gen_equivale442), ('gen-equivale443', gen_equivale443),
                   ('gen-qrttl444', gen_qrttl444), ('gen-cabhoy445', gen_cabhoy445),
                   ('gen-escaleraaj447', gen_escaleraaj447), ('gen-escaleraaj448', gen_escaleraaj448),
                   ('gen-qrgvaj449', gen_qrgvaj449), ('gen-qrarcos450', gen_qrarcos450),
                   ('gen-qrgvaj451', gen_qrgvaj451), ('gen-cabcomp452', gen_cabcomp452),
                   ('gen-dungkl453', gen_dungkl453), ('gen-dungrango454', gen_dungrango454),
                   ('gen-ordespejo455', gen_ordespejo455), ('gen-ordespejo457', gen_ordespejo457), ('gen-retplantarse456', gen_retplantarse456), ('gen-retplantalos449', gen_retplantalos449),
                   ('gen-dungrango2_458', gen_dungrango2_458), ('gen-topedos459', gen_topedos459),
                   ('gen-ordtam460', gen_ordtam460), ('gen-escaleraaj461', gen_escaleraaj461),
                   ('gen-dungrango3_462', gen_dungrango3_462),
                   ('gen-escaleraaj463', gen_escaleraaj463), ('gen-qrgvaj464', gen_qrgvaj464),
                   ('gen-cabcomp465', gen_cabcomp465), ('gen-qrgvaj466', gen_qrgvaj466),
                   ('gen-cabcomp467', gen_cabcomp467), ('gen-cabcomp471', gen_cabcomp471),
                   ('gen-cabcomp473', gen_cabcomp473), ('gen-vado474', gen_vado474),
                   ('gen-puente475', gen_puente475), ('gen-terrenoaj476', gen_terrenoaj476),
                   ('gen-vado477', gen_vado477), ('gen-puente478', gen_puente478),
                   ('gen-ordespejo479', gen_ordespejo479), ('gen-terrenoaj480', gen_terrenoaj480),
                   ('gen-montepiezas481', gen_montepiezas481), ('gen-topelod482', gen_topelod482),
                   ('gen-vadocal483', gen_vadocal483), ('gen-vado484', gen_vado484),
                   ('gen-ordtope485', gen_ordtope485), ('gen-vado486', gen_vado486),
                   ('gen-cabgrupo487', gen_cabgrupo487), ('gen-vado488', gen_vado488),
                   ('gen-cabgrupo489', gen_cabgrupo489), ('gen-vado490', gen_vado490),
                   ('gen-replica491', gen_replica491), ('gen-vado492', gen_vado492),
                   ('gen-vado494', gen_vado494), ('gen-piezas495', gen_piezas495),
                   ('gen-volea496', gen_volea496), ('gen-cabpiezas497', gen_cabpiezas497),
                   ('gen-vado498', gen_vado498), ('gen-volea499', gen_volea499), ('gen-anillo503', gen_anillo503), ('gen-anillo603', gen_anillo603),
                   ('gen-cadena486', gen_cadena486), ('gen-ref488', gen_ref488),
                   ('gen-ttl504', gen_ttl504), ('gen-ttl508', gen_ttl508), ('gen-ttl509', gen_ttl509), ('gen-ttl505', gen_ttl505), ('gen-ttl518', gen_ttl518), ('gen-regpaq507', gen_regpaq507), ('gen-regfresh520', gen_regfresh520), ('gen-regpaq535', gen_regpaq535), ('gen-paqctx508', gen_paqctx508), ('gen-paqfuera509', gen_paqfuera509), ('gen-paqfuera530', gen_paqfuera530), ('gen-paqgvg533', gen_paqgvg533), ('gen-equivale540', gen_equivale540),('gen-cabpiezas506', gen_cabpiezas506),
                   ('gen-espejo507', gen_espejo507), ('gen-espejo508', gen_espejo508),
                   ('gen-aldea509', gen_aldea509), ('gen-fresh510', gen_fresh510),
                   ('gen-prio511', gen_prio511), ('gen-prio512', gen_prio512),
                   ('gen-mobprio513', gen_mobprio513), ('gen-squad515', gen_squad515), ('gen-cadena521', gen_cadena521), ('gen-huecos546', gen_huecos546), ('gen-huecos548', gen_huecos548), ('gen-regplan549', gen_regplan549), ('gen-cabtecho550', gen_cabtecho550), ('gen-pared551', gen_pared551), ('gen-aldea553', gen_aldea553), ('gen-blazeprio554', gen_blazeprio554), ('gen-fitcalm556', gen_fitcalm556), ('gen-noadv558', gen_noadv558), ('gen-tope559', gen_tope559), ('gen-tope561', gen_tope561), ('gen-huida562', gen_huida562), ('gen-vida564', gen_vida564), ('gen-confianza565', gen_confianza565), ('gen-confianza582', gen_confianza582), ('gen-plan583', gen_plan583), ('gen-moral601', gen_moral601), ('gen-moral604', gen_moral604), ('gen-fuga609', gen_fuga609), ('gen-rem605', gen_rem605), ('gen-cebo602', gen_cebo602), ('gen-plan587', gen_plan587), ('gen-causa597', gen_causa597), ('gen-o3juego606', gen_o3juego606), ('gen-donde610', gen_donde610), ('gen-stand611', gen_stand611), ('gen-rout612', gen_rout612), ('gen-rout613', gen_rout613), ('gen-vida652', gen_vida652), ('gen-guerra656', gen_guerra656), ('gen-puerta616', gen_puerta616), ('gen-hueco620', gen_hueco620), ('gen-cebo621', gen_cebo621), ('gen-dist623', gen_dist623), ('gen-rojo631', gen_rojo631), ('gen-rojo632', gen_rojo632), ('gen-avanza633', gen_avanza633), ('gen-linea634', gen_linea634), ('gen-pie635', gen_pie635), ('gen-cerca636', gen_cerca636), ('gen-plan637', gen_plan637), ('gen-vida639', gen_vida639), ('gen-pinza640', gen_pinza640), ('gen-guerra641', gen_guerra641), ('gen-pinza642', gen_pinza642), ('gen-pinza643', gen_pinza643), ('gen-pinza644', gen_pinza644), ('gen-pinza645', gen_pinza645), ('gen-pinza646', gen_pinza646), ('gen-yunque647', gen_yunque647), ('gen-yunque648', gen_yunque648), ('gen-caido622', gen_caido622), ('gen-caido625', gen_caido625), ('gen-caido626', gen_caido626), ('gen-calma657', gen_calma657), ('gen-calma660', gen_calma660), ('gen-calma662', gen_calma662), ('gen-rendicion663', gen_rendicion663), ('gen-rendicion668', gen_rendicion668), ('gen-firme664', gen_firme664), ('gen-doblez658', gen_doblez658), ('gen-doblez666', gen_doblez666), ('gen-doblez687', gen_doblez687), ('gen-calma667', gen_calma667), ('gen-escena627', gen_escena627), ('gen-escena628', gen_escena628), ('gen-escena629', gen_escena629), ('gen-limpia617', gen_limpia617), ('gen-tributo676', gen_tributo676), ('gen-escudo677', gen_escudo677), ('gen-seguir689', gen_seguir689), ('gen-puerta691', gen_puerta691), ('gen-lanza679', gen_lanza679), ('gen-minas680', gen_minas680), ('gen-minas682', gen_minas682), ('gen-rendicion684', gen_rendicion684), ('gen-saco685', gen_saco685), ('gen-minas686', gen_minas686), ('gen-minas688', gen_minas688), ('gen-minas690', gen_minas690), ('gen-claves693', gen_claves693), ('gen-claves694', gen_claves694), ('gen-gap589', gen_gap589), ('gen-gap591', gen_gap591), ('gen-huir566', gen_huir566), ('gen-arma567', gen_arma567), ('gen-culata569', gen_culata569), ('gen-aa573', gen_aa573), ('gen-culata574', gen_culata574), ('gen-espera571', gen_espera571), ('gen-orden580', gen_orden580), ('gen-camello581', gen_camello581), ('gen-o2juego572', gen_o2juego572),
                   ('gen-mobprio516', gen_mobprio516), ('gen-puente517', gen_puente517),
                   ('gen-mobprio519', gen_mobprio519), ('gen-vetprio522', gen_vetprio522),
                   ('gen-rankmele523', gen_rankmele523), ('gen-outnum524', gen_outnum524),
                   ('gen-equivalegv543', gen_equivalegv543), ('gen-ref544', gen_ref544),
                   ('gen-outnum525', gen_outnum525), ('gen-outnum526', gen_outnum526), ('gen-vet527', gen_vet527)):
        if cmd == _n:
            _f()
    if cmd == 'gen-cabpareja321':
        gen_cabpareja321()
    if cmd == 'gen-aldeagrupo319':
        gen_aldeagrupo319()
    if cmd == 'gen-ordretira320':
        gen_ordretira320()
    if cmd == 'gen-pinzarojo317':
        gen_pinzarojo317()
    if cmd == 'gen-candado318':
        gen_candado318()
    if cmd == 'gen-mixta314':
        gen_mixta314()
    if cmd == 'gen-sordera315':
        gen_sordera315()
    if cmd == 'gen-aldeagrupo316':
        gen_aldeagrupo316()
    if cmd == 'gen-caidopuesto313':
        gen_caidopuesto313()
    if cmd == 'gen-mixta311':
        gen_mixta311()
    if cmd == 'gen-sordera312':
        gen_sordera312()
    if cmd == 'gen-llano310':
        gen_llano310()
    if cmd == 'gen-armagrupo307':
        gen_armagrupo307()
    if cmd == 'gen-llano308':
        gen_llano308()
    if cmd == 'gen-aldeawalk309':
        gen_aldeawalk309()
    if cmd == 'gen-armagrupo306':
        gen_armagrupo306()
    if cmd == 'gen-ordvigente304':
        gen_ordvigente304()
    if cmd == 'gen-armamods305':
        gen_armamods305()
    if cmd == 'gen-bowwalkescala300':
        gen_bowwalkescala300()
    if cmd == 'gen-armageneral298':
        gen_armageneral298()
    if cmd == 'gen-bowwalkjuego298':
        gen_bowwalkjuego298()
    if cmd == 'gen-armaefecto292':
        gen_armaefecto292()
    if cmd == 'gen-arcopies297':
        gen_arcopies297()
    if cmd == 'gen-caidoign293':
        gen_caidoign293()
    if cmd == 'gen-acsync261':
        gen_acsync261()
    if cmd == 'gen-ac800253':
        gen_ac800253()
    if cmd == 'gen-keepdefecto288':
        gen_keepdefecto288()
    if cmd == 'gen-repathdefecto289':
        gen_repathdefecto289()
    if cmd == 'gen-armaefecto290':
        gen_armaefecto290()
    if cmd == 'gen-salidacaido291':
        gen_salidacaido291()
    if cmd == 'gen-arma267':
        gen_arma267()
    if cmd == 'gen-arma265':
        gen_arma265()
    if cmd == 'gen-sg269':
        gen_sg269()
    if cmd == 'gen-sg277':
        gen_sg277()
    if cmd == 'gen-sesgomixto278':
        gen_sesgomixto278()
    if cmd == 'gen-sg276':
        gen_sg276()
    if cmd == 'gen-sg274':
        gen_sg274()
    if cmd == 'gen-ordcolas285':
        gen_ordcolas285()
    if cmd == 'gen-refugiovuelve286':
        gen_refugiovuelve286()
    if cmd == 'gen-lodestado287':
        gen_lodestado287()
    if cmd == 'gen-lodlejos264':
        gen_lodlejos264()
    if cmd == 'gen-lod1000262':
        gen_lod1000262()
    if cmd == 'gen-coste1000255':
        gen_coste1000255()
    if cmd == 'gen-sg272':
        gen_sg272()
    if cmd == 'gen-llano270':
        gen_llano270()
    if cmd == 'gen-dung271':
        gen_dung271()
    if cmd == 'gen-dung268':
        gen_dung268()
    if cmd == 'gen-dung266':
        gen_dung266()
    if cmd == 'gen-dung263':
        gen_dung263()
    if cmd == 'gen-ignishoy264':
        gen_ignishoy264()
    if cmd == 'gen-salida241':
        gen_salida241()
    if cmd == 'gen-salida239':
        gen_salida239()
    if cmd == 'gen-tremorcurva240':
        gen_tremorcurva240()
    if cmd == 'gen-tremorcurva259':
        gen_tremorcurva259()
    if cmd == 'gen-place258':
        gen_place258()
    if cmd == 'gen-responde256':
        gen_responde256()
    if cmd == 'gen-coste1000257':
        gen_coste1000257()
    if cmd == 'gen-syncdefecto254':
        gen_syncdefecto254()
    if cmd == 'gen-salida255':
        gen_salida255()
    if cmd == 'gen-sesgoescala253':
        gen_sesgoescala253()
    if cmd == 'gen-duelosync252':
        gen_duelosync252()
    if cmd == 'gen-coste1000250':
        gen_coste1000250()
    if cmd == 'gen-jefessync251':
        gen_jefessync251()
    if cmd == 'gen-ac600249':
        gen_ac600249()
    if cmd == 'gen-duelopiezas248':
        gen_duelopiezas248()
    if cmd == 'gen-escoltasync247':
        gen_escoltasync247()
    if cmd == 'gen-dueloarcos245':
        gen_dueloarcos245()
    if cmd == 'gen-jefessync246':
        gen_jefessync246()
    if cmd == 'gen-regsync244':
        gen_regsync244()
    if cmd == 'gen-duelomixto243':
        gen_duelomixto243()
    if cmd == 'gen-coste700242':
        gen_coste700242()
    if cmd == 'gen-tremorsync240':
        gen_tremorsync240()
    if cmd == 'gen-cabsync241':
        gen_cabsync241()
    if cmd == 'gen-tremorsync238':
        gen_tremorsync238()
    if cmd == 'gen-aldeasync239':
        gen_aldeasync239()
    if cmd == 'gen-coste600237':
        gen_coste600237()
    if cmd == 'gen-dueloescala235':
        gen_dueloescala235()
    if cmd == 'gen-costesync236':
        gen_costesync236()
    if cmd == 'gen-flanquear234':
        gen_flanquear234()
    if cmd == 'gen-dueloescala233':
        gen_dueloescala233()
    if cmd == 'gen-acsuelo232':
        gen_acsuelo232()
    if cmd == 'gen-spreadsuperior231':
        gen_spreadsuperior231()
    if cmd == 'gen-regsync229':
        gen_regsync229()
    if cmd == 'gen-flanquear230':
        gen_flanquear230()
    if cmd == 'gen-spreadsuperior228':
        gen_spreadsuperior228()
    if cmd == 'gen-sesgo227':
        gen_sesgo227()
    if cmd == 'gen-acsuelo226':
        gen_acsuelo226()
    if cmd == 'gen-syncsuperior225':
        gen_syncsuperior225()
    if cmd == 'gen-duelosync221':
        gen_duelosync221()
    if cmd == 'gen-o8desfase222':
        gen_o8desfase222()
    if cmd == 'gen-flanquear223':
        gen_flanquear223()
    if cmd == 'gen-acmuestra224':
        gen_acmuestra224()
    if cmd == 'gen-cacescala220':
        gen_cacescala220()
    if cmd == 'gen-cacsync217':
        gen_cacsync217()
    if cmd == 'gen-o8anatomia218':
        gen_o8anatomia218()
    if cmd == 'gen-o8rgpartes216':
        gen_o8rgpartes216()
    if cmd == 'gen-o8planmemo215':
        gen_o8planmemo215()
    if cmd == 'gen-o8planmemo214':
        gen_o8planmemo214()
    if cmd == 'gen-o8partes213':
        gen_o8partes213()
    if cmd == 'gen-reparto212':
        gen_reparto212()
    if cmd == 'gen-avanzar210':
        gen_avanzar210()
    if cmd == 'gen-flanquear211':
        gen_flanquear211()
    if cmd == 'gen-flanquear208':
        gen_flanquear208()
    if cmd == 'gen-o8hoy209':
        gen_o8hoy209()
    if cmd == 'gen-avanzar207':
        gen_avanzar207()
    if cmd == 'gen-flanquear206':
        gen_flanquear206()
    if cmd == 'gen-avanzar205':
        gen_avanzar205()
    if cmd == 'gen-avanzar204':
        gen_avanzar204()
    if cmd == 'gen-mantener203':
        gen_mantener203()
    if cmd == 'gen-mantener202':
        gen_mantener202()
    if cmd == 'gen-mantener201':
        gen_mantener201()
    if cmd == 'gen-mantener200':
        gen_mantener200()
    if cmd == 'gen-norule199':
        gen_norule199()
    if cmd == 'gen-retirada198':
        gen_retirada198()
    if cmd == 'gen-retirada197':
        gen_retirada197()
    if cmd == 'gen-escolta196':
        gen_escolta196()
    if cmd == 'gen-reorder193':
        gen_reorder193()
    if cmd == 'gen-closer194':
        gen_closer194()
    if cmd == 'gen-emboscada195':
        gen_emboscada195()
    if cmd == 'gen-emboscada190':
        gen_emboscada190()
    if cmd == 'gen-gvg189':
        gen_gvg189()
    if cmd == 'gen-split188':
        gen_split188()
    if cmd == 'gen-gvg186':
        gen_gvg186()
    if cmd == 'gen-emboscada187':
        gen_emboscada187()
    if cmd == 'gen-closer185':
        gen_closer185()
    if cmd == 'gen-emboscada184':
        gen_emboscada184()
    if cmd == 'gen-aldea183':
        gen_aldea183()
    if cmd == 'gen-gvg182':
        gen_gvg182()
    if cmd == 'gen-nostuck181':
        gen_nostuck181()
    if cmd == 'gen-closer177':
        gen_closer177()
    if cmd == 'gen-aldea180':
        gen_aldea180()
    if cmd == 'gen-escudos179':
        gen_escudos179()
    if cmd == 'gen-cebo178':
        gen_cebo178()
    if cmd == 'gen-closer176':
        gen_closer176()
    if cmd == 'gen-lod175':
        gen_lod175()
    if cmd == 'gen-zombie174':
        gen_zombie174()
    if cmd == 'gen-closer173':
        gen_closer173()
    if cmd == 'gen-fuerza172':
        gen_fuerza172()
    if cmd == 'gen-apply171':
        gen_apply171()
    if cmd == 'gen-multiplicador169':
        gen_multiplicador169()
    if cmd == 'gen-dispersion170':
        gen_dispersion170()
    if cmd == 'gen-ladder167':
        gen_ladder167()
    if cmd == 'gen-dispersion168':
        gen_dispersion168()
    if cmd == 'gen-dispersion162':
        gen_dispersion162()
    if cmd == 'gen-escala164':
        gen_escala164()
    if cmd == 'gen-cebo165':
        gen_cebo165()
    if cmd == 'gen-cebo163':
        gen_cebo163()
    if cmd == 'gen-cebo161':
        gen_cebo161()
    if cmd == 'gen-cebo160':
        gen_cebo160()
    if cmd == 'gen-foco156':
        gen_foco156()
    if cmd == 'gen-retirada166':
        gen_retirada166()
    if cmd == 'gen-retirada159':
        gen_retirada159()
    if cmd == 'gen-lod157':
        gen_lod157()
    if cmd == 'gen-por-partes158':
        gen_porpartes158()
    if cmd == 'gen-por-partes155':
        gen_porpartes155()
    if cmd == 'gen-municion151':
        gen_municion151()
    if cmd == 'gen-por-partes152':
        gen_porpartes152()
    if cmd == 'gen-municion150':
        gen_municion150()
    if cmd == 'gen-tope149':
        gen_tope149()
    if cmd == 'gen-altura148':
        gen_altura148()
    if cmd == 'gen-jefes147':
        gen_jefes147()
    if cmd == 'gen-jefes143':
        gen_jefes143()
    if cmd == 'gen-altura146':
        gen_altura146()
    if cmd == 'gen-altura144':
        gen_altura144()
    if cmd == 'gen-retirada140':
        gen_retirada140()
    if cmd == 'gen-jefes141':
        gen_jefes141()
    if cmd == 'gen-porpartescalma139':
        gen_porpartescalma139()
    if cmd == 'gen-cabvelocidad136':
        gen_cabvelocidad136()
    if cmd == 'gen-porpartescorto137':
        gen_porpartescorto137()
    if cmd == 'gen-foco135':
        gen_foco135()
    if cmd == 'gen-outnumbered133':
        gen_outnumbered133()
    if cmd == 'gen-termopilas134':
        gen_termopilas134()
    if cmd == 'gen-porpartes132':
        gen_porpartes132()
    if cmd == 'gen-tope131':
        gen_tope131()
    if cmd == 'gen-desigual130':
        gen_desigual130()
    if cmd == 'gen-retirada127':
        gen_retirada127()
    if cmd == 'gen-veterania138':
        gen_veterania138()
    if cmd == 'gen-veterania128':
        gen_veterania128()
    if cmd == 'gen-caballeria129':
        gen_caballeria129()
    if cmd == 'gen-persecucion125':
        gen_persecucion125()
    if cmd == 'gen-veterania124':
        gen_veterania124()
    if cmd == 'gen-tope122':
        gen_tope122()
    if cmd == 'gen-persecucion123':
        gen_persecucion123()
    if cmd == 'gen-persecucion121':
        gen_persecucion121()
    if cmd == 'gen-foco119':
        gen_foco119()
    if cmd == 'gen-espejo120':
        gen_espejo120()
    elif cmd == 'gen-espejo126':
        gen_espejo126()
    if cmd == 'gen-retirada118':
        gen_retirada118()
    if cmd == 'gen-piezas117':
        gen_piezas117()
    if cmd == 'gen-ablacion115':
        gen_ablacion115()
    if cmd == 'gen-tope116':
        gen_tope116()
    if cmd == 'gen-base400-114':
        gen_base400_114()
    if cmd == 'gen-gvimpactos113':
        gen_gvimpactos113()
    if cmd == 'gen-struct29':
        gen_struct29(sys.argv[2])
    elif cmd == 'gen-bosses28':  # gen-bosses28 <ronda> [tamaños, p. ej. 8 o 16,32,64]
        gen_bosses28(sys.argv[2], sizes=tuple(int(x) for x in sys.argv[3].split(',')) if len(sys.argv) > 3 else (16, 32, 64))
    elif cmd == 'gen-kite27':
        gen_kite27(sys.argv[2])
    elif cmd == 'gen-bestiary26':
        gen_bestiary26(sys.argv[2])
    elif cmd == 'gen-bestiary25':
        gen_bestiary25(sys.argv[2])
    elif cmd == 'gen-ceiling24':
        gen_ceiling24(sys.argv[2])
    elif cmd == 'gen-cal':
        gen_cal(sys.argv[2], int(sys.argv[3]) if len(sys.argv) > 3 else 4)
    elif cmd == 'calibrate':
        print(json.dumps(calibrate(sys.argv[2:]), indent=1))
    elif cmd == 'gen-rank':
        gen_rank(sys.argv[2], sys.argv[3])
    elif cmd == 'gen-check':
        gen_check(sys.argv[2], sys.argv[3])
    elif cmd == 'gen-food':
        gen_food(sys.argv[2], sys.argv[3])
    elif cmd == 'gen-final':
        gen_final(sys.argv[2], sys.argv[3], sys.argv[4:])
    elif cmd == 'report':
        md, manual = report(sys.argv[2], sys.argv[3:])
        print(md)
        print('\n<!-- manual -->\n' + json.dumps(manual, ensure_ascii=False))
    elif cmd == 'gen-duel':
        gen_duel(sys.argv[2], only=sys.argv[3].split(',') if len(sys.argv) > 3 else None)
    elif cmd == 'gen-volea':
        gen_volea(sys.argv[2], sys.argv[3])
    elif cmd == 'gen-ceiling':
        gen_ceiling(sys.argv[2])
    elif cmd == 'gen-o1o4-67':
        gen_o1o4_67()
    elif cmd == 'gen-pinza69':
        gen_pinza69()
    elif cmd == 'gen-aldea70':
        gen_aldea70()
    elif cmd == 'gen-cab71':
        gen_cab71()
    elif cmd == 'gen-tremor72':
        gen_tremor72()
    elif cmd == 'gen-ignis73':
        gen_ignis73()
    elif cmd == 'gen-o1-74':
        gen_o1_74()
    elif cmd == 'gen-ignis75':
        gen_ignis75()
    elif cmd == 'gen-o1-76':
        gen_o1_76()
    elif cmd == 'gen-aldea77':
        gen_aldea77()
    elif cmd == 'gen-cab78':
        gen_cab78()
    elif cmd == 'gen-cab79':
        gen_cab79()
    elif cmd == 'gen-o1-80':
        gen_o1_80()
    elif cmd == 'gen-aldea81':
        gen_aldea81()
    elif cmd == 'gen-tremor83':
        gen_tremor83()
    elif cmd == 'gen-aldea84':
        gen_aldea84()
    elif cmd == 'gen-reg85':
        gen_reg85()
    elif cmd == 'gen-aldea86':
        gen_aldea86()
    elif cmd == 'gen-tremor87':
        gen_tremor87()
    elif cmd == 'gen-def88':
        gen_def88()
    elif cmd == 'gen-aldea89':
        gen_aldea89()
    elif cmd == 'gen-refugio90':
        gen_refugio90()
    elif cmd == 'gen-aldea91':
        gen_aldea91()
    elif cmd == 'gen-refugio92':
        gen_refugio92()
    elif cmd == 'gen-escala93':
        gen_escala93()
    elif cmd == 'gen-escala94':
        gen_escala94()
    elif cmd == 'gen-escala96':
        gen_escala96()
    elif cmd == 'gen-fuego95':
        gen_fuego95()
    elif cmd == 'gen-refugio97':
        gen_refugio97()
    elif cmd == 'gen-escala98':
        gen_escala98()
    elif cmd == 'gen-escala99':
        gen_escala99()
    elif cmd == 'gen-escala100':
        gen_escala100()
    elif cmd == 'gen-refugio101':
        gen_refugio101()
    elif cmd == 'gen-aldea102':
        gen_aldea102()
    elif cmd == 'gen-bosque103':
        gen_bosque103()
    elif cmd == 'gen-aldea104':
        gen_aldea104()
    elif cmd == 'gen-bosque105':
        gen_bosque105()
    elif cmd == 'gen-aldea106':
        gen_aldea106()
    elif cmd == 'gen-refugio107':
        gen_refugio107()
    elif cmd == 'gen-cobertura108':
        gen_cobertura108()
    elif cmd == 'gen-escala109':
        gen_escala109()
    elif cmd == 'gen-gvdispara112':
        gen_gvdispara112()
    elif cmd == 'gen-multiplicador111':
        gen_multiplicador111()
    elif cmd == 'gen-aldea110':
        gen_aldea110()
    elif cmd == 'gen-o2-68':
        gen_o2_68()
    elif cmd == 'gen-cebo64':
        gen_cebo64()
    elif cmd == 'gen-retaguardia66':
        gen_retaguardia66()
    elif cmd == 'gen-tremor65':
        gen_tremor65()
    elif cmd == 'gen-units56':
        gen_units56()
    elif cmd == 'gen-units56b':
        gen_units56b()
    elif cmd == 'gen-ignis58':
        gen_ignis58()
    elif cmd == 'gen-o1-63':
        gen_o1_63()
    elif cmd == 'gen-jefes62':
        gen_jefes62()
    elif cmd == 'gen-jefes61':
        gen_jefes61()
    elif cmd == 'gen-tremor60':
        gen_tremor60()
    elif cmd == 'gen-horde57':
        gen_horde57()
    elif cmd == 'gen-relay55':
        gen_relay55()
    elif cmd == 'gen-relay55b':
        gen_relay55b()
    elif cmd == 'gen-realstrat54':
        gen_realstrat54()
    elif cmd == 'gen-village53':
        gen_village53()
    elif cmd == 'gen-escape52':
        gen_escape52()
    elif cmd == 'gen-melee51':
        gen_melee51()
    elif cmd == 'gen-horse50':
        gen_horse50()
    elif cmd == 'gen-rider49':
        gen_rider49()
    elif cmd == 'gen-confirm48':
        gen_confirm48()
    elif cmd == 'gen-attraction47':
        gen_attraction47()
    elif cmd == 'gen-cavalry46':
        gen_cavalry46()
    elif cmd == 'gen-retreat44':
        gen_retreat44()
    elif cmd == 'gen-standoff45':
        gen_standoff45()
    elif cmd == 'gen-coordceiling43':
        gen_coordceiling43()
    elif cmd == 'gen-numbers42':
        gen_numbers42()
    elif cmd == 'gen-standoff41':
        gen_standoff41()
    elif cmd == 'gen-night37':
        gen_night37()
    elif cmd == 'gen-guns36':
        gen_guns36(sys.argv[2])
    elif cmd == 'gen-numbers35':
        gen_numbers35(sys.argv[2])
    elif cmd == 'gen-morale34':
        gen_morale34(sys.argv[2])
    elif cmd == 'gen-dummy':
        gen_dummy(sys.argv[2])
    elif cmd == 'gen-giants32':
        gen_giants32(sys.argv[2])
    elif cmd == 'gen-giants31':
        gen_giants31(sys.argv[2])
    elif cmd == 'gen-giants30':
        gen_giants30(sys.argv[2])
    elif cmd == 'gen-bestiary':
        gen_bestiary(sys.argv[2])
    elif cmd == 'gen-creeper':
        gen_creeper(sys.argv[2])
    elif cmd == 'gen-waves':
        gen_waves(sys.argv[2])
    elif cmd == 'gen-testudo':
        gen_testudo(sys.argv[2])
    elif cmd == 'testudo':
        print(testudo_table(sys.argv[2:]))
    elif cmd == 'gen-threats':
        gen_threats(sys.argv[2])
    elif cmd == 'gen-escort':
        gen_escort(sys.argv[2])
    elif cmd == 'escort':
        print(escort_table(sys.argv[2:]))
    elif cmd == 'waves':
        print(waves_table(sys.argv[2:]))
    elif cmd == 'confirm':  # confirm <final.jsonl,...> <confirm.jsonl,...>
        md, rows = confirm(sys.argv[2].split(','), sys.argv[3].split(','))
        print(md)
        print('\n<!-- rows -->\n' + json.dumps(rows, ensure_ascii=False))
    elif cmd == 'duel':
        print(duel(sys.argv[2:]))
    elif cmd == 'groups':
        print(groups(sys.argv[2:]))
    elif cmd == 'analyze':
        for row in analyze(sys.argv[2:]):
            print('{threat:9} {comp:7} {resp:11} n={n:3} win={win:.2f}±{win_se:.2f} surv={surv:.2f}±{surv_se:.2f} kill_s={kill_s:.0f}'.format(**row))
