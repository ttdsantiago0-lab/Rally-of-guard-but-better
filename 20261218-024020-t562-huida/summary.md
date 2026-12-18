# Simulación Rally - lote 20261218-024020-t562-huida

Preset `t562-huida` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t562-pelea-128-rf | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 66.3 ± 6.2 | 120 ± 0 | 18991 ± 128 | 3 ± 1 | 89 % ± 0 | 27.4 ± 0.1 | 10.1 ± 0.0 | 0 |
| t562-pelea-128-flee | 30 | 50 % ± 0 | 50 % ± 0 | 127.9 ± 0.0 | 59.3 ± 5.0 | 120 ± 0 | 15363 ± 122 | 19 ± 2 | 89 % ± 0 | 28.9 ± 0.2 | 10.5 ± 0.0 | 0 |
| t562-pelea-128-fleeDeaf | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 61.3 ± 5.0 | 120 ± 0 | 15030 ± 228 | 20 ± 1 | 89 % ± 0 | 29.5 ± 0.9 | 10.5 ± 0.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t562-pelea-128-rf semilla 79700: sprint → draw (128/57 vivos), normal → draw (128/96 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t562-pelea-128-flee: enemy:mob=1

## Motivos de decisión (cambios registrados): ENGAGE 65868, FORMATION_HOLD 66363, INSTRUCTION 104346, LOW_HEALTH_RETREAT 11, ORDER_OVERRIDE 7680, OUT_OF_RANGE 1290, SEEK_ENEMY 40855, STUCK 3, TOO_CLOSE 54

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t562-pelea-128-rf: 30/30 corridas llegaron al tope de tiempo
- t562-pelea-128-flee: 30/30 corridas llegaron al tope de tiempo
- t562-pelea-128-fleeDeaf: 30/30 corridas llegaron al tope de tiempo
