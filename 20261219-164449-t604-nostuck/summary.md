# Simulación Rally - lote 20261219-164449-t604-nostuck

Preset `t604-nostuck` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t604-off-ns | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 7.3 ± 0.3 | 22 ± 1 | 313 ± 6 | 348 ± 1 | 85 % ± 1 | 20.4 ± 0.4 | 4.8 ± 0.1 | 0 |
| t604-m75-ns | 30 | 20 % ± 5 | 80 % ± 5 | 4.0 ± 0.9 | 8.4 ± 0.3 | 85 ± 14 | 286 ± 6 | 288 ± 15 | 84 % ± 1 | 19.1 ± 0.8 | 4.5 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t604-off-ns semilla 83600: sprint → red (0/8 vivos), normal → red (0/7 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 12 de 12 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t604-off-ns: enemy:arrow=381 enemy:mob=69
- t604-m75-ns: enemy:arrow=264 enemy:mob=67

## Motivos de decisión (cambios registrados): COUNTERATTACK 6, ENGAGE 3613, FOCUS_FIRE 313, FORMATION_HOLD 358, INSTRUCTION 915, MORALE_SHAKEN 1012, MORALE_WAVERING 100, NONE 56, OUT_OF_RANGE 569, PAIR_BOUND 386, REFUSE_ATTACK 96, ROUTED_FLEE 154, SEEK_ENEMY 120, SHOOT_AND_MOVE 218, TARGET_PRIORITY 1169, THREAT_MEMORY 43, TOO_CLOSE 36

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
