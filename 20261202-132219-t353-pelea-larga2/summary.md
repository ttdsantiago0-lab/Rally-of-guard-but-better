# Simulación Rally - lote 20261202-132219-t353-pelea-larga2

Preset `t353-pelea-larga2` · velocidad `sprint` · 33 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t353-rr16 | 8 | 63 % ± 18 | 38 % ± 18 | 3.1 ± 1.0 | 1.1 ± 0.6 | 48 ± 10 | 365 ± 7 | 328 ± 18 | 53 % ± 2 | 40.9 ± 1.7 | 13.1 ± 2.1 | 0 |
| t353-rr100 | 8 | 75 % ± 16 | 25 % ± 16 | 21.0 ± 4.8 | 6.5 ± 4.3 | 65 ± 3 | 2279 ± 52 | 2079 ± 71 | 55 % ± 1 | 39.7 ± 0.7 | 14.0 ± 0.6 | 0 |
| t353-gv2-16 | 8 | 100 % ± 0 | 0 % ± 0 | 10.8 ± 0.9 | 0.0 ± 0.0 | 28 ± 1 | 726 ± 4 | 171 ± 15 | 63 % ± 2 | 18.7 ± 0.8 | 15.7 ± 0.6 | 0 |
| t353-gv2-100 | 8 | 100 % ± 0 | 0 % ± 0 | 48.6 ± 0.4 | 0.0 ± 0.0 | 42 ± 1 | 4607 ± 16 | 1319 ± 19 | 79 % ± 4 | 18.8 ± 0.9 | 14.0 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t353-rr16 semilla 35900: sprint → blue (2/0 vivos), normal → red (0/4 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 27 de 27 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t353-rr16: enemy:arrow=103
- t353-rr100: enemy:arrow=594 enemy:mob=38
- t353-gv2-16: enemy:arrow=18 enemy:mob=24
- t353-gv2-100: enemy:arrow=52 enemy:mob=359

## Motivos de decisión (cambios registrados): ENGAGE 4860, LOW_HEALTH_RETREAT 2276, NONE 1716, OUT_OF_RANGE 3284, SEEK_ENEMY 163, STUCK 1, TOO_CLOSE 77, UNIT_BROKEN 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t353-rr16: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
