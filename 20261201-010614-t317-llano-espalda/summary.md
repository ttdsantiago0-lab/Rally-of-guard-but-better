# Simulación Rally - lote 20261201-010614-t317-llano-espalda

Preset `t317-llano-espalda` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t317-rear | 30 | 100 % ± 0 | 0 % ± 0 | 7.0 ± 0.1 | 0.0 ± 0.0 | 12 ± 0 | 373 ± 2 | 56 ± 3 | 90 % ± 1 | 8.7 ± 0.2 | 9.5 ± 0.3 | 0 |
| t317-rear-solo | 30 | 100 % ± 0 | 0 % ± 0 | 6.5 ± 0.2 | 0.0 ± 0.0 | 14 ± 0 | 366 ± 2 | 68 ± 5 | 85 % ± 1 | 8.8 ± 0.2 | 9.3 ± 0.3 | 0 |
| t317-flank | 30 | 100 % ± 0 | 0 % ± 0 | 7.4 ± 0.1 | 0.0 ± 0.0 | 12 ± 0 | 370 ± 2 | 48 ± 3 | 93 % ± 1 | 8.3 ± 0.2 | 7.5 ± 0.2 | 0 |
| t317-flank-solo | 30 | 100 % ± 0 | 0 % ± 0 | 7.3 ± 0.1 | 0.0 ± 0.0 | 13 ± 0 | 367 ± 2 | 52 ± 3 | 91 % ± 1 | 7.9 ± 0.3 | 7.5 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t317-rear semilla 31700: sprint → blue (7/0 vivos), normal → blue (7/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t317-rear: enemy:arrow=1 enemy:mob=30
- t317-rear-solo: enemy:arrow=2 enemy:mob=42
- t317-flank: enemy:mob=19
- t317-flank-solo: enemy:mob=22

## Motivos de decisión (cambios registrados): ENGAGE 1149, LOW_HEALTH_RETREAT 200, NONE 1, OUT_OF_RANGE 1, SEEK_ENEMY 85, TOO_CLOSE 194

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
