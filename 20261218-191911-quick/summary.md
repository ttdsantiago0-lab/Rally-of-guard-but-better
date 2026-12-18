# Simulación Rally - lote 20261218-191911-quick

Preset `quick` · velocidad `sprint` · 16 corridas · 13 escenarios.
> Precedencia: 0/5 con orden del jugador obedecieron la directiva de fuerza (debe ser 0); 5/5 del resto la recibieron
> Precedencia medida al terminar la pelea, antes de +7 s

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| mirror-melee-2 | 1 | 100 % ± 0 | 0 % ± 0 | 1.0 ± 0.0 | 0.0 ± 0.0 | 15 ± 0 | 48 ± 0 | 38 ± 0 | 0 % ± 0 | 4.6 ± 0.0 | 2.6 ± 0.0 | 0 |
| mirror-melee-5 | 1 | 100 % ± 0 | 0 % ± 0 | 2.0 ± 0.0 | 0.0 ± 0.0 | 17 ± 0 | 120 ± 0 | 110 ± 0 | 0 % ± 0 | 3.4 ± 0.0 | 2.8 ± 0.0 | 0 |
| rank3v0-melee-5 | 1 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 3.0 ± 0.0 | 14 ± 0 | 82 ± 0 | 120 ± 0 | 0 % ± 0 | 4.4 ± 0.0 | 4.0 ± 0.0 | 0 |
| rank3v0-archer-5 | 1 | 100 % ± 0 | 0 % ± 0 | 3.0 ± 0.0 | 0.0 ± 0.0 | 16 ± 0 | 114 ± 0 | 88 ± 0 | 75 % ± 0 | 42.1 ± 0.0 | 7.0 ± 0.0 | 0 |
| A | 1 | 100 % ± 0 | 0 % ± 0 | 20.0 ± 0.0 | 0.0 ± 0.0 | 13 ± 0 | 480 ± 0 | 58 ± 0 | 0 % ± 0 | 5.6 ± 0.0 | 8.6 ± 0.0 | 0 |
| C | 1 | 100 % ± 0 | 0 % ± 0 | 20.0 ± 0.0 | 0.0 ± 0.0 | 6 ± 0 | 474 ± 0 | 0 ± 0 | 89 % ± 0 | 14.1 ± 0.0 | 7.4 ± 0.0 | 0 |
| zombie-5 | 1 | 100 % ± 0 | 0 % ± 0 | 5.0 ± 0.0 | 0.0 ± 0.0 | 9 ± 0 | 120 ± 0 | 5 ± 0 | 0 % ± 0 | 3.1 ± 0.0 | 3.8 ± 0.0 | 0 |
| skeleton-5 | 1 | 100 % ± 0 | 0 % ± 0 | 5.0 ± 0.0 | 0.0 ± 0.0 | 5 ± 0 | 122 ± 0 | 3 ± 0 | 85 % ± 0 | 20.0 ± 0.0 | 2.8 ± 0.0 | 0 |
| mirror-mounted-5 | 1 | 100 % ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 0.0 ± 0.0 | 66 ± 0 | 130 ± 0 | 91 ± 0 | 0 % ± 0 | 9.0 ± 0.0 | 5.5 ± 0.0 | 0 |
| precedence-player-vs-force | 1 | 100 % ± 0 | 0 % ± 0 | 10.0 ± 0.0 | 0.0 ± 0.0 | 11 ± 0 | 96 ± 0 | 0 ± 0 | 0 % ± 0 | 12.1 ± 0.0 | 5.0 ± 0.0 | 0 |
| picture-live-cover | 1 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 6.0 ± 0.0 | 18 ± 0 | 183 ± 0 | 240 ± 0 | 91 % ± 0 | 20.2 ± 0.0 | 6.7 ± 0.0 | 0 |
| rank5-core-live-5 | 1 | 100 % ± 0 | 0 % ± 0 | 5.0 ± 0.0 | 0.0 ± 0.0 | 9 ± 0 | 120 ± 0 | 5 ± 0 | 0 % ± 0 | 3.8 ± 0.0 | 3.2 ± 0.0 | 0 |
| no-pingpong-archer-8 | 1 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 6.0 ± 0.0 | 15 ± 0 | 142 ± 0 | 183 ± 0 | 81 % ± 0 | 39.1 ± 0.0 | 3.6 ± 0.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- mirror-melee-2 semilla 5760: sprint → blue (1/0 vivos), normal → blue (1/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓
- precedence-player-vs-force: precedencia correcta en 100 % ± 0 de las corridas

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 10 de 10 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- mirror-melee-2: enemy:mob=1
- mirror-melee-5: enemy:mob=3
- rank3v0-melee-5: enemy:mob=5
- rank3v0-archer-5: enemy:arrow=2
- mirror-mounted-5: enemy:mob=1
- picture-live-cover: enemy:arrow=10
- no-pingpong-archer-8: enemy:arrow=8

## Motivos de decisión (cambios registrados): COUNTERATTACK 1, COVER_AVAILABLE 3, ENGAGE 238, LOW_HEALTH_RETREAT 176, MORALE_SHAKEN 70, MORALE_WAVERING 38, NONE 66, OUT_OF_RANGE 12, REFUSE_ATTACK 32, ROUTED_FLEE 11, SEEK_ENEMY 50, SHOOT_AND_MOVE 8, TARGET_PRIORITY 50, TOO_CLOSE 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: mirror-archer-5 - 2 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
