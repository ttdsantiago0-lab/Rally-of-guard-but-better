# Simulación Rally - lote 20261205-073225-t412-qr-gv16

Preset `t412-qr-gv16` · velocidad `sprint` · 241 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t412-r16-gv16 | 30 | 100 % ± 0 | 0 % ± 0 | 12.7 ± 0.4 | 0.0 ± 0.0 | 21 ± 1 | 355 ± 1 | 176 ± 6 | 56 % ± 1 | 10.4 ± 0.5 | 14.3 ± 0.3 | 0 |
| t412-gv16-r16 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 12.6 ± 0.5 | 22 ± 1 | 178 ± 8 | 352 ± 1 | 0 % ± 0 | 6.0 ± 0.1 | 12.0 ± 0.4 | 0 |
| t412-r16-gv20 | 30 | 97 % ± 3 | 3 % ± 3 | 9.0 ± 0.7 | 0.1 ± 0.1 | 28 ± 2 | 432 ± 2 | 250 ± 11 | 61 % ± 1 | 9.5 ± 0.5 | 13.4 ± 0.4 | 0 |
| t412-gv20-r16 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 9.8 ± 0.6 | 26 ± 1 | 245 ± 9 | 436 ± 2 | 0 % ± 0 | 6.3 ± 0.2 | 11.0 ± 0.4 | 0 |
| t412-r16-gv24 | 30 | 50 % ± 9 | 50 % ± 9 | 3.9 ± 0.8 | 4.5 ± 1.0 | 30 ± 1 | 451 ± 13 | 330 ± 10 | 68 % ± 2 | 7.8 ± 0.5 | 12.3 ± 0.4 | 0 |
| t412-gv24-r16 | 30 | 37 % ± 9 | 63 % ± 9 | 2.9 ± 0.8 | 5.2 ± 0.9 | 30 ± 1 | 310 ± 11 | 463 ± 12 | 0 % ± 0 | 7.7 ± 0.3 | 11.6 ± 0.4 | 0 |
| t412-r16-gv28 | 30 | 7 % ± 5 | 93 % ± 5 | 0.2 ± 0.2 | 12.8 ± 0.9 | 25 ± 1 | 400 ± 14 | 370 ± 3 | 77 % ± 1 | 5.4 ± 0.2 | 11.5 ± 0.5 | 0 |
| t412-gv28-r16 | 30 | 90 % ± 6 | 10 % ± 6 | 11.9 ± 1.1 | 0.3 ± 0.2 | 27 ± 1 | 371 ± 2 | 412 ± 16 | 0 % ± 0 | 8.8 ± 0.3 | 12.7 ± 0.5 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t412-r16-gv16 semilla 40200: sprint → blue (10/0 vivos), normal → blue (15/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 76 de 76 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t412-r16-gv16: enemy:arrow=31 enemy:mob=67
- t412-gv16-r16: enemy:arrow=134 enemy:mob=340 friend:arrow=6
- t412-r16-gv20: enemy:arrow=77 enemy:mob=133
- t412-gv20-r16: enemy:arrow=184 enemy:mob=407 friend:arrow=9
- t412-r16-gv24: enemy:arrow=116 enemy:mob=246
- t412-gv24-r16: enemy:arrow=227 enemy:mob=368 friend:arrow=37
- t412-r16-gv28: enemy:arrow=111 enemy:mob=362
- t412-gv28-r16: enemy:arrow=165 enemy:mob=275 friend:arrow=44

## Motivos de decisión (cambios registrados): ENGAGE 5607, NONE 550, OUT_OF_RANGE 143, TOO_CLOSE 1530

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
