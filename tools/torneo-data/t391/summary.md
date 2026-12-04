# Simulación Rally - lote 20261204-131350-t391-equivale-gv8

Preset `t391-equivale-gv8` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t391-r8-gv8 | 30 | 87 % ± 6 | 13 % ± 6 | 3.4 ± 0.4 | 0.3 ± 0.2 | 14 ± 0 | 190 ± 1 | 154 ± 5 | 0 % ± 0 | 3.8 ± 0.1 | 4.6 ± 0.2 | 0 |
| t391-gv8-r8 | 30 | 13 % ± 6 | 87 % ± 6 | 0.5 ± 0.3 | 3.5 ± 0.4 | 14 ± 0 | 153 ± 4 | 188 ± 2 | 0 % ± 0 | 3.6 ± 0.0 | 4.6 ± 0.2 | 0 |
| t391-r8-gv10 | 30 | 3 % ± 3 | 97 % ± 3 | 0.0 ± 0.0 | 5.0 ± 0.4 | 14 ± 0 | 178 ± 5 | 192 ± 0 | 0 % ± 0 | 3.2 ± 0.1 | 4.5 ± 0.3 | 0 |
| t391-gv10-r8 | 30 | 97 % ± 3 | 3 % ± 3 | 5.6 ± 0.3 | 0.1 ± 0.1 | 14 ± 0 | 191 ± 1 | 163 ± 5 | 0 % ± 0 | 4.2 ± 0.1 | 5.6 ± 0.3 | 0 |
| t391-r8-gv12 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 9.2 ± 0.3 | 12 ± 0 | 143 ± 4 | 192 ± 0 | 0 % ± 0 | 3.0 ± 0.0 | 4.8 ± 0.3 | 0 |
| t391-gv12-r8 | 30 | 100 % ± 0 | 0 % ± 0 | 9.2 ± 0.3 | 0.0 ± 0.0 | 12 ± 0 | 192 ± 0 | 142 ± 4 | 0 % ± 0 | 4.6 ± 0.1 | 6.7 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t391-r8-gv8 semilla 40100: sprint → blue (8/0 vivos), normal → blue (2/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 27 de 27 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t391-r8-gv8: enemy:mob=139
- t391-gv8-r8: enemy:mob=224
- t391-r8-gv10: enemy:mob=239
- t391-gv10-r8: enemy:mob=131
- t391-r8-gv12: enemy:mob=240
- t391-gv12-r8: enemy:mob=85

## Motivos de decisión (cambios registrados): ENGAGE 1491, NONE 66

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
