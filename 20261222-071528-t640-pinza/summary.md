# Simulación Rally - lote 20261222-071528-t640-pinza

Preset `t640-pinza` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t640-g-asalto | 30 | 50 % ± 0 | 50 % ± 0 | 16.0 ± 0.0 | 10.0 ± 0.0 | 180 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 18.5 ± 0.0 | 5.3 ± 0.0 | 0 |
| t640-g-pinza | 30 | 62 % ± 4 | 38 % ± 4 | 15.6 ± 0.2 | 7.4 ± 0.8 | 148 ± 11 | 61 ± 19 | 28 ± 9 | 23 % ± 7 | 31.2 ± 1.4 | 6.8 ± 0.5 | 0 |
| t640-v-asalto | 30 | 100 % ± 0 | 0 % ± 0 | 16.0 ± 0.0 | 0.0 ± 0.0 | 9 ± 0 | 279 ± 2 | 0 ± 0 | 83 % ± 1 | 20.3 ± 0.3 | 10.0 ± 0.1 | 0 |
| t640-v-pinza | 30 | 100 % ± 0 | 0 % ± 0 | 16.0 ± 0.0 | 0.0 ± 0.0 | 9 ± 0 | 279 ± 1 | 0 ± 0 | 84 % ± 1 | 20.8 ± 0.3 | 9.9 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t640-g-asalto semilla 89900: sprint → draw (16/10 vivos), normal → draw (16/10 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Vínculos del plan (segundos ejecutados / saltados y por qué)
- t640-g-pinza: linkSkipped:PINCER:missing_cap=6s linkStep:PINCER=4272s
- t640-v-pinza: linkStep:PINCER=115s

## Causas de muerte del bando azul (causa:tipo=bajas)
- t640-g-pinza: enemy:arrow=10 enemy:mob=2

## Motivos de decisión (cambios registrados): COUNTERATTACK 7, ENGAGE 1419, FOCUS_FIRE 594, FORMATION_HOLD 2157, INSTRUCTION 610, LOW_HEALTH_RETREAT 57, MORALE_SHAKEN 72, MORALE_WAVERING 1, OUT_OF_RANGE 283, PAIR_BOUND 450, SEEK_ENEMY 1254, SHOOT_AND_MOVE 290, TARGET_PRIORITY 237, THREAT_MEMORY 8, TOO_CLOSE 13

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t640-g-asalto: 30/30 corridas llegaron al tope de tiempo
- t640-g-pinza: 23/30 corridas llegaron al tope de tiempo
