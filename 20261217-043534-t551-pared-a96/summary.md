# Simulación Rally - lote 20261217-043534-t551-pared-a96

Preset `t551-pared-a96` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t551-calma-256-a96 | 30 | 100 % ± 0 | 0 % ± 0 | 256.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 12.3 ± 0.0 | 0 |
| t551-pelea-128-a96 | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 67.4 ± 5.4 | 120 ± 0 | 18296 ± 325 | 3 ± 1 | 88 % ± 0 | 28.1 ± 0.3 | 10.0 ± 0.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t551-calma-256-a96 semilla 76900: sprint → blue (256/0 vivos), normal → blue (256/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 60 de 60 corridas ✓

## Motivos de decisión (cambios registrados): ENGAGE 30042, FORMATION_HOLD 131056, INSTRUCTION 151302, LOW_HEALTH_RETREAT 2, OUT_OF_RANGE 378, SEEK_ENEMY 14026, STUCK 68, TOO_CLOSE 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t551-calma-256-a96: 30/30 corridas llegaron al tope de tiempo
- t551-pelea-128-a96: 30/30 corridas llegaron al tope de tiempo
