# Simulación Rally - lote 20261205-081817-t415-qr-gvarcos32

Preset `t415-qr-gvarcos32` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t415-a-r32-gv72 | 30 | 100 % ± 0 | 0 % ± 0 | 22.7 ± 0.5 | 0.0 ± 0.0 | 31 ± 0 | 1039 ± 5 | 521 ± 5 | 77 % ± 0 | 9.2 ± 0.1 | 9.9 ± 0.1 | 0 |
| t415-a-gv72-r32 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 21.9 ± 0.4 | 34 ± 0 | 533 ± 4 | 1038 ± 6 | 0 % ± 0 | 11.5 ± 0.1 | 9.8 ± 0.2 | 0 |
| t415-a-r32-gv88 | 30 | 100 % ± 0 | 0 % ± 0 | 17.6 ± 0.6 | 0.0 ± 0.0 | 35 ± 0 | 1162 ± 5 | 590 ± 6 | 79 % ± 0 | 8.4 ± 0.1 | 9.4 ± 0.1 | 0 |
| t415-a-gv88-r32 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 18.1 ± 0.4 | 37 ± 0 | 582 ± 5 | 1145 ± 6 | 0 % ± 0 | 11.6 ± 0.1 | 10.3 ± 0.1 | 0 |
| t415-a-r32-gv104 | 30 | 100 % ± 0 | 0 % ± 0 | 12.6 ± 0.7 | 0.0 ± 0.0 | 39 ± 1 | 1232 ± 8 | 639 ± 7 | 81 % ± 0 | 8.2 ± 0.2 | 8.6 ± 0.1 | 0 |
| t415-a-gv104-r32 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 13.7 ± 0.8 | 39 ± 1 | 636 ± 7 | 1225 ± 6 | 0 % ± 0 | 11.5 ± 0.0 | 10.5 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t415-a-r32-gv72 semilla 40200: sprint → blue (24/0 vivos), normal → blue (21/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t415-a-r32-gv72: enemy:arrow=280
- t415-a-gv72-r32: enemy:arrow=1848 friend:arrow=312
- t415-a-r32-gv88: enemy:arrow=433
- t415-a-gv88-r32: enemy:arrow=2158 friend:arrow=482
- t415-a-r32-gv104: enemy:arrow=581
- t415-a-gv104-r32: enemy:arrow=2462 friend:arrow=658

## Motivos de decisión (cambios registrados): ENGAGE 11161, NONE 1119, OUT_OF_RANGE 5, TOO_CLOSE 4661

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- MUERTES QUE NO SON DEL ENEMIGO: t415-a-gv72-r32 - 14 % de las bajas azules ({enemy:arrow=1848.0, friend:arrow=312.0})
- MUERTES QUE NO SON DEL ENEMIGO: t415-a-gv88-r32 - 18 % de las bajas azules ({enemy:arrow=2158.0, friend:arrow=482.0})
- MUERTES QUE NO SON DEL ENEMIGO: t415-a-gv104-r32 - 21 % de las bajas azules ({enemy:arrow=2462.0, friend:arrow=658.0})
