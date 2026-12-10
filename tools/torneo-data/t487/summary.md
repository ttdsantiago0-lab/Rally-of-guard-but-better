# Simulación Rally - lote 20261210-050711-t487-cab-grupo

Preset `t487-cab-grupo` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t487-full | 30 | 100 % ± 0 | 0 % ± 0 | 4.9 ± 0.2 | 0.0 ± 0.0 | 34 ± 1 | 497 ± 19 | 86 ± 4 | 59 % ± 1 | 38.3 ± 0.7 | 18.1 ± 1.0 | 0 |
| t487-indiv | 30 | 100 % ± 0 | 0 % ± 0 | 4.3 ± 0.1 | 0.0 ± 0.0 | 40 ± 2 | 489 ± 23 | 97 ± 3 | 60 % ± 1 | 40.4 ± 0.6 | 14.8 ± 0.9 | 0 |
| t487-nofire | 30 | 100 % ± 0 | 0 % ± 0 | 4.4 ± 0.1 | 0.0 ± 0.0 | 37 ± 1 | 442 ± 18 | 100 ± 3 | 58 % ± 1 | 39.2 ± 0.6 | 16.7 ± 1.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t487-full semilla 59400: sprint → blue (6/0 vivos), normal → blue (6/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t487-full: enemy:scguns.bullet.annihilated=20 enemy:scguns.bullet.decimated=18 enemy:scguns.bullet.eliminated=19 enemy:scguns.bullet.executed=16 enemy:scguns.bullet.killed=20 env:inWall=1
- t487-indiv: enemy:scguns.bullet.annihilated=31 enemy:scguns.bullet.decimated=16 enemy:scguns.bullet.eliminated=20 enemy:scguns.bullet.executed=15 enemy:scguns.bullet.killed=28
- t487-nofire: enemy:scguns.bullet.annihilated=15 enemy:scguns.bullet.decimated=21 enemy:scguns.bullet.eliminated=29 enemy:scguns.bullet.executed=24 enemy:scguns.bullet.killed=20

## Motivos de decisión (cambios registrados): ENGAGE 1385, FORMATION_HOLD 105, LOW_HEALTH_RETREAT 127, NONE 118, OUT_OF_RANGE 1069, SEEK_ENEMY 46

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
