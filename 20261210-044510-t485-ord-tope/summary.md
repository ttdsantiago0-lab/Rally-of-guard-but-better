# Simulación Rally - lote 20261210-044510-t485-ord-tope

Preset `t485-ord-tope` · velocidad `sprint` · 301 corridas · 10 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t485-rr100-avanzar-base | 30 | 62 % ± 9 | 38 % ± 9 | 24.8 ± 3.9 | 8.5 ± 2.2 | 86 ± 6 | 2301 ± 27 | 2088 ± 59 | 70 % ± 1 | 40.7 ± 0.8 | 10.0 ± 0.1 | 0 |
| t485-rr100-avanzar-nodelay | 30 | 75 % ± 8 | 25 % ± 8 | 33.3 ± 3.7 | 6.0 ± 2.1 | 79 ± 7 | 2312 ± 32 | 1930 ± 57 | 68 % ± 1 | 40.5 ± 0.9 | 9.9 ± 0.1 | 0 |
| t485-rr100-avanzar-cap10 | 30 | 63 % ± 9 | 37 % ± 9 | 28.4 ± 4.4 | 8.5 ± 2.3 | 72 ± 3 | 2280 ± 34 | 1999 ± 70 | 69 % ± 1 | 41.1 ± 0.8 | 9.7 ± 0.2 | 0 |
| t485-rr100-avanzar-cap20 | 30 | 60 % ± 9 | 40 % ± 9 | 26.8 ± 4.4 | 8.9 ± 2.3 | 78 ± 5 | 2278 ± 33 | 2018 ± 71 | 70 % ± 1 | 40.8 ± 0.9 | 9.6 ± 0.1 | 0 |
| t485-rr100-avanzar-stag10 | 30 | 87 % ± 6 | 13 % ± 6 | 34.8 ± 4.0 | 3.3 ± 1.6 | 84 ± 6 | 2345 ± 25 | 1903 ± 70 | 67 % ± 1 | 41.4 ± 0.7 | 9.8 ± 0.2 | 0 |
| t485-rr100-flanquear-base | 30 | 37 % ± 9 | 63 % ± 9 | 5.9 ± 1.7 | 12.6 ± 2.3 | 91 ± 12 | 2203 ± 39 | 2338 ± 19 | 76 % ± 1 | 37.6 ± 1.4 | 12.2 ± 0.4 | 0 |
| t485-rr100-flanquear-nodelay | 30 | 38 % ± 9 | 62 % ± 9 | 5.7 ± 1.5 | 6.7 ± 1.2 | 75 ± 11 | 2299 ± 17 | 2324 ± 19 | 79 % ± 1 | 33.6 ± 1.1 | 11.1 ± 0.3 | 0 |
| t485-rr100-flanquear-cap10 | 30 | 40 % ± 9 | 60 % ± 9 | 7.3 ± 1.9 | 8.3 ± 1.6 | 79 ± 8 | 2266 ± 25 | 2315 ± 24 | 78 % ± 1 | 35.2 ± 1.2 | 11.7 ± 0.5 | 0 |
| t485-rr100-flanquear-cap20 | 30 | 28 % ± 8 | 72 % ± 8 | 5.4 ± 1.8 | 11.9 ± 2.1 | 75 ± 8 | 2210 ± 41 | 2339 ± 22 | 79 % ± 1 | 35.7 ± 1.1 | 11.3 ± 0.4 | 0 |
| t485-rr100-flanquear-stag10 | 30 | 35 % ± 9 | 65 % ± 9 | 5.0 ± 1.4 | 7.9 ± 1.7 | 85 ± 11 | 2267 ± 29 | 2348 ± 20 | 79 % ± 0 | 33.3 ± 1.1 | 11.0 ± 0.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t485-rr100-avanzar-base semilla 59000: sprint → blue (41/0 vivos), normal → blue (48/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 161 de 161 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t485-rr100-avanzar-base: enemy:arrow=2256
- t485-rr100-avanzar-nodelay: enemy:arrow=2000
- t485-rr100-avanzar-cap10: enemy:arrow=2148
- t485-rr100-avanzar-cap20: enemy:arrow=2196
- t485-rr100-avanzar-stag10: enemy:arrow=1956
- t485-rr100-flanquear-base: enemy:arrow=2822 enemy:mob=1
- t485-rr100-flanquear-nodelay: enemy:arrow=2829
- t485-rr100-flanquear-cap10: enemy:arrow=2780
- t485-rr100-flanquear-cap20: enemy:arrow=2836 enemy:mob=1
- t485-rr100-flanquear-stag10: enemy:arrow=2848 enemy:mob=2

## Motivos de decisión (cambios registrados): ENGAGE 138072, FORMATION_HOLD 122059, INSTRUCTION 213092, LOW_HEALTH_RETREAT 55615, NONE 14717, OUT_OF_RANGE 68912, SEEK_ENEMY 28684, STUCK 8, TOO_CLOSE 25, UNIT_BROKEN 12

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
