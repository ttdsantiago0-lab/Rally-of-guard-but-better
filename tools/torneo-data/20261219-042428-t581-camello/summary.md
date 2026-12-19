# Simulación Rally - lote 20261219-042428-t581-camello

Preset `t581-camello` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t581-caballo | 30 | 100 % ± 0 | 0 % ± 0 | 7.1 ± 0.1 | 0.0 ± 0.0 | 22 ± 0 | 354 ± 5 | 40 ± 3 | 57 % ± 1 | 31.4 ± 0.3 | 21.7 ± 0.2 | 0 |
| t581-camello | 30 | 100 % ± 0 | 0 % ± 0 | 7.8 ± 0.1 | 0.0 ± 0.0 | 24 ± 0 | 373 ± 6 | 21 ± 3 | 58 % ± 1 | 28.4 ± 0.2 | 17.3 ± 0.2 | 0 |
| t581-pie | 30 | 100 % ± 0 | 0 % ± 0 | 6.0 ± 0.3 | 0.0 ± 0.0 | 27 ± 1 | 392 ± 10 | 67 ± 6 | 59 % ± 1 | 35.0 ± 0.7 | 16.5 ± 0.7 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t581-caballo semilla 82900: sprint → blue (7/0 vivos), normal → blue (5/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t581-caballo: enemy:scguns.bullet.annihilated=4 enemy:scguns.bullet.decimated=4 enemy:scguns.bullet.eliminated=8 enemy:scguns.bullet.executed=6 enemy:scguns.bullet.killed=4
- t581-camello: enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=1
- t581-pie: enemy:scguns.bullet.annihilated=14 enemy:scguns.bullet.decimated=18 enemy:scguns.bullet.eliminated=9 enemy:scguns.bullet.executed=7 enemy:scguns.bullet.killed=12

## Motivos de decisión (cambios registrados): ENGAGE 1223, FORMATION_HOLD 120, LOW_HEALTH_RETREAT 66, NONE 36, OUT_OF_RANGE 884, SEEK_ENEMY 49

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
