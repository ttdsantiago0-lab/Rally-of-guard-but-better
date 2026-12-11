# Simulación Rally - lote 20261211-050203-t498-vado-piezas-2

Preset `t498-vado-piezas-2` · velocidad `sprint` · 151 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t498-rio-full | 30 | 100 % ± 0 | 0 % ± 0 | 3.9 ± 0.1 | 0.0 ± 0.0 | 54 ± 6 | 1091 ± 3 | 125 ± 3 | 93 % ± 1 | 15.6 ± 1.7 | 10.2 ± 1.0 | 0 |
| t498-rio-indiv | 30 | 100 % ± 0 | 0 % ± 0 | 3.8 ± 0.1 | 0.0 ± 0.0 | 83 ± 6 | 1086 ± 3 | 132 ± 3 | 89 % ± 1 | 22.6 ± 1.8 | 17.5 ± 1.2 | 0 |
| t498-rio-nofire | 30 | 100 % ± 0 | 0 % ± 0 | 3.7 ± 0.1 | 0.0 ± 0.0 | 77 ± 6 | 1086 ± 3 | 132 ± 3 | 90 % ± 1 | 19.2 ± 1.6 | 16.0 ± 1.2 | 0 |
| t498-rio-notarget | 30 | 100 % ± 0 | 0 % ± 0 | 3.8 ± 0.1 | 0.0 ± 0.0 | 54 ± 5 | 1098 ± 3 | 125 ± 3 | 93 % ± 1 | 15.6 ± 1.5 | 11.6 ± 1.1 | 0 |
| t498-rio-noform | 30 | 100 % ± 0 | 0 % ± 0 | 3.9 ± 0.1 | 0.0 ± 0.0 | 55 ± 4 | 1096 ± 3 | 128 ± 3 | 93 % ± 1 | 16.1 ± 1.6 | 11.4 ± 1.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t498-rio-full semilla 61900: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 150 de 150 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t498-rio-full: enemy:mob=123
- t498-rio-indiv: enemy:mob=125
- t498-rio-nofire: enemy:mob=128
- t498-rio-notarget: enemy:mob=126
- t498-rio-noform: enemy:mob=124

## Motivos de decisión (cambios registrados): ENGAGE 1726, FORMATION_HOLD 622, INSTRUCTION 1208, LOW_HEALTH_RETREAT 212, OUT_OF_RANGE 94, SEEK_ENEMY 811, STUCK 1, TOO_CLOSE 76

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
