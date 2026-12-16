# Simulación Rally - lote 20261216-082333-t530-paq-o1

Preset `t530-paq-o1` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t530-paq-pax48-def | 30 | 97 % ± 3 | 3 % ± 3 | 4.8 ± 0.3 | 0.2 ± 0.2 | 46 ± 1 | 1229 ± 10 | 115 ± 8 | 70 % ± 1 | 45.2 ± 0.6 | 23.9 ± 1.6 | 0 |
| t530-paq-pax48-paq | 30 | 93 % ± 5 | 7 % ± 5 | 4.8 ± 0.3 | 0.9 ± 0.7 | 45 ± 1 | 1209 ± 17 | 126 ± 10 | 69 % ± 1 | 44.6 ± 0.6 | 21.9 ± 1.6 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t530-paq-pax48-def semilla 72300: sprint → blue (3/0 vivos), normal → blue (3/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 57 de 57 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t530-paq-pax48-def: enemy:scguns.bullet.annihilated=21 enemy:scguns.bullet.decimated=17 enemy:scguns.bullet.eliminated=16 enemy:scguns.bullet.executed=20 enemy:scguns.bullet.killed=22
- t530-paq-pax48-paq: enemy:scguns.bullet.annihilated=18 enemy:scguns.bullet.decimated=16 enemy:scguns.bullet.eliminated=25 enemy:scguns.bullet.executed=16 enemy:scguns.bullet.killed=21

## Motivos de decisión (cambios registrados): ENGAGE 2553, LOW_HEALTH_RETREAT 111, NONE 219, OUT_OF_RANGE 2437, SEEK_ENEMY 6

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
