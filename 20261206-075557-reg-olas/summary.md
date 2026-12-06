# Simulación Rally - lote 20261206-075557-reg-olas

Preset `reg-olas` · velocidad `sprint` · 42 corridas · 5 escenarios.
> Mobs ajenos retirados del campo entre corridas (tercer bando oculto): {minecraft:zombie_villager=1}

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t8-waves-mixta-linea-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 260 ± 1 | 2276 ± 29 | 53 ± 6 | 86 % ± 1 | 12.4 ± 0.3 | 12.8 ± 0.4 | 0 |
| t8-waves-mixta-arco-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 236 ± 1 | 2403 ± 12 | 47 ± 3 | 82 % ± 1 | 15.0 ± 0.2 | 13.6 ± 0.5 | 0 |
| t8-waves-mixta-escudo-comida-base | 7 | 86 % ± 14 | 14 % ± 14 | 6.9 ± 1.1 | 0.9 ± 0.9 | 530 ± 17 | 1565 ± 71 | 190 ± 46 | 0 % ± 0 | 19.6 ± 1.3 | 19.3 ± 1.1 | 2 |
| t16-moral-linea-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 338 ± 3 | 4484 ± 35 | 142 ± 15 | 86 % ± 1 | 13.5 ± 0.3 | 13.7 ± 0.5 | 0 |
| t16-moral-r0-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 342 ± 3 | 4505 ± 79 | 149 ± 10 | 85 % ± 1 | 13.1 ± 0.4 | 12.7 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t8-waves-mixta-linea-comida-base semilla 50900: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 38 de 38 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t8-waves-mixta-linea-comida-base: enemy:explosion.player=1
- t8-waves-mixta-escudo-comida-base: enemy:mob=4

## Motivos de decisión (cambios registrados): COUNTERATTACK 5, ENGAGE 4049, LOW_HEALTH_RETREAT 21, MORALE_SHAKEN 398, MORALE_WAVERING 55, NONE 3103, OUT_OF_RANGE 52, RALLIED 9, REFUSE_ATTACK 4, ROUTED_FLEE 25, SEEK_ENEMY 918, STUCK 12, TOO_CLOSE 99

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t8-waves-mixta-escudo-comida-base - 2 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
