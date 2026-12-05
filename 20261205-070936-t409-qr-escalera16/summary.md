# Simulación Rally - lote 20261205-070936-t409-qr-escalera16

Preset `t409-qr-escalera16` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t409-c16-s18 | 30 | 33 % ± 9 | 67 % ± 9 | 0.8 ± 0.2 | 2.4 ± 0.4 | 16 ± 0 | 390 ± 6 | 364 ± 4 | 88 % ± 1 | 14.8 ± 0.4 | 9.8 ± 0.3 | 0 |
| t409-s18-c16 | 30 | 67 % ± 9 | 33 % ± 9 | 2.3 ± 0.4 | 0.8 ± 0.3 | 16 ± 0 | 359 ± 4 | 386 ± 8 | 80 % ± 1 | 16.9 ± 0.3 | 8.4 ± 0.3 | 0 |
| t409-c16-s20 | 30 | 20 % ± 7 | 80 % ± 7 | 0.4 ± 0.2 | 4.2 ± 0.5 | 15 ± 0 | 407 ± 8 | 366 ± 3 | 90 % ± 1 | 14.0 ± 0.3 | 9.2 ± 0.3 | 0 |
| t409-s20-c16 | 30 | 67 % ± 9 | 33 % ± 9 | 2.5 ± 0.5 | 0.7 ± 0.2 | 16 ± 0 | 365 ± 4 | 434 ± 7 | 76 % ± 1 | 17.1 ± 0.2 | 8.4 ± 0.2 | 0 |
| t409-c16-s22 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 10.8 ± 0.3 | 13 ± 0 | 306 ± 6 | 367 ± 2 | 90 % ± 1 | 10.8 ± 0.2 | 10.5 ± 0.3 | 0 |
| t409-s22-c16 | 30 | 100 % ± 0 | 0 % ± 0 | 10.3 ± 0.3 | 0.0 ± 0.0 | 13 ± 0 | 370 ± 2 | 313 ± 6 | 72 % ± 1 | 17.3 ± 0.3 | 9.5 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t409-c16-s18 semilla 42900: sprint → blue (3/0 vivos), normal → blue (2/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 86 de 86 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t409-c16-s18: enemy:arrow=441 enemy:mob=15
- t409-s18-c16: enemy:arrow=470
- t409-c16-s20: enemy:arrow=467 enemy:mob=1
- t409-s20-c16: enemy:arrow=526
- t409-c16-s22: enemy:arrow=431 enemy:mob=49
- t409-s22-c16: enemy:arrow=350

## Motivos de decisión (cambios registrados): ENGAGE 7229, NONE 14, OUT_OF_RANGE 50, SEEK_ENEMY 8, TOO_CLOSE 704

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
