# Simulación Rally - lote 20261216-064722-t520-reg-vanilla

Preset `t520-reg-vanilla` · velocidad `sprint` · 49 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t520-frp-t25-vanilla-hordas-husk-base-r40 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 24 ± 0 | 963 ± 6 | 28 ± 3 | 95 % ± 1 | 6.9 ± 0.5 | 8.8 ± 0.6 | 0 |
| t520-frp-t25-vanilla-raros-wither_skeleton-base-r12 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 11 ± 0 | 279 ± 4 | 4 ± 1 | 89 % ± 2 | 15.3 ± 0.2 | 6.5 ± 0.1 | 0 |
| t520-frp-t25-vanilla-tiradores-drowned-base-r24 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 17 ± 0 | 571 ± 5 | 8 ± 2 | 92 % ± 1 | 11.6 ± 0.3 | 7.2 ± 0.1 | 0 |
| t520-frp-t25-vanilla-raros-vindicator-base-r6 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 7 ± 0 | 164 ± 3 | 1 ± 1 | 95 % ± 1 | 12.3 ± 0.6 | 5.3 ± 0.2 | 0 |
| t520-frp-t25-vanilla-hordas-spider-base-r24 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 13 ± 0 | 463 ± 6 | 6 ± 2 | 93 % ± 1 | 7.9 ± 0.1 | 6.8 ± 0.3 | 0 |
| t520-frp-t25-vanilla-tiradores-stray-base-r32 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 24 ± 0 | 598 ± 8 | 23 ± 2 | 90 % ± 1 | 15.9 ± 0.2 | 8.3 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t520-frp-t25-vanilla-hordas-husk-base-r40 semilla 69700: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 48 de 48 corridas ✓

## Motivos de decisión (cambios registrados): ENGAGE 396, LOW_HEALTH_RETREAT 1, MORALE_SHAKEN 2, OUT_OF_RANGE 3, SEEK_ENEMY 3, TOO_CLOSE 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
