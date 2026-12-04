# Simulación Rally - lote 20261204-120506-t386-equivale16b

Preset `t386-equivale16b` · velocidad `sprint` · 361 corridas · 12 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t386-c16-s14 | 30 | 100 % ± 0 | 0 % ± 0 | 11.8 ± 0.4 | 0.0 ± 0.0 | 12 ± 0 | 336 ± 0 | 263 ± 4 | 0 % ± 0 | 4.4 ± 0.1 | 9.4 ± 0.1 | 0 |
| t386-c16-s15 | 30 | 100 % ± 0 | 0 % ± 0 | 10.7 ± 0.2 | 0.0 ± 0.0 | 13 ± 0 | 360 ± 0 | 216 ± 3 | 0 % ± 0 | 4.5 ± 0.1 | 9.8 ± 0.1 | 0 |
| t386-c16-s16 | 30 | 53 % ± 9 | 47 % ± 9 | 2.6 ± 0.5 | 2.3 ± 0.6 | 14 ± 0 | 371 ± 3 | 369 ± 3 | 0 % ± 0 | 4.5 ± 0.1 | 9.0 ± 0.2 | 0 |
| t386-s14-c16 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 12.1 ± 0.4 | 12 ± 0 | 260 ± 3 | 336 ± 0 | 0 % ± 0 | 3.8 ± 0.0 | 7.0 ± 0.1 | 0 |
| t386-s15-c16 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 8.6 ± 0.5 | 12 ± 0 | 313 ± 3 | 360 ± 0 | 0 % ± 0 | 3.9 ± 0.0 | 7.6 ± 0.1 | 0 |
| t386-s16-c16 | 30 | 47 % ± 9 | 53 % ± 9 | 2.4 ± 0.6 | 2.6 ± 0.5 | 14 ± 0 | 370 ± 3 | 371 ± 3 | 0 % ± 0 | 4.5 ± 0.1 | 9.0 ± 0.2 | 0 |
| t386-a-c16-s14 | 30 | 100 % ± 0 | 0 % ± 0 | 6.2 ± 0.3 | 0.0 ± 0.0 | 8 ± 0 | 325 ± 2 | 302 ± 3 | 89 % ± 1 | 25.7 ± 0.1 | 10.9 ± 0.1 | 0 |
| t386-a-c16-s15 | 30 | 100 % ± 0 | 0 % ± 0 | 8.3 ± 0.1 | 0.0 ± 0.0 | 8 ± 0 | 346 ± 1 | 225 ± 4 | 89 % ± 1 | 24.0 ± 0.1 | 10.3 ± 0.1 | 0 |
| t386-a-c16-s16 | 30 | 57 % ± 9 | 43 % ± 9 | 1.8 ± 0.4 | 1.8 ± 0.5 | 9 ± 0 | 356 ± 3 | 357 ± 2 | 94 % ± 1 | 25.9 ± 0.2 | 8.5 ± 0.3 | 0 |
| t386-a-s14-c16 | 30 | 3 % ± 3 | 97 % ± 3 | 0.0 ± 0.0 | 5.9 ± 0.4 | 8 ± 0 | 310 ± 4 | 325 ± 2 | 96 % ± 1 | 24.2 ± 0.1 | 6.5 ± 0.1 | 0 |
| t386-a-s15-c16 | 30 | 15 % ± 6 | 85 % ± 6 | 0.3 ± 0.2 | 3.5 ± 0.5 | 9 ± 0 | 338 ± 4 | 347 ± 2 | 95 % ± 1 | 25.3 ± 0.2 | 7.0 ± 0.3 | 0 |
| t386-a-s16-c16 | 30 | 32 % ± 8 | 68 % ± 8 | 0.8 ± 0.2 | 1.9 ± 0.3 | 9 ± 0 | 358 ± 2 | 365 ± 2 | 95 % ± 1 | 25.8 ± 0.1 | 8.0 ± 0.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t386-c16-s14 semilla 39600: sprint → blue (12/0 vivos), normal → blue (16/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 181 de 181 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t386-c16-s14: enemy:mob=125
- t386-c16-s15: enemy:mob=159
- t386-c16-s16: enemy:mob=401
- t386-s14-c16: enemy:mob=420
- t386-s15-c16: enemy:mob=450
- t386-s16-c16: enemy:mob=409
- t386-a-c16-s14: enemy:arrow=294
- t386-a-c16-s15: enemy:arrow=230
- t386-a-c16-s16: enemy:arrow=426
- t386-a-s14-c16: enemy:arrow=419
- t386-a-s15-c16: enemy:arrow=441
- t386-a-s16-c16: enemy:arrow=457

## Motivos de decisión (cambios registrados): ENGAGE 11238, NONE 38, OUT_OF_RANGE 11, SEEK_ENEMY 142

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
