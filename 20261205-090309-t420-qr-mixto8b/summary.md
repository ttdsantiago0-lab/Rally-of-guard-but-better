# Simulación Rally - lote 20261205-090309-t420-qr-mixto8b

Preset `t420-qr-mixto8b` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t420-c8-s8 | 30 | 80 % ± 7 | 20 % ± 7 | 2.2 ± 0.3 | 0.4 ± 0.2 | 12 ± 0 | 182 ± 2 | 150 ± 5 | 88 % ± 1 | 14.6 ± 0.4 | 5.9 ± 0.2 | 0 |
| t420-s8-c8 | 30 | 13 % ± 6 | 87 % ± 6 | 0.3 ± 0.2 | 2.6 ± 0.2 | 12 ± 0 | 146 ± 4 | 187 ± 3 | 82 % ± 1 | 14.3 ± 0.4 | 5.5 ± 0.1 | 0 |
| t420-c8-s9 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 4.4 ± 0.2 | 11 ± 0 | 123 ± 3 | 187 ± 1 | 76 % ± 2 | 8.9 ± 0.2 | 6.1 ± 0.2 | 0 |
| t420-s9-c8 | 30 | 20 % ± 7 | 80 % ± 7 | 0.6 ± 0.2 | 1.7 ± 0.2 | 14 ± 0 | 161 ± 3 | 202 ± 4 | 79 % ± 1 | 13.8 ± 0.2 | 6.3 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t420-c8-s8 semilla 44000: sprint → blue (1/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 34 de 34 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t420-c8-s8: enemy:arrow=173
- t420-s8-c8: enemy:arrow=232
- t420-c8-s9: enemy:arrow=229 enemy:mob=11
- t420-s9-c8: enemy:arrow=252

## Motivos de decisión (cambios registrados): ENGAGE 2264, NONE 3, SEEK_ENEMY 3, TOO_CLOSE 275

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
