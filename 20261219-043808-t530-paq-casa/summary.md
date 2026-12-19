# Simulación Rally - lote 20261219-043808-t530-paq-casa

Preset `t530-paq-casa` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t530-paq-casa-def | 30 | 50 % ± 0 | 50 % ± 0 | 7.5 ± 0.1 | 79.5 ± 0.2 | 120 ± 0 | 13 ± 4 | 27 ± 7 | 21 % ± 7 | 11.2 ± 0.3 | 5.9 ± 0.1 | 0 |
| t530-paq-casa-paq | 30 | 50 % ± 0 | 50 % ± 0 | 6.8 ± 0.3 | 79.9 ± 0.1 | 120 ± 0 | 9 ± 3 | 37 ± 7 | 13 % ± 6 | 9.7 ± 0.5 | 5.9 ± 0.2 | 0 |
| t530-paq-pelear-def | 30 | 30 % ± 7 | 70 % ± 7 | 0.9 ± 0.2 | 23.5 ± 3.4 | 98 ± 5 | 1628 ± 69 | 186 ± 5 | 89 % ± 2 | 15.4 ± 1.8 | 19.5 ± 1.9 | 0 |
| t530-paq-pelear-paq | 30 | 35 % ± 6 | 65 % ± 6 | 1.0 ± 0.2 | 22.4 ± 2.9 | 99 ± 5 | 1633 ± 63 | 190 ± 5 | 92 % ± 1 | 13.8 ± 1.2 | 20.8 ± 2.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t530-paq-casa-def semilla 73300: sprint → draw (8/80 vivos), normal → draw (8/80 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 91 de 91 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t530-paq-casa-def: enemy:mob=2 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.decimated=3 enemy:scguns.bullet.eliminated=5 enemy:scguns.bullet.executed=2 enemy:scguns.bullet.killed=2
- t530-paq-casa-paq: enemy:mob=25 enemy:scguns.bullet.annihilated=2 enemy:scguns.bullet.decimated=3 enemy:scguns.bullet.eliminated=2 enemy:scguns.bullet.executed=2 enemy:scguns.bullet.killed=3
- t530-paq-pelear-def: enemy:mob=204 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.decimated=3 enemy:scguns.bullet.executed=2 enemy:scguns.bullet.killed=3
- t530-paq-pelear-paq: enemy:mob=202 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.decimated=2 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=3

## Motivos de decisión (cambios registrados): ENGAGE 843, INSTRUCTION 488, LOW_HEALTH_RETREAT 39, NONE 12, ORDER_OVERRIDE 458, OUT_OF_RANGE 227, SEEK_ENEMY 20, STUCK 6, TOO_CLOSE 279

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t530-paq-casa-def: 30/30 corridas llegaron al tope de tiempo
- t530-paq-casa-paq: 30/30 corridas llegaron al tope de tiempo
