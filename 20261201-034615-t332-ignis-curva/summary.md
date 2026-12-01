# Simulación Rally - lote 20261201-034615-t332-ignis-curva

Preset `t332-ignis-curva` · velocidad `sprint` · 92 corridas · 3 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t332-ignis-a4 | 30 | 93 % ± 5 | 7 % ± 5 | 2.3 ± 0.2 | 0.1 ± 0.0 | 100 ± 3 | 500 ± 7 | 101 ± 6 | 89 % ± 0 | 18.6 ± 0.2 | 14.3 ± 0.3 | 0 |
| t332-ignis-a6 | 30 | 100 % ± 0 | 0 % ± 0 | 4.4 ± 0.2 | 0.0 ± 0.0 | 87 ± 1 | 501 ± 5 | 107 ± 6 | 89 % ± 0 | 18.3 ± 0.1 | 14.6 ± 0.2 | 1 |
| t332-ignis-a8 | 30 | 100 % ± 0 | 0 % ± 0 | 6.7 ± 0.2 | 0.0 ± 0.0 | 83 ± 1 | 491 ± 3 | 114 ± 5 | 89 % ± 0 | 18.3 ± 0.1 | 14.5 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t332-ignis-a4 semilla 33400: sprint → red (0/1 vivos), normal → blue (3/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 88 de 88 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t332-ignis-a4: enemy:cataclysm.flame_strike=28 enemy:explosion.player=2 enemy:mob=19 env:onFire=1
- t332-ignis-a6: enemy:cataclysm.flame_strike=32 enemy:explosion.player=2 enemy:mob=14
- t332-ignis-a8: enemy:cataclysm.flame_strike=26 enemy:explosion.player=2 enemy:mob=9 env:fall=1 env:onFire=1

## Motivos de decisión (cambios registrados): ENGAGE 886, FORMATION_HOLD 2, LOW_HEALTH_RETREAT 253, NONE 9, OUT_OF_RANGE 21, SEEK_ENEMY 115, STUCK 6, TOO_CLOSE 225

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t332-ignis-a6 - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- t332-ignis-a4: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
