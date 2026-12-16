# Simulación Rally - lote 20261216-091115-t530-paq-o1

Preset `t530-paq-o1` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t530-paq-pax48-def | 30 | 93 % ± 5 | 7 % ± 5 | 4.5 ± 0.4 | 0.4 ± 0.3 | 46 ± 1 | 1241 ± 9 | 131 ± 10 | 71 % ± 1 | 43.3 ± 0.4 | 22.5 ± 1.9 | 0 |
| t530-paq-pax48-paq | 30 | 100 % ± 0 | 0 % ± 0 | 5.6 ± 0.3 | 0.0 ± 0.0 | 46 ± 1 | 1261 ± 6 | 93 ± 9 | 69 % ± 1 | 44.8 ± 0.6 | 20.5 ± 1.8 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t530-paq-pax48-def semilla 73300: sprint → blue (4/0 vivos), normal → blue (6/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 58 de 58 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t530-paq-pax48-def: enemy:scguns.bullet.annihilated=21 enemy:scguns.bullet.decimated=23 enemy:scguns.bullet.eliminated=18 enemy:scguns.bullet.executed=22 enemy:scguns.bullet.killed=21
- t530-paq-pax48-paq: enemy:scguns.bullet.annihilated=12 enemy:scguns.bullet.decimated=12 enemy:scguns.bullet.eliminated=19 enemy:scguns.bullet.executed=12 enemy:scguns.bullet.killed=16

## Motivos de decisión (cambios registrados): ENGAGE 2759, LOW_HEALTH_RETREAT 105, NONE 199, OUT_OF_RANGE 2606, SEEK_ENEMY 7

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
