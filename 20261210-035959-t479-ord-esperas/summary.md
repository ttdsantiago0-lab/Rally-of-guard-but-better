# Simulación Rally - lote 20261210-035959-t479-ord-esperas

Preset `t479-ord-esperas` · velocidad `sprint` · 241 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t479-rr100-avanzar-base | 30 | 47 % ± 9 | 53 % ± 9 | 17.9 ± 3.6 | 13.4 ± 2.6 | 89 ± 9 | 2226 ± 40 | 2187 ± 51 | 71 % ± 1 | 39.0 ± 0.8 | 9.9 ± 0.1 | 0 |
| t479-rr100-avanzar-now | 30 | 33 % ± 8 | 67 % ± 8 | 11.6 ± 3.0 | 13.1 ± 2.2 | 90 ± 9 | 2243 ± 31 | 2275 ± 41 | 74 % ± 1 | 37.8 ± 0.8 | 9.4 ± 0.2 | 0 |
| t479-rr100-avanzar-nodelay | 30 | 63 % ± 9 | 37 % ± 9 | 26.1 ± 4.2 | 8.7 ± 2.3 | 76 ± 5 | 2278 ± 35 | 2044 ± 66 | 70 % ± 1 | 40.1 ± 0.8 | 9.5 ± 0.1 | 0 |
| t479-rr100-avanzar-rapido | 30 | 83 % ± 7 | 17 % ± 7 | 40.1 ± 4.1 | 3.2 ± 1.4 | 74 ± 3 | 2343 ± 18 | 1786 ± 70 | 66 % ± 1 | 44.2 ± 0.9 | 10.2 ± 0.1 | 0 |
| t479-rr100-flanquear-base | 30 | 38 % ± 9 | 62 % ± 9 | 6.1 ± 1.8 | 9.9 ± 1.8 | 82 ± 10 | 2248 ± 28 | 2340 ± 21 | 77 % ± 1 | 34.7 ± 0.7 | 11.5 ± 0.3 | 0 |
| t479-rr100-flanquear-now | 30 | 67 % ± 9 | 33 % ± 9 | 12.1 ± 2.1 | 5.4 ± 1.6 | 85 ± 8 | 2312 ± 22 | 2257 ± 25 | 76 % ± 1 | 36.8 ± 1.3 | 12.5 ± 0.5 | 0 |
| t479-rr100-flanquear-nodelay | 30 | 53 % ± 9 | 47 % ± 9 | 7.6 ± 1.7 | 6.8 ± 1.6 | 89 ± 11 | 2296 ± 23 | 2318 ± 21 | 78 % ± 1 | 34.1 ± 1.2 | 11.0 ± 0.5 | 0 |
| t479-rr100-flanquear-rapido | 30 | 70 % ± 9 | 30 % ± 9 | 13.4 ± 2.2 | 4.3 ± 1.5 | 70 ± 7 | 2317 ± 20 | 2249 ± 28 | 78 % ± 1 | 33.9 ± 1.2 | 11.9 ± 0.4 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t479-rr100-avanzar-base semilla 57800: sprint → red (0/21 vivos), normal → red (0/21 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 139 de 139 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t479-rr100-avanzar-base: enemy:arrow=2464
- t479-rr100-avanzar-now: enemy:arrow=2653
- t479-rr100-avanzar-nodelay: enemy:arrow=2217
- t479-rr100-avanzar-rapido: enemy:arrow=1796
- t479-rr100-flanquear-base: enemy:arrow=2818
- t479-rr100-flanquear-now: enemy:arrow=2638
- t479-rr100-flanquear-nodelay: enemy:arrow=2772
- t479-rr100-flanquear-rapido: enemy:arrow=2598

## Motivos de decisión (cambios registrados): ENGAGE 112618, FORMATION_HOLD 99992, INSTRUCTION 176571, LOW_HEALTH_RETREAT 45440, NONE 12300, OUT_OF_RANGE 55688, SEEK_ENEMY 25799, STUCK 5, TOO_CLOSE 17, UNIT_BROKEN 6

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
