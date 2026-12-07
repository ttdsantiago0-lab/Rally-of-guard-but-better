# Simulación Rally - lote 20261207-053421-t463-escalera8-aj2

Preset `t463-escalera8-aj2` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t463-c8-s8 | 30 | 90 % ± 6 | 10 % ± 6 | 2.7 ± 0.2 | 0.2 ± 0.1 | 12 ± 0 | 183 ± 3 | 142 ± 4 | 88 % ± 1 | 14.9 ± 0.3 | 6.0 ± 0.1 | 0 |
| t463-s8-c8 | 30 | 20 % ± 7 | 80 % ± 7 | 0.5 ± 0.2 | 2.1 ± 0.3 | 12 ± 0 | 156 ± 4 | 182 ± 3 | 83 % ± 1 | 14.9 ± 0.2 | 5.6 ± 0.1 | 0 |
| t463-c8-s10 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 4.3 ± 0.2 | 13 ± 0 | 161 ± 4 | 188 ± 1 | 83 % ± 1 | 10.4 ± 0.3 | 4.5 ± 0.1 | 0 |
| t463-s10-c8 | 30 | 97 % ± 3 | 3 % ± 3 | 4.0 ± 0.2 | 0.0 ± 0.0 | 13 ± 0 | 187 ± 1 | 166 ± 4 | 73 % ± 1 | 15.1 ± 0.2 | 8.0 ± 0.1 | 0 |
| t463-c8-s12 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 6.1 ± 0.2 | 12 ± 0 | 157 ± 5 | 184 ± 1 | 88 % ± 1 | 9.1 ± 0.3 | 4.2 ± 0.1 | 0 |
| t463-s12-c8 | 30 | 100 % ± 0 | 0 % ± 0 | 6.1 ± 0.2 | 0.0 ± 0.0 | 12 ± 0 | 182 ± 1 | 158 ± 4 | 72 % ± 1 | 15.0 ± 0.2 | 9.5 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t463-c8-s8 semilla 53900: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 92 de 92 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t463-c8-s8: enemy:arrow=158
- t463-s8-c8: enemy:arrow=225
- t463-c8-s10: enemy:arrow=226 enemy:mob=14
- t463-s10-c8: enemy:arrow=180
- t463-c8-s12: enemy:arrow=221 enemy:mob=19
- t463-s12-c8: enemy:arrow=176

## Motivos de decisión (cambios registrados): ENGAGE 3715, NONE 1, SEEK_ENEMY 10, TOO_CLOSE 478

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
