# Simulación Rally - lote 20261219-023625-t582-confianza

Preset `t582-confianza` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t582-ref | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 13.8 ± 0.4 | 11 ± 0 | 213 ± 4 | 342 ± 1 | 86 % ± 1 | 8.1 ± 0.1 | 8.8 ± 0.3 | 0 |
| t582-num | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 7.3 ± 0.2 | 13 ± 0 | 226 ± 3 | 344 ± 1 | 84 % ± 1 | 9.4 ± 0.2 | 9.3 ± 0.3 | 0 |
| t582-espejo | 30 | 97 % ± 3 | 3 % ± 3 | 6.8 ± 0.5 | 0.1 ± 0.1 | 12 ± 0 | 332 ± 1 | 280 ± 4 | 86 % ± 1 | 10.8 ± 0.2 | 11.1 ± 0.2 | 0 |
| t582-pelear | 30 | 47 % ± 6 | 53 % ± 6 | 1.4 ± 0.2 | 21.8 ± 2.7 | 111 ± 3 | 1789 ± 54 | 172 ± 5 | 93 % ± 1 | 15.5 ± 1.6 | 23.2 ± 2.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t582-ref semilla 82450: sprint → red (0/15 vivos), normal → red (0/12 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 52 de 52 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t582-ref: enemy:arrow=344 enemy:mob=106
- t582-num: enemy:arrow=405 enemy:mob=45
- t582-espejo: enemy:arrow=126 enemy:mob=119
- t582-pelear: enemy:mob=197

## Motivos de decisión (cambios registrados): COUNTERATTACK 45, DEGRADED_BUDGET 6, ENGAGE 5336, FOCUS_FIRE 20, LOW_HEALTH_RETREAT 1, MORALE_SHAKEN 1190, MORALE_WAVERING 72, NONE 15, OUTNUMBERED 52, OUT_OF_RANGE 103, PAIR_BOUND 648, REFUSE_ATTACK 64, ROUTED_FLEE 1, SEEK_ENEMY 31, SHOOT_AND_MOVE 263, STUCK 10, TARGET_PRIORITY 1795, THREAT_MEMORY 105, TOO_CLOSE 153

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t582-pelear: 18/30 corridas llegaron al tope de tiempo
