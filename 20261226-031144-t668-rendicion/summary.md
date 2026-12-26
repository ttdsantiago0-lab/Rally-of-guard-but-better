# Simulación Rally - lote 20261226-031144-t668-rendicion

Preset `t668-rendicion` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t668-off-b24 | 30 | 100 % ± 0 | 0 % ± 0 | 24.0 ± 0.0 | 0.0 ± 0.0 | 7 ± 0 | 192 ± 0 | 64 ± 1 | 0 % ± 0 | 5.1 ± 0.2 | 11.6 ± 0.1 | 0 |
| t668-on-b24 | 30 | 100 % ± 0 | 0 % ± 0 | 24.0 ± 0.0 | 0.0 ± 0.0 | 7 ± 0 | 192 ± 0 | 67 ± 1 | 0 % ± 0 | 5.0 ± 0.2 | 11.6 ± 0.1 | 0 |
| t668-off-b16 | 30 | 100 % ± 0 | 0 % ± 0 | 16.0 ± 0.0 | 0.0 ± 0.0 | 9 ± 0 | 192 ± 0 | 77 ± 2 | 0 % ± 0 | 5.9 ± 0.2 | 11.5 ± 0.1 | 0 |
| t668-on-b16 | 30 | 100 % ± 0 | 0 % ± 0 | 16.0 ± 0.0 | 0.0 ± 0.0 | 9 ± 0 | 192 ± 0 | 75 ± 2 | 0 % ± 0 | 5.4 ± 0.2 | 11.4 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t668-off-b24 semilla 91300: sprint → blue (24/0 vivos), normal → blue (24/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Motivos de decisión (cambios registrados): COUNTERATTACK 262, ENGAGE 3586, LOW_HEALTH_RETREAT 596, MORALE_SHAKEN 731, NONE 14, ROUTED_FLEE 1054, SEEK_ENEMY 165

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
