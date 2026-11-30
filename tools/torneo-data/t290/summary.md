# Simulación Rally - lote 20261130-043453-t290-arma-efecto

Preset `t290-arma-efecto` · velocidad `sprint` · 49 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t290-arma-hierro | 8 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 3.8 ± 0.2 | 13 ± 1 | 209 ± 10 | 177 ± 0 | 0 % ± 0 | 3.6 ± 0.1 | 5.7 ± 0.5 | 0 |
| t290-arma-hierro-fx | 8 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 3.8 ± 0.2 | 13 ± 1 | 204 ± 8 | 177 ± 0 | 0 % ± 0 | 3.6 ± 0.1 | 4.7 ± 0.5 | 0 |
| t290-arma-dragonfuego | 8 | 100 % ± 0 | 0 % ± 0 | 6.5 ± 0.2 | 0.0 ± 0.0 | 6 ± 0 | 448 ± 0 | 58 ± 3 | 0 % ± 0 | 3.9 ± 0.1 | 3.7 ± 0.2 | 0 |
| t290-arma-dragonfuego-fx | 8 | 100 % ± 0 | 0 % ± 0 | 7.3 ± 0.3 | 0.0 ± 0.0 | 5 ± 0 | 448 ± 0 | 48 ± 6 | 0 % ± 0 | 3.9 ± 0.1 | 3.9 ± 0.1 | 0 |
| t290-arma-dragonhielo | 8 | 100 % ± 0 | 0 % ± 0 | 6.5 ± 0.3 | 0.0 ± 0.0 | 6 ± 0 | 448 ± 0 | 61 ± 3 | 0 % ± 0 | 3.8 ± 0.1 | 3.5 ± 0.1 | 0 |
| t290-arma-dragonhielo-fx | 8 | 100 % ± 0 | 0 % ± 0 | 7.8 ± 0.2 | 0.0 ± 0.0 | 6 ± 0 | 448 ± 0 | 25 ± 3 | 0 % ± 0 | 3.6 ± 0.2 | 3.5 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t290-arma-hierro semilla 29000: sprint → red (0/4 vivos), normal → red (0/4 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 32 de 32 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t290-arma-hierro: enemy:mob=64
- t290-arma-hierro-fx: enemy:mob=64
- t290-arma-dragonfuego: enemy:mob=12
- t290-arma-dragonfuego-fx: enemy:mob=6
- t290-arma-dragonhielo: enemy:mob=12
- t290-arma-dragonhielo-fx: enemy:mob=2

## Motivos de decisión (cambios registrados): ENGAGE 392, SEEK_ENEMY 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
