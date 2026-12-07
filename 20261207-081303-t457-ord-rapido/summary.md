# Simulación Rally - lote 20261207-081303-t457-ord-rapido

Preset `t457-ord-rapido` · velocidad `sprint` · 241 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t457-rr100-avanzar-base | 30 | 50 % ± 9 | 50 % ± 9 | 16.3 ± 3.3 | 12.2 ± 2.6 | 91 ± 9 | 2247 ± 37 | 2207 ± 48 | 72 % ± 1 | 39.7 ± 0.7 | 9.7 ± 0.1 | 0 |
| t457-rr100-avanzar-rapido | 30 | 82 % ± 7 | 18 % ± 7 | 40.9 ± 3.8 | 4.3 ± 2.0 | 92 ± 10 | 2325 ± 30 | 1784 ± 61 | 66 % ± 1 | 43.2 ± 1.2 | 10.1 ± 0.1 | 0 |
| t457-rr100-mantener_linea-base | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 43.8 ± 0.9 | 62 ± 1 | 1538 ± 28 | 2403 ± 6 | 79 % ± 1 | 38.1 ± 0.2 | 9.2 ± 0.1 | 0 |
| t457-rr100-mantener_linea-rapido | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 45.9 ± 1.0 | 59 ± 1 | 1464 ± 31 | 2397 ± 7 | 80 % ± 1 | 38.2 ± 0.2 | 9.0 ± 0.1 | 0 |
| t457-rr100-retirarse-base | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 48.4 ± 0.4 | 48 ± 1 | 1420 ± 17 | 2401 ± 5 | 80 % ± 1 | 37.9 ± 0.2 | 8.9 ± 0.1 | 0 |
| t457-rr100-retirarse-rapido | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 51.6 ± 0.3 | 47 ± 1 | 1321 ± 17 | 2393 ± 5 | 82 % ± 1 | 37.8 ± 0.2 | 8.4 ± 0.1 | 0 |
| t457-rr100-flanquear-base | 30 | 17 % ± 7 | 83 % ± 7 | 2.6 ± 1.1 | 12.9 ± 1.7 | 77 ± 9 | 2217 ± 25 | 2365 ± 11 | 78 % ± 1 | 34.0 ± 0.7 | 11.0 ± 0.3 | 0 |
| t457-rr100-flanquear-rapido | 30 | 73 % ± 8 | 27 % ± 8 | 13.4 ± 2.0 | 3.2 ± 1.2 | 89 ± 9 | 2330 ± 14 | 2241 ± 27 | 77 % ± 1 | 35.8 ± 1.4 | 12.4 ± 0.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t457-rr100-avanzar-base semilla 56300: sprint → red (0/26 vivos), normal → blue (9/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 69 de 69 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t457-rr100-avanzar-base: enemy:arrow=2511
- t457-rr100-avanzar-rapido: enemy:arrow=1773 enemy:mob=1
- t457-rr100-mantener_linea-base: enemy:arrow=3000
- t457-rr100-mantener_linea-rapido: enemy:arrow=3000
- t457-rr100-retirarse-base: enemy:arrow=3000
- t457-rr100-retirarse-rapido: enemy:arrow=2998 enemy:mob=2
- t457-rr100-flanquear-base: enemy:arrow=2921
- t457-rr100-flanquear-rapido: enemy:arrow=2598

## Motivos de decisión (cambios registrados): ENGAGE 106126, FORMATION_HOLD 116257, INSTRUCTION 160345, LOW_HEALTH_RETREAT 32151, NONE 16657, OUT_OF_RANGE 58752, SEEK_ENEMY 17885, STUCK 1, TOO_CLOSE 11, UNIT_BROKEN 47

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t457-rr100-avanzar-base: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
