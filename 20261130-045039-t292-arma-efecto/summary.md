# Simulación Rally - lote 20261130-045039-t292-arma-efecto

Preset `t292-arma-efecto` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t292-arma-dragonfuego | 30 | 100 % ± 0 | 0 % ± 0 | 6.5 ± 0.1 | 0.0 ± 0.0 | 6 ± 0 | 448 ± 0 | 59 ± 1 | 0 % ± 0 | 3.9 ± 0.1 | 3.8 ± 0.1 | 0 |
| t292-arma-dragonfuego-fx | 30 | 100 % ± 0 | 0 % ± 0 | 7.1 ± 0.1 | 0.0 ± 0.0 | 6 ± 0 | 448 ± 0 | 43 ± 3 | 0 % ± 0 | 3.6 ± 0.1 | 3.5 ± 0.1 | 0 |
| t292-arma-dragonhielo | 30 | 100 % ± 0 | 0 % ± 0 | 6.6 ± 0.1 | 0.0 ± 0.0 | 6 ± 0 | 448 ± 0 | 57 ± 2 | 0 % ± 0 | 3.7 ± 0.1 | 3.7 ± 0.1 | 0 |
| t292-arma-dragonhielo-fx | 30 | 100 % ± 0 | 0 % ± 0 | 7.8 ± 0.1 | 0.0 ± 0.0 | 6 ± 0 | 448 ± 0 | 25 ± 2 | 0 % ± 0 | 3.5 ± 0.1 | 3.3 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t292-arma-dragonfuego semilla 29400: sprint → blue (6/0 vivos), normal → blue (6/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 120 de 120 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t292-arma-dragonfuego: enemy:mob=46
- t292-arma-dragonfuego-fx: enemy:mob=26
- t292-arma-dragonhielo: enemy:mob=41
- t292-arma-dragonhielo-fx: enemy:mob=5

## Motivos de decisión (cambios registrados): ENGAGE 968, SEEK_ENEMY 6

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
