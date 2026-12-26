# Simulación Rally - lote 20261226-021149-t658-doblez

Preset `t658-doblez` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t658-r40-asalto | 30 | 97 % ± 3 | 3 % ± 3 | 18.2 ± 0.7 | 0.7 ± 0.7 | 33 ± 2 | 940 ± 4 | 224 ± 13 | 71 % ± 1 | 22.6 ± 0.6 | 6.7 ± 0.1 | 0 |
| t658-r40-linea | 30 | 97 % ± 3 | 3 % ± 3 | 18.2 ± 0.7 | 0.5 ± 0.5 | 34 ± 2 | 944 ± 4 | 233 ± 14 | 72 % ± 1 | 22.9 ± 0.6 | 7.0 ± 0.1 | 0 |
| t658-r40-yunque | 30 | 80 % ± 7 | 20 % ± 7 | 14.0 ± 1.3 | 3.8 ± 1.4 | 40 ± 3 | 920 ± 11 | 350 ± 22 | 80 % ± 2 | 18.3 ± 1.0 | 10.3 ± 0.3 | 0 |
| t658-r40-doblez | 30 | 93 % ± 5 | 7 % ± 5 | 16.8 ± 0.9 | 1.1 ± 0.8 | 38 ± 3 | 945 ± 6 | 303 ± 17 | 78 % ± 1 | 20.9 ± 0.8 | 10.3 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t658-r40-asalto semilla 90200: sprint → blue (16/0 vivos), normal → blue (16/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 110 de 110 corridas ✓

## Vínculos del plan (segundos ejecutados / saltados y por qué)
- t658-r40-yunque: linkSkipped:AMBUSH:missing_cap=313s linkStep:AMBUSH=1105s
- t658-r40-doblez: linkSkipped:AMBUSH:missing_cap=403s linkStep:AMBUSH=1181s

## Causas de muerte del bando azul (causa:tipo=bajas)
- t658-r40-asalto: enemy:mob=173
- t658-r40-linea: enemy:mob=174
- t658-r40-yunque: enemy:mob=301
- t658-r40-doblez: enemy:mob=216

## Motivos de decisión (cambios registrados): COUNTERATTACK 330, DEGRADED_BUDGET 24, ENGAGE 18686, FOCUS_FIRE 1332, FORMATION_HOLD 3117, LOW_HEALTH_RETREAT 7929, MORALE_SHAKEN 194, MORALE_WAVERING 76, NONE 2083, ORDER_OVERRIDE 381, OUTNUMBERED 4, OUT_OF_RANGE 3876, PAIR_BOUND 2510, RALLIED 19, ROUTED_FLEE 66, SEEK_ENEMY 1015, SHOOT_AND_MOVE 1496, TARGET_PRIORITY 14649, THREAT_MEMORY 862, TOO_CLOSE 758, UNIT_BROKEN 132

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
