# Simulación Rally - lote 20261227-175342-t694-reg-rout

Preset `t694-reg-rout` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t694-rout | 30 | 90 % ± 4 | 10 % ± 4 | 16.8 ± 0.4 | 0.2 ± 0.1 | 68 ± 11 | 456 ± 1 | 159 ± 8 | 69 % ± 1 | 39.8 ± 1.8 | 5.1 ± 0.1 | 0 |
| t694-rout-off | 30 | 50 % ± 0 | 50 % ± 0 | 17.0 ± 0.3 | 10.4 ± 0.3 | 180 ± 0 | 239 ± 5 | 158 ± 9 | 84 % ± 1 | 16.8 ± 0.9 | 4.9 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t694-rout semilla 97100: sprint → blue (13/0 vivos), normal → blue (17/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 60 de 60 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t694-rout: enemy:arrow=82 enemy:mob=15
- t694-rout-off: enemy:arrow=74 enemy:mob=16

## Motivos de decisión (cambios registrados): COUNTERATTACK 9, DEGRADED_BUDGET 1, ENGAGE 3371, FOCUS_FIRE 552, FORMATION_HOLD 480, INSTRUCTION 1220, MORALE_SHAKEN 628, OUT_OF_RANGE 950, PAIR_BOUND 480, ROUTED_FLEE 920, SEEK_ENEMY 297, SHOOT_AND_MOVE 339, TARGET_PRIORITY 1222, THREAT_MEMORY 7, TOO_CLOSE 4

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t694-rout-off: 30/30 corridas llegaron al tope de tiempo
