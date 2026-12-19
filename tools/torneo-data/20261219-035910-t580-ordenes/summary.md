# Simulación Rally - lote 20261219-035910-t580-ordenes

Preset `t580-ordenes` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t580-avanzar-100 | 30 | 90 % ± 6 | 10 % ± 6 | 40.4 ± 3.5 | 1.9 ± 1.1 | 83 ± 4 | 2367 ± 12 | 1814 ± 59 | 65 % ± 1 | 44.5 ± 1.0 | 10.0 ± 0.1 | 0 |
| t580-flanquear-100 | 30 | 48 % ± 9 | 52 % ± 9 | 8.5 ± 1.9 | 7.8 ± 1.5 | 75 ± 9 | 2267 ± 23 | 2304 ± 22 | 79 % ± 1 | 33.6 ± 1.2 | 11.6 ± 0.3 | 0 |
| t580-retirarse-100 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 50.1 ± 0.3 | 46 ± 1 | 1371 ± 14 | 2399 ± 4 | 80 % ± 1 | 38.0 ± 0.2 | 8.5 ± 0.1 | 0 |
| t580-mantener-100 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 41.2 ± 1.3 | 59 ± 1 | 1627 ± 38 | 2410 ± 6 | 81 % ± 1 | 38.2 ± 0.2 | 8.5 ± 0.2 | 0 |
| t580-retirarse-16 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 7.7 ± 0.1 | 38 ± 1 | 208 ± 4 | 380 ± 2 | 84 % ± 2 | 41.1 ± 0.2 | 5.8 ± 0.1 | 0 |
| t580-avanzar-16 | 30 | 10 % ± 6 | 90 % ± 6 | 0.3 ± 0.2 | 5.7 ± 0.4 | 32 ± 3 | 282 ± 8 | 373 ± 3 | 76 % ± 1 | 38.5 ± 0.4 | 6.7 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t580-avanzar-100 semilla 82850: sprint → blue (57/0 vivos), normal → blue (64/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 45 de 45 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t580-avanzar-100: enemy:arrow=1789
- t580-flanquear-100: enemy:arrow=2744 enemy:mob=1
- t580-retirarse-100: enemy:arrow=3000
- t580-mantener-100: enemy:arrow=3000
- t580-retirarse-16: enemy:arrow=480
- t580-avanzar-16: enemy:arrow=470

## Motivos de decisión (cambios registrados): ENGAGE 54224, FORMATION_HOLD 52812, INSTRUCTION 77513, LOW_HEALTH_RETREAT 16723, NONE 7171, OUT_OF_RANGE 30396, SEEK_ENEMY 7229, STUCK 1, TOO_CLOSE 2, UNIT_BROKEN 49

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
