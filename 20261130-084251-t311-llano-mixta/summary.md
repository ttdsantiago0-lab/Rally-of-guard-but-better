# Simulación Rally - lote 20261130-084251-t311-llano-mixta

Preset `t311-llano-mixta` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t311-v8p4 | 30 | 100 % ± 0 | 0 % ± 0 | 6.3 ± 0.2 | 0.0 ± 0.0 | 11 ± 0 | 321 ± 1 | 61 ± 4 | 91 % ± 1 | 9.1 ± 0.2 | 8.0 ± 0.3 | 0 |
| t311-v8p4-solo | 30 | 100 % ± 0 | 0 % ± 0 | 6.1 ± 0.2 | 0.0 ± 0.0 | 12 ± 0 | 318 ± 2 | 65 ± 4 | 87 % ± 1 | 9.5 ± 0.3 | 8.2 ± 0.3 | 0 |
| t311-v10p6 | 30 | 100 % ± 0 | 0 % ± 0 | 4.9 ± 0.2 | 0.0 ± 0.0 | 15 ± 0 | 426 ± 2 | 94 ± 3 | 93 % ± 1 | 10.0 ± 0.2 | 7.7 ± 0.2 | 0 |
| t311-v10p6-solo | 30 | 100 % ± 0 | 0 % ± 0 | 5.0 ± 0.2 | 0.0 ± 0.0 | 16 ± 0 | 417 ± 2 | 93 ± 4 | 87 % ± 1 | 9.6 ± 0.2 | 9.0 ± 0.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t311-v8p4 semilla 31100: sprint → blue (6/0 vivos), normal → blue (6/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t311-v8p4: enemy:arrow=1 enemy:mob=49
- t311-v8p4-solo: enemy:mob=57
- t311-v10p6: enemy:arrow=5 enemy:mob=88
- t311-v10p6-solo: enemy:arrow=5 enemy:mob=84

## Motivos de decisión (cambios registrados): ENGAGE 995, LOW_HEALTH_RETREAT 308, SEEK_ENEMY 53, TOO_CLOSE 27

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
