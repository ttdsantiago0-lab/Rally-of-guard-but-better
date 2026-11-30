# Simulación Rally - lote 20261130-075705-t307-forja3

Preset `t307-forja3` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t307-forge3 | 30 | 100 % ± 0 | 0 % ± 0 | 5.6 ± 0.1 | 0.0 ± 0.0 | 8 ± 0 | 336 ± 0 | 67 ± 2 | 0 % ± 0 | 3.3 ± 0.0 | 3.3 ± 0.1 | 0 |
| t307-forge3-solo | 30 | 100 % ± 0 | 0 % ± 0 | 4.1 ± 0.2 | 0.0 ± 0.0 | 12 ± 0 | 336 ± 0 | 99 ± 4 | 0 % ± 0 | 3.4 ± 0.1 | 3.7 ± 0.1 | 0 |
| t307-forge3-fx | 30 | 100 % ± 0 | 0 % ± 0 | 6.5 ± 0.1 | 0.0 ± 0.0 | 8 ± 0 | 336 ± 0 | 51 ± 2 | 0 % ± 0 | 3.3 ± 0.0 | 3.0 ± 0.1 | 0 |
| t307-forge3-fx-solo | 30 | 100 % ± 0 | 0 % ± 0 | 4.5 ± 0.2 | 0.0 ± 0.0 | 11 ± 0 | 336 ± 0 | 89 ± 4 | 0 % ± 0 | 3.3 ± 0.0 | 3.4 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t307-forge3 semilla 30700: sprint → blue (5/0 vivos), normal → blue (6/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t307-forge3: enemy:mob=71
- t307-forge3-solo: enemy:mob=116
- t307-forge3-fx: enemy:mob=45
- t307-forge3-fx-solo: enemy:mob=104

## Motivos de decisión (cambios registrados): ENGAGE 968, SEEK_ENEMY 2

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
