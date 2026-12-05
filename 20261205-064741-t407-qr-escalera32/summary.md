# Simulación Rally - lote 20261205-064741-t407-qr-escalera32

Preset `t407-qr-escalera32` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t407-c32-s40 | 30 | 43 % ± 9 | 57 % ± 9 | 2.1 ± 0.6 | 2.6 ± 0.5 | 21 ± 1 | 902 ± 7 | 716 ± 9 | 90 % ± 1 | 15.3 ± 0.3 | 9.6 ± 0.2 | 0 |
| t407-s40-c32 | 30 | 30 % ± 9 | 70 % ± 9 | 1.2 ± 0.4 | 3.4 ± 0.6 | 21 ± 1 | 694 ± 9 | 914 ± 6 | 82 % ± 1 | 17.1 ± 0.2 | 8.1 ± 0.3 | 0 |
| t407-c32-s44 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 9.9 ± 0.6 | 19 ± 0 | 868 ± 12 | 742 ± 2 | 92 % ± 0 | 13.0 ± 0.2 | 9.8 ± 0.2 | 0 |
| t407-s44-c32 | 30 | 73 % ± 8 | 27 % ± 8 | 5.5 ± 0.9 | 0.7 ± 0.2 | 22 ± 1 | 738 ± 4 | 932 ± 15 | 76 % ± 1 | 18.4 ± 0.2 | 8.9 ± 0.3 | 0 |
| t407-c32-s48 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 16.8 ± 0.6 | 17 ± 0 | 824 ± 13 | 745 ± 2 | 93 % ± 0 | 10.7 ± 0.2 | 9.7 ± 0.2 | 0 |
| t407-s48-c32 | 30 | 100 % ± 0 | 0 % ± 0 | 14.8 ± 0.4 | 0.0 ± 0.0 | 18 ± 0 | 738 ± 2 | 858 ± 9 | 71 % ± 1 | 18.9 ± 0.2 | 11.7 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t407-c32-s40 semilla 42900: sprint → blue (2/0 vivos), normal → red (0/7 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 74 de 74 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t407-c32-s40: enemy:arrow=890 enemy:mob=6
- t407-s40-c32: enemy:arrow=1152 enemy:mob=13
- t407-c32-s44: enemy:arrow=950 enemy:mob=10
- t407-s44-c32: enemy:arrow=1140 enemy:mob=16
- t407-c32-s48: enemy:arrow=932 enemy:mob=28
- t407-s48-c32: enemy:arrow=985 enemy:mob=10

## Motivos de decisión (cambios registrados): ENGAGE 17164, NONE 53, OUT_OF_RANGE 239, TOO_CLOSE 3487

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t407-c32-s40: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
