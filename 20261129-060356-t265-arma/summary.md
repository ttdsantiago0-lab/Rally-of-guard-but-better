# Simulación Rally - lote 20261129-060356-t265-arma

Preset `t265-arma` · velocidad `sprint` · 25 corridas · 3 escenarios.
> Mobs ajenos retirados del campo entre corridas (tercer bando oculto): {minecraft:zombie_villager=7}

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t265-arma-hierro | 8 | 25 % ± 16 | 75 % ± 16 | 1.0 ± 0.7 | 6.9 ± 1.7 | 24 ± 2 | 407 ± 22 | 174 ± 10 | 0 % ± 0 | 2.7 ± 0.2 | 4.2 ± 0.4 | 0 |
| t265-arma-dragonfuego | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 7 ± 0 | 419 ± 0 | 7 ± 2 | 0 % ± 0 | 5.6 ± 0.3 | 5.3 ± 0.2 | 0 |
| t265-arma-dragonhielo | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 7 ± 0 | 419 ± 0 | 4 ± 1 | 0 % ± 0 | 5.6 ± 0.3 | 4.5 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t265-arma-hierro semilla 26500: sprint → red (0/10 vivos), normal → red (0/12 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 18 de 18 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t265-arma-hierro: enemy:mob=27

## Motivos de decisión (cambios registrados): ENGAGE 200, LOW_HEALTH_RETREAT 68, SEEK_ENEMY 12

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
