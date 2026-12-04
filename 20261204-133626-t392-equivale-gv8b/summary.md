# Simulación Rally - lote 20261204-133626-t392-equivale-gv8b

Preset `t392-equivale-gv8b` · velocidad `sprint` · 361 corridas · 12 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t392-x-r8-gv8 | 30 | 100 % ± 0 | 0 % ± 0 | 7.8 ± 0.1 | 0.0 ± 0.0 | 13 ± 0 | 185 ± 1 | 37 ± 3 | 73 % ± 2 | 10.7 ± 0.4 | 9.4 ± 0.3 | 0 |
| t392-x-gv8-r8 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 8.0 ± 0.0 | 13 ± 0 | 36 ± 1 | 184 ± 1 | 0 % ± 0 | 6.5 ± 0.1 | 7.2 ± 0.3 | 0 |
| t392-x-r8-gv10 | 30 | 100 % ± 0 | 0 % ± 0 | 6.8 ± 0.2 | 0.0 ± 0.0 | 14 ± 0 | 228 ± 1 | 81 ± 3 | 76 % ± 2 | 10.5 ± 0.4 | 8.7 ± 0.2 | 0 |
| t392-x-gv10-r8 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 7.0 ± 0.2 | 14 ± 0 | 74 ± 3 | 230 ± 1 | 0 % ± 0 | 6.6 ± 0.1 | 6.4 ± 0.2 | 0 |
| t392-x-r8-gv12 | 30 | 100 % ± 0 | 0 % ± 0 | 6.8 ± 0.2 | 0.0 ± 0.0 | 17 ± 0 | 274 ± 1 | 74 ± 4 | 73 % ± 2 | 11.3 ± 0.5 | 10.3 ± 0.4 | 0 |
| t392-x-gv12-r8 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 6.5 ± 0.2 | 16 ± 0 | 80 ± 4 | 274 ± 1 | 0 % ± 0 | 7.2 ± 0.1 | 7.9 ± 0.3 | 0 |
| t392-a-r8-gv8 | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 9 ± 0 | 184 ± 1 | 34 ± 1 | 83 % ± 1 | 17.4 ± 0.2 | 5.2 ± 0.0 | 0 |
| t392-a-gv8-r8 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 8.0 ± 0.0 | 9 ± 0 | 36 ± 1 | 185 ± 1 | 0 % ± 0 | 17.2 ± 0.2 | 4.7 ± 0.2 | 0 |
| t392-a-r8-gv10 | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 10 ± 0 | 233 ± 1 | 44 ± 1 | 86 % ± 1 | 15.8 ± 0.2 | 5.2 ± 0.0 | 0 |
| t392-a-gv10-r8 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 8.0 ± 0.0 | 10 ± 0 | 44 ± 1 | 232 ± 1 | 0 % ± 0 | 16.4 ± 0.2 | 6.1 ± 0.3 | 0 |
| t392-a-r8-gv12 | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 11 ± 0 | 278 ± 1 | 54 ± 1 | 91 % ± 1 | 15.0 ± 0.2 | 5.3 ± 0.0 | 0 |
| t392-a-gv12-r8 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 8.0 ± 0.0 | 11 ± 0 | 54 ± 2 | 280 ± 2 | 0 % ± 0 | 15.7 ± 0.1 | 7.4 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t392-x-r8-gv8 semilla 40200: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t392-x-r8-gv8: enemy:arrow=1 enemy:mob=5
- t392-x-gv8-r8: enemy:arrow=135 enemy:mob=105
- t392-x-r8-gv10: enemy:arrow=9 enemy:mob=27
- t392-x-gv10-r8: enemy:arrow=185 enemy:mob=114 friend:arrow=1
- t392-x-r8-gv12: enemy:arrow=14 enemy:mob=23
- t392-x-gv12-r8: enemy:arrow=231 enemy:mob=125 friend:arrow=4
- t392-a-gv8-r8: enemy:arrow=240
- t392-a-gv10-r8: enemy:arrow=299 friend:arrow=1
- t392-a-r8-gv12: enemy:arrow=1
- t392-a-gv12-r8: enemy:arrow=359 friend:arrow=1

## Motivos de decisión (cambios registrados): ENGAGE 3328, NONE 308, OUT_OF_RANGE 17, TOO_CLOSE 206

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
