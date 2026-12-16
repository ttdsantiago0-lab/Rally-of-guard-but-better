# Simulación Rally - lote 20261216-054855-t510-cadena-fresh

Preset `t510-cadena-fresh` · velocidad `sprint` · 241 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t510-calma-16-def | 30 | 100 % ± 0 | 0 % ± 0 | 16.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 6.8 ± 0.0 | 0 |
| t510-calma-16-fresh | 30 | 100 % ± 0 | 0 % ± 0 | 16.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 6.9 ± 0.0 | 0 |
| t510-calma-64-def | 30 | 100 % ± 0 | 0 % ± 0 | 64.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 7.1 ± 0.0 | 0 |
| t510-calma-64-fresh | 30 | 100 % ± 0 | 0 % ± 0 | 64.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 7.3 ± 0.0 | 0 |
| t510-pelea-16-def | 30 | 50 % ± 0 | 50 % ± 0 | 16.0 ± 0.0 | 7.9 ± 1.0 | 120 ± 0 | 6157 ± 64 | 27 ± 2 | 85 % ± 0 | 15.6 ± 0.3 | 10.6 ± 0.1 | 0 |
| t510-pelea-16-fresh | 30 | 50 % ± 0 | 50 % ± 0 | 16.0 ± 0.0 | 10.4 ± 1.1 | 120 ± 0 | 6769 ± 79 | 44 ± 4 | 87 % ± 0 | 13.2 ± 0.6 | 9.5 ± 0.1 | 0 |
| t510-pelea-64-def | 30 | 50 % ± 0 | 50 % ± 0 | 64.0 ± 0.0 | 35.1 ± 2.6 | 120 ± 0 | 15136 ± 184 | 5 ± 3 | 87 % ± 0 | 25.3 ± 0.4 | 8.5 ± 0.1 | 0 |
| t510-pelea-64-fresh | 30 | 50 % ± 0 | 50 % ± 0 | 64.0 ± 0.0 | 27.5 ± 3.3 | 120 ± 0 | 13557 ± 379 | 1 ± 1 | 88 % ± 0 | 27.2 ± 0.6 | 9.6 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t510-calma-16-def semilla 68100: sprint → blue (16/0 vivos), normal → blue (16/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 240 de 240 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t510-pelea-16-fresh: enemy:mob=1

## Motivos de decisión (cambios registrados): ENGAGE 46671, FORMATION_HOLD 56845, INSTRUCTION 96355, LOW_HEALTH_RETREAT 3, OUT_OF_RANGE 159, SEEK_ENEMY 19352, STUCK 5, TOO_CLOSE 93

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t510-calma-16-def: 30/30 corridas llegaron al tope de tiempo
- t510-calma-16-fresh: 30/30 corridas llegaron al tope de tiempo
- t510-calma-64-def: 30/30 corridas llegaron al tope de tiempo
- t510-calma-64-fresh: 30/30 corridas llegaron al tope de tiempo
- t510-pelea-16-def: 30/30 corridas llegaron al tope de tiempo
- t510-pelea-16-fresh: 30/30 corridas llegaron al tope de tiempo
- t510-pelea-64-def: 30/30 corridas llegaron al tope de tiempo
- t510-pelea-64-fresh: 30/30 corridas llegaron al tope de tiempo
