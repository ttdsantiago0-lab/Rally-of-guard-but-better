# Simulación Rally - lote 20261222-042047-t626-caido-objetivo

Preset `t626-caido-objetivo` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t626-mor | 30 | 50 % ± 0 | 50 % ± 0 | 3.8 ± 0.1 | 8.0 ± 0.0 | 120 ± 0 | 8 ± 2 | 17 ± 4 | 10 % ± 6 | 7.7 ± 0.2 | 4.2 ± 0.6 | 0 |
| t626-mor-v2 | 30 | 50 % ± 0 | 50 % ± 0 | 4.0 ± 0.0 | 7.9 ± 0.0 | 120 ± 0 | 9 ± 2 | 20 ± 4 | 10 % ± 6 | 7.9 ± 0.2 | 5.2 ± 0.8 | 0 |
| t626-mor-v4 | 30 | 50 % ± 0 | 50 % ± 0 | 4.0 ± 0.0 | 8.0 ± 0.0 | 120 ± 0 | 7 ± 1 | 23 ± 4 | 13 % ± 6 | 7.6 ± 0.2 | 5.0 ± 0.7 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t626-mor semilla 31300: sprint → draw (4/8 vivos), normal → draw (4/8 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t626-mor: env:inWall=6

## Motivos de decisión (cambios registrados): INSTRUCTION 364, ORDER_OVERRIDE 364

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t626-mor: 30/30 corridas llegaron al tope de tiempo
- t626-mor-v2: 30/30 corridas llegaron al tope de tiempo
- t626-mor-v4: 30/30 corridas llegaron al tope de tiempo
- MUERTES QUE NO SON DEL ENEMIGO: t626-mor - 100 % de las bajas azules ({env:inWall=6.0})
