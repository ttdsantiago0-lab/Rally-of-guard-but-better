# Simulación Rally - lote 20261210-053939-t488-vado-grupo

Preset `t488-vado-grupo` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t488-rio-full | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 57 ± 6 | 1091 ± 3 | 125 ± 2 | 93 % ± 1 | 16.9 ± 1.7 | 12.2 ± 1.2 | 0 |
| t488-rio-indiv | 30 | 100 % ± 0 | 0 % ± 0 | 3.9 ± 0.1 | 0.0 ± 0.0 | 84 ± 5 | 1091 ± 4 | 131 ± 2 | 90 % ± 1 | 22.4 ± 1.6 | 19.5 ± 1.2 | 0 |
| t488-llano-full | 30 | 98 % ± 2 | 2 % ± 2 | 3.3 ± 0.2 | 0.3 ± 0.3 | 103 ± 7 | 1093 ± 4 | 132 ± 5 | 91 % ± 1 | 19.1 ± 1.7 | 23.6 ± 1.1 | 0 |
| t488-llano-indiv | 30 | 100 % ± 0 | 0 % ± 0 | 3.1 ± 0.2 | 0.0 ± 0.0 | 103 ± 8 | 1088 ± 2 | 142 ± 5 | 91 % ± 1 | 18.8 ± 1.7 | 22.7 ± 1.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t488-rio-full semilla 59600: sprint → blue (4/0 vivos), normal → blue (3/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t488-rio-full: enemy:mob=121
- t488-rio-indiv: enemy:mob=124
- t488-llano-full: enemy:mob=142
- t488-llano-indiv: enemy:mob=148

## Motivos de decisión (cambios registrados): ENGAGE 1686, FORMATION_HOLD 669, INSTRUCTION 968, LOW_HEALTH_RETREAT 123, OUT_OF_RANGE 252, SEEK_ENEMY 933, STUCK 1, TOO_CLOSE 71

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
