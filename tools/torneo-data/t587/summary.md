# Simulación Rally - lote 20261219-030004-t587-plan2

Preset `t587-plan2` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t587-p-ref | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 13.6 ± 0.3 | 11 ± 0 | 218 ± 3 | 340 ± 1 | 87 % ± 1 | 8.2 ± 0.1 | 9.1 ± 0.3 | 0 |
| t587-p-linea40 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 7.3 ± 0.3 | 22 ± 1 | 317 ± 7 | 348 ± 1 | 85 % ± 1 | 20.4 ± 0.4 | 4.5 ± 0.1 | 0 |
| t587-p-partes | 30 | 97 % ± 3 | 3 % ± 3 | 4.8 ± 0.3 | 0.2 ± 0.2 | 22 ± 0 | 452 ± 1 | 275 ± 6 | 82 % ± 1 | 14.4 ± 0.2 | 9.5 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t587-p-ref semilla 82550: sprint → red (0/13 vivos), normal → red (0/12 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 29 de 29 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t587-p-ref: enemy:arrow=324 enemy:mob=126
- t587-p-linea40: enemy:arrow=378 enemy:mob=72
- t587-p-partes: enemy:arrow=261 enemy:mob=46

## Motivos de decisión (cambios registrados): COUNTERATTACK 54, DEGRADED_BUDGET 5, ENGAGE 6166, FOCUS_FIRE 220, FORMATION_HOLD 159, INSTRUCTION 450, MORALE_SHAKEN 1367, MORALE_WAVERING 96, NONE 25, OUTNUMBERED 18, OUT_OF_RANGE 413, PAIR_BOUND 899, REFUSE_ATTACK 87, ROUTED_FLEE 19, SEEK_ENEMY 69, SHOOT_AND_MOVE 442, TARGET_PRIORITY 2915, THREAT_MEMORY 105, TOO_CLOSE 79, UNIT_BROKEN 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
