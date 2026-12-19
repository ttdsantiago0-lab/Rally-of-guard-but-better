# Simulación Rally - lote 20261219-164532-t605-rem-ns

Preset `t605-rem-ns` · velocidad `sprint` · 61 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t605-b4-ns | 30 | 100 % ± 0 | 0 % ± 0 | 3.8 ± 0.1 | 0.0 ± 0.0 | 65 ± 1 | 483 ± 1 | 130 ± 5 | 0 % ± 0 | 6.1 ± 0.2 | 2.8 ± 0.1 | 0 |
| t605-b8-ns | 30 | 78 % ± 5 | 22 % ± 5 | 7.8 ± 0.1 | 0.4 ± 0.1 | 166 ± 22 | 456 ± 7 | 214 ± 8 | 0 % ± 0 | 5.4 ± 0.3 | 2.8 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t605-b4-ns semilla 74300: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 60 de 60 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t605-b4-ns: enemy:indirectMagic=2 enemy:mob=3
- t605-b8-ns: enemy:indirectMagic=1 enemy:mob=4

## Motivos de decisión (cambios registrados): ENGAGE 3539, LOW_HEALTH_RETREAT 303, SEEK_ENEMY 187, STUCK 3035

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
