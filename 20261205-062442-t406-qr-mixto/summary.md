# Simulación Rally - lote 20261205-062442-t406-qr-mixto

Preset `t406-qr-mixto` · velocidad `sprint` · 241 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t406-m32-c32-s36 | 30 | 83 % ± 7 | 17 % ± 7 | 6.4 ± 0.7 | 0.5 ± 0.2 | 18 ± 0 | 836 ± 3 | 649 ± 12 | 87 % ± 1 | 16.1 ± 0.2 | 10.5 ± 0.2 | 0 |
| t406-m32-c32-s36-off | 30 | 50 % ± 9 | 50 % ± 9 | 2.3 ± 0.5 | 2.0 ± 0.4 | 22 ± 1 | 814 ± 6 | 714 ± 7 | 89 % ± 1 | 16.3 ± 0.3 | 9.4 ± 0.3 | 0 |
| t406-m32-s36-c32 | 30 | 3 % ± 3 | 97 % ± 3 | 0.1 ± 0.1 | 6.7 ± 0.6 | 18 ± 1 | 640 ± 10 | 840 ± 3 | 86 % ± 1 | 15.4 ± 0.2 | 8.5 ± 0.2 | 0 |
| t406-m32-s36-c32-off | 30 | 57 % ± 9 | 43 % ± 9 | 3.9 ± 0.8 | 1.5 ± 0.4 | 21 ± 1 | 722 ± 6 | 775 ± 13 | 79 % ± 1 | 17.7 ± 0.2 | 9.0 ± 0.3 | 0 |
| t406-m16-c16-s16 | 30 | 97 % ± 3 | 3 % ± 3 | 4.9 ± 0.3 | 0.2 ± 0.2 | 13 ± 0 | 376 ± 3 | 307 ± 5 | 84 % ± 1 | 15.9 ± 0.2 | 10.4 ± 0.1 | 0 |
| t406-m16-c16-s16-off | 30 | 80 % ± 7 | 20 % ± 7 | 2.8 ± 0.4 | 0.5 ± 0.3 | 16 ± 0 | 368 ± 4 | 335 ± 6 | 85 % ± 1 | 16.3 ± 0.3 | 9.5 ± 0.3 | 0 |
| t406-m16-s16-c16 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 5.6 ± 0.3 | 13 ± 0 | 288 ± 7 | 377 ± 2 | 81 % ± 1 | 13.8 ± 0.3 | 9.4 ± 0.3 | 0 |
| t406-m16-s16-c16-off | 30 | 23 % ± 8 | 77 % ± 8 | 0.5 ± 0.2 | 3.5 ± 0.4 | 14 ± 0 | 321 ± 7 | 367 ± 3 | 80 % ± 1 | 15.1 ± 0.3 | 9.0 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t406-m32-c32-s36 semilla 42900: sprint → blue (3/0 vivos), normal → blue (2/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 118 de 118 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t406-m32-c32-s36: enemy:arrow=769
- t406-m32-c32-s36-off: enemy:arrow=891 enemy:mob=1
- t406-m32-s36-c32: enemy:arrow=1073 enemy:mob=4
- t406-m32-s36-c32-off: enemy:arrow=948 enemy:mob=14
- t406-m16-c16-s16: enemy:arrow=334
- t406-m16-c16-s16-off: enemy:arrow=395
- t406-m16-s16-c16: enemy:arrow=480
- t406-m16-s16-c16-off: enemy:arrow=464

## Motivos de decisión (cambios registrados): ENGAGE 14725, NONE 34, OUT_OF_RANGE 183, SEEK_ENEMY 1, TOO_CLOSE 2577

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
