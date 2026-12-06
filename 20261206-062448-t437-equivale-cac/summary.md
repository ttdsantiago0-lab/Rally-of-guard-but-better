# Simulación Rally - lote 20261206-062448-t437-equivale-cac

Preset `t437-equivale-cac` · velocidad `sprint` · 301 corridas · 10 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t437-c32-s32 | 30 | 100 % ± 0 | 0 % ± 0 | 22.5 ± 0.6 | 0.0 ± 0.0 | 13 ± 0 | 768 ± 0 | 515 ± 6 | 0 % ± 0 | 4.8 ± 0.2 | 10.4 ± 0.1 | 0 |
| t437-c32-s34 | 30 | 100 % ± 0 | 0 % ± 0 | 16.2 ± 0.7 | 0.0 ± 0.0 | 15 ± 0 | 816 ± 0 | 599 ± 7 | 0 % ± 0 | 4.4 ± 0.1 | 10.1 ± 0.1 | 0 |
| t437-c32-s36 | 30 | 73 % ± 8 | 27 % ± 8 | 6.3 ± 0.9 | 1.9 ± 0.7 | 18 ± 0 | 846 ± 7 | 700 ± 10 | 0 % ± 0 | 3.9 ± 0.0 | 9.2 ± 0.2 | 0 |
| t437-c32-s38 | 30 | 7 % ± 5 | 93 % ± 5 | 0.3 ± 0.2 | 10.2 ± 1.0 | 18 ± 0 | 800 ± 12 | 765 ± 2 | 0 % ± 0 | 3.6 ± 0.0 | 9.6 ± 0.3 | 0 |
| t437-c32-s40 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 18.6 ± 0.8 | 16 ± 0 | 725 ± 9 | 768 ± 0 | 0 % ± 0 | 3.5 ± 0.0 | 10.7 ± 0.2 | 0 |
| t437-s32-c32 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 17.8 ± 0.8 | 14 ± 0 | 590 ± 8 | 768 ± 0 | 0 % ± 0 | 3.7 ± 0.0 | 8.6 ± 0.2 | 0 |
| t437-s34-c32 | 30 | 17 % ± 7 | 83 % ± 7 | 1.1 ± 0.5 | 9.5 ± 1.0 | 17 ± 0 | 682 ± 10 | 806 ± 5 | 0 % ± 0 | 3.8 ± 0.1 | 7.7 ± 0.2 | 0 |
| t437-s36-c32 | 30 | 67 % ± 9 | 33 % ± 9 | 4.5 ± 0.8 | 2.5 ± 0.7 | 18 ± 0 | 746 ± 7 | 811 ± 9 | 0 % ± 0 | 4.2 ± 0.1 | 7.9 ± 0.2 | 0 |
| t437-s38-c32 | 30 | 93 % ± 5 | 7 % ± 5 | 11.5 ± 0.9 | 0.4 ± 0.3 | 17 ± 0 | 765 ± 2 | 776 ± 11 | 0 % ± 0 | 4.6 ± 0.1 | 8.6 ± 0.2 | 0 |
| t437-s40-c32 | 30 | 100 % ± 0 | 0 % ± 0 | 20.8 ± 0.7 | 0.0 ± 0.0 | 15 ± 0 | 768 ± 0 | 690 ± 7 | 0 % ± 0 | 5.2 ± 0.1 | 9.4 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t437-c32-s32 semilla 49100: sprint → blue (23/0 vivos), normal → blue (24/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 167 de 167 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t437-c32-s32: enemy:mob=284
- t437-c32-s34: enemy:mob=474
- t437-c32-s36: enemy:mob=770
- t437-c32-s38: enemy:mob=952
- t437-c32-s40: enemy:mob=960
- t437-s32-c32: enemy:mob=960
- t437-s34-c32: enemy:mob=986
- t437-s36-c32: enemy:mob=944
- t437-s38-c32: enemy:mob=796
- t437-s40-c32: enemy:mob=577

## Motivos de decisión (cambios registrados): ENGAGE 20553, NONE 131, SEEK_ENEMY 703

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
