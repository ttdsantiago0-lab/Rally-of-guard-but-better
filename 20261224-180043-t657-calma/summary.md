# Simulación Rally - lote 20261224-180043-t657-calma

Preset `t657-calma` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t657-mor-v2 | 30 | 50 % ± 0 | 50 % ± 0 | 4.0 ± 0.0 | 7.9 ± 0.0 | 120 ± 0 | 7 ± 2 | 23 ± 4 | 13 % ± 6 | 7.8 ± 0.1 | 5.0 ± 0.6 | 0 |
| t657-mor-c12 | 30 | 50 % ± 0 | 50 % ± 0 | 4.0 ± 0.0 | 8.0 ± 0.0 | 120 ± 0 | 6 ± 1 | 17 ± 3 | 3 % ± 3 | 7.5 ± 0.1 | 4.3 ± 0.5 | 0 |
| t657-mor-v2-4m | 30 | 50 % ± 0 | 50 % ± 0 | 4.0 ± 0.0 | 8.0 ± 0.0 | 240 ± 0 | 13 ± 3 | 30 ± 6 | 17 % ± 7 | 6.2 ± 0.2 | 5.3 ± 0.6 | 0 |
| t657-mor-c12-4m | 30 | 50 % ± 0 | 50 % ± 0 | 4.0 ± 0.0 | 8.0 ± 0.0 | 240 ± 0 | 6 ± 1 | 19 ± 3 | 8 % ± 5 | 6.1 ± 0.2 | 5.2 ± 0.6 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t657-mor-v2 semilla 31300: sprint → draw (4/8 vivos), normal → draw (4/8 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Motivos de decisión (cambios registrados): INSTRUCTION 484, ORDER_OVERRIDE 484

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t657-mor-v2: 30/30 corridas llegaron al tope de tiempo
- t657-mor-c12: 30/30 corridas llegaron al tope de tiempo
- t657-mor-v2-4m: 30/30 corridas llegaron al tope de tiempo
- t657-mor-c12-4m: 30/30 corridas llegaron al tope de tiempo
