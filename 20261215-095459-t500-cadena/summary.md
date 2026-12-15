# Simulación Rally - lote 20261215-095459-t500-cadena

Preset `t500-cadena` · velocidad `sprint` · 81 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t500-calma-16 | 20 | 100 % ± 0 | 0 % ± 0 | 16.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 6.8 ± 0.1 | 0 |
| t500-calma-64 | 20 | 100 % ± 0 | 0 % ± 0 | 64.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 7.1 ± 0.0 | 0 |
| t500-pelea-16 | 20 | 50 % ± 0 | 50 % ± 0 | 16.0 ± 0.0 | 9.1 ± 1.4 | 120 ± 0 | 6306 ± 59 | 30 ± 3 | 84 % ± 0 | 15.3 ± 0.2 | 10.9 ± 0.1 | 0 |
| t500-pelea-64 | 20 | 50 % ± 0 | 50 % ± 0 | 63.9 ± 0.1 | 33.0 ± 3.6 | 120 ± 0 | 14767 ± 269 | 5 ± 2 | 87 % ± 0 | 26.2 ± 0.5 | 8.5 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t500-calma-16 semilla 62700: sprint → blue (16/0 vivos), normal → blue (16/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 80 de 80 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t500-pelea-64: enemy:mob=1

## Motivos de decisión (cambios registrados): ENGAGE 14730, FORMATION_HOLD 7745, INSTRUCTION 22350, OUT_OF_RANGE 9, SEEK_ENEMY 5950, STUCK 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t500-calma-16: 20/20 corridas llegaron al tope de tiempo
- t500-calma-64: 20/20 corridas llegaron al tope de tiempo
- t500-pelea-16: 20/20 corridas llegaron al tope de tiempo
- t500-pelea-64: 20/20 corridas llegaron al tope de tiempo
