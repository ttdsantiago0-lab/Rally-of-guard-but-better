# Simulación Rally - lote 20261215-114939-t88-defecto

Preset `t88-defecto` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t88-pax48 | 30 | 100 % ± 0 | 0 % ± 0 | 4.4 ± 0.3 | 0.0 ± 0.0 | 47 ± 1 | 1227 ± 10 | 126 ± 8 | 70 % ± 1 | 44.7 ± 0.6 | 20.4 ± 1.7 | 0 |
| t88-pax48-sync | 30 | 97 % ± 3 | 3 % ± 3 | 4.2 ± 0.3 | 0.2 ± 0.2 | 57 ± 2 | 1210 ± 13 | 152 ± 8 | 75 % ± 1 | 45.0 ± 0.7 | 19.6 ± 2.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t88-pax48 semilla 64700: sprint → blue (3/0 vivos), normal → blue (7/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 59 de 59 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t88-pax48: enemy:scguns.bullet.annihilated=19 enemy:scguns.bullet.decimated=20 enemy:scguns.bullet.eliminated=18 enemy:scguns.bullet.executed=33 enemy:scguns.bullet.killed=18
- t88-pax48-sync: enemy:scguns.bullet.annihilated=28 enemy:scguns.bullet.decimated=22 enemy:scguns.bullet.eliminated=18 enemy:scguns.bullet.executed=25 enemy:scguns.bullet.killed=22

## Motivos de decisión (cambios registrados): ENGAGE 2701, LOW_HEALTH_RETREAT 119, NONE 198, OUT_OF_RANGE 2523, SEEK_ENEMY 8

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
