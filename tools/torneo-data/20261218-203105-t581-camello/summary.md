# Simulación Rally - lote 20261218-203105-t581-camello

Preset `t581-camello` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t581-caballo | 30 | 100 % ± 0 | 0 % ± 0 | 7.2 ± 0.2 | 0.0 ± 0.0 | 22 ± 0 | 351 ± 7 | 39 ± 4 | 55 % ± 1 | 31.4 ± 0.3 | 21.2 ± 0.2 | 0 |
| t581-camello | 30 | 100 % ± 0 | 0 % ± 0 | 7.8 ± 0.1 | 0.0 ± 0.0 | 24 ± 0 | 393 ± 7 | 26 ± 3 | 61 % ± 1 | 28.7 ± 0.2 | 17.4 ± 0.2 | 0 |
| t581-pie | 30 | 100 % ± 0 | 0 % ± 0 | 6.3 ± 0.3 | 0.0 ± 0.0 | 26 ± 1 | 383 ± 9 | 61 ± 6 | 58 % ± 1 | 34.2 ± 0.7 | 16.6 ± 0.5 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t581-caballo semilla 82300: sprint → blue (7/0 vivos), normal → blue (6/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t581-caballo: enemy:scguns.bullet.annihilated=6 enemy:scguns.bullet.decimated=7 enemy:scguns.bullet.eliminated=6 enemy:scguns.bullet.executed=4 enemy:scguns.bullet.killed=1
- t581-camello: enemy:scguns.bullet.annihilated=2 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.eliminated=2 enemy:scguns.bullet.killed=1
- t581-pie: enemy:scguns.bullet.annihilated=9 enemy:scguns.bullet.decimated=8 enemy:scguns.bullet.eliminated=8 enemy:scguns.bullet.executed=13 enemy:scguns.bullet.killed=12

## Motivos de decisión (cambios registrados): ENGAGE 1226, FORMATION_HOLD 141, LOW_HEALTH_RETREAT 62, NONE 25, OUT_OF_RANGE 885, SEEK_ENEMY 45

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
