# Simulación Rally - lote 20261226-172303-t687-doblez-media

Preset `t687-doblez-media` · velocidad `sprint` · 271 corridas · 9 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t687-r44-asalto | 30 | 73 % ± 8 | 27 % ± 8 | 12.2 ± 1.4 | 6.6 ± 2.1 | 45 ± 3 | 996 ± 17 | 355 ± 25 | 78 % ± 2 | 19.0 ± 1.1 | 7.3 ± 0.3 | 0 |
| t687-r44-linea | 30 | 67 % ± 9 | 33 % ± 9 | 10.9 ± 1.4 | 9.0 ± 2.4 | 45 ± 3 | 979 ± 20 | 379 ± 26 | 80 % ± 2 | 17.5 ± 1.2 | 6.9 ± 0.2 | 0 |
| t687-r44-doblez | 30 | 53 % ± 9 | 47 % ± 9 | 9.0 ± 1.6 | 10.8 ± 2.4 | 52 ± 8 | 952 ± 23 | 435 ± 27 | 86 % ± 2 | 15.6 ± 1.2 | 9.2 ± 0.3 | 0 |
| t687-r46-asalto | 30 | 43 % ± 9 | 57 % ± 9 | 7.5 ± 1.6 | 16.4 ± 2.7 | 48 ± 3 | 949 ± 25 | 435 ± 29 | 83 % ± 2 | 14.6 ± 1.4 | 6.5 ± 0.2 | 0 |
| t687-r46-linea | 30 | 33 % ± 9 | 67 % ± 9 | 5.6 ± 1.5 | 19.7 ± 2.6 | 50 ± 3 | 926 ± 23 | 469 ± 26 | 87 % ± 2 | 12.9 ± 1.3 | 6.6 ± 0.2 | 0 |
| t687-r46-doblez | 30 | 17 % ± 7 | 83 % ± 7 | 2.5 ± 1.1 | 24.7 ± 2.3 | 41 ± 3 | 854 ± 27 | 523 ± 15 | 93 % ± 1 | 10.4 ± 1.0 | 8.0 ± 0.3 | 0 |
| t687-r48-asalto | 30 | 23 % ± 8 | 77 % ± 8 | 3.6 ± 1.2 | 24.4 ± 2.8 | 51 ± 7 | 916 ± 31 | 508 ± 21 | 91 % ± 2 | 11.9 ± 1.2 | 6.7 ± 0.2 | 0 |
| t687-r48-linea | 30 | 17 % ± 7 | 83 % ± 7 | 2.6 ± 1.1 | 27.3 ± 2.4 | 46 ± 3 | 887 ± 25 | 519 ± 19 | 91 % ± 2 | 10.9 ± 1.0 | 6.8 ± 0.3 | 0 |
| t687-r48-doblez | 30 | 3 % ± 3 | 97 % ± 3 | 0.6 ± 0.6 | 33.1 ± 1.3 | 29 ± 1 | 796 ± 16 | 542 ± 9 | 96 % ± 1 | 8.1 ± 0.5 | 7.8 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t687-r44-asalto semilla 90200: sprint → blue (18/0 vivos), normal → blue (18/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 99 de 99 corridas ✓

## Vínculos del plan (segundos ejecutados / saltados y por qué)
- t687-r44-doblez: linkSkipped:AMBUSH:missing_cap=296s linkStep:AMBUSH=944s
- t687-r46-doblez: linkSkipped:AMBUSH:missing_cap=118s linkStep:AMBUSH=698s
- t687-r48-doblez: linkSkipped:AMBUSH:missing_cap=50s linkStep:AMBUSH=574s

## Causas de muerte del bando azul (causa:tipo=bajas)
- t687-r44-asalto: enemy:mob=353
- t687-r44-linea: enemy:mob=394
- t687-r44-doblez: enemy:mob=450
- t687-r46-asalto: enemy:mob=496
- t687-r46-linea: enemy:mob=553
- t687-r46-doblez: enemy:mob=645
- t687-r48-asalto: enemy:mob=611
- t687-r48-linea: enemy:mob=641
- t687-r48-doblez: enemy:mob=701

## Motivos de decisión (cambios registrados): COUNTERATTACK 861, DEGRADED_BUDGET 35, ENGAGE 47893, FOCUS_FIRE 2895, FORMATION_HOLD 5555, LOW_HEALTH_RETREAT 24482, MORALE_SHAKEN 1233, MORALE_WAVERING 719, NONE 11688, ORDER_OVERRIDE 4288, OUTNUMBERED 6, OUT_OF_RANGE 6371, PAIR_BOUND 4879, RALLIED 211, ROUTED_FLEE 681, SEEK_ENEMY 1650, SHOOT_AND_MOVE 2814, TARGET_PRIORITY 36751, THREAT_MEMORY 3152, TOO_CLOSE 1842, UNIT_BROKEN 712

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
