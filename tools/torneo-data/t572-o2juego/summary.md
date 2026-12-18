# Simulación Rally - lote 20261218-184216-t572-o2juego

Preset `t572-o2juego` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t572-e4a4-juego | 30 | 97 % ± 3 | 3 % ± 3 | 4.8 ± 0.4 | 0.1 ± 0.1 | 90 ± 5 | 472 ± 9 | 171 ± 9 | 20 % ± 1 | 27.2 ± 0.6 | 21.8 ± 0.6 | 0 |
| t572-e4a4-off | 30 | 80 % ± 5 | 20 % ± 5 | 5.0 ± 0.2 | 3.1 ± 0.8 | 130 ± 8 | 420 ± 17 | 135 ± 4 | 12 % ± 1 | 37.1 ± 1.1 | 20.0 ± 1.3 | 0 |
| t572-s4a4-juego | 30 | 83 % ± 7 | 17 % ± 7 | 3.7 ± 0.4 | 0.9 ± 0.4 | 94 ± 5 | 466 ± 11 | 195 ± 9 | 20 % ± 1 | 29.5 ± 0.7 | 20.8 ± 0.7 | 0 |
| t572-s4a4-off | 30 | 75 % ± 5 | 25 % ± 5 | 4.8 ± 0.2 | 3.0 ± 0.7 | 141 ± 8 | 425 ± 13 | 135 ± 5 | 12 % ± 1 | 38.2 ± 1.0 | 19.9 ± 1.2 | 0 |
| t572-juego-juego | 30 | 100 % ± 0 | 0 % ± 0 | 6.9 ± 0.2 | 0.0 ± 0.0 | 63 ± 3 | 328 ± 5 | 91 ± 5 | 18 % ± 1 | 26.1 ± 0.3 | 22.1 ± 0.2 | 0 |
| t572-juego-off | 30 | 93 % ± 3 | 7 % ± 3 | 6.9 ± 0.2 | 0.5 ± 0.3 | 79 ± 8 | 318 ± 9 | 87 ± 5 | 14 % ± 1 | 31.3 ± 0.4 | 24.4 ± 0.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t572-e4a4-juego semilla 81100: sprint → blue (5/0 vivos), normal → draw (1/4 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 174 de 174 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t572-e4a4-juego: enemy:scguns.bullet.annihilated=19 enemy:scguns.bullet.decimated=15 enemy:scguns.bullet.eliminated=28 enemy:scguns.bullet.executed=18 enemy:scguns.bullet.killed=17
- t572-e4a4-off: enemy:scguns.bullet.annihilated=13 enemy:scguns.bullet.decimated=24 enemy:scguns.bullet.eliminated=20 enemy:scguns.bullet.executed=18 enemy:scguns.bullet.killed=14
- t572-s4a4-juego: enemy:scguns.bullet.annihilated=33 enemy:scguns.bullet.decimated=26 enemy:scguns.bullet.eliminated=20 enemy:scguns.bullet.executed=22 enemy:scguns.bullet.killed=29
- t572-s4a4-off: enemy:scguns.bullet.annihilated=18 enemy:scguns.bullet.decimated=19 enemy:scguns.bullet.eliminated=16 enemy:scguns.bullet.executed=23 enemy:scguns.bullet.killed=19
- t572-juego-juego: enemy:scguns.bullet.annihilated=6 enemy:scguns.bullet.decimated=8 enemy:scguns.bullet.eliminated=5 enemy:scguns.bullet.executed=3 enemy:scguns.bullet.killed=11
- t572-juego-off: enemy:scguns.bullet.annihilated=6 enemy:scguns.bullet.decimated=4 enemy:scguns.bullet.eliminated=7 enemy:scguns.bullet.executed=11 enemy:scguns.bullet.killed=4

## Motivos de decisión (cambios registrados): ENGAGE 4941, LOW_HEALTH_RETREAT 691, NONE 266, OUT_OF_RANGE 3219, SEEK_ENEMY 516, STUCK 311, TOO_CLOSE 383

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t572-e4a4-juego: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
