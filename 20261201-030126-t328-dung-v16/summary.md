# Simulación Rally - lote 20261201-030126-t328-dung-v16

Preset `t328-dung-v16` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t328-dung-ac-v16 | 30 | 92 % ± 3 | 8 % ± 3 | 4.5 ± 0.1 | 0.2 ± 0.1 | 52 ± 11 | 415 ± 3 | 97 ± 2 | 75 % ± 1 | 9.7 ± 0.2 | 6.0 ± 0.2 | 0 |
| t328-dung-ac-v16-solo | 30 | 88 % ± 4 | 12 % ± 4 | 4.3 ± 0.2 | 0.4 ± 0.1 | 68 ± 12 | 409 ± 4 | 99 ± 2 | 72 % ± 1 | 10.0 ± 0.2 | 6.2 ± 0.3 | 0 |
| t328-dung-nada-v16 | 30 | 100 % ± 0 | 0 % ± 0 | 4.1 ± 0.1 | 0.0 ± 0.0 | 15 ± 0 | 433 ± 2 | 102 ± 1 | 92 % ± 1 | 10.2 ± 0.2 | 8.9 ± 0.3 | 0 |
| t328-dung-nada-v16-solo | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 17 ± 0 | 434 ± 2 | 103 ± 0 | 89 % ± 1 | 10.2 ± 0.2 | 9.4 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t328-dung-ac-v16 semilla 33000: sprint → blue (4/0 vivos), normal → blue (5/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t328-dung-ac-v16: enemy:mob=106
- t328-dung-ac-v16-solo: enemy:mob=111
- t328-dung-nada-v16: enemy:mob=117
- t328-dung-nada-v16-solo: enemy:mob=120

## Motivos de decisión (cambios registrados): ENGAGE 1125, LOW_HEALTH_RETREAT 406, NONE 2, OUT_OF_RANGE 6, SEEK_ENEMY 55, TOO_CLOSE 157

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
