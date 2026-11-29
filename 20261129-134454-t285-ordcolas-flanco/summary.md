# Simulación Rally - lote 20261129-134454-t285-ordcolas-flanco

Preset `t285-ordcolas-flanco` · velocidad `sprint` · 121 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t285-flanquear-b64-base | 20 | 95 % ± 3 | 5 % ± 3 | 20.3 ± 1.5 | 1.6 ± 1.1 | 83 ± 5 | 6928 ± 21 | 1286 ± 40 | 88 % ± 1 | 15.8 ± 1.1 | 19.4 ± 1.5 | 0 |
| t285-flanquear-b64-keep | 20 | 98 % ± 3 | 3 % ± 3 | 24.2 ± 1.3 | 0.2 ± 0.2 | 69 ± 3 | 6965 ± 10 | 1160 ± 41 | 87 % ± 1 | 15.5 ± 1.2 | 17.5 ± 1.2 | 0 |
| t285-flanquear-b64-keep-now-nodelay | 20 | 100 % ± 0 | 0 % ± 0 | 24.7 ± 1.0 | 0.0 ± 0.0 | 61 ± 3 | 6967 ± 10 | 1166 ± 32 | 87 % ± 1 | 13.7 ± 0.8 | 17.9 ± 0.9 | 0 |
| t285-flanquear-b100-base | 20 | 75 % ± 6 | 25 % ± 6 | 19.4 ± 2.9 | 26.0 ± 9.2 | 104 ± 5 | 10427 ± 152 | 2291 ± 85 | 91 % ± 1 | 11.9 ± 0.9 | 22.4 ± 1.5 | 0 |
| t285-flanquear-b100-keep | 20 | 98 % ± 3 | 3 % ± 3 | 29.4 ± 2.1 | 0.4 ± 0.4 | 85 ± 4 | 10852 ± 14 | 2012 ± 69 | 91 % ± 1 | 13.3 ± 1.1 | 16.6 ± 0.9 | 0 |
| t285-flanquear-b100-keep-now-nodelay | 20 | 98 % ± 3 | 3 % ± 3 | 31.5 ± 3.4 | 5.4 ± 5.4 | 75 ± 3 | 10792 ± 83 | 1968 ± 95 | 90 % ± 1 | 11.8 ± 0.5 | 17.2 ± 0.9 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t285-flanquear-b64-base semilla 28500: sprint → blue (30/0 vivos), normal → blue (24/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t285-flanquear-b64-base: enemy:mob=874
- t285-flanquear-b64-keep: enemy:mob=797
- t285-flanquear-b64-keep-now-nodelay: enemy:mob=786
- t285-flanquear-b100-base: enemy:mob=1612
- t285-flanquear-b100-keep: enemy:mob=1413
- t285-flanquear-b100-keep-now-nodelay: enemy:mob=1370

## Motivos de decisión (cambios registrados): ENGAGE 140495, FORMATION_HOLD 5184, INSTRUCTION 164817, LOW_HEALTH_RETREAT 1003, OUT_OF_RANGE 19291, SEEK_ENEMY 13272, TOO_CLOSE 1591

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
