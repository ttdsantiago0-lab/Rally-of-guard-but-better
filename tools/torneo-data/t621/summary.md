# Simulación Rally - lote 20261221-203742-t621-cebo-fwd

Preset `t621-cebo-fwd` · velocidad `sprint` · 149 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t621-m0 | 30 | 100 % ± 0 | 0 % ± 0 | 11.8 ± 0.4 | 0.0 ± 0.0 | 33 ± 1 | 460 ± 1 | 144 ± 9 | 81 % ± 1 | 32.6 ± 0.3 | 10.1 ± 0.3 | 3 |
| t621-m-fila | 30 | 3 % ± 3 | 97 % ± 3 | 0.2 ± 0.2 | 8.5 ± 0.5 | 39 ± 3 | 300 ± 9 | 340 ± 2 | 77 % ± 1 | 29.2 ± 0.3 | 10.8 ± 0.5 | 2 |
| t621-m-fwd | 25 | 16 % ± 6 | 84 % ± 6 | 0.6 ± 0.3 | 5.6 ± 0.6 | 97 ± 10 | 390 ± 9 | 341 ± 3 | 81 % ± 1 | 34.3 ± 0.4 | 7.5 ± 0.5 | 17 |
| t621-p-fwd | 23 | 9 % ± 6 | 91 % ± 6 | 0.3 ± 0.2 | 6.6 ± 0.6 | 58 ± 5 | 350 ± 12 | 344 ± 3 | 78 % ± 1 | 31.3 ± 0.8 | 9.5 ± 0.6 | 18 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t621-m0 semilla 85100: sprint → blue (14/0 vivos), normal → blue (12/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 39 de 39 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t621-m0: enemy:arrow=86 enemy:mob=9
- t621-m-fila: enemy:arrow=315 enemy:mob=128 env:inWall=1
- t621-m-fwd: enemy:arrow=292 enemy:mob=67
- t621-p-fwd: enemy:arrow=264 enemy:mob=75

## Motivos de decisión (cambios registrados): COUNTERATTACK 10, COVER_AVAILABLE 685, ENGAGE 10262, FOCUS_FIRE 42, FORMATION_HOLD 3528, INSTRUCTION 9454, MORALE_SHAKEN 2922, MORALE_WAVERING 1470, NONE 822, ORDER_OVERRIDE 5466, OUT_OF_RANGE 1486, PAIR_BOUND 392, REFUSE_ATTACK 1550, ROUTED_FLEE 761, SEEK_ENEMY 1909, SHOOT_AND_MOVE 700, TARGET_PRIORITY 1933, THREAT_MEMORY 41, TOO_CLOSE 70

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t621-m-fila - 2 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t621-m-fwd - 17 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t621-p-fwd - 18 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t621-m0 - 3 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
