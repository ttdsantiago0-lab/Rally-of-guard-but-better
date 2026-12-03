# Simulación Rally - lote 20261203-145148-t369-gun-p16

Preset `t369-gun-p16` · velocidad `sprint` · 31 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t369-p16-base | 15 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 11.1 ± 0.9 | 7 ± 0 | 113 ± 20 | 189 ± 3 | 0 % ± 0 | 20.3 ± 0.3 | 3.8 ± 0.2 | 0 |
| t369-p16-own | 15 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 9.9 ± 0.8 | 7 ± 0 | 128 ± 16 | 186 ± 2 | 0 % ± 0 | 20.5 ± 0.3 | 4.0 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t369-p16-base semilla 37800: sprint → red (0/9 vivos), normal → red (0/7 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Causas de muerte del bando azul (causa:tipo=bajas)
- t369-p16-base: enemy:scguns.bullet.annihilated=30 enemy:scguns.bullet.decimated=24 enemy:scguns.bullet.eliminated=16 enemy:scguns.bullet.executed=18 enemy:scguns.bullet.killed=32
- t369-p16-own: enemy:scguns.bullet.annihilated=25 enemy:scguns.bullet.decimated=25 enemy:scguns.bullet.eliminated=29 enemy:scguns.bullet.executed=22 enemy:scguns.bullet.killed=19

## Motivos de decisión (cambios registrados): ENGAGE 246, LOW_HEALTH_RETREAT 67, SEEK_ENEMY 4

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- Ninguna expectativa incumplida ni anomalía detectada.
