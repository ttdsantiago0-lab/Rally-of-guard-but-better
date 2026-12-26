# Simulación Rally - lote 20261226-030057-t666-doblez-dura

Preset `t666-doblez-dura` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t666-r52-asalto | 30 | 3 % ± 3 | 97 % ± 3 | 0.5 ± 0.5 | 39.9 ± 1.4 | 31 ± 2 | 815 ± 19 | 544 ± 8 | 95 % ± 1 | 8.1 ± 0.4 | 6.0 ± 0.1 | 0 |
| t666-r52-linea | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 41.3 ± 0.7 | 26 ± 1 | 784 ± 13 | 549 ± 0 | 96 % ± 0 | 8.1 ± 0.1 | 5.8 ± 0.1 | 0 |
| t666-r52-doblez | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 41.8 ± 0.7 | 24 ± 1 | 760 ± 14 | 549 ± 0 | 96 % ± 0 | 7.9 ± 0.1 | 7.9 ± 0.3 | 0 |
| t666-r64-asalto | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 56.8 ± 0.4 | 19 ± 0 | 740 ± 11 | 549 ± 0 | 97 % ± 0 | 8.5 ± 0.1 | 6.4 ± 0.1 | 0 |
| t666-r64-linea | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 58.1 ± 0.4 | 19 ± 0 | 706 ± 10 | 549 ± 0 | 97 % ± 0 | 8.6 ± 0.1 | 6.6 ± 0.1 | 0 |
| t666-r64-doblez | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 59.0 ± 0.3 | 19 ± 0 | 697 ± 10 | 549 ± 0 | 98 % ± 0 | 8.5 ± 0.1 | 7.8 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t666-r52-asalto semilla 90200: sprint → red (0/39 vivos), normal → red (0/39 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 1 de 1 corridas ✓

## Vínculos del plan (segundos ejecutados / saltados y por qué)
- t666-r52-doblez: linkSkipped:AMBUSH:missing_cap=57s linkStep:AMBUSH=495s
- t666-r64-doblez: linkSkipped:AMBUSH:missing_cap=57s linkStep:AMBUSH=433s

## Causas de muerte del bando azul (causa:tipo=bajas)
- t666-r52-asalto: enemy:mob=705
- t666-r52-linea: enemy:mob=720
- t666-r52-doblez: enemy:mob=720
- t666-r64-asalto: enemy:mob=720
- t666-r64-linea: enemy:mob=720
- t666-r64-doblez: enemy:mob=720

## Motivos de decisión (cambios registrados): COUNTERATTACK 699, DEGRADED_BUDGET 59, ENGAGE 36263, FOCUS_FIRE 1618, FORMATION_HOLD 3009, LOW_HEALTH_RETREAT 11253, MORALE_SHAKEN 242, MORALE_WAVERING 71, NONE 3899, ORDER_OVERRIDE 2442, OUT_OF_RANGE 3060, PAIR_BOUND 2095, RALLIED 2, ROUTED_FLEE 46, SEEK_ENEMY 1486, SHOOT_AND_MOVE 1181, STUCK 2, TARGET_PRIORITY 28240, THREAT_MEMORY 1964, TOO_CLOSE 888, UNIT_BROKEN 361

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
