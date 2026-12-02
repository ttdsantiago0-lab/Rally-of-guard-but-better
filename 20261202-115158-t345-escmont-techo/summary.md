# Simulación Rally - lote 20261202-115158-t345-escmont-techo

Preset `t345-escmont-techo` · velocidad `sprint` · 185 corridas · 6 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t345-p112-cab | 30 | 100 % ± 0 | 0 % ± 0 | 4.6 ± 0.2 | 0.0 ± 0.0 | 36 ± 2 | 466 ± 16 | 94 ± 4 | 56 % ± 1 | 38.9 ± 0.7 | 17.3 ± 0.9 | 1 |
| t345-p112-escmont | 30 | 100 % ± 0 | 0 % ± 0 | 4.2 ± 0.2 | 0.0 ± 0.0 | 37 ± 2 | 535 ± 20 | 110 ± 5 | 62 % ± 1 | 38.5 ± 0.6 | 16.0 ± 0.8 | 0 |
| t345-p144-cab | 29 | 91 % ± 5 | 9 % ± 5 | 3.2 ± 0.2 | 1.4 ± 1.0 | 59 ± 5 | 698 ± 28 | 130 ± 6 | 61 % ± 1 | 41.8 ± 0.6 | 20.0 ± 2.0 | 4 |
| t345-p144-escmont | 30 | 87 % ± 6 | 13 % ± 6 | 2.8 ± 0.3 | 1.9 ± 1.0 | 52 ± 3 | 686 ± 28 | 151 ± 9 | 64 % ± 1 | 40.9 ± 0.7 | 17.3 ± 1.2 | 0 |
| t345-v48-pie | 30 | 100 % ± 0 | 0 % ± 0 | 3.5 ± 0.1 | 0.0 ± 0.0 | 54 ± 2 | 1238 ± 10 | 122 ± 3 | 85 % ± 2 | 20.8 ± 1.6 | 24.7 ± 1.4 | 0 |
| t345-v48-escmont | 30 | 100 % ± 0 | 0 % ± 0 | 3.2 ± 0.1 | 0.0 ± 0.0 | 58 ± 2 | 1231 ± 12 | 133 ± 3 | 82 % ± 1 | 20.8 ± 1.3 | 23.2 ± 1.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t345-p112-cab semilla 35100: sprint → blue (4/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 173 de 173 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t345-p112-cab: enemy:scguns.bullet.annihilated=31 enemy:scguns.bullet.decimated=22 enemy:scguns.bullet.eliminated=17 enemy:scguns.bullet.executed=13 enemy:scguns.bullet.killed=19
- t345-p112-escmont: enemy:scguns.bullet.annihilated=25 enemy:scguns.bullet.decimated=29 enemy:scguns.bullet.eliminated=20 enemy:scguns.bullet.executed=15 enemy:scguns.bullet.killed=26
- t345-p144-cab: enemy:scguns.bullet.annihilated=24 enemy:scguns.bullet.decimated=32 enemy:scguns.bullet.eliminated=25 enemy:scguns.bullet.executed=24 enemy:scguns.bullet.killed=33
- t345-p144-escmont: enemy:scguns.bullet.annihilated=25 enemy:scguns.bullet.decimated=36 enemy:scguns.bullet.eliminated=36 enemy:scguns.bullet.executed=33 enemy:scguns.bullet.killed=27
- t345-v48-pie: enemy:mob=131 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.killed=3
- t345-v48-escmont: enemy:mob=141 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=1

## Motivos de decisión (cambios registrados): ENGAGE 3283, FORMATION_HOLD 189, LOW_HEALTH_RETREAT 246, NONE 219, OUT_OF_RANGE 2319, SEEK_ENEMY 97, TOO_CLOSE 79

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t345-p144-cab - 4 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t345-p112-cab - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
