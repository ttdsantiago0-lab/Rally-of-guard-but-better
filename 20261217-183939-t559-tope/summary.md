# Simulación Rally - lote 20261217-183939-t559-tope

Preset `t559-tope` · velocidad `sprint` · 361 corridas · 12 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t559-e4a4-pared | 30 | 68 % ± 4 | 32 % ± 4 | 4.6 ± 0.2 | 5.2 ± 0.8 | 150 ± 8 | 392 ± 17 | 138 ± 5 | 7 % ± 1 | 39.7 ± 1.2 | 18.7 ± 1.3 | 0 |
| t559-e4a4-g10 | 30 | 70 % ± 5 | 30 % ± 5 | 5.0 ± 0.2 | 3.3 ± 0.6 | 147 ± 8 | 432 ± 11 | 144 ± 4 | 6 % ± 1 | 37.6 ± 1.0 | 19.6 ± 1.1 | 0 |
| t559-e4a4-g2 | 30 | 78 % ± 5 | 22 % ± 5 | 5.2 ± 0.2 | 2.3 ± 0.6 | 130 ± 8 | 445 ± 11 | 135 ± 6 | 7 % ± 0 | 36.2 ± 1.1 | 22.5 ± 0.9 | 0 |
| t559-e4a4-g1 | 30 | 72 % ± 5 | 28 % ± 5 | 4.9 ± 0.2 | 3.9 ± 0.8 | 149 ± 8 | 407 ± 14 | 133 ± 4 | 6 % ± 0 | 37.6 ± 1.1 | 18.8 ± 1.2 | 0 |
| t559-s4a4-pared | 30 | 73 % ± 5 | 27 % ± 5 | 5.3 ± 0.3 | 3.4 ± 0.8 | 140 ± 8 | 409 ± 16 | 135 ± 7 | 8 % ± 1 | 36.9 ± 1.1 | 20.4 ± 1.1 | 0 |
| t559-s4a4-g10 | 30 | 75 % ± 5 | 25 % ± 5 | 5.1 ± 0.3 | 2.9 ± 0.7 | 141 ± 8 | 418 ± 15 | 138 ± 5 | 7 % ± 1 | 37.1 ± 1.2 | 20.1 ± 1.2 | 0 |
| t559-s4a4-g2 | 30 | 75 % ± 5 | 25 % ± 5 | 5.3 ± 0.2 | 2.4 ± 0.7 | 137 ± 9 | 419 ± 15 | 139 ± 5 | 6 % ± 1 | 36.1 ± 1.0 | 21.0 ± 1.2 | 0 |
| t559-s4a4-g1 | 30 | 75 % ± 5 | 25 % ± 5 | 4.8 ± 0.2 | 2.6 ± 0.6 | 134 ± 9 | 419 ± 13 | 148 ± 6 | 6 % ± 1 | 36.7 ± 1.0 | 20.1 ± 1.1 | 0 |
| t559-juego-pared | 30 | 93 % ± 3 | 7 % ± 3 | 6.7 ± 0.2 | 0.6 ± 0.3 | 78 ± 8 | 304 ± 9 | 88 ± 5 | 11 % ± 1 | 31.9 ± 0.7 | 23.4 ± 0.7 | 0 |
| t559-juego-g10 | 30 | 90 % ± 4 | 10 % ± 4 | 6.8 ± 0.2 | 0.9 ± 0.4 | 83 ± 9 | 306 ± 9 | 86 ± 5 | 9 % ± 1 | 32.3 ± 0.8 | 23.1 ± 0.7 | 0 |
| t559-juego-g2 | 30 | 97 % ± 2 | 3 % ± 2 | 6.8 ± 0.2 | 0.1 ± 0.1 | 75 ± 6 | 324 ± 6 | 84 ± 5 | 9 % ± 1 | 31.7 ± 0.6 | 24.0 ± 0.6 | 0 |
| t559-juego-g1 | 30 | 92 % ± 3 | 8 % ± 3 | 6.6 ± 0.2 | 0.6 ± 0.3 | 86 ± 8 | 305 ± 7 | 94 ± 7 | 8 % ± 1 | 31.7 ± 0.6 | 23.8 ± 0.6 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t559-e4a4-pared semilla 78900: sprint → blue (7/0 vivos), normal → blue (7/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 360 de 360 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t559-e4a4-pared: enemy:scguns.bullet.annihilated=20 enemy:scguns.bullet.decimated=20 enemy:scguns.bullet.eliminated=23 enemy:scguns.bullet.executed=17 enemy:scguns.bullet.killed=23
- t559-e4a4-g10: enemy:scguns.bullet.annihilated=16 enemy:scguns.bullet.decimated=22 enemy:scguns.bullet.eliminated=17 enemy:scguns.bullet.executed=18 enemy:scguns.bullet.killed=17
- t559-e4a4-g2: enemy:scguns.bullet.annihilated=13 enemy:scguns.bullet.decimated=21 enemy:scguns.bullet.eliminated=25 enemy:scguns.bullet.executed=13 enemy:scguns.bullet.killed=11
- t559-e4a4-g1: enemy:scguns.bullet.annihilated=23 enemy:scguns.bullet.decimated=9 enemy:scguns.bullet.eliminated=17 enemy:scguns.bullet.executed=21 enemy:scguns.bullet.killed=23
- t559-s4a4-pared: enemy:scguns.bullet.annihilated=10 enemy:scguns.bullet.decimated=20 enemy:scguns.bullet.eliminated=19 enemy:scguns.bullet.executed=18 enemy:scguns.bullet.killed=15
- t559-s4a4-g10: enemy:scguns.bullet.annihilated=21 enemy:scguns.bullet.decimated=17 enemy:scguns.bullet.eliminated=13 enemy:scguns.bullet.executed=17 enemy:scguns.bullet.killed=19
- t559-s4a4-g2: enemy:scguns.bullet.annihilated=16 enemy:scguns.bullet.decimated=20 enemy:scguns.bullet.eliminated=10 enemy:scguns.bullet.executed=17 enemy:scguns.bullet.killed=17
- t559-s4a4-g1: enemy:scguns.bullet.annihilated=15 enemy:scguns.bullet.decimated=22 enemy:scguns.bullet.eliminated=15 enemy:scguns.bullet.executed=19 enemy:scguns.bullet.killed=24
- t559-juego-pared: enemy:scguns.bullet.annihilated=8 enemy:scguns.bullet.decimated=8 enemy:scguns.bullet.eliminated=8 enemy:scguns.bullet.executed=9 enemy:scguns.bullet.killed=5
- t559-juego-g10: enemy:scguns.bullet.annihilated=5 enemy:scguns.bullet.decimated=11 enemy:scguns.bullet.eliminated=3 enemy:scguns.bullet.executed=10 enemy:scguns.bullet.killed=7
- t559-juego-g2: enemy:scguns.bullet.annihilated=9 enemy:scguns.bullet.decimated=11 enemy:scguns.bullet.eliminated=8 enemy:scguns.bullet.executed=4 enemy:scguns.bullet.killed=3
- t559-juego-g1: enemy:scguns.bullet.annihilated=8 enemy:scguns.bullet.decimated=7 enemy:scguns.bullet.eliminated=12 enemy:scguns.bullet.executed=6 enemy:scguns.bullet.killed=10

## Motivos de decisión (cambios registrados): ENGAGE 8028, FORMATION_HOLD 1, LOW_HEALTH_RETREAT 1211, NONE 766, OUT_OF_RANGE 5600, SEEK_ENEMY 989, STUCK 823

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t559-e4a4-pared: 19/30 corridas llegaron al tope de tiempo
- t559-e4a4-g10: 18/30 corridas llegaron al tope de tiempo
- t559-e4a4-g1: 17/30 corridas llegaron al tope de tiempo
- t559-s4a4-pared: 16/30 corridas llegaron al tope de tiempo
