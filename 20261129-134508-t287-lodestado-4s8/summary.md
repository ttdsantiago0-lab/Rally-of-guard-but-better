# Simulación Rally - lote 20261129-134508-t287-lodestado-4s8

Preset `t287-lodestado-4s8` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t287-1000-ctl | 30 | 50 % ± 0 | 50 % ± 0 | 91.3 ± 7.7 | 103.7 ± 9.1 | 180 ± 0 | 10441 ± 180 | 10763 ± 153 | 64 % ± 0 | 38.9 ± 0.5 | 26.5 ± 0.3 | 0 |
| t287-1000-4s8 | 30 | 50 % ± 0 | 50 % ± 0 | 200.2 ± 4.9 | 206.3 ± 4.2 | 180 ± 0 | 7733 ± 106 | 7922 ± 118 | 64 % ± 1 | 29.6 ± 0.4 | 27.5 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t287-1000-ctl semilla 28700: sprint → draw (95/2 vivos), normal → draw (26/149 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 60 de 60 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t287-1000-ctl: enemy:arrow=11541 enemy:mob=719
- t287-1000-4s8: enemy:arrow=7610 enemy:mob=1383

## Motivos de decisión (cambios registrados): COUNTERATTACK 427, ENGAGE 114121, LOW_HEALTH_RETREAT 31011, MORALE_SHAKEN 42208, MORALE_WAVERING 23577, NONE 22060, ORDER_OVERRIDE 4665, OUT_OF_RANGE 46059, RALLIED 46, REFUSE_ATTACK 11279, ROUTED_FLEE 30746, SEEK_ENEMY 9063, STUCK 142, TOO_CLOSE 221, UNIT_BROKEN 9775

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t287-1000-ctl: 30/30 corridas llegaron al tope de tiempo
- t287-1000-ctl: pico de Rally 23 ms en un tick (media de picos)
- t287-1000-4s8: 30/30 corridas llegaron al tope de tiempo
- t287-1000-4s8: pico de Rally 22 ms en un tick (media de picos)
