# Simulación Rally - lote 20261218-031000-t562-huida

Preset `t562-huida` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t562-pelea-128-rf | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 59.6 ± 6.6 | 120 ± 0 | 18839 ± 230 | 4 ± 1 | 89 % ± 0 | 27.6 ± 0.2 | 10.1 ± 0.0 | 0 |
| t562-pelea-128-flee | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 54.3 ± 5.7 | 120 ± 0 | 15420 ± 132 | 18 ± 1 | 89 % ± 0 | 28.6 ± 0.2 | 10.5 ± 0.0 | 0 |
| t562-pelea-128-fleeDeaf | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 64.6 ± 4.7 | 120 ± 0 | 15210 ± 117 | 19 ± 1 | 89 % ± 0 | 28.6 ± 0.1 | 10.4 ± 0.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t562-pelea-128-rf semilla 79800: sprint → draw (128/53 vivos), normal → draw (128/16 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Motivos de decisión (cambios registrados): ENGAGE 65467, FORMATION_HOLD 68564, INSTRUCTION 104369, LOW_HEALTH_RETREAT 9, ORDER_OVERRIDE 7680, OUT_OF_RANGE 1299, SEEK_ENEMY 38252, STUCK 1, TOO_CLOSE 54

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t562-pelea-128-rf: 30/30 corridas llegaron al tope de tiempo
- t562-pelea-128-flee: 30/30 corridas llegaron al tope de tiempo
- t562-pelea-128-fleeDeaf: 30/30 corridas llegaron al tope de tiempo
