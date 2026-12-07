# Simulación Rally - lote 20261207-072741-reg-olas

Preset `reg-olas` · velocidad `sprint` · 44 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t8-waves-mixta-linea-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 260 ± 1 | 2198 ± 34 | 57 ± 7 | 84 % ± 1 | 12.7 ± 0.2 | 13.5 ± 0.2 | 0 |
| t8-waves-mixta-arco-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 237 ± 1 | 2407 ± 13 | 50 ± 3 | 82 % ± 1 | 15.5 ± 0.4 | 13.2 ± 0.4 | 0 |
| t8-waves-mixta-escudo-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 505 ± 15 | 1650 ± 12 | 148 ± 6 | 0 % ± 0 | 17.7 ± 1.1 | 17.5 ± 1.0 | 3 |
| t16-moral-linea-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 339 ± 4 | 4450 ± 61 | 143 ± 12 | 85 % ± 1 | 13.6 ± 0.4 | 13.3 ± 0.2 | 0 |
| t16-moral-r0-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 329 ± 3 | 4453 ± 41 | 160 ± 10 | 88 % ± 0 | 12.0 ± 0.4 | 12.5 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t8-waves-mixta-linea-comida-base semilla 55300: sprint → blue (7/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 40 de 40 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t8-waves-mixta-linea-comida-base: enemy:explosion.player=1
- t16-moral-linea-nueva: enemy:explosion.player=1

## Motivos de decisión (cambios registrados): ENGAGE 4118, LOW_HEALTH_RETREAT 25, MORALE_SHAKEN 362, MORALE_WAVERING 40, NONE 3218, OUT_OF_RANGE 80, RALLIED 5, REFUSE_ATTACK 9, ROUTED_FLEE 6, SEEK_ENEMY 971, STUCK 12, TOO_CLOSE 85

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t8-waves-mixta-escudo-comida-base - 3 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
