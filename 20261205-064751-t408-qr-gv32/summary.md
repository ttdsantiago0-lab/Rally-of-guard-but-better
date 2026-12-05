# Simulación Rally - lote 20261205-064751-t408-qr-gv32

Preset `t408-qr-gv32` · velocidad `sprint` · 241 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t408-r32-gv48 | 30 | 70 % ± 9 | 30 % ± 9 | 6.4 ± 1.0 | 2.2 ± 0.9 | 35 ± 1 | 945 ± 12 | 666 ± 12 | 71 % ± 1 | 7.0 ± 0.3 | 12.1 ± 0.5 | 0 |
| t408-gv48-r32 | 30 | 17 % ± 7 | 83 % ± 7 | 1.5 ± 0.8 | 8.4 ± 1.1 | 36 ± 1 | 636 ± 15 | 951 ± 11 | 0 % ± 0 | 6.9 ± 0.2 | 12.6 ± 0.4 | 0 |
| t408-r32-gv48-off | 30 | 43 % ± 9 | 57 % ± 9 | 2.8 ± 0.7 | 7.1 ± 1.4 | 35 ± 1 | 869 ± 18 | 714 ± 7 | 77 % ± 1 | 5.7 ± 0.2 | 11.3 ± 0.5 | 0 |
| t408-gv48-r32-off | 30 | 43 % ± 9 | 57 % ± 9 | 5.2 ± 1.3 | 4.5 ± 0.9 | 38 ± 2 | 694 ± 11 | 890 ± 18 | 0 % ± 0 | 7.4 ± 0.2 | 12.2 ± 0.3 | 0 |
| t408-r32-gv56 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 25.2 ± 1.3 | 26 ± 1 | 755 ± 20 | 741 ± 1 | 82 % ± 1 | 4.7 ± 0.1 | 11.9 ± 0.4 | 0 |
| t408-gv56-r32 | 30 | 87 % ± 6 | 13 % ± 6 | 18.3 ± 1.9 | 0.6 ± 0.3 | 31 ± 1 | 738 ± 3 | 828 ± 27 | 0 % ± 0 | 8.7 ± 0.2 | 13.0 ± 0.3 | 0 |
| t408-r32-gv64 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 38.7 ± 1.2 | 23 ± 1 | 689 ± 15 | 742 ± 1 | 83 % ± 1 | 4.5 ± 0.0 | 10.9 ± 0.4 | 0 |
| t408-gv64-r32 | 30 | 100 % ± 0 | 0 % ± 0 | 36.7 ± 1.6 | 0.0 ± 0.0 | 24 ± 1 | 740 ± 1 | 713 ± 17 | 0 % ± 0 | 8.6 ± 0.2 | 13.3 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t408-r32-gv48 semilla 40200: sprint → blue (11/0 vivos), normal → red (0/18 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 34 de 34 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t408-r32-gv48: enemy:arrow=271 enemy:mob=496
- t408-gv48-r32: enemy:arrow=496 enemy:mob=832 friend:arrow=66
- t408-r32-gv48-off: enemy:arrow=271 enemy:mob=606
- t408-gv48-r32-off: enemy:arrow=495 enemy:mob=686 friend:arrow=101 other(minecraft:arrow):arrow=1
- t408-r32-gv56: enemy:arrow=223 enemy:mob=737
- t408-gv56-r32: enemy:arrow=447 enemy:mob=513 friend:arrow=170
- t408-r32-gv64: enemy:arrow=183 enemy:mob=777
- t408-gv64-r32: enemy:arrow=256 enemy:mob=389 friend:arrow=173

## Motivos de decisión (cambios registrados): ENGAGE 11177, NONE 751, OUT_OF_RANGE 76, TOO_CLOSE 3625

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t408-r32-gv48: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
- MUERTES QUE NO SON DEL ENEMIGO: t408-gv56-r32 - 15 % de las bajas azules ({enemy:arrow=447.0, enemy:mob=513.0, friend:arrow=170.0})
- MUERTES QUE NO SON DEL ENEMIGO: t408-gv64-r32 - 21 % de las bajas azules ({enemy:arrow=256.0, enemy:mob=389.0, friend:arrow=173.0})
