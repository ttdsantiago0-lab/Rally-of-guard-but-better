# Simulación Rally - lote 20261222-063910-t637-plan1

Preset `t637-plan1` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t637-g16 | 30 | 60 % ± 4 | 40 % ± 4 | 14.2 ± 0.7 | 12.8 ± 1.2 | 168 ± 5 | 75 ± 28 | 50 ± 19 | 18 % ± 7 | 27.1 ± 0.8 | 6.2 ± 0.0 | 0 |
| t637-g64 | 30 | 50 % ± 0 | 50 % ± 0 | 64.0 ± 0.0 | 64.0 ± 0.0 | 300 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 20.0 ± 0.1 | 6.5 ± 0.0 | 0 |
| t637-h16 | 30 | 100 % ± 0 | 0 % ± 0 | 16.0 ± 0.0 | 0.0 ± 0.0 | 26 ± 0 | 586 ± 2 | 0 ± 0 | 84 % ± 1 | 36.0 ± 0.3 | 6.8 ± 0.0 | 0 |
| t637-g16-sc | 30 | 100 % ± 0 | 0 % ± 0 | 8.8 ± 0.3 | 0.0 ± 0.0 | 114 ± 0 | 369 ± 1 | 237 ± 4 | 88 % ± 1 | 36.6 ± 0.1 | 6.4 ± 0.0 | 0 |
| t637-g64-sc | 30 | 100 % ± 0 | 0 % ± 0 | 23.3 ± 0.4 | 0.0 ± 0.0 | 126 ± 0 | 1466 ± 3 | 1059 ± 9 | 92 % ± 0 | 39.9 ± 0.1 | 6.8 ± 0.0 | 0 |
| t637-h16-sc | 30 | 100 % ± 0 | 0 % ± 0 | 16.0 ± 0.0 | 0.0 ± 0.0 | 25 ± 0 | 590 ± 2 | 0 ± 0 | 85 % ± 1 | 36.5 ± 0.3 | 6.8 ± 0.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t637-g16 semilla 89500: sprint → draw (16/16 vivos), normal → blue (10/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t637-g16: enemy:arrow=49 enemy:mob=5
- t637-g16-sc: enemy:arrow=196 enemy:mob=21
- t637-g64-sc: enemy:arrow=959 enemy:mob=263

## Motivos de decisión (cambios registrados): COUNTERATTACK 441, DEGRADED_BUDGET 14, ENGAGE 10401, FOCUS_FIRE 284, FORMATION_HOLD 25803, INSTRUCTION 46141, MORALE_SHAKEN 88, OUTNUMBERED 2, OUT_OF_RANGE 634, PAIR_BOUND 2049, SEEK_ENEMY 10252, SHOOT_AND_MOVE 784, STUCK 1, TARGET_PRIORITY 7642, THREAT_MEMORY 687, TOO_CLOSE 222

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t637-g16: 24/30 corridas llegaron al tope de tiempo
- t637-g64: 30/30 corridas llegaron al tope de tiempo
- t637-g16: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
