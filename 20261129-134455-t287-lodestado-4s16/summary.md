# Simulación Rally - lote 20261129-134455-t287-lodestado-4s16

Preset `t287-lodestado-4s16` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t287-1000-ctl | 30 | 48 % ± 2 | 52 % ± 2 | 103.9 ± 8.5 | 90.0 ± 9.2 | 180 ± 0 | 10733 ± 174 | 10466 ± 171 | 63 % ± 0 | 40.1 ± 0.8 | 26.7 ± 0.3 | 0 |
| t287-1000-4s16 | 30 | 50 % ± 0 | 50 % ± 0 | 196.5 ± 4.5 | 195.4 ± 3.6 | 180 ± 0 | 7997 ± 89 | 7970 ± 108 | 66 % ± 1 | 32.2 ± 0.4 | 27.3 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t287-1000-ctl semilla 28700: sprint → draw (153/1 vivos), normal → draw (79/117 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 59 de 59 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t287-1000-ctl: enemy:arrow=11151 enemy:mob=732
- t287-1000-4s16: enemy:arrow=7544 enemy:mob=1562

## Motivos de decisión (cambios registrados): COUNTERATTACK 71, ENGAGE 113813, LOW_HEALTH_RETREAT 31095, MORALE_SHAKEN 42013, MORALE_WAVERING 23376, NONE 21935, ORDER_OVERRIDE 4557, OUT_OF_RANGE 46741, RALLIED 42, REFUSE_ATTACK 11340, ROUTED_FLEE 30124, SEEK_ENEMY 8990, STUCK 152, TOO_CLOSE 197, UNIT_BROKEN 9733

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t287-1000-ctl: 29/30 corridas llegaron al tope de tiempo
- t287-1000-4s16: 30/30 corridas llegaron al tope de tiempo
