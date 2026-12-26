# Simulación Rally - lote 20261226-055227-t676-tributo

Preset `t676-tributo` · velocidad `sprint` · 25 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t676-sin | 8 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 103 ± 2 | 1027 ± 1 | 0 ± 0 | 100 % ± 0 | 15.6 ± 0.0 | 3.1 ± 0.2 | 0 |
| t676-con | 8 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 80 ± 1 | 1028 ± 1 | 0 ± 0 | 100 % ± 0 | 15.7 ± 0.1 | 3.2 ± 0.1 | 0 |
| t676-decae | 8 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 84 ± 2 | 1027 ± 1 | 0 ± 0 | 100 % ± 0 | 15.6 ± 0.1 | 3.5 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t676-sin semilla 92700: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 24 de 24 corridas ✓

## Motivos de decisión (cambios registrados): ENGAGE 100

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
