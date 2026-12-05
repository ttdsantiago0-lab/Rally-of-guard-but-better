# Simulación Rally - lote 20261205-090301-t421-dung-v24

Preset `t421-dung-v24` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t421-dung-ac-v24 | 30 | 82 % ± 4 | 18 % ± 4 | 4.0 ± 0.0 | 0.9 ± 0.2 | 92 ± 13 | 613 ± 7 | 103 ± 0 | 81 % ± 1 | 11.0 ± 0.3 | 7.6 ± 0.6 | 0 |
| t421-dung-ac-v24-solo | 30 | 80 % ± 5 | 20 % ± 5 | 4.0 ± 0.0 | 0.9 ± 0.3 | 96 ± 13 | 612 ± 7 | 103 ± 0 | 80 % ± 1 | 11.5 ± 0.3 | 7.9 ± 0.6 | 0 |
| t421-dung-nada-v24 | 30 | 100 % ± 0 | 0 % ± 0 | 3.9 ± 0.0 | 0.0 ± 0.0 | 22 ± 0 | 666 ± 2 | 105 ± 1 | 94 % ± 1 | 10.4 ± 0.7 | 11.2 ± 0.6 | 0 |
| t421-dung-nada-v24-solo | 30 | 100 % ± 0 | 0 % ± 0 | 3.9 ± 0.0 | 0.0 ± 0.0 | 24 ± 0 | 656 ± 2 | 106 ± 2 | 90 % ± 1 | 9.9 ± 0.2 | 11.7 ± 0.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t421-dung-ac-v24 semilla 44200: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t421-dung-ac-v24: enemy:mob=120
- t421-dung-ac-v24-solo: enemy:mob=120
- t421-dung-nada-v24: enemy:mob=122
- t421-dung-nada-v24-solo: enemy:mob=122

## Motivos de decisión (cambios registrados): ENGAGE 1309, LOW_HEALTH_RETREAT 372, NONE 7, OUT_OF_RANGE 65, SEEK_ENEMY 16, TOO_CLOSE 302

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
