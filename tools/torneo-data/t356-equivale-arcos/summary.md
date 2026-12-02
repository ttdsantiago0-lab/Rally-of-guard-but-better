# Simulación Rally - lote 20261202-134408-t356-equivale-arcos

Preset `t356-equivale-arcos` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t356-c32-s32 | 30 | 100 % ± 0 | 0 % ± 0 | 9.5 ± 0.4 | 0.0 ± 0.0 | 13 ± 0 | 752 ± 2 | 606 ± 7 | 87 % ± 1 | 27.3 ± 0.1 | 9.8 ± 0.1 | 0 |
| t356-c32-s36 | 30 | 57 % ± 9 | 43 % ± 9 | 2.9 ± 0.5 | 1.2 ± 0.3 | 18 ± 0 | 826 ± 3 | 704 ± 7 | 90 % ± 1 | 28.1 ± 0.1 | 8.4 ± 0.3 | 0 |
| t356-c32-s40 | 30 | 10 % ± 6 | 90 % ± 6 | 0.2 ± 0.1 | 7.0 ± 0.7 | 18 ± 0 | 849 ± 11 | 735 ± 3 | 94 % ± 0 | 27.3 ± 0.1 | 8.1 ± 0.2 | 0 |
| t356-s32-c32 | 30 | 3 % ± 3 | 97 % ± 3 | 0.0 ± 0.0 | 9.4 ± 0.6 | 13 ± 0 | 597 ± 9 | 746 ± 2 | 90 % ± 1 | 26.1 ± 0.1 | 8.0 ± 0.3 | 0 |
| t356-s36-c32 | 30 | 23 % ± 8 | 77 % ± 8 | 0.8 ± 0.3 | 4.4 ± 0.6 | 18 ± 1 | 681 ± 10 | 828 ± 4 | 85 % ± 0 | 27.6 ± 0.2 | 6.7 ± 0.1 | 0 |
| t356-s40-c32 | 30 | 90 % ± 6 | 10 % ± 6 | 6.1 ± 0.7 | 0.3 ± 0.2 | 18 ± 0 | 735 ± 3 | 858 ± 10 | 81 % ± 1 | 28.6 ± 0.1 | 7.0 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t356-c32-s32 semilla 36100: sprint → blue (9/0 vivos), normal → blue (3/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 85 de 85 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t356-c32-s32: enemy:arrow=674
- t356-c32-s36: enemy:arrow=872
- t356-c32-s40: enemy:arrow=954
- t356-s32-c32: enemy:arrow=959
- t356-s36-c32: enemy:arrow=1055
- t356-s40-c32: enemy:arrow=1017

## Motivos de decisión (cambios registrados): ENGAGE 12397, NONE 44, OUT_OF_RANGE 168

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
