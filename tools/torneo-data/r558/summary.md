# Simulación Rally - lote 20261217-172442-t558-noadv

Preset `t558-noadv` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t558-calma-256-a160 | 30 | 100 % ± 0 | 0 % ± 0 | 256.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 12.4 ± 0.0 | 0 |
| t558-calma-256-calm | 30 | 100 % ± 0 | 0 % ± 0 | 256.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 12.4 ± 0.0 | 0 |
| t558-calma-256-noadv | 30 | 100 % ± 0 | 0 % ± 0 | 256.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 12.4 ± 0.0 | 0 |
| t558-pelea-128-a160 | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 55.3 ± 6.1 | 120 ± 0 | 18246 ± 186 | 3 ± 1 | 89 % ± 0 | 28.4 ± 0.2 | 10.0 ± 0.0 | 0 |
| t558-pelea-128-calm | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 58.8 ± 5.4 | 120 ± 0 | 20034 ± 330 | 6 ± 2 | 89 % ± 0 | 26.8 ± 0.3 | 10.1 ± 0.0 | 0 |
| t558-pelea-128-noadv | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 62.7 ± 6.4 | 120 ± 0 | 18986 ± 207 | 4 ± 1 | 89 % ± 0 | 27.4 ± 0.2 | 10.1 ± 0.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t558-calma-256-a160 semilla 78700: sprint → blue (256/0 vivos), normal → blue (256/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Motivos de decisión (cambios registrados): ENGAGE 90659, FORMATION_HOLD 384615, INSTRUCTION 446557, LOW_HEALTH_RETREAT 2, OUT_OF_RANGE 1997, SEEK_ENEMY 43354, STUCK 10, TOO_CLOSE 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t558-calma-256-a160: 30/30 corridas llegaron al tope de tiempo
- t558-calma-256-calm: 30/30 corridas llegaron al tope de tiempo
- t558-calma-256-noadv: 30/30 corridas llegaron al tope de tiempo
- t558-pelea-128-a160: 30/30 corridas llegaron al tope de tiempo
- t558-pelea-128-calm: 30/30 corridas llegaron al tope de tiempo
- t558-pelea-128-noadv: 30/30 corridas llegaron al tope de tiempo
