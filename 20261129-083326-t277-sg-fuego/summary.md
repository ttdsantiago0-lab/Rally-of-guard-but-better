# Simulación Rally - lote 20261129-083326-t277-sg-fuego

Preset `t277-sg-fuego` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t277-a4b8-on | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 8 ± 0 | 192 ± 1 | 21 ± 1 | 93 % ± 1 | 18.8 ± 0.1 | 3.0 ± 0.1 | 0 |
| t277-a4b8-off | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 8 ± 0 | 192 ± 1 | 19 ± 1 | 91 % ± 1 | 18.8 ± 0.1 | 2.8 ± 0.1 | 0 |
| t277-m4c8-on | 30 | 100 % ± 0 | 0 % ± 0 | 3.9 ± 0.1 | 0.0 ± 0.0 | 17 ± 1 | 108 ± 7 | 10 ± 2 | 0 % ± 0 | 6.3 ± 0.1 | 5.2 ± 0.3 | 0 |
| t277-m4c8-off | 30 | 100 % ± 0 | 0 % ± 0 | 3.9 ± 0.1 | 0.0 ± 0.0 | 18 ± 1 | 109 ± 7 | 10 ± 2 | 0 % ± 0 | 6.1 ± 0.1 | 5.0 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t277-a4b8-on semilla 27900: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t277-m4c8-on: enemy:explosion.player=3
- t277-m4c8-off: enemy:explosion.player=3

## Motivos de decisión (cambios registrados): ENGAGE 484, LOW_HEALTH_RETREAT 7, SEEK_ENEMY 6

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
