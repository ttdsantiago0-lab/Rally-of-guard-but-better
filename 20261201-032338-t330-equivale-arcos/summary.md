# Simulación Rally - lote 20261201-032338-t330-equivale-arcos

Preset `t330-equivale-arcos` · velocidad `sprint` · 241 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t330-a-c32-s32 | 30 | 100 % ± 0 | 0 % ± 0 | 9.2 ± 0.4 | 0.0 ± 0.0 | 13 ± 0 | 747 ± 2 | 608 ± 7 | 87 % ± 1 | 27.6 ± 0.1 | 9.7 ± 0.1 | 0 |
| t330-a-c32-s36 | 30 | 87 % ± 6 | 13 % ± 6 | 4.6 ± 0.5 | 0.7 ± 0.3 | 16 ± 0 | 831 ± 4 | 684 ± 7 | 88 % ± 1 | 28.0 ± 0.1 | 9.5 ± 0.2 | 0 |
| t330-a-c32-s40 | 30 | 12 % ± 6 | 88 % ± 6 | 0.3 ± 0.2 | 7.4 ± 0.7 | 17 ± 0 | 839 ± 10 | 735 ± 2 | 93 % ± 1 | 27.4 ± 0.2 | 8.3 ± 0.2 | 0 |
| t330-a-s32-c32 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 10.0 ± 0.4 | 13 ± 0 | 596 ± 7 | 741 ± 2 | 91 % ± 0 | 26.0 ± 0.1 | 8.0 ± 0.2 | 0 |
| t330-a-s36-c32 | 30 | 28 % ± 8 | 72 % ± 8 | 0.9 ± 0.3 | 4.0 ± 0.7 | 18 ± 1 | 682 ± 9 | 828 ± 4 | 86 % ± 0 | 27.7 ± 0.2 | 6.7 ± 0.2 | 0 |
| t330-a-s40-c32 | 30 | 100 % ± 0 | 0 % ± 0 | 7.8 ± 0.6 | 0.0 ± 0.0 | 17 ± 1 | 734 ± 2 | 830 ± 10 | 80 % ± 1 | 28.8 ± 0.1 | 7.2 ± 0.2 | 0 |
| t330-m-c32-s36 | 30 | 83 % ± 7 | 17 % ± 7 | 7.0 ± 0.9 | 0.9 ± 0.4 | 18 ± 0 | 853 ± 5 | 705 ± 9 | 0 % ± 0 | 3.9 ± 0.1 | 9.4 ± 0.2 | 0 |
| t330-m-s36-c32 | 30 | 73 % ± 8 | 27 % ± 8 | 5.5 ± 0.9 | 1.8 ± 0.7 | 18 ± 0 | 752 ± 6 | 808 ± 9 | 0 % ± 0 | 4.2 ± 0.1 | 7.5 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t330-a-c32-s32 semilla 33200: sprint → blue (10/0 vivos), normal → blue (10/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 144 de 144 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t330-a-c32-s32: enemy:arrow=684
- t330-a-c32-s36: enemy:arrow=821
- t330-a-c32-s40: enemy:arrow=952
- t330-a-s32-c32: enemy:arrow=960
- t330-a-s36-c32: enemy:arrow=1052
- t330-a-s40-c32: enemy:arrow=966
- t330-m-c32-s36: enemy:mob=751
- t330-m-s36-c32: enemy:mob=914

## Motivos de decisión (cambios registrados): ENGAGE 16475, NONE 43, OUT_OF_RANGE 147, SEEK_ENEMY 78

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
