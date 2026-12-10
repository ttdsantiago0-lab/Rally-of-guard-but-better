# Simulación Rally - lote 20261210-061433-t492-vado-grupo-3

Preset `t492-vado-grupo-3` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t492-rio-full | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 55 ± 5 | 1092 ± 3 | 123 ± 3 | 93 % ± 1 | 17.2 ± 1.8 | 12.2 ± 1.0 | 0 |
| t492-rio-indiv | 30 | 100 % ± 0 | 0 % ± 0 | 3.6 ± 0.1 | 0.0 ± 0.0 | 86 ± 7 | 1090 ± 3 | 141 ± 5 | 89 % ± 1 | 20.7 ± 1.4 | 18.1 ± 1.1 | 0 |
| t492-llano-full | 30 | 100 % ± 0 | 0 % ± 0 | 3.2 ± 0.2 | 0.0 ± 0.0 | 102 ± 8 | 1093 ± 3 | 138 ± 5 | 90 % ± 1 | 17.8 ± 1.6 | 22.3 ± 1.2 | 0 |
| t492-llano-indiv | 30 | 100 % ± 0 | 0 % ± 0 | 3.2 ± 0.2 | 0.0 ± 0.0 | 97 ± 6 | 1091 ± 3 | 142 ± 6 | 91 % ± 1 | 16.1 ± 1.6 | 21.3 ± 1.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t492-rio-full semilla 60400: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t492-rio-full: enemy:mob=121
- t492-rio-indiv: enemy:mob=131
- t492-llano-full: enemy:mob=145
- t492-llano-indiv: enemy:mob=145

## Motivos de decisión (cambios registrados): ENGAGE 1656, FORMATION_HOLD 616, INSTRUCTION 968, LOW_HEALTH_RETREAT 115, OUT_OF_RANGE 245, SEEK_ENEMY 901, TOO_CLOSE 64

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
