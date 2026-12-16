# Simulación Rally - lote 20261216-084526-t527-vet-aldea

Preset `t527-vet-aldea` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t527-aldea-r5 | 30 | 83 % ± 4 | 17 % ± 4 | 6.2 ± 0.3 | 1.4 ± 0.4 | 118 ± 9 | 280 ± 11 | 113 ± 7 | 11 % ± 1 | 36.0 ± 1.1 | 22.5 ± 1.2 | 0 |
| t527-aldea-r5o | 30 | 92 % ± 3 | 8 % ± 3 | 6.7 ± 0.2 | 0.7 ± 0.3 | 99 ± 7 | 312 ± 10 | 100 ± 6 | 14 % ± 1 | 33.5 ± 0.8 | 23.7 ± 0.6 | 0 |
| t527-aldea-r5h | 30 | 93 % ± 3 | 7 % ± 3 | 6.7 ± 0.2 | 0.6 ± 0.3 | 95 ± 8 | 326 ± 8 | 98 ± 6 | 15 % ± 1 | 32.8 ± 0.8 | 23.7 ± 0.8 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t527-aldea-r5 semilla 72700: sprint → blue (8/0 vivos), normal → blue (7/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t527-aldea-r5: enemy:scguns.bullet.annihilated=9 enemy:scguns.bullet.decimated=14 enemy:scguns.bullet.eliminated=8 enemy:scguns.bullet.executed=11 enemy:scguns.bullet.killed=13
- t527-aldea-r5o: enemy:scguns.bullet.annihilated=6 enemy:scguns.bullet.decimated=7 enemy:scguns.bullet.eliminated=8 enemy:scguns.bullet.executed=11 enemy:scguns.bullet.killed=8
- t527-aldea-r5h: enemy:scguns.bullet.annihilated=7 enemy:scguns.bullet.decimated=8 enemy:scguns.bullet.eliminated=6 enemy:scguns.bullet.executed=12 enemy:scguns.bullet.killed=6

## Motivos de decisión (cambios registrados): COUNTERATTACK 18, ENGAGE 2753, FOCUS_FIRE 56, LOW_HEALTH_RETREAT 430, NONE 234, OUTNUMBERED 406, OUT_OF_RANGE 3351, PAIR_BOUND 8, SEEK_ENEMY 465, SHOOT_AND_MOVE 45, STUCK 129, TARGET_PRIORITY 4656, THREAT_MEMORY 106

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
