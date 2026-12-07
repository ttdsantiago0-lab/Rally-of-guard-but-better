# Simulación Rally - lote 20261207-065719-t469-ret-plantalos

Preset `t469-ret-plantalos` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t469-b8-planta | 30 | 100 % ± 0 | 0 % ± 0 | 7.1 ± 0.1 | 0.0 ± 0.0 | 21 ± 0 | 213 ± 1 | 49 ± 3 | 89 % ± 1 | 28.7 ± 0.2 | 3.7 ± 0.1 | 0 |
| t469-b8-plantalos | 30 | 100 % ± 0 | 0 % ± 0 | 6.9 ± 0.1 | 0.0 ± 0.0 | 21 ± 0 | 214 ± 1 | 52 ± 4 | 87 % ± 1 | 28.4 ± 0.3 | 3.7 ± 0.1 | 0 |
| t469-b100-planta | 30 | 100 % ± 0 | 0 % ± 0 | 88.9 ± 0.6 | 0.0 ± 0.0 | 25 ± 0 | 2645 ± 4 | 645 ± 17 | 86 % ± 1 | 23.6 ± 0.2 | 6.0 ± 0.0 | 0 |
| t469-b100-plantalos | 30 | 100 % ± 0 | 0 % ± 0 | 89.0 ± 0.5 | 0.0 ± 0.0 | 26 ± 0 | 2638 ± 4 | 643 ± 14 | 85 % ± 1 | 23.4 ± 0.2 | 6.0 ± 0.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t469-b8-planta semilla 54900: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t469-b8-planta: enemy:mob=28
- t469-b8-plantalos: enemy:mob=34
- t469-b100-planta: enemy:mob=333
- t469-b100-plantalos: enemy:mob=330

## Motivos de decisión (cambios registrados): ENGAGE 6491, FORMATION_HOLD 9, INSTRUCTION 12976, LOW_HEALTH_RETREAT 305, ORDER_OVERRIDE 6488, SEEK_ENEMY 1484, TOO_CLOSE 35

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
