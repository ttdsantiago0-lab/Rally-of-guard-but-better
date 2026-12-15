# Simulación Rally - lote 20261215-150446-t509-paq-aldea

Preset `t509-paq-aldea` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t509-paq-aldea-def | 30 | 87 % ± 4 | 13 % ± 4 | 6.6 ± 0.2 | 0.9 ± 0.3 | 103 ± 9 | 308 ± 8 | 94 ± 6 | 11 % ± 1 | 33.2 ± 0.8 | 23.7 ± 0.6 | 0 |
| t509-paq-aldea-paq | 30 | 100 % ± 0 | 0 % ± 0 | 6.7 ± 0.2 | 0.0 ± 0.0 | 61 ± 2 | 334 ± 5 | 94 ± 5 | 19 % ± 1 | 27.1 ± 0.3 | 22.2 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t509-paq-aldea-def semilla 66900: sprint → blue (7/0 vivos), normal → blue (7/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 60 de 60 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t509-paq-aldea-def: enemy:scguns.bullet.annihilated=5 enemy:scguns.bullet.decimated=8 enemy:scguns.bullet.eliminated=4 enemy:scguns.bullet.executed=11 enemy:scguns.bullet.killed=14
- t509-paq-aldea-paq: enemy:scguns.bullet.annihilated=6 enemy:scguns.bullet.decimated=10 enemy:scguns.bullet.eliminated=7 enemy:scguns.bullet.executed=8 enemy:scguns.bullet.killed=8

## Motivos de decisión (cambios registrados): ENGAGE 1469, FORMATION_HOLD 1, LOW_HEALTH_RETREAT 144, NONE 75, OUT_OF_RANGE 919, SEEK_ENEMY 193, STUCK 133, TOO_CLOSE 93

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
