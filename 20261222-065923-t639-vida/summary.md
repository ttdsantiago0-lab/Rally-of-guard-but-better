# Simulación Rally - lote 20261222-065923-t639-vida

Preset `t639-vida` · velocidad `sprint` · 25 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t639-g16 | 8 | 100 % ± 0 | 0 % ± 0 | 9.1 ± 0.4 | 0.0 ± 0.0 | 114 ± 0 | 366 ± 2 | 227 ± 7 | 86 % ± 2 | 36.7 ± 0.1 | 6.5 ± 0.1 | 0 |
| t639-g64 | 8 | 100 % ± 0 | 0 % ± 0 | 23.4 ± 0.7 | 0.0 ± 0.0 | 126 ± 0 | 1463 ± 7 | 1036 ± 22 | 92 % ± 1 | 40.1 ± 0.1 | 6.8 ± 0.0 | 0 |
| t639-g16-off | 8 | 63 % ± 8 | 38 % ± 8 | 12.6 ± 1.6 | 10.1 ± 2.9 | 166 ± 9 | 139 ± 68 | 98 ± 48 | 32 % ± 16 | 27.3 ± 1.5 | 6.3 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t639-g16 semilla 89750: sprint → blue (9/0 vivos), normal → blue (9/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 24 de 24 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t639-g16: enemy:arrow=53 enemy:mob=2
- t639-g64: enemy:arrow=246 enemy:mob=79
- t639-g16-off: enemy:arrow=22 enemy:mob=5

## Motivos de decisión (cambios registrados): COUNTERATTACK 138, DEGRADED_BUDGET 25, ENGAGE 2882, FORMATION_HOLD 4261, INSTRUCTION 8316, MORALE_SHAKEN 30, OUT_OF_RANGE 24, PAIR_BOUND 548, SEEK_ENEMY 1743, SHOOT_AND_MOVE 215, STUCK 1, TARGET_PRIORITY 2152, THREAT_MEMORY 185, TOO_CLOSE 58

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t639-g16-off: 6/8 corridas llegaron al tope de tiempo
