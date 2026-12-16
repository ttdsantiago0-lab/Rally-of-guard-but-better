# Simulación Rally - lote 20261216-092129-t535-reg-vanilla

Preset `t535-reg-vanilla` · velocidad `sprint` · 49 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t535-pqh-t25-vanilla-hordas-husk-base-r40 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 24 ± 0 | 958 ± 5 | 31 ± 6 | 96 % ± 1 | 6.4 ± 0.1 | 8.1 ± 0.3 | 0 |
| t535-pqh-t25-vanilla-raros-wither_skeleton-base-r12 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 11 ± 0 | 287 ± 3 | 4 ± 1 | 92 % ± 1 | 15.4 ± 0.3 | 6.3 ± 0.1 | 0 |
| t535-pqh-t25-vanilla-tiradores-drowned-base-r24 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 18 ± 0 | 568 ± 5 | 20 ± 5 | 92 % ± 1 | 11.5 ± 0.2 | 7.0 ± 0.2 | 0 |
| t535-pqh-t25-vanilla-raros-vindicator-base-r6 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 7 ± 0 | 162 ± 3 | 0 ± 0 | 91 % ± 2 | 13.0 ± 0.5 | 5.7 ± 0.1 | 0 |
| t535-pqh-t25-vanilla-hordas-spider-base-r24 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 13 ± 0 | 455 ± 7 | 5 ± 1 | 91 % ± 1 | 7.9 ± 0.1 | 6.2 ± 0.3 | 0 |
| t535-pqh-t25-vanilla-tiradores-stray-base-r32 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 24 ± 0 | 583 ± 6 | 18 ± 3 | 89 % ± 1 | 16.0 ± 0.2 | 8.4 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t535-pqh-t25-vanilla-hordas-husk-base-r40 semilla 73700: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 48 de 48 corridas ✓

## Motivos de decisión (cambios registrados): ENGAGE 395, LOW_HEALTH_RETREAT 2, MORALE_SHAKEN 2, SEEK_ENEMY 1, TOO_CLOSE 2

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
