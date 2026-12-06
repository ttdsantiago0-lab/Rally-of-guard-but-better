# Simulación Rally - lote 20261206-193349-t455-ord-espejo

Preset `t455-ord-espejo` · velocidad `sprint` · 151 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t455-rr100-avanzar | 30 | 57 % ± 9 | 43 % ± 9 | 22.5 ± 3.9 | 10.1 ± 2.5 | 92 ± 9 | 2269 ± 38 | 2120 ± 58 | 70 % ± 1 | 41.2 ± 0.8 | 9.9 ± 0.1 | 0 |
| t455-rr100-mantener_linea | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 44.1 ± 0.9 | 62 ± 2 | 1496 ± 29 | 2407 ± 4 | 80 % ± 1 | 38.5 ± 0.2 | 9.1 ± 0.1 | 0 |
| t455-rr100-retirarse | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 48.2 ± 0.5 | 48 ± 1 | 1403 ± 17 | 2408 ± 5 | 80 % ± 0 | 37.6 ± 0.2 | 8.8 ± 0.1 | 0 |
| t455-rr100-flanquear | 30 | 37 % ± 9 | 63 % ± 9 | 8.0 ± 2.4 | 13.5 ± 2.3 | 66 ± 5 | 2178 ± 40 | 2304 ± 29 | 77 % ± 1 | 34.3 ± 0.6 | 11.8 ± 0.3 | 0 |
| t455-rr100-nada | 30 | 43 % ± 9 | 57 % ± 9 | 10.1 ± 2.5 | 12.9 ± 2.3 | 74 ± 4 | 2224 ± 32 | 2241 ± 38 | 59 % ± 1 | 39.4 ± 0.5 | 14.3 ± 0.5 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t455-rr100-avanzar semilla 52500: sprint → blue (58/0 vivos), normal → blue (51/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 42 de 42 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t455-rr100-avanzar: enemy:arrow=2325
- t455-rr100-mantener_linea: enemy:arrow=3000
- t455-rr100-retirarse: enemy:arrow=3000
- t455-rr100-flanquear: enemy:arrow=2759 enemy:mob=1
- t455-rr100-nada: enemy:arrow=2624 enemy:mob=74

## Motivos de decisión (cambios registrados): ENGAGE 64944, FORMATION_HOLD 53685, INSTRUCTION 72873, LOW_HEALTH_RETREAT 22146, NONE 13017, OUT_OF_RANGE 40924, SEEK_ENEMY 8407, TOO_CLOSE 1, UNIT_BROKEN 17

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
