# Simulación Rally - lote 20261219-045017-t572-o2juego

Preset `t572-o2juego` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t572-e4a4-juego | 30 | 90 % ± 6 | 10 % ± 6 | 3.8 ± 0.4 | 0.5 ± 0.3 | 101 ± 4 | 473 ± 9 | 186 ± 11 | 18 % ± 1 | 28.9 ± 0.6 | 20.7 ± 0.7 | 0 |
| t572-e4a4-off | 30 | 70 % ± 5 | 30 % ± 5 | 4.7 ± 0.2 | 4.2 ± 0.8 | 146 ± 8 | 402 ± 13 | 141 ± 5 | 8 % ± 1 | 38.6 ± 1.1 | 19.5 ± 1.1 | 0 |
| t572-s4a4-juego | 30 | 83 % ± 6 | 17 % ± 6 | 3.9 ± 0.5 | 0.6 ± 0.3 | 108 ± 7 | 475 ± 8 | 184 ± 10 | 18 % ± 1 | 29.3 ± 0.7 | 20.0 ± 0.9 | 0 |
| t572-s4a4-off | 30 | 75 % ± 5 | 25 % ± 5 | 5.2 ± 0.2 | 3.1 ± 0.7 | 135 ± 9 | 414 ± 13 | 133 ± 4 | 9 % ± 1 | 36.7 ± 1.0 | 20.6 ± 1.1 | 0 |
| t572-juego-juego | 30 | 100 % ± 0 | 0 % ± 0 | 7.0 ± 0.2 | 0.0 ± 0.0 | 62 ± 2 | 338 ± 5 | 94 ± 5 | 18 % ± 1 | 26.5 ± 0.3 | 22.0 ± 0.3 | 0 |
| t572-juego-off | 30 | 97 % ± 2 | 3 % ± 2 | 7.0 ± 0.2 | 0.2 ± 0.1 | 79 ± 6 | 332 ± 5 | 90 ± 5 | 13 % ± 1 | 31.6 ± 0.6 | 24.4 ± 0.6 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t572-e4a4-juego semilla 83000: sprint → blue (5/0 vivos), normal → blue (5/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 173 de 173 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t572-e4a4-juego: enemy:scguns.bullet.annihilated=24 enemy:scguns.bullet.decimated=36 enemy:scguns.bullet.eliminated=21 enemy:scguns.bullet.executed=18 enemy:scguns.bullet.killed=28
- t572-e4a4-off: enemy:scguns.bullet.annihilated=23 enemy:scguns.bullet.decimated=20 enemy:scguns.bullet.eliminated=21 enemy:scguns.bullet.executed=20 enemy:scguns.bullet.killed=15
- t572-s4a4-juego: enemy:scguns.bullet.annihilated=24 enemy:scguns.bullet.decimated=19 enemy:scguns.bullet.eliminated=28 enemy:scguns.bullet.executed=28 enemy:scguns.bullet.killed=25
- t572-s4a4-off: enemy:scguns.bullet.annihilated=14 enemy:scguns.bullet.decimated=24 enemy:scguns.bullet.eliminated=23 enemy:scguns.bullet.executed=9 enemy:scguns.bullet.killed=14
- t572-juego-juego: enemy:scguns.bullet.annihilated=8 enemy:scguns.bullet.decimated=6 enemy:scguns.bullet.eliminated=5 enemy:scguns.bullet.executed=8 enemy:scguns.bullet.killed=4
- t572-juego-off: enemy:scguns.bullet.annihilated=5 enemy:scguns.bullet.decimated=4 enemy:scguns.bullet.eliminated=9 enemy:scguns.bullet.executed=7 enemy:scguns.bullet.killed=4

## Motivos de decisión (cambios registrados): ENGAGE 5195, FORMATION_HOLD 2, LOW_HEALTH_RETREAT 670, NONE 334, OUT_OF_RANGE 3357, SEEK_ENEMY 547, STUCK 362, TOO_CLOSE 437

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t572-e4a4-off: 18/30 corridas llegaron al tope de tiempo
