# Simulación Rally - lote 20261201-041000-t333-equivale-gv

Preset `t333-equivale-gv` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t333-r32-gv40 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 15.6 ± 1.1 | 19 ± 0 | 767 ± 14 | 768 ± 0 | 0 % ± 0 | 3.2 ± 0.0 | 9.1 ± 0.3 | 0 |
| t333-gv40-r32 | 30 | 90 % ± 6 | 10 % ± 6 | 13.5 ± 1.3 | 0.5 ± 0.3 | 19 ± 0 | 763 ± 3 | 787 ± 17 | 0 % ± 0 | 4.1 ± 0.1 | 7.9 ± 0.3 | 0 |
| t333-r32-gv48 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 34.8 ± 0.7 | 15 ± 0 | 623 ± 9 | 768 ± 0 | 0 % ± 0 | 3.0 ± 0.0 | 9.4 ± 0.4 | 0 |
| t333-gv48-r32 | 30 | 100 % ± 0 | 0 % ± 0 | 35.1 ± 0.7 | 0.0 ± 0.0 | 14 ± 0 | 768 ± 0 | 625 ± 11 | 0 % ± 0 | 4.8 ± 0.1 | 10.7 ± 0.2 | 0 |
| t333-r32-gv64 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 57.6 ± 0.4 | 13 ± 0 | 529 ± 6 | 768 ± 0 | 0 % ± 0 | 3.1 ± 0.0 | 9.6 ± 0.3 | 0 |
| t333-gv64-r32 | 30 | 100 % ± 0 | 0 % ± 0 | 58.0 ± 0.4 | 0.0 ± 0.0 | 13 ± 0 | 768 ± 0 | 525 ± 7 | 0 % ± 0 | 5.3 ± 0.2 | 10.3 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t333-r32-gv40 semilla 33500: sprint → red (0/13 vivos), normal → red (0/9 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Causas de muerte del bando azul (causa:tipo=bajas)
- t333-r32-gv40: enemy:mob=960
- t333-gv40-r32: enemy:mob=794
- t333-r32-gv48: enemy:mob=960
- t333-gv48-r32: enemy:mob=387
- t333-r32-gv64: enemy:mob=960
- t333-gv64-r32: enemy:mob=181

## Motivos de decisión (cambios registrados): ENGAGE 5981, NONE 297

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
