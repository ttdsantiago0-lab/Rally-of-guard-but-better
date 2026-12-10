# Simulación Rally - lote 20261210-042226-t483-vado-cal

Preset `t483-vado-cal` · velocidad `sprint` · 16 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t483-llano-s4a4-r40 | 5 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 87 ± 11 | 1087 ± 6 | 116 ± 5 | 92 % ± 1 | 26.2 ± 4.2 | 21.0 ± 1.4 | 0 |
| t483-llano-s4a4-r80 | 5 | 30 % ± 12 | 70 % ± 12 | 1.4 ± 0.6 | 36.6 ± 11.7 | 169 ± 45 | 1493 ± 259 | 185 ± 13 | 95 % ± 2 | 12.3 ± 2.6 | 21.4 ± 6.1 | 0 |
| t483-llano-s4a4-r120 | 5 | 20 % ± 12 | 80 % ± 12 | 0.4 ± 0.2 | 78.4 ± 6.3 | 216 ± 17 | 1652 ± 192 | 205 ± 6 | 97 % ± 1 | 9.6 ± 0.9 | 18.5 ± 5.6 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t483-llano-s4a4-r40 semilla 58600: sprint → blue (4/0 vivos), normal → blue (3/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 10 de 10 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t483-llano-s4a4-r40: enemy:mob=20
- t483-llano-s4a4-r80: enemy:mob=33
- t483-llano-s4a4-r120: enemy:mob=38

## Motivos de decisión (cambios registrados): ENGAGE 271, FORMATION_HOLD 74, INSTRUCTION 128, LOW_HEALTH_RETREAT 12, OUT_OF_RANGE 88, SEEK_ENEMY 193, TOO_CLOSE 15

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t483-llano-s4a4-r80: 3/5 corridas llegaron al tope de tiempo
