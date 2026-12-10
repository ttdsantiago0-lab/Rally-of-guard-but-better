# Simulación Rally - lote 20261210-042232-t481-monte-piezas

Preset `t481-monte-piezas` · velocidad `sprint` · 241 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t481-flat-full | 30 | 83 % ± 7 | 17 % ± 7 | 2.4 ± 0.2 | 0.4 ± 0.2 | 12 ± 0 | 183 ± 3 | 150 ± 4 | 85 % ± 1 | 14.8 ± 0.3 | 5.9 ± 0.2 | 0 |
| t481-flat-nofire | 30 | 55 % ± 9 | 45 % ± 9 | 1.1 ± 0.2 | 0.8 ± 0.2 | 15 ± 0 | 176 ± 3 | 175 ± 3 | 81 % ± 1 | 16.2 ± 0.3 | 5.4 ± 0.2 | 0 |
| t481-flat-notarget | 30 | 85 % ± 6 | 15 % ± 6 | 2.5 ± 0.3 | 0.3 ± 0.2 | 12 ± 0 | 183 ± 2 | 148 ± 4 | 88 % ± 1 | 15.1 ± 0.3 | 5.6 ± 0.2 | 0 |
| t481-flat-noform | 30 | 90 % ± 6 | 10 % ± 6 | 2.7 ± 0.2 | 0.1 ± 0.1 | 12 ± 0 | 188 ± 1 | 143 ± 4 | 87 % ± 1 | 15.0 ± 0.3 | 6.0 ± 0.1 | 0 |
| t481-mountain-full | 30 | 50 % ± 9 | 50 % ± 9 | 1.0 ± 0.2 | 1.1 ± 0.2 | 20 ± 1 | 171 ± 3 | 171 ± 4 | 62 % ± 2 | 11.9 ± 0.1 | 3.9 ± 0.2 | 0 |
| t481-mountain-nofire | 30 | 53 % ± 9 | 47 % ± 9 | 0.9 ± 0.2 | 1.0 ± 0.2 | 24 ± 2 | 173 ± 4 | 172 ± 4 | 59 % ± 2 | 11.9 ± 0.1 | 3.3 ± 0.2 | 0 |
| t481-mountain-notarget | 30 | 70 % ± 9 | 30 % ± 9 | 1.8 ± 0.2 | 0.6 ± 0.2 | 21 ± 1 | 181 ± 3 | 159 ± 4 | 62 % ± 2 | 12.0 ± 0.1 | 4.1 ± 0.2 | 0 |
| t481-mountain-noform | 30 | 57 % ± 9 | 43 % ± 9 | 1.3 ± 0.3 | 1.0 ± 0.2 | 23 ± 2 | 177 ± 4 | 164 ± 4 | 60 % ± 3 | 12.0 ± 0.1 | 3.9 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t481-flat-full semilla 58200: sprint → blue (3/0 vivos), normal → blue (2/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 162 de 162 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t481-flat-full: enemy:arrow=168
- t481-flat-nofire: enemy:arrow=207
- t481-flat-notarget: enemy:arrow=166
- t481-flat-noform: enemy:arrow=158
- t481-mountain-full: enemy:arrow=211
- t481-mountain-nofire: enemy:arrow=212
- t481-mountain-notarget: enemy:arrow=187
- t481-mountain-noform: enemy:arrow=201

## Motivos de decisión (cambios registrados): ENGAGE 4276, NONE 1, SEEK_ENEMY 11, TOO_CLOSE 408

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
