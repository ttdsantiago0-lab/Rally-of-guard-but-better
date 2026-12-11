# Simulación Rally - lote 20261211-044250-t496-volea-reloj

Preset `t496-volea-reloj` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t496-e4a4 | 30 | 77 % ± 5 | 23 % ± 5 | 4.8 ± 0.2 | 3.1 ± 0.8 | 133 ± 9 | 422 ± 14 | 135 ± 5 | 13 % ± 1 | 37.6 ± 1.1 | 21.7 ± 0.9 | 0 |
| t496-e4a4-reloj | 30 | 65 % ± 4 | 35 % ± 4 | 4.7 ± 0.2 | 4.4 ± 0.7 | 151 ± 8 | 401 ± 14 | 136 ± 5 | 6 % ± 1 | 39.1 ± 1.1 | 19.6 ± 0.9 | 0 |
| t496-s4a4 | 30 | 72 % ± 5 | 28 % ± 5 | 4.7 ± 0.2 | 3.9 ± 0.8 | 142 ± 8 | 423 ± 14 | 145 ± 5 | 11 % ± 1 | 38.4 ± 1.0 | 19.3 ± 1.1 | 0 |
| t496-s4a4-reloj | 30 | 77 % ± 5 | 23 % ± 5 | 5.6 ± 0.3 | 2.7 ± 0.7 | 137 ± 8 | 431 ± 16 | 141 ± 6 | 7 % ± 0 | 36.4 ± 1.1 | 21.9 ± 1.1 | 0 |
| t496-juego | 30 | 93 % ± 3 | 7 % ± 3 | 6.8 ± 0.2 | 0.6 ± 0.3 | 87 ± 8 | 309 ± 8 | 84 ± 6 | 14 % ± 1 | 32.2 ± 0.7 | 24.0 ± 0.7 | 0 |
| t496-juego-reloj | 30 | 98 % ± 2 | 2 % ± 2 | 7.0 ± 0.2 | 0.1 ± 0.1 | 76 ± 5 | 322 ± 5 | 94 ± 4 | 8 % ± 1 | 31.0 ± 0.3 | 24.8 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t496-e4a4 semilla 61500: sprint → draw (5/2 vivos), normal → draw (4/2 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t496-e4a4: enemy:scguns.bullet.annihilated=19 enemy:scguns.bullet.decimated=19 enemy:scguns.bullet.eliminated=18 enemy:scguns.bullet.executed=23 enemy:scguns.bullet.killed=17
- t496-e4a4-reloj: enemy:scguns.bullet.annihilated=16 enemy:scguns.bullet.decimated=24 enemy:scguns.bullet.eliminated=18 enemy:scguns.bullet.executed=26 enemy:scguns.bullet.killed=15
- t496-s4a4: enemy:scguns.bullet.annihilated=22 enemy:scguns.bullet.decimated=24 enemy:scguns.bullet.eliminated=14 enemy:scguns.bullet.executed=20 enemy:scguns.bullet.killed=20
- t496-s4a4-reloj: enemy:scguns.bullet.annihilated=7 enemy:scguns.bullet.decimated=15 enemy:scguns.bullet.eliminated=20 enemy:scguns.bullet.executed=17 enemy:scguns.bullet.killed=14
- t496-juego: enemy:scguns.bullet.annihilated=7 enemy:scguns.bullet.decimated=4 enemy:scguns.bullet.eliminated=10 enemy:scguns.bullet.executed=10 enemy:scguns.bullet.killed=6
- t496-juego-reloj: enemy:scguns.bullet.annihilated=5 enemy:scguns.bullet.decimated=7 enemy:scguns.bullet.eliminated=5 enemy:scguns.bullet.executed=5 enemy:scguns.bullet.killed=7

## Motivos de decisión (cambios registrados): ENGAGE 3939, FORMATION_HOLD 1, LOW_HEALTH_RETREAT 630, NONE 401, OUT_OF_RANGE 2769, SEEK_ENEMY 490, STUCK 397

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t496-e4a4-reloj: 21/30 corridas llegaron al tope de tiempo
- t496-s4a4: 17/30 corridas llegaron al tope de tiempo
