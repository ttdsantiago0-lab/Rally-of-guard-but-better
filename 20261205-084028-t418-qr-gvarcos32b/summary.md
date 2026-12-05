# Simulación Rally - lote 20261205-084028-t418-qr-gvarcos32b

Preset `t418-qr-gvarcos32b` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t418-a-r32-gv120 | 30 | 97 % ± 3 | 3 % ± 3 | 8.1 ± 0.7 | 0.1 ± 0.1 | 42 ± 1 | 1288 ± 7 | 683 ± 6 | 85 % ± 0 | 7.4 ± 0.1 | 8.1 ± 0.2 | 0 |
| t418-a-gv120-r32 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 9.2 ± 0.6 | 42 ± 1 | 678 ± 5 | 1289 ± 6 | 0 % ± 0 | 11.7 ± 0.0 | 10.5 ± 0.1 | 0 |
| t418-a-r32-gv136 | 30 | 57 % ± 9 | 43 % ± 9 | 3.7 ± 0.8 | 3.2 ± 0.9 | 43 ± 1 | 1313 ± 8 | 717 ± 5 | 88 % ± 0 | 6.6 ± 0.1 | 7.7 ± 0.2 | 0 |
| t418-a-gv136-r32 | 30 | 23 % ± 8 | 77 % ± 8 | 2.0 ± 0.8 | 5.9 ± 0.8 | 44 ± 1 | 711 ± 5 | 1294 ± 10 | 0 % ± 0 | 11.7 ± 0.0 | 11.0 ± 0.1 | 0 |
| t418-a-r32-gv152 | 30 | 30 % ± 9 | 70 % ± 9 | 1.5 ± 0.6 | 8.0 ± 1.3 | 42 ± 1 | 1292 ± 15 | 736 ± 3 | 91 % ± 0 | 6.5 ± 0.1 | 7.5 ± 0.1 | 0 |
| t418-a-gv152-r32 | 30 | 53 % ± 9 | 47 % ± 9 | 5.1 ± 1.1 | 2.3 ± 0.6 | 44 ± 1 | 731 ± 4 | 1301 ± 12 | 0 % ± 0 | 11.8 ± 0.0 | 11.6 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t418-a-r32-gv120 semilla 40200: sprint → blue (11/0 vivos), normal → blue (7/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 55 de 55 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t418-a-r32-gv120: enemy:arrow=716
- t418-a-gv120-r32: enemy:arrow=2654 friend:arrow=945 other(minecraft:arrow):arrow=1
- t418-a-r32-gv136: enemy:arrow=848
- t418-a-gv136-r32: enemy:arrow=2725 friend:arrow=1295
- t418-a-r32-gv152: enemy:arrow=914
- t418-a-gv152-r32: enemy:arrow=2848 friend:arrow=1559

## Motivos de decisión (cambios registrados): ENGAGE 13023, NONE 907, OUT_OF_RANGE 1, TOO_CLOSE 7135

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- MUERTES QUE NO SON DEL ENEMIGO: t418-a-gv120-r32 - 26 % de las bajas azules ({enemy:arrow=2654.0, friend:arrow=945.0, other(minecraft:arrow):arrow=1.0})
- MUERTES QUE NO SON DEL ENEMIGO: t418-a-gv136-r32 - 32 % de las bajas azules ({enemy:arrow=2725.0, friend:arrow=1295.0})
- MUERTES QUE NO SON DEL ENEMIGO: t418-a-gv152-r32 - 35 % de las bajas azules ({enemy:arrow=2848.0, friend:arrow=1559.0})
