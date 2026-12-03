# Simulación Rally - lote 20261203-173207-t384-equivale-arcos16

Preset `t384-equivale-arcos16` · velocidad `sprint` · 241 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t384-c16-s17 | 30 | 33 % ± 9 | 67 % ± 9 | 0.9 ± 0.3 | 3.2 ± 0.5 | 9 ± 0 | 366 ± 3 | 367 ± 2 | 94 % ± 1 | 25.6 ± 0.2 | 9.0 ± 0.3 | 0 |
| t384-c16-s18 | 30 | 3 % ± 3 | 97 % ± 3 | 0.1 ± 0.1 | 4.9 ± 0.4 | 9 ± 0 | 366 ± 4 | 369 ± 1 | 97 % ± 0 | 25.1 ± 0.2 | 8.5 ± 0.3 | 0 |
| t384-c16-s19 | 30 | 3 % ± 3 | 97 % ± 3 | 0.2 ± 0.2 | 6.2 ± 0.4 | 9 ± 0 | 372 ± 5 | 371 ± 2 | 96 % ± 1 | 25.2 ± 0.2 | 9.3 ± 0.3 | 0 |
| t384-c16-s20 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 8.2 ± 0.4 | 8 ± 0 | 354 ± 3 | 368 ± 1 | 97 % ± 0 | 24.6 ± 0.1 | 9.4 ± 0.3 | 0 |
| t384-s17-c16 | 30 | 63 % ± 9 | 37 % ± 9 | 2.3 ± 0.4 | 1.0 ± 0.3 | 10 ± 0 | 364 ± 2 | 375 ± 4 | 89 % ± 1 | 26.5 ± 0.2 | 7.3 ± 0.2 | 0 |
| t384-s18-c16 | 30 | 87 % ± 6 | 13 % ± 6 | 4.1 ± 0.5 | 0.2 ± 0.1 | 10 ± 0 | 368 ± 1 | 376 ± 4 | 87 % ± 1 | 26.6 ± 0.1 | 7.6 ± 0.3 | 0 |
| t384-s19-c16 | 30 | 100 % ± 0 | 0 % ± 0 | 6.0 ± 0.4 | 0.0 ± 0.0 | 9 ± 0 | 370 ± 2 | 370 ± 4 | 82 % ± 1 | 26.8 ± 0.2 | 7.0 ± 0.2 | 0 |
| t384-s20-c16 | 30 | 100 % ± 0 | 0 % ± 0 | 6.9 ± 0.3 | 0.0 ± 0.0 | 9 ± 0 | 366 ± 1 | 366 ± 4 | 82 % ± 1 | 26.6 ± 0.2 | 7.4 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t384-c16-s17 semilla 39400: sprint → red (0/5 vivos), normal → red (0/7 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 117 de 117 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t384-c16-s17: enemy:arrow=452
- t384-c16-s18: enemy:arrow=478
- t384-c16-s19: enemy:arrow=475
- t384-c16-s20: enemy:arrow=480
- t384-s17-c16: enemy:arrow=441
- t384-s18-c16: enemy:arrow=417
- t384-s19-c16: enemy:arrow=391
- t384-s20-c16: enemy:arrow=392

## Motivos de decisión (cambios registrados): ENGAGE 8338, NONE 30, OUT_OF_RANGE 26

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
