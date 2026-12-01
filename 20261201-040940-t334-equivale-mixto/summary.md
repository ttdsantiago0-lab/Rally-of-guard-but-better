# Simulación Rally - lote 20261201-040940-t334-equivale-mixto

Preset `t334-equivale-mixto` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t334-x-c32-s32 | 30 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.4 | 0.0 ± 0.0 | 17 ± 0 | 751 ± 1 | 622 ± 8 | 87 % ± 1 | 16.7 ± 0.2 | 10.7 ± 0.2 | 0 |
| t334-x-c32-s36 | 30 | 60 % ± 9 | 40 % ± 9 | 2.9 ± 0.6 | 1.6 ± 0.5 | 22 ± 1 | 825 ± 6 | 705 ± 9 | 89 % ± 1 | 16.6 ± 0.3 | 9.5 ± 0.2 | 0 |
| t334-x-c32-s40 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 10.9 ± 0.7 | 19 ± 0 | 758 ± 13 | 741 ± 3 | 93 % ± 1 | 12.8 ± 0.3 | 9.8 ± 0.2 | 0 |
| t334-x-s32-c32 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 8.3 ± 0.5 | 18 ± 0 | 615 ± 9 | 748 ± 2 | 86 % ± 1 | 14.7 ± 0.2 | 9.7 ± 0.2 | 0 |
| t334-x-s36-c32 | 30 | 70 % ± 9 | 30 % ± 9 | 3.9 ± 0.7 | 1.1 ± 0.4 | 22 ± 1 | 727 ± 5 | 781 ± 11 | 79 % ± 1 | 17.8 ± 0.2 | 8.8 ± 0.2 | 0 |
| t334-x-s40-c32 | 30 | 97 % ± 3 | 3 % ± 3 | 10.4 ± 0.8 | 0.1 ± 0.1 | 19 ± 0 | 740 ± 3 | 752 ± 14 | 76 % ± 1 | 18.1 ± 0.1 | 10.1 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t334-x-c32-s32 semilla 33600: sprint → blue (7/0 vivos), normal → blue (9/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 98 de 98 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t334-x-c32-s32: enemy:arrow=723 enemy:mob=1
- t334-x-c32-s36: enemy:arrow=870 enemy:mob=2
- t334-x-c32-s40: enemy:arrow=947 enemy:mob=13
- t334-x-s32-c32: enemy:arrow=943 enemy:mob=17
- t334-x-s36-c32: enemy:arrow=952 enemy:mob=11
- t334-x-s40-c32: enemy:arrow=880 enemy:mob=8

## Motivos de decisión (cambios registrados): ENGAGE 15648, NONE 42, OUT_OF_RANGE 217, TOO_CLOSE 3334

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
