# Simulación Rally - lote 20261221-203743-t622-caido-puerta

Preset `t622-caido-puerta` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t622-util | 30 | 50 % ± 0 | 50 % ± 0 | 4.0 ± 0.0 | 8.0 ± 0.0 | 120 ± 0 | 6 ± 1 | 14 ± 3 | 7 % ± 5 | 7.7 ± 0.1 | 4.5 ± 0.5 | 0 |
| t622-mor | 30 | 50 % ± 0 | 50 % ± 0 | 3.9 ± 0.1 | 8.0 ± 0.0 | 120 ± 0 | 10 ± 2 | 26 ± 5 | 13 % ± 6 | 8.3 ± 0.4 | 7.1 ± 1.0 | 0 |
| t622-mor-gap | 30 | 50 % ± 0 | 50 % ± 0 | 3.6 ± 0.1 | 7.6 ± 0.1 | 120 ± 0 | 38 ± 3 | 93 ± 4 | 59 % ± 9 | 7.3 ± 0.2 | 8.0 ± 0.8 | 0 |
| t622-mor-v2 | 30 | 50 % ± 0 | 50 % ± 0 | 4.0 ± 0.0 | 8.0 ± 0.0 | 120 ± 0 | 7 ± 2 | 19 ± 3 | 3 % ± 3 | 7.7 ± 0.3 | 5.2 ± 0.6 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t622-util semilla 31300: sprint → draw (4/8 vivos), normal → draw (4/8 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t622-mor: env:inWall=4
- t622-mor-gap: env:inWall=11

## Motivos de decisión (cambios registrados): INSTRUCTION 484, ORDER_OVERRIDE 484

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t622-util: 30/30 corridas llegaron al tope de tiempo
- t622-mor: 30/30 corridas llegaron al tope de tiempo
- t622-mor-gap: 30/30 corridas llegaron al tope de tiempo
- t622-mor-v2: 30/30 corridas llegaron al tope de tiempo
- MUERTES QUE NO SON DEL ENEMIGO: t622-mor - 100 % de las bajas azules ({env:inWall=4.0})
- MUERTES QUE NO SON DEL ENEMIGO: t622-mor-gap - 100 % de las bajas azules ({env:inWall=11.0})
