# Simulación Rally - lote 20261205-081756-t416-qr-arcos64

Preset `t416-qr-arcos64` · velocidad `sprint` · 241 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t416-a64-c64-s76 | 30 | 87 % ± 6 | 13 % ± 6 | 13.1 ± 1.3 | 0.4 ± 0.2 | 24 ± 1 | 1769 ± 4 | 1325 ± 18 | 80 % ± 0 | 34.2 ± 0.1 | 9.9 ± 0.2 | 0 |
| t416-a64-s76-c64 | 30 | 17 % ± 7 | 83 % ± 7 | 1.0 ± 0.4 | 13.0 ± 1.5 | 23 ± 0 | 1322 ± 21 | 1757 ± 4 | 86 % ± 0 | 32.3 ± 0.1 | 8.3 ± 0.1 | 0 |
| t416-a64-c64-s80 | 30 | 62 % ± 9 | 38 % ± 9 | 6.1 ± 1.2 | 3.0 ± 0.8 | 27 ± 1 | 1837 ± 10 | 1425 ± 15 | 82 % ± 1 | 34.2 ± 0.2 | 8.9 ± 0.2 | 0 |
| t416-a64-s80-c64 | 30 | 47 % ± 9 | 53 % ± 9 | 3.1 ± 0.9 | 4.8 ± 1.1 | 27 ± 1 | 1447 ± 13 | 1828 ± 10 | 83 % ± 0 | 33.4 ± 0.1 | 8.8 ± 0.2 | 0 |
| t416-a64-c64-s84 | 30 | 17 % ± 7 | 83 % ± 7 | 0.7 ± 0.4 | 8.4 ± 1.2 | 27 ± 1 | 1858 ± 17 | 1480 ± 4 | 86 % ± 1 | 33.6 ± 0.1 | 8.7 ± 0.2 | 0 |
| t416-a64-s84-c64 | 30 | 97 % ± 3 | 3 % ± 3 | 12.6 ± 1.1 | 0.0 ± 0.0 | 25 ± 1 | 1491 ± 4 | 1808 ± 14 | 79 % ± 0 | 34.5 ± 0.1 | 9.1 ± 0.1 | 0 |
| t416-a64-c64-s88 | 30 | 100 % ± 0 | 0 % ± 0 | 18.8 ± 1.1 | 0.0 ± 0.0 | 24 ± 1 | 2047 ± 3 | 1255 ± 16 | 77 % ± 0 | 34.4 ± 0.1 | 9.8 ± 0.1 | 0 |
| t416-a64-s88-c64 | 30 | 97 % ± 3 | 3 % ± 3 | 15.8 ± 1.1 | 0.4 ± 0.4 | 24 ± 0 | 1484 ± 7 | 1862 ± 16 | 78 % ± 0 | 34.3 ± 0.1 | 10.2 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t416-a64-c64-s76 semilla 41200: sprint → blue (19/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 156 de 156 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t416-a64-c64-s76: enemy:arrow=1527
- t416-a64-s76-c64: enemy:arrow=2251
- t416-a64-c64-s80: enemy:arrow=1738
- t416-a64-s80-c64: enemy:arrow=2306
- t416-a64-c64-s84: enemy:arrow=1898
- t416-a64-s84-c64: enemy:arrow=2141
- t416-a64-c64-s88: enemy:arrow=1355
- t416-a64-s88-c64: enemy:arrow=2166

## Motivos de decisión (cambios registrados): ENGAGE 38044, NONE 582, OUT_OF_RANGE 4214

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
