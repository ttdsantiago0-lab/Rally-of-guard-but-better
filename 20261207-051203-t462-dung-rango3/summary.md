# Simulación Rally - lote 20261207-051203-t462-dung-rango3

Preset `t462-dung-rango3` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t462-dung-ac-v14 | 30 | 97 % ± 2 | 3 % ± 2 | 6.5 ± 0.2 | 0.1 ± 0.1 | 37 ± 8 | 354 ± 3 | 64 ± 4 | 64 % ± 1 | 6.9 ± 0.3 | 5.3 ± 0.3 | 0 |
| t462-dung-ac-v14-solo | 30 | 97 % ± 2 | 3 % ± 2 | 5.1 ± 0.2 | 0.2 ± 0.1 | 41 ± 8 | 355 ± 4 | 89 ± 4 | 68 % ± 1 | 7.4 ± 0.4 | 5.1 ± 0.3 | 0 |
| t462-dung-ac-v16 | 30 | 100 % ± 0 | 0 % ± 0 | 4.9 ± 0.2 | 0.0 ± 0.0 | 21 ± 1 | 424 ± 3 | 90 ± 4 | 78 % ± 1 | 9.1 ± 0.3 | 6.8 ± 0.2 | 0 |
| t462-dung-ac-v16-solo | 30 | 95 % ± 3 | 5 % ± 3 | 4.4 ± 0.1 | 0.1 ± 0.1 | 48 ± 10 | 416 ± 3 | 98 ± 2 | 72 % ± 1 | 8.5 ± 0.5 | 6.1 ± 0.5 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t462-dung-ac-v14 semilla 53700: sprint → blue (8/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t462-dung-ac-v14: enemy:mob=46
- t462-dung-ac-v14-solo: enemy:mob=86
- t462-dung-ac-v16: enemy:mob=92
- t462-dung-ac-v16-solo: enemy:mob=107

## Motivos de decisión (cambios registrados): ENGAGE 1225, LOW_HEALTH_RETREAT 492, NONE 2, OUT_OF_RANGE 1, SEEK_ENEMY 220, STUCK 15, TOO_CLOSE 442

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
