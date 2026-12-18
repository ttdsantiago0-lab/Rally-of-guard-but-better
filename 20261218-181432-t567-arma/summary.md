# Simulación Rally - lote 20261218-181432-t567-arma

Preset `t567-arma` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t567-arma-rayo-juego | 30 | 100 % ± 0 | 0 % ± 0 | 6.5 ± 0.1 | 0.0 ± 0.0 | 6 ± 0 | 448 ± 0 | 58 ± 2 | 0 % ± 0 | 3.8 ± 0.0 | 3.7 ± 0.1 | 0 |
| t567-arma-rayo-off | 30 | 100 % ± 0 | 0 % ± 0 | 6.8 ± 0.1 | 0.0 ± 0.0 | 6 ± 0 | 448 ± 0 | 56 ± 2 | 0 % ± 0 | 3.8 ± 0.1 | 3.8 ± 0.1 | 0 |
| t567-arma-plata-juego | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 8 ± 0 | 85 ± 0 | 1 ± 0 | 0 % ± 0 | 4.2 ± 0.0 | 3.5 ± 0.0 | 0 |
| t567-arma-plata-off | 30 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 9 ± 0 | 86 ± 0 | 1 ± 0 | 0 % ± 0 | 4.0 ± 0.1 | 3.5 ± 0.0 | 0 |
| t567-arma-hielo-juego | 30 | 100 % ± 0 | 0 % ± 0 | 7.8 ± 0.1 | 0.0 ± 0.0 | 6 ± 0 | 448 ± 0 | 22 ± 2 | 0 % ± 0 | 3.4 ± 0.1 | 3.5 ± 0.1 | 0 |
| t567-arma-hielo-off | 30 | 100 % ± 0 | 0 % ± 0 | 6.6 ± 0.1 | 0.0 ± 0.0 | 6 ± 0 | 448 ± 0 | 57 ± 2 | 0 % ± 0 | 3.7 ± 0.0 | 3.7 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t567-arma-rayo-juego semilla 80700: sprint → blue (6/0 vivos), normal → blue (6/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t567-arma-rayo-juego: enemy:mob=44
- t567-arma-rayo-off: enemy:mob=37
- t567-arma-hielo-juego: enemy:mob=6
- t567-arma-hielo-off: enemy:mob=43

## Motivos de decisión (cambios registrados): ENGAGE 1448, NONE 1, SEEK_ENEMY 31

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
