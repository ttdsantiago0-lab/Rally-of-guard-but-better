# Simulación Rally - lote 20261206-084121-t448-escalera16-aj2

Preset `t448-escalera16-aj2` · velocidad `sprint` · 241 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t448-c16-s16 | 30 | 97 % ± 3 | 3 % ± 3 | 4.7 ± 0.4 | 0.1 ± 0.1 | 13 ± 0 | 374 ± 2 | 297 ± 7 | 84 % ± 1 | 16.1 ± 0.3 | 10.1 ± 0.2 | 0 |
| t448-s16-c16 | 30 | 3 % ± 3 | 97 % ± 3 | 0.1 ± 0.1 | 4.7 ± 0.3 | 13 ± 0 | 300 ± 6 | 375 ± 2 | 81 % ± 1 | 14.4 ± 0.3 | 9.6 ± 0.2 | 0 |
| t448-c16-s18 | 30 | 63 % ± 9 | 37 % ± 9 | 1.8 ± 0.3 | 1.1 ± 0.3 | 16 ± 1 | 406 ± 5 | 346 ± 5 | 90 % ± 1 | 15.3 ± 0.4 | 10.0 ± 0.3 | 0 |
| t448-s18-c16 | 30 | 58 % ± 9 | 42 % ± 9 | 2.4 ± 0.5 | 1.2 ± 0.3 | 16 ± 0 | 361 ± 4 | 388 ± 7 | 80 % ± 1 | 16.6 ± 0.4 | 8.3 ± 0.3 | 0 |
| t448-c16-s20 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 7.1 ± 0.4 | 14 ± 0 | 349 ± 7 | 371 ± 2 | 89 % ± 1 | 12.2 ± 0.3 | 10.6 ± 0.3 | 0 |
| t448-s20-c16 | 30 | 100 % ± 0 | 0 % ± 0 | 6.9 ± 0.3 | 0.0 ± 0.0 | 14 ± 0 | 373 ± 2 | 344 ± 6 | 75 % ± 1 | 17.3 ± 0.2 | 9.3 ± 0.1 | 0 |
| t448-c16-s22 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 10.9 ± 0.3 | 13 ± 0 | 300 ± 6 | 369 ± 2 | 89 % ± 1 | 10.7 ± 0.2 | 10.7 ± 0.4 | 0 |
| t448-s22-c16 | 30 | 100 % ± 0 | 0 % ± 0 | 10.9 ± 0.3 | 0.0 ± 0.0 | 13 ± 0 | 367 ± 1 | 308 ± 6 | 74 % ± 1 | 16.9 ± 0.2 | 9.7 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t448-c16-s16 semilla 51100: sprint → red (0/2 vivos), normal → blue (1/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 126 de 126 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t448-c16-s16: enemy:arrow=339
- t448-s16-c16: enemy:arrow=478
- t448-c16-s18: enemy:arrow=413 enemy:mob=12
- t448-s18-c16: enemy:arrow=468
- t448-c16-s20: enemy:arrow=448 enemy:mob=32
- t448-s20-c16: enemy:arrow=393
- t448-c16-s22: enemy:arrow=438 enemy:mob=42
- t448-s22-c16: enemy:arrow=333

## Motivos de decisión (cambios registrados): ENGAGE 9297, NONE 16, OUT_OF_RANGE 73, SEEK_ENEMY 14, TOO_CLOSE 841

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t448-c16-s16: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
