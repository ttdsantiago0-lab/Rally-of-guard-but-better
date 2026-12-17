# Simulación Rally - lote 20261217-042048-t548-huecos-pelea128

Preset `t548-huecos-pelea128` · velocidad `sprint` · 91 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t548-pelea-128-base | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 59.8 ± 6.4 | 120 ± 0 | 16111 ± 278 | 0 ± 0 | 88 % ± 0 | 30.8 ± 0.3 | 10.8 ± 0.1 | 0 |
| t548-pelea-128-centro | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 62.5 ± 6.0 | 120 ± 0 | 18151 ± 210 | 2 ± 1 | 89 % ± 0 | 28.4 ± 0.2 | 10.0 ± 0.0 | 0 |
| t548-pelea-128-centro-plan | 30 | 50 % ± 0 | 50 % ± 0 | 128.0 ± 0.0 | 60.4 ± 6.4 | 120 ± 0 | 18375 ± 270 | 3 ± 1 | 89 % ± 0 | 28.2 ± 0.3 | 9.9 ± 0.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t548-pelea-128-base semilla 76500: sprint → draw (128/8 vivos), normal → draw (128/27 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 90 de 90 corridas ✓

## Motivos de decisión (cambios registrados): ENGAGE 87268, FORMATION_HOLD 100377, INSTRUCTION 150955, LOW_HEALTH_RETREAT 1, OUT_OF_RANGE 1302, SEEK_ENEMY 42177, STUCK 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t548-pelea-128-base: 30/30 corridas llegaron al tope de tiempo
- t548-pelea-128-centro: 30/30 corridas llegaron al tope de tiempo
- t548-pelea-128-centro-plan: 30/30 corridas llegaron al tope de tiempo
