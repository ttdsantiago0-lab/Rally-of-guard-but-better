# Simulación Rally - lote 20261205-073247-t411-qr-arcos

Preset `t411-qr-arcos` · velocidad `sprint` · 361 corridas · 12 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t411-a32-c32-s36 | 30 | 100 % ± 0 | 0 % ± 0 | 7.6 ± 0.5 | 0.0 ± 0.0 | 15 ± 0 | 840 ± 3 | 636 ± 8 | 88 % ± 1 | 28.4 ± 0.1 | 9.5 ± 0.2 | 0 |
| t411-a32-s36-c32 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 8.1 ± 0.4 | 14 ± 0 | 629 ± 7 | 840 ± 2 | 89 % ± 1 | 26.8 ± 0.1 | 7.0 ± 0.2 | 0 |
| t411-a32-c32-s36-off | 30 | 83 % ± 7 | 17 % ± 7 | 4.5 ± 0.6 | 0.7 ± 0.3 | 17 ± 0 | 839 ± 3 | 683 ± 8 | 89 % ± 1 | 28.1 ± 0.1 | 9.0 ± 0.3 | 0 |
| t411-a32-s36-c32-off | 30 | 27 % ± 8 | 73 % ± 8 | 1.0 ± 0.3 | 4.0 ± 0.6 | 18 ± 0 | 685 ± 8 | 835 ± 4 | 85 % ± 1 | 27.6 ± 0.2 | 6.7 ± 0.2 | 0 |
| t411-a32-c32-s40 | 30 | 67 % ± 9 | 33 % ± 9 | 3.6 ± 0.6 | 1.7 ± 0.6 | 18 ± 0 | 917 ± 7 | 697 ± 8 | 90 % ± 1 | 28.5 ± 0.2 | 8.8 ± 0.2 | 0 |
| t411-a32-s40-c32 | 30 | 37 % ± 9 | 63 % ± 9 | 1.4 ± 0.4 | 3.1 ± 0.5 | 19 ± 1 | 698 ± 7 | 913 ± 5 | 84 % ± 1 | 28.1 ± 0.2 | 6.2 ± 0.2 | 0 |
| t411-a32-c32-s40-off | 30 | 7 % ± 5 | 93 % ± 5 | 0.1 ± 0.1 | 7.2 ± 0.8 | 18 ± 0 | 847 ± 10 | 738 ± 3 | 93 % ± 0 | 27.4 ± 0.1 | 8.2 ± 0.2 | 0 |
| t411-a32-s40-c32-off | 30 | 87 % ± 6 | 13 % ± 6 | 6.6 ± 0.8 | 0.5 ± 0.3 | 18 ± 0 | 731 ± 4 | 859 ± 11 | 80 % ± 1 | 28.7 ± 0.2 | 7.1 ± 0.2 | 0 |
| t411-a16-c16-s16 | 30 | 60 % ± 9 | 40 % ± 9 | 2.0 ± 0.5 | 1.2 ± 0.4 | 9 ± 0 | 363 ± 2 | 359 ± 3 | 94 % ± 1 | 26.1 ± 0.1 | 8.4 ± 0.3 | 0 |
| t411-a16-s16-c16 | 30 | 53 % ± 9 | 47 % ± 9 | 1.2 ± 0.3 | 1.3 ± 0.3 | 10 ± 0 | 362 ± 2 | 363 ± 2 | 94 % ± 1 | 26.1 ± 0.2 | 8.5 ± 0.4 | 0 |
| t411-a16-c16-s16-off | 30 | 42 % ± 9 | 58 % ± 9 | 0.9 ± 0.3 | 2.1 ± 0.4 | 9 ± 0 | 357 ± 3 | 363 ± 2 | 94 % ± 1 | 25.9 ± 0.2 | 8.2 ± 0.3 | 0 |
| t411-a16-s16-c16-off | 30 | 40 % ± 9 | 60 % ± 9 | 1.0 ± 0.3 | 2.2 ± 0.4 | 9 ± 0 | 356 ± 3 | 363 ± 2 | 93 % ± 1 | 26.0 ± 0.2 | 8.4 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t411-a32-c32-s36 semilla 42900: sprint → blue (8/0 vivos), normal → blue (10/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t411-a32-c32-s36: enemy:arrow=731
- t411-a32-s36-c32: enemy:arrow=1080
- t411-a32-c32-s36-off: enemy:arrow=824
- t411-a32-s36-c32-off: enemy:arrow=1051
- t411-a32-c32-s40: enemy:arrow=851
- t411-a32-s40-c32: enemy:arrow=1157
- t411-a32-c32-s40-off: enemy:arrow=956
- t411-a32-s40-c32-off: enemy:arrow=1002
- t411-a16-c16-s16: enemy:arrow=421
- t411-a16-s16-c16: enemy:arrow=445
- t411-a16-c16-s16-off: enemy:arrow=452
- t411-a16-s16-c16-off: enemy:arrow=449

## Motivos de decisión (cambios registrados): ENGAGE 20858, NONE 70, OUT_OF_RANGE 253

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
