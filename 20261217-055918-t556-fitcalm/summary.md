# Simulación Rally - lote 20261217-055918-t556-fitcalm

Preset `t556-fitcalm` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t556-calma-256-a160 | 30 | 100 % ± 0 | 0 % ± 0 | 256.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 12.4 ± 0.0 | 0 |
| t556-calma-256-fit | 30 | 100 % ± 0 | 0 % ± 0 | 256.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 12.4 ± 0.0 | 0 |
| t556-calma-256-calm | 30 | 100 % ± 0 | 0 % ± 0 | 256.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 12.4 ± 0.0 | 0 |
| t556-pelea-128-a160 | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 60.2 ± 6.2 | 120 ± 0 | 18418 ± 289 | 3 ± 1 | 88 % ± 0 | 28.2 ± 0.2 | 10.0 ± 0.0 | 0 |
| t556-pelea-128-fit | 30 | 50 % ± 0 | 50 % ± 0 | 127.0 ± 0.2 | 47.1 ± 6.7 | 120 ± 0 | 32808 ± 320 | 682 ± 19 | 83 % ± 0 | 13.6 ± 0.3 | 11.2 ± 0.1 | 0 |
| t556-pelea-128-calm | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 65.2 ± 5.9 | 120 ± 0 | 20483 ± 236 | 5 ± 2 | 89 % ± 0 | 26.6 ± 0.3 | 10.2 ± 0.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t556-calma-256-a160 semilla 78100: sprint → blue (256/0 vivos), normal → blue (256/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t556-pelea-128-fit: enemy:mob=17

## Motivos de decisión (cambios registrados): ENGAGE 116114, FORMATION_HOLD 364850, INSTRUCTION 446124, LOW_HEALTH_RETREAT 266, OUT_OF_RANGE 1786, SEEK_ENEMY 54526, STUCK 11, TOO_CLOSE 2663

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t556-calma-256-a160: 30/30 corridas llegaron al tope de tiempo
- t556-calma-256-fit: 30/30 corridas llegaron al tope de tiempo
- t556-calma-256-calm: 30/30 corridas llegaron al tope de tiempo
- t556-pelea-128-a160: 30/30 corridas llegaron al tope de tiempo
- t556-pelea-128-fit: 30/30 corridas llegaron al tope de tiempo
- t556-pelea-128-calm: 30/30 corridas llegaron al tope de tiempo
