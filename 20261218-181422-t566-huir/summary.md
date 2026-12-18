# Simulación Rally - lote 20261218-181422-t566-huir

Preset `t566-huir` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t566-pelea-128-rf | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 65.9 ± 6.5 | 120 ± 0 | 17011 ± 143 | 0 ± 0 | 83 % ± 0 | 32.5 ± 0.2 | 8.8 ± 0.0 | 0 |
| t566-pelea-128-flee | 30 | 50 % ± 0 | 50 % ± 0 | 127.9 ± 0.0 | 64.3 ± 4.2 | 120 ± 0 | 15336 ± 119 | 15 ± 1 | 84 % ± 0 | 32.0 ± 0.1 | 9.5 ± 0.1 | 0 |
| t566-pelea-128-huir | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 55.8 ± 4.7 | 120 ± 0 | 15663 ± 125 | 17 ± 1 | 84 % ± 0 | 31.7 ± 0.1 | 9.4 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t566-pelea-128-rf semilla 80600: sprint → draw (128/87 vivos), normal → draw (128/96 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t566-pelea-128-huir: enemy:mob=1

## Motivos de decisión (cambios registrados): ENGAGE 53794, FORMATION_HOLD 63042, INSTRUCTION 106595, LOW_HEALTH_RETREAT 4, ORDER_OVERRIDE 7679, OUT_OF_RANGE 1201, SEEK_ENEMY 26935, STUCK 2, TOO_CLOSE 61

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t566-pelea-128-rf: 30/30 corridas llegaron al tope de tiempo
- t566-pelea-128-flee: 30/30 corridas llegaron al tope de tiempo
- t566-pelea-128-huir: 30/30 corridas llegaron al tope de tiempo
