# Simulación Rally - lote 20261222-073659-t641-guerra

Preset `t641-guerra` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t641-g-asalto | 30 | 50 % ± 0 | 50 % ± 0 | 16.0 ± 0.0 | 10.0 ± 0.0 | 180 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 18.5 ± 0.0 | 5.3 ± 0.0 | 0 |
| t641-g-pinza | 30 | 63 % ± 4 | 37 % ± 4 | 15.6 ± 0.1 | 7.0 ± 0.8 | 143 ± 11 | 68 ± 19 | 29 ± 8 | 26 % ± 7 | 30.7 ± 1.5 | 6.8 ± 0.5 | 0 |
| t641-g-asalto-w | 30 | 100 % ± 0 | 0 % ± 0 | 13.3 ± 0.1 | 0.0 ± 0.0 | 14 ± 0 | 233 ± 1 | 105 ± 3 | 75 % ± 1 | 32.8 ± 0.3 | 8.9 ± 0.1 | 0 |
| t641-g-pinza-w | 30 | 100 % ± 0 | 0 % ± 0 | 13.4 ± 0.2 | 0.0 ± 0.0 | 14 ± 0 | 230 ± 1 | 107 ± 3 | 74 % ± 1 | 32.1 ± 0.2 | 9.3 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t641-g-asalto semilla 89900: sprint → draw (16/10 vivos), normal → draw (16/10 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Vínculos del plan (segundos ejecutados / saltados y por qué)
- t641-g-pinza: linkSkipped:PINCER:missing_cap=4s linkStep:PINCER=4143s
- t641-g-pinza-w: linkSkipped:PINCER:missing_cap=4s linkStep:PINCER=263s

## Causas de muerte del bando azul (causa:tipo=bajas)
- t641-g-pinza: enemy:arrow=10 enemy:mob=2
- t641-g-asalto-w: enemy:arrow=80
- t641-g-pinza-w: enemy:arrow=78

## Motivos de decisión (cambios registrados): COUNTERATTACK 6, ENGAGE 1915, FOCUS_FIRE 599, FORMATION_HOLD 2410, INSTRUCTION 1210, LOW_HEALTH_RETREAT 418, MORALE_SHAKEN 568, MORALE_WAVERING 61, OUT_OF_RANGE 775, PAIR_BOUND 69, REFUSE_ATTACK 3, ROUTED_FLEE 1, SEEK_ENEMY 1035, SHOOT_AND_MOVE 328, TARGET_PRIORITY 388, THREAT_MEMORY 4, TOO_CLOSE 31

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t641-g-asalto: 30/30 corridas llegaron al tope de tiempo
- t641-g-pinza: 22/30 corridas llegaron al tope de tiempo
