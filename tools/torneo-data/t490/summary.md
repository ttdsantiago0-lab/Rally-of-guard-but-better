# Simulación Rally - lote 20261210-055206-t490-vado-grupo-2

Preset `t490-vado-grupo-2` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t490-rio-full | 30 | 100 % ± 0 | 0 % ± 0 | 3.9 ± 0.1 | 0.0 ± 0.0 | 57 ± 6 | 1090 ± 3 | 122 ± 3 | 93 % ± 1 | 16.1 ± 1.7 | 11.8 ± 1.4 | 0 |
| t490-rio-indiv | 30 | 100 % ± 0 | 0 % ± 0 | 3.7 ± 0.1 | 0.0 ± 0.0 | 86 ± 6 | 1087 ± 3 | 134 ± 3 | 90 % ± 1 | 22.5 ± 1.7 | 20.1 ± 1.2 | 0 |
| t490-llano-full | 30 | 100 % ± 0 | 0 % ± 0 | 3.2 ± 0.2 | 0.0 ± 0.0 | 97 ± 6 | 1098 ± 3 | 139 ± 4 | 91 % ± 1 | 20.2 ± 1.5 | 23.5 ± 0.9 | 0 |
| t490-llano-indiv | 30 | 95 % ± 4 | 5 % ± 4 | 3.2 ± 0.2 | 0.9 ± 0.7 | 105 ± 7 | 1081 ± 10 | 136 ± 5 | 89 % ± 1 | 18.2 ± 1.7 | 21.8 ± 1.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t490-rio-full semilla 60000: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 119 de 119 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t490-rio-full: enemy:mob=122
- t490-rio-indiv: enemy:mob=128
- t490-llano-full: enemy:mob=144
- t490-llano-indiv: enemy:mob=143

## Motivos de decisión (cambios registrados): ENGAGE 1703, FORMATION_HOLD 661, INSTRUCTION 968, LOW_HEALTH_RETREAT 131, OUT_OF_RANGE 263, SEEK_ENEMY 895, TOO_CLOSE 57

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
