# Simulación Rally - lote 20261130-043440-t288-keep-defecto-b64

Preset `t288-keep-defecto-b64` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t288-flanquear-b64-defecto | 30 | 100 % ± 0 | 0 % ± 0 | 23.6 ± 1.1 | 0.0 ± 0.0 | 65 ± 2 | 6971 ± 6 | 1175 ± 31 | 88 % ± 1 | 13.7 ± 0.7 | 17.6 ± 0.8 | 0 |
| t288-flanquear-b64-etiqueta | 30 | 97 % ± 2 | 3 % ± 2 | 22.8 ± 1.2 | 2.5 ± 2.3 | 73 ± 3 | 6931 ± 34 | 1206 ± 36 | 87 % ± 1 | 15.5 ± 1.1 | 18.0 ± 0.8 | 0 |
| t288-flanquear-b64-apagado | 30 | 88 % ± 4 | 12 % ± 4 | 19.8 ± 1.6 | 4.0 ± 2.3 | 87 ± 5 | 6913 ± 36 | 1312 ± 49 | 89 % ± 1 | 16.1 ± 1.6 | 19.8 ± 1.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t288-flanquear-b64-defecto semilla 28800: sprint → blue (27/0 vivos), normal → blue (24/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t288-flanquear-b64-defecto: enemy:mob=1211
- t288-flanquear-b64-etiqueta: enemy:mob=1236
- t288-flanquear-b64-apagado: enemy:mob=1327

## Motivos de decisión (cambios registrados): ENGAGE 77779, FORMATION_HOLD 4019, INSTRUCTION 92816, LOW_HEALTH_RETREAT 696, OUT_OF_RANGE 12384, SEEK_ENEMY 7371, TOO_CLOSE 689

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
