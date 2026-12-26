# Simulación Rally - lote 20261226-063237-reg-olas

Preset `reg-olas` · velocidad `sprint` · 44 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t8-waves-mixta-linea-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 259 ± 1 | 2194 ± 27 | 52 ± 5 | 84 % ± 1 | 11.8 ± 0.2 | 12.2 ± 0.3 | 0 |
| t8-waves-mixta-arco-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 236 ± 0 | 2394 ± 9 | 54 ± 4 | 83 % ± 1 | 15.1 ± 0.3 | 13.0 ± 0.7 | 0 |
| t8-waves-mixta-escudo-comida-base | 7 | 93 % ± 7 | 7 % ± 7 | 8.0 ± 0.0 | 0.3 ± 0.3 | 548 ± 39 | 1599 ± 57 | 185 ± 29 | 0 % ± 0 | 15.9 ± 2.0 | 16.3 ± 2.3 | 4 |
| t16-moral-linea-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 334 ± 3 | 4482 ± 60 | 157 ± 12 | 87 % ± 1 | 12.9 ± 0.3 | 13.4 ± 0.2 | 0 |
| t16-moral-r0-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 332 ± 2 | 4432 ± 47 | 143 ± 6 | 86 % ± 0 | 12.9 ± 0.3 | 13.1 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t8-waves-mixta-linea-comida-base semilla 94300: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 39 de 39 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t16-moral-r0-nueva: enemy:explosion.player=1

## Motivos de decisión (cambios registrados): COUNTERATTACK 5, ENGAGE 4167, LOW_HEALTH_RETREAT 31, MORALE_SHAKEN 418, MORALE_WAVERING 65, NONE 3096, OUT_OF_RANGE 69, RALLIED 10, REFUSE_ATTACK 5, ROUTED_FLEE 36, SEEK_ENEMY 984, STUCK 40, TOO_CLOSE 102

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t8-waves-mixta-escudo-comida-base - 4 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
