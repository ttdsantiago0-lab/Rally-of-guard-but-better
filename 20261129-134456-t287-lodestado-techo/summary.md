# Simulación Rally - lote 20261129-134456-t287-lodestado-techo

Preset `t287-lodestado-techo` · velocidad `sprint` · 62 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t287-1000-ctl | 30 | 48 % ± 2 | 52 % ± 2 | 106.3 ± 9.3 | 92.8 ± 8.8 | 178 ± 2 | 10662 ± 176 | 10388 ± 183 | 64 % ± 1 | 39.3 ± 0.4 | 26.5 ± 0.3 | 0 |
| t287-1000-techo | 30 | 50 % ± 0 | 50 % ± 0 | 186.3 ± 4.9 | 207.3 ± 4.3 | 180 ± 0 | 7738 ± 120 | 8274 ± 135 | 74 % ± 1 | 29.9 ± 0.6 | 26.9 ± 0.2 | 1 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t287-1000-ctl semilla 28700: sprint → red (0/168 vivos), normal → red (0/187 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 59 de 59 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t287-1000-ctl: enemy:arrow=11065 enemy:mob=746
- t287-1000-techo: enemy:arrow=7556 enemy:mob=1855

## Motivos de decisión (cambios registrados): COUNTERATTACK 171, ENGAGE 114712, LOW_HEALTH_RETREAT 32105, MORALE_SHAKEN 45037, MORALE_WAVERING 25007, NONE 19806, ORDER_OVERRIDE 4497, OUT_OF_RANGE 45690, RALLIED 35, REFUSE_ATTACK 12770, ROUTED_FLEE 31418, SEEK_ENEMY 7750, STUCK 70, TOO_CLOSE 89, UNIT_BROKEN 10004

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t287-1000-techo - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- t287-1000-ctl: 29/30 corridas llegaron al tope de tiempo
- t287-1000-techo: 30/30 corridas llegaron al tope de tiempo
