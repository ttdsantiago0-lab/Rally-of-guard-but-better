# Simulación Rally - lote 20261222-081718-t644-pinzamarcha

Preset `t644-pinzamarcha` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t644-asalto | 30 | 98 % ± 2 | 2 % ± 2 | 13.9 ± 0.4 | 0.0 ± 0.0 | 56 ± 6 | 324 ± 1 | 94 ± 10 | 80 % ± 1 | 52.8 ± 0.4 | 7.7 ± 0.1 | 0 |
| t644-pinza-hold | 30 | 100 % ± 0 | 0 % ± 0 | 13.6 ± 0.2 | 0.0 ± 0.0 | 25 ± 0 | 327 ± 1 | 83 ± 4 | 72 % ± 1 | 49.4 ± 0.7 | 12.5 ± 0.2 | 0 |
| t644-pinza-march | 30 | 88 % ± 5 | 12 % ± 5 | 10.1 ± 0.8 | 0.8 ± 0.3 | 66 ± 14 | 324 ± 2 | 179 ± 17 | 77 % ± 1 | 40.8 ± 1.2 | 11.7 ± 0.6 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t644-asalto semilla 89900: sprint → blue (14/0 vivos), normal → blue (13/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 89 de 89 corridas ✓

## Vínculos del plan (segundos ejecutados / saltados y por qué)
- t644-pinza-hold: linkStep:PINCER=593s
- t644-pinza-march: linkStep:PINCER=740s

## Causas de muerte del bando azul (causa:tipo=bajas)
- t644-asalto: enemy:arrow=63
- t644-pinza-hold: enemy:arrow=66 enemy:mob=5
- t644-pinza-march: enemy:arrow=156 enemy:mob=22

## Motivos de decisión (cambios registrados): COUNTERATTACK 5, ENGAGE 2614, FOCUS_FIRE 222, FORMATION_HOLD 2552, INSTRUCTION 1274, LOW_HEALTH_RETREAT 753, MORALE_SHAKEN 1300, MORALE_WAVERING 183, NONE 1, ORDER_OVERRIDE 585, OUT_OF_RANGE 1252, PAIR_BOUND 119, RALLIED 120, REFUSE_ATTACK 36, ROUTED_FLEE 145, SEEK_ENEMY 570, SHOOT_AND_MOVE 350, TARGET_PRIORITY 987, THREAT_MEMORY 11, TOO_CLOSE 61, UNIT_BROKEN 21

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
