# Simulación Rally - lote 20261221-033349-quick

Preset `quick` · velocidad `sprint` · 16 corridas · 13 escenarios.
> Precedencia: 0/5 con orden del jugador obedecieron la directiva de fuerza (debe ser 0); 5/5 del resto la recibieron
> Precedencia medida al terminar la pelea, antes de +7 s

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| mirror-melee-2 | 1 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 1.0 ± 0.0 | 20 ± 0 | 43 ± 0 | 48 ± 0 | 0 % ± 0 | 5.1 ± 0.0 | 1.4 ± 0.0 | 0 |
| mirror-melee-5 | 1 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 4.0 ± 0.0 | 13 ± 0 | 72 ± 0 | 120 ± 0 | 0 % ± 0 | 4.0 ± 0.0 | 2.3 ± 0.0 | 0 |
| rank3v0-melee-5 | 1 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 3.0 ± 0.0 | 27 ± 0 | 96 ± 0 | 120 ± 0 | 0 % ± 0 | 7.4 ± 0.0 | 3.5 ± 0.0 | 0 |
| rank3v0-archer-5 | 1 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 4.0 ± 0.0 | 12 ± 0 | 84 ± 0 | 114 ± 0 | 92 % ± 0 | 27.5 ± 0.0 | 1.8 ± 0.0 | 0 |
| A | 1 | 100 % ± 0 | 0 % ± 0 | 19.0 ± 0.0 | 0.0 ± 0.0 | 13 ± 0 | 493 ± 0 | 77 ± 0 | 0 % ± 0 | 5.9 ± 0.0 | 8.3 ± 0.0 | 0 |
| C | 1 | 100 % ± 0 | 0 % ± 0 | 20.0 ± 0.0 | 0.0 ± 0.0 | 6 ± 0 | 470 ± 0 | 0 ± 0 | 91 % ± 0 | 14.8 ± 0.0 | 8.2 ± 0.0 | 0 |
| zombie-5 | 1 | 100 % ± 0 | 0 % ± 0 | 5.0 ± 0.0 | 0.0 ± 0.0 | 9 ± 0 | 120 ± 0 | 24 ± 0 | 0 % ± 0 | 3.4 ± 0.0 | 4.1 ± 0.0 | 0 |
| skeleton-5 | 1 | 100 % ± 0 | 0 % ± 0 | 5.0 ± 0.0 | 0.0 ± 0.0 | 5 ± 0 | 116 ± 0 | 6 ± 0 | 94 % ± 0 | 19.0 ± 0.0 | 2.7 ± 0.0 | 0 |
| mirror-mounted-5 | 1 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 1.0 ± 0.0 | 21 ± 0 | 115 ± 0 | 120 ± 0 | 0 % ± 0 | 3.6 ± 0.0 | 2.8 ± 0.0 | 0 |
| precedence-player-vs-force | 1 | 100 % ± 0 | 0 % ± 0 | 10.0 ± 0.0 | 0.0 ± 0.0 | 12 ± 0 | 96 ± 0 | 0 ± 0 | 0 % ± 0 | 11.7 ± 0.0 | 4.6 ± 0.0 | 0 |
| picture-live-cover | 1 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 9.0 ± 0.0 | 22 ± 0 | 152 ± 0 | 238 ± 0 | 76 % ± 0 | 28.4 ± 0.0 | 11.1 ± 0.0 | 0 |
| rank5-core-live-5 | 1 | 100 % ± 0 | 0 % ± 0 | 5.0 ± 0.0 | 0.0 ± 0.0 | 9 ± 0 | 120 ± 0 | 0 ± 0 | 0 % ± 0 | 3.6 ± 0.0 | 3.1 ± 0.0 | 0 |
| no-pingpong-archer-8 | 1 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 3.0 ± 0.0 | 14 ± 0 | 148 ± 0 | 182 ± 0 | 72 % ± 0 | 35.0 ± 0.0 | 6.2 ± 0.0 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- mirror-melee-2 semilla 61800: sprint → red (0/1 vivos), normal → red (0/2 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓
- precedence-player-vs-force: precedencia correcta en 100 % ± 0 de las corridas

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 6 de 6 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- mirror-melee-2: enemy:mob=2
- mirror-melee-5: enemy:mob=5
- rank3v0-melee-5: enemy:mob=5
- rank3v0-archer-5: enemy:arrow=5
- mirror-mounted-5: enemy:mob=5
- picture-live-cover: enemy:arrow=10
- no-pingpong-archer-8: enemy:arrow=8

## Motivos de decisión (cambios registrados): COVER_AVAILABLE 4, ENGAGE 230, FOCUS_FIRE 2, LOW_HEALTH_RETREAT 156, MORALE_SHAKEN 69, MORALE_WAVERING 33, NONE 65, OUT_OF_RANGE 28, RALLIED 2, REFUSE_ATTACK 29, ROUTED_FLEE 8, SEEK_ENEMY 42, SHOOT_AND_MOVE 15, TARGET_PRIORITY 37, THREAT_MEMORY 2

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: mirror-archer-5 - 2 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
