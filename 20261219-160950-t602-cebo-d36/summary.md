# Simulación Rally - lote 20261219-160950-t602-cebo-d36

Preset `t602-cebo-d36` · velocidad `sprint` · 93 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t602-c0 | 30 | 3 % ± 3 | 97 % ± 3 | 0.1 ± 0.1 | 7.7 ± 0.4 | 22 ± 1 | 308 ± 9 | 349 ± 2 | 85 % ± 1 | 20.5 ± 0.4 | 4.7 ± 0.1 | 0 |
| t602-c2 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 7.3 ± 0.3 | 41 ± 1 | 333 ± 8 | 346 ± 1 | 84 % ± 1 | 28.9 ± 0.7 | 8.6 ± 0.3 | 2 |
| t602-c4 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 14.4 ± 0.5 | 35 ± 1 | 206 ± 7 | 343 ± 1 | 86 % ± 1 | 24.2 ± 1.0 | 7.3 ± 0.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t602-c0 semilla 83700: sprint → red (0/9 vivos), normal → red (0/5 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 1 de 1 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t602-c0: enemy:arrow=387 enemy:mob=61
- t602-c2: enemy:arrow=303 enemy:mob=147
- t602-c4: enemy:arrow=197 enemy:mob=253

## Motivos de decisión (cambios registrados): COUNTERATTACK 29, ENGAGE 6209, FOCUS_FIRE 193, FORMATION_HOLD 940, INSTRUCTION 3623, MORALE_SHAKEN 1718, MORALE_WAVERING 539, NONE 471, ORDER_OVERRIDE 1786, OUT_OF_RANGE 642, PAIR_BOUND 428, REFUSE_ATTACK 539, ROUTED_FLEE 219, SEEK_ENEMY 348, SHOOT_AND_MOVE 454, TARGET_PRIORITY 1365, THREAT_MEMORY 130, TOO_CLOSE 143, UNIT_BROKEN 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t602-c2 - 2 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
