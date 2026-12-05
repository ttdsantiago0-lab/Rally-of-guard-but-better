# Simulación Rally - lote 20261205-083951-t419-qr-mixto8

Preset `t419-qr-mixto8` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t419-c8-s8 | 30 | 93 % ± 5 | 7 % ± 5 | 2.6 ± 0.2 | 0.1 ± 0.1 | 12 ± 0 | 186 ± 1 | 150 ± 4 | 88 % ± 1 | 14.9 ± 0.2 | 6.0 ± 0.2 | 0 |
| t419-s8-c8 | 30 | 3 % ± 3 | 97 % ± 3 | 0.1 ± 0.1 | 2.9 ± 0.2 | 12 ± 0 | 144 ± 3 | 187 ± 1 | 81 % ± 1 | 14.1 ± 0.3 | 5.6 ± 0.1 | 0 |
| t419-c8-s9 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 4.2 ± 0.1 | 11 ± 0 | 128 ± 3 | 185 ± 1 | 77 % ± 1 | 9.1 ± 0.2 | 5.9 ± 0.2 | 0 |
| t419-s9-c8 | 30 | 47 % ± 9 | 53 % ± 9 | 1.0 ± 0.2 | 1.0 ± 0.2 | 14 ± 0 | 170 ± 4 | 201 ± 3 | 80 % ± 1 | 14.5 ± 0.3 | 6.4 ± 0.2 | 0 |
| t419-c8-s10 | 30 | 3 % ± 3 | 97 % ± 3 | 0.0 ± 0.0 | 5.6 ± 0.5 | 11 ± 0 | 167 ± 5 | 184 ± 1 | 96 % ± 1 | 7.8 ± 0.2 | 6.0 ± 0.2 | 0 |
| t419-s10-c8 | 30 | 100 % ± 0 | 0 % ± 0 | 5.7 ± 0.4 | 0.0 ± 0.0 | 11 ± 0 | 186 ± 1 | 165 ± 5 | 86 % ± 1 | 10.0 ± 0.2 | 8.8 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t419-c8-s8 semilla 42900: sprint → blue (4/0 vivos), normal → blue (2/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 74 de 74 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t419-c8-s8: enemy:arrow=162
- t419-s8-c8: enemy:arrow=238
- t419-c8-s9: enemy:arrow=226 enemy:mob=14
- t419-s9-c8: enemy:arrow=239
- t419-c8-s10: enemy:arrow=160 enemy:mob=79
- t419-s10-c8: enemy:arrow=118 enemy:mob=11

## Motivos de decisión (cambios registrados): ENGAGE 3325, NONE 4, SEEK_ENEMY 9, TOO_CLOSE 268

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
