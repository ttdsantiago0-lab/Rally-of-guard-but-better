# Simulación Rally - lote 20261130-071206-t304-vigente-flanquear

Preset `t304-vigente-flanquear` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t304-flanquear-b16-hoy | 30 | 100 % ± 0 | 0 % ± 0 | 7.8 ± 0.1 | 0.0 ± 0.0 | 50 ± 1 | 1745 ± 4 | 233 ± 4 | 82 % ± 1 | 16.5 ± 0.6 | 18.2 ± 0.7 | 0 |
| t304-flanquear-b16-ayer | 30 | 98 % ± 2 | 2 % ± 2 | 7.6 ± 0.1 | 0.1 ± 0.1 | 59 ± 3 | 1743 ± 5 | 240 ± 4 | 82 % ± 1 | 21.1 ± 1.1 | 18.6 ± 0.7 | 0 |
| t304-flanquear-b64-hoy | 30 | 100 % ± 0 | 0 % ± 0 | 24.6 ± 0.9 | 0.0 ± 0.0 | 66 ± 2 | 6964 ± 6 | 1156 ± 31 | 86 % ± 1 | 14.3 ± 0.6 | 17.9 ± 0.8 | 0 |
| t304-flanquear-b64-ayer | 30 | 93 % ± 3 | 7 % ± 3 | 19.6 ± 1.4 | 1.6 ± 0.8 | 83 ± 3 | 6947 ± 15 | 1284 ± 40 | 87 % ± 1 | 16.8 ± 1.5 | 19.7 ± 1.1 | 0 |
| t304-flanquear-b100-hoy | 30 | 95 % ± 3 | 5 % ± 3 | 28.8 ± 2.3 | 2.2 ± 1.3 | 84 ± 3 | 10829 ± 17 | 2054 ± 72 | 90 % ± 0 | 13.1 ± 0.5 | 19.0 ± 0.8 | 0 |
| t304-flanquear-b100-ayer | 30 | 77 % ± 5 | 23 % ± 5 | 25.9 ± 2.2 | 9.1 ± 5.5 | 102 ± 4 | 10697 ± 95 | 2118 ± 68 | 89 % ± 1 | 14.1 ± 0.8 | 20.0 ± 1.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t304-flanquear-b16-hoy semilla 30400: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t304-flanquear-b16-hoy: enemy:mob=246
- t304-flanquear-b16-ayer: enemy:mob=253
- t304-flanquear-b64-hoy: enemy:mob=1181
- t304-flanquear-b64-ayer: enemy:mob=1331
- t304-flanquear-b100-hoy: enemy:mob=2135
- t304-flanquear-b100-ayer: enemy:mob=2222

## Motivos de decisión (cambios registrados): ENGAGE 156283, FORMATION_HOLD 7317, INSTRUCTION 190239, LOW_HEALTH_RETREAT 1153, OUT_OF_RANGE 24351, SEEK_ENEMY 17880, TOO_CLOSE 1202

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
