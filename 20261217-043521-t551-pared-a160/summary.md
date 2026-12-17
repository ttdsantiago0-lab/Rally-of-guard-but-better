# Simulación Rally - lote 20261217-043521-t551-pared-a160

Preset `t551-pared-a160` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t551-calma-256-a160 | 30 | 100 % ± 0 | 0 % ± 0 | 256.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 12.4 ± 0.0 | 0 |
| t551-calma-256-fit | 30 | 100 % ± 0 | 0 % ± 0 | 256.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 12.4 ± 0.0 | 0 |
| t551-pelea-128-a160 | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 69.7 ± 5.3 | 120 ± 0 | 18541 ± 254 | 4 ± 1 | 89 % ± 0 | 27.9 ± 0.3 | 10.0 ± 0.0 | 0 |
| t551-pelea-128-fit | 30 | 52 % ± 2 | 48 % ± 2 | 127.2 ± 0.1 | 48.8 ± 6.1 | 120 ± 0 | 32124 ± 559 | 622 ± 29 | 83 % ± 0 | 14.3 ± 0.5 | 11.2 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t551-calma-256-a160 semilla 76900: sprint → blue (256/0 vivos), normal → blue (256/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t551-pelea-128-fit: enemy:mob=6

## Motivos de decisión (cambios registrados): ENGAGE 86499, FORMATION_HOLD 238854, INSTRUCTION 300016, LOW_HEALTH_RETREAT 243, OUT_OF_RANGE 866, SEEK_ENEMY 39670, STUCK 5, TOO_CLOSE 2146

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t551-calma-256-a160: 30/30 corridas llegaron al tope de tiempo
- t551-calma-256-fit: 30/30 corridas llegaron al tope de tiempo
- t551-pelea-128-a160: 30/30 corridas llegaron al tope de tiempo
- t551-pelea-128-fit: 30/30 corridas llegaron al tope de tiempo
