# Simulación Rally - lote 20261220-162728-t612-rout

Preset `t612-rout` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t612-ctl | 30 | 33 % ± 4 | 67 % ± 4 | 6.2 ± 0.9 | 8.8 ± 0.3 | 127 ± 14 | 275 ± 7 | 251 ± 15 | 85 % ± 1 | 19.2 ± 0.8 | 4.6 ± 0.1 | 0 |
| t612-rout | 30 | 63 % ± 9 | 37 % ± 9 | 6.6 ± 0.9 | 2.7 ± 0.7 | 57 ± 8 | 408 ± 14 | 242 ± 15 | 77 % ± 1 | 33.5 ± 2.6 | 4.8 ± 0.1 | 0 |
| t612-avz | 30 | 13 % ± 4 | 87 % ± 4 | 2.5 ± 0.8 | 8.5 ± 0.4 | 63 ± 13 | 293 ± 7 | 312 ± 12 | 84 % ± 1 | 17.8 ± 0.5 | 4.6 ± 0.1 | 0 |
| t612-rout-avz | 30 | 87 % ± 6 | 13 % ± 6 | 12.2 ± 0.9 | 1.4 ± 0.7 | 38 ± 2 | 440 ± 12 | 103 ± 20 | 74 % ± 1 | 28.7 ± 1.1 | 6.9 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t612-ctl semilla 83600: sprint → draw (6/7 vivos), normal → draw (6/7 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 74 de 74 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t612-ctl: enemy:arrow=220 enemy:mob=43
- t612-rout: enemy:arrow=194 enemy:mob=59
- t612-avz: enemy:arrow=296 enemy:mob=80
- t612-rout-avz: enemy:arrow=58 enemy:mob=25

## Motivos de decisión (cambios registrados): COUNTERATTACK 38, DEGRADED_BUDGET 3, ENGAGE 7599, FOCUS_FIRE 866, FORMATION_HOLD 1179, INSTRUCTION 3759, MORALE_SHAKEN 1618, MORALE_WAVERING 101, NONE 60, OUTNUMBERED 2, OUT_OF_RANGE 1958, PAIR_BOUND 902, REFUSE_ATTACK 94, ROUTED_FLEE 1085, SEEK_ENEMY 882, SHOOT_AND_MOVE 731, TARGET_PRIORITY 2517, THREAT_MEMORY 77, TOO_CLOSE 46, UNIT_BROKEN 62

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t612-ctl: 20/30 corridas llegaron al tope de tiempo
