# Simulación Rally - lote 20261130-043451-t291-salida-caido-pill

Preset `t291-salida-caido-pill` · velocidad `sprint` · 151 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t291-pill-utilitaria | 30 | 53 % ± 2 | 47 % ± 2 | 4.0 ± 0.0 | 2.9 ± 0.3 | 119 ± 1 | 38 ± 4 | 16 ± 2 | 10 % ± 6 | 10.4 ± 0.6 | 7.6 ± 0.2 | 0 |
| t291-pill-moralista | 30 | 53 % ± 2 | 47 % ± 2 | 4.0 ± 0.0 | 2.8 ± 0.3 | 117 ± 2 | 42 ± 5 | 13 ± 2 | 15 % ± 6 | 9.6 ± 0.6 | 7.3 ± 0.3 | 0 |
| t291-pill-moralista-solo | 30 | 55 % ± 3 | 45 % ± 3 | 4.0 ± 0.0 | 2.9 ± 0.3 | 118 ± 2 | 33 ± 5 | 12 ± 2 | 12 % ± 6 | 9.5 ± 0.6 | 7.1 ± 0.2 | 0 |
| t291-pill-sin-caido | 30 | 55 % ± 3 | 45 % ± 3 | 4.0 ± 0.0 | 2.9 ± 0.3 | 118 ± 1 | 43 ± 6 | 14 ± 3 | 10 % ± 6 | 10.0 ± 0.6 | 7.3 ± 0.3 | 0 |
| t291-pill-moralista-sorda | 30 | 50 % ± 0 | 50 % ± 0 | 4.0 ± 0.0 | 4.6 ± 0.3 | 120 ± 0 | 9 ± 2 | 7 ± 2 | 13 % ± 6 | 8.4 ± 0.3 | 6.0 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t291-pill-utilitaria semilla 29100: sprint → draw (4/5 vivos), normal → draw (4/4 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 150 de 150 corridas ✓

## Motivos de decisión (cambios registrados): INSTRUCTION 604, ORDER_OVERRIDE 795, STUCK 192

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t291-pill-utilitaria: 28/30 corridas llegaron al tope de tiempo
- t291-pill-moralista: 28/30 corridas llegaron al tope de tiempo
- t291-pill-moralista-solo: 27/30 corridas llegaron al tope de tiempo
- t291-pill-sin-caido: 27/30 corridas llegaron al tope de tiempo
- t291-pill-moralista-sorda: 30/30 corridas llegaron al tope de tiempo
