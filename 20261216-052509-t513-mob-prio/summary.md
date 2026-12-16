# Simulación Rally - lote 20261216-052509-t513-mob-prio

Preset `t513-mob-prio` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t513-blaze-base | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 8 ± 0 | 192 ± 1 | 14 ± 1 | 93 % ± 1 | 24.6 ± 0.1 | 6.7 ± 0.1 | 0 |
| t513-blaze-sinprio | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 8 ± 0 | 194 ± 1 | 14 ± 1 | 92 % ± 1 | 24.7 ± 0.1 | 6.5 ± 0.1 | 0 |
| t513-skel-base | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 20 ± 0 | 496 ± 3 | 14 ± 1 | 90 % ± 1 | 16.2 ± 0.1 | 7.9 ± 0.1 | 0 |
| t513-skel-sinprio | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 21 ± 0 | 500 ± 3 | 14 ± 1 | 91 % ± 1 | 16.3 ± 0.1 | 7.8 ± 0.1 | 0 |
| t513-creeper-base | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 18 ± 0 | 431 ± 13 | 1 ± 0 | 95 % ± 1 | 10.9 ± 0.2 | 5.9 ± 0.2 | 0 |
| t513-creeper-sinprio | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 18 ± 0 | 430 ± 11 | 1 ± 0 | 95 % ± 1 | 11.1 ± 0.1 | 6.0 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t513-blaze-base semilla 67900: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Motivos de decisión (cambios registrados): ENGAGE 4134, FOCUS_FIRE 618, FORMATION_HOLD 115, NONE 5, OUT_OF_RANGE 515, PAIR_BOUND 1250, SEEK_ENEMY 311, SHOOT_AND_MOVE 757, TARGET_PRIORITY 1527

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
