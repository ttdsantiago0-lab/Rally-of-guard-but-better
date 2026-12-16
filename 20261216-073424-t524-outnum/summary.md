# Simulación Rally - lote 20261216-073424-t524-outnum

Preset `t524-outnum` · velocidad `sprint` · 361 corridas · 12 escenarios.
> Mobs ajenos retirados del campo entre corridas (tercer bando oculto): {minecraft:zombie_villager=95}

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t524-r1-t5-final-zombie-mele-base | 30 | 33 % ± 9 | 67 % ± 9 | 1.8 ± 0.5 | 6.0 ± 0.8 | 32 ± 1 | 588 ± 7 | 165 ± 7 | 0 % ± 0 | 4.1 ± 0.1 | 5.5 ± 0.3 | 0 |
| t524-r1-t5-final-skeleton-mele-base | 30 | 97 % ± 3 | 3 % ± 3 | 6.7 ± 0.3 | 0.1 ± 0.1 | 30 ± 1 | 508 ± 4 | 116 ± 4 | 0 % ± 0 | 6.7 ± 0.3 | 8.6 ± 0.3 | 0 |
| t524-r1-t5-final-zombie-escudo-base | 30 | 87 % ± 6 | 13 % ± 6 | 5.6 ± 0.4 | 1.2 ± 0.6 | 34 ± 1 | 738 ± 3 | 106 ± 7 | 0 % ± 0 | 4.2 ± 0.2 | 6.2 ± 0.4 | 0 |
| t524-r1-t11-skeleton-cab-base | 30 | 100 % ± 0 | 0 % ± 0 | 7.7 ± 0.1 | 0.0 ± 0.0 | 22 ± 0 | 739 ± 4 | 69 ± 2 | 95 % ± 0 | 7.3 ± 0.1 | 7.2 ± 0.2 | 0 |
| t524-r5-t5-final-zombie-mele-base | 30 | 3 % ± 3 | 97 % ± 3 | 0.2 ± 0.2 | 20.1 ± 1.0 | 40 ± 2 | 369 ± 15 | 184 ± 3 | 0 % ± 0 | 5.5 ± 0.3 | 8.1 ± 0.3 | 0 |
| t524-r5-t5-final-skeleton-mele-base | 30 | 7 % ± 5 | 93 % ± 5 | 0.2 ± 0.2 | 10.7 ± 0.9 | 44 ± 2 | 215 ± 18 | 189 ± 2 | 0 % ± 0 | 7.1 ± 0.2 | 9.6 ± 0.3 | 0 |
| t524-r5-t5-final-zombie-escudo-base | 30 | 20 % ± 7 | 80 % ± 7 | 1.2 ± 0.5 | 12.7 ± 1.5 | 66 ± 3 | 630 ± 20 | 182 ± 6 | 0 % ± 0 | 7.2 ± 0.5 | 10.6 ± 0.6 | 0 |
| t524-r5-t11-skeleton-cab-base | 30 | 100 % ± 0 | 0 % ± 0 | 4.9 ± 0.3 | 0.0 ± 0.0 | 41 ± 2 | 561 ± 8 | 118 ± 5 | 93 % ± 1 | 13.2 ± 0.4 | 13.1 ± 0.7 | 0 |
| t524-r5o-t5-final-zombie-mele-base | 30 | 53 % ± 9 | 47 % ± 9 | 3.0 ± 0.5 | 4.7 ± 1.1 | 35 ± 2 | 591 ± 11 | 152 ± 7 | 0 % ± 0 | 5.2 ± 0.3 | 6.5 ± 0.4 | 0 |
| t524-r5o-t5-final-skeleton-mele-base | 30 | 90 % ± 6 | 10 % ± 6 | 5.4 ± 0.5 | 0.3 ± 0.2 | 45 ± 4 | 481 ± 5 | 140 ± 6 | 0 % ± 0 | 9.7 ± 0.7 | 11.6 ± 0.7 | 0 |
| t524-r5o-t5-final-zombie-escudo-base | 30 | 97 % ± 3 | 3 % ± 3 | 6.5 ± 0.3 | 0.2 ± 0.2 | 34 ± 1 | 738 ± 4 | 89 ± 5 | 0 % ± 0 | 4.9 ± 0.2 | 6.8 ± 0.3 | 0 |
| t524-r5o-t11-skeleton-cab-base | 30 | 100 % ± 0 | 0 % ± 0 | 7.5 ± 0.1 | 0.0 ± 0.0 | 27 ± 1 | 695 ± 5 | 90 ± 3 | 95 % ± 0 | 9.7 ± 0.5 | 9.6 ± 0.5 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t524-r1-t5-final-zombie-mele-base semilla 70500: sprint → blue (6/0 vivos), normal → blue (5/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 236 de 236 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t524-r1-t5-final-zombie-mele-base: enemy:mob=92 other(minecraft:zombie_villager):mob=1
- t524-r1-t5-final-skeleton-mele-base: enemy:arrow=38
- t524-r1-t5-final-zombie-escudo-base: enemy:mob=32
- t524-r1-t11-skeleton-cab-base: enemy:arrow=9
- t524-r5-t5-final-zombie-mele-base: enemy:mob=112
- t524-r5-t5-final-skeleton-mele-base: enemy:arrow=233
- t524-r5-t5-final-zombie-escudo-base: enemy:mob=105
- t524-r5-t11-skeleton-cab-base: enemy:arrow=92
- t524-r5o-t5-final-zombie-mele-base: enemy:mob=66
- t524-r5o-t5-final-skeleton-mele-base: enemy:arrow=79
- t524-r5o-t5-final-zombie-escudo-base: enemy:mob=23
- t524-r5o-t11-skeleton-cab-base: enemy:arrow=14

## Motivos de decisión (cambios registrados): COUNTERATTACK 257, COVER_AVAILABLE 2, ENGAGE 6645, FOCUS_FIRE 30, FORMATION_HOLD 238, LOW_HEALTH_RETREAT 2415, MORALE_SHAKEN 323, MORALE_WAVERING 60, NONE 214, OUTNUMBERED 2194, OUT_OF_RANGE 43, PAIR_BOUND 336, REFUSE_ATTACK 19, ROUTED_FLEE 8, SEEK_ENEMY 1683, SHOOT_AND_MOVE 212, TARGET_PRIORITY 3493, THREAT_MEMORY 491, TOO_CLOSE 198, UNIT_BROKEN 3

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
