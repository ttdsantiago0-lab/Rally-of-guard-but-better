# Simulación Rally - lote 20261201-021520-t324-aldea-grupo

Preset `t324-aldea-grupo` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t324-e4a4 | 30 | 67 % ± 4 | 33 % ± 4 | 4.7 ± 0.2 | 3.9 ± 0.6 | 156 ± 7 | 410 ± 12 | 145 ± 4 | 10 % ± 1 | 39.0 ± 1.1 | 18.5 ± 1.2 | 0 |
| t324-e4a4-solo | 30 | 72 % ± 5 | 28 % ± 5 | 5.0 ± 0.3 | 4.1 ± 0.8 | 140 ± 9 | 408 ± 14 | 144 ± 6 | 12 % ± 1 | 37.4 ± 1.3 | 19.3 ± 1.3 | 0 |
| t324-s4a4 | 30 | 73 % ± 5 | 27 % ± 5 | 5.1 ± 0.3 | 3.1 ± 0.7 | 139 ± 9 | 414 ± 15 | 138 ± 5 | 13 % ± 1 | 36.8 ± 1.0 | 19.6 ± 1.1 | 0 |
| t324-s4a4-solo | 30 | 73 % ± 5 | 27 % ± 5 | 5.2 ± 0.3 | 3.1 ± 0.7 | 139 ± 8 | 421 ± 13 | 134 ± 5 | 13 % ± 1 | 36.7 ± 1.1 | 21.4 ± 1.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t324-e4a4 semilla 32400: sprint → draw (4/8 vivos), normal → draw (4/9 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t324-e4a4: enemy:scguns.bullet.annihilated=19 enemy:scguns.bullet.decimated=19 enemy:scguns.bullet.eliminated=17 enemy:scguns.bullet.executed=20 enemy:scguns.bullet.killed=23
- t324-e4a4-solo: enemy:scguns.bullet.annihilated=17 enemy:scguns.bullet.decimated=14 enemy:scguns.bullet.eliminated=17 enemy:scguns.bullet.executed=16 enemy:scguns.bullet.killed=25
- t324-s4a4: enemy:scguns.bullet.annihilated=15 enemy:scguns.bullet.decimated=20 enemy:scguns.bullet.eliminated=18 enemy:scguns.bullet.executed=13 enemy:scguns.bullet.killed=20
- t324-s4a4-solo: enemy:scguns.bullet.annihilated=12 enemy:scguns.bullet.decimated=14 enemy:scguns.bullet.eliminated=12 enemy:scguns.bullet.executed=16 enemy:scguns.bullet.killed=29

## Motivos de decisión (cambios registrados): ENGAGE 2772, LOW_HEALTH_RETREAT 513, NONE 311, OUT_OF_RANGE 2043, SEEK_ENEMY 393, STUCK 266

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t324-e4a4: 20/30 corridas llegaron al tope de tiempo
- t324-e4a4-solo: 17/30 corridas llegaron al tope de tiempo
- t324-s4a4: 16/30 corridas llegaron al tope de tiempo
- t324-s4a4-solo: 16/30 corridas llegaron al tope de tiempo
