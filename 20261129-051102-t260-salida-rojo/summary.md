# Simulación Rally - lote 20261129-051102-t260-salida-rojo

Preset `t260-salida-rojo` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t260-p16-pelear | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 23 ± 0 | 387 ± 2 | 24 ± 1 | 95 % ± 1 | 7.5 ± 0.1 | 5.8 ± 0.2 | 0 |
| t260-p16-retirar | 30 | 57 % ± 3 | 43 % ± 3 | 4.0 ± 0.0 | 2.6 ± 0.3 | 119 ± 1 | 64 ± 8 | 24 ± 3 | 75 % ± 8 | 10.9 ± 0.9 | 15.2 ± 0.9 | 0 |
| t260-p24-pelear | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 30 ± 0 | 512 ± 4 | 42 ± 2 | 95 % ± 1 | 7.0 ± 0.1 | 6.1 ± 0.2 | 0 |
| t260-p24-retirar | 30 | 50 % ± 0 | 50 % ± 0 | 4.0 ± 0.0 | 2.9 ± 0.3 | 120 ± 0 | 58 ± 9 | 26 ± 4 | 73 % ± 8 | 11.9 ± 0.7 | 15.5 ± 0.8 | 0 |
| t260-v8-pelear | 30 | 100 % ± 0 | 0 % ± 0 | 2.8 ± 0.2 | 0.0 ± 0.0 | 13 ± 0 | 218 ± 1 | 39 ± 3 | 95 % ± 1 | 7.5 ± 0.2 | 5.5 ± 0.2 | 0 |
| t260-v8-retirar | 30 | 43 % ± 3 | 57 % ± 3 | 2.0 ± 0.2 | 7.7 ± 0.1 | 111 ± 5 | 16 ± 3 | 58 ± 6 | 12 % ± 6 | 11.3 ± 1.4 | 12.5 ± 2.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t260-p16-pelear semilla 26000: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 176 de 176 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t260-v8-pelear: enemy:mob=35
- t260-v8-retirar: enemy:mob=60

## Motivos de decisión (cambios registrados): ENGAGE 393, INSTRUCTION 360, LOW_HEALTH_RETREAT 12, ORDER_OVERRIDE 420, SEEK_ENEMY 1, STUCK 60, TOO_CLOSE 22

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t260-p16-retirar: 26/30 corridas llegaron al tope de tiempo
- t260-p24-retirar: 30/30 corridas llegaron al tope de tiempo
- t260-v8-retirar: 26/30 corridas llegaron al tope de tiempo
