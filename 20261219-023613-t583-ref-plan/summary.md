# Simulación Rally - lote 20261219-023613-t583-ref-plan

Preset `t583-ref-plan` · velocidad `sprint` · 158 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t583-p-ref | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 14.0 ± 0.3 | 11 ± 0 | 211 ± 5 | 337 ± 1 | 87 % ± 1 | 8.1 ± 0.1 | 8.8 ± 0.3 | 0 |
| t583-p-linea | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 10.7 ± 0.3 | 15 ± 0 | 257 ± 7 | 343 ± 1 | 92 % ± 1 | 7.7 ± 0.2 | 4.2 ± 0.1 | 0 |
| t583-p-linea40 | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 7.2 ± 0.3 | 23 ± 1 | 327 ± 7 | 347 ± 1 | 85 % ± 1 | 20.5 ± 0.4 | 4.6 ± 0.1 | 0 |
| t583-p-partes | 30 | 97 % ± 3 | 3 % ± 3 | 5.1 ± 0.3 | 0.2 ± 0.2 | 21 ± 0 | 452 ± 3 | 262 ± 7 | 85 % ± 1 | 14.2 ± 0.2 | 9.9 ± 0.2 | 0 |
| t583-p-pasillo | 27 | 26 % ± 8 | 74 % ± 8 | 2.1 ± 0.8 | 6.3 ± 0.9 | 48 ± 8 | 363 ± 14 | 313 ± 13 | 49 % ± 2 | 7.6 ± 0.3 | 4.5 ± 0.2 | 10 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t583-p-ref semilla 82500: sprint → red (0/16 vivos), normal → red (0/14 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 37 de 37 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t583-p-ref: enemy:arrow=330 enemy:mob=120
- t583-p-linea: enemy:arrow=308 enemy:mob=142
- t583-p-linea40: enemy:arrow=377 enemy:mob=73
- t583-p-partes: enemy:arrow=244 enemy:mob=53
- t583-p-pasillo: enemy:arrow=213 enemy:mob=135

## Motivos de decisión (cambios registrados): COUNTERATTACK 98, COVER_AVAILABLE 776, DEGRADED_BUDGET 3, ENGAGE 12257, FOCUS_FIRE 235, FORMATION_HOLD 178, INSTRUCTION 1455, MORALE_SHAKEN 2583, MORALE_WAVERING 501, NONE 37, OUTNUMBERED 25, OUT_OF_RANGE 436, PAIR_BOUND 2438, REFUSE_ATTACK 474, ROUTED_FLEE 170, SEEK_ENEMY 491, SHOOT_AND_MOVE 1061, TARGET_PRIORITY 6797, THREAT_MEMORY 244, TOO_CLOSE 435

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t583-p-pasillo - 10 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
