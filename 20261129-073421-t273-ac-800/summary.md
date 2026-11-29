# Simulación Rally - lote 20261129-073421-t273-ac-800

Preset `t273-ac-800` · velocidad `sprint` · 25 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t273-600-ac-nodrop | 8 | 69 % ± 9 | 31 % ± 9 | 71.5 ± 16.5 | 38.9 ± 14.4 | 170 ± 5 | 6591 ± 267 | 5966 ± 321 | 66 % ± 1 | 41.8 ± 1.8 | 21.5 ± 1.0 | 0 |
| t273-700-ac-nodrop | 8 | 56 % ± 6 | 44 % ± 6 | 48.4 ± 18.3 | 68.0 ± 16.1 | 167 ± 13 | 7388 ± 267 | 7766 ± 345 | 66 % ± 1 | 38.4 ± 1.2 | 22.9 ± 0.7 | 0 |
| t273-800-ac-nodrop | 8 | 56 % ± 6 | 44 % ± 6 | 80.1 ± 17.9 | 54.1 ± 14.3 | 177 ± 3 | 8961 ± 248 | 8435 ± 341 | 66 % ± 1 | 40.6 ± 1.4 | 24.2 ± 0.5 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t273-600-ac-nodrop semilla 27300: sprint → draw (2/57 vivos), normal → draw (104/10 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 24 de 24 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t273-600-ac-nodrop: enemy:arrow=1629 enemy:mob=199
- t273-700-ac-nodrop: enemy:arrow=2238 enemy:mob=175
- t273-800-ac-nodrop: enemy:arrow=2386 enemy:mob=173

## Motivos de decisión (cambios registrados): ENGAGE 32694, LOW_HEALTH_RETREAT 9530, MORALE_SHAKEN 12554, MORALE_WAVERING 6251, NONE 6972, ORDER_OVERRIDE 1068, OUT_OF_RANGE 15681, RALLIED 11, REFUSE_ATTACK 3439, ROUTED_FLEE 7930, SEEK_ENEMY 1731, STUCK 6, TOO_CLOSE 5, UNIT_BROKEN 2857

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t273-600-ac-nodrop: 5/8 corridas llegaron al tope de tiempo
- t273-700-ac-nodrop: 7/8 corridas llegaron al tope de tiempo
- t273-800-ac-nodrop: 7/8 corridas llegaron al tope de tiempo
