# Simulación Rally - lote 20261204-144426-t396-prueba

Preset `t396-prueba` · velocidad `sprint` · 5 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t396-a-r32-gv32 | 2 | 100 % ± 0 | 0 % ± 0 | 31.0 ± 1.0 | 0.0 ± 0.0 | 24 ± 1 | 610 ± 2 | 337 ± 1 | 69 % ± 0 | 10.0 ± 0.2 | 10.1 ± 0.2 | 0 |
| t396-a-gv32-r32 | 2 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 31.5 ± 0.5 | 24 ± 0 | 338 ± 0 | 595 ± 4 | 0 % ± 0 | 11.4 ± 0.1 | 10.1 ± 0.6 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t396-a-r32-gv32 semilla 40200: sprint → blue (30/0 vivos), normal → blue (28/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 2 de 2 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t396-a-r32-gv32: enemy:arrow=2
- t396-a-gv32-r32: enemy:arrow=60 friend:arrow=4

## Motivos de decisión (cambios registrados): ENGAGE 218, NONE 23, TOO_CLOSE 41

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
