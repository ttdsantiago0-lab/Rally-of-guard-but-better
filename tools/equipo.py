#!/usr/bin/env python3
"""Freno del equipo (docs/equipo/). Uso:
  python3 tools/equipo.py turno ROL   -> sale 0 y suma un turno si el rol tiene presupuesto hoy y no hay pausa; si no, 1
Lee el presupuesto de docs/equipo/OBJETIVOS.md (tabla "Presupuesto") y escribe docs/equipo/estado.json."""
import datetime, json, os, re, sys

HERE = os.path.dirname(os.path.abspath(__file__))
EQ = os.path.join(os.path.dirname(HERE), 'docs', 'equipo')


def budget():
    lim = {}
    for line in open(os.path.join(EQ, 'OBJETIVOS.md'), encoding='utf-8'):
        m = re.match(r'\|\s*(orquestador|ejecutor|analista)\s*\|\s*(\d+)\s*\|', line)
        if m:
            lim[m.group(1)] = int(m.group(2))
    return lim


def temporal():
    """Override line in OBJETIVOS.md, e.g. '- Temporal hasta 2026-11-17T12:00Z: orquestador 40, ejecutor 25, analista 25,
    espera 0' (David 2026-11-16: use Fable as much as possible until the weekly reset). Returns (limits, wait) or None."""
    for line in open(os.path.join(EQ, 'OBJETIVOS.md'), encoding='utf-8'):
        m = re.match(r'-\s*Temporal hasta (\d{4}-\d\d-\d\dT\d\d:\d\d)Z:\s*(.*)', line)
        if not m:
            continue
        if datetime.datetime.utcnow() >= datetime.datetime.strptime(m.group(1), '%Y-%m-%dT%H:%M'):
            continue   # expired line: look for a later one
        lim = {k: int(v) for k, v in re.findall(r'(orquestador|ejecutor|analista)\s+(\d+)', m.group(2))}
        w = re.search(r'espera\s+(\d+)', m.group(2))
        return lim, (int(w.group(1)) if w else None)
    return None


def parada():
    """'- Parada hasta 2027-01-01T22:00Z: motivo' in OBJETIVOS.md stops every role until that time (David, 2026-12-29).
    It expires by itself. Returns the end time while it applies, else None."""
    for line in open(os.path.join(EQ, 'OBJETIVOS.md'), encoding='utf-8'):
        m = re.match(r'-\s*Parada hasta (\d{4}-\d\d-\d\dT\d\d:\d\d)Z', line)
        if m and datetime.datetime.utcnow() < datetime.datetime.strptime(m.group(1), '%Y-%m-%dT%H:%M'):
            return m.group(1)
    return None


def cooldown():
    """Minutes each role must wait between two turns (OBJETIVOS.md: '| rol | turnos | ... |' plus 'Espera mínima')."""
    wait = {}
    for line in open(os.path.join(EQ, 'OBJETIVOS.md'), encoding='utf-8'):
        m = re.match(r'-\s*Espera mínima\s+(orquestador|ejecutor|analista):\s*(\d+)\s*min', line)
        if m:
            wait[m.group(1)] = int(m.group(2))
    return wait


FABLE_DIA = 2        # David, 2026-11-22: Fable solo como orquestador, un par de veces al día, para lo más importante
FABLE_GAP_H = 8

def modelo(default, fable):
    """Prints the orchestrator model for this turn: Fable if today's Fable turns < FABLE_DIA and the last one was
    FABLE_GAP_H hours ago or more; otherwise the default (Opus)."""
    if not fable:
        print(default); return 0
    st = json.load(open(os.path.join(EQ, 'estado.json'), encoding='utf-8'))
    now = datetime.datetime.utcnow()
    n = st.get('fable_hoy', 0) if st.get('fable_dia') == now.strftime('%Y-%m-%d') else 0
    last = st.get('ultimo_fable')
    gap = (now - datetime.datetime.strptime(last, '%Y-%m-%dT%H:%M:%SZ')).total_seconds() / 3600 if last else 99
    print(fable if n < FABLE_DIA and (gap >= FABLE_GAP_H or gap < 0) else default)
    return 0

def main():
    if len(sys.argv) >= 4 and sys.argv[1] == 'modelo':
        return modelo(sys.argv[2], sys.argv[3] if len(sys.argv) > 3 else '')
    if len(sys.argv) < 3 or sys.argv[1] != 'turno':
        print(__doc__)
        return 2
    rol = sys.argv[2]
    if parada():
        print(f'equipo parado por David hasta {parada()}Z')
        return 1
    path = os.path.join(EQ, 'estado.json')
    st = json.load(open(path, encoding='utf-8'))
    hoy = datetime.datetime.utcnow().strftime('%Y-%m-%d')
    if st.get('dia') != hoy:
        st['dia'] = hoy
        st['turnos_hoy'] = {k: 0 for k in st.get('turnos_hoy', {})}
    if st.get('pausa') and rol != 'orquestador':
        print('equipo en pausa: solo el orquestador puede revisar si David respondió')
        return 1
    tmp = temporal()
    lim = (tmp[0] if tmp and rol in tmp[0] else budget()).get(rol, 0)
    used = st.setdefault('turnos_hoy', {}).get(rol, 0)
    if used >= lim:
        print(f'sin presupuesto hoy para {rol}: {used}/{lim}')
        return 1
    # 2026-11-15 (David): spread the turns over the day instead of spending them all in one night.
    now = datetime.datetime.utcnow()
    last = st.setdefault('ultimo_por_rol', {}).get(rol)
    wait = cooldown().get(rol, 0) if not (tmp and tmp[1] is not None) else tmp[1]
    if last and wait:
        gap = (now - datetime.datetime.strptime(last, '%Y-%m-%dT%H:%M:%SZ')).total_seconds() / 60.0
        # 2026-11-19: an agent once wrote a future time here by hand and the freno blocked the analyst; ignore it.
        if 0 <= gap < wait:
            print(f'{rol}: espera mínima {wait} min, han pasado {gap:.0f}')
            return 3   # 2026-11-22: el flujo reintenta tras unos minutos en vez de perder el turno
    st['ultimo_por_rol'][rol] = now.strftime('%Y-%m-%dT%H:%M:%SZ')
    if 'fable' in os.environ.get('MODELO', ''):
        if st.get('fable_dia') != hoy:
            st['fable_dia'], st['fable_hoy'] = hoy, 0
        st['fable_hoy'] = st.get('fable_hoy', 0) + 1
        st['ultimo_fable'] = now.strftime('%Y-%m-%dT%H:%M:%SZ')
    st['turnos_hoy'][rol] = used + 1
    json.dump(st, open(path, 'w', encoding='utf-8'), ensure_ascii=False, indent=2)
    print(f'turno {used + 1}/{lim} de {rol}')
    return 0


if __name__ == '__main__':
    sys.exit(main())
