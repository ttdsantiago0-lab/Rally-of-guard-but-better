# Simulación Rally - lote 20261204-122844-t389-equivale8

Preset `t389-equivale8` · velocidad `sprint` · 241 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t389-c8-s7 | 30 | 100 % ± 0 | 0 % ± 0 | 6.1 ± 0.2 | 0.0 ± 0.0 | 11 ± 0 | 168 ± 0 | 94 ± 2 | 0 % ± 0 | 4.1 ± 0.1 | 4.8 ± 0.1 | 0 |
| t389-c8-s8 | 30 | 53 % ± 9 | 47 % ± 9 | 2.2 ± 0.4 | 1.9 ± 0.5 | 13 ± 0 | 182 ± 2 | 179 ± 2 | 0 % ± 0 | 4.2 ± 0.1 | 5.0 ± 0.1 | 0 |
| t389-s7-c8 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 5.9 ± 0.3 | 11 ± 0 | 133 ± 2 | 168 ± 0 | 0 % ± 0 | 3.8 ± 0.0 | 3.7 ± 0.1 | 0 |
| t389-s8-c8 | 30 | 53 % ± 9 | 47 % ± 9 | 2.2 ± 0.5 | 1.9 ± 0.4 | 13 ± 0 | 180 ± 3 | 180 ± 3 | 0 % ± 0 | 4.2 ± 0.1 | 4.9 ± 0.1 | 0 |
| t389-a-c8-s7 | 30 | 100 % ± 0 | 0 % ± 0 | 4.5 ± 0.1 | 0.0 ± 0.0 | 8 ± 0 | 163 ± 1 | 102 ± 2 | 92 % ± 1 | 23.6 ± 0.1 | 5.4 ± 0.0 | 0 |
| t389-a-c8-s8 | 30 | 55 % ± 9 | 45 % ± 9 | 1.0 ± 0.2 | 0.8 ± 0.2 | 8 ± 0 | 179 ± 2 | 179 ± 2 | 95 % ± 1 | 25.4 ± 0.1 | 4.3 ± 0.2 | 0 |
| t389-a-s7-c8 | 30 | 3 % ± 3 | 97 % ± 3 | 0.0 ± 0.0 | 3.2 ± 0.3 | 8 ± 0 | 153 ± 3 | 161 ± 1 | 97 % ± 1 | 24.0 ± 0.1 | 3.5 ± 0.1 | 0 |
| t389-a-s8-c8 | 30 | 52 % ± 9 | 48 % ± 9 | 1.4 ± 0.3 | 1.2 ± 0.3 | 8 ± 0 | 175 ± 2 | 177 ± 2 | 95 % ± 1 | 25.4 ± 0.2 | 4.1 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t389-c8-s7 semilla 39900: sprint → blue (7/0 vivos), normal → blue (6/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 124 de 124 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t389-c8-s7: enemy:mob=58
- t389-c8-s8: enemy:mob=173
- t389-s7-c8: enemy:mob=210
- t389-s8-c8: enemy:mob=175
- t389-a-c8-s7: enemy:arrow=105
- t389-a-c8-s8: enemy:arrow=209
- t389-a-s7-c8: enemy:arrow=209
- t389-a-s8-c8: enemy:arrow=197

## Motivos de decisión (cambios registrados): ENGAGE 3744, NONE 8, SEEK_ENEMY 33

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
