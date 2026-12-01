# Simulación Rally - lote 20261201-012754-t319-aldea-grupo

Preset `t319-aldea-grupo` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t319-e4a4 | 30 | 77 % ± 5 | 23 % ± 5 | 5.1 ± 0.2 | 2.7 ± 0.7 | 131 ± 9 | 423 ± 17 | 140 ± 4 | 9 % ± 1 | 36.6 ± 1.1 | 20.9 ± 1.0 | 0 |
| t319-e4a4-solo | 30 | 65 % ± 4 | 35 % ± 4 | 4.5 ± 0.2 | 4.8 ± 0.7 | 157 ± 7 | 407 ± 15 | 140 ± 3 | 7 % ± 1 | 40.4 ± 1.1 | 18.2 ± 1.3 | 0 |
| t319-s4a4 | 30 | 73 % ± 5 | 27 % ± 5 | 4.8 ± 0.2 | 2.4 ± 0.5 | 141 ± 8 | 424 ± 11 | 145 ± 5 | 9 % ± 1 | 37.7 ± 1.0 | 19.0 ± 1.2 | 0 |
| t319-s4a4-solo | 30 | 75 % ± 5 | 25 % ± 5 | 5.0 ± 0.2 | 3.1 ± 0.7 | 141 ± 8 | 430 ± 15 | 144 ± 4 | 10 % ± 1 | 37.5 ± 1.1 | 20.3 ± 1.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t319-e4a4 semilla 31900: sprint → draw (4/10 vivos), normal → draw (4/12 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t319-e4a4: enemy:scguns.bullet.annihilated=18 enemy:scguns.bullet.decimated=21 enemy:scguns.bullet.eliminated=18 enemy:scguns.bullet.executed=12 enemy:scguns.bullet.killed=18
- t319-e4a4-solo: enemy:scguns.bullet.annihilated=25 enemy:scguns.bullet.decimated=25 enemy:scguns.bullet.eliminated=18 enemy:scguns.bullet.executed=21 enemy:scguns.bullet.killed=15
- t319-s4a4: enemy:scguns.bullet.annihilated=19 enemy:scguns.bullet.decimated=16 enemy:scguns.bullet.eliminated=19 enemy:scguns.bullet.executed=17 enemy:scguns.bullet.killed=25
- t319-s4a4-solo: enemy:scguns.bullet.annihilated=18 enemy:scguns.bullet.decimated=18 enemy:scguns.bullet.eliminated=19 enemy:scguns.bullet.executed=14 enemy:scguns.bullet.killed=22

## Motivos de decisión (cambios registrados): ENGAGE 2800, LOW_HEALTH_RETREAT 508, NONE 282, OUT_OF_RANGE 2042, SEEK_ENEMY 401, STUCK 265

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t319-e4a4-solo: 21/30 corridas llegaron al tope de tiempo
- t319-s4a4: 16/30 corridas llegaron al tope de tiempo
