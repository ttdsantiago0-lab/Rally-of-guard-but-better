# Simulación Rally - lote 20261217-045701-reg-olas

Preset `reg-olas` · velocidad `sprint` · 42 corridas · 5 escenarios.
> Mobs ajenos retirados del campo entre corridas (tercer bando oculto): {minecraft:zombie_villager=1}

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t8-waves-mixta-linea-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 258 ± 2 | 2200 ± 23 | 52 ± 5 | 84 % ± 1 | 12.1 ± 0.3 | 12.5 ± 0.4 | 0 |
| t8-waves-mixta-arco-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 237 ± 1 | 2400 ± 9 | 50 ± 4 | 82 % ± 1 | 15.6 ± 0.2 | 13.9 ± 0.3 | 0 |
| t8-waves-mixta-escudo-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 531 ± 24 | 1659 ± 19 | 142 ± 5 | 0 % ± 0 | 16.6 ± 0.7 | 17.2 ± 0.9 | 1 |
| t16-moral-linea-nueva | 8 | 88 % ± 13 | 13 % ± 13 | 7.0 ± 1.0 | 1.4 ± 1.4 | 336 ± 8 | 4392 ± 55 | 190 ± 36 | 87 % ± 1 | 12.6 ± 0.3 | 12.9 ± 0.4 | 0 |
| t16-moral-r0-nueva | 8 | 94 % ± 6 | 6 % ± 6 | 7.0 ± 1.0 | 0.0 ± 0.0 | 368 ± 31 | 4325 ± 140 | 211 ± 44 | 87 % ± 1 | 14.5 ± 1.6 | 14.3 ± 1.7 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t8-waves-mixta-linea-comida-base semilla 77700: sprint → blue (7/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 38 de 38 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t8-waves-mixta-linea-comida-base: enemy:explosion.player=1
- t16-moral-linea-nueva: enemy:explosion.player=6 enemy:mob=1
- t16-moral-r0-nueva: enemy:arrow=2 enemy:explosion.player=4 enemy:mob=1

## Motivos de decisión (cambios registrados): COUNTERATTACK 8, ENGAGE 4057, LOW_HEALTH_RETREAT 37, MORALE_SHAKEN 434, MORALE_WAVERING 80, NONE 3041, OUT_OF_RANGE 49, RALLIED 8, REFUSE_ATTACK 7, ROUTED_FLEE 27, SEEK_ENEMY 912, STUCK 12, TOO_CLOSE 116

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t8-waves-mixta-escudo-comida-base - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
