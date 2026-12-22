# Simulación Rally - lote 20261222-043028-t627-escena1

Preset `t627-escena1` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t627-p24-pelear | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 32 ± 0 | 512 ± 4 | 45 ± 2 | 95 % ± 1 | 7.9 ± 0.2 | 8.3 ± 0.3 | 0 |
| t627-p24-huir | 30 | 50 % ± 0 | 50 % ± 0 | 3.8 ± 0.1 | 14.4 ± 1.4 | 120 ± 0 | 64 ± 12 | 38 ± 7 | 33 % ± 9 | 6.6 ± 0.2 | 3.2 ± 0.1 | 0 |
| t627-v8-pelear | 30 | 100 % ± 0 | 0 % ± 0 | 2.2 ± 0.1 | 0.0 ± 0.0 | 14 ± 0 | 218 ± 1 | 49 ± 2 | 91 % ± 1 | 8.7 ± 0.2 | 7.7 ± 0.6 | 0 |
| t627-v8-huir | 30 | 50 % ± 0 | 50 % ± 0 | 3.2 ± 0.2 | 8.0 ± 0.0 | 120 ± 0 | 7 ± 2 | 21 ± 5 | 7 % ± 5 | 8.4 ± 0.2 | 3.2 ± 0.4 | 0 |
| t627-p48-pelear | 30 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 42 ± 1 | 710 ± 6 | 75 ± 2 | 96 % ± 1 | 7.5 ± 0.2 | 10.0 ± 0.5 | 0 |
| t627-p48-huir | 30 | 53 % ± 2 | 47 % ± 2 | 3.9 ± 0.1 | 23.8 ± 3.2 | 118 ± 2 | 53 ± 11 | 33 ± 7 | 10 % ± 6 | 7.2 ± 0.4 | 3.8 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t627-p24-pelear semilla 87100: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t627-p24-huir: enemy:arrow=7
- t627-v8-pelear: enemy:mob=54
- t627-v8-huir: enemy:mob=23
- t627-p48-huir: enemy:arrow=4

## Motivos de decisión (cambios registrados): ENGAGE 476, INSTRUCTION 360, LOW_HEALTH_RETREAT 90, ORDER_OVERRIDE 373, OUT_OF_RANGE 5, SEEK_ENEMY 52, STUCK 13, TOO_CLOSE 33

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t627-p24-huir: 30/30 corridas llegaron al tope de tiempo
- t627-v8-huir: 30/30 corridas llegaron al tope de tiempo
- t627-p48-huir: 28/30 corridas llegaron al tope de tiempo
