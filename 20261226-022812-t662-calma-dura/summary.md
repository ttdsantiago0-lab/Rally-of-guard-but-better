# Simulación Rally - lote 20261226-022812-t662-calma-dura

Preset `t662-calma-dura` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t662-r6-v2 | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 12 ± 0 | 161 ± 1 | 31 ± 2 | 88 % ± 1 | 8.0 ± 0.2 | 6.7 ± 0.3 | 0 |
| t662-r6-c12 | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 11 ± 0 | 160 ± 1 | 28 ± 2 | 91 % ± 2 | 7.9 ± 0.2 | 6.3 ± 0.2 | 0 |
| t662-r8-v2 | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 17 ± 1 | 218 ± 1 | 42 ± 2 | 90 % ± 1 | 8.5 ± 0.3 | 8.0 ± 0.3 | 0 |
| t662-r8-c12 | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 15 ± 0 | 216 ± 1 | 41 ± 2 | 91 % ± 2 | 7.9 ± 0.2 | 7.8 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t662-r6-v2 semilla 31300: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Motivos de decisión (cambios registrados): ENGAGE 624, LOW_HEALTH_RETREAT 258, SEEK_ENEMY 98, TOO_CLOSE 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
