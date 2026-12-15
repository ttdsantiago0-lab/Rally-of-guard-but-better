# Simulación Rally - lote 20261215-100314-t501-referencia

Preset `t501-referencia` · velocidad `sprint` · 151 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t501-ref | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 13.6 ± 0.4 | 11 ± 0 | 214 ± 4 | 338 ± 1 | 84 % ± 1 | 8.1 ± 0.1 | 8.9 ± 0.2 | 0 |
| t501-sinvet | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 14.3 ± 0.4 | 10 ± 0 | 272 ± 3 | 337 ± 1 | 98 % ± 1 | 8.5 ± 0.1 | 9.5 ± 0.2 | 0 |
| t501-sincoord | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 15.2 ± 0.3 | 11 ± 0 | 206 ± 3 | 340 ± 1 | 90 % ± 1 | 8.5 ± 0.1 | 9.8 ± 0.3 | 0 |
| t501-mismo-material | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 13.2 ± 0.4 | 11 ± 0 | 219 ± 4 | 334 ± 1 | 84 % ± 1 | 7.9 ± 0.1 | 8.8 ± 0.2 | 0 |
| t501-mismo-numero | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 6.9 ± 0.2 | 13 ± 0 | 230 ± 4 | 342 ± 1 | 85 % ± 1 | 9.6 ± 0.2 | 9.4 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t501-ref semilla 62900: sprint → red (0/14 vivos), normal → red (0/12 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Causas de muerte del bando azul (causa:tipo=bajas)
- t501-ref: enemy:arrow=318 enemy:mob=132
- t501-sinvet: enemy:arrow=289 enemy:mob=161
- t501-sincoord: enemy:arrow=320 enemy:mob=130
- t501-mismo-material: enemy:arrow=342 enemy:mob=108
- t501-mismo-numero: enemy:arrow=414 enemy:mob=36

## Motivos de decisión (cambios registrados): COUNTERATTACK 112, DEGRADED_BUDGET 3, ENGAGE 8632, FOCUS_FIRE 4, MORALE_SHAKEN 2456, MORALE_WAVERING 96, NONE 28, OUTNUMBERED 120, OUT_OF_RANGE 3, PAIR_BOUND 650, REFUSE_ATTACK 71, ROUTED_FLEE 1, SEEK_ENEMY 56, SHOOT_AND_MOVE 295, TARGET_PRIORITY 3287, THREAT_MEMORY 123, TOO_CLOSE 54

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
