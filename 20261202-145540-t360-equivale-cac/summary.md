# Simulación Rally - lote 20261202-145540-t360-equivale-cac

Preset `t360-equivale-cac` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t360-c32-s34 | 30 | 100 % ± 0 | 0 % ± 0 | 16.7 ± 0.6 | 0.0 ± 0.0 | 15 ± 0 | 816 ± 0 | 597 ± 6 | 0 % ± 0 | 4.4 ± 0.1 | 10.2 ± 0.1 | 0 |
| t360-c32-s36 | 30 | 70 % ± 9 | 30 % ± 9 | 5.9 ± 0.9 | 1.7 ± 0.6 | 18 ± 0 | 846 ± 6 | 713 ± 9 | 0 % ± 0 | 3.9 ± 0.1 | 9.3 ± 0.1 | 0 |
| t360-c32-s38 | 30 | 10 % ± 6 | 90 % ± 6 | 0.4 ± 0.3 | 10.1 ± 1.0 | 18 ± 0 | 796 ± 12 | 764 ± 2 | 0 % ± 0 | 3.6 ± 0.0 | 9.8 ± 0.2 | 0 |
| t360-s34-c32 | 30 | 17 % ± 7 | 83 % ± 7 | 1.1 ± 0.5 | 9.3 ± 1.1 | 17 ± 0 | 686 ± 10 | 808 ± 3 | 0 % ± 0 | 3.8 ± 0.1 | 7.4 ± 0.1 | 0 |
| t360-s36-c32 | 30 | 73 % ± 8 | 27 % ± 8 | 6.0 ± 1.0 | 1.8 ± 0.7 | 18 ± 0 | 755 ± 5 | 803 ± 10 | 0 % ± 0 | 4.2 ± 0.1 | 7.7 ± 0.2 | 0 |
| t360-s38-c32 | 30 | 100 % ± 0 | 0 % ± 0 | 15.3 ± 0.8 | 0.0 ± 0.0 | 17 ± 0 | 768 ± 0 | 735 ± 9 | 0 % ± 0 | 5.0 ± 0.1 | 9.1 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t360-c32-s34 semilla 36600: sprint → blue (16/0 vivos), normal → blue (13/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 111 de 111 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t360-c32-s34: enemy:mob=460
- t360-c32-s36: enemy:mob=784
- t360-c32-s38: enemy:mob=947
- t360-s34-c32: enemy:mob=988
- t360-s36-c32: enemy:mob=899
- t360-s38-c32: enemy:mob=681

## Motivos de decisión (cambios registrados): ENGAGE 12359, NONE 54, SEEK_ENEMY 357

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
