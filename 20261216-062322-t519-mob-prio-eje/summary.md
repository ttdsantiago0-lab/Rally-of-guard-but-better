# Simulación Rally - lote 20261216-062322-t519-mob-prio-eje

Preset `t519-mob-prio-eje` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t519-skel48-4g-base | 30 | 100 % ± 0 | 0 % ± 0 | 3.7 ± 0.1 | 0.0 ± 0.0 | 56 ± 2 | 264 ± 8 | 42 ± 3 | 87 % ± 1 | 18.2 ± 0.4 | 14.8 ± 0.8 | 0 |
| t519-skel48-4g-sinprio | 30 | 100 % ± 0 | 0 % ± 0 | 3.4 ± 0.1 | 0.0 ± 0.0 | 56 ± 2 | 258 ± 6 | 45 ± 2 | 87 % ± 1 | 17.9 ± 0.5 | 14.2 ± 0.7 | 0 |
| t519-skel72-4g-base | 30 | 100 % ± 0 | 0 % ± 0 | 3.4 ± 0.1 | 0.0 ± 0.0 | 59 ± 2 | 255 ± 6 | 48 ± 3 | 90 % ± 1 | 17.7 ± 0.4 | 14.9 ± 0.7 | 0 |
| t519-skel72-4g-sinprio | 30 | 97 % ± 3 | 3 % ± 3 | 3.5 ± 0.2 | 0.1 ± 0.1 | 58 ± 1 | 264 ± 5 | 51 ± 3 | 90 % ± 2 | 17.1 ± 0.5 | 12.4 ± 0.6 | 0 |
| t519-wskel16-8g-base | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 13 ± 0 | 375 ± 2 | 14 ± 1 | 90 % ± 1 | 13.6 ± 0.1 | 6.8 ± 0.1 | 0 |
| t519-wskel16-8g-sinprio | 30 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.0 | 0.0 ± 0.0 | 13 ± 0 | 376 ± 2 | 14 ± 2 | 90 % ± 1 | 13.2 ± 0.1 | 6.6 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t519-skel48-4g-base semilla 69500: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 179 de 179 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t519-skel48-4g-base: enemy:arrow=10
- t519-skel48-4g-sinprio: enemy:arrow=18
- t519-skel72-4g-base: enemy:arrow=17
- t519-skel72-4g-sinprio: enemy:arrow=16
- t519-wskel16-8g-base: enemy:mob=1
- t519-wskel16-8g-sinprio: enemy:mob=2

## Motivos de decisión (cambios registrados): COUNTERATTACK 5, COVER_AVAILABLE 17, ENGAGE 2525, FOCUS_FIRE 158, LOW_HEALTH_RETREAT 511, MORALE_SHAKEN 120, MORALE_WAVERING 21, NONE 59, OUTNUMBERED 2161, OUT_OF_RANGE 594, PAIR_BOUND 614, ROUTED_FLEE 1, SEEK_ENEMY 1947, SHOOT_AND_MOVE 475, TARGET_PRIORITY 1019, THREAT_MEMORY 21, TOO_CLOSE 7

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
