# Simulación Rally - lote 20261215-112555-t506-cab-piezas-2

Preset `t506-cab-piezas-2` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t506-full | 30 | 100 % ± 0 | 0 % ± 0 | 4.4 ± 0.3 | 0.0 ± 0.0 | 40 ± 3 | 534 ± 27 | 102 ± 7 | 58 % ± 1 | 39.0 ± 0.7 | 19.6 ± 1.0 | 0 |
| t506-notarget | 30 | 100 % ± 0 | 0 % ± 0 | 4.4 ± 0.2 | 0.0 ± 0.0 | 37 ± 2 | 502 ± 20 | 97 ± 4 | 60 % ± 1 | 39.5 ± 0.5 | 15.8 ± 0.9 | 0 |
| t506-noform | 30 | 97 % ± 3 | 3 % ± 3 | 3.8 ± 0.2 | 0.1 ± 0.1 | 43 ± 3 | 558 ± 27 | 112 ± 6 | 60 % ± 1 | 40.9 ± 0.7 | 17.2 ± 1.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t506-full semilla 64100: sprint → blue (8/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 89 de 89 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t506-full: enemy:scguns.bullet.annihilated=24 enemy:scguns.bullet.decimated=26 enemy:scguns.bullet.eliminated=18 enemy:scguns.bullet.executed=24 enemy:scguns.bullet.killed=15
- t506-notarget: enemy:scguns.bullet.annihilated=23 enemy:scguns.bullet.decimated=23 enemy:scguns.bullet.eliminated=22 enemy:scguns.bullet.executed=21 enemy:scguns.bullet.killed=20
- t506-noform: enemy:scguns.bullet.annihilated=24 enemy:scguns.bullet.decimated=17 enemy:scguns.bullet.eliminated=24 enemy:scguns.bullet.executed=27 enemy:scguns.bullet.killed=33 env:inWall=1

## Motivos de decisión (cambios registrados): ENGAGE 1407, FORMATION_HOLD 105, LOW_HEALTH_RETREAT 136, NONE 143, OUT_OF_RANGE 1099, SEEK_ENEMY 34, STUCK 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
