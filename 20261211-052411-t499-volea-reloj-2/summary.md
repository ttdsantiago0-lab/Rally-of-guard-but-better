# Simulación Rally - lote 20261211-052411-t499-volea-reloj-2

Preset `t499-volea-reloj-2` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t499-e4a4 | 30 | 68 % ± 4 | 32 % ± 4 | 5.2 ± 0.3 | 4.1 ± 0.8 | 150 ± 8 | 382 ± 16 | 130 ± 4 | 10 % ± 1 | 37.4 ± 1.1 | 19.3 ± 1.5 | 0 |
| t499-e4a4-reloj | 30 | 65 % ± 4 | 35 % ± 4 | 4.7 ± 0.2 | 5.1 ± 0.8 | 155 ± 7 | 392 ± 15 | 143 ± 5 | 7 % ± 1 | 39.1 ± 1.0 | 18.7 ± 1.2 | 0 |
| t499-s4a4 | 30 | 77 % ± 5 | 23 % ± 5 | 5.4 ± 0.3 | 3.0 ± 0.7 | 131 ± 9 | 439 ± 11 | 136 ± 5 | 13 % ± 1 | 36.4 ± 1.2 | 21.9 ± 1.1 | 0 |
| t499-s4a4-reloj | 30 | 75 % ± 5 | 25 % ± 5 | 5.4 ± 0.3 | 3.5 ± 0.8 | 137 ± 8 | 426 ± 17 | 131 ± 5 | 7 % ± 1 | 36.7 ± 1.1 | 21.1 ± 1.0 | 0 |
| t499-juego | 30 | 95 % ± 3 | 5 % ± 3 | 7.2 ± 0.2 | 0.3 ± 0.2 | 74 ± 7 | 314 ± 6 | 77 ± 5 | 16 % ± 1 | 31.0 ± 0.4 | 24.6 ± 0.3 | 0 |
| t499-juego-reloj | 30 | 93 % ± 3 | 7 % ± 3 | 6.7 ± 0.2 | 0.7 ± 0.4 | 87 ± 8 | 315 ± 9 | 92 ± 6 | 8 % ± 1 | 32.5 ± 0.8 | 23.7 ± 0.8 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t499-e4a4 semilla 62100: sprint → draw (3/6 vivos), normal → blue (6/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t499-e4a4: enemy:scguns.bullet.annihilated=19 enemy:scguns.bullet.decimated=20 enemy:scguns.bullet.eliminated=16 enemy:scguns.bullet.executed=18 enemy:scguns.bullet.killed=11
- t499-e4a4-reloj: enemy:scguns.bullet.annihilated=15 enemy:scguns.bullet.decimated=14 enemy:scguns.bullet.eliminated=26 enemy:scguns.bullet.executed=23 enemy:scguns.bullet.killed=20
- t499-s4a4: enemy:scguns.bullet.annihilated=21 enemy:scguns.bullet.decimated=15 enemy:scguns.bullet.eliminated=15 enemy:scguns.bullet.executed=14 enemy:scguns.bullet.killed=13
- t499-s4a4-reloj: enemy:scguns.bullet.annihilated=17 enemy:scguns.bullet.decimated=12 enemy:scguns.bullet.eliminated=22 enemy:scguns.bullet.executed=17 enemy:scguns.bullet.killed=10
- t499-juego: enemy:scguns.bullet.annihilated=5 enemy:scguns.bullet.decimated=2 enemy:scguns.bullet.eliminated=7 enemy:scguns.bullet.executed=4 enemy:scguns.bullet.killed=7
- t499-juego-reloj: enemy:scguns.bullet.annihilated=8 enemy:scguns.bullet.decimated=6 enemy:scguns.bullet.eliminated=9 enemy:scguns.bullet.executed=9 enemy:scguns.bullet.killed=8

## Motivos de decisión (cambios registrados): ENGAGE 4005, LOW_HEALTH_RETREAT 616, NONE 376, OUT_OF_RANGE 2771, SEEK_ENEMY 532, STUCK 419

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t499-e4a4: 19/30 corridas llegaron al tope de tiempo
- t499-e4a4-reloj: 21/30 corridas llegaron al tope de tiempo
- t499-e4a4: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
