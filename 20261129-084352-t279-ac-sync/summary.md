# Simulación Rally - lote 20261129-084352-t279-ac-sync

Preset `t279-ac-sync` · velocidad `sprint` · 17 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t279-600-ac-nodrop | 8 | 44 % ± 6 | 56 % ± 6 | 59.5 ± 10.9 | 53.4 ± 8.3 | 167 ± 13 | 6450 ± 165 | 6254 ± 178 | 67 % ± 1 | 40.0 ± 1.0 | 21.7 ± 0.5 | 0 |
| t279-600-ac-nodrop-nosync | 8 | 50 % ± 0 | 50 % ± 0 | 30.6 ± 8.1 | 78.9 ± 6.2 | 180 ± 0 | 5923 ± 155 | 6909 ± 121 | 68 % ± 1 | 37.7 ± 0.6 | 22.7 ± 1.8 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t279-600-ac-nodrop semilla 24900: sprint → red (0/89 vivos), normal → draw (14/86 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 15 de 15 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t279-600-ac-nodrop: enemy:arrow=1746 enemy:mob=178
- t279-600-ac-nodrop-nosync: enemy:arrow=2008 enemy:mob=147

## Motivos de decisión (cambios registrados): ENGAGE 19664, LOW_HEALTH_RETREAT 4771, MORALE_SHAKEN 8004, MORALE_WAVERING 3891, NONE 3429, ORDER_OVERRIDE 747, OUT_OF_RANGE 8979, RALLIED 6, REFUSE_ATTACK 2416, ROUTED_FLEE 4963, SEEK_ENEMY 664, STUCK 6, UNIT_BROKEN 1862

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t279-600-ac-nodrop: 7/8 corridas llegaron al tope de tiempo
- t279-600-ac-nodrop-nosync: 8/8 corridas llegaron al tope de tiempo
- t279-600-ac-nodrop: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
