# Simulación Rally - lote 20261218-203026-t580-ordenes

Preset `t580-ordenes` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t580-avanzar-100 | 30 | 80 % ± 7 | 20 % ± 7 | 33.7 ± 3.7 | 4.3 ± 1.8 | 86 ± 9 | 2325 ± 29 | 1912 ± 62 | 68 % ± 1 | 41.3 ± 1.1 | 9.9 ± 0.1 | 0 |
| t580-flanquear-100 | 30 | 55 % ± 9 | 45 % ± 9 | 10.1 ± 1.7 | 9.0 ± 2.1 | 72 ± 10 | 2258 ± 28 | 2268 ± 19 | 78 % ± 1 | 33.7 ± 1.0 | 12.0 ± 0.3 | 0 |
| t580-retirarse-100 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 50.6 ± 0.4 | 45 ± 1 | 1357 ± 19 | 2400 ± 3 | 81 % ± 1 | 37.7 ± 0.2 | 8.6 ± 0.1 | 0 |
| t580-mantener-100 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 43.5 ± 1.0 | 59 ± 1 | 1549 ± 31 | 2409 ± 4 | 79 % ± 1 | 38.6 ± 0.2 | 8.4 ± 0.2 | 0 |
| t580-retirarse-16 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 7.7 ± 0.1 | 40 ± 1 | 212 ± 4 | 382 ± 2 | 80 % ± 1 | 40.9 ± 0.2 | 5.6 ± 0.1 | 0 |
| t580-avanzar-16 | 30 | 13 % ± 6 | 87 % ± 6 | 0.5 ± 0.3 | 5.2 ± 0.5 | 32 ± 2 | 288 ± 9 | 372 ± 4 | 74 % ± 1 | 38.5 ± 0.5 | 6.8 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t580-avanzar-100 semilla 82200: sprint → blue (11/0 vivos), normal → red (0/22 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 46 de 46 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t580-avanzar-100: enemy:arrow=1989 enemy:mob=1
- t580-flanquear-100: enemy:arrow=2695 enemy:mob=1
- t580-retirarse-100: enemy:arrow=3000
- t580-mantener-100: enemy:arrow=3000
- t580-retirarse-16: enemy:arrow=480
- t580-avanzar-16: enemy:arrow=464

## Motivos de decisión (cambios registrados): ENGAGE 54574, FORMATION_HOLD 50340, INSTRUCTION 73848, LOW_HEALTH_RETREAT 16127, NONE 7438, OUT_OF_RANGE 29804, SEEK_ENEMY 8131, STUCK 4, TOO_CLOSE 6, UNIT_BROKEN 37

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t580-avanzar-100: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
