# Simulación Rally - lote 20261216-203235-t546-huecos-calma128

Preset `t546-huecos-calma128` · velocidad `sprint` · 151 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t546-calma-128-base | 30 | 100 % ± 0 | 0 % ± 0 | 128.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 9.1 ± 0.0 | 0 |
| t546-calma-128-centro | 30 | 100 % ± 0 | 0 % ± 0 | 128.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 8.8 ± 0.0 | 0 |
| t546-calma-128-plan | 30 | 100 % ± 0 | 0 % ± 0 | 128.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 9.1 ± 0.0 | 0 |
| t546-calma-128-near | 30 | 100 % ± 0 | 0 % ± 0 | 128.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 9.3 ± 0.0 | 0 |
| t546-calma-128-centro-near | 30 | 100 % ± 0 | 0 % ± 0 | 128.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 8.8 ± 0.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t546-calma-128-base semilla 75700: sprint → blue (128/0 vivos), normal → blue (128/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 150 de 150 corridas ✓

## Motivos de decisión (cambios registrados): FORMATION_HOLD 270659, INSTRUCTION 270742, STUCK 33

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t546-calma-128-base: 30/30 corridas llegaron al tope de tiempo
- t546-calma-128-centro: 30/30 corridas llegaron al tope de tiempo
- t546-calma-128-plan: 30/30 corridas llegaron al tope de tiempo
- t546-calma-128-near: 30/30 corridas llegaron al tope de tiempo
- t546-calma-128-centro-near: 30/30 corridas llegaron al tope de tiempo
