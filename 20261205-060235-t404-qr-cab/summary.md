# Simulación Rally - lote 20261205-060235-t404-qr-cab

Preset `t404-qr-cab` · velocidad `sprint` · 125 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t404-p112-cab | 30 | 97 % ± 3 | 3 % ± 3 | 4.1 ± 0.2 | 0.1 ± 0.1 | 40 ± 2 | 536 ± 27 | 102 ± 5 | 59 % ± 1 | 39.6 ± 0.6 | 18.4 ± 1.2 | 0 |
| t404-p112-cab-off | 30 | 100 % ± 0 | 0 % ± 0 | 4.5 ± 0.2 | 0.0 ± 0.0 | 37 ± 1 | 496 ± 21 | 94 ± 2 | 59 % ± 1 | 39.7 ± 0.7 | 16.7 ± 0.9 | 1 |
| t404-p144-cab | 30 | 93 % ± 5 | 7 % ± 5 | 3.1 ± 0.2 | 1.4 ± 1.0 | 58 ± 3 | 782 ± 30 | 133 ± 6 | 66 % ± 1 | 42.2 ± 0.5 | 17.2 ± 1.6 | 0 |
| t404-p144-cab-off | 30 | 90 % ± 6 | 10 % ± 6 | 3.1 ± 0.2 | 2.4 ± 1.4 | 49 ± 2 | 670 ± 27 | 134 ± 7 | 64 % ± 2 | 41.0 ± 0.4 | 14.9 ± 1.5 | 3 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t404-p112-cab semilla 42200: sprint → blue (3/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 114 de 114 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t404-p112-cab: enemy:scguns.bullet.annihilated=25 enemy:scguns.bullet.decimated=22 enemy:scguns.bullet.eliminated=21 enemy:scguns.bullet.executed=24 enemy:scguns.bullet.killed=24
- t404-p112-cab-off: enemy:scguns.bullet.annihilated=24 enemy:scguns.bullet.decimated=25 enemy:scguns.bullet.eliminated=25 enemy:scguns.bullet.executed=15 enemy:scguns.bullet.killed=15
- t404-p144-cab: enemy:scguns.bullet.annihilated=31 enemy:scguns.bullet.decimated=38 enemy:scguns.bullet.eliminated=23 enemy:scguns.bullet.executed=25 enemy:scguns.bullet.killed=29
- t404-p144-cab-off: enemy:scguns.bullet.annihilated=31 enemy:scguns.bullet.decimated=28 enemy:scguns.bullet.eliminated=24 enemy:scguns.bullet.executed=31 enemy:scguns.bullet.killed=32

## Motivos de decisión (cambios registrados): ENGAGE 2361, FORMATION_HOLD 141, LOW_HEALTH_RETREAT 195, NONE 180, OUT_OF_RANGE 1847, SEEK_ENEMY 66, STUCK 2

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t404-p144-cab-off - 3 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t404-p112-cab-off - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
