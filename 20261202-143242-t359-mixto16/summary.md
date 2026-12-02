# Simulación Rally - lote 20261202-143242-t359-mixto16

Preset `t359-mixto16` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t359-b16-v24 | 30 | 100 % ± 0 | 0 % ± 0 | 8.2 ± 0.1 | 0.0 ± 0.0 | 14 ± 0 | 647 ± 2 | 203 ± 1 | 93 % ± 1 | 10.4 ± 0.1 | 7.3 ± 0.2 | 0 |
| t359-b16-v24-solo | 30 | 100 % ± 0 | 0 % ± 0 | 8.3 ± 0.1 | 0.0 ± 0.0 | 15 ± 0 | 645 ± 2 | 202 ± 2 | 85 % ± 1 | 10.4 ± 0.2 | 7.7 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t359-b16-v24 semilla 36500: sprint → blue (10/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 60 de 60 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t359-b16-v24: enemy:mob=234
- t359-b16-v24-solo: enemy:mob=232

## Motivos de decisión (cambios registrados): ENGAGE 980, LOW_HEALTH_RETREAT 369, SEEK_ENEMY 22, TOO_CLOSE 4

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
