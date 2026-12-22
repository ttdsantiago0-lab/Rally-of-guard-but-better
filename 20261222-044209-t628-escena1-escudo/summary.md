# Simulación Rally - lote 20261222-044209-t628-escena1-escudo

Preset `t628-escena1-escudo` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t628-p24-pelear | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 30 ± 0 | 517 ± 3 | 41 ± 2 | 96 % ± 1 | 7.3 ± 0.1 | 6.3 ± 0.3 | 0 |
| t628-p24-huir | 30 | 52 % ± 2 | 48 % ± 2 | 3.9 ± 0.1 | 13.2 ± 1.6 | 119 ± 1 | 53 ± 11 | 32 ± 7 | 20 % ± 7 | 6.9 ± 0.3 | 3.4 ± 0.2 | 0 |
| t628-v8-pelear | 30 | 100 % ± 0 | 0 % ± 0 | 2.4 ± 0.1 | 0.0 ± 0.0 | 13 ± 0 | 219 ± 1 | 39 ± 2 | 94 % ± 1 | 7.9 ± 0.2 | 6.0 ± 0.3 | 0 |
| t628-v8-huir | 30 | 50 % ± 0 | 50 % ± 0 | 3.4 ± 0.1 | 8.0 ± 0.0 | 120 ± 0 | 8 ± 3 | 19 ± 4 | 7 % ± 5 | 8.1 ± 0.1 | 3.1 ± 0.4 | 0 |
| t628-p48-pelear | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 42 ± 1 | 719 ± 6 | 77 ± 3 | 97 % ± 0 | 6.7 ± 0.2 | 8.0 ± 0.4 | 0 |
| t628-p48-huir | 30 | 52 % ± 2 | 48 % ± 2 | 3.7 ± 0.1 | 28.5 ± 2.9 | 120 ± 0 | 59 ± 12 | 41 ± 8 | 23 % ± 8 | 6.6 ± 0.3 | 3.4 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t628-p24-pelear semilla 87100: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t628-p24-huir: enemy:arrow=4
- t628-v8-pelear: enemy:mob=49
- t628-v8-huir: enemy:mob=19
- t628-p48-huir: enemy:arrow=8

## Motivos de decisión (cambios registrados): ENGAGE 478, INSTRUCTION 360, LOW_HEALTH_RETREAT 72, ORDER_OVERRIDE 380, OUT_OF_RANGE 3, SEEK_ENEMY 35, STUCK 21, TOO_CLOSE 73

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t628-p24-huir: 29/30 corridas llegaron al tope de tiempo
- t628-v8-huir: 30/30 corridas llegaron al tope de tiempo
- t628-p48-huir: 29/30 corridas llegaron al tope de tiempo
