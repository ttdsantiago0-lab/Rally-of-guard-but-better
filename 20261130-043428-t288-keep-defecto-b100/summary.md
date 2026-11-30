# Simulación Rally - lote 20261130-043428-t288-keep-defecto-b100

Preset `t288-keep-defecto-b100` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t288-flanquear-b100-defecto | 30 | 97 % ± 2 | 3 % ± 2 | 28.3 ± 2.0 | 2.2 ± 1.7 | 86 ± 3 | 10829 ± 26 | 2067 ± 56 | 90 % ± 1 | 13.2 ± 0.9 | 17.1 ± 0.8 | 0 |
| t288-flanquear-b100-etiqueta | 30 | 97 % ± 2 | 3 % ± 2 | 28.3 ± 2.2 | 2.1 ± 1.5 | 88 ± 3 | 10834 ± 25 | 2053 ± 64 | 90 % ± 1 | 13.2 ± 1.2 | 19.3 ± 0.9 | 0 |
| t288-flanquear-b100-apagado | 30 | 77 % ± 5 | 23 % ± 5 | 22.3 ± 2.7 | 22.9 ± 8.8 | 104 ± 4 | 10466 ± 160 | 2199 ± 76 | 90 % ± 1 | 13.0 ± 1.2 | 20.6 ± 1.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t288-flanquear-b100-defecto semilla 28800: sprint → blue (27/0 vivos), normal → blue (11/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t288-flanquear-b100-defecto: enemy:mob=2151
- t288-flanquear-b100-etiqueta: enemy:mob=2152
- t288-flanquear-b100-apagado: enemy:mob=2332

## Motivos de decisión (cambios registrados): ENGAGE 138094, FORMATION_HOLD 4387, INSTRUCTION 165632, LOW_HEALTH_RETREAT 914, OUT_OF_RANGE 19753, SEEK_ENEMY 16230, TOO_CLOSE 1157

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
