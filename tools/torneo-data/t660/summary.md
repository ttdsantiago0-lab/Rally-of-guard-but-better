# Simulación Rally - lote 20261226-021210-t660-calma-fin

Preset `t660-calma-fin` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t660-r3-v2 | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 7 ± 0 | 80 ± 1 | 3 ± 1 | 94 % ± 1 | 12.7 ± 0.3 | 5.3 ± 0.3 | 0 |
| t660-r3-c12 | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 7 ± 0 | 80 ± 1 | 3 ± 1 | 96 % ± 1 | 13.0 ± 0.3 | 5.5 ± 0.3 | 0 |
| t660-r5-v2 | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 10 ± 0 | 134 ± 1 | 25 ± 2 | 92 % ± 1 | 8.3 ± 0.2 | 5.8 ± 0.2 | 0 |
| t660-r5-c12 | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 10 ± 0 | 134 ± 1 | 22 ± 1 | 92 % ± 1 | 8.4 ± 0.2 | 5.9 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t660-r3-v2 semilla 31300: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Motivos de decisión (cambios registrados): ENGAGE 516, LOW_HEALTH_RETREAT 149, NONE 2, SEEK_ENEMY 68, TOO_CLOSE 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
