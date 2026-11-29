# Simulación Rally - lote 20261129-084357-t279-nomods-sync

Preset `t279-nomods-sync` · velocidad `sprint` · 17 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t279-600-nomods-nodrop | 8 | 50 % ± 0 | 50 % ± 0 | 34.0 ± 12.3 | 72.9 ± 10.4 | 180 ± 0 | 6031 ± 217 | 6746 ± 223 | 67 % ± 1 | 38.4 ± 1.0 | 21.6 ± 0.6 | 0 |
| t279-600-nomods-nodrop-nosync | 8 | 50 % ± 0 | 50 % ± 0 | 42.4 ± 8.6 | 56.1 ± 9.1 | 180 ± 0 | 6403 ± 182 | 6636 ± 160 | 67 % ± 1 | 39.4 ± 0.9 | 23.1 ± 0.5 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t279-600-nomods-nodrop semilla 24900: sprint → draw (1/62 vivos), normal → draw (29/75 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 16 de 16 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t279-600-nomods-nodrop: enemy:arrow=1933 enemy:mob=195
- t279-600-nomods-nodrop-nosync: enemy:arrow=1917 enemy:mob=144

## Motivos de decisión (cambios registrados): ENGAGE 19622, LOW_HEALTH_RETREAT 5078, MORALE_SHAKEN 7974, MORALE_WAVERING 3839, NONE 3507, ORDER_OVERRIDE 758, OUT_OF_RANGE 9169, RALLIED 1, REFUSE_ATTACK 2247, ROUTED_FLEE 4680, SEEK_ENEMY 587, STUCK 2, UNIT_BROKEN 1692

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t279-600-nomods-nodrop: 8/8 corridas llegaron al tope de tiempo
- t279-600-nomods-nodrop-nosync: 8/8 corridas llegaron al tope de tiempo
