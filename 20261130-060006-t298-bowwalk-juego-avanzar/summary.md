# Simulación Rally - lote 20261130-060006-t298-bowwalk-juego-avanzar

Preset `t298-bowwalk-juego-avanzar` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t298-avanzar-b100-base | 30 | 100 % ± 0 | 0 % ± 0 | 45.0 ± 0.8 | 0.0 ± 0.0 | 55 ± 1 | 10849 ± 7 | 1534 ± 25 | 94 % ± 1 | 11.9 ± 0.9 | 10.7 ± 0.4 | 0 |
| t298-avanzar-b100-juego | 30 | 100 % ± 0 | 0 % ± 0 | 45.3 ± 0.9 | 0.0 ± 0.0 | 53 ± 1 | 10861 ± 10 | 1522 ± 27 | 95 % ± 1 | 11.0 ± 0.7 | 10.4 ± 0.4 | 0 |
| t298-avanzar-b100-oraculo | 30 | 100 % ± 0 | 0 % ± 0 | 44.1 ± 0.9 | 0.0 ± 0.0 | 54 ± 1 | 10844 ± 10 | 1552 ± 24 | 96 % ± 0 | 10.3 ± 0.7 | 10.9 ± 0.5 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t298-avanzar-b100-base semilla 29900: sprint → blue (50/0 vivos), normal → blue (46/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t298-avanzar-b100-base: enemy:mob=1649
- t298-avanzar-b100-juego: enemy:mob=1642
- t298-avanzar-b100-oraculo: enemy:mob=1678

## Motivos de decisión (cambios registrados): ENGAGE 114975, FORMATION_HOLD 1319, INSTRUCTION 110872, LOW_HEALTH_RETREAT 760, OUT_OF_RANGE 2979, SEEK_ENEMY 391, TOO_CLOSE 2572

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
