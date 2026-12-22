# Simulación Rally - lote 20261222-054450-t634-linea

Preset `t634-linea` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t634-avz | 30 | 50 % ± 0 | 50 % ± 0 | 15.0 ± 0.0 | 20.0 ± 0.0 | 180 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 28.0 ± 0.0 | 5.8 ± 0.0 | 0 |
| t634-avz-sc | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 10.3 ± 0.4 | 118 ± 0 | 276 ± 8 | 341 ± 1 | 91 % ± 1 | 40.4 ± 0.1 | 5.8 ± 0.0 | 0 |
| t634-avz-en | 30 | 50 % ± 0 | 50 % ± 0 | 8.0 ± 0.0 | 8.4 ± 0.4 | 180 ± 0 | 338 ± 7 | 163 ± 1 | 83 % ± 1 | 34.1 ± 0.1 | 4.2 ± 0.0 | 0 |
| t634-avz-sc-en | 30 | 13 % ± 5 | 87 % ± 5 | 1.0 ± 0.5 | 5.6 ± 0.5 | 129 ± 5 | 391 ± 8 | 332 ± 9 | 83 % ± 1 | 44.5 ± 0.6 | 4.7 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t634-avz semilla 87300: sprint → draw (15/20 vivos), normal → draw (15/20 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 67 de 67 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t634-avz-sc: enemy:arrow=280 enemy:mob=170
- t634-avz-en: enemy:arrow=184 enemy:mob=26
- t634-avz-sc-en: enemy:arrow=381 enemy:mob=40

## Motivos de decisión (cambios registrados): COUNTERATTACK 15, ENGAGE 7382, FOCUS_FIRE 49, FORMATION_HOLD 15649, INSTRUCTION 24388, MORALE_SHAKEN 600, MORALE_WAVERING 42, OUT_OF_RANGE 541, PAIR_BOUND 123, RALLIED 2, REFUSE_ATTACK 55, ROUTED_FLEE 20, SEEK_ENEMY 4023, SHOOT_AND_MOVE 101, STUCK 1, TARGET_PRIORITY 1037, THREAT_MEMORY 41, TOO_CLOSE 187

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t634-avz: 30/30 corridas llegaron al tope de tiempo
- t634-avz-en: 30/30 corridas llegaron al tope de tiempo
