# Simulación Rally - lote 20261206-193405-t454-dung-rango

Preset `t454-dung-rango` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t454-dung-ac-v10 | 30 | 98 % ± 2 | 2 % ± 2 | 7.6 ± 0.1 | 0.0 ± 0.0 | 25 ± 7 | 259 ± 1 | 33 ± 3 | 62 % ± 1 | 6.9 ± 0.2 | 5.6 ± 0.2 | 0 |
| t454-dung-ac-v10-solo | 30 | 100 % ± 0 | 0 % ± 0 | 7.2 ± 0.1 | 0.0 ± 0.0 | 20 ± 4 | 256 ± 1 | 47 ± 3 | 63 % ± 1 | 7.5 ± 0.2 | 6.1 ± 0.2 | 0 |
| t454-dung-ac-v12 | 30 | 100 % ± 0 | 0 % ± 0 | 7.1 ± 0.2 | 0.0 ± 0.0 | 24 ± 6 | 310 ± 1 | 51 ± 4 | 62 % ± 1 | 7.1 ± 0.2 | 5.6 ± 0.2 | 0 |
| t454-dung-ac-v12-solo | 30 | 98 % ± 2 | 2 % ± 2 | 6.2 ± 0.2 | 0.0 ± 0.0 | 24 ± 5 | 309 ± 2 | 69 ± 3 | 64 % ± 1 | 7.8 ± 0.2 | 6.6 ± 0.2 | 0 |
| t454-dung-ac-v14 | 30 | 97 % ± 2 | 3 % ± 2 | 6.4 ± 0.3 | 0.1 ± 0.0 | 38 ± 9 | 358 ± 2 | 67 ± 5 | 66 % ± 1 | 7.1 ± 0.4 | 5.7 ± 0.4 | 0 |
| t454-dung-ac-v14-solo | 30 | 98 % ± 2 | 2 % ± 2 | 5.2 ± 0.2 | 0.1 ± 0.1 | 35 ± 6 | 359 ± 3 | 86 ± 3 | 69 % ± 1 | 7.4 ± 0.3 | 5.9 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t454-dung-ac-v10 semilla 52300: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t454-dung-ac-v10: enemy:mob=12
- t454-dung-ac-v10-solo: enemy:mob=24
- t454-dung-ac-v12: enemy:mob=27
- t454-dung-ac-v12-solo: enemy:mob=55
- t454-dung-ac-v14: enemy:mob=49
- t454-dung-ac-v14-solo: enemy:mob=83

## Motivos de decisión (cambios registrados): ENGAGE 2099, LOW_HEALTH_RETREAT 529, NONE 10, SEEK_ENEMY 298, STUCK 77, TOO_CLOSE 804

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
