# Simulación Rally - lote 20261130-060016-t298-bowwalk-juego-retirarse

Preset `t298-bowwalk-juego-retirarse` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t298-retirarse-b100-base | 30 | 100 % ± 0 | 0 % ± 0 | 44.7 ± 0.9 | 0.0 ± 0.0 | 59 ± 2 | 10858 ± 7 | 1543 ± 27 | 95 % ± 0 | 14.8 ± 1.4 | 11.5 ± 0.4 | 0 |
| t298-retirarse-b100-juego | 30 | 100 % ± 0 | 0 % ± 0 | 46.9 ± 0.5 | 0.0 ± 0.0 | 54 ± 2 | 10845 ± 7 | 1477 ± 17 | 95 % ± 1 | 12.7 ± 1.0 | 12.2 ± 0.3 | 0 |
| t298-retirarse-b100-oraculo | 30 | 100 % ± 0 | 0 % ± 0 | 44.6 ± 0.8 | 0.0 ± 0.0 | 52 ± 1 | 10844 ± 9 | 1550 ± 25 | 96 % ± 0 | 11.0 ± 0.7 | 12.4 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t298-retirarse-b100-base semilla 29900: sprint → blue (41/0 vivos), normal → blue (43/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t298-retirarse-b100-base: enemy:mob=1660
- t298-retirarse-b100-juego: enemy:mob=1592
- t298-retirarse-b100-oraculo: enemy:mob=1663

## Motivos de decisión (cambios registrados): ENGAGE 112633, FORMATION_HOLD 9431, INSTRUCTION 116654, LOW_HEALTH_RETREAT 686, OUT_OF_RANGE 1702, SEEK_ENEMY 1296, TOO_CLOSE 2884

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
