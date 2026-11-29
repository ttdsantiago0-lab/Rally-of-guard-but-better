# Simulación Rally - lote 20261129-134457-t287-lodestado-2s8

Preset `t287-lodestado-2s8` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t287-1000-ctl | 30 | 50 % ± 2 | 50 % ± 2 | 101.1 ± 10.2 | 93.0 ± 10.9 | 178 ± 2 | 10674 ± 220 | 10489 ± 201 | 64 % ± 0 | 39.5 ± 0.6 | 26.1 ± 0.4 | 0 |
| t287-1000-2s8 | 30 | 50 % ± 0 | 50 % ± 0 | 165.9 ± 4.4 | 159.7 ± 6.3 | 180 ± 0 | 9056 ± 147 | 8936 ± 101 | 68 % ± 0 | 32.0 ± 0.5 | 27.1 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t287-1000-ctl semilla 28700: sprint → blue (102/0 vivos), normal → red (0/217 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 59 de 59 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t287-1000-ctl: enemy:arrow=11208 enemy:mob=760
- t287-1000-2s8: enemy:arrow=8269 enemy:mob=1753

## Motivos de decisión (cambios registrados): COUNTERATTACK 97, ENGAGE 112648, LOW_HEALTH_RETREAT 31428, MORALE_SHAKEN 42496, MORALE_WAVERING 22664, NONE 23334, ORDER_OVERRIDE 4340, OUT_OF_RANGE 50137, RALLIED 52, REFUSE_ATTACK 11894, ROUTED_FLEE 29687, SEEK_ENEMY 7511, STUCK 56, TOO_CLOSE 19, UNIT_BROKEN 10191

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t287-1000-ctl: 28/30 corridas llegaron al tope de tiempo
- t287-1000-2s8: 30/30 corridas llegaron al tope de tiempo
- t287-1000-ctl: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
