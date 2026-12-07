# Simulación Rally - lote 20261207-044938-t458-dung-rango2

Preset `t458-dung-rango2` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t458-dung-ac-v12 | 30 | 100 % ± 0 | 0 % ± 0 | 6.9 ± 0.2 | 0.0 ± 0.0 | 19 ± 3 | 306 ± 2 | 48 ± 4 | 61 % ± 1 | 7.1 ± 0.2 | 5.9 ± 0.2 | 0 |
| t458-dung-ac-v12-solo | 30 | 98 % ± 2 | 2 % ± 2 | 6.5 ± 0.2 | 0.0 ± 0.0 | 31 ± 7 | 307 ± 1 | 63 ± 5 | 65 % ± 1 | 7.2 ± 0.3 | 6.0 ± 0.3 | 0 |
| t458-dung-ac-v14 | 30 | 98 % ± 2 | 2 % ± 2 | 6.1 ± 0.3 | 0.1 ± 0.1 | 27 ± 6 | 356 ± 3 | 67 ± 5 | 67 % ± 1 | 6.9 ± 0.3 | 5.3 ± 0.3 | 0 |
| t458-dung-ac-v14-solo | 30 | 97 % ± 2 | 3 % ± 2 | 4.8 ± 0.2 | 0.1 ± 0.1 | 41 ± 9 | 358 ± 2 | 95 ± 3 | 69 % ± 1 | 8.1 ± 0.4 | 5.7 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t458-dung-ac-v12 semilla 52900: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t458-dung-ac-v12: enemy:mob=33
- t458-dung-ac-v12-solo: enemy:mob=44
- t458-dung-ac-v14: enemy:mob=57
- t458-dung-ac-v14-solo: enemy:mob=95

## Motivos de decisión (cambios registrados): ENGAGE 1221, LOW_HEALTH_RETREAT 393, NONE 3, SEEK_ENEMY 207, STUCK 35, TOO_CLOSE 373

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
