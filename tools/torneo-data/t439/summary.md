# Simulación Rally - lote 20261206-064702-t439-arcos64-2

Preset `t439-arcos64-2` · velocidad `sprint` · 301 corridas · 10 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t439-a64-c64-s76 | 30 | 97 % ± 3 | 3 % ± 3 | 13.2 ± 1.1 | 0.3 ± 0.3 | 23 ± 0 | 1766 ± 5 | 1331 ± 14 | 80 % ± 0 | 34.3 ± 0.1 | 10.0 ± 0.1 | 0 |
| t439-a64-s76-c64 | 30 | 17 % ± 7 | 83 % ± 7 | 1.0 ± 0.4 | 10.1 ± 1.2 | 24 ± 0 | 1369 ± 16 | 1765 ± 5 | 86 % ± 1 | 32.6 ± 0.2 | 8.0 ± 0.1 | 0 |
| t439-a64-c64-s78 | 30 | 90 % ± 6 | 10 % ± 6 | 9.9 ± 1.2 | 0.6 ± 0.4 | 25 ± 1 | 1811 ± 4 | 1373 ± 16 | 82 % ± 1 | 34.2 ± 0.1 | 9.8 ± 0.2 | 0 |
| t439-a64-s78-c64 | 30 | 17 % ± 7 | 83 % ± 7 | 0.7 ± 0.3 | 8.3 ± 1.1 | 26 ± 1 | 1404 ± 14 | 1813 ± 5 | 85 % ± 1 | 32.9 ± 0.1 | 8.2 ± 0.1 | 0 |
| t439-a64-c64-s80 | 30 | 70 % ± 9 | 30 % ± 9 | 7.1 ± 1.2 | 1.7 ± 0.6 | 26 ± 1 | 1850 ± 6 | 1410 ± 14 | 82 % ± 1 | 34.1 ± 0.1 | 9.1 ± 0.2 | 0 |
| t439-a64-s80-c64 | 30 | 60 % ± 9 | 40 % ± 9 | 5.6 ± 1.2 | 3.1 ± 0.8 | 26 ± 1 | 1462 ± 10 | 1807 ± 16 | 82 % ± 1 | 33.6 ± 0.1 | 9.4 ± 0.2 | 0 |
| t439-a64-c64-s82 | 30 | 50 % ± 9 | 50 % ± 9 | 3.9 ± 0.9 | 3.4 ± 0.9 | 28 ± 1 | 1879 ± 12 | 1456 ± 11 | 84 % ± 1 | 34.0 ± 0.2 | 8.7 ± 0.2 | 0 |
| t439-a64-s82-c64 | 30 | 77 % ± 8 | 23 % ± 8 | 8.2 ± 1.1 | 1.1 ± 0.4 | 26 ± 1 | 1486 ± 5 | 1815 ± 15 | 81 % ± 1 | 34.0 ± 0.1 | 8.9 ± 0.2 | 0 |
| t439-a64-c64-s84 | 30 | 13 % ± 6 | 87 % ± 6 | 1.1 ± 0.6 | 10.7 ± 1.3 | 25 ± 1 | 1834 ± 15 | 1479 ± 8 | 87 % ± 1 | 33.4 ± 0.1 | 9.2 ± 0.2 | 0 |
| t439-a64-s84-c64 | 30 | 97 % ± 3 | 3 % ± 3 | 13.7 ± 1.1 | 0.1 ± 0.1 | 24 ± 0 | 1492 ± 4 | 1780 ± 17 | 79 % ± 0 | 34.5 ± 0.1 | 9.2 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t439-a64-c64-s76 semilla 49500: sprint → red (0/9 vivos), normal → blue (19/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 176 de 176 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t439-a64-c64-s76: enemy:arrow=1523
- t439-a64-s76-c64: enemy:arrow=2249
- t439-a64-c64-s78: enemy:arrow=1622
- t439-a64-s78-c64: enemy:arrow=2319
- t439-a64-c64-s80: enemy:arrow=1708
- t439-a64-s80-c64: enemy:arrow=2231
- t439-a64-c64-s82: enemy:arrow=1804
- t439-a64-s82-c64: enemy:arrow=2215
- t439-a64-c64-s84: enemy:arrow=1886
- t439-a64-s84-c64: enemy:arrow=2109

## Motivos de decisión (cambios registrados): ENGAGE 47006, NONE 646, OUT_OF_RANGE 5216

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t439-a64-c64-s76: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
