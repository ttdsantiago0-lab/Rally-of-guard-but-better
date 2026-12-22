# Simulación Rally - lote 20261222-082639-t645-pinzarojomelee

Preset `t645-pinzarojomelee` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t645-m14-asalto | 30 | 100 % ± 0 | 0 % ± 0 | 16.0 ± 0.0 | 0.0 ± 0.0 | 49 ± 0 | 326 ± 1 | 0 ± 0 | 75 % ± 1 | 52.8 ± 0.1 | 8.2 ± 0.0 | 0 |
| t645-m14-pinza-hold | 30 | 100 % ± 0 | 0 % ± 0 | 15.9 ± 0.1 | 0.0 ± 0.0 | 24 ± 0 | 328 ± 1 | 10 ± 2 | 68 % ± 1 | 49.8 ± 0.8 | 13.0 ± 0.2 | 0 |
| t645-m14-pinza-march | 30 | 100 % ± 0 | 0 % ± 0 | 15.1 ± 0.2 | 0.0 ± 0.0 | 29 ± 0 | 329 ± 1 | 60 ± 7 | 75 % ± 1 | 41.7 ± 0.9 | 13.3 ± 0.2 | 0 |
| t645-m20-asalto | 30 | 100 % ± 0 | 0 % ± 0 | 16.0 ± 0.0 | 0.0 ± 0.0 | 54 ± 0 | 463 ± 2 | 0 ± 0 | 78 % ± 1 | 50.9 ± 0.1 | 8.4 ± 0.1 | 0 |
| t645-m20-pinza-hold | 30 | 100 % ± 0 | 0 % ± 0 | 15.9 ± 0.1 | 0.0 ± 0.0 | 27 ± 0 | 469 ± 1 | 26 ± 3 | 76 % ± 1 | 43.4 ± 0.6 | 12.9 ± 0.2 | 0 |
| t645-m20-pinza-march | 30 | 100 % ± 0 | 0 % ± 0 | 13.5 ± 0.3 | 0.0 ± 0.0 | 34 ± 1 | 470 ± 1 | 114 ± 11 | 79 % ± 1 | 38.6 ± 1.3 | 13.3 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t645-m14-asalto semilla 89900: sprint → blue (16/0 vivos), normal → blue (16/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Vínculos del plan (segundos ejecutados / saltados y por qué)
- t645-m14-pinza-hold: linkStep:PINCER=581s
- t645-m14-pinza-march: linkStep:PINCER=721s
- t645-m20-pinza-hold: linkStep:PINCER=653s
- t645-m20-pinza-march: linkSkipped:PINCER:missing_cap=11s linkStep:PINCER=844s

## Causas de muerte del bando azul (causa:tipo=bajas)
- t645-m14-pinza-hold: enemy:mob=3
- t645-m14-pinza-march: enemy:mob=26
- t645-m20-pinza-hold: enemy:mob=3
- t645-m20-pinza-march: enemy:mob=75

## Motivos de decisión (cambios registrados): COUNTERATTACK 29, DEGRADED_BUDGET 1, ENGAGE 5956, FOCUS_FIRE 830, FORMATION_HOLD 6065, INSTRUCTION 3074, LOW_HEALTH_RETREAT 960, MORALE_SHAKEN 3087, MORALE_WAVERING 406, NONE 1, ORDER_OVERRIDE 1021, OUT_OF_RANGE 3152, PAIR_BOUND 475, REFUSE_ATTACK 44, ROUTED_FLEE 19, SEEK_ENEMY 1780, SHOOT_AND_MOVE 922, TARGET_PRIORITY 3458, THREAT_MEMORY 38, TOO_CLOSE 314, UNIT_BROKEN 29

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
