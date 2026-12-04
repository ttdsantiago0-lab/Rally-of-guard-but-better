# Simulación Rally - lote 20261204-120500-t387-culata-pmid

Preset `t387-culata-pmid` · velocidad `sprint` · 121 corridas · 4 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t387-p11-base | 30 | 33 % ± 9 | 67 % ± 9 | 1.1 ± 0.4 | 3.1 ± 0.5 | 9 ± 0 | 193 ± 12 | 176 ± 4 | 0 % ± 0 | 19.0 ± 0.3 | 4.8 ± 0.3 | 0 |
| t387-p11-buttraw | 30 | 13 % ± 6 | 87 % ± 6 | 0.3 ± 0.2 | 4.1 ± 0.4 | 9 ± 0 | 174 ± 9 | 188 ± 1 | 0 % ± 0 | 18.7 ± 0.3 | 4.2 ± 0.2 | 0 |
| t387-p13-base | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 7.4 ± 0.4 | 7 ± 0 | 140 ± 9 | 190 ± 1 | 0 % ± 0 | 19.4 ± 0.2 | 4.0 ± 0.1 | 0 |
| t387-p13-buttraw | 30 | 0 % ± 0 | 100 % ± 0 | 0.0 ± 0.0 | 7.9 ± 0.5 | 7 ± 0 | 127 ± 11 | 184 ± 2 | 0 % ± 0 | 19.9 ± 0.2 | 4.0 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t387-p11-base semilla 39700: sprint → blue (3/0 vivos), normal → red (0/3 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 14 de 14 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t387-p11-base: enemy:scguns.bullet.annihilated=48 enemy:scguns.bullet.decimated=32 enemy:scguns.bullet.eliminated=46 enemy:scguns.bullet.executed=46 enemy:scguns.bullet.killed=35
- t387-p11-buttraw: enemy:scguns.bullet.annihilated=41 enemy:scguns.bullet.decimated=42 enemy:scguns.bullet.eliminated=47 enemy:scguns.bullet.executed=58 enemy:scguns.bullet.killed=42
- t387-p13-base: enemy:scguns.bullet.annihilated=49 enemy:scguns.bullet.decimated=55 enemy:scguns.bullet.eliminated=45 enemy:scguns.bullet.executed=53 enemy:scguns.bullet.killed=38
- t387-p13-buttraw: enemy:scguns.bullet.annihilated=40 enemy:scguns.bullet.decimated=53 enemy:scguns.bullet.eliminated=50 enemy:scguns.bullet.executed=55 enemy:scguns.bullet.killed=42

## Motivos de decisión (cambios registrados): ENGAGE 967, LOW_HEALTH_RETREAT 296, NONE 5, SEEK_ENEMY 25, TOO_CLOSE 3

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- t387-p11-base: el ganador cambia entre sprint y velocidad normal con la misma semilla (la IA no es determinista; si se repite en varios lotes, revisar)
