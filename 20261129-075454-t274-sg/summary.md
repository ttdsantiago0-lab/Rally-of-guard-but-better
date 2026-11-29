# Simulación Rally - lote 20261129-075454-t274-sg

Preset `t274-sg` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t274-a2-on | 30 | 100 % ± 0 | 0 % ± 0 | 2.0 ± 0.0 | 0.0 ± 0.0 | 28 ± 0 | 342 ± 4 | 7 ± 1 | 94 % ± 1 | 15.9 ± 0.1 | 1.2 ± 0.1 | 0 |
| t274-a2-off | 30 | 3 % ± 3 | 97 % ± 3 | 0.1 ± 0.1 | 7.3 ± 0.7 | 28 ± 1 | 270 ± 9 | 45 ± 0 | 94 % ± 1 | 18.6 ± 0.2 | 1.5 ± 0.1 | 0 |
| t274-a4-on | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 21 ± 0 | 457 ± 4 | 0 ± 0 | 91 % ± 1 | 20.4 ± 0.1 | 2.6 ± 0.1 | 0 |
| t274-a4-off | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 22 ± 0 | 465 ± 4 | 35 ± 1 | 90 % ± 1 | 20.5 ± 0.1 | 2.6 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t274-a2-on semilla 27400: sprint → blue (2/0 vivos), normal → blue (2/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 91 de 91 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t274-a2-off: enemy:arrow=58

## Motivos de decisión (cambios registrados): ENGAGE 363, LOW_HEALTH_RETREAT 90, SEEK_ENEMY 42, TOO_CLOSE 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
