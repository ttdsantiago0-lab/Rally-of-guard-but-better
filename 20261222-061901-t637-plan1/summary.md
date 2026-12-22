# Simulación Rally - lote 20261222-061901-t637-plan1

Preset `t637-plan1` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t637-g16 | 30 | 63 % ± 4 | 37 % ± 4 | 14.2 ± 0.6 | 11.7 ± 1.3 | 164 ± 5 | 98 ± 30 | 61 ± 19 | 24 % ± 7 | 27.6 ± 0.8 | 6.3 ± 0.0 | 0 |
| t637-g64 | 30 | 50 % ± 0 | 50 % ± 0 | 64.0 ± 0.0 | 64.0 ± 0.0 | 300 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 20.1 ± 0.1 | 6.5 ± 0.0 | 0 |
| t637-h16 | 30 | 100 % ± 0 | 0 % ± 0 | 16.0 ± 0.0 | 0.0 ± 0.0 | 26 ± 0 | 588 ± 2 | 0 ± 0 | 85 % ± 1 | 36.0 ± 0.2 | 6.8 ± 0.0 | 0 |
| t637-g16-sc | 30 | 100 % ± 0 | 0 % ± 0 | 9.2 ± 0.4 | 0.0 ± 0.0 | 115 ± 0 | 368 ± 1 | 228 ± 6 | 86 % ± 1 | 36.6 ± 0.1 | 6.4 ± 0.0 | 0 |
| t637-g64-sc | 30 | 100 % ± 0 | 0 % ± 0 | 24.1 ± 0.4 | 0.0 ± 0.0 | 126 ± 0 | 1463 ± 2 | 1044 ± 9 | 93 % ± 0 | 39.8 ± 0.1 | 6.8 ± 0.0 | 0 |
| t637-h16-sc | 30 | 100 % ± 0 | 0 % ± 0 | 16.0 ± 0.0 | 0.0 ± 0.0 | 25 ± 0 | 589 ± 2 | 0 ± 0 | 83 % ± 1 | 36.1 ± 0.3 | 6.8 ± 0.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t637-g16 semilla 89300: sprint → draw (16/16 vivos), normal → draw (16/16 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t637-g16: enemy:arrow=49 enemy:mob=5
- t637-g16-sc: enemy:arrow=180 enemy:mob=23
- t637-g64-sc: enemy:arrow=962 enemy:mob=236

## Motivos de decisión (cambios registrados): COUNTERATTACK 435, DEGRADED_BUDGET 16, ENGAGE 10810, FOCUS_FIRE 306, FORMATION_HOLD 25867, INSTRUCTION 46758, MORALE_SHAKEN 148, OUTNUMBERED 1, OUT_OF_RANGE 612, PAIR_BOUND 2098, SEEK_ENEMY 10352, SHOOT_AND_MOVE 884, STUCK 6, TARGET_PRIORITY 7712, THREAT_MEMORY 636, TOO_CLOSE 235

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t637-g16: 22/30 corridas llegaron al tope de tiempo
- t637-g64: 30/30 corridas llegaron al tope de tiempo
