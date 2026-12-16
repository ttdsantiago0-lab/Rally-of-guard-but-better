# Simulación Rally - lote 20261216-054854-t515-cadena-squad

Preset `t515-cadena-squad` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t515-calma-16-def | 30 | 100 % ± 0 | 0 % ± 0 | 16.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 6.8 ± 0.0 | 0 |
| t515-calma-16-squad | 30 | 100 % ± 0 | 0 % ± 0 | 16.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 7.0 ± 0.0 | 0 |
| t515-calma-16-squad-fresh | 30 | 100 % ± 0 | 0 % ± 0 | 16.0 ± 0.0 | 0.0 ± 0.0 | 120 ± 0 | 0 ± 0 | 0 ± 0 | 0 % ± 0 | 0.0 ± 0.0 | 7.0 ± 0.0 | 0 |
| t515-pelea-16-def | 30 | 50 % ± 0 | 50 % ± 0 | 16.0 ± 0.0 | 7.9 ± 0.9 | 120 ± 0 | 6355 ± 63 | 31 ± 2 | 85 % ± 0 | 15.1 ± 0.2 | 10.6 ± 0.1 | 0 |
| t515-pelea-16-squad | 30 | 50 % ± 0 | 50 % ± 0 | 16.0 ± 0.0 | 9.8 ± 1.0 | 120 ± 0 | 6564 ± 83 | 32 ± 3 | 87 % ± 0 | 14.5 ± 0.6 | 9.6 ± 0.1 | 0 |
| t515-pelea-16-squad-fresh | 30 | 52 % ± 2 | 48 % ± 2 | 16.0 ± 0.0 | 9.4 ± 1.1 | 120 ± 0 | 6618 ± 92 | 40 ± 3 | 87 % ± 0 | 13.9 ± 0.7 | 9.5 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t515-calma-16-def semilla 68300: sprint → blue (16/0 vivos), normal → blue (16/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Motivos de decisión (cambios registrados): ENGAGE 25572, FORMATION_HOLD 15443, INSTRUCTION 34707, LOW_HEALTH_RETREAT 1, SEEK_ENEMY 10097, TOO_CLOSE 179

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t515-calma-16-def: 30/30 corridas llegaron al tope de tiempo
- t515-calma-16-squad: 30/30 corridas llegaron al tope de tiempo
- t515-calma-16-squad-fresh: 30/30 corridas llegaron al tope de tiempo
- t515-pelea-16-def: 30/30 corridas llegaron al tope de tiempo
- t515-pelea-16-squad: 30/30 corridas llegaron al tope de tiempo
- t515-pelea-16-squad-fresh: 30/30 corridas llegaron al tope de tiempo
