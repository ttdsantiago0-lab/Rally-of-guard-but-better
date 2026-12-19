# Simulación Rally - lote 20261219-033711-t530-paq-casa

Preset `t530-paq-casa` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t530-paq-casa-def | 30 | 50 % ± 0 | 50 % ± 0 | 6.9 ± 0.2 | 79.8 ± 0.1 | 120 ± 0 | 13 ± 3 | 37 ± 6 | 23 % ± 8 | 9.4 ± 0.6 | 5.9 ± 0.2 | 0 |
| t530-paq-casa-paq | 30 | 50 % ± 0 | 50 % ± 0 | 7.1 ± 0.2 | 79.5 ± 0.1 | 120 ± 0 | 19 ± 4 | 47 ± 9 | 42 % ± 9 | 10.0 ± 0.5 | 6.6 ± 0.5 | 0 |
| t530-paq-pelear-def | 30 | 27 % ± 5 | 73 % ± 5 | 0.8 ± 0.2 | 31.3 ± 3.4 | 95 ± 6 | 1451 ± 74 | 190 ± 4 | 91 % ± 2 | 13.7 ± 1.4 | 19.4 ± 2.1 | 0 |
| t530-paq-pelear-paq | 30 | 28 % ± 6 | 72 % ± 6 | 0.8 ± 0.2 | 29.0 ± 3.3 | 94 ± 5 | 1504 ± 70 | 190 ± 5 | 91 % ± 2 | 14.7 ± 1.6 | 16.2 ± 1.9 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t530-paq-casa-def semilla 72300: sprint → draw (7/80 vivos), normal → draw (6/80 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t530-paq-casa-def: enemy:mob=25 enemy:scguns.bullet.annihilated=2 enemy:scguns.bullet.decimated=5 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.killed=1
- t530-paq-casa-paq: enemy:mob=16 enemy:scguns.bullet.annihilated=2 enemy:scguns.bullet.decimated=4 enemy:scguns.bullet.eliminated=4 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=1
- t530-paq-pelear-def: enemy:mob=208 enemy:scguns.bullet.annihilated=2 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.eliminated=2 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=1
- t530-paq-pelear-paq: enemy:mob=205 enemy:scguns.bullet.annihilated=2 enemy:scguns.bullet.decimated=3 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.executed=6

## Motivos de decisión (cambios registrados): ENGAGE 831, INSTRUCTION 488, LOW_HEALTH_RETREAT 28, NONE 9, ORDER_OVERRIDE 461, OUT_OF_RANGE 229, SEEK_ENEMY 19, STUCK 6, TOO_CLOSE 247

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t530-paq-casa-def: 30/30 corridas llegaron al tope de tiempo
- t530-paq-casa-paq: 30/30 corridas llegaron al tope de tiempo
- t530-paq-pelear-def: 16/30 corridas llegaron al tope de tiempo
