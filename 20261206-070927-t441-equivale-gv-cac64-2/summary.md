# Simulación Rally - lote 20261206-070927-t441-equivale-gv-cac64-2

Preset `t441-equivale-gv-cac64-2` · velocidad `sprint` · 361 corridas · 12 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t441-r64-gv64 | 30 | 100 % ± 0 | 0 % ± 0 | 28.7 ± 1.3 | 0.0 ± 0.0 | 19 ± 0 | 1536 ± 0 | 1192 ± 14 | 0 % ± 0 | 5.5 ± 0.2 | 11.1 ± 0.2 | 0 |
| t441-gv64-r64 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 32.4 ± 1.1 | 18 ± 0 | 1129 ± 13 | 1536 ± 0 | 0 % ± 0 | 3.5 ± 0.0 | 9.3 ± 0.3 | 0 |
| t441-r64-gv68 | 30 | 97 % ± 3 | 3 % ± 3 | 21.7 ± 1.6 | 0.2 ± 0.2 | 21 ± 0 | 1630 ± 2 | 1288 ± 18 | 0 % ± 0 | 4.9 ± 0.1 | 10.3 ± 0.2 | 0 |
| t441-gv68-r64 | 30 | 3 % ± 3 | 97 % ± 3 | 0.3 ± 0.3 | 20.0 ± 1.5 | 21 ± 0 | 1301 ± 19 | 1628 ± 4 | 0 % ± 0 | 3.6 ± 0.0 | 8.2 ± 0.2 | 0 |
| t441-r64-gv70 | 30 | 97 % ± 3 | 3 % ± 3 | 16.3 ± 1.5 | 0.4 ± 0.4 | 22 ± 0 | 1676 ± 4 | 1360 ± 18 | 0 % ± 0 | 4.5 ± 0.1 | 9.8 ± 0.3 | 0 |
| t441-gv70-r64 | 30 | 3 % ± 3 | 97 % ± 3 | 0.2 ± 0.2 | 17.8 ± 1.7 | 22 ± 0 | 1338 ± 21 | 1679 ± 1 | 0 % ± 0 | 3.6 ± 0.0 | 7.7 ± 0.3 | 0 |
| t441-r64-gv72 | 30 | 60 % ± 9 | 40 % ± 9 | 7.7 ± 1.6 | 5.8 ± 1.7 | 23 ± 0 | 1670 ± 17 | 1451 ± 19 | 0 % ± 0 | 4.3 ± 0.1 | 9.5 ± 0.3 | 0 |
| t441-gv72-r64 | 30 | 23 % ± 8 | 77 % ± 8 | 2.6 ± 1.0 | 12.4 ± 1.6 | 23 ± 1 | 1397 ± 18 | 1698 ± 12 | 0 % ± 0 | 3.7 ± 0.0 | 7.9 ± 0.2 | 0 |
| t441-r64-gv74 | 30 | 27 % ± 8 | 73 % ± 8 | 2.8 ± 1.1 | 11.8 ± 1.7 | 23 ± 1 | 1643 ± 20 | 1506 ± 12 | 0 % ± 0 | 4.1 ± 0.1 | 8.8 ± 0.2 | 0 |
| t441-gv74-r64 | 30 | 73 % ± 8 | 27 % ± 8 | 11.0 ± 1.8 | 3.0 ± 1.1 | 23 ± 1 | 1503 ± 13 | 1650 ± 21 | 0 % ± 0 | 3.9 ± 0.1 | 8.4 ± 0.3 | 0 |
| t441-r64-gv76 | 30 | 17 % ± 7 | 83 % ± 7 | 1.6 ± 0.7 | 16.8 ± 2.0 | 23 ± 0 | 1632 ± 23 | 1523 ± 6 | 0 % ± 0 | 4.0 ± 0.0 | 8.9 ± 0.2 | 0 |
| t441-gv76-r64 | 30 | 90 % ± 6 | 10 % ± 6 | 17.4 ± 2.0 | 1.1 ± 0.8 | 23 ± 1 | 1525 ± 8 | 1631 ± 23 | 0 % ± 0 | 4.2 ± 0.1 | 8.8 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t441-r64-gv64 semilla 49900: sprint → blue (30/0 vivos), normal → blue (41/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 119 de 119 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t441-r64-gv64: enemy:mob=1058
- t441-gv64-r64: enemy:mob=1920
- t441-r64-gv68: enemy:mob=1270
- t441-gv68-r64: enemy:mob=2030
- t441-r64-gv70: enemy:mob=1430
- t441-gv70-r64: enemy:mob=2095
- t441-r64-gv72: enemy:mob=1689
- t441-gv72-r64: enemy:mob=2081
- t441-r64-gv74: enemy:mob=1837
- t441-gv74-r64: enemy:mob=1890
- t441-r64-gv76: enemy:mob=1871
- t441-gv76-r64: enemy:mob=1759

## Motivos de decisión (cambios registrados): ENGAGE 25664, NONE 6407

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
