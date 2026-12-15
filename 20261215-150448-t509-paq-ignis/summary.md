# Simulación Rally - lote 20261215-150448-t509-paq-ignis

Preset `t509-paq-ignis` · velocidad `sprint` · 63 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t509-paq-ignis-a6-def | 30 | 100 % ± 0 | 0 % ± 0 | 4.6 ± 0.2 | 0.0 ± 0.0 | 86 ± 2 | 496 ± 5 | 110 ± 8 | 89 % ± 0 | 18.3 ± 0.1 | 14.6 ± 0.2 | 1 |
| t509-paq-ignis-a6-paq | 30 | 100 % ± 0 | 0 % ± 0 | 4.6 ± 0.2 | 0.0 ± 0.0 | 87 ± 1 | 497 ± 4 | 106 ± 7 | 89 % ± 0 | 18.3 ± 0.1 | 14.1 ± 0.3 | 1 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t509-paq-ignis-a6-def semilla 66900: sprint → blue (6/0 vivos), normal → blue (3/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 60 de 60 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t509-paq-ignis-a6-def: enemy:cataclysm.flame_strike=25 enemy:mob=15 env:onFire=2
- t509-paq-ignis-a6-paq: enemy:cataclysm.flame_strike=24 enemy:explosion.player=1 enemy:mob=13 env:inFire=1 env:onFire=2

## Motivos de decisión (cambios registrados): ENGAGE 658, FORMATION_HOLD 3, LOW_HEALTH_RETREAT 163, NONE 9, OUT_OF_RANGE 11, SEEK_ENEMY 66, STUCK 4, TOO_CLOSE 195

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t509-paq-ignis-a6-def - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t509-paq-ignis-a6-paq - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
