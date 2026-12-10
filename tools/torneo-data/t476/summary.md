# Simulación Rally - lote 20261210-034040-t476-terreno-aj

Preset `t476-terreno-aj` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t476-flat-c8-s8 | 30 | 73 % ± 8 | 27 % ± 8 | 2.0 ± 0.3 | 0.5 ± 0.2 | 12 ± 0 | 181 ± 2 | 158 ± 5 | 87 % ± 1 | 14.7 ± 0.3 | 5.7 ± 0.1 | 0 |
| t476-flat-s8-c8 | 30 | 13 % ± 6 | 87 % ± 6 | 0.2 ± 0.1 | 2.1 ± 0.2 | 13 ± 0 | 152 ± 4 | 188 ± 1 | 82 % ± 1 | 14.8 ± 0.3 | 5.3 ± 0.1 | 0 |
| t476-mountain-c8-s8 | 30 | 67 % ± 9 | 33 % ± 9 | 1.5 ± 0.2 | 0.9 ± 0.3 | 20 ± 1 | 175 ± 4 | 162 ± 4 | 63 % ± 2 | 12.0 ± 0.1 | 3.9 ± 0.2 | 0 |
| t476-mountain-s8-c8 | 30 | 27 % ± 8 | 73 % ± 8 | 0.7 ± 0.2 | 1.6 ± 0.2 | 19 ± 1 | 161 ± 4 | 179 ± 3 | 62 % ± 2 | 12.4 ± 0.1 | 3.8 ± 0.2 | 0 |
| t476-forest-c8-s8 | 30 | 83 % ± 7 | 17 % ± 7 | 2.0 ± 0.2 | 0.4 ± 0.2 | 13 ± 0 | 184 ± 3 | 153 ± 4 | 88 % ± 1 | 9.8 ± 0.4 | 5.5 ± 0.2 | 0 |
| t476-forest-s8-c8 | 30 | 20 % ± 7 | 80 % ± 7 | 0.2 ± 0.1 | 1.8 ± 0.2 | 14 ± 0 | 163 ± 4 | 186 ± 2 | 89 % ± 1 | 9.3 ± 0.4 | 5.0 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t476-flat-c8-s8 semilla 57300: sprint → blue (4/0 vivos), normal → red (0/1 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 85 de 85 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t476-flat-c8-s8: enemy:arrow=180
- t476-flat-s8-c8: enemy:arrow=235
- t476-mountain-c8-s8: enemy:arrow=196
- t476-mountain-s8-c8: enemy:arrow=220
- t476-forest-c8-s8: enemy:arrow=178 enemy:mob=1
- t476-forest-s8-c8: enemy:arrow=232 enemy:mob=1

## Motivos de decisión (cambios registrados): ENGAGE 3414, NONE 1, SEEK_ENEMY 8, STUCK 2, TOO_CLOSE 569

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t476-flat-c8-s8: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
