# Simulación Rally - lote 20261129-041341-t257-o8-1000

Preset `t257-o8-1000` · velocidad `sprint` · 46 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t257-800-mixto | 15 | 50 % ± 0 | 50 % ± 0 | 71.1 ± 10.8 | 69.3 ± 9.6 | 180 ± 0 | 8677 ± 170 | 8675 ± 214 | 67 % ± 1 | 40.0 ± 1.1 | 24.3 ± 0.4 | 0 |
| t257-900-mixto | 15 | 47 % ± 3 | 53 % ± 3 | 90.1 ± 14.1 | 72.2 ± 16.3 | 176 ± 4 | 9729 ± 329 | 9471 ± 253 | 64 % ± 1 | 40.7 ± 1.3 | 25.4 ± 0.4 | 0 |
| t257-1000-mixto | 15 | 50 % ± 0 | 50 % ± 0 | 96.9 ± 12.3 | 99.0 ± 13.3 | 180 ± 0 | 10571 ± 297 | 10615 ± 242 | 64 % ± 1 | 38.7 ± 0.7 | 26.4 ± 0.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t257-800-mixto semilla 25700: sprint → draw (15/50 vivos), normal → draw (121/19 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 44 de 44 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t257-800-mixto: enemy:arrow=4599 enemy:mob=335
- t257-900-mixto: enemy:arrow=5070 enemy:mob=329
- t257-1000-mixto: enemy:arrow=5688 enemy:mob=359

## Motivos de decisión (cambios registrados): ENGAGE 75635, LOW_HEALTH_RETREAT 22374, MORALE_SHAKEN 28437, MORALE_WAVERING 15006, NONE 17845, ORDER_OVERRIDE 2514, OUT_OF_RANGE 35330, RALLIED 43, REFUSE_ATTACK 8068, ROUTED_FLEE 19385, SEEK_ENEMY 5163, STUCK 40, TOO_CLOSE 8, UNIT_BROKEN 6910

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t257-800-mixto: 15/15 corridas llegaron al tope de tiempo
- t257-900-mixto: 14/15 corridas llegaron al tope de tiempo
- t257-1000-mixto: 15/15 corridas llegaron al tope de tiempo
