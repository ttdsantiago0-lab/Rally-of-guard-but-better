# Simulación Rally - lote 20261219-043921-t329-cab-dura2

Preset `t329-cab-dura2` · velocidad `sprint` · 123 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t329-p112-cab | 30 | 97 % ± 3 | 3 % ± 3 | 4.3 ± 0.3 | 0.8 ± 0.8 | 37 ± 2 | 515 ± 23 | 98 ± 6 | 60 % ± 1 | 38.0 ± 0.6 | 18.0 ± 0.9 | 0 |
| t329-p112-pie | 30 | 33 % ± 9 | 67 % ± 9 | 0.7 ± 0.2 | 18.5 ± 3.3 | 52 ± 2 | 829 ± 23 | 208 ± 6 | 79 % ± 1 | 40.1 ± 0.6 | 16.5 ± 1.7 | 0 |
| t329-p144-cab | 30 | 90 % ± 6 | 10 % ± 6 | 3.3 ± 0.2 | 3.2 ± 2.2 | 49 ± 2 | 669 ± 33 | 123 ± 7 | 63 % ± 1 | 41.2 ± 0.4 | 15.1 ± 1.1 | 2 |
| t329-p144-pie | 30 | 3 % ± 3 | 97 % ± 3 | 0.1 ± 0.1 | 39.3 ± 4.4 | 54 ± 3 | 859 ± 30 | 220 ± 5 | 83 % ± 1 | 39.6 ± 0.5 | 16.6 ± 1.5 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t329-p112-cab semilla 33100: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 67 de 67 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t329-p112-cab: enemy:scguns.bullet.annihilated=22 enemy:scguns.bullet.decimated=14 enemy:scguns.bullet.eliminated=27 enemy:scguns.bullet.executed=25 enemy:scguns.bullet.killed=22
- t329-p112-pie: enemy:scguns.bullet.annihilated=42 enemy:scguns.bullet.decimated=44 enemy:scguns.bullet.eliminated=41 enemy:scguns.bullet.executed=50 enemy:scguns.bullet.killed=41
- t329-p144-cab: enemy:scguns.bullet.annihilated=25 enemy:scguns.bullet.decimated=25 enemy:scguns.bullet.eliminated=30 enemy:scguns.bullet.executed=34 enemy:scguns.bullet.killed=26
- t329-p144-pie: enemy:scguns.bullet.annihilated=43 enemy:scguns.bullet.decimated=57 enemy:scguns.bullet.eliminated=48 enemy:scguns.bullet.executed=50 enemy:scguns.bullet.killed=38

## Motivos de decisión (cambios registrados): ENGAGE 2720, FORMATION_HOLD 85, LOW_HEALTH_RETREAT 242, NONE 168, OUT_OF_RANGE 2081, SEEK_ENEMY 39

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t329-p144-cab - 2 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
