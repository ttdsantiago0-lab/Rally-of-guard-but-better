# Simulación Rally - lote 20261206-081850-t447-escalera16-aj

Preset `t447-escalera16-aj` · velocidad `sprint` · 241 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t447-c16-s16 | 30 | 93 % ± 5 | 7 % ± 5 | 4.9 ± 0.4 | 0.1 ± 0.0 | 13 ± 0 | 374 ± 2 | 296 ± 8 | 84 % ± 1 | 15.8 ± 0.2 | 10.3 ± 0.2 | 0 |
| t447-s16-c16 | 30 | 7 % ± 5 | 93 % ± 5 | 0.2 ± 0.1 | 4.9 ± 0.4 | 13 ± 0 | 300 ± 6 | 372 ± 2 | 82 % ± 1 | 14.3 ± 0.3 | 9.6 ± 0.2 | 0 |
| t447-c16-s18 | 30 | 27 % ± 8 | 73 % ± 8 | 0.8 ± 0.3 | 2.7 ± 0.4 | 15 ± 0 | 384 ± 6 | 362 ± 5 | 90 % ± 1 | 14.3 ± 0.4 | 9.3 ± 0.3 | 0 |
| t447-s18-c16 | 30 | 53 % ± 9 | 47 % ± 9 | 1.9 ± 0.4 | 1.3 ± 0.3 | 15 ± 0 | 355 ± 4 | 389 ± 7 | 79 % ± 1 | 16.5 ± 0.3 | 8.6 ± 0.2 | 0 |
| t447-c16-s20 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 7.5 ± 0.3 | 14 ± 0 | 337 ± 6 | 372 ± 2 | 89 % ± 1 | 11.8 ± 0.2 | 10.2 ± 0.3 | 0 |
| t447-s20-c16 | 30 | 100 % ± 0 | 0 % ± 0 | 7.1 ± 0.3 | 0.0 ± 0.0 | 14 ± 0 | 372 ± 1 | 346 ± 7 | 74 % ± 1 | 17.2 ± 0.2 | 9.2 ± 0.1 | 0 |
| t447-c16-s22 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 10.9 ± 0.3 | 13 ± 0 | 307 ± 5 | 371 ± 1 | 90 % ± 1 | 10.6 ± 0.2 | 10.4 ± 0.4 | 0 |
| t447-s22-c16 | 30 | 100 % ± 0 | 0 % ± 0 | 10.7 ± 0.3 | 0.0 ± 0.0 | 13 ± 0 | 370 ± 2 | 299 ± 6 | 74 % ± 1 | 16.8 ± 0.2 | 9.7 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t447-c16-s16 semilla 42900: sprint → blue (6/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 114 de 114 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t447-c16-s16: enemy:arrow=332
- t447-s16-c16: enemy:arrow=475
- t447-c16-s18: enemy:arrow=448 enemy:mob=7
- t447-s18-c16: enemy:arrow=483
- t447-c16-s20: enemy:arrow=453 enemy:mob=27
- t447-s20-c16: enemy:arrow=388
- t447-c16-s22: enemy:arrow=440 enemy:mob=40
- t447-s22-c16: enemy:arrow=339

## Motivos de decisión (cambios registrados): ENGAGE 9266, NONE 14, OUT_OF_RANGE 67, SEEK_ENEMY 18, TOO_CLOSE 818

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
