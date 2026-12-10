# Simulación Rally - lote 20261210-050657-t486-vado-s4a4-2

Preset `t486-vado-s4a4-2` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t486-rio-mantiene | 30 | 100 % ± 0 | 0 % ± 0 | 3.9 ± 0.1 | 0.0 ± 0.0 | 58 ± 6 | 1090 ± 3 | 127 ± 3 | 92 % ± 1 | 17.0 ± 2.0 | 12.0 ± 1.3 | 0 |
| t486-llano-mantiene | 30 | 100 % ± 0 | 0 % ± 0 | 3.1 ± 0.2 | 0.0 ± 0.0 | 103 ± 6 | 1089 ± 3 | 143 ± 5 | 93 % ± 1 | 17.6 ± 1.5 | 24.6 ± 1.7 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t486-rio-mantiene semilla 59200: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 60 de 60 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t486-rio-mantiene: enemy:mob=123
- t486-llano-mantiene: enemy:mob=148

## Motivos de decisión (cambios registrados): ENGAGE 788, FORMATION_HOLD 246, INSTRUCTION 488, LOW_HEALTH_RETREAT 82, OUT_OF_RANGE 121, SEEK_ENEMY 564, STUCK 1, TOO_CLOSE 26

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
