# Simulación Rally - lote 20261219-165929-t606-o3juego

Preset `t606-o3juego` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t606-casa-flee | 30 | 50 % ± 0 | 50 % ± 0 | 7.1 ± 0.2 | 79.8 ± 0.1 | 120 ± 0 | 11 ± 3 | 33 ± 7 | 23 % ± 8 | 10.3 ± 0.5 | 6.2 ± 0.3 | 0 |
| t606-casa-huir | 30 | 50 % ± 0 | 50 % ± 0 | 6.9 ± 0.3 | 79.8 ± 0.1 | 120 ± 0 | 17 ± 4 | 44 ± 9 | 27 % ± 8 | 9.4 ± 0.6 | 7.0 ± 0.5 | 0 |
| t606-casa-rf | 30 | 37 % ± 6 | 63 % ± 6 | 1.1 ± 0.2 | 33.2 ± 4.4 | 98 ± 5 | 1432 ± 98 | 209 ± 6 | 73 % ± 2 | 10.1 ± 0.4 | 9.6 ± 1.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t606-casa-flee semilla 72300: sprint → draw (8/80 vivos), normal → draw (8/80 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 78 de 78 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t606-casa-flee: enemy:mob=19 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=4
- t606-casa-huir: enemy:mob=31 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=1
- t606-casa-rf: enemy:mob=192 enemy:scguns.bullet.annihilated=3 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.eliminated=3 enemy:scguns.bullet.executed=4 enemy:scguns.bullet.killed=4

## Motivos de decisión (cambios registrados): ENGAGE 6271, FORMATION_HOLD 558, INSTRUCTION 7788, LOW_HEALTH_RETREAT 54, ORDER_OVERRIDE 455, OUT_OF_RANGE 139, SEEK_ENEMY 168, TOO_CLOSE 372

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t606-casa-flee: 30/30 corridas llegaron al tope de tiempo
- t606-casa-huir: 30/30 corridas llegaron al tope de tiempo
