# Simulación Rally - lote 20261210-040014-t477-vado40

Preset `t477-vado40` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t477-rio-mantiene | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 22 ± 0 | 1089 ± 3 | 0 ± 0 | 94 % ± 0 | 19.8 ± 0.2 | 5.1 ± 0.2 | 0 |
| t477-llano-mantiene | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 22 ± 1 | 1087 ± 3 | 0 ± 0 | 93 % ± 1 | 12.1 ± 0.3 | 7.2 ± 0.3 | 0 |
| t477-rio-libre | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 20 ± 0 | 1083 ± 4 | 1 ± 1 | 96 % ± 0 | 9.9 ± 0.1 | 5.2 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t477-rio-mantiene semilla 57600: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Motivos de decisión (cambios registrados): ENGAGE 756, FORMATION_HOLD 10, INSTRUCTION 488, OUT_OF_RANGE 6, SEEK_ENEMY 24, TOO_CLOSE 22

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
