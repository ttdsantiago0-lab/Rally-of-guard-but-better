# Simulación Rally - lote 20261202-130159-t351-pelea-larga

Preset `t351-pelea-larga` · velocidad `sprint` · 33 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t351-b16-d20 | 8 | 100 % ± 0 | 0 % ± 0 | 15.4 ± 0.3 | 0.0 ± 0.0 | 13 ± 1 | 363 ± 4 | 78 ± 9 | 73 % ± 3 | 11.5 ± 1.2 | 12.8 ± 0.4 | 0 |
| t351-b16-d48 | 8 | 100 % ± 0 | 0 % ± 0 | 15.9 ± 0.1 | 0.0 ± 0.0 | 17 ± 0 | 362 ± 3 | 47 ± 5 | 53 % ± 3 | 21.9 ± 0.5 | 17.6 ± 0.4 | 0 |
| t351-b100-d20 | 8 | 100 % ± 0 | 0 % ± 0 | 91.4 ± 1.1 | 0.0 ± 0.0 | 20 ± 0 | 2307 ± 6 | 579 ± 25 | 62 % ± 2 | 13.4 ± 0.4 | 15.8 ± 0.2 | 0 |
| t351-b100-d48 | 8 | 100 % ± 0 | 0 % ± 0 | 94.8 ± 0.7 | 0.0 ± 0.0 | 25 ± 1 | 2276 ± 7 | 380 ± 20 | 51 % ± 2 | 22.8 ± 0.7 | 19.0 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t351-b16-d20 semilla 35800: sprint → blue (16/0 vivos), normal → blue (16/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 32 de 32 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t351-b16-d20: enemy:arrow=2 enemy:mob=3
- t351-b16-d48: enemy:mob=1
- t351-b100-d20: enemy:arrow=8 enemy:mob=61
- t351-b100-d48: enemy:arrow=7 enemy:mob=35

## Motivos de decisión (cambios registrados): ENGAGE 2637, LOW_HEALTH_RETREAT 333, NONE 1312, OUT_OF_RANGE 814, TOO_CLOSE 79

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
