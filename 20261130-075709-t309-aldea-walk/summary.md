# Simulación Rally - lote 20261130-075709-t309-aldea-walk

Preset `t309-aldea-walk` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t309-e4a4 | 30 | 70 % ± 5 | 30 % ± 5 | 4.9 ± 0.3 | 4.1 ± 0.8 | 145 ± 8 | 416 ± 16 | 138 ± 5 | 10 % ± 1 | 38.4 ± 1.2 | 18.6 ± 1.3 | 0 |
| t309-e4a4-nowalk | 30 | 72 % ± 5 | 28 % ± 5 | 4.9 ± 0.3 | 4.2 ± 0.8 | 145 ± 8 | 396 ± 15 | 134 ± 5 | 8 % ± 1 | 38.5 ± 1.2 | 20.4 ± 1.1 | 0 |
| t309-s4a4 | 30 | 75 % ± 5 | 25 % ± 5 | 4.9 ± 0.2 | 3.7 ± 0.8 | 138 ± 8 | 411 ± 13 | 136 ± 3 | 11 % ± 1 | 37.2 ± 1.2 | 20.4 ± 1.1 | 0 |
| t309-s4a4-nowalk | 30 | 78 % ± 5 | 22 % ± 5 | 5.3 ± 0.3 | 2.1 ± 0.5 | 134 ± 8 | 443 ± 12 | 139 ± 6 | 11 % ± 1 | 36.5 ± 1.1 | 21.8 ± 1.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t309-e4a4 semilla 30900: sprint → draw (4/8 vivos), normal → draw (4/3 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t309-e4a4: enemy:scguns.bullet.annihilated=17 enemy:scguns.bullet.decimated=23 enemy:scguns.bullet.eliminated=19 enemy:scguns.bullet.executed=19 enemy:scguns.bullet.killed=15
- t309-e4a4-nowalk: enemy:scguns.bullet.annihilated=21 enemy:scguns.bullet.decimated=20 enemy:scguns.bullet.eliminated=15 enemy:scguns.bullet.executed=24 enemy:scguns.bullet.killed=13
- t309-s4a4: enemy:scguns.bullet.annihilated=20 enemy:scguns.bullet.decimated=18 enemy:scguns.bullet.eliminated=14 enemy:scguns.bullet.executed=16 enemy:scguns.bullet.killed=24
- t309-s4a4-nowalk: enemy:scguns.bullet.annihilated=23 enemy:scguns.bullet.decimated=17 enemy:scguns.bullet.eliminated=12 enemy:scguns.bullet.executed=18 enemy:scguns.bullet.killed=11

## Motivos de decisión (cambios registrados): ENGAGE 2948, LOW_HEALTH_RETREAT 513, NONE 265, OUT_OF_RANGE 2074, SEEK_ENEMY 441, STUCK 346

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t309-e4a4: 18/30 corridas llegaron al tope de tiempo
- t309-e4a4-nowalk: 17/30 corridas llegaron al tope de tiempo
