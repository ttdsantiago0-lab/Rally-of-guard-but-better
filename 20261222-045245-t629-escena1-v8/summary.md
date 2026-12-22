# Simulación Rally - lote 20261222-045245-t629-escena1-v8

Preset `t629-escena1-v8` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t629-v8-pelear | 30 | 100 % ± 0 | 0 % ± 0 | 2.4 ± 0.1 | 0.0 ± 0.0 | 13 ± 0 | 216 ± 1 | 38 ± 2 | 93 % ± 1 | 7.9 ± 0.2 | 6.1 ± 0.3 | 0 |
| t629-v8-huir | 30 | 50 % ± 0 | 50 % ± 0 | 3.3 ± 0.1 | 8.0 ± 0.0 | 120 ± 0 | 8 ± 2 | 20 ± 3 | 10 % ± 6 | 8.8 ± 0.5 | 3.6 ± 0.5 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t629-v8-pelear semilla 88100: sprint → blue (2/0 vivos), normal → blue (3/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 60 de 60 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t629-v8-pelear: enemy:mob=48
- t629-v8-huir: enemy:mob=22

## Motivos de decisión (cambios registrados): ENGAGE 126, INSTRUCTION 120, LOW_HEALTH_RETREAT 24, ORDER_OVERRIDE 120, SEEK_ENEMY 6, TOO_CLOSE 3

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t629-v8-huir: 30/30 corridas llegaron al tope de tiempo
