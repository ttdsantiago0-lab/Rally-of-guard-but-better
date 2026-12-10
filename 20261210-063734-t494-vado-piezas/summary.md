# Simulación Rally - lote 20261210-063734-t494-vado-piezas

Preset `t494-vado-piezas` · velocidad `sprint` · 151 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t494-rio-full | 30 | 100 % ± 0 | 0 % ± 0 | 3.9 ± 0.1 | 0.0 ± 0.0 | 51 ± 4 | 1091 ± 3 | 125 ± 3 | 92 % ± 1 | 14.9 ± 1.3 | 11.4 ± 1.1 | 0 |
| t494-rio-indiv | 30 | 100 % ± 0 | 0 % ± 0 | 3.7 ± 0.1 | 0.0 ± 0.0 | 82 ± 7 | 1089 ± 3 | 135 ± 4 | 90 % ± 1 | 20.9 ± 1.6 | 17.1 ± 1.1 | 0 |
| t494-rio-nofire | 30 | 100 % ± 0 | 0 % ± 0 | 3.9 ± 0.1 | 0.0 ± 0.0 | 78 ± 6 | 1085 ± 2 | 126 ± 2 | 90 % ± 1 | 20.5 ± 1.8 | 16.7 ± 1.2 | 0 |
| t494-rio-notarget | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 60 ± 6 | 1092 ± 3 | 125 ± 2 | 93 % ± 1 | 18.2 ± 1.9 | 12.2 ± 1.1 | 0 |
| t494-rio-noform | 30 | 100 % ± 0 | 0 % ± 0 | 3.9 ± 0.1 | 0.0 ± 0.0 | 52 ± 4 | 1099 ± 3 | 123 ± 2 | 92 % ± 1 | 15.5 ± 1.3 | 11.9 ± 1.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t494-rio-full semilla 60600: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 150 de 150 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t494-rio-full: enemy:mob=124
- t494-rio-indiv: enemy:mob=130
- t494-rio-nofire: enemy:mob=124
- t494-rio-notarget: enemy:mob=120
- t494-rio-noform: enemy:mob=124

## Motivos de decisión (cambios registrados): ENGAGE 1695, FORMATION_HOLD 647, INSTRUCTION 1208, LOW_HEALTH_RETREAT 204, OUT_OF_RANGE 102, SEEK_ENEMY 838, TOO_CLOSE 75

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
