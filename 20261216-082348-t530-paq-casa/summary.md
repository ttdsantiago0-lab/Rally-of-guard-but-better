# Simulación Rally - lote 20261216-082348-t530-paq-casa

Preset `t530-paq-casa` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t530-paq-casa-def | 30 | 50 % ± 0 | 50 % ± 0 | 5.4 ± 0.2 | 79.8 ± 0.1 | 120 ± 0 | 35 ± 4 | 82 ± 7 | 62 % ± 9 | 5.8 ± 0.1 | 7.4 ± 0.5 | 0 |
| t530-paq-casa-paq | 30 | 50 % ± 0 | 50 % ± 0 | 5.5 ± 0.2 | 79.9 ± 0.0 | 120 ± 0 | 23 ± 3 | 78 ± 8 | 46 % ± 9 | 6.0 ± 0.2 | 7.3 ± 0.5 | 0 |
| t530-paq-pelear-def | 30 | 28 % ± 6 | 72 % ± 6 | 0.9 ± 0.2 | 29.8 ± 3.3 | 96 ± 5 | 1510 ± 71 | 194 ± 6 | 89 % ± 2 | 15.6 ± 1.7 | 19.2 ± 2.0 | 0 |
| t530-paq-pelear-paq | 30 | 30 % ± 6 | 70 % ± 6 | 0.9 ± 0.2 | 27.6 ± 3.4 | 94 ± 5 | 1531 ± 66 | 190 ± 5 | 88 % ± 2 | 16.7 ± 2.1 | 23.5 ± 2.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t530-paq-casa-def semilla 72300: sprint → draw (6/80 vivos), normal → draw (5/80 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t530-paq-casa-def: enemy:mob=69 enemy:scguns.bullet.annihilated=2 enemy:scguns.bullet.decimated=2 enemy:scguns.bullet.eliminated=2 enemy:scguns.bullet.executed=2 enemy:scguns.bullet.killed=2
- t530-paq-casa-paq: enemy:mob=65 enemy:scguns.bullet.annihilated=5 enemy:scguns.bullet.eliminated=3 enemy:scguns.bullet.killed=1
- t530-paq-pelear-def: enemy:mob=199 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.eliminated=4 enemy:scguns.bullet.executed=2 enemy:scguns.bullet.killed=7
- t530-paq-pelear-paq: enemy:mob=202 enemy:scguns.bullet.annihilated=4 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.eliminated=3 enemy:scguns.bullet.killed=2

## Motivos de decisión (cambios registrados): ENGAGE 831, INSTRUCTION 488, LOW_HEALTH_RETREAT 34, NONE 13, ORDER_OVERRIDE 488, OUT_OF_RANGE 237, SEEK_ENEMY 25, STUCK 7, TOO_CLOSE 269

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t530-paq-casa-def: 30/30 corridas llegaron al tope de tiempo
- t530-paq-casa-paq: 30/30 corridas llegaron al tope de tiempo
