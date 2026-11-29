# Simulación Rally - lote 20261129-062939-t267-arma

Preset `t267-arma` · velocidad `sprint` · 25 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t267-arma-hierro | 8 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 3.9 ± 0.1 | 13 ± 1 | 200 ± 9 | 177 ± 0 | 0 % ± 0 | 3.5 ± 0.1 | 5.0 ± 0.4 | 0 |
| t267-arma-dragonfuego | 8 | 100 % ± 0 | 0 % ± 0 | 6.5 ± 0.2 | 0.0 ± 0.0 | 6 ± 0 | 448 ± 0 | 58 ± 3 | 0 % ± 0 | 3.6 ± 0.1 | 3.7 ± 0.1 | 0 |
| t267-arma-dragonhielo | 8 | 100 % ± 0 | 0 % ± 0 | 6.6 ± 0.3 | 0.0 ± 0.0 | 6 ± 0 | 448 ± 0 | 57 ± 3 | 0 % ± 0 | 3.8 ± 0.1 | 3.7 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t267-arma-hierro semilla 26700: sprint → red (0/4 vivos), normal → red (0/4 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 16 de 16 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t267-arma-hierro: enemy:mob=64
- t267-arma-dragonfuego: enemy:mob=12
- t267-arma-dragonhielo: enemy:mob=11

## Motivos de decisión (cambios registrados): ENGAGE 200

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
