# Simulación Rally - lote 20261129-061416-t266-dung3

Preset `t266-dung3` · velocidad `sprint` · 21 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t266-dung3-iaf-g12 | 5 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 15 ± 0 | 408 ± 3 | 13 ± 3 | 85 % ± 2 | 5.1 ± 0.1 | 4.3 ± 0.3 | 0 |
| t266-dung3-ac-v8 | 5 | 100 % ± 0 | 0 % ± 0 | 7.2 ± 0.5 | 0.0 ± 0.0 | 40 ± 26 | 204 ± 3 | 34 ± 7 | 60 % ± 4 | 7.4 ± 0.5 | 6.4 ± 1.0 | 0 |
| t266-dung3-nada-v8 | 5 | 100 % ± 0 | 0 % ± 0 | 7.4 ± 0.4 | 0.0 ± 0.0 | 7 ± 0 | 210 ± 2 | 45 ± 9 | 87 % ± 3 | 7.0 ± 0.7 | 7.2 ± 0.5 | 0 |
| t266-dung3-ac-z16 | 5 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 24 ± 4 | 367 ± 4 | 8 ± 3 | 59 % ± 5 | 6.7 ± 0.1 | 5.4 ± 0.5 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t266-dung3-iaf-g12 semilla 26600: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 20 de 20 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t266-dung3-ac-v8: enemy:mob=4
- t266-dung3-nada-v8: enemy:mob=3

## Motivos de decisión (cambios registrados): ENGAGE 230, LOW_HEALTH_RETREAT 15, NONE 1, SEEK_ENEMY 5, STUCK 15, TOO_CLOSE 51

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
