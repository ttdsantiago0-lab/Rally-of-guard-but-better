# Simulación Rally - lote 20261129-041409-t256-responde

Preset `t256-responde` · velocidad `sprint` · 241 corridas · 12 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t256-avanzar-b16 | 20 | 100 % ± 0 | 0 % ± 0 | 16.0 ± 0.0 | 0.0 ± 0.0 | 11 ± 0 | 433 ± 2 | 12 ± 2 | 88 % ± 1 | 12.6 ± 0.2 | 11.3 ± 0.1 | 0 |
| t256-avanzar-b64 | 20 | 100 % ± 0 | 0 % ± 0 | 62.8 ± 0.2 | 0.0 ± 0.0 | 13 ± 0 | 1708 ± 4 | 130 ± 11 | 88 % ± 1 | 11.6 ± 0.2 | 11.1 ± 0.1 | 0 |
| t256-avanzar-b100 | 20 | 100 % ± 0 | 0 % ± 0 | 95.7 ± 0.4 | 0.0 ± 0.0 | 14 ± 0 | 2677 ± 5 | 298 ± 13 | 86 % ± 1 | 11.9 ± 0.1 | 11.8 ± 0.1 | 0 |
| t256-mantener_linea-b16 | 20 | 100 % ± 0 | 0 % ± 0 | 15.9 ± 0.1 | 0.0 ± 0.0 | 11 ± 0 | 433 ± 2 | 12 ± 3 | 89 % ± 1 | 12.6 ± 0.2 | 11.3 ± 0.1 | 0 |
| t256-mantener_linea-b64 | 20 | 100 % ± 0 | 0 % ± 0 | 63.0 ± 0.2 | 0.0 ± 0.0 | 12 ± 0 | 1709 ± 3 | 121 ± 9 | 88 % ± 1 | 11.4 ± 0.1 | 11.3 ± 0.1 | 0 |
| t256-mantener_linea-b100 | 20 | 100 % ± 0 | 0 % ± 0 | 95.4 ± 0.5 | 0.0 ± 0.0 | 15 ± 0 | 2671 ± 6 | 302 ± 19 | 88 % ± 1 | 11.9 ± 0.2 | 11.7 ± 0.1 | 0 |
| t256-retirarse-b16 | 20 | 100 % ± 0 | 0 % ± 0 | 16.0 ± 0.0 | 0.0 ± 0.0 | 11 ± 0 | 433 ± 2 | 12 ± 2 | 87 % ± 1 | 12.6 ± 0.1 | 11.3 ± 0.1 | 0 |
| t256-retirarse-b64 | 20 | 100 % ± 0 | 0 % ± 0 | 62.6 ± 0.2 | 0.0 ± 0.0 | 13 ± 0 | 1712 ± 3 | 125 ± 11 | 88 % ± 1 | 11.6 ± 0.2 | 11.1 ± 0.1 | 0 |
| t256-retirarse-b100 | 20 | 100 % ± 0 | 0 % ± 0 | 96.3 ± 0.4 | 0.0 ± 0.0 | 14 ± 0 | 2670 ± 5 | 292 ± 14 | 89 % ± 1 | 12.1 ± 0.2 | 11.8 ± 0.1 | 0 |
| t256-flanquear-b16 | 20 | 100 % ± 0 | 0 % ± 0 | 16.0 ± 0.0 | 0.0 ± 0.0 | 11 ± 0 | 433 ± 2 | 20 ± 3 | 88 % ± 1 | 12.6 ± 0.1 | 11.2 ± 0.1 | 0 |
| t256-flanquear-b64 | 20 | 100 % ± 0 | 0 % ± 0 | 62.7 ± 0.2 | 0.0 ± 0.0 | 12 ± 0 | 1709 ± 4 | 137 ± 12 | 88 % ± 1 | 11.4 ± 0.1 | 11.2 ± 0.1 | 0 |
| t256-flanquear-b100 | 20 | 100 % ± 0 | 0 % ± 0 | 95.5 ± 0.6 | 0.0 ± 0.0 | 15 ± 0 | 2687 ± 5 | 313 ± 17 | 87 % ± 1 | 12.0 ± 0.2 | 11.8 ± 0.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t256-avanzar-b16 semilla 25600: sprint → blue (16/0 vivos), normal → blue (16/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 240 de 240 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t256-avanzar-b64: enemy:mob=25
- t256-avanzar-b100: enemy:mob=86
- t256-mantener_linea-b16: enemy:mob=3
- t256-mantener_linea-b64: enemy:mob=20
- t256-mantener_linea-b100: enemy:mob=92
- t256-retirarse-b16: enemy:mob=1
- t256-retirarse-b64: enemy:mob=28
- t256-retirarse-b100: enemy:mob=74
- t256-flanquear-b16: enemy:mob=1
- t256-flanquear-b64: enemy:mob=26
- t256-flanquear-b100: enemy:mob=91

## Motivos de decisión (cambios registrados): ENGAGE 18708, FORMATION_HOLD 366, INSTRUCTION 9225, LOW_HEALTH_RETREAT 204, OUT_OF_RANGE 3, SEEK_ENEMY 4898, TOO_CLOSE 55

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
