# Simulación Rally - lote 20261129-070910-t270-llano-grupo

Preset `t270-llano-grupo` · velocidad `sprint` · 121 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t270-llano-nada-v8 | 60 | 100 % ± 0 | 0 % ± 0 | 6.8 ± 0.1 | 0.0 ± 0.0 | 7 ± 0 | 213 ± 1 | 54 ± 2 | 90 % ± 1 | 6.9 ± 0.1 | 6.8 ± 0.1 | 0 |
| t270-llano-nada-v8-solo | 60 | 100 % ± 0 | 0 % ± 0 | 6.4 ± 0.1 | 0.0 ± 0.0 | 8 ± 0 | 212 ± 1 | 60 ± 2 | 87 % ± 1 | 7.4 ± 0.2 | 7.3 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t270-llano-nada-v8 semilla 27000: sprint → blue (6/0 vivos), normal → blue (7/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t270-llano-nada-v8: enemy:mob=74
- t270-llano-nada-v8-solo: enemy:mob=95

## Motivos de decisión (cambios registrados): ENGAGE 971, LOW_HEALTH_RETREAT 228, NONE 4, SEEK_ENEMY 42, TOO_CLOSE 3

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
