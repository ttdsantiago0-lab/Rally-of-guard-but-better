# Simulación Rally - lote 20261226-171500-t685-saco

Preset `t685-saco` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t685-flat-r12 | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 7 ± 0 | 325 ± 1 | 0 ± 0 | 86 % ± 1 | 12.1 ± 0.2 | 5.1 ± 0.0 | 0 |
| t685-sandbags-r12 | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 7 ± 0 | 327 ± 2 | 0 ± 0 | 89 % ± 1 | 11.8 ± 0.2 | 5.0 ± 0.0 | 0 |
| t685-flat-r16 | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 8 ± 0 | 437 ± 2 | 2 ± 0 | 91 % ± 1 | 10.7 ± 0.2 | 5.0 ± 0.0 | 0 |
| t685-sandbags-r16 | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 9 ± 0 | 434 ± 2 | 3 ± 1 | 91 % ± 1 | 10.4 ± 0.1 | 5.1 ± 0.0 | 0 |
| t685-flat-r24 | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 12 ± 0 | 646 ± 2 | 22 ± 1 | 95 % ± 0 | 9.0 ± 0.1 | 5.1 ± 0.0 | 0 |
| t685-sandbags-r24 | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 12 ± 0 | 647 ± 2 | 22 ± 1 | 94 % ± 0 | 9.0 ± 0.1 | 5.1 ± 0.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t685-flat-r12 semilla 95300: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Motivos de decisión (cambios registrados): ENGAGE 1458, TOO_CLOSE 11

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
