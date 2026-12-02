# Simulación Rally - lote 20261202-130236-t350-culatazo

Preset `t350-culatazo` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t350-v16-base | 30 | 60 % ± 9 | 40 % ± 9 | 2.3 ± 0.4 | 1.4 ± 0.4 | 14 ± 0 | 352 ± 8 | 158 ± 8 | 0 % ± 0 | 8.4 ± 0.2 | 4.3 ± 0.2 | 0 |
| t350-v16-butt | 30 | 73 % ± 8 | 27 % ± 8 | 2.7 ± 0.4 | 1.2 ± 0.4 | 13 ± 0 | 359 ± 9 | 142 ± 9 | 0 % ± 0 | 8.5 ± 0.3 | 3.8 ± 0.1 | 0 |
| t350-v24-base | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 12.8 ± 0.3 | 11 ± 0 | 276 ± 6 | 200 ± 1 | 0 % ± 0 | 8.1 ± 0.1 | 3.9 ± 0.1 | 0 |
| t350-v24-butt | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 12.6 ± 0.3 | 10 ± 0 | 283 ± 8 | 199 ± 1 | 0 % ± 0 | 8.4 ± 0.1 | 4.1 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t350-v16-base semilla 35700: sprint → blue (6/0 vivos), normal → blue (4/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 40 de 40 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t350-v16-base: enemy:mob=160 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.decimated=2 enemy:scguns.bullet.eliminated=5 enemy:scguns.bullet.executed=3 enemy:scguns.bullet.killed=1
- t350-v16-butt: enemy:mob=155 enemy:scguns.bullet.annihilated=1 enemy:scguns.bullet.executed=1 enemy:scguns.bullet.killed=1
- t350-v24-base: enemy:mob=234 enemy:scguns.bullet.annihilated=2 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.eliminated=1 enemy:scguns.bullet.killed=2
- t350-v24-butt: enemy:mob=234 enemy:scguns.bullet.decimated=1 enemy:scguns.bullet.eliminated=4 enemy:scguns.bullet.killed=1

## Motivos de decisión (cambios registrados): ENGAGE 1099, LOW_HEALTH_RETREAT 105, SEEK_ENEMY 21, TOO_CLOSE 862

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
