# Simulación Rally - lote 20261207-043003-t456-ret-plantarse

Preset `t456-ret-plantarse` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t456-b8-huye | 30 | 8 % ± 3 | 92 % ± 3 | 0.3 ± 0.2 | 6.3 ± 0.3 | 79 ± 5 | 91 ± 7 | 250 ± 5 | 71 % ± 8 | 19.9 ± 0.5 | 9.9 ± 1.2 | 0 |
| t456-b8-planta | 30 | 100 % ± 0 | 0 % ± 0 | 7.2 ± 0.1 | 0.0 ± 0.0 | 21 ± 0 | 214 ± 1 | 51 ± 3 | 88 % ± 1 | 28.2 ± 0.3 | 3.8 ± 0.1 | 0 |
| t456-b8-pelea | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 8 ± 0 | 214 ± 1 | 7 ± 1 | 91 % ± 1 | 9.3 ± 0.1 | 5.5 ± 0.1 | 0 |
| t456-b100-huye | 30 | 43 % ± 3 | 57 % ± 3 | 3.1 ± 0.5 | 83.2 ± 1.1 | 119 ± 1 | 999 ± 29 | 2917 ± 20 | 97 % ± 0 | 15.8 ± 0.2 | 29.8 ± 0.6 | 0 |
| t456-b100-planta | 30 | 100 % ± 0 | 0 % ± 0 | 89.6 ± 0.3 | 0.0 ± 0.0 | 25 ± 0 | 2638 ± 5 | 629 ± 11 | 84 % ± 1 | 23.6 ± 0.1 | 6.0 ± 0.0 | 0 |
| t456-b100-pelea | 30 | 100 % ± 0 | 0 % ± 0 | 93.4 ± 0.4 | 0.0 ± 0.0 | 12 ± 0 | 2667 ± 4 | 439 ± 12 | 85 % ± 1 | 10.3 ± 0.1 | 10.5 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t456-b8-huye semilla 52700: sprint → red (0/6 vivos), normal → red (0/4 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 151 de 151 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t456-b8-huye: enemy:mob=231
- t456-b8-planta: enemy:mob=25
- t456-b100-huye: enemy:mob=2908
- t456-b100-planta: enemy:mob=312
- t456-b100-pelea: enemy:mob=198

## Motivos de decisión (cambios registrados): ENGAGE 6487, FORMATION_HOLD 34, INSTRUCTION 9728, LOW_HEALTH_RETREAT 177, NONE 20, ORDER_OVERRIDE 6488, SEEK_ENEMY 1207, TOO_CLOSE 21, UNIT_BROKEN 9

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t456-b100-huye: 26/30 corridas llegaron al tope de tiempo
