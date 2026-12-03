# Simulación Rally - lote 20261203-140453-t365-mixto16b

Preset `t365-mixto16b` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t365-r18 | 30 | 100 % ± 0 | 0 % ± 0 | 12.2 ± 0.3 | 0.0 ± 0.0 | 9 ± 0 | 480 ± 2 | 129 ± 7 | 87 % ± 1 | 9.1 ± 0.2 | 8.8 ± 0.1 | 0 |
| t365-r18-solo | 30 | 100 % ± 0 | 0 % ± 0 | 11.3 ± 0.4 | 0.0 ± 0.0 | 11 ± 0 | 480 ± 2 | 150 ± 7 | 83 % ± 1 | 9.7 ± 0.2 | 8.4 ± 0.1 | 0 |
| t365-r20 | 30 | 100 % ± 0 | 0 % ± 0 | 10.5 ± 0.3 | 0.0 ± 0.0 | 11 ± 0 | 534 ± 2 | 168 ± 6 | 90 % ± 1 | 9.6 ± 0.2 | 8.3 ± 0.2 | 0 |
| t365-r20-solo | 30 | 100 % ± 0 | 0 % ± 0 | 9.5 ± 0.3 | 0.0 ± 0.0 | 12 ± 0 | 533 ± 2 | 184 ± 5 | 83 % ± 1 | 10.3 ± 0.2 | 8.0 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t365-r18 semilla 37200: sprint → blue (12/0 vivos), normal → blue (14/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t365-r18: enemy:mob=114
- t365-r18-solo: enemy:mob=140
- t365-r20: enemy:mob=165
- t365-r20-solo: enemy:mob=196

## Motivos de decisión (cambios registrados): ENGAGE 1936, LOW_HEALTH_RETREAT 616, NONE 5, SEEK_ENEMY 114

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
