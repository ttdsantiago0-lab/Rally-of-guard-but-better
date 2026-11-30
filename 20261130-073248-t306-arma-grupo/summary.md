# Simulación Rally - lote 20261130-073248-t306-arma-grupo

Preset `t306-arma-grupo` · velocidad `sprint` · 241 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t306-arma-forge | 30 | 97 % ± 3 | 3 % ± 3 | 3.1 ± 0.2 | 0.0 ± 0.0 | 11 ± 0 | 448 ± 0 | 120 ± 4 | 0 % ± 0 | 3.8 ± 0.1 | 4.6 ± 0.1 | 0 |
| t306-arma-forge-solo | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 2.9 ± 0.2 | 13 ± 0 | 306 ± 9 | 177 ± 0 | 0 % ± 0 | 3.7 ± 0.0 | 4.6 ± 0.2 | 0 |
| t306-arma-forge-fx | 30 | 100 % ± 0 | 0 % ± 0 | 4.9 ± 0.2 | 0.0 ± 0.0 | 9 ± 0 | 448 ± 0 | 86 ± 3 | 0 % ± 0 | 3.4 ± 0.0 | 3.7 ± 0.1 | 0 |
| t306-arma-forge-fx-solo | 30 | 27 % ± 8 | 73 % ± 8 | 0.7 ± 0.2 | 1.8 ± 0.2 | 14 ± 0 | 380 ± 10 | 166 ± 4 | 0 % ± 0 | 3.6 ± 0.0 | 4.0 ± 0.1 | 0 |
| t306-arma-club8 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 8.0 ± 0.0 | 6 ± 0 | 162 ± 3 | 177 ± 0 | 0 % ± 0 | 4.7 ± 0.1 | 3.6 ± 0.2 | 0 |
| t306-arma-club8-solo | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 8.0 ± 0.0 | 6 ± 0 | 129 ± 2 | 177 ± 0 | 0 % ± 0 | 4.7 ± 0.1 | 4.1 ± 0.2 | 0 |
| t306-arma-club8-fx | 30 | 93 % ± 5 | 7 % ± 5 | 6.5 ± 0.4 | 0.4 ± 0.3 | 19 ± 1 | 836 ± 20 | 68 ± 7 | 0 % ± 0 | 3.3 ± 0.0 | 4.5 ± 0.1 | 0 |
| t306-arma-club8-fx-solo | 30 | 83 % ± 7 | 17 % ± 7 | 5.7 ± 0.5 | 0.9 ± 0.4 | 23 ± 1 | 808 ± 24 | 80 ± 9 | 0 % ± 0 | 3.2 ± 0.0 | 4.4 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t306-arma-forge semilla 30600: sprint → red (0/1 vivos), normal → blue (5/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t306-arma-forge: enemy:mob=148
- t306-arma-forge-solo: enemy:mob=240
- t306-arma-forge-fx: enemy:mob=94
- t306-arma-forge-fx-solo: enemy:mob=220
- t306-arma-club8: enemy:mob=240
- t306-arma-club8-solo: enemy:mob=240
- t306-arma-club8-fx: enemy:mob=44
- t306-arma-club8-fx-solo: enemy:mob=68

## Motivos de decisión (cambios registrados): ENGAGE 1928, NONE 1, SEEK_ENEMY 2

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t306-arma-forge: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
