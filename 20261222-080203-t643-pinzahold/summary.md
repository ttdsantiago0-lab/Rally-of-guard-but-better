# Simulación Rally - lote 20261222-080203-t643-pinzahold

Preset `t643-pinzahold` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t643-asalto | 30 | 100 % ± 0 | 0 % ± 0 | 14.2 ± 0.2 | 0.0 ± 0.0 | 49 ± 1 | 325 ± 1 | 80 ± 7 | 81 % ± 1 | 53.2 ± 0.2 | 7.7 ± 0.1 | 0 |
| t643-pinza | 30 | 100 % ± 0 | 0 % ± 0 | 13.7 ± 0.2 | 0.0 ± 0.0 | 26 ± 1 | 328 ± 1 | 76 ± 4 | 70 % ± 1 | 52.9 ± 0.7 | 12.6 ± 0.3 | 0 |
| t643-pinza-hold | 30 | 100 % ± 0 | 0 % ± 0 | 13.7 ± 0.3 | 0.0 ± 0.0 | 25 ± 0 | 327 ± 1 | 80 ± 5 | 70 % ± 1 | 50.1 ± 0.7 | 12.1 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t643-asalto semilla 89900: sprint → blue (15/0 vivos), normal → blue (14/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Vínculos del plan (segundos ejecutados / saltados y por qué)
- t643-pinza: linkStep:PINCER=622s
- t643-pinza-hold: linkStep:PINCER=604s

## Causas de muerte del bando azul (causa:tipo=bajas)
- t643-asalto: enemy:arrow=55
- t643-pinza: enemy:arrow=67 enemy:mob=1
- t643-pinza-hold: enemy:arrow=68 enemy:mob=1

## Motivos de decisión (cambios registrados): DEGRADED_BUDGET 1, ENGAGE 2502, FOCUS_FIRE 314, FORMATION_HOLD 2830, INSTRUCTION 1274, LOW_HEALTH_RETREAT 620, MORALE_SHAKEN 1217, MORALE_WAVERING 128, NONE 8, OUT_OF_RANGE 1338, PAIR_BOUND 47, REFUSE_ATTACK 8, ROUTED_FLEE 5, SEEK_ENEMY 521, SHOOT_AND_MOVE 359, TARGET_PRIORITY 862, TOO_CLOSE 34, UNIT_BROKEN 18

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
