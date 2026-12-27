# Simulación Rally - lote 20261227-175403-reg-vanilla

Preset `reg-vanilla` · velocidad `sprint` · 81 corridas · 10 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t25-vanilla-hordas-husk-base-r40 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 24 ± 0 | 962 ± 5 | 29 ± 4 | 97 % ± 1 | 6.9 ± 0.5 | 8.2 ± 0.2 | 0 |
| t25-vanilla-raros-wither_skeleton-base-r12 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 11 ± 0 | 286 ± 3 | 3 ± 1 | 88 % ± 2 | 15.1 ± 0.3 | 7.0 ± 0.1 | 0 |
| t25-vanilla-tiradores-drowned-base-r24 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 17 ± 0 | 569 ± 8 | 10 ± 2 | 91 % ± 1 | 11.6 ± 0.2 | 7.3 ± 0.2 | 0 |
| t25-vanilla-raros-vindicator-base-r6 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 7 ± 0 | 162 ± 1 | 1 ± 1 | 90 % ± 2 | 12.1 ± 0.6 | 5.3 ± 0.1 | 0 |
| t25-vanilla-hordas-spider-base-r24 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 13 ± 0 | 463 ± 7 | 6 ± 2 | 92 % ± 1 | 7.9 ± 0.3 | 6.7 ± 0.2 | 0 |
| t25-vanilla-tiradores-stray-base-r32 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 24 ± 0 | 589 ± 7 | 24 ± 2 | 92 % ± 1 | 15.5 ± 0.3 | 8.2 ± 0.2 | 0 |
| t693-avance | 8 | 100 % ± 0 | 0 % ± 0 | 9.3 ± 1.1 | 0.0 ± 0.0 | 115 ± 1 | 367 ± 3 | 233 ± 14 | 88 % ± 2 | 36.5 ± 0.1 | 6.4 ± 0.0 | 0 |
| t693-lanza | 8 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 10 ± 0 | 148 ± 0 | 21 ± 1 | 0 % ± 0 | 2.7 ± 0.2 | 2.9 ± 0.3 | 0 |
| t693-minas | 8 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 12 ± 0 | 171 ± 6 | 23 ± 2 | 0 % ± 0 | 2.7 ± 0.1 | 3.3 ± 0.3 | 0 |
| t694-rout | 8 | 94 % ± 6 | 6 % ± 6 | 17.6 ± 0.5 | 0.1 ± 0.1 | 53 ± 18 | 457 ± 5 | 133 ± 13 | 71 % ± 2 | 38.4 ± 4.4 | 5.2 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t25-vanilla-hordas-husk-base-r40 semilla 97100: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 80 de 80 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t693-avance: enemy:arrow=51 enemy:mob=3
- t694-rout: enemy:arrow=14 enemy:mob=5

## Motivos de decisión (cambios registrados): COUNTERATTACK 21, DEGRADED_BUDGET 1, ENGAGE 1558, FOCUS_FIRE 76, FORMATION_HOLD 578, INSTRUCTION 1559, LOW_HEALTH_RETREAT 6, MORALE_SHAKEN 113, MORALE_WAVERING 2, OUT_OF_RANGE 169, PAIR_BOUND 162, REFUSE_ATTACK 1, ROUTED_FLEE 130, SEEK_ENEMY 258, SHOOT_AND_MOVE 88, TARGET_PRIORITY 556, THREAT_MEMORY 24, TOO_CLOSE 32

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
