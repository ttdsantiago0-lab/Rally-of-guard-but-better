# Simulación Rally - lote 20261210-044451-t484-vado-s4a4

Preset `t484-vado-s4a4` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t484-rio-mantiene | 30 | 100 % ± 0 | 0 % ± 0 | 3.9 ± 0.0 | 0.0 ± 0.0 | 56 ± 5 | 1092 ± 3 | 124 ± 2 | 92 % ± 1 | 17.5 ± 1.8 | 11.8 ± 1.2 | 0 |
| t484-llano-mantiene | 30 | 97 % ± 3 | 3 % ± 3 | 3.1 ± 0.2 | 0.4 ± 0.4 | 100 ± 9 | 1091 ± 7 | 141 ± 6 | 92 % ± 1 | 18.9 ± 1.8 | 22.3 ± 1.5 | 0 |
| t484-rio-libre | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 38 ± 0 | 1092 ± 3 | 119 ± 2 | 93 % ± 1 | 9.2 ± 0.2 | 9.5 ± 0.6 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t484-rio-mantiene semilla 58800: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 89 de 89 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t484-rio-mantiene: enemy:mob=122
- t484-llano-mantiene: enemy:mob=147
- t484-rio-libre: enemy:mob=120

## Motivos de decisión (cambios registrados): ENGAGE 1019, FORMATION_HOLD 244, INSTRUCTION 488, LOW_HEALTH_RETREAT 110, NONE 3, OUT_OF_RANGE 112, SEEK_ENEMY 534, TOO_CLOSE 40

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
