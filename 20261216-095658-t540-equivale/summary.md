# Simulación Rally - lote 20261216-095658-t540-equivale

Preset `t540-equivale` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t540-c32-s32 | 30 | 100 % ± 0 | 0 % ± 0 | 24.3 ± 0.5 | 0.0 ± 0.0 | 13 ± 0 | 768 ± 0 | 499 ± 5 | 0 % ± 0 | 4.6 ± 0.1 | 10.5 ± 0.0 | 0 |
| t540-c32-s36 | 30 | 73 % ± 8 | 27 % ± 8 | 6.5 ± 1.0 | 1.8 ± 0.6 | 18 ± 0 | 847 ± 6 | 705 ± 10 | 0 % ± 0 | 3.9 ± 0.1 | 9.4 ± 0.2 | 0 |
| t540-s32-c32 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 16.3 ± 0.9 | 15 ± 0 | 608 ± 9 | 768 ± 0 | 0 % ± 0 | 3.7 ± 0.0 | 8.7 ± 0.2 | 0 |
| t540-s36-c32 | 30 | 77 % ± 8 | 23 % ± 8 | 7.0 ± 1.0 | 1.7 ± 0.7 | 18 ± 0 | 753 ± 6 | 788 ± 11 | 0 % ± 0 | 4.2 ± 0.1 | 7.8 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t540-c32-s32 semilla 74500: sprint → blue (23/0 vivos), normal → blue (25/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 75 de 75 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t540-c32-s32: enemy:mob=232
- t540-c32-s36: enemy:mob=766
- t540-s32-c32: enemy:mob=960
- t540-s36-c32: enemy:mob=870

## Motivos de decisión (cambios registrados): ENGAGE 8020, NONE 18, SEEK_ENEMY 239

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
