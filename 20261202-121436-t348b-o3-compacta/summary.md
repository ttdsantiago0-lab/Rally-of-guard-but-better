# Simulación Rally - lote 20261202-121436-t348b-o3-compacta

Preset `t348b-o3-compacta` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t348b-casa | 30 | 50 % ± 0 | 50 % ± 0 | 5.6 ± 0.2 | 79.6 ± 0.2 | 120 ± 0 | 34 ± 5 | 72 ± 6 | 53 % ± 9 | 5.9 ± 0.1 | 7.7 ± 0.7 | 0 |
| t348b-casa-compacta | 30 | 50 % ± 0 | 50 % ± 0 | 5.5 ± 0.2 | 79.4 ± 0.2 | 120 ± 0 | 36 ± 7 | 83 ± 10 | 43 % ± 9 | 4.8 ± 0.1 | 5.4 ± 0.9 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t348b-casa semilla 35300: sprint → draw (4/80 vivos), normal → draw (6/80 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 60 de 60 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t348b-casa: enemy:mob=61 enemy:scguns.bullet.annihilated=4 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.executed=2 enemy:scguns.bullet.killed=3
- t348b-casa-compacta: enemy:mob=64 enemy:scguns.bullet.annihilated=3 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=5

## Motivos de decisión (cambios registrados): INSTRUCTION 488, ORDER_OVERRIDE 488

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t348b-casa: 30/30 corridas llegaron al tope de tiempo
- t348b-casa-compacta: 30/30 corridas llegaron al tope de tiempo
