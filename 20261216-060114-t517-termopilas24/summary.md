# Simulación Rally - lote 20261216-060114-t517-termopilas24

Preset `t517-termopilas24` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t517-puente-mantiene | 30 | 97 % ± 3 | 3 % ± 3 | 3.2 ± 0.2 | 0.1 ± 0.1 | 63 ± 2 | 840 ± 5 | 128 ± 4 | 91 % ± 1 | 20.8 ± 1.1 | 20.6 ± 1.1 | 0 |
| t517-llano-mantiene | 30 | 100 % ± 0 | 0 % ± 0 | 3.4 ± 0.2 | 0.0 ± 0.0 | 91 ± 7 | 880 ± 3 | 123 ± 4 | 91 % ± 1 | 20.7 ± 1.5 | 22.1 ± 1.3 | 0 |
| t517-puente-avanza | 30 | 100 % ± 0 | 0 % ± 0 | 3.2 ± 0.2 | 0.0 ± 0.0 | 63 ± 3 | 833 ± 8 | 126 ± 5 | 90 % ± 1 | 16.7 ± 1.2 | 17.1 ± 1.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t517-puente-mantiene semilla 68900: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 89 de 89 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t517-puente-mantiene: enemy:mob=138 env:lava=6
- t517-llano-mantiene: enemy:mob=139
- t517-puente-avanza: enemy:mob=137 env:lava=8

## Motivos de decisión (cambios registrados): ENGAGE 1818, FORMATION_HOLD 611, INSTRUCTION 1722, LOW_HEALTH_RETREAT 24, OUT_OF_RANGE 209, SEEK_ENEMY 1162, TOO_CLOSE 54

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
