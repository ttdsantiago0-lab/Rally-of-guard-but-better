# Simulación Rally - lote 20261222-090552-t648-yunque-sup

Preset `t648-yunque-sup` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t648-r32-asalto | 30 | 100 % ± 0 | 0 % ± 0 | 22.2 ± 0.2 | 0.0 ± 0.0 | 25 ± 0 | 747 ± 2 | 126 ± 5 | 67 % ± 1 | 23.8 ± 0.4 | 7.2 ± 0.1 | 0 |
| t648-r32-linea | 30 | 100 % ± 0 | 0 % ± 0 | 22.2 ± 0.2 | 0.0 ± 0.0 | 26 ± 0 | 750 ± 2 | 126 ± 4 | 67 % ± 1 | 24.9 ± 0.5 | 7.5 ± 0.1 | 0 |
| t648-r32-yunque | 30 | 100 % ± 0 | 0 % ± 0 | 21.6 ± 0.3 | 0.0 ± 0.0 | 25 ± 0 | 752 ± 2 | 152 ± 5 | 74 % ± 1 | 20.5 ± 0.6 | 11.2 ± 0.2 | 0 |
| t648-r40-asalto | 30 | 97 % ± 3 | 3 % ± 3 | 18.1 ± 0.7 | 0.5 ± 0.5 | 33 ± 2 | 942 ± 4 | 233 ± 14 | 72 % ± 1 | 22.2 ± 0.7 | 6.6 ± 0.1 | 0 |
| t648-r40-linea | 30 | 93 % ± 5 | 7 % ± 5 | 17.6 ± 1.0 | 1.2 ± 0.9 | 35 ± 3 | 940 ± 5 | 245 ± 18 | 73 % ± 1 | 21.8 ± 0.7 | 7.2 ± 0.2 | 0 |
| t648-r40-yunque | 30 | 83 % ± 7 | 17 % ± 7 | 14.7 ± 1.3 | 3.1 ± 1.4 | 40 ± 4 | 921 ± 13 | 327 ± 22 | 79 % ± 2 | 19.2 ± 0.9 | 10.5 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t648-r32-asalto semilla 90200: sprint → blue (23/0 vivos), normal → blue (23/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 172 de 172 corridas ✓

## Vínculos del plan (segundos ejecutados / saltados y por qué)
- t648-r32-yunque: linkSkipped:AMBUSH:missing_cap=44s linkStep:AMBUSH=1140s
- t648-r40-yunque: linkSkipped:AMBUSH:missing_cap=260s linkStep:AMBUSH=1256s

## Causas de muerte del bando azul (causa:tipo=bajas)
- t648-r32-asalto: enemy:mob=55
- t648-r32-linea: enemy:mob=54
- t648-r32-yunque: enemy:mob=73
- t648-r40-asalto: enemy:mob=176
- t648-r40-linea: enemy:mob=191
- t648-r40-yunque: enemy:mob=280

## Motivos de decisión (cambios registrados): COUNTERATTACK 328, DEGRADED_BUDGET 60, ENGAGE 24582, FOCUS_FIRE 1974, FORMATION_HOLD 5019, LOW_HEALTH_RETREAT 9710, MORALE_SHAKEN 224, MORALE_WAVERING 62, NONE 2191, ORDER_OVERRIDE 282, OUTNUMBERED 4, OUT_OF_RANGE 5922, PAIR_BOUND 3652, RALLIED 21, ROUTED_FLEE 59, SEEK_ENEMY 1772, SHOOT_AND_MOVE 2181, TARGET_PRIORITY 19421, THREAT_MEMORY 887, TOO_CLOSE 682, UNIT_BROKEN 155

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
