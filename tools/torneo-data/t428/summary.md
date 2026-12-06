# Simulación Rally - lote 20261206-043102-t428-asedio2

Preset `t428-asedio2` · velocidad `sprint` · 271 corridas · 9 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t428-e4a4 | 30 | 73 % ± 5 | 27 % ± 5 | 5.0 ± 0.2 | 3.7 ± 0.8 | 146 ± 7 | 407 ± 14 | 140 ± 5 | 8 % ± 1 | 37.5 ± 1.1 | 20.0 ± 1.2 | 0 |
| t428-e4a4-stale | 30 | 87 % ± 6 | 13 % ± 6 | 3.8 ± 0.4 | 0.7 ± 0.3 | 98 ± 5 | 484 ± 9 | 190 ± 9 | 19 % ± 1 | 28.7 ± 0.7 | 20.1 ± 0.8 | 0 |
| t428-e4a4-stale400 | 30 | 83 % ± 5 | 17 % ± 5 | 4.2 ± 0.4 | 1.0 ± 0.3 | 117 ± 8 | 472 ± 7 | 164 ± 10 | 15 % ± 1 | 32.5 ± 1.0 | 22.4 ± 0.8 | 0 |
| t428-s4a4 | 30 | 70 % ± 5 | 30 % ± 5 | 4.9 ± 0.2 | 3.9 ± 0.8 | 148 ± 8 | 414 ± 14 | 137 ± 3 | 9 % ± 1 | 39.2 ± 1.1 | 19.1 ± 1.3 | 0 |
| t428-s4a4-stale | 30 | 83 % ± 7 | 17 % ± 7 | 3.7 ± 0.5 | 0.9 ± 0.4 | 104 ± 5 | 478 ± 9 | 195 ± 11 | 19 % ± 1 | 28.6 ± 0.9 | 19.8 ± 0.9 | 0 |
| t428-s4a4-stale400 | 30 | 88 % ± 4 | 12 % ± 4 | 4.0 ± 0.4 | 0.7 ± 0.2 | 126 ± 8 | 460 ± 11 | 179 ± 7 | 15 % ± 1 | 32.2 ± 1.0 | 23.0 ± 0.8 | 0 |
| t428-juego | 30 | 98 % ± 2 | 2 % ± 2 | 6.8 ± 0.2 | 0.1 ± 0.1 | 70 ± 4 | 326 ± 6 | 91 ± 5 | 13 % ± 1 | 31.4 ± 0.4 | 24.1 ± 0.2 | 0 |
| t428-juego-stale | 30 | 97 % ± 3 | 3 % ± 3 | 6.5 ± 0.3 | 0.1 ± 0.1 | 66 ± 2 | 329 ± 5 | 98 ± 7 | 17 % ± 1 | 26.3 ± 0.5 | 21.2 ± 0.4 | 0 |
| t428-juego-stale400 | 30 | 100 % ± 0 | 0 % ± 0 | 7.0 ± 0.3 | 0.0 ± 0.0 | 67 ± 3 | 331 ± 5 | 87 ± 6 | 16 % ± 0 | 29.1 ± 0.4 | 23.6 ± 0.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t428-e4a4 semilla 46200: sprint → draw (5/6 vivos), normal → draw (4/11 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 259 de 259 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t428-e4a4: enemy:scguns.bullet.annihilated=14 enemy:scguns.bullet.decimated=21 enemy:scguns.bullet.eliminated=24 enemy:scguns.bullet.executed=11 enemy:scguns.bullet.killed=19
- t428-e4a4-stale: enemy:scguns.bullet.annihilated=28 enemy:scguns.bullet.decimated=32 enemy:scguns.bullet.eliminated=24 enemy:scguns.bullet.executed=22 enemy:scguns.bullet.killed=21
- t428-e4a4-stale400: enemy:scguns.bullet.annihilated=17 enemy:scguns.bullet.decimated=19 enemy:scguns.bullet.eliminated=19 enemy:scguns.bullet.executed=38 enemy:scguns.bullet.killed=22
- t428-s4a4: enemy:scguns.bullet.annihilated=17 enemy:scguns.bullet.decimated=18 enemy:scguns.bullet.eliminated=19 enemy:scguns.bullet.executed=19 enemy:scguns.bullet.killed=20
- t428-s4a4-stale: enemy:scguns.bullet.annihilated=18 enemy:scguns.bullet.decimated=34 enemy:scguns.bullet.eliminated=21 enemy:scguns.bullet.executed=26 enemy:scguns.bullet.killed=31
- t428-s4a4-stale400: enemy:scguns.bullet.annihilated=27 enemy:scguns.bullet.decimated=25 enemy:scguns.bullet.eliminated=22 enemy:scguns.bullet.executed=24 enemy:scguns.bullet.killed=21
- t428-juego: enemy:scguns.bullet.annihilated=5 enemy:scguns.bullet.decimated=8 enemy:scguns.bullet.eliminated=6 enemy:scguns.bullet.executed=8 enemy:scguns.bullet.killed=8
- t428-juego-stale: enemy:scguns.bullet.annihilated=9 enemy:scguns.bullet.decimated=12 enemy:scguns.bullet.eliminated=9 enemy:scguns.bullet.executed=9 enemy:scguns.bullet.killed=5
- t428-juego-stale400: enemy:scguns.bullet.annihilated=7 enemy:scguns.bullet.decimated=4 enemy:scguns.bullet.eliminated=10 enemy:scguns.bullet.executed=6 enemy:scguns.bullet.killed=3

## Motivos de decisión (cambios registrados): ENGAGE 8049, LOW_HEALTH_RETREAT 1004, NONE 487, OUT_OF_RANGE 5314, SEEK_ENEMY 809, STUCK 541, TOO_CLOSE 692

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t428-e4a4: 16/30 corridas llegaron al tope de tiempo
- t428-s4a4: 18/30 corridas llegaron al tope de tiempo
