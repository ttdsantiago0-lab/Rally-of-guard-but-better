# Simulación Rally - lote 20261222-040924-t625-caido-destino

Preset `t625-caido-destino` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t625-mor | 30 | 50 % ± 0 | 50 % ± 0 | 3.7 ± 0.1 | 8.0 ± 0.0 | 120 ± 0 | 6 ± 2 | 20 ± 4 | 6 % ± 4 | 7.8 ± 0.1 | 5.2 ± 0.7 | 0 |
| t625-mor-v2 | 30 | 50 % ± 0 | 50 % ± 0 | 4.0 ± 0.0 | 7.9 ± 0.1 | 120 ± 0 | 12 ± 3 | 22 ± 5 | 20 % ± 7 | 7.4 ± 0.1 | 4.2 ± 0.5 | 0 |
| t625-mor-v3 | 30 | 50 % ± 0 | 50 % ± 0 | 4.0 ± 0.0 | 8.0 ± 0.0 | 120 ± 0 | 8 ± 2 | 19 ± 4 | 6 % ± 4 | 7.7 ± 0.4 | 4.8 ± 0.7 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t625-mor semilla 31300: sprint → draw (4/8 vivos), normal → draw (4/8 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t625-mor: env:inWall=9

## Motivos de decisión (cambios registrados): INSTRUCTION 364, ORDER_OVERRIDE 364

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t625-mor: 30/30 corridas llegaron al tope de tiempo
- t625-mor-v2: 30/30 corridas llegaron al tope de tiempo
- t625-mor-v3: 30/30 corridas llegaron al tope de tiempo
- MUERTES QUE NO SON DEL ENEMIGO: t625-mor - 100 % de las bajas azules ({env:inWall=9.0})
