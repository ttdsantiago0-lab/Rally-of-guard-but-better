# Simulación Rally - lote 20261201-034533-t331-equivale8

Preset `t331-equivale8` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t331-c8-s8 | 30 | 60 % ± 9 | 40 % ± 9 | 2.4 ± 0.4 | 1.5 ± 0.4 | 13 ± 0 | 183 ± 3 | 179 ± 2 | 0 % ± 0 | 4.1 ± 0.0 | 4.9 ± 0.1 | 0 |
| t331-c8-s10 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 7.3 ± 0.3 | 12 ± 0 | 159 ± 2 | 192 ± 0 | 0 % ± 0 | 3.6 ± 0.0 | 4.3 ± 0.1 | 0 |
| t331-c8-s12 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 10.2 ± 0.2 | 11 ± 0 | 146 ± 2 | 192 ± 0 | 0 % ± 0 | 3.6 ± 0.0 | 4.4 ± 0.1 | 0 |
| t331-s8-c8 | 30 | 50 % ± 9 | 50 % ± 9 | 1.3 ± 0.3 | 2.0 ± 0.4 | 13 ± 0 | 181 ± 2 | 185 ± 2 | 0 % ± 0 | 4.1 ± 0.0 | 4.9 ± 0.1 | 0 |
| t331-s10-c8 | 30 | 100 % ± 0 | 0 % ± 0 | 7.4 ± 0.3 | 0.0 ± 0.0 | 12 ± 0 | 192 ± 0 | 157 ± 3 | 0 % ± 0 | 4.2 ± 0.1 | 6.1 ± 0.1 | 0 |
| t331-s12-c8 | 30 | 100 % ± 0 | 0 % ± 0 | 10.7 ± 0.2 | 0.0 ± 0.0 | 11 ± 0 | 192 ± 0 | 144 ± 2 | 0 % ± 0 | 4.1 ± 0.0 | 6.5 ± 0.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t331-c8-s8 semilla 33300: sprint → blue (7/0 vivos), normal → red (0/5 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 93 de 93 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t331-c8-s8: enemy:mob=169
- t331-c8-s10: enemy:mob=240
- t331-c8-s12: enemy:mob=240
- t331-s8-c8: enemy:mob=201
- t331-s10-c8: enemy:mob=77
- t331-s12-c8: enemy:mob=40

## Motivos de decisión (cambios registrados): ENGAGE 3257, NONE 5, SEEK_ENEMY 70

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t331-c8-s8: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
