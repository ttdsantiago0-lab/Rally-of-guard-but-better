# Simulación Rally - lote 20261222-084202-t646-pinzadefensa

Preset `t646-pinzadefensa` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t646-m20-asalto | 30 | 100 % ± 0 | 0 % ± 0 | 16.0 ± 0.0 | 0.0 ± 0.0 | 54 ± 0 | 468 ± 1 | 0 ± 0 | 78 % ± 1 | 50.8 ± 0.1 | 8.4 ± 0.1 | 0 |
| t646-m20-march | 30 | 95 % ± 3 | 5 % ± 3 | 13.0 ± 0.4 | 0.8 ± 0.4 | 56 ± 11 | 463 ± 5 | 139 ± 10 | 82 % ± 1 | 36.9 ± 1.0 | 13.7 ± 0.3 | 0 |
| t646-m20-march-guard | 30 | 100 % ± 0 | 0 % ± 0 | 14.4 ± 0.3 | 0.0 ± 0.0 | 33 ± 1 | 470 ± 1 | 97 ± 10 | 80 % ± 1 | 38.8 ± 0.7 | 13.4 ± 0.2 | 0 |
| t646-r14-asalto | 30 | 100 % ± 0 | 0 % ± 0 | 14.2 ± 0.2 | 0.0 ± 0.0 | 49 ± 0 | 324 ± 1 | 79 ± 5 | 80 % ± 1 | 53.2 ± 0.1 | 7.7 ± 0.0 | 0 |
| t646-r14-march | 30 | 85 % ± 6 | 15 % ± 6 | 10.0 ± 0.9 | 0.7 ± 0.3 | 41 ± 7 | 324 ± 3 | 179 ± 20 | 73 % ± 1 | 42.2 ± 1.5 | 11.9 ± 0.2 | 0 |
| t646-r14-march-guard | 30 | 98 % ± 2 | 2 % ± 2 | 11.8 ± 0.4 | 0.0 ± 0.0 | 37 ± 7 | 327 ± 1 | 140 ± 9 | 75 % ± 1 | 42.9 ± 1.1 | 12.5 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t646-m20-asalto semilla 89900: sprint → blue (16/0 vivos), normal → blue (16/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 176 de 176 corridas ✓

## Vínculos del plan (segundos ejecutados / saltados y por qué)
- t646-m20-march: linkSkipped:PINCER:missing_cap=234s linkStep:PINCER=865s
- t646-m20-march-guard: linkSkipped:PINCER:missing_cap=7s linkStep:PINCER=843s
- t646-r14-march: linkStep:PINCER=750s
- t646-r14-march-guard: linkStep:PINCER=753s

## Causas de muerte del bando azul (causa:tipo=bajas)
- t646-m20-march: enemy:mob=90
- t646-m20-march-guard: enemy:mob=48
- t646-r14-asalto: enemy:arrow=53
- t646-r14-march: enemy:arrow=158 enemy:mob=23
- t646-r14-march-guard: enemy:arrow=118 enemy:mob=7 other(minecraft:arrow):arrow=1

## Motivos de decisión (cambios registrados): COUNTERATTACK 50, ENGAGE 6077, FOCUS_FIRE 486, FORMATION_HOLD 5172, INSTRUCTION 3080, LOW_HEALTH_RETREAT 1585, MORALE_SHAKEN 3189, MORALE_WAVERING 570, NONE 9, ORDER_OVERRIDE 2178, OUT_OF_RANGE 2817, PAIR_BOUND 533, RALLIED 317, REFUSE_ATTACK 99, ROUTED_FLEE 401, SEEK_ENEMY 1733, SHOOT_AND_MOVE 856, TARGET_PRIORITY 2929, THREAT_MEMORY 59, TOO_CLOSE 333, UNIT_BROKEN 69

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
