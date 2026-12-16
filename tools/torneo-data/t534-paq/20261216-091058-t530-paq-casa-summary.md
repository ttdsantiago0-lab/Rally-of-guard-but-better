# Simulación Rally - lote 20261216-091058-t530-paq-casa

Preset `t530-paq-casa` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t530-paq-casa-def | 30 | 50 % ± 0 | 50 % ± 0 | 5.4 ± 0.2 | 79.5 ± 0.2 | 120 ± 0 | 34 ± 4 | 80 ± 5 | 57 % ± 9 | 5.7 ± 0.1 | 7.0 ± 0.4 | 0 |
| t530-paq-casa-paq | 30 | 50 % ± 0 | 50 % ± 0 | 5.4 ± 0.2 | 79.8 ± 0.1 | 120 ± 0 | 26 ± 3 | 79 ± 6 | 57 % ± 9 | 5.7 ± 0.1 | 7.8 ± 0.5 | 0 |
| t530-paq-pelear-def | 30 | 40 % ± 7 | 60 % ± 7 | 1.1 ± 0.2 | 22.3 ± 3.4 | 98 ± 5 | 1676 ± 67 | 185 ± 4 | 90 % ± 2 | 16.5 ± 1.7 | 22.2 ± 1.9 | 0 |
| t530-paq-pelear-paq | 30 | 32 % ± 6 | 68 % ± 6 | 1.1 ± 0.2 | 29.0 ± 3.3 | 95 ± 6 | 1498 ± 65 | 192 ± 5 | 89 % ± 2 | 15.2 ± 1.6 | 24.5 ± 2.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t530-paq-casa-def semilla 73300: sprint → draw (5/80 vivos), normal → draw (5/79 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 94 de 94 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t530-paq-casa-def: enemy:mob=70 enemy:scguns.bullet.annihilated=3 enemy:scguns.bullet.decimated=2 enemy:scguns.bullet.eliminated=2 enemy:scguns.bullet.executed=2
- t530-paq-casa-paq: enemy:mob=67 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.eliminated=4 enemy:scguns.bullet.executed=5
- t530-paq-pelear-def: enemy:mob=206 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.killed=1
- t530-paq-pelear-paq: enemy:mob=202 enemy:scguns.bullet.eliminated=5 enemy:scguns.bullet.killed=1

## Motivos de decisión (cambios registrados): ENGAGE 811, INSTRUCTION 488, LOW_HEALTH_RETREAT 27, NONE 16, ORDER_OVERRIDE 488, OUT_OF_RANGE 264, SEEK_ENEMY 33, STUCK 11, TOO_CLOSE 226

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t530-paq-casa-def: 30/30 corridas llegaron al tope de tiempo
- t530-paq-casa-paq: 30/30 corridas llegaron al tope de tiempo
