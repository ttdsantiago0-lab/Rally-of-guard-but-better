# Simulación Rally - lote 20261129-055255-t263-dung

Preset `t263-dung` · velocidad `sprint` · 10 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t263-dung-iaf | 3 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 10 ± 0 | 200 ± 5 | 9 ± 5 | 59 % ± 1 | 4.8 ± 0.2 | 5.2 ± 0.3 | 0 |
| t263-dung-ac | 3 | 83 % ± 17 | 17 % ± 17 | 8.0 ± 0.0 | 0.3 ± 0.3 | 70 ± 55 | 139 ± 4 | 1 ± 1 | 35 % ± 2 | 7.4 ± 1.1 | 3.5 ± 1.2 | 0 |
| t263-dung-nada | 3 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 5 ± 0 | 143 ± 4 | 1 ± 0 | 90 % ± 5 | 6.7 ± 0.4 | 5.0 ± 0.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t263-dung-iaf semilla 26400: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 9 de 9 corridas ✓

## Motivos de decisión (cambios registrados): ENGAGE 208, STUCK 113, TOO_CLOSE 24

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
