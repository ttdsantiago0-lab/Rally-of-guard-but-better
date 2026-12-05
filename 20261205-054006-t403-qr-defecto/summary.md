# Simulación Rally - lote 20261205-054006-t403-qr-defecto

Preset `t403-qr-defecto` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t403-m64-c64-s66 | 30 | 100 % ± 0 | 0 % ± 0 | 25.8 ± 0.4 | 0.0 ± 0.0 | 20 ± 0 | 1532 ± 3 | 1003 ± 11 | 74 % ± 1 | 19.2 ± 0.2 | 12.3 ± 0.1 | 0 |
| t403-m64-c64-s66-q | 30 | 100 % ± 0 | 0 % ± 0 | 25.0 ± 0.5 | 0.0 ± 0.0 | 20 ± 0 | 1531 ± 3 | 1028 ± 14 | 74 % ± 1 | 19.1 ± 0.2 | 12.3 ± 0.1 | 0 |
| t403-m64-c64-s66-off | 30 | 33 % ± 9 | 67 % ± 9 | 3.5 ± 1.1 | 5.5 ± 1.0 | 29 ± 1 | 1478 ± 13 | 1446 ± 17 | 81 % ± 1 | 17.2 ± 0.4 | 10.2 ± 0.2 | 0 |
| t403-m64-s66-c64 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 23.2 ± 0.7 | 21 ± 0 | 1061 ± 15 | 1533 ± 4 | 86 % ± 1 | 12.6 ± 0.2 | 9.5 ± 0.2 | 0 |
| t403-m64-s66-c64-q | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 24.1 ± 0.7 | 21 ± 0 | 1055 ± 16 | 1534 ± 3 | 86 % ± 1 | 12.5 ± 0.2 | 9.5 ± 0.1 | 0 |
| t403-m64-s66-c64-off | 30 | 70 % ± 9 | 30 % ± 9 | 5.6 ± 0.9 | 2.0 ± 0.7 | 31 ± 1 | 1466 ± 11 | 1470 ± 14 | 79 % ± 1 | 19.2 ± 0.3 | 10.0 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t403-m64-c64-s66 semilla 41800: sprint → blue (28/0 vivos), normal → blue (21/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 91 de 91 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t403-m64-c64-s66: enemy:arrow=1078 enemy:mob=67
- t403-m64-c64-s66-q: enemy:arrow=1108 enemy:mob=61
- t403-m64-c64-s66-off: enemy:arrow=1688 enemy:mob=127
- t403-m64-s66-c64: enemy:arrow=1824 enemy:mob=156
- t403-m64-s66-c64-q: enemy:arrow=1816 enemy:mob=164
- t403-m64-s66-c64-off: enemy:arrow=1757 enemy:mob=56

## Motivos de decisión (cambios registrados): ENGAGE 31206, NONE 265, OUT_OF_RANGE 1416, SEEK_ENEMY 23, TOO_CLOSE 7591, UNIT_BROKEN 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
