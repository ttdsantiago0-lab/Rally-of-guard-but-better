# Simulación Rally - lote 20261202-140821-reg-olas

Preset `reg-olas` · velocidad `sprint` · 42 corridas · 5 escenarios.
> Mobs ajenos retirados del campo entre corridas (tercer bando oculto): {minecraft:zombie_villager=1}

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t8-waves-mixta-linea-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 267 ± 1 | 2241 ± 8 | 54 ± 5 | 84 % ± 1 | 12.0 ± 0.2 | 12.4 ± 0.2 | 0 |
| t8-waves-mixta-arco-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 244 ± 1 | 2405 ± 5 | 52 ± 2 | 85 % ± 1 | 15.3 ± 0.3 | 13.3 ± 0.7 | 0 |
| t8-waves-mixta-escudo-comida-base | 8 | 88 % ± 13 | 13 % ± 13 | 7.0 ± 1.0 | 1.6 ± 1.6 | 471 ± 28 | 1539 ± 121 | 176 ± 25 | 0 % ± 0 | 16.8 ± 2.1 | 16.7 ± 2.0 | 1 |
| t16-moral-linea-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 340 ± 4 | 4360 ± 63 | 147 ± 10 | 86 % ± 1 | 13.4 ± 0.3 | 14.2 ± 0.3 | 0 |
| t16-moral-r0-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 344 ± 4 | 4434 ± 38 | 162 ± 7 | 86 % ± 1 | 12.9 ± 0.3 | 12.9 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t8-waves-mixta-linea-comida-base semilla 36300: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 39 de 39 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t8-waves-mixta-escudo-comida-base: enemy:explosion.player=1 enemy:mob=5

## Motivos de decisión (cambios registrados): COUNTERATTACK 2, ENGAGE 4037, LOW_HEALTH_RETREAT 25, MORALE_SHAKEN 332, MORALE_WAVERING 56, NONE 3078, OUT_OF_RANGE 79, RALLIED 6, REFUSE_ATTACK 5, ROUTED_FLEE 16, SEEK_ENEMY 926, STUCK 9, TOO_CLOSE 91

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t8-waves-mixta-escudo-comida-base - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
