# Simulación Rally - lote 20261219-174737-t610-donde

Preset `t610-donde` · velocidad `sprint` · 271 corridas · 9 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t610-r16-huir | 30 | 50 % ± 0 | 50 % ± 0 | 7.2 ± 0.2 | 16.0 ± 0.0 | 120 ± 0 | 7 ± 2 | 20 ± 6 | 3 % ± 3 | 10.4 ± 0.5 | 5.4 ± 0.1 | 0 |
| t610-r16-rf | 30 | 97 % ± 2 | 3 % ± 2 | 5.5 ± 0.2 | 0.2 ± 0.2 | 39 ± 4 | 416 ± 4 | 83 ± 5 | 45 % ± 2 | 15.4 ± 0.9 | 7.8 ± 0.4 | 0 |
| t610-r16-pelea | 30 | 100 % ± 0 | 0 % ± 0 | 5.4 ± 0.2 | 0.0 ± 0.0 | 15 ± 0 | 411 ± 5 | 89 ± 4 | 82 % ± 2 | 13.1 ± 0.7 | 9.6 ± 0.6 | 0 |
| t610-r32-huir | 30 | 50 % ± 0 | 50 % ± 0 | 7.0 ± 0.2 | 31.9 ± 0.1 | 120 ± 0 | 10 ± 2 | 30 ± 7 | 17 % ± 7 | 9.6 ± 0.6 | 6.2 ± 0.3 | 0 |
| t610-r32-rf | 30 | 95 % ± 3 | 5 % ± 3 | 4.2 ± 0.2 | 0.9 ± 0.5 | 66 ± 4 | 838 ± 10 | 123 ± 7 | 54 % ± 2 | 12.9 ± 0.3 | 12.5 ± 0.6 | 0 |
| t610-r32-pelea | 30 | 95 % ± 3 | 5 % ± 3 | 3.6 ± 0.1 | 0.8 ± 0.5 | 48 ± 5 | 815 ± 12 | 125 ± 4 | 80 % ± 2 | 17.2 ± 0.9 | 17.1 ± 1.1 | 0 |
| t610-r80-huir | 30 | 50 % ± 0 | 50 % ± 0 | 7.0 ± 0.2 | 79.7 ± 0.1 | 120 ± 0 | 15 ± 4 | 42 ± 8 | 23 % ± 8 | 10.1 ± 0.5 | 6.8 ± 0.4 | 0 |
| t610-r80-rf | 30 | 33 % ± 6 | 67 % ± 6 | 1.0 ± 0.2 | 34.8 ± 4.1 | 100 ± 5 | 1394 ± 89 | 212 ± 5 | 72 % ± 2 | 10.2 ± 0.4 | 10.7 ± 1.1 | 0 |
| t610-r80-pelea | 30 | 32 % ± 6 | 68 % ± 6 | 1.1 ± 0.2 | 21.0 ± 3.2 | 99 ± 5 | 1669 ± 72 | 189 ± 5 | 90 % ± 2 | 14.9 ± 1.6 | 21.6 ± 2.5 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t610-r16-huir semilla 73300: sprint → draw (8/16 vivos), normal → draw (8/16 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 243 de 243 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t610-r16-huir: enemy:mob=23
- t610-r16-rf: enemy:mob=71 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.killed=2
- t610-r16-pelea: enemy:mob=73 enemy:scguns.bullet.annihilated=2 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.eliminated=1
- t610-r32-huir: enemy:mob=28 enemy:scguns.bullet.executed=1
- t610-r32-rf: enemy:mob=108 enemy:scguns.bullet.annihilated=2 enemy:scguns.bullet.eliminated=3 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=1
- t610-r32-pelea: enemy:mob=131 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.eliminated=1
- t610-r80-huir: enemy:mob=18 enemy:scguns.bullet.annihilated=2 enemy:scguns.bullet.decimated=3 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.executed=2 enemy:scguns.bullet.killed=3
- t610-r80-rf: enemy:mob=181 enemy:scguns.bullet.annihilated=5 enemy:scguns.bullet.decimated=3 enemy:scguns.bullet.eliminated=5 enemy:scguns.bullet.executed=6 enemy:scguns.bullet.killed=9
- t610-r80-pelea: enemy:mob=201 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.decimated=3 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.executed=2

## Motivos de decisión (cambios registrados): ENGAGE 16047, FORMATION_HOLD 1738, INSTRUCTION 18513, LOW_HEALTH_RETREAT 179, NONE 29, ORDER_OVERRIDE 672, OUT_OF_RANGE 851, SEEK_ENEMY 409, STUCK 10, TOO_CLOSE 720

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t610-r16-huir: 30/30 corridas llegaron al tope de tiempo
- t610-r32-huir: 30/30 corridas llegaron al tope de tiempo
- t610-r80-huir: 30/30 corridas llegaron al tope de tiempo
