# Simulación Rally - lote 20261219-033718-t332-ignis-curva

Preset `t332-ignis-curva` · velocidad `sprint` · 93 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t332-ignis-a4 | 30 | 93 % ± 5 | 7 % ± 5 | 2.5 ± 0.2 | 0.1 ± 0.0 | 97 ± 3 | 505 ± 5 | 96 ± 6 | 89 % ± 0 | 18.5 ± 0.3 | 15.2 ± 0.4 | 1 |
| t332-ignis-a6 | 30 | 100 % ± 0 | 0 % ± 0 | 4.8 ± 0.2 | 0.0 ± 0.0 | 86 ± 1 | 492 ± 4 | 105 ± 6 | 89 % ± 0 | 18.4 ± 0.1 | 14.5 ± 0.2 | 0 |
| t332-ignis-a8 | 30 | 100 % ± 0 | 0 % ± 0 | 6.2 ± 0.2 | 0.0 ± 0.0 | 82 ± 1 | 489 ± 3 | 124 ± 6 | 90 % ± 0 | 18.1 ± 0.1 | 13.9 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t332-ignis-a4 semilla 65300: sprint → blue (4/0 vivos), normal → draw (3/1 vivos)
- t332-ignis-a4 semilla 73077: sprint → ? (0/0 vivos), normal → blue (2/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 88 de 88 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t332-ignis-a4: enemy:cataclysm.flame_strike=25 enemy:explosion.player=2 enemy:mob=16 env:inFire=1 env:onFire=2
- t332-ignis-a6: enemy:cataclysm.flame_strike=28 enemy:mob=7 env:onFire=2
- t332-ignis-a8: enemy:cataclysm.flame_strike=39 enemy:explosion.player=1 enemy:mob=14 env:onFire=1

## Motivos de decisión (cambios registrados): ENGAGE 928, FORMATION_HOLD 3, LOW_HEALTH_RETREAT 273, NONE 6, OUT_OF_RANGE 37, SEEK_ENEMY 108, STUCK 39, TOO_CLOSE 240

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t332-ignis-a4 - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- t332-ignis-a4: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
