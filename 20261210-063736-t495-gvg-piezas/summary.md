# Simulación Rally - lote 20261210-063736-t495-gvg-piezas

Preset `t495-gvg-piezas` · velocidad `sprint` · 241 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t495-c32-s32-full | 30 | 100 % ± 0 | 0 % ± 0 | 23.4 ± 0.4 | 0.0 ± 0.0 | 13 ± 0 | 768 ± 0 | 510 ± 5 | 0 % ± 0 | 4.8 ± 0.2 | 10.5 ± 0.0 | 0 |
| t495-s32-c32-full | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 17.6 ± 0.8 | 14 ± 0 | 598 ± 9 | 768 ± 0 | 0 % ± 0 | 3.7 ± 0.0 | 9.1 ± 0.2 | 0 |
| t495-c32-s32-nofire | 30 | 100 % ± 0 | 0 % ± 0 | 16.2 ± 0.8 | 0.0 ± 0.0 | 16 ± 0 | 768 ± 0 | 607 ± 8 | 0 % ± 0 | 4.5 ± 0.1 | 10.2 ± 0.1 | 0 |
| t495-s32-c32-nofire | 30 | 97 % ± 3 | 3 % ± 3 | 16.0 ± 1.0 | 0.1 ± 0.1 | 16 ± 0 | 767 ± 1 | 607 ± 11 | 0 % ± 0 | 4.8 ± 0.2 | 10.2 ± 0.1 | 0 |
| t495-c32-s32-notarget | 30 | 100 % ± 0 | 0 % ± 0 | 23.4 ± 0.4 | 0.0 ± 0.0 | 13 ± 0 | 768 ± 0 | 503 ± 6 | 0 % ± 0 | 4.3 ± 0.1 | 10.4 ± 0.0 | 0 |
| t495-s32-c32-notarget | 30 | 3 % ± 3 | 97 % ± 3 | 0.4 ± 0.4 | 17.1 ± 1.1 | 14 ± 0 | 609 ± 10 | 765 ± 3 | 0 % ± 0 | 3.8 ± 0.1 | 8.6 ± 0.1 | 0 |
| t495-c32-s32-noform | 30 | 100 % ± 0 | 0 % ± 0 | 23.2 ± 0.4 | 0.0 ± 0.0 | 13 ± 0 | 768 ± 0 | 506 ± 6 | 0 % ± 0 | 4.6 ± 0.1 | 10.4 ± 0.0 | 0 |
| t495-s32-c32-noform | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 17.7 ± 0.9 | 15 ± 0 | 599 ± 10 | 768 ± 0 | 0 % ± 0 | 3.7 ± 0.0 | 8.7 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t495-c32-s32-full semilla 60800: sprint → blue (23/0 vivos), normal → blue (25/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 150 de 150 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t495-c32-s32-full: enemy:mob=257
- t495-s32-c32-full: enemy:mob=960
- t495-c32-s32-nofire: enemy:mob=473
- t495-s32-c32-nofire: enemy:mob=479
- t495-c32-s32-notarget: enemy:mob=258
- t495-s32-c32-notarget: enemy:mob=947
- t495-c32-s32-noform: enemy:mob=264
- t495-s32-c32-noform: enemy:mob=960

## Motivos de decisión (cambios registrados): ENGAGE 15478, NONE 127, SEEK_ENEMY 681

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
