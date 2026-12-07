# Simulación Rally - lote 20261207-055553-t466-qr-gv8aj2

Preset `t466-qr-gv8aj2` · velocidad `sprint` · 241 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t466-r8-gv8 | 30 | 97 % ± 3 | 3 % ± 3 | 6.4 ± 0.4 | 0.0 ± 0.0 | 21 ± 1 | 177 ± 1 | 86 ± 6 | 58 % ± 2 | 9.7 ± 0.5 | 10.2 ± 0.3 | 0 |
| t466-gv8-r8 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 6.7 ± 0.3 | 20 ± 1 | 84 ± 5 | 178 ± 1 | 0 % ± 0 | 6.5 ± 0.2 | 8.1 ± 0.4 | 0 |
| t466-r8-gv10 | 30 | 83 % ± 7 | 17 % ± 7 | 3.8 ± 0.4 | 0.6 ± 0.3 | 24 ± 1 | 211 ± 4 | 140 ± 6 | 67 % ± 1 | 8.5 ± 0.4 | 9.1 ± 0.5 | 0 |
| t466-gv10-r8 | 30 | 20 % ± 7 | 80 % ± 7 | 1.1 ± 0.4 | 3.8 ± 0.4 | 24 ± 1 | 140 ± 6 | 201 ± 6 | 0 % ± 0 | 7.2 ± 0.2 | 8.2 ± 0.4 | 0 |
| t466-r8-gv12 | 30 | 43 % ± 9 | 57 % ± 9 | 1.4 ± 0.3 | 3.0 ± 0.6 | 28 ± 1 | 217 ± 9 | 171 ± 3 | 72 % ± 2 | 7.2 ± 0.5 | 8.5 ± 0.4 | 0 |
| t466-gv12-r8 | 30 | 47 % ± 9 | 53 % ± 9 | 2.3 ± 0.6 | 1.8 ± 0.4 | 28 ± 1 | 164 ± 5 | 229 ± 9 | 0 % ± 0 | 8.3 ± 0.3 | 9.7 ± 0.4 | 0 |
| t466-r8-gv14 | 30 | 7 % ± 5 | 93 % ± 5 | 0.2 ± 0.2 | 6.8 ± 0.6 | 22 ± 1 | 193 ± 9 | 182 ± 2 | 78 % ± 2 | 5.4 ± 0.1 | 7.4 ± 0.3 | 0 |
| t466-gv14-r8 | 30 | 97 % ± 3 | 3 % ± 3 | 6.9 ± 0.6 | 0.0 ± 0.0 | 23 ± 1 | 185 ± 1 | 190 ± 9 | 0 % ± 0 | 8.6 ± 0.3 | 10.5 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t466-r8-gv8 semilla 54500: sprint → blue (5/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 69 de 69 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t466-r8-gv8: enemy:arrow=17 enemy:mob=30
- t466-gv8-r8: enemy:arrow=79 enemy:mob=158 friend:arrow=3
- t466-r8-gv10: enemy:arrow=44 enemy:mob=83
- t466-gv10-r8: enemy:arrow=101 enemy:mob=153 friend:arrow=13
- t466-r8-gv12: enemy:arrow=72 enemy:mob=126
- t466-gv12-r8: enemy:arrow=124 enemy:mob=161 friend:arrow=6
- t466-r8-gv14: enemy:arrow=77 enemy:mob=156
- t466-gv14-r8: enemy:arrow=89 enemy:mob=110 friend:arrow=14

## Motivos de decisión (cambios registrados): ENGAGE 2726, NONE 157, OUT_OF_RANGE 23, TOO_CLOSE 796

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
