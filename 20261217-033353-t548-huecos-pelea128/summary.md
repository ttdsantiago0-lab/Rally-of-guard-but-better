# Simulación Rally - lote 20261217-033353-t548-huecos-pelea128

Preset `t548-huecos-pelea128` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t548-pelea-128-base | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 69.1 ± 6.1 | 120 ± 0 | 16082 ± 223 | 0 ± 0 | 88 % ± 0 | 30.7 ± 0.3 | 10.8 ± 0.1 | 0 |
| t548-pelea-128-centro | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 63.4 ± 5.8 | 120 ± 0 | 18293 ± 190 | 1 ± 0 | 89 % ± 0 | 28.2 ± 0.2 | 10.0 ± 0.0 | 0 |
| t548-pelea-128-centro-plan | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 65.2 ± 5.9 | 120 ± 0 | 18289 ± 172 | 3 ± 1 | 89 % ± 0 | 28.2 ± 0.2 | 10.0 ± 0.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t548-pelea-128-base semilla 76100: sprint → draw (128/96 vivos), normal → draw (128/79 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Motivos de decisión (cambios registrados): ENGAGE 86883, FORMATION_HOLD 99923, INSTRUCTION 149446, OUT_OF_RANGE 1402, SEEK_ENEMY 45297, STUCK 6, TOO_CLOSE 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t548-pelea-128-base: 30/30 corridas llegaron al tope de tiempo
- t548-pelea-128-centro: 30/30 corridas llegaron al tope de tiempo
- t548-pelea-128-centro-plan: 30/30 corridas llegaron al tope de tiempo
