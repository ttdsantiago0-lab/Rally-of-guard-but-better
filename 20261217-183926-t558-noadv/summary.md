# Simulación Rally - lote 20261217-183926-t558-noadv

Preset `t558-noadv` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t558-calma-256-a160 | 30 | 100 % ± 0 | 0 % ± 0 | 256.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 12.4 ± 0.0 | 0 |
| t558-calma-256-calm | 30 | 100 % ± 0 | 0 % ± 0 | 256.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 12.4 ± 0.0 | 0 |
| t558-calma-256-noadv | 30 | 100 % ± 0 | 0 % ± 0 | 256.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 12.4 ± 0.0 | 0 |
| t558-pelea-128-a160 | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 59.2 ± 6.3 | 120 ± 0 | 18471 ± 281 | 2 ± 1 | 88 % ± 0 | 28.3 ± 0.2 | 10.0 ± 0.0 | 0 |
| t558-pelea-128-calm | 30 | 50 % ± 0 | 50 % ± 0 | 127.9 ± 0.0 | 60.7 ± 6.0 | 120 ± 0 | 20617 ± 340 | 17 ± 9 | 89 % ± 0 | 26.0 ± 0.5 | 10.2 ± 0.0 | 0 |
| t558-pelea-128-noadv | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 51.6 ± 7.3 | 120 ± 0 | 18800 ± 248 | 3 ± 1 | 89 % ± 0 | 27.7 ± 0.2 | 10.1 ± 0.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t558-calma-256-a160 semilla 79100: sprint → blue (256/0 vivos), normal → blue (256/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t558-pelea-128-calm: enemy:mob=1

## Motivos de decisión (cambios registrados): ENGAGE 89577, FORMATION_HOLD 378328, INSTRUCTION 441573, LOW_HEALTH_RETREAT 1, OUT_OF_RANGE 2067, SEEK_ENEMY 44940, STUCK 9, TOO_CLOSE 34

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t558-calma-256-a160: 30/30 corridas llegaron al tope de tiempo
- t558-calma-256-calm: 30/30 corridas llegaron al tope de tiempo
- t558-calma-256-noadv: 30/30 corridas llegaron al tope de tiempo
- t558-pelea-128-a160: 30/30 corridas llegaron al tope de tiempo
- t558-pelea-128-calm: 30/30 corridas llegaron al tope de tiempo
- t558-pelea-128-noadv: 30/30 corridas llegaron al tope de tiempo
