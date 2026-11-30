# Simulación Rally - lote 20261130-071202-t304-vigente-avanzar

Preset `t304-vigente-avanzar` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t304-avanzar-b16-hoy | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 35 ± 0 | 1739 ± 4 | 221 ± 2 | 93 % ± 1 | 10.4 ± 0.2 | 10.2 ± 0.4 | 0 |
| t304-avanzar-b16-ayer | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 38 ± 1 | 1742 ± 3 | 222 ± 2 | 88 % ± 1 | 13.5 ± 0.8 | 13.2 ± 0.5 | 0 |
| t304-avanzar-b64-hoy | 30 | 100 % ± 0 | 0 % ± 0 | 31.4 ± 0.2 | 0.0 ± 0.0 | 44 ± 1 | 6960 ± 6 | 930 ± 9 | 95 % ± 1 | 10.3 ± 0.7 | 10.3 ± 0.2 | 0 |
| t304-avanzar-b64-ayer | 30 | 100 % ± 0 | 0 % ± 0 | 31.1 ± 0.3 | 0.0 ± 0.0 | 45 ± 1 | 6967 ± 9 | 932 ± 8 | 94 % ± 1 | 11.9 ± 1.0 | 10.7 ± 0.3 | 0 |
| t304-avanzar-b100-hoy | 30 | 100 % ± 0 | 0 % ± 0 | 45.5 ± 0.9 | 0.0 ± 0.0 | 52 ± 1 | 10840 ± 11 | 1509 ± 25 | 96 % ± 1 | 10.9 ± 0.6 | 10.6 ± 0.4 | 0 |
| t304-avanzar-b100-ayer | 30 | 100 % ± 0 | 0 % ± 0 | 46.8 ± 0.6 | 0.0 ± 0.0 | 56 ± 1 | 10847 ± 8 | 1483 ± 20 | 95 % ± 1 | 12.6 ± 1.1 | 9.3 ± 0.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t304-avanzar-b16-hoy semilla 30400: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t304-avanzar-b16-hoy: enemy:mob=240
- t304-avanzar-b16-ayer: enemy:mob=241
- t304-avanzar-b64-hoy: enemy:mob=979
- t304-avanzar-b64-ayer: enemy:mob=987
- t304-avanzar-b100-hoy: enemy:mob=1635
- t304-avanzar-b100-ayer: enemy:mob=1596

## Motivos de decisión (cambios registrados): ENGAGE 122892, FORMATION_HOLD 1999, INSTRUCTION 118328, LOW_HEALTH_RETREAT 872, OUT_OF_RANGE 3542, SEEK_ENEMY 487, TOO_CLOSE 2302

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
