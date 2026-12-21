# Simulación Rally - lote 20261221-210104-t623-dist-caballo

Preset `t623-dist-caballo` · velocidad `sprint` · 130 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t623-m80 | 30 | 100 % ± 0 | 0 % ± 0 | 12.6 ± 0.3 | 0.0 ± 0.0 | 31 ± 1 | 457 ± 1 | 131 ± 6 | 80 % ± 1 | 32.3 ± 0.3 | 10.2 ± 0.2 | 1 |
| t623-p80 | 28 | 52 % ± 9 | 48 % ± 9 | 3.6 ± 0.7 | 2.3 ± 0.5 | 53 ± 5 | 413 ± 11 | 307 ± 10 | 77 % ± 1 | 34.7 ± 0.4 | 4.9 ± 0.2 | 10 |
| t623-m40 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 7.9 ± 0.3 | 26 ± 2 | 307 ± 6 | 349 ± 1 | 87 % ± 1 | 20.5 ± 0.5 | 5.4 ± 0.2 | 0 |
| t623-p40 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 7.6 ± 0.3 | 22 ± 1 | 310 ± 6 | 347 ± 1 | 86 % ± 1 | 20.1 ± 0.4 | 4.8 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t623-m80 semilla 85900: sprint → blue (13/0 vivos), normal → blue (11/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 45 de 45 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t623-m80: enemy:arrow=65 enemy:mob=7
- t623-p80: enemy:arrow=317 enemy:mob=3
- t623-m40: enemy:arrow=382 enemy:mob=68
- t623-p40: enemy:arrow=381 enemy:mob=69

## Motivos de decisión (cambios registrados): COUNTERATTACK 15, ENGAGE 7804, FOCUS_FIRE 528, FORMATION_HOLD 1109, INSTRUCTION 1950, MORALE_SHAKEN 2493, MORALE_WAVERING 616, NONE 104, OUT_OF_RANGE 1639, PAIR_BOUND 679, REFUSE_ATTACK 621, ROUTED_FLEE 276, SEEK_ENEMY 256, SHOOT_AND_MOVE 505, TARGET_PRIORITY 2006, THREAT_MEMORY 59, TOO_CLOSE 25, UNIT_BROKEN 9

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t623-p80 - 10 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t623-m80 - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
