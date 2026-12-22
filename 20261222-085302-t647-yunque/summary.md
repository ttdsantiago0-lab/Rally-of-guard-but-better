# Simulación Rally - lote 20261222-085302-t647-yunque

Preset `t647-yunque` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t647-v-asalto | 30 | 100 % ± 0 | 0 % ± 0 | 24.0 ± 0.0 | 0.0 ± 0.0 | 11 ± 0 | 556 ± 2 | 2 ± 1 | 89 % ± 1 | 16.5 ± 0.2 | 8.5 ± 0.1 | 0 |
| t647-v-linea | 30 | 100 % ± 0 | 0 % ± 0 | 24.0 ± 0.0 | 0.0 ± 0.0 | 11 ± 0 | 556 ± 2 | 3 ± 1 | 88 % ± 1 | 16.3 ± 0.2 | 8.3 ± 0.1 | 0 |
| t647-v-yunque | 30 | 100 % ± 0 | 0 % ± 0 | 24.0 ± 0.0 | 0.0 ± 0.0 | 12 ± 0 | 551 ± 2 | 10 ± 1 | 85 % ± 1 | 14.5 ± 0.2 | 11.6 ± 0.1 | 0 |
| t647-g-asalto | 30 | 100 % ± 0 | 0 % ± 0 | 24.0 ± 0.0 | 0.0 ± 0.0 | 15 ± 0 | 460 ± 2 | 23 ± 2 | 74 % ± 1 | 18.8 ± 0.4 | 8.3 ± 0.1 | 0 |
| t647-g-linea | 30 | 100 % ± 0 | 0 % ± 0 | 24.0 ± 0.0 | 0.0 ± 0.0 | 15 ± 0 | 461 ± 1 | 26 ± 3 | 74 % ± 1 | 19.8 ± 0.4 | 8.3 ± 0.1 | 0 |
| t647-g-yunque | 30 | 100 % ± 0 | 0 % ± 0 | 23.9 ± 0.0 | 0.0 ± 0.0 | 15 ± 0 | 463 ± 1 | 29 ± 3 | 79 % ± 1 | 14.6 ± 0.4 | 10.6 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t647-v-asalto semilla 90100: sprint → blue (24/0 vivos), normal → blue (24/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Vínculos del plan (segundos ejecutados / saltados y por qué)
- t647-v-yunque: linkStep:AMBUSH=442s
- t647-g-yunque: linkStep:AMBUSH=574s

## Causas de muerte del bando azul (causa:tipo=bajas)
- t647-g-asalto: enemy:mob=1
- t647-g-yunque: enemy:mob=2

## Motivos de decisión (cambios registrados): COUNTERATTACK 4, DEGRADED_BUDGET 5, ENGAGE 10508, FOCUS_FIRE 3969, FORMATION_HOLD 4225, LOW_HEALTH_RETREAT 1847, MORALE_SHAKEN 1660, MORALE_WAVERING 375, NONE 79, OUT_OF_RANGE 3220, PAIR_BOUND 2039, REFUSE_ATTACK 189, ROUTED_FLEE 30, SEEK_ENEMY 3275, SHOOT_AND_MOVE 1174, TARGET_PRIORITY 3547, THREAT_MEMORY 14, TOO_CLOSE 92

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
