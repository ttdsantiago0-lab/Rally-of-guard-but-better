# Simulación Rally - lote 20261221-024149-t616-puerta

Preset `t616-puerta` · velocidad `sprint` · 271 corridas · 9 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t616-r16-pelea | 30 | 100 % ± 0 | 0 % ± 0 | 4.9 ± 0.2 | 0.0 ± 0.0 | 16 ± 0 | 421 ± 3 | 100 ± 3 | 84 % ± 2 | 12.5 ± 0.6 | 8.6 ± 0.3 | 0 |
| t616-r16-huir | 30 | 50 % ± 0 | 50 % ± 0 | 6.9 ± 0.3 | 15.9 ± 0.0 | 120 ± 0 | 12 ± 3 | 39 ± 10 | 30 % ± 9 | 10.0 ± 0.5 | 6.8 ± 0.5 | 0 |
| t616-r16-puerta | 30 | 50 % ± 0 | 50 % ± 0 | 8.0 ± 0.0 | 16.0 ± 0.0 | 120 ± 0 | 4 ± 3 | 0 ± 0 | 4 % ± 3 | 3.7 ± 0.1 | 1.1 ± 0.0 | 0 |
| t616-r32-pelea | 30 | 98 % ± 2 | 2 % ± 2 | 3.6 ± 0.1 | 0.1 ± 0.1 | 46 ± 4 | 820 ± 9 | 125 ± 4 | 81 % ± 2 | 16.1 ± 0.9 | 16.5 ± 1.3 | 0 |
| t616-r32-huir | 30 | 50 % ± 0 | 50 % ± 0 | 7.6 ± 0.2 | 32.0 ± 0.0 | 120 ± 0 | 4 ± 2 | 13 ± 5 | 6 % ± 4 | 11.1 ± 0.4 | 6.0 ± 0.1 | 0 |
| t616-r32-puerta | 30 | 50 % ± 0 | 50 % ± 0 | 8.0 ± 0.0 | 32.0 ± 0.0 | 120 ± 0 | 1 ± 1 | 0 ± 0 | 4 % ± 3 | 3.6 ± 0.1 | 1.1 ± 0.0 | 0 |
| t616-r80-pelea | 30 | 40 % ± 7 | 60 % ± 7 | 1.1 ± 0.2 | 24.1 ± 3.2 | 105 ± 4 | 1604 ± 60 | 188 ± 4 | 91 % ± 2 | 15.3 ± 1.6 | 19.8 ± 2.0 | 0 |
| t616-r80-huir | 30 | 50 % ± 0 | 50 % ± 0 | 6.9 ± 0.2 | 79.8 ± 0.1 | 120 ± 0 | 12 ± 3 | 34 ± 6 | 33 % ± 9 | 9.3 ± 0.6 | 6.8 ± 0.4 | 0 |
| t616-r80-puerta | 30 | 50 % ± 0 | 50 % ± 0 | 8.0 ± 0.0 | 80.0 ± 0.0 | 120 ± 0 | 1 ± 0 | 0 ± 0 | 3 % ± 2 | 3.6 ± 0.1 | 1.1 ± 0.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t616-r16-pelea semilla 73300: sprint → blue (4/0 vivos), normal → blue (6/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 258 de 258 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t616-r16-pelea: enemy:mob=88 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.killed=3
- t616-r16-huir: enemy:mob=31 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=1
- t616-r32-pelea: enemy:mob=120 enemy:scguns.bullet.annihilated=4 enemy:scguns.bullet.decimated=2 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.executed=2 enemy:scguns.bullet.killed=2
- t616-r32-huir: enemy:mob=11 enemy:scguns.bullet.eliminated=1
- t616-r80-pelea: enemy:mob=202 enemy:scguns.bullet.annihilated=3 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.executed=1
- t616-r80-huir: enemy:mob=26 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.decimated=2 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=2

## Motivos de decisión (cambios registrados): ENGAGE 1114, FORMATION_HOLD 284, INSTRUCTION 1807, LOW_HEALTH_RETREAT 68, NONE 29, ORDER_OVERRIDE 1042, OUT_OF_RANGE 348, SEEK_ENEMY 47, STUCK 14, TOO_CLOSE 231

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t616-r16-huir: 30/30 corridas llegaron al tope de tiempo
- t616-r16-puerta: 30/30 corridas llegaron al tope de tiempo
- t616-r32-huir: 30/30 corridas llegaron al tope de tiempo
- t616-r32-puerta: 30/30 corridas llegaron al tope de tiempo
- t616-r80-huir: 30/30 corridas llegaron al tope de tiempo
- t616-r80-puerta: 30/30 corridas llegaron al tope de tiempo
