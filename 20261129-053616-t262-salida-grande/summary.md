# Simulación Rally - lote 20261129-053616-t262-salida-grande

Preset `t262-salida-grande` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t262-p32-pelear | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 35 ± 0 | 602 ± 5 | 59 ± 2 | 96 % ± 0 | 6.7 ± 0.1 | 7.0 ± 0.3 | 0 |
| t262-p32-retirar | 30 | 55 % ± 3 | 45 % ± 3 | 4.0 ± 0.0 | 2.9 ± 0.4 | 118 ± 1 | 69 ± 11 | 30 ± 4 | 70 % ± 8 | 9.8 ± 0.7 | 13.9 ± 0.8 | 0 |
| t262-p48-pelear | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 42 ± 1 | 715 ± 6 | 80 ± 3 | 97 % ± 1 | 6.7 ± 0.2 | 8.2 ± 0.4 | 0 |
| t262-p48-retirar | 30 | 52 % ± 2 | 48 % ± 2 | 4.0 ± 0.0 | 2.7 ± 0.6 | 120 ± 0 | 78 ± 10 | 35 ± 4 | 80 % ± 7 | 11.0 ± 0.8 | 13.4 ± 0.8 | 0 |
| t262-r1-pelear | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 10 ± 0 | 103 ± 0 | 7 ± 1 | 92 % ± 1 | 8.6 ± 0.5 | 4.8 ± 0.1 | 0 |
| t262-r1-retirar | 30 | 50 % ± 0 | 50 % ± 0 | 3.2 ± 0.1 | 1.0 ± 0.0 | 120 ± 0 | 9 ± 2 | 26 ± 5 | 0 % ± 0 | 31.4 ± 4.4 | 13.6 ± 2.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t262-p32-pelear semilla 26200: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t262-r1-retirar: enemy:mob=25

## Motivos de decisión (cambios registrados): ENGAGE 477, INSTRUCTION 360, LOW_HEALTH_RETREAT 44, ORDER_OVERRIDE 424, OUT_OF_RANGE 3, SEEK_ENEMY 25, STUCK 65, TOO_CLOSE 74

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t262-p32-retirar: 27/30 corridas llegaron al tope de tiempo
- t262-p48-retirar: 29/30 corridas llegaron al tope de tiempo
- t262-r1-retirar: 30/30 corridas llegaron al tope de tiempo
