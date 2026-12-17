# Simulación Rally - lote 20261217-200427-t561-tope

Preset `t561-tope` · velocidad `sprint` · 361 corridas · 12 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t561-e4a4-g10 | 30 | 68 % ± 4 | 32 % ± 4 | 4.8 ± 0.3 | 3.5 ± 0.7 | 148 ± 8 | 407 ± 12 | 138 ± 6 | 6 % ± 0 | 39.0 ± 1.2 | 19.6 ± 1.0 | 0 |
| t561-e4a4-o4 | 30 | 68 % ± 4 | 32 % ± 4 | 4.7 ± 0.2 | 4.1 ± 0.7 | 148 ± 8 | 420 ± 17 | 137 ± 4 | 7 % ± 1 | 39.2 ± 1.1 | 18.5 ± 1.2 | 0 |
| t561-e4a4-o2 | 30 | 73 % ± 5 | 27 % ± 5 | 5.4 ± 0.3 | 3.5 ± 0.8 | 137 ± 9 | 408 ± 15 | 128 ± 5 | 11 % ± 1 | 37.1 ± 1.2 | 19.8 ± 1.4 | 0 |
| t561-e4a4-o1 | 30 | 72 % ± 5 | 28 % ± 5 | 5.1 ± 0.2 | 4.0 ± 0.8 | 139 ± 9 | 406 ± 15 | 135 ± 5 | 18 % ± 1 | 38.5 ± 1.2 | 19.8 ± 1.3 | 0 |
| t561-s4a4-g10 | 30 | 73 % ± 5 | 27 % ± 5 | 5.2 ± 0.2 | 3.2 ± 0.7 | 144 ± 8 | 427 ± 15 | 140 ± 5 | 7 % ± 1 | 37.0 ± 1.0 | 20.5 ± 1.1 | 0 |
| t561-s4a4-o4 | 30 | 85 % ± 4 | 15 % ± 4 | 5.4 ± 0.3 | 1.5 ± 0.5 | 126 ± 7 | 445 ± 13 | 135 ± 5 | 8 % ± 1 | 35.7 ± 1.0 | 22.0 ± 1.0 | 0 |
| t561-s4a4-o2 | 30 | 67 % ± 4 | 33 % ± 4 | 5.0 ± 0.2 | 4.7 ± 0.8 | 151 ± 8 | 392 ± 17 | 131 ± 4 | 10 % ± 1 | 38.1 ± 1.2 | 20.1 ± 1.2 | 0 |
| t561-s4a4-o1 | 30 | 72 % ± 5 | 28 % ± 5 | 5.1 ± 0.2 | 3.2 ± 0.7 | 146 ± 8 | 413 ± 14 | 137 ± 5 | 15 % ± 1 | 36.7 ± 1.1 | 20.9 ± 1.1 | 0 |
| t561-juego-g10 | 30 | 93 % ± 3 | 7 % ± 3 | 7.0 ± 0.2 | 0.6 ± 0.3 | 88 ± 8 | 317 ± 10 | 91 ± 5 | 8 % ± 1 | 31.2 ± 0.4 | 24.4 ± 0.3 | 0 |
| t561-juego-o4 | 30 | 95 % ± 3 | 5 % ± 3 | 7.1 ± 0.2 | 0.3 ± 0.2 | 79 ± 7 | 318 ± 7 | 83 ± 6 | 8 % ± 1 | 30.6 ± 0.5 | 24.3 ± 0.4 | 0 |
| t561-juego-o2 | 30 | 97 % ± 2 | 3 % ± 2 | 7.2 ± 0.2 | 0.4 ± 0.3 | 78 ± 5 | 315 ± 9 | 91 ± 5 | 11 % ± 1 | 31.0 ± 0.3 | 24.9 ± 0.2 | 0 |
| t561-juego-o1 | 30 | 95 % ± 3 | 5 % ± 3 | 7.0 ± 0.2 | 0.3 ± 0.2 | 81 ± 7 | 321 ± 8 | 90 ± 4 | 20 % ± 1 | 31.6 ± 0.6 | 23.8 ± 0.6 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t561-e4a4-g10 semilla 79300: sprint → draw (4/6 vivos), normal → draw (4/11 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 360 de 360 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t561-e4a4-g10: enemy:scguns.bullet.annihilated=17 enemy:scguns.bullet.decimated=20 enemy:scguns.bullet.eliminated=26 enemy:scguns.bullet.executed=15 enemy:scguns.bullet.killed=18
- t561-e4a4-o4: enemy:scguns.bullet.annihilated=22 enemy:scguns.bullet.decimated=23 enemy:scguns.bullet.eliminated=23 enemy:scguns.bullet.executed=20 enemy:scguns.bullet.killed=11
- t561-e4a4-o2: enemy:scguns.bullet.annihilated=20 enemy:scguns.bullet.decimated=14 enemy:scguns.bullet.eliminated=21 enemy:scguns.bullet.executed=15 enemy:scguns.bullet.killed=9
- t561-e4a4-o1: enemy:scguns.bullet.annihilated=18 enemy:scguns.bullet.decimated=23 enemy:scguns.bullet.eliminated=16 enemy:scguns.bullet.executed=12 enemy:scguns.bullet.killed=17
- t561-s4a4-g10: enemy:scguns.bullet.annihilated=20 enemy:scguns.bullet.decimated=14 enemy:scguns.bullet.eliminated=18 enemy:scguns.bullet.executed=11 enemy:scguns.bullet.killed=20
- t561-s4a4-o4: enemy:scguns.bullet.annihilated=12 enemy:scguns.bullet.decimated=16 enemy:scguns.bullet.eliminated=15 enemy:scguns.bullet.executed=21 enemy:scguns.bullet.killed=15
- t561-s4a4-o2: enemy:scguns.bullet.annihilated=17 enemy:scguns.bullet.decimated=24 enemy:scguns.bullet.eliminated=16 enemy:scguns.bullet.executed=21 enemy:scguns.bullet.killed=12
- t561-s4a4-o1: enemy:scguns.bullet.annihilated=17 enemy:scguns.bullet.decimated=16 enemy:scguns.bullet.eliminated=20 enemy:scguns.bullet.executed=11 enemy:scguns.bullet.killed=22
- t561-juego-g10: enemy:scguns.bullet.annihilated=4 enemy:scguns.bullet.decimated=10 enemy:scguns.bullet.eliminated=7 enemy:scguns.bullet.executed=3 enemy:scguns.bullet.killed=7
- t561-juego-o4: enemy:scguns.bullet.annihilated=6 enemy:scguns.bullet.decimated=5 enemy:scguns.bullet.eliminated=6 enemy:scguns.bullet.executed=3 enemy:scguns.bullet.killed=6
- t561-juego-o2: enemy:scguns.bullet.annihilated=7 enemy:scguns.bullet.decimated=3 enemy:scguns.bullet.eliminated=3 enemy:scguns.bullet.executed=5 enemy:scguns.bullet.killed=7
- t561-juego-o1: enemy:scguns.bullet.annihilated=4 enemy:scguns.bullet.decimated=5 enemy:scguns.bullet.eliminated=6 enemy:scguns.bullet.executed=8 enemy:scguns.bullet.killed=8

## Motivos de decisión (cambios registrados): ENGAGE 7870, LOW_HEALTH_RETREAT 1234, NONE 640, OUT_OF_RANGE 5514, SEEK_ENEMY 1085, STUCK 753

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t561-e4a4-g10: 19/30 corridas llegaron al tope de tiempo
- t561-e4a4-o4: 19/30 corridas llegaron al tope de tiempo
- t561-e4a4-o2: 16/30 corridas llegaron al tope de tiempo
- t561-e4a4-o1: 17/30 corridas llegaron al tope de tiempo
- t561-s4a4-g10: 16/30 corridas llegaron al tope de tiempo
- t561-s4a4-o2: 20/30 corridas llegaron al tope de tiempo
- t561-s4a4-o1: 17/30 corridas llegaron al tope de tiempo
