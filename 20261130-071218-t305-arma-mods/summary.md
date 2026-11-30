# Simulación Rally - lote 20261130-071218-t305-arma-mods

Preset `t305-arma-mods` · velocidad `sprint` · 241 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t305-arma-infernalforge | 30 | 97 % ± 3 | 3 % ± 3 | 3.3 ± 0.2 | 0.1 ± 0.1 | 10 ± 0 | 447 ± 1 | 113 ± 5 | 0 % ± 0 | 3.5 ± 0.0 | 4.3 ± 0.2 | 0 |
| t305-arma-infernalforge-fx | 30 | 100 % ± 0 | 0 % ± 0 | 4.5 ± 0.2 | 0.0 ± 0.0 | 10 ± 0 | 448 ± 0 | 90 ± 3 | 0 % ± 0 | 3.5 ± 0.1 | 3.6 ± 0.1 | 0 |
| t305-arma-voidforge | 30 | 93 % ± 5 | 7 % ± 5 | 3.3 ± 0.3 | 0.1 ± 0.1 | 10 ± 0 | 446 ± 2 | 115 ± 4 | 0 % ± 0 | 3.7 ± 0.1 | 4.4 ± 0.2 | 0 |
| t305-arma-voidforge-fx | 30 | 100 % ± 0 | 0 % ± 0 | 4.7 ± 0.1 | 0.0 ± 0.0 | 10 ± 0 | 448 ± 0 | 88 ± 3 | 0 % ± 0 | 3.5 ± 0.0 | 3.7 ± 0.1 | 0 |
| t305-arma-club | 30 | 20 % ± 7 | 80 % ± 7 | 0.4 ± 0.2 | 2.0 ± 0.2 | 14 ± 0 | 334 ± 11 | 169 ± 3 | 0 % ± 0 | 3.7 ± 0.0 | 4.5 ± 0.2 | 0 |
| t305-arma-club-fx | 30 | 100 % ± 0 | 0 % ± 0 | 7.7 ± 0.1 | 0.0 ± 0.0 | 12 ± 0 | 432 ± 0 | 22 ± 3 | 0 % ± 0 | 3.3 ± 0.0 | 3.3 ± 0.1 | 0 |
| t305-arma-daga | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 4.0 ± 0.0 | 13 ± 0 | 132 ± 4 | 177 ± 0 | 0 % ± 0 | 3.6 ± 0.0 | 4.9 ± 0.2 | 0 |
| t305-arma-daga-fx | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 4.0 ± 0.0 | 13 ± 0 | 116 ± 4 | 177 ± 0 | 0 % ± 0 | 3.5 ± 0.0 | 4.8 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t305-arma-infernalforge semilla 30500: sprint → blue (3/0 vivos), normal → blue (3/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 153 de 153 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t305-arma-infernalforge: enemy:mob=140
- t305-arma-infernalforge-fx: enemy:mob=104
- t305-arma-voidforge: enemy:mob=140
- t305-arma-voidforge-fx: enemy:mob=100
- t305-arma-club: enemy:mob=228
- t305-arma-club-fx: enemy:mob=8
- t305-arma-daga: enemy:mob=240
- t305-arma-daga-fx: enemy:mob=240

## Motivos de decisión (cambios registrados): ENGAGE 1928, SEEK_ENEMY 2

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
