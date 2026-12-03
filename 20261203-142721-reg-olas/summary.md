# Simulación Rally - lote 20261203-142721-reg-olas

Preset `reg-olas` · velocidad `sprint` · 46 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t8-waves-mixta-linea-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 264 ± 2 | 2201 ± 19 | 52 ± 4 | 85 % ± 1 | 12.5 ± 0.2 | 13.1 ± 0.2 | 0 |
| t8-waves-mixta-arco-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 245 ± 2 | 2389 ± 11 | 49 ± 3 | 84 % ± 0 | 15.3 ± 0.3 | 12.9 ± 0.5 | 0 |
| t8-waves-mixta-escudo-comida-base | 5 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 498 ± 23 | 1620 ± 15 | 146 ± 10 | 0 % ± 0 | 16.5 ± 1.7 | 16.0 ± 1.3 | 8 |
| t16-moral-linea-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 338 ± 3 | 4382 ± 60 | 166 ± 12 | 87 % ± 1 | 13.0 ± 0.3 | 13.1 ± 0.4 | 0 |
| t16-moral-r0-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.8 ± 0.2 | 0.0 ± 0.0 | 351 ± 10 | 4432 ± 78 | 160 ± 9 | 88 % ± 1 | 13.2 ± 0.7 | 12.9 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t8-waves-mixta-linea-comida-base semilla 37700: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 37 de 37 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t16-moral-r0-nueva: enemy:explosion.player=1

## Motivos de decisión (cambios registrados): COUNTERATTACK 1, ENGAGE 3995, LOW_HEALTH_RETREAT 30, MORALE_SHAKEN 330, MORALE_WAVERING 36, NONE 3049, OUT_OF_RANGE 65, RALLIED 3, REFUSE_ATTACK 7, ROUTED_FLEE 10, SEEK_ENEMY 992, STUCK 10, TOO_CLOSE 101

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t8-waves-mixta-escudo-comida-base - 8 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
