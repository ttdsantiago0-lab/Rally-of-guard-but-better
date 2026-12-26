# Simulación Rally - lote 20261226-030121-t667-calma-remata

Preset `t667-calma-remata` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t667-ign-v2 | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 240 ± 0 | 217 ± 1 | 45 ± 1 | 90 % ± 1 | 8.2 ± 0.3 | 19.4 ± 1.1 | 0 |
| t667-ign-c12 | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 240 ± 0 | 216 ± 1 | 40 ± 2 | 87 % ± 2 | 8.4 ± 0.3 | 18.6 ± 1.0 | 0 |
| t667-rem-v2 | 30 | 100 % ± 0 | 0 % ± 0 | 2.2 ± 0.1 | 0.0 ± 0.0 | 240 ± 0 | 215 ± 2 | 224 ± 11 | 90 % ± 1 | 8.5 ± 0.2 | 21.1 ± 1.3 | 0 |
| t667-rem-c12 | 30 | 100 % ± 0 | 0 % ± 0 | 2.3 ± 0.1 | 0.0 ± 0.0 | 240 ± 0 | 217 ± 1 | 215 ± 13 | 92 % ± 1 | 8.6 ± 0.2 | 22.5 ± 1.5 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t667-ign-v2 semilla 31300: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t667-rem-v2: enemy:mob=53
- t667-rem-c12: enemy:mob=51

## Motivos de decisión (cambios registrados): ENGAGE 620, FORMATION_HOLD 8, LOW_HEALTH_RETREAT 279, NONE 265, OUT_OF_RANGE 1, SEEK_ENEMY 103, TOO_CLOSE 3

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t667-ign-v2: 30/30 corridas llegaron al tope de tiempo
- t667-ign-c12: 30/30 corridas llegaron al tope de tiempo
- t667-rem-v2: 30/30 corridas llegaron al tope de tiempo
- t667-rem-c12: 30/30 corridas llegaron al tope de tiempo
