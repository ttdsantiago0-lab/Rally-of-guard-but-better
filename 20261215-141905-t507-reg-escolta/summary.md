# Simulación Rally - lote 20261215-141905-t507-reg-escolta

Preset `t507-reg-escolta` · velocidad `sprint` · 66 corridas · 8 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t507-paq-t17-escolta-zombis-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 1158 ± 4 | 0 ± 0 | 92 % ± 1 | 21.3 ± 0.3 | 6.1 ± 0.2 | 0 |
| t507-paq-t17-escolta-esqueletos-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 681 ± 7 | 8 ± 2 | 80 % ± 1 | 24.8 ± 0.3 | 3.9 ± 0.2 | 0 |
| t507-paq-t17-escolta-mezcla-linea-defender | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 65 ± 0 | 853 ± 7 | 8 ± 1 | 86 % ± 1 | 20.1 ± 0.3 | 4.6 ± 0.2 | 0 |
| t507-paq-t17-escolta-esqueletos-escudo-defender | 8 | 50 % ± 0 | 50 % ± 0 | 8.0 ± 0.0 | 5.9 ± 0.9 | 30 ± 5 | 125 ± 20 | 14 ± 4 | 0 % ± 0 | 12.7 ± 0.5 | 3.1 ± 0.2 | 0 |
| t507-paq-t19-testudo-esqueletos-escudo-testudocarga | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 73 ± 6 | 259 ± 12 | 55 ± 5 | 0 % ± 0 | 11.8 ± 0.6 | 8.5 ± 1.1 | 0 |
| t507-paq-t19-testudo-mezcla-escudo-testudocarga | 7 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 162 ± 13 | 805 ± 17 | 83 ± 4 | 0 % ± 0 | 16.7 ± 2.4 | 10.5 ± 1.5 | 2 |
| t507-paq-t20-amenaza-blaze-escudo-base-r6 | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 26 ± 1 | 144 ± 0 | 9 ± 1 | 0 % ± 0 | 8.1 ± 0.2 | 4.3 ± 0.4 | 0 |
| t507-paq-t20-amenaza-blaze-escudo-base-r10 | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 33 ± 3 | 240 ± 0 | 21 ± 3 | 0 % ± 0 | 7.7 ± 0.1 | 6.5 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t507-paq-t17-escolta-zombis-linea-defender semilla 66100: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 63 de 63 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t507-paq-t19-testudo-esqueletos-escudo-testudocarga: enemy:arrow=1
- t507-paq-t20-amenaza-blaze-escudo-base-r10: env:onFire=1

## Motivos de decisión (cambios registrados): ENGAGE 1080, FORMATION_HOLD 885, LOW_HEALTH_RETREAT 41, MORALE_SHAKEN 126, MORALE_WAVERING 24, NONE 180, OUT_OF_RANGE 7, RALLIED 1, REFUSE_ATTACK 6, ROUTED_FLEE 10, SEEK_ENEMY 870, STUCK 6, TOO_CLOSE 1

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t507-paq-t19-testudo-mezcla-escudo-testudocarga - 2 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- MUERTES QUE NO SON DEL ENEMIGO: t507-paq-t20-amenaza-blaze-escudo-base-r10 - 100 % de las bajas azules ({env:onFire=1.0})
