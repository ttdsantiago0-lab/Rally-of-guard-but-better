# Simulación Rally - lote 20261206-060127-t434-escalera32-aj2

Preset `t434-escalera32-aj2` · velocidad `sprint` · 301 corridas · 10 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t434-c32-s32 | 30 | 100 % ± 0 | 0 % ± 0 | 6.5 ± 0.4 | 0.0 ± 0.0 | 13 ± 0 | 747 ± 2 | 644 ± 6 | 90 % ± 1 | 17.3 ± 0.3 | 10.2 ± 0.1 | 0 |
| t434-s32-c32 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 6.5 ± 0.4 | 14 ± 0 | 654 ± 5 | 743 ± 2 | 91 % ± 1 | 16.0 ± 0.2 | 9.5 ± 0.2 | 0 |
| t434-c32-s36 | 30 | 60 % ± 9 | 40 % ± 9 | 2.2 ± 0.5 | 1.8 ± 0.5 | 18 ± 1 | 821 ± 6 | 711 ± 6 | 92 % ± 0 | 16.3 ± 0.3 | 9.3 ± 0.3 | 0 |
| t434-s36-c32 | 30 | 57 % ± 9 | 43 % ± 9 | 2.8 ± 0.6 | 1.4 ± 0.4 | 16 ± 0 | 726 ± 5 | 806 ± 8 | 84 % ± 1 | 18.1 ± 0.2 | 8.5 ± 0.2 | 0 |
| t434-c32-s40 | 30 | 3 % ± 3 | 97 % ± 3 | 0.0 ± 0.0 | 8.0 ± 0.5 | 16 ± 0 | 808 ± 8 | 738 ± 2 | 95 % ± 0 | 13.7 ± 0.3 | 9.2 ± 0.1 | 0 |
| t434-s40-c32 | 30 | 100 % ± 0 | 0 % ± 0 | 9.2 ± 0.5 | 0.0 ± 0.0 | 15 ± 0 | 737 ± 3 | 790 ± 9 | 79 % ± 1 | 19.1 ± 0.1 | 9.4 ± 0.1 | 0 |
| t434-c32-s44 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 14.0 ± 0.3 | 15 ± 0 | 765 ± 6 | 731 ± 2 | 94 % ± 0 | 11.2 ± 0.2 | 9.6 ± 0.2 | 0 |
| t434-s44-c32 | 30 | 100 % ± 0 | 0 % ± 0 | 14.0 ± 0.3 | 0.0 ± 0.0 | 14 ± 0 | 737 ± 2 | 765 ± 8 | 75 % ± 1 | 18.9 ± 0.1 | 10.6 ± 0.1 | 0 |
| t434-c32-s48 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 17.7 ± 0.3 | 14 ± 0 | 775 ± 7 | 734 ± 2 | 96 % ± 0 | 10.2 ± 0.3 | 9.2 ± 0.1 | 0 |
| t434-s48-c32 | 30 | 100 % ± 0 | 0 % ± 0 | 18.6 ± 0.5 | 0.0 ± 0.0 | 14 ± 0 | 735 ± 2 | 760 ± 8 | 72 % ± 1 | 18.5 ± 0.1 | 12.1 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t434-c32-s32 semilla 48100: sprint → blue (5/0 vivos), normal → red (0/3 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 156 de 156 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t434-c32-s32: enemy:arrow=635 enemy:mob=129
- t434-s32-c32: enemy:arrow=824 enemy:mob=136
- t434-c32-s36: enemy:arrow=756 enemy:mob=139
- t434-s36-c32: enemy:arrow=892 enemy:mob=103
- t434-c32-s40: enemy:arrow=799 enemy:mob=160
- t434-s40-c32: enemy:arrow=864 enemy:mob=59
- t434-c32-s44: enemy:arrow=759 enemy:mob=201
- t434-s44-c32: enemy:arrow=852 enemy:mob=48
- t434-c32-s48: enemy:arrow=704 enemy:mob=256
- t434-s48-c32: enemy:arrow=859 enemy:mob=23

## Motivos de decisión (cambios registrados): ENGAGE 22111, NONE 22, OUT_OF_RANGE 83, SEEK_ENEMY 4, TOO_CLOSE 585

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t434-c32-s32: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
