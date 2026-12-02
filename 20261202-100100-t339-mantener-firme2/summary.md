# Simulación Rally - lote 20261202-100100-t339-mantener-firme2

Preset `t339-mantener-firme2` · velocidad `sprint` · 181 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t339-b16-r4-base | 30 | 95 % ± 3 | 5 % ± 3 | 7.3 ± 0.1 | 0.8 ± 0.7 | 84 ± 4 | 1729 ± 12 | 248 ± 5 | 82 % ± 1 | 24.3 ± 1.7 | 22.2 ± 1.1 | 0 |
| t339-b16-r4-firme | 30 | 100 % ± 0 | 0 % ± 0 | 7.7 ± 0.1 | 0.0 ± 0.0 | 53 ± 2 | 1748 ± 4 | 242 ± 4 | 89 % ± 1 | 19.8 ± 1.1 | 16.8 ± 0.6 | 0 |
| t339-b100-r4-base | 30 | 82 % ± 4 | 18 % ± 4 | 40.3 ± 1.3 | 2.2 ± 0.9 | 103 ± 4 | 10808 ± 18 | 1700 ± 37 | 88 % ± 1 | 21.6 ± 1.7 | 15.0 ± 0.7 | 0 |
| t339-b100-r4-firme | 30 | 100 % ± 0 | 0 % ± 0 | 42.3 ± 1.1 | 0.0 ± 0.0 | 78 ± 3 | 10845 ± 8 | 1640 ± 35 | 89 % ± 1 | 17.3 ± 0.8 | 15.1 ± 0.5 | 0 |
| t339-b100-r2-base | 30 | 100 % ± 0 | 0 % ± 0 | 50.4 ± 0.2 | 0.0 ± 0.0 | 35 ± 2 | 5416 ± 6 | 1386 ± 5 | 92 % ± 1 | 18.4 ± 2.2 | 11.6 ± 0.2 | 0 |
| t339-b100-r2-firme | 30 | 100 % ± 0 | 0 % ± 0 | 50.6 ± 0.3 | 0.0 ± 0.0 | 29 ± 1 | 5421 ± 6 | 1381 ± 7 | 91 % ± 1 | 13.3 ± 1.4 | 11.2 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t339-b16-r4-base semilla 34300: sprint → blue (7/0 vivos), normal → draw (7/9 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 180 de 180 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t339-b16-r4-base: enemy:mob=262
- t339-b16-r4-firme: enemy:mob=248
- t339-b100-r4-base: enemy:mob=1790
- t339-b100-r4-firme: enemy:mob=1731
- t339-b100-r2-base: enemy:mob=1487
- t339-b100-r2-firme: enemy:mob=1482

## Motivos de decisión (cambios registrados): ENGAGE 24691, FORMATION_HOLD 3303, INSTRUCTION 9365, LOW_HEALTH_RETREAT 990, OUT_OF_RANGE 2790, SEEK_ENEMY 4292, TOO_CLOSE 276

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t339-b16-r4-base: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
