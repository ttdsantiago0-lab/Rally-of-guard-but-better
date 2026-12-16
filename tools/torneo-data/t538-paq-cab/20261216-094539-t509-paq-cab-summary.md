# Simulación Rally - lote 20261216-094539-t509-paq-cab

Preset `t509-paq-cab` · velocidad `sprint` · 62 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t509-paq-cab-def | 30 | 100 % ± 0 | 0 % ± 0 | 4.3 ± 0.2 | 0.0 ± 0.0 | 39 ± 2 | 531 ± 20 | 99 ± 4 | 59 % ± 1 | 39.8 ± 0.7 | 19.2 ± 0.8 | 1 |
| t509-paq-cab-paq | 30 | 97 % ± 3 | 3 % ± 3 | 4.7 ± 0.3 | 0.7 ± 0.7 | 37 ± 2 | 516 ± 24 | 96 ± 6 | 61 % ± 1 | 37.7 ± 0.7 | 17.9 ± 1.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t509-paq-cab-def semilla 74100: sprint → blue (3/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 59 de 59 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t509-paq-cab-def: enemy:scguns.bullet.annihilated=20 enemy:scguns.bullet.decimated=22 enemy:scguns.bullet.eliminated=27 enemy:scguns.bullet.executed=21 enemy:scguns.bullet.killed=22
- t509-paq-cab-paq: enemy:scguns.bullet.annihilated=19 enemy:scguns.bullet.decimated=20 enemy:scguns.bullet.eliminated=12 enemy:scguns.bullet.executed=17 enemy:scguns.bullet.killed=30

## Motivos de decisión (cambios registrados): ENGAGE 950, FORMATION_HOLD 80, LOW_HEALTH_RETREAT 87, NONE 82, OUT_OF_RANGE 726, SEEK_ENEMY 40

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t509-paq-cab-def - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
