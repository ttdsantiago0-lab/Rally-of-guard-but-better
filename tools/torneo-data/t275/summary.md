# Simulación Rally - lote 20261129-075449-t275-o8-2lote

Preset `t275-o8-2lote` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t275-900-mixto | 30 | 52 % ± 2 | 48 % ± 2 | 80.2 ± 8.9 | 85.8 ± 9.2 | 179 ± 1 | 9567 ± 166 | 9713 ± 175 | 65 % ± 1 | 39.7 ± 0.8 | 25.7 ± 0.3 | 0 |
| t275-1000-mixto | 30 | 50 % ± 0 | 50 % ± 0 | 102.2 ± 9.1 | 107.3 ± 9.0 | 180 ± 0 | 10386 ± 192 | 10471 ± 177 | 63 % ± 0 | 38.9 ± 0.4 | 26.6 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t275-900-mixto semilla 27500: sprint → blue (128/0 vivos), normal → draw (110/94 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 60 de 60 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t275-900-mixto: enemy:arrow=10349 enemy:mob=745
- t275-1000-mixto: enemy:arrow=11183 enemy:mob=752

## Motivos de decisión (cambios registrados): COUNTERATTACK 1, ENGAGE 105547, LOW_HEALTH_RETREAT 30138, MORALE_SHAKEN 39424, MORALE_WAVERING 21086, NONE 24348, ORDER_OVERRIDE 3949, OUT_OF_RANGE 48211, RALLIED 59, REFUSE_ATTACK 10831, ROUTED_FLEE 27994, SEEK_ENEMY 7164, STUCK 57, TOO_CLOSE 11, UNIT_BROKEN 10475

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t275-900-mixto: 29/30 corridas llegaron al tope de tiempo
- t275-1000-mixto: 30/30 corridas llegaron al tope de tiempo
- t275-900-mixto: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
