# Simulación Rally - lote 20261218-172951-t566-huir

Preset `t566-huir` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t566-pelea-128-rf | 30 | 52 % ± 2 | 48 % ± 2 | 128.0 ± 0.0 | 72.4 ± 6.4 | 120 ± 0 | 16925 ± 103 | 0 ± 0 | 84 % ± 0 | 32.6 ± 0.1 | 8.8 ± 0.0 | 0 |
| t566-pelea-128-flee | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 57.4 ± 4.8 | 120 ± 0 | 15636 ± 120 | 15 ± 1 | 84 % ± 0 | 31.7 ± 0.1 | 9.4 ± 0.0 | 0 |
| t566-pelea-128-huir | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 57.4 ± 5.8 | 120 ± 0 | 15575 ± 150 | 16 ± 1 | 84 % ± 0 | 31.8 ± 0.1 | 9.4 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t566-pelea-128-rf semilla 80500: sprint → draw (128/96 vivos), normal → draw (128/57 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t566-pelea-128-huir: enemy:mob=1

## Motivos de decisión (cambios registrados): ENGAGE 53034, FORMATION_HOLD 62632, INSTRUCTION 105470, LOW_HEALTH_RETREAT 3, ORDER_OVERRIDE 7676, OUT_OF_RANGE 1034, SEEK_ENEMY 26753, STUCK 3, TOO_CLOSE 42

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t566-pelea-128-rf: 30/30 corridas llegaron al tope de tiempo
- t566-pelea-128-flee: 30/30 corridas llegaron al tope de tiempo
- t566-pelea-128-huir: 30/30 corridas llegaron al tope de tiempo
