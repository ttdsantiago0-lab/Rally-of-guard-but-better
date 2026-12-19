# Simulación Rally - lote 20261219-033727-t530-paq-o1

Preset `t530-paq-o1` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t530-paq-pax48-def | 30 | 93 % ± 5 | 7 % ± 5 | 4.8 ± 0.4 | 0.5 ± 0.5 | 47 ± 2 | 1235 ± 11 | 124 ± 10 | 70 % ± 1 | 44.8 ± 0.5 | 25.5 ± 1.5 | 0 |
| t530-paq-pax48-paq | 30 | 100 % ± 0 | 0 % ± 0 | 5.0 ± 0.3 | 0.0 ± 0.0 | 45 ± 1 | 1247 ± 9 | 121 ± 9 | 70 % ± 1 | 44.5 ± 0.5 | 23.1 ± 1.9 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t530-paq-pax48-def semilla 72300: sprint → blue (7/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 58 de 58 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t530-paq-pax48-def: enemy:scguns.bullet.annihilated=16 enemy:scguns.bullet.decimated=24 enemy:scguns.bullet.eliminated=18 enemy:scguns.bullet.executed=20 enemy:scguns.bullet.killed=17
- t530-paq-pax48-paq: enemy:scguns.bullet.annihilated=18 enemy:scguns.bullet.decimated=18 enemy:scguns.bullet.eliminated=12 enemy:scguns.bullet.executed=22 enemy:scguns.bullet.killed=20

## Motivos de decisión (cambios registrados): ENGAGE 2563, LOW_HEALTH_RETREAT 106, NONE 188, OUT_OF_RANGE 2436, SEEK_ENEMY 8

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
