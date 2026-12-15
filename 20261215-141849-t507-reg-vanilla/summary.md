# Simulación Rally - lote 20261215-141849-t507-reg-vanilla

Preset `t507-reg-vanilla` · velocidad `sprint` · 49 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t507-paq-t25-vanilla-hordas-husk-base-r40 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 24 ± 0 | 960 ± 4 | 28 ± 4 | 96 % ± 1 | 6.5 ± 0.2 | 8.1 ± 0.4 | 0 |
| t507-paq-t25-vanilla-raros-wither_skeleton-base-r12 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 11 ± 0 | 284 ± 2 | 5 ± 2 | 90 % ± 2 | 15.5 ± 0.3 | 6.3 ± 0.1 | 0 |
| t507-paq-t25-vanilla-tiradores-drowned-base-r24 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 17 ± 0 | 569 ± 8 | 14 ± 2 | 91 % ± 2 | 11.3 ± 0.2 | 6.9 ± 0.2 | 0 |
| t507-paq-t25-vanilla-raros-vindicator-base-r6 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 7 ± 0 | 162 ± 3 | 1 ± 1 | 89 % ± 3 | 12.3 ± 0.6 | 5.4 ± 0.1 | 0 |
| t507-paq-t25-vanilla-hordas-spider-base-r24 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 13 ± 1 | 459 ± 7 | 5 ± 1 | 94 % ± 1 | 8.0 ± 0.2 | 6.4 ± 0.2 | 0 |
| t507-paq-t25-vanilla-tiradores-stray-base-r32 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 24 ± 0 | 598 ± 7 | 19 ± 3 | 91 % ± 1 | 15.8 ± 0.2 | 8.2 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t507-paq-t25-vanilla-hordas-husk-base-r40 semilla 66100: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 48 de 48 corridas ✓

## Motivos de decisión (cambios registrados): ENGAGE 395, LOW_HEALTH_RETREAT 2, MORALE_SHAKEN 1, MORALE_WAVERING 2, SEEK_ENEMY 2

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
