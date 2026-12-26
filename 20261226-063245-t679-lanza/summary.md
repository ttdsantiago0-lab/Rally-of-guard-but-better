# Simulación Rally - lote 20261226-063245-t679-lanza

Preset `t679-lanza` · velocidad `sprint` · 25 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t679-lanza | 8 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 10 ± 0 | 148 ± 0 | 22 ± 2 | 0 % ± 0 | 2.7 ± 0.2 | 3.0 ± 0.3 | 0 |
| t679-espada | 8 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 9 ± 0 | 142 ± 0 | 15 ± 2 | 0 % ± 0 | 2.8 ± 0.1 | 2.7 ± 0.2 | 0 |
| t679-lanza-off | 8 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 11 ± 0 | 148 ± 0 | 25 ± 2 | 0 % ± 0 | 3.1 ± 0.2 | 3.2 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t679-lanza semilla 94100: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 24 de 24 corridas ✓

## Motivos de decisión (cambios registrados): ENGAGE 106, LOW_HEALTH_RETREAT 10, MORALE_SHAKEN 12, SEEK_ENEMY 4

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
