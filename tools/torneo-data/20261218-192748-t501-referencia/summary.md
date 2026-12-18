# Simulación Rally - lote 20261218-192748-t501-referencia

Preset `t501-referencia` · velocidad `sprint` · 151 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t501-ref | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 13.7 ± 0.4 | 11 ± 0 | 218 ± 5 | 342 ± 1 | 88 % ± 1 | 8.1 ± 0.1 | 9.1 ± 0.2 | 0 |
| t501-sinvet | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 15.1 ± 0.4 | 10 ± 0 | 267 ± 4 | 338 ± 1 | 97 % ± 0 | 8.5 ± 0.1 | 9.5 ± 0.2 | 0 |
| t501-sincoord | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 15.2 ± 0.4 | 11 ± 0 | 204 ± 3 | 338 ± 1 | 87 % ± 1 | 8.4 ± 0.1 | 9.4 ± 0.3 | 0 |
| t501-mismo-material | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 12.3 ± 0.4 | 11 ± 0 | 232 ± 4 | 334 ± 1 | 85 % ± 1 | 8.1 ± 0.1 | 9.1 ± 0.3 | 0 |
| t501-mismo-numero | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 7.2 ± 0.2 | 13 ± 0 | 225 ± 4 | 344 ± 1 | 85 % ± 1 | 9.4 ± 0.2 | 9.3 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t501-ref semilla 81500: sprint → red (0/11 vivos), normal → red (0/15 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Causas de muerte del bando azul (causa:tipo=bajas)
- t501-ref: enemy:arrow=329 enemy:mob=121
- t501-sinvet: enemy:arrow=275 enemy:mob=175
- t501-sincoord: enemy:arrow=318 enemy:mob=132
- t501-mismo-material: enemy:arrow=353 enemy:mob=97
- t501-mismo-numero: enemy:arrow=395 enemy:mob=55

## Motivos de decisión (cambios registrados): COUNTERATTACK 122, DEGRADED_BUDGET 8, ENGAGE 8684, FOCUS_FIRE 2, MORALE_SHAKEN 2469, MORALE_WAVERING 101, NONE 25, OUTNUMBERED 113, OUT_OF_RANGE 8, PAIR_BOUND 664, REFUSE_ATTACK 72, SEEK_ENEMY 43, SHOOT_AND_MOVE 229, TARGET_PRIORITY 3288, THREAT_MEMORY 137, TOO_CLOSE 55

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
