# Simulación Rally - lote 20261216-104634-t544-referencia-paq

Preset `t544-referencia-paq` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t544-ref | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 14.0 ± 0.4 | 11 ± 0 | 212 ± 4 | 339 ± 1 | 86 % ± 1 | 8.1 ± 0.1 | 9.3 ± 0.2 | 0 |
| t544-ref-paq | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 13.6 ± 0.3 | 11 ± 0 | 215 ± 3 | 339 ± 1 | 88 % ± 1 | 8.2 ± 0.1 | 9.1 ± 0.3 | 0 |
| t544-num | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 7.2 ± 0.2 | 13 ± 0 | 222 ± 3 | 343 ± 1 | 85 % ± 1 | 9.2 ± 0.2 | 9.0 ± 0.3 | 0 |
| t544-num-paq | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 7.0 ± 0.2 | 13 ± 0 | 224 ± 4 | 341 ± 1 | 83 % ± 1 | 9.2 ± 0.1 | 8.9 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t544-ref semilla 75300: sprint → red (0/15 vivos), normal → red (0/12 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Causas de muerte del bando azul (causa:tipo=bajas)
- t544-ref: enemy:arrow=339 enemy:mob=111
- t544-ref-paq: enemy:arrow=334 enemy:mob=116
- t544-num: enemy:arrow=413 enemy:mob=37
- t544-num-paq: enemy:arrow=398 enemy:mob=52

## Motivos de decisión (cambios registrados): COUNTERATTACK 75, DEGRADED_BUDGET 10, ENGAGE 6539, FOCUS_FIRE 9, MORALE_SHAKEN 1434, MORALE_WAVERING 76, NONE 12, OUTNUMBERED 101, OUT_OF_RANGE 5, PAIR_BOUND 660, REFUSE_ATTACK 60, SEEK_ENEMY 32, SHOOT_AND_MOVE 249, TARGET_PRIORITY 3562, THREAT_MEMORY 136, TOO_CLOSE 31

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
