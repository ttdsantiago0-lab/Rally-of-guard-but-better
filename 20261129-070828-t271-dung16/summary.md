# Simulación Rally - lote 20261129-070828-t271-dung16

Preset `t271-dung16` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t271-dung-ac-v16 | 30 | 90 % ± 4 | 10 % ± 4 | 4.5 ± 0.2 | 0.3 ± 0.1 | 59 ± 11 | 415 ± 3 | 96 ± 3 | 74 % ± 1 | 9.7 ± 0.2 | 6.7 ± 0.3 | 0 |
| t271-dung-ac-v16-solo | 30 | 90 % ± 4 | 10 % ± 4 | 4.5 ± 0.2 | 0.4 ± 0.2 | 64 ± 11 | 410 ± 5 | 94 ± 4 | 71 % ± 1 | 10.0 ± 0.3 | 6.5 ± 0.3 | 0 |
| t271-dung-nada-v16 | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 15 ± 0 | 432 ± 1 | 103 ± 0 | 95 % ± 1 | 9.8 ± 0.1 | 8.2 ± 0.2 | 0 |
| t271-dung-nada-v16-solo | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 17 ± 0 | 432 ± 1 | 103 ± 0 | 88 % ± 1 | 10.2 ± 0.2 | 9.1 ± 0.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t271-dung-ac-v16 semilla 27100: sprint → blue (5/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t271-dung-ac-v16: enemy:mob=104
- t271-dung-ac-v16-solo: enemy:mob=104
- t271-dung-nada-v16: enemy:mob=119
- t271-dung-nada-v16-solo: enemy:mob=119

## Motivos de decisión (cambios registrados): ENGAGE 1146, LOW_HEALTH_RETREAT 451, NONE 14, OUT_OF_RANGE 3, SEEK_ENEMY 82, STUCK 19, TOO_CLOSE 160

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
