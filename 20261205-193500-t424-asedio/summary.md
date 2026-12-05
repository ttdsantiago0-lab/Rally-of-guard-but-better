# Simulación Rally - lote 20261205-193500-t424-asedio

Preset `t424-asedio` · velocidad `sprint` · 361 corridas · 12 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t424-e4a4 | 30 | 77 % ± 5 | 23 % ± 5 | 5.1 ± 0.2 | 3.5 ± 0.8 | 136 ± 9 | 413 ± 14 | 137 ± 6 | 10 % ± 1 | 38.2 ± 1.1 | 19.7 ± 1.2 | 0 |
| t424-e4a4-los | 30 | 67 % ± 9 | 33 % ± 9 | 2.6 ± 0.4 | 2.2 ± 0.7 | 76 ± 4 | 481 ± 14 | 232 ± 9 | 58 % ± 1 | 19.2 ± 0.9 | 13.8 ± 0.7 | 0 |
| t424-e4a4-stale | 30 | 100 % ± 0 | 0 % ± 0 | 4.1 ± 0.3 | 0.0 ± 0.0 | 99 ± 5 | 483 ± 7 | 192 ± 9 | 19 % ± 1 | 28.6 ± 0.6 | 22.8 ± 0.5 | 0 |
| t424-s4a4 | 30 | 73 % ± 5 | 27 % ± 5 | 5.0 ± 0.2 | 4.1 ± 0.9 | 140 ± 8 | 399 ± 15 | 128 ± 4 | 10 % ± 1 | 39.7 ± 1.4 | 18.9 ± 1.1 | 0 |
| t424-s4a4-los | 30 | 57 % ± 9 | 43 % ± 9 | 2.1 ± 0.4 | 3.5 ± 0.8 | 80 ± 6 | 459 ± 20 | 243 ± 10 | 57 % ± 1 | 18.8 ± 0.8 | 13.0 ± 0.8 | 0 |
| t424-s4a4-stale | 30 | 92 % ± 5 | 8 % ± 5 | 3.9 ± 0.4 | 0.4 ± 0.2 | 107 ± 5 | 490 ± 9 | 186 ± 8 | 18 % ± 1 | 30.2 ± 0.7 | 22.6 ± 0.8 | 0 |
| t424-juego | 30 | 93 % ± 3 | 7 % ± 3 | 6.9 ± 0.2 | 0.3 ± 0.1 | 81 ± 7 | 327 ± 6 | 88 ± 5 | 13 % ± 1 | 33.2 ± 1.0 | 24.5 ± 0.5 | 0 |
| t424-juego-los | 30 | 100 % ± 0 | 0 % ± 0 | 5.9 ± 0.3 | 0.0 ± 0.0 | 50 ± 1 | 359 ± 5 | 126 ± 7 | 54 % ± 1 | 18.6 ± 0.5 | 15.1 ± 0.4 | 0 |
| t424-juego-stale | 30 | 100 % ± 0 | 0 % ± 0 | 6.8 ± 0.2 | 0.0 ± 0.0 | 65 ± 3 | 337 ± 5 | 83 ± 6 | 17 % ± 1 | 28.7 ± 0.6 | 23.3 ± 0.3 | 0 |
| t424-pax48 | 30 | 97 % ± 3 | 3 % ± 3 | 5.3 ± 0.4 | 0.5 ± 0.5 | 46 ± 1 | 1211 ± 16 | 111 ± 11 | 70 % ± 1 | 44.7 ± 0.6 | 18.5 ± 1.6 | 0 |
| t424-pax48-los | 30 | 100 % ± 0 | 0 % ± 0 | 5.1 ± 0.3 | 0.0 ± 0.0 | 47 ± 1 | 1230 ± 9 | 107 ± 8 | 68 % ± 1 | 46.0 ± 0.8 | 23.0 ± 1.9 | 0 |
| t424-pax48-stale | 30 | 93 % ± 5 | 7 % ± 5 | 4.5 ± 0.4 | 0.6 ± 0.5 | 46 ± 1 | 1223 ± 14 | 127 ± 11 | 69 % ± 1 | 45.0 ± 0.7 | 21.0 ± 1.6 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t424-e4a4 semilla 45600: sprint → draw (4/4 vivos), normal → draw (4/7 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 333 de 333 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t424-e4a4: enemy:scguns.bullet.annihilated=10 enemy:scguns.bullet.decimated=24 enemy:scguns.bullet.eliminated=12 enemy:scguns.bullet.executed=19 enemy:scguns.bullet.killed=22
- t424-e4a4-los: enemy:scguns.bullet.annihilated=34 enemy:scguns.bullet.decimated=25 enemy:scguns.bullet.eliminated=43 enemy:scguns.bullet.executed=27 enemy:scguns.bullet.killed=32
- t424-e4a4-stale: enemy:scguns.bullet.annihilated=21 enemy:scguns.bullet.decimated=26 enemy:scguns.bullet.eliminated=23 enemy:scguns.bullet.executed=17 enemy:scguns.bullet.killed=31
- t424-s4a4: enemy:scguns.bullet.annihilated=21 enemy:scguns.bullet.decimated=20 enemy:scguns.bullet.eliminated=20 enemy:scguns.bullet.executed=15 enemy:scguns.bullet.killed=15
- t424-s4a4-los: enemy:scguns.bullet.annihilated=38 enemy:scguns.bullet.decimated=43 enemy:scguns.bullet.eliminated=26 enemy:scguns.bullet.executed=39 enemy:scguns.bullet.killed=30
- t424-s4a4-stale: enemy:scguns.bullet.annihilated=14 enemy:scguns.bullet.decimated=27 enemy:scguns.bullet.eliminated=26 enemy:scguns.bullet.executed=27 enemy:scguns.bullet.killed=28
- t424-juego: enemy:scguns.bullet.annihilated=8 enemy:scguns.bullet.decimated=3 enemy:scguns.bullet.eliminated=8 enemy:scguns.bullet.executed=5 enemy:scguns.bullet.killed=8
- t424-juego-los: enemy:scguns.bullet.annihilated=14 enemy:scguns.bullet.decimated=15 enemy:scguns.bullet.eliminated=18 enemy:scguns.bullet.executed=7 enemy:scguns.bullet.killed=9
- t424-juego-stale: enemy:scguns.bullet.annihilated=6 enemy:scguns.bullet.decimated=5 enemy:scguns.bullet.eliminated=12 enemy:scguns.bullet.executed=4 enemy:scguns.bullet.killed=9
- t424-pax48: enemy:scguns.bullet.annihilated=16 enemy:scguns.bullet.decimated=20 enemy:scguns.bullet.eliminated=12 enemy:scguns.bullet.executed=16 enemy:scguns.bullet.killed=18
- t424-pax48-los: enemy:scguns.bullet.annihilated=20 enemy:scguns.bullet.decimated=14 enemy:scguns.bullet.eliminated=22 enemy:scguns.bullet.executed=17 enemy:scguns.bullet.killed=14
- t424-pax48-stale: enemy:scguns.bullet.annihilated=21 enemy:scguns.bullet.decimated=24 enemy:scguns.bullet.eliminated=16 enemy:scguns.bullet.executed=23 enemy:scguns.bullet.killed=20

## Motivos de decisión (cambios registrados): ENGAGE 10263, FORMATION_HOLD 1, LOW_HEALTH_RETREAT 1284, NONE 636, OUT_OF_RANGE 7108, SEEK_ENEMY 997, STUCK 491, TOO_CLOSE 890, UNIT_BROKEN 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t424-s4a4: 16/30 corridas llegaron al tope de tiempo
