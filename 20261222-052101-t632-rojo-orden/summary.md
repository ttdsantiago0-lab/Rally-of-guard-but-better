# Simulación Rally - lote 20261222-052101-t632-rojo-orden

Preset `t632-rojo-orden` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t632-drv | 30 | 97 % ± 2 | 3 % ± 2 | 12.0 ± 0.3 | 0.1 ± 0.1 | 42 ± 7 | 457 ± 2 | 136 ± 7 | 80 % ± 1 | 32.4 ± 0.3 | 9.8 ± 0.3 | 0 |
| t632-avz | 30 | 50 % ± 0 | 50 % ± 0 | 15.0 ± 0.0 | 20.0 ± 0.0 | 180 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 28.0 ± 0.0 | 5.8 ± 0.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t632-drv semilla 87300: sprint → blue (14/0 vivos), normal → blue (11/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 60 de 60 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t632-drv: enemy:arrow=74 enemy:mob=16

## Motivos de decisión (cambios registrados): ENGAGE 1660, FOCUS_FIRE 29, FORMATION_HOLD 4361, INSTRUCTION 5884, MORALE_SHAKEN 620, MORALE_WAVERING 202, NONE 2, OUT_OF_RANGE 346, PAIR_BOUND 103, REFUSE_ATTACK 198, ROUTED_FLEE 99, SEEK_ENEMY 1324, SHOOT_AND_MOVE 73, STUCK 1, TARGET_PRIORITY 298, THREAT_MEMORY 2

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t632-avz: 30/30 corridas llegaron al tope de tiempo
