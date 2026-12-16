# Simulación Rally - lote 20261216-203234-t546-huecos-pelea128

Preset `t546-huecos-pelea128` · velocidad `sprint` · 151 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t546-pelea-128-base | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 62.8 ± 6.6 | 120 ± 0 | 15622 ± 288 | 0 ± 0 | 89 % ± 0 | 31.3 ± 0.3 | 10.9 ± 0.1 | 0 |
| t546-pelea-128-centro | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 57.5 ± 6.3 | 120 ± 0 | 18453 ± 321 | 3 ± 1 | 89 % ± 0 | 28.2 ± 0.3 | 10.0 ± 0.0 | 0 |
| t546-pelea-128-plan | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 71.3 ± 6.2 | 120 ± 0 | 15532 ± 303 | 0 ± 0 | 88 % ± 0 | 31.1 ± 0.3 | 10.8 ± 0.1 | 0 |
| t546-pelea-128-near | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 70.1 ± 6.3 | 120 ± 0 | 15024 ± 196 | 0 ± 0 | 88 % ± 0 | 32.0 ± 0.2 | 11.3 ± 0.1 | 0 |
| t546-pelea-128-centro-near | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 70.4 ± 4.8 | 120 ± 0 | 18362 ± 378 | 6 ± 1 | 89 % ± 0 | 28.4 ± 0.3 | 10.0 ± 0.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t546-pelea-128-base semilla 75700: sprint → draw (128/14 vivos), normal → draw (128/67 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 150 de 150 corridas ✓

## Motivos de decisión (cambios registrados): ENGAGE 136670, FORMATION_HOLD 184220, INSTRUCTION 250457, LOW_HEALTH_RETREAT 1, OUT_OF_RANGE 1987, SEEK_ENEMY 66499, STUCK 9, TOO_CLOSE 4

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t546-pelea-128-base: 30/30 corridas llegaron al tope de tiempo
- t546-pelea-128-centro: 30/30 corridas llegaron al tope de tiempo
- t546-pelea-128-plan: 30/30 corridas llegaron al tope de tiempo
- t546-pelea-128-near: 30/30 corridas llegaron al tope de tiempo
- t546-pelea-128-centro-near: 30/30 corridas llegaron al tope de tiempo
