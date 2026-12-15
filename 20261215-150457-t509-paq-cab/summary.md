# Simulación Rally - lote 20261215-150457-t509-paq-cab

Preset `t509-paq-cab` · velocidad `sprint` · 62 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t509-paq-cab-def | 30 | 97 % ± 3 | 3 % ± 3 | 4.5 ± 0.2 | 0.6 ± 0.6 | 34 ± 1 | 471 ± 17 | 94 ± 5 | 60 % ± 1 | 38.6 ± 0.6 | 17.2 ± 0.8 | 0 |
| t509-paq-cab-paq | 30 | 100 % ± 0 | 0 % ± 0 | 4.3 ± 0.2 | 0.0 ± 0.0 | 37 ± 1 | 511 ± 17 | 97 ± 4 | 59 % ± 1 | 39.4 ± 0.5 | 15.5 ± 0.8 | 1 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t509-paq-cab-def semilla 66900: sprint → blue (7/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 59 de 59 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t509-paq-cab-def: enemy:scguns.bullet.annihilated=13 enemy:scguns.bullet.decimated=23 enemy:scguns.bullet.eliminated=22 enemy:scguns.bullet.executed=23 enemy:scguns.bullet.killed=24
- t509-paq-cab-paq: enemy:scguns.bullet.annihilated=22 enemy:scguns.bullet.decimated=24 enemy:scguns.bullet.eliminated=24 enemy:scguns.bullet.executed=19 enemy:scguns.bullet.killed=23

## Motivos de decisión (cambios registrados): ENGAGE 899, FORMATION_HOLD 73, LOW_HEALTH_RETREAT 85, NONE 70, OUT_OF_RANGE 663, SEEK_ENEMY 33

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t509-paq-cab-paq - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
