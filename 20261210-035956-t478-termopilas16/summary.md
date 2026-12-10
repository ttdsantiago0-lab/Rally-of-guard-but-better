# Simulación Rally - lote 20261210-035956-t478-termopilas16

Preset `t478-termopilas16` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t478-puente-mantiene | 30 | 100 % ± 0 | 0 % ± 0 | 3.4 ± 0.1 | 0.0 ± 0.0 | 53 ± 3 | 800 ± 11 | 117 ± 3 | 92 % ± 1 | 17.5 ± 1.2 | 17.1 ± 1.2 | 0 |
| t478-llano-mantiene | 30 | 100 % ± 0 | 0 % ± 0 | 3.5 ± 0.1 | 0.0 ± 0.0 | 78 ± 5 | 875 ± 3 | 122 ± 4 | 91 % ± 1 | 16.8 ± 1.6 | 24.1 ± 1.2 | 0 |
| t478-puente-avanza | 30 | 93 % ± 5 | 7 % ± 5 | 2.8 ± 0.2 | 0.5 ± 0.4 | 74 ± 6 | 817 ± 12 | 133 ± 6 | 92 % ± 1 | 17.5 ± 2.0 | 19.7 ± 1.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t478-puente-mantiene semilla 57700: sprint → blue (3/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 88 de 88 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t478-puente-mantiene: enemy:mob=132 env:lava=7
- t478-llano-mantiene: enemy:mob=136
- t478-puente-avanza: enemy:mob=146 env:lava=11

## Motivos de decisión (cambios registrados): ENGAGE 1674, FORMATION_HOLD 492, INSTRUCTION 1736, LOW_HEALTH_RETREAT 14, OUT_OF_RANGE 215, SEEK_ENEMY 952, TOO_CLOSE 50

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
