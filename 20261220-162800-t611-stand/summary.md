# Simulación Rally - lote 20261220-162800-t611-stand

Preset `t611-stand` · velocidad `sprint` · 271 corridas · 9 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t611-r16-pelea | 30 | 100 % ± 0 | 0 % ± 0 | 5.1 ± 0.2 | 0.0 ± 0.0 | 15 ± 0 | 417 ± 3 | 94 ± 3 | 84 % ± 2 | 11.4 ± 0.5 | 8.6 ± 0.5 | 0 |
| t611-r16-huir | 30 | 50 % ± 0 | 50 % ± 0 | 7.0 ± 0.2 | 16.0 ± 0.0 | 120 ± 0 | 6 ± 2 | 30 ± 8 | 13 % ± 6 | 10.0 ± 0.5 | 6.7 ± 0.3 | 0 |
| t611-r16-stand | 30 | 85 % ± 4 | 15 % ± 4 | 4.2 ± 0.2 | 1.0 ± 0.4 | 65 ± 7 | 401 ± 10 | 115 ± 5 | 37 % ± 3 | 14.4 ± 0.8 | 9.0 ± 0.8 | 0 |
| t611-r32-pelea | 30 | 100 % ± 0 | 0 % ± 0 | 3.8 ± 0.1 | 0.0 ± 0.0 | 39 ± 1 | 833 ± 7 | 119 ± 3 | 83 % ± 2 | 15.9 ± 1.0 | 17.3 ± 1.1 | 0 |
| t611-r32-huir | 30 | 50 % ± 0 | 50 % ± 0 | 7.0 ± 0.3 | 31.9 ± 0.1 | 120 ± 0 | 12 ± 4 | 32 ± 8 | 23 % ± 8 | 9.8 ± 0.6 | 6.4 ± 0.3 | 0 |
| t611-r32-stand | 30 | 72 % ± 6 | 28 % ± 6 | 3.2 ± 0.3 | 3.6 ± 1.2 | 97 ± 4 | 758 ± 25 | 151 ± 7 | 43 % ± 2 | 13.6 ± 0.7 | 15.7 ± 1.0 | 0 |
| t611-r80-pelea | 30 | 33 % ± 7 | 67 % ± 7 | 1.0 ± 0.2 | 25.0 ± 3.1 | 96 ± 5 | 1573 ± 64 | 189 ± 5 | 88 % ± 2 | 18.3 ± 2.2 | 24.1 ± 2.0 | 0 |
| t611-r80-huir | 30 | 50 % ± 0 | 50 % ± 0 | 6.6 ± 0.2 | 79.7 ± 0.1 | 120 ± 0 | 18 ± 3 | 51 ± 8 | 42 % ± 9 | 9.1 ± 0.5 | 6.3 ± 0.3 | 0 |
| t611-r80-stand | 30 | 23 % ± 5 | 77 % ± 5 | 0.8 ± 0.2 | 62.4 ± 2.0 | 101 ± 5 | 790 ± 56 | 205 ± 4 | 66 % ± 3 | 10.7 ± 0.4 | 11.4 ± 1.7 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t611-r16-pelea semilla 73300: sprint → blue (5/0 vivos), normal → blue (6/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 237 de 237 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t611-r16-pelea: enemy:mob=84 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=2
- t611-r16-huir: enemy:mob=28 enemy:scguns.bullet.executed=1
- t611-r16-stand: enemy:mob=103 enemy:scguns.bullet.annihilated=3 enemy:scguns.bullet.decimated=3 enemy:scguns.bullet.eliminated=2 enemy:scguns.bullet.executed=2 enemy:scguns.bullet.killed=1
- t611-r32-pelea: enemy:mob=122 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.decimated=2 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.killed=1
- t611-r32-huir: enemy:mob=28 enemy:scguns.bullet.killed=1
- t611-r32-stand: enemy:mob=133 enemy:scguns.bullet.annihilated=2 enemy:scguns.bullet.decimated=4 enemy:scguns.bullet.eliminated=2 enemy:scguns.bullet.executed=3
- t611-r80-pelea: enemy:mob=199 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.decimated=4 enemy:scguns.bullet.eliminated=3 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=3
- t611-r80-huir: enemy:mob=25 enemy:scguns.bullet.decimated=4 enemy:scguns.bullet.eliminated=5 enemy:scguns.bullet.executed=4 enemy:scguns.bullet.killed=3
- t611-r80-stand: enemy:mob=190 enemy:scguns.bullet.annihilated=5 enemy:scguns.bullet.decimated=4 enemy:scguns.bullet.eliminated=5 enemy:scguns.bullet.executed=6 enemy:scguns.bullet.killed=7

## Motivos de decisión (cambios registrados): ENGAGE 1491, FORMATION_HOLD 81, INSTRUCTION 2160, LOW_HEALTH_RETREAT 67, NONE 25, ORDER_OVERRIDE 1392, OUT_OF_RANGE 292, SEEK_ENEMY 31, STUCK 2, TOO_CLOSE 230

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t611-r16-huir: 30/30 corridas llegaron al tope de tiempo
- t611-r32-huir: 30/30 corridas llegaron al tope de tiempo
- t611-r80-huir: 30/30 corridas llegaron al tope de tiempo
