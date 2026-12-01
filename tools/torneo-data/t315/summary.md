# Simulación Rally - lote 20261201-004059-t315-sordera

Preset `t315-sordera` · velocidad `sprint` · 121 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t315-pill | 60 | 54 % ± 2 | 46 % ± 2 | 4.0 ± 0.0 | 2.9 ± 0.2 | 118 ± 1 | 35 ± 3 | 12 ± 1 | 13 % ± 4 | 9.9 ± 0.4 | 7.1 ± 0.2 | 0 |
| t315-pill-deaf | 60 | 50 % ± 0 | 50 % ± 0 | 4.0 ± 0.0 | 4.4 ± 0.2 | 120 ± 0 | 13 ± 2 | 6 ± 1 | 12 % ± 4 | 8.7 ± 0.2 | 6.1 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t315-pill semilla 31500: sprint → draw (4/7 vivos), normal → draw (4/3 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Motivos de decisión (cambios registrados): INSTRUCTION 484, ORDER_OVERRIDE 594, STUCK 111

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t315-pill: 55/60 corridas llegaron al tope de tiempo
- t315-pill-deaf: 60/60 corridas llegaron al tope de tiempo
