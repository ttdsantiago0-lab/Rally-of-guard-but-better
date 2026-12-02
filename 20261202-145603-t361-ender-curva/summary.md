# Simulación Rally - lote 20261202-145603-t361-ender-curva

Preset `t361-ender-curva` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t361-ender-b2 | 30 | 93 % ± 5 | 7 % ± 5 | 1.5 ± 0.1 | 0.1 ± 0.0 | 74 ± 2 | 332 ± 3 | 83 ± 4 | 0 % ± 0 | 5.6 ± 0.2 | 2.0 ± 0.2 | 0 |
| t361-ender-b3 | 30 | 97 % ± 3 | 3 % ± 3 | 2.6 ± 0.1 | 0.0 ± 0.0 | 70 ± 1 | 334 ± 2 | 110 ± 4 | 0 % ± 0 | 5.7 ± 0.1 | 2.7 ± 0.1 | 0 |
| t361-ender-b4 | 30 | 100 % ± 0 | 0 % ± 0 | 3.6 ± 0.1 | 0.0 ± 0.0 | 68 ± 1 | 336 ± 0 | 116 ± 6 | 0 % ± 0 | 5.4 ± 0.1 | 2.5 ± 0.1 | 0 |
| t361-ender-b6 | 30 | 100 % ± 0 | 0 % ± 0 | 5.5 ± 0.2 | 0.0 ± 0.0 | 67 ± 0 | 335 ± 0 | 148 ± 6 | 0 % ± 0 | 5.1 ± 0.1 | 2.5 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t361-ender-b2 semilla 36700: sprint → blue (1/0 vivos), normal → blue (2/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 117 de 117 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t361-ender-b2: enemy:indirectMagic=12 enemy:mob=3
- t361-ender-b3: enemy:explosion.player=1 enemy:indirectMagic=11 enemy:mob=1
- t361-ender-b4: enemy:indirectMagic=11 enemy:mob=1
- t361-ender-b6: enemy:indirectMagic=12 enemy:mob=2

## Motivos de decisión (cambios registrados): ENGAGE 698, LOW_HEALTH_RETREAT 337, NONE 1, SEEK_ENEMY 132, STUCK 46

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
