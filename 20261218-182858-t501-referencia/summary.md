# Simulación Rally - lote 20261218-182858-t501-referencia

Preset `t501-referencia` · velocidad `sprint` · 151 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t501-ref | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 13.8 ± 0.3 | 11 ± 0 | 214 ± 3 | 342 ± 1 | 87 % ± 1 | 8.3 ± 0.1 | 9.2 ± 0.2 | 0 |
| t501-sinvet | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 14.4 ± 0.3 | 10 ± 0 | 268 ± 4 | 338 ± 1 | 98 % ± 0 | 8.5 ± 0.1 | 9.5 ± 0.2 | 0 |
| t501-sincoord | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 14.9 ± 0.4 | 11 ± 0 | 205 ± 3 | 338 ± 1 | 89 % ± 1 | 8.6 ± 0.1 | 9.5 ± 0.3 | 0 |
| t501-mismo-material | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 12.5 ± 0.3 | 11 ± 0 | 228 ± 4 | 333 ± 1 | 85 % ± 1 | 7.9 ± 0.1 | 9.0 ± 0.2 | 0 |
| t501-mismo-numero | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 7.2 ± 0.1 | 13 ± 0 | 223 ± 3 | 343 ± 1 | 85 % ± 1 | 9.3 ± 0.1 | 9.1 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t501-ref semilla 80900: sprint → red (0/11 vivos), normal → red (0/15 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Causas de muerte del bando azul (causa:tipo=bajas)
- t501-ref: enemy:arrow=339 enemy:mob=111
- t501-sinvet: enemy:arrow=283 enemy:mob=167
- t501-sincoord: enemy:arrow=312 enemy:mob=138
- t501-mismo-material: enemy:arrow=354 enemy:mob=96
- t501-mismo-numero: enemy:arrow=416 enemy:mob=34

## Motivos de decisión (cambios registrados): COUNTERATTACK 128, DEGRADED_BUDGET 11, ENGAGE 8598, FOCUS_FIRE 1, MORALE_SHAKEN 2425, MORALE_WAVERING 94, NONE 25, OUTNUMBERED 130, OUT_OF_RANGE 6, PAIR_BOUND 670, REFUSE_ATTACK 78, SEEK_ENEMY 82, SHOOT_AND_MOVE 264, TARGET_PRIORITY 3272, THREAT_MEMORY 130, TOO_CLOSE 55

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
