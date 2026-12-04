# Simulación Rally - lote 20261204-135931-t393-prueba

Preset `t393-prueba` · velocidad `sprint` · 5 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t393-a-r8-gv8 | 2 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 18 ± 0 | 179 ± 1 | 125 ± 7 | 73 % ± 3 | 15.7 ± 2.3 | 5.8 ± 0.2 | 0 |
| t393-a-gv8-r8 | 2 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 6.5 ± 0.5 | 21 ± 3 | 101 ± 18 | 177 ± 1 | 0 % ± 0 | 12.6 ± 1.9 | 6.3 ± 0.8 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t393-a-r8-gv8 semilla 40200: sprint → blue (8/0 vivos), normal → blue (7/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 2 de 2 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t393-a-gv8-r8: enemy:arrow=16

## Motivos de decisión (cambios registrados): ENGAGE 45, NONE 5, TOO_CLOSE 2

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
