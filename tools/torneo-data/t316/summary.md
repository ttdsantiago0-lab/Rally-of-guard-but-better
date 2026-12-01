# Simulación Rally - lote 20261201-004102-t316-aldea-grupo

Preset `t316-aldea-grupo` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t316-e4a4 | 30 | 68 % ± 4 | 32 % ± 4 | 4.7 ± 0.3 | 3.7 ± 0.6 | 150 ± 8 | 404 ± 12 | 142 ± 5 | 8 % ± 1 | 38.4 ± 1.2 | 17.7 ± 1.2 | 0 |
| t316-e4a4-solo | 30 | 58 % ± 3 | 42 % ± 3 | 4.5 ± 0.2 | 5.9 ± 0.7 | 166 ± 6 | 365 ± 18 | 137 ± 5 | 6 % ± 1 | 39.9 ± 0.9 | 17.3 ± 1.0 | 0 |
| t316-s4a4 | 30 | 72 % ± 5 | 28 % ± 5 | 4.8 ± 0.2 | 3.6 ± 0.7 | 142 ± 8 | 416 ± 13 | 137 ± 4 | 9 % ± 1 | 37.6 ± 0.9 | 19.4 ± 1.2 | 0 |
| t316-s4a4-solo | 30 | 63 % ± 4 | 37 % ± 4 | 4.4 ± 0.2 | 4.5 ± 0.7 | 160 ± 7 | 394 ± 14 | 152 ± 4 | 8 % ± 1 | 39.7 ± 0.9 | 17.6 ± 1.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t316-e4a4 semilla 31600: sprint → draw (4/3 vivos), normal → draw (4/6 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t316-e4a4: enemy:scguns.bullet.annihilated=18 enemy:scguns.bullet.decimated=24 enemy:scguns.bullet.eliminated=15 enemy:scguns.bullet.executed=21 enemy:scguns.bullet.killed=20
- t316-e4a4-solo: enemy:scguns.bullet.annihilated=14 enemy:scguns.bullet.decimated=19 enemy:scguns.bullet.eliminated=29 enemy:scguns.bullet.executed=23 enemy:scguns.bullet.killed=19
- t316-s4a4: enemy:scguns.bullet.annihilated=21 enemy:scguns.bullet.decimated=22 enemy:scguns.bullet.eliminated=18 enemy:scguns.bullet.executed=13 enemy:scguns.bullet.killed=22
- t316-s4a4-solo: enemy:scguns.bullet.annihilated=16 enemy:scguns.bullet.decimated=26 enemy:scguns.bullet.eliminated=18 enemy:scguns.bullet.executed=29 enemy:scguns.bullet.killed=19

## Motivos de decisión (cambios registrados): ENGAGE 2805, LOW_HEALTH_RETREAT 501, NONE 321, OUT_OF_RANGE 2053, SEEK_ENEMY 342, STUCK 272

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t316-e4a4: 19/30 corridas llegaron al tope de tiempo
- t316-e4a4-solo: 25/30 corridas llegaron al tope de tiempo
- t316-s4a4: 17/30 corridas llegaron al tope de tiempo
- t316-s4a4-solo: 22/30 corridas llegaron al tope de tiempo
