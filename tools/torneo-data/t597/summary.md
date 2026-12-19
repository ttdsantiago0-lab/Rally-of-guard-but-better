# Simulación Rally - lote 20261219-051833-t597-causa

Preset `t597-causa` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t597-casa-def | 30 | 50 % ± 0 | 50 % ± 0 | 6.8 ± 0.2 | 79.7 ± 0.1 | 120 ± 0 | 15 ± 3 | 41 ± 8 | 22 % ± 7 | 9.3 ± 0.6 | 6.8 ± 0.5 | 0 |
| t597-casa-offlw | 30 | 50 % ± 0 | 50 % ± 0 | 5.5 ± 0.2 | 79.8 ± 0.1 | 120 ± 0 | 26 ± 3 | 77 ± 7 | 50 % ± 9 | 5.9 ± 0.2 | 7.0 ± 0.4 | 0 |
| t597-casa-offwh | 30 | 50 % ± 0 | 50 % ± 0 | 7.0 ± 0.2 | 79.9 ± 0.1 | 120 ± 0 | 6 ± 2 | 33 ± 7 | 10 % ± 6 | 9.7 ± 0.6 | 6.8 ± 0.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t597-casa-def semilla 72300: sprint → draw (5/78 vivos), normal → draw (6/80 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t597-casa-def: enemy:mob=28 enemy:scguns.bullet.annihilated=2 enemy:scguns.bullet.decimated=2 enemy:scguns.bullet.eliminated=4 enemy:scguns.bullet.killed=1
- t597-casa-offlw: enemy:mob=69 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.eliminated=3 enemy:scguns.bullet.executed=3
- t597-casa-offwh: enemy:mob=23 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.eliminated=3 enemy:scguns.bullet.executed=2

## Motivos de decisión (cambios registrados): INSTRUCTION 728, ORDER_OVERRIDE 697

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t597-casa-def: 30/30 corridas llegaron al tope de tiempo
- t597-casa-offlw: 30/30 corridas llegaron al tope de tiempo
- t597-casa-offwh: 30/30 corridas llegaron al tope de tiempo
