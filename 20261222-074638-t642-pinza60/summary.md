# Simulación Rally - lote 20261222-074638-t642-pinza60

Preset `t642-pinza60` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t642-d60-asalto | 30 | 100 % ± 0 | 0 % ± 0 | 15.3 ± 0.1 | 0.0 ± 0.0 | 43 ± 0 | 230 ± 1 | 42 ± 2 | 78 % ± 1 | 55.0 ± 0.1 | 7.5 ± 0.0 | 0 |
| t642-d60-pinza | 30 | 100 % ± 0 | 0 % ± 0 | 15.2 ± 0.2 | 0.0 ± 0.0 | 21 ± 0 | 232 ± 1 | 40 ± 2 | 66 % ± 1 | 55.0 ± 0.5 | 12.7 ± 0.2 | 0 |
| t642-d60r14-asalto | 30 | 100 % ± 0 | 0 % ± 0 | 14.2 ± 0.2 | 0.0 ± 0.0 | 49 ± 0 | 326 ± 1 | 85 ± 5 | 80 % ± 1 | 53.3 ± 0.1 | 7.6 ± 0.1 | 0 |
| t642-d60r14-pinza | 30 | 100 % ± 0 | 0 % ± 0 | 13.8 ± 0.2 | 0.0 ± 0.0 | 26 ± 1 | 328 ± 1 | 74 ± 4 | 70 % ± 1 | 52.1 ± 0.8 | 12.6 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t642-d60-asalto semilla 89900: sprint → blue (14/0 vivos), normal → blue (15/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Vínculos del plan (segundos ejecutados / saltados y por qué)
- t642-d60-pinza: linkStep:PINCER=485s
- t642-d60r14-pinza: linkStep:PINCER=630s

## Causas de muerte del bando azul (causa:tipo=bajas)
- t642-d60-asalto: enemy:arrow=21
- t642-d60-pinza: enemy:arrow=25
- t642-d60r14-asalto: enemy:arrow=54
- t642-d60r14-pinza: enemy:arrow=65 enemy:mob=1

## Motivos de decisión (cambios registrados): ENGAGE 2593, FOCUS_FIRE 381, FORMATION_HOLD 3463, INSTRUCTION 1450, LOW_HEALTH_RETREAT 654, MORALE_SHAKEN 1369, MORALE_WAVERING 118, NONE 9, OUT_OF_RANGE 1820, PAIR_BOUND 33, REFUSE_ATTACK 5, ROUTED_FLEE 1, SEEK_ENEMY 607, SHOOT_AND_MOVE 437, TARGET_PRIORITY 869, TOO_CLOSE 18, UNIT_BROKEN 9

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
