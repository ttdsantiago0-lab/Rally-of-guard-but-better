# Simulación Rally - lote 20261130-062340-t298-arma-general

Preset `t298-arma-general` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t298-arma-rayo | 30 | 100 % ± 0 | 0 % ± 0 | 6.3 ± 0.1 | 0.0 ± 0.0 | 6 ± 0 | 448 ± 0 | 61 ± 2 | 0 % ± 0 | 3.7 ± 0.0 | 3.7 ± 0.1 | 0 |
| t298-arma-rayo-fx | 30 | 100 % ± 0 | 0 % ± 0 | 5.7 ± 0.2 | 0.0 ± 0.0 | 7 ± 0 | 453 ± 0 | 69 ± 3 | 0 % ± 0 | 3.9 ± 0.1 | 4.2 ± 0.1 | 0 |
| t298-arma-plata | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 9 ± 0 | 87 ± 0 | 1 ± 0 | 0 % ± 0 | 3.9 ± 0.1 | 3.5 ± 0.0 | 0 |
| t298-arma-plata-fx | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 8 ± 0 | 86 ± 0 | 2 ± 0 | 0 % ± 0 | 4.3 ± 0.1 | 3.5 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t298-arma-rayo semilla 30100: sprint → blue (7/0 vivos), normal → blue (7/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t298-arma-rayo: enemy:mob=50
- t298-arma-rayo-fx: enemy:mob=69

## Motivos de decisión (cambios registrados): ENGAGE 968, SEEK_ENEMY 23

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
