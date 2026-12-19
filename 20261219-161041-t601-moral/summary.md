# Simulación Rally - lote 20261219-161041-t601-moral

Preset `t601-moral` · velocidad `sprint` · 292 corridas · 9 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t601-p-ref-off | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 14.4 ± 0.3 | 11 ± 0 | 212 ± 3 | 339 ± 1 | 86 % ± 1 | 8.0 ± 0.1 | 9.3 ± 0.3 | 0 |
| t601-p-ref-m50 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 13.9 ± 0.3 | 11 ± 0 | 217 ± 3 | 338 ± 1 | 87 % ± 1 | 8.0 ± 0.1 | 9.2 ± 0.3 | 0 |
| t601-p-ref-m75 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 13.6 ± 0.3 | 11 ± 0 | 219 ± 4 | 340 ± 1 | 86 % ± 1 | 8.0 ± 0.1 | 9.2 ± 0.2 | 0 |
| t601-p-linea40-off | 30 | 3 % ± 3 | 97 % ± 3 | 0.2 ± 0.2 | 7.0 ± 0.4 | 22 ± 0 | 321 ± 8 | 345 ± 3 | 86 % ± 1 | 21.0 ± 0.4 | 4.7 ± 0.1 | 0 |
| t601-p-linea40-m50 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 7.8 ± 0.3 | 22 ± 0 | 306 ± 5 | 348 ± 1 | 85 % ± 1 | 19.8 ± 0.4 | 4.6 ± 0.1 | 5 |
| t601-p-linea40-m75 | 22 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 8.0 ± 0.3 | 21 ± 0 | 302 ± 5 | 345 ± 1 | 86 % ± 1 | 19.3 ± 0.4 | 4.7 ± 0.1 | 24 |
| t601-g6-off | 30 | 83 % ± 7 | 17 % ± 7 | 4.1 ± 0.4 | 0.8 ± 0.3 | 21 ± 0 | 448 ± 4 | 285 ± 7 | 84 % ± 1 | 14.9 ± 0.2 | 9.3 ± 0.2 | 0 |
| t601-g6-m50 | 30 | 100 % ± 0 | 0 % ± 0 | 6.0 ± 0.2 | 0.0 ± 0.0 | 23 ± 1 | 455 ± 2 | 243 ± 6 | 79 % ± 1 | 15.5 ± 0.3 | 10.2 ± 0.2 | 0 |
| t601-g6-m75 | 30 | 100 % ± 0 | 0 % ± 0 | 6.5 ± 0.2 | 0.0 ± 0.0 | 22 ± 0 | 454 ± 1 | 229 ± 5 | 79 % ± 1 | 15.5 ± 0.3 | 10.1 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t601-p-ref-off semilla 83600: sprint → red (0/13 vivos), normal → red (0/18 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 86 de 86 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t601-p-ref-off: enemy:arrow=319 enemy:mob=131
- t601-p-ref-m50: enemy:arrow=339 enemy:mob=111
- t601-p-ref-m75: enemy:arrow=324 enemy:mob=126
- t601-p-linea40-off: enemy:arrow=383 enemy:mob=61
- t601-p-linea40-m50: enemy:arrow=379 enemy:mob=71
- t601-p-linea40-m75: enemy:arrow=274 enemy:mob=56
- t601-g6-off: enemy:arrow=278 enemy:mob=49
- t601-g6-m50: enemy:arrow=185 enemy:mob=84
- t601-g6-m75: enemy:arrow=167 enemy:mob=87

## Motivos de decisión (cambios registrados): COUNTERATTACK 316, DEGRADED_BUDGET 2, ENGAGE 18953, FOCUS_FIRE 725, FORMATION_HOLD 615, INSTRUCTION 1665, MORALE_SHAKEN 4130, MORALE_WAVERING 346, NONE 117, OUTNUMBERED 75, OUT_OF_RANGE 1502, PAIR_BOUND 2662, REFUSE_ATTACK 327, ROUTED_FLEE 914, SEEK_ENEMY 294, SHOOT_AND_MOVE 1390, TARGET_PRIORITY 8896, THREAT_MEMORY 310, TOO_CLOSE 197

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t601-p-linea40-m75 - 24 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t601-p-linea40-m50 - 5 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
