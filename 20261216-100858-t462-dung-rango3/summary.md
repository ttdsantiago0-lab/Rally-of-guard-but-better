# Simulación Rally - lote 20261216-100858-t462-dung-rango3

Preset `t462-dung-rango3` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t462-dung-ac-v14 | 30 | 98 % ± 2 | 2 % ± 2 | 6.1 ± 0.3 | 0.0 ± 0.0 | 33 ± 7 | 356 ± 2 | 68 ± 5 | 68 % ± 1 | 7.0 ± 0.4 | 5.3 ± 0.3 | 0 |
| t462-dung-ac-v14-solo | 30 | 98 % ± 2 | 2 % ± 2 | 4.9 ± 0.2 | 0.1 ± 0.1 | 40 ± 7 | 361 ± 2 | 93 ± 4 | 70 % ± 1 | 7.3 ± 0.4 | 5.2 ± 0.3 | 0 |
| t462-dung-ac-v16 | 30 | 95 % ± 3 | 5 % ± 3 | 4.9 ± 0.2 | 0.1 ± 0.1 | 45 ± 10 | 416 ± 3 | 88 ± 5 | 75 % ± 1 | 7.7 ± 0.5 | 5.8 ± 0.4 | 0 |
| t462-dung-ac-v16-solo | 30 | 97 % ± 2 | 3 % ± 2 | 4.5 ± 0.2 | 0.1 ± 0.0 | 48 ± 8 | 420 ± 2 | 97 ± 3 | 71 % ± 1 | 8.1 ± 0.5 | 5.9 ± 0.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t462-dung-ac-v14 semilla 74700: sprint → blue (8/0 vivos), normal → blue (5/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t462-dung-ac-v14: enemy:mob=57
- t462-dung-ac-v14-solo: enemy:mob=94
- t462-dung-ac-v16: enemy:mob=92
- t462-dung-ac-v16-solo: enemy:mob=105

## Motivos de decisión (cambios registrados): ENGAGE 1360, LOW_HEALTH_RETREAT 472, NONE 1, SEEK_ENEMY 164, STUCK 57, TOO_CLOSE 557

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
