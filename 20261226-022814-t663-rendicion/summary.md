# Simulación Rally - lote 20261226-022814-t663-rendicion

Preset `t663-rendicion` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t663-off | 30 | 100 % ± 0 | 0 % ± 0 | 24.0 ± 0.0 | 0.0 ± 0.0 | 7 ± 0 | 192 ± 0 | 64 ± 1 | 0 % ± 0 | 4.8 ± 0.1 | 11.7 ± 0.1 | 0 |
| t663-on | 30 | 100 % ± 0 | 0 % ± 0 | 24.0 ± 0.0 | 0.0 ± 0.0 | 7 ± 0 | 192 ± 0 | 64 ± 1 | 0 % ± 0 | 4.9 ± 0.1 | 11.6 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t663-off semilla 91300: sprint → blue (24/0 vivos), normal → blue (24/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 60 de 60 corridas ✓

## Motivos de decisión (cambios registrados): ENGAGE 1983, LOW_HEALTH_RETREAT 530, MORALE_SHAKEN 470, NONE 3, SEEK_ENEMY 84

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
