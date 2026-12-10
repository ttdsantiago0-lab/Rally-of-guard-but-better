# Simulación Rally - lote 20261210-035959-t480-monte-aj

Preset `t480-monte-aj` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t480-flat-c8-s8 | 30 | 90 % ± 6 | 10 % ± 6 | 2.5 ± 0.2 | 0.2 ± 0.1 | 12 ± 0 | 184 ± 2 | 151 ± 4 | 86 % ± 1 | 14.7 ± 0.3 | 5.9 ± 0.2 | 0 |
| t480-flat-s8-c8 | 30 | 8 % ± 5 | 92 % ± 5 | 0.1 ± 0.0 | 2.4 ± 0.2 | 12 ± 0 | 152 ± 4 | 188 ± 1 | 82 % ± 1 | 14.0 ± 0.4 | 5.4 ± 0.1 | 0 |
| t480-mountain-c8-s8 | 30 | 63 % ± 9 | 37 % ± 9 | 1.4 ± 0.2 | 0.9 ± 0.2 | 22 ± 1 | 178 ± 3 | 162 ± 4 | 62 % ± 2 | 11.9 ± 0.1 | 3.7 ± 0.2 | 0 |
| t480-mountain-s8-c8 | 30 | 30 % ± 9 | 70 % ± 9 | 0.7 ± 0.2 | 1.7 ± 0.2 | 19 ± 1 | 157 ± 5 | 177 ± 3 | 63 % ± 2 | 11.8 ± 0.1 | 3.9 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t480-flat-c8-s8 semilla 58000: sprint → blue (2/0 vivos), normal → blue (2/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 57 de 57 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t480-flat-c8-s8: enemy:arrow=164
- t480-flat-s8-c8: enemy:arrow=238
- t480-mountain-c8-s8: enemy:arrow=197
- t480-mountain-s8-c8: enemy:arrow=219

## Motivos de decisión (cambios registrados): ENGAGE 2145, SEEK_ENEMY 4, TOO_CLOSE 207

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
