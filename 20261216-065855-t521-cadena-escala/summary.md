# Simulación Rally - lote 20261216-065855-t521-cadena-escala

Preset `t521-cadena-escala` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t521-calma-128-def | 30 | 100 % ± 0 | 0 % ± 0 | 128.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 9.0 ± 0.0 | 0 |
| t521-calma-128-fresh | 30 | 100 % ± 0 | 0 % ± 0 | 128.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 9.1 ± 0.0 | 0 |
| t521-calma-256-def | 30 | 100 % ± 0 | 0 % ± 0 | 256.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 12.5 ± 0.0 | 0 |
| t521-calma-256-fresh | 30 | 100 % ± 0 | 0 % ± 0 | 256.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 12.6 ± 0.1 | 0 |
| t521-pelea-128-def | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 55.7 ± 5.6 | 120 ± 0 | 19467 ± 221 | 0 ± 0 | 85 % ± 0 | 30.6 ± 0.2 | 10.4 ± 0.0 | 0 |
| t521-pelea-128-fresh | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 68.9 ± 6.3 | 120 ± 0 | 15908 ± 286 | 0 ± 0 | 88 % ± 0 | 31.0 ± 0.3 | 10.7 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t521-calma-128-def semilla 69900: sprint → blue (128/0 vivos), normal → blue (128/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Motivos de decisión (cambios registrados): ENGAGE 55174, FORMATION_HOLD 278378, INSTRUCTION 317854, OUT_OF_RANGE 451, SEEK_ENEMY 24923, STUCK 43, TOO_CLOSE 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t521-calma-128-def: 30/30 corridas llegaron al tope de tiempo
- t521-calma-128-fresh: 30/30 corridas llegaron al tope de tiempo
- t521-calma-256-def: 30/30 corridas llegaron al tope de tiempo
- t521-calma-256-fresh: 30/30 corridas llegaron al tope de tiempo
- t521-pelea-128-def: 30/30 corridas llegaron al tope de tiempo
- t521-pelea-128-fresh: 30/30 corridas llegaron al tope de tiempo
