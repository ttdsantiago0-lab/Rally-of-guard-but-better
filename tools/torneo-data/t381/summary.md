# Simulación Rally - lote 20261203-170916-t381-equivale-c16

Preset `t381-equivale-c16` · velocidad `sprint` · 241 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t381-c16-s17 | 30 | 10 % ± 6 | 90 % ± 6 | 0.4 ± 0.3 | 6.7 ± 0.8 | 14 ± 0 | 359 ± 5 | 382 ± 1 | 0 % ± 0 | 4.1 ± 0.1 | 8.9 ± 0.2 | 0 |
| t381-c16-s18 | 30 | 7 % ± 5 | 93 % ± 5 | 0.2 ± 0.2 | 8.7 ± 0.8 | 14 ± 0 | 348 ± 7 | 383 ± 1 | 0 % ± 0 | 4.0 ± 0.0 | 9.7 ± 0.2 | 0 |
| t381-c16-s19 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 11.3 ± 0.4 | 13 ± 0 | 339 ± 3 | 384 ± 0 | 0 % ± 0 | 3.8 ± 0.0 | 9.8 ± 0.2 | 0 |
| t381-c16-s20 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 14.6 ± 0.5 | 12 ± 0 | 315 ± 4 | 384 ± 0 | 0 % ± 0 | 3.8 ± 0.0 | 9.8 ± 0.2 | 0 |
| t381-s17-c16 | 30 | 80 % ± 7 | 20 % ± 7 | 5.9 ± 0.8 | 0.8 ± 0.4 | 14 ± 0 | 380 ± 2 | 364 ± 6 | 0 % ± 0 | 4.7 ± 0.1 | 8.7 ± 0.2 | 0 |
| t381-s18-c16 | 30 | 100 % ± 0 | 0 % ± 0 | 9.0 ± 0.5 | 0.0 ± 0.0 | 13 ± 0 | 384 ± 0 | 343 ± 4 | 0 % ± 0 | 5.0 ± 0.1 | 9.2 ± 0.2 | 0 |
| t381-s19-c16 | 30 | 100 % ± 0 | 0 % ± 0 | 12.1 ± 0.5 | 0.0 ± 0.0 | 13 ± 0 | 384 ± 0 | 324 ± 5 | 0 % ± 0 | 5.0 ± 0.1 | 9.3 ± 0.1 | 0 |
| t381-s20-c16 | 30 | 100 % ± 0 | 0 % ± 0 | 14.6 ± 0.3 | 0.0 ± 0.0 | 12 ± 0 | 384 ± 0 | 312 ± 2 | 0 % ± 0 | 5.4 ± 0.2 | 9.4 ± 0.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t381-c16-s17 semilla 39100: sprint → red (0/5 vivos), normal → red (0/9 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 119 de 119 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t381-c16-s17: enemy:mob=468
- t381-c16-s18: enemy:mob=474
- t381-c16-s19: enemy:mob=480
- t381-c16-s20: enemy:mob=480
- t381-s17-c16: enemy:mob=333
- t381-s18-c16: enemy:mob=271
- t381-s19-c16: enemy:mob=206
- t381-s20-c16: enemy:mob=163

## Motivos de decisión (cambios registrados): ENGAGE 8363, NONE 71, SEEK_ENEMY 279

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
