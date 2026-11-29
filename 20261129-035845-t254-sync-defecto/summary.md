# Simulación Rally - lote 20261129-035845-t254-sync-defecto

Preset `t254-sync-defecto` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t254-defecto | 30 | 83 % ± 7 | 17 % ± 7 | 3.1 ± 0.4 | 0.4 ± 0.2 | 15 ± 0 | 187 ± 2 | 159 ± 5 | 0 % ± 0 | 3.5 ± 0.1 | 4.0 ± 0.2 | 0 |
| t254-etiqueta | 30 | 80 % ± 7 | 20 % ± 7 | 3.1 ± 0.4 | 0.6 ± 0.2 | 14 ± 0 | 188 ± 2 | 158 ± 4 | 0 % ± 0 | 3.8 ± 0.1 | 4.8 ± 0.3 | 0 |
| t254-apagado | 30 | 30 % ± 9 | 70 % ± 9 | 0.8 ± 0.3 | 2.6 ± 0.4 | 15 ± 0 | 163 ± 5 | 184 ± 2 | 0 % ± 0 | 3.2 ± 0.1 | 3.7 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t254-defecto semilla 25400: sprint → blue (8/0 vivos), normal → blue (6/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 58 de 58 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t254-defecto: enemy:mob=148
- t254-etiqueta: enemy:mob=146
- t254-apagado: enemy:mob=216

## Motivos de decisión (cambios registrados): ENGAGE 772, NONE 62

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
