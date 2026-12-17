# Simulación Rally - lote 20261217-042057-t549-reg-vanilla

Preset `t549-reg-vanilla` · velocidad `sprint` · 49 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t549-pqp-t25-vanilla-hordas-husk-base-r40 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 24 ± 0 | 953 ± 6 | 31 ± 4 | 96 % ± 1 | 7.0 ± 0.4 | 8.4 ± 0.4 | 0 |
| t549-pqp-t25-vanilla-raros-wither_skeleton-base-r12 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 11 ± 0 | 279 ± 4 | 3 ± 1 | 90 % ± 1 | 15.6 ± 0.4 | 6.5 ± 0.1 | 0 |
| t549-pqp-t25-vanilla-tiradores-drowned-base-r24 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 17 ± 0 | 574 ± 4 | 12 ± 5 | 90 % ± 1 | 11.7 ± 0.3 | 7.1 ± 0.2 | 0 |
| t549-pqp-t25-vanilla-raros-vindicator-base-r6 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 7 ± 0 | 165 ± 3 | 3 ± 2 | 91 % ± 3 | 12.6 ± 0.4 | 5.4 ± 0.2 | 0 |
| t549-pqp-t25-vanilla-hordas-spider-base-r24 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 13 ± 1 | 454 ± 9 | 4 ± 1 | 92 % ± 2 | 7.8 ± 0.2 | 6.8 ± 0.4 | 0 |
| t549-pqp-t25-vanilla-tiradores-stray-base-r32 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 24 ± 0 | 596 ± 7 | 23 ± 3 | 89 % ± 1 | 16.0 ± 0.3 | 8.6 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t549-pqp-t25-vanilla-hordas-husk-base-r40 semilla 76300: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 48 de 48 corridas ✓

## Motivos de decisión (cambios registrados): COUNTERATTACK 1, ENGAGE 400, LOW_HEALTH_RETREAT 9, MORALE_SHAKEN 5, MORALE_WAVERING 5, NONE 1, OUT_OF_RANGE 7, ROUTED_FLEE 2, SEEK_ENEMY 2, TOO_CLOSE 2

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
