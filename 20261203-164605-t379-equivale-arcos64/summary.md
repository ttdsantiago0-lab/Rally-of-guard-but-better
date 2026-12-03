# Simulación Rally - lote 20261203-164605-t379-equivale-arcos64

Preset `t379-equivale-arcos64` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t379-c64-s68 | 30 | 100 % ± 0 | 0 % ± 0 | 13.4 ± 0.9 | 0.0 ± 0.0 | 23 ± 0 | 1589 ± 3 | 1318 ± 14 | 77 % ± 0 | 33.4 ± 0.1 | 10.1 ± 0.1 | 0 |
| t379-c64-s72 | 30 | 70 % ± 9 | 30 % ± 9 | 8.7 ± 1.4 | 1.7 ± 0.6 | 25 ± 1 | 1659 ± 8 | 1381 ± 18 | 79 % ± 1 | 33.3 ± 0.1 | 10.0 ± 0.2 | 0 |
| t379-c64-s76 | 30 | 40 % ± 9 | 60 % ± 9 | 4.0 ± 1.1 | 5.9 ± 1.2 | 26 ± 1 | 1712 ± 13 | 1445 ± 12 | 82 % ± 1 | 33.0 ± 0.2 | 9.6 ± 0.2 | 0 |
| t379-s68-c64 | 30 | 13 % ± 6 | 87 % ± 6 | 0.5 ± 0.2 | 11.8 ± 1.3 | 24 ± 1 | 1344 ± 18 | 1577 ± 4 | 86 % ± 0 | 31.6 ± 0.1 | 8.0 ± 0.1 | 0 |
| t379-s72-c64 | 30 | 27 % ± 8 | 73 % ± 8 | 2.0 ± 0.7 | 6.9 ± 1.1 | 26 ± 1 | 1412 ± 14 | 1657 ± 10 | 84 % ± 1 | 32.6 ± 0.1 | 7.8 ± 0.1 | 0 |
| t379-s76-c64 | 30 | 63 % ± 9 | 37 % ± 9 | 8.1 ± 1.3 | 1.8 ± 0.5 | 26 ± 1 | 1476 ± 7 | 1676 ± 16 | 81 % ± 0 | 33.3 ± 0.1 | 8.6 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t379-c64-s68 semilla 38900: sprint → blue (16/0 vivos), normal → blue (13/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 94 de 94 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t379-c64-s68: enemy:arrow=1519
- t379-c64-s72: enemy:arrow=1660
- t379-c64-s76: enemy:arrow=1799
- t379-s68-c64: enemy:arrow=2026
- t379-s72-c64: enemy:arrow=2101
- t379-s76-c64: enemy:arrow=2037

## Motivos de decisión (cambios registrados): ENGAGE 26075, NONE 234, OUT_OF_RANGE 2140

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
