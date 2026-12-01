# Simulación Rally - lote 20261130-084230-t312-sordera

Preset `t312-sordera` · velocidad `sprint` · 121 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t312-pill | 60 | 53 % ± 1 | 48 % ± 1 | 4.0 ± 0.0 | 2.9 ± 0.2 | 119 ± 0 | 40 ± 4 | 15 ± 2 | 22 % ± 5 | 10.3 ± 0.4 | 7.3 ± 0.2 | 0 |
| t312-pill-deaf | 60 | 53 % ± 1 | 48 % ± 1 | 4.0 ± 0.0 | 4.0 ± 0.2 | 118 ± 1 | 13 ± 2 | 8 ± 2 | 17 % ± 5 | 8.9 ± 0.3 | 6.4 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t312-pill semilla 31200: sprint → draw (4/1 vivos), normal → draw (4/2 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Motivos de decisión (cambios registrados): INSTRUCTION 484, ORDER_OVERRIDE 625, STUCK 142

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t312-pill: 57/60 corridas llegaron al tope de tiempo
- t312-pill-deaf: 57/60 corridas llegaron al tope de tiempo
