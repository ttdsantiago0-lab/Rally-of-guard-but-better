# Simulación Rally - lote 20261221-040342-t620-hueco

Preset `t620-hueco` · velocidad `sprint` · 271 corridas · 9 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t620-r16-pelea | 30 | 100 % ± 0 | 0 % ± 0 | 5.0 ± 0.2 | 0.0 ± 0.0 | 15 ± 1 | 415 ± 3 | 95 ± 4 | 84 % ± 2 | 12.1 ± 0.7 | 8.5 ± 0.5 | 0 |
| t620-r16-huir | 30 | 50 % ± 0 | 50 % ± 0 | 7.1 ± 0.3 | 16.0 ± 0.0 | 120 ± 0 | 8 ± 2 | 31 ± 8 | 10 % ± 6 | 10.2 ± 0.5 | 6.8 ± 0.4 | 0 |
| t620-r16-hueco | 30 | 18 % ± 7 | 82 % ± 7 | 0.8 ± 0.3 | 8.2 ± 0.9 | 23 ± 3 | 271 ± 13 | 193 ± 6 | 82 % ± 1 | 10.9 ± 0.3 | 2.0 ± 0.2 | 0 |
| t620-r32-pelea | 30 | 97 % ± 2 | 3 % ± 2 | 3.6 ± 0.1 | 0.3 ± 0.2 | 47 ± 4 | 827 ± 8 | 122 ± 4 | 82 % ± 2 | 15.7 ± 1.0 | 17.3 ± 1.3 | 0 |
| t620-r32-huir | 30 | 50 % ± 0 | 50 % ± 0 | 7.5 ± 0.2 | 32.0 ± 0.0 | 120 ± 0 | 4 ± 1 | 15 ± 5 | 10 % ± 6 | 10.5 ± 0.5 | 6.1 ± 0.2 | 0 |
| t620-r32-hueco | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 29.6 ± 0.3 | 16 ± 0 | 196 ± 5 | 203 ± 1 | 79 % ± 2 | 12.3 ± 0.1 | 1.5 ± 0.1 | 0 |
| t620-r80-pelea | 30 | 38 % ± 6 | 62 % ± 6 | 1.1 ± 0.2 | 21.6 ± 3.3 | 103 ± 5 | 1642 ± 71 | 188 ± 5 | 91 % ± 2 | 14.7 ± 1.5 | 20.7 ± 2.7 | 0 |
| t620-r80-huir | 30 | 50 % ± 0 | 50 % ± 0 | 6.6 ± 0.2 | 79.7 ± 0.1 | 120 ± 0 | 18 ± 3 | 52 ± 8 | 43 % ± 9 | 9.1 ± 0.6 | 6.8 ± 0.4 | 0 |
| t620-r80-hueco | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 78.1 ± 0.2 | 15 ± 0 | 198 ± 4 | 201 ± 1 | 83 % ± 2 | 12.4 ± 0.1 | 1.4 ± 0.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t620-r16-pelea semilla 73300: sprint → blue (6/0 vivos), normal → blue (7/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 176 de 176 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t620-r16-pelea: enemy:mob=87 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.executed=1
- t620-r16-huir: enemy:mob=28
- t620-r16-hueco: enemy:mob=213 enemy:scguns.bullet.decimated=2 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=1
- t620-r32-pelea: enemy:mob=126 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.decimated=2 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.executed=1
- t620-r32-huir: enemy:mob=14
- t620-r32-hueco: enemy:mob=236 enemy:scguns.bullet.annihilated=2 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.executed=1
- t620-r80-pelea: enemy:mob=199 enemy:scguns.bullet.annihilated=3 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.eliminated=2 enemy:scguns.bullet.killed=1
- t620-r80-huir: enemy:mob=33 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.decimated=2 enemy:scguns.bullet.eliminated=2 enemy:scguns.bullet.executed=3 enemy:scguns.bullet.killed=1
- t620-r80-hueco: enemy:mob=240

## Motivos de decisión (cambios registrados): ENGAGE 1729, FORMATION_HOLD 277, INSTRUCTION 1818, LOW_HEALTH_RETREAT 80, NONE 23, ORDER_OVERRIDE 1057, OUT_OF_RANGE 300, SEEK_ENEMY 85, STUCK 3, TOO_CLOSE 551

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t620-r16-huir: 30/30 corridas llegaron al tope de tiempo
- t620-r32-huir: 30/30 corridas llegaron al tope de tiempo
- t620-r80-pelea: 17/30 corridas llegaron al tope de tiempo
- t620-r80-huir: 30/30 corridas llegaron al tope de tiempo
