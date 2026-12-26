# Simulación Rally - lote 20261226-171456-t684-rendicion

Preset `t684-rendicion` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t684-on-b24 | 30 | 100 % ± 0 | 0 % ± 0 | 24.0 ± 0.0 | 0.0 ± 0.0 | 7 ± 0 | 192 ± 0 | 67 ± 2 | 0 % ± 0 | 4.7 ± 0.1 | 11.5 ± 0.1 | 0 |
| t684-on-r2-b24 | 30 | 100 % ± 0 | 0 % ± 0 | 24.0 ± 0.0 | 0.0 ± 0.0 | 7 ± 0 | 192 ± 0 | 66 ± 1 | 0 % ± 0 | 4.6 ± 0.1 | 11.6 ± 0.1 | 0 |
| t684-on-r2h20-b24 | 30 | 100 % ± 0 | 0 % ± 0 | 24.0 ± 0.0 | 0.1 ± 0.0 | 7 ± 0 | 192 ± 0 | 65 ± 1 | 0 % ± 0 | 4.7 ± 0.1 | 11.6 ± 0.1 | 0 |
| t684-on-b16 | 30 | 100 % ± 0 | 0 % ± 0 | 16.0 ± 0.0 | 0.0 ± 0.0 | 9 ± 0 | 192 ± 0 | 78 ± 2 | 0 % ± 0 | 6.0 ± 0.2 | 11.3 ± 0.1 | 0 |
| t684-on-r2-b16 | 30 | 100 % ± 0 | 0 % ± 0 | 16.0 ± 0.0 | 0.0 ± 0.0 | 9 ± 0 | 192 ± 0 | 80 ± 2 | 0 % ± 0 | 6.0 ± 0.2 | 11.3 ± 0.1 | 0 |
| t684-on-r2h20-b16 | 30 | 100 % ± 0 | 0 % ± 0 | 16.0 ± 0.0 | 0.6 ± 0.1 | 9 ± 0 | 187 ± 1 | 76 ± 2 | 0 % ± 0 | 5.4 ± 0.2 | 11.4 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t684-on-b24 semilla 95100: sprint → blue (24/0 vivos), normal → blue (24/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Motivos de decisión (cambios registrados): COUNTERATTACK 425, ENGAGE 5340, LOW_HEALTH_RETREAT 884, MORALE_SHAKEN 1058, NONE 25, ROUTED_FLEE 1596, SEEK_ENEMY 228

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
