# Simulación Rally - lote 20261227-173817-reg-vanilla

Preset `reg-vanilla` · velocidad `sprint` · 73 corridas · 9 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t25-vanilla-hordas-husk-base-r40 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 25 ± 1 | 957 ± 6 | 35 ± 4 | 95 % ± 1 | 6.9 ± 0.4 | 8.5 ± 0.4 | 0 |
| t25-vanilla-raros-wither_skeleton-base-r12 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 11 ± 0 | 285 ± 1 | 4 ± 1 | 92 % ± 1 | 15.6 ± 0.3 | 6.6 ± 0.1 | 0 |
| t25-vanilla-tiradores-drowned-base-r24 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 18 ± 0 | 566 ± 7 | 18 ± 3 | 94 % ± 1 | 11.8 ± 0.2 | 7.5 ± 0.2 | 0 |
| t25-vanilla-raros-vindicator-base-r6 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 7 ± 0 | 163 ± 2 | 1 ± 1 | 90 % ± 2 | 13.2 ± 0.6 | 5.5 ± 0.2 | 0 |
| t25-vanilla-hordas-spider-base-r24 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 13 ± 0 | 453 ± 5 | 4 ± 1 | 93 % ± 1 | 7.7 ± 0.1 | 6.3 ± 0.2 | 0 |
| t25-vanilla-tiradores-stray-base-r32 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 24 ± 1 | 580 ± 8 | 17 ± 2 | 90 % ± 1 | 16.1 ± 0.4 | 8.2 ± 0.2 | 0 |
| t693-avance | 8 | 100 % ± 0 | 0 % ± 0 | 8.1 ± 0.7 | 0.0 ± 0.0 | 114 ± 1 | 367 ± 2 | 244 ± 11 | 90 % ± 2 | 36.8 ± 0.2 | 6.4 ± 0.0 | 0 |
| t693-lanza | 8 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 10 ± 0 | 148 ± 0 | 21 ± 1 | 0 % ± 0 | 2.6 ± 0.2 | 2.4 ± 0.3 | 0 |
| t693-minas | 8 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 13 ± 1 | 182 ± 4 | 28 ± 2 | 0 % ± 0 | 3.0 ± 0.3 | 3.9 ± 0.5 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t25-vanilla-hordas-husk-base-r40 semilla 96100: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 72 de 72 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t693-avance: enemy:arrow=53 enemy:mob=10

## Motivos de decisión (cambios registrados): COUNTERATTACK 35, ENGAGE 978, FORMATION_HOLD 458, INSTRUCTION 1212, LOW_HEALTH_RETREAT 11, MORALE_SHAKEN 26, MORALE_WAVERING 3, PAIR_BOUND 92, SEEK_ENEMY 244, SHOOT_AND_MOVE 35, TARGET_PRIORITY 341, THREAT_MEMORY 29, TOO_CLOSE 39

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
