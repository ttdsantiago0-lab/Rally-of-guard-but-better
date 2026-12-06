# Simulación Rally - lote 20261206-051632-t431-escalera32-aj

Preset `t431-escalera32-aj` · velocidad `sprint` · 301 corridas · 10 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t431-c32-s32 | 30 | 100 % ± 0 | 0 % ± 0 | 6.8 ± 0.4 | 0.0 ± 0.0 | 13 ± 0 | 746 ± 2 | 636 ± 7 | 90 % ± 1 | 17.1 ± 0.2 | 10.4 ± 0.1 | 0 |
| t431-s32-c32 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 6.7 ± 0.3 | 13 ± 0 | 651 ± 5 | 746 ± 2 | 91 % ± 0 | 15.6 ± 0.3 | 9.4 ± 0.2 | 0 |
| t431-c32-s36 | 30 | 37 % ± 9 | 63 % ± 9 | 1.5 ± 0.4 | 2.7 ± 0.5 | 17 ± 0 | 806 ± 6 | 717 ± 6 | 93 % ± 1 | 15.5 ± 0.3 | 9.4 ± 0.3 | 0 |
| t431-s36-c32 | 30 | 50 % ± 9 | 50 % ± 9 | 2.7 ± 0.6 | 1.5 ± 0.3 | 16 ± 0 | 726 ± 4 | 807 ± 6 | 84 % ± 1 | 18.1 ± 0.3 | 8.5 ± 0.2 | 0 |
| t431-c32-s40 | 30 | 3 % ± 3 | 97 % ± 3 | 0.0 ± 0.0 | 9.3 ± 0.5 | 16 ± 0 | 785 ± 9 | 733 ± 2 | 94 % ± 0 | 13.1 ± 0.3 | 9.4 ± 0.2 | 0 |
| t431-s40-c32 | 30 | 100 % ± 0 | 0 % ± 0 | 9.4 ± 0.4 | 0.0 ± 0.0 | 15 ± 0 | 738 ± 3 | 785 ± 9 | 78 % ± 1 | 18.9 ± 0.2 | 9.5 ± 0.1 | 0 |
| t431-c32-s44 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 13.6 ± 0.4 | 15 ± 0 | 779 ± 8 | 730 ± 2 | 95 % ± 0 | 11.7 ± 0.2 | 9.5 ± 0.1 | 0 |
| t431-s44-c32 | 30 | 100 % ± 0 | 0 % ± 0 | 13.6 ± 0.4 | 0.0 ± 0.0 | 14 ± 0 | 736 ± 2 | 771 ± 9 | 75 % ± 1 | 19.3 ± 0.2 | 10.6 ± 0.1 | 0 |
| t431-c32-s48 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 17.6 ± 0.4 | 14 ± 0 | 775 ± 6 | 731 ± 2 | 96 % ± 0 | 10.1 ± 0.2 | 9.4 ± 0.1 | 0 |
| t431-s48-c32 | 30 | 100 % ± 0 | 0 % ± 0 | 19.3 ± 0.4 | 0.0 ± 0.0 | 13 ± 0 | 732 ± 2 | 749 ± 6 | 73 % ± 1 | 18.3 ± 0.1 | 12.4 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t431-c32-s32 semilla 42900: sprint → blue (3/0 vivos), normal → blue (7/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 147 de 147 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t431-c32-s32: enemy:arrow=648 enemy:mob=109
- t431-s32-c32: enemy:arrow=825 enemy:mob=135
- t431-c32-s36: enemy:arrow=771 enemy:mob=143
- t431-s36-c32: enemy:arrow=896 enemy:mob=104
- t431-c32-s40: enemy:arrow=770 enemy:mob=189
- t431-s40-c32: enemy:arrow=848 enemy:mob=69
- t431-c32-s44: enemy:arrow=742 enemy:mob=218
- t431-s44-c32: enemy:arrow=869 enemy:mob=43
- t431-c32-s48: enemy:arrow=726 enemy:mob=234
- t431-s48-c32: enemy:arrow=840 enemy:mob=20

## Motivos de decisión (cambios registrados): ENGAGE 22148, NONE 40, OUT_OF_RANGE 68, SEEK_ENEMY 11, TOO_CLOSE 620

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
