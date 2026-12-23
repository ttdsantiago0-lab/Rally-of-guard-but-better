# Simulación Rally - lote 20261223-033612-reg-olas

Preset `reg-olas` · velocidad `sprint` · 42 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t8-waves-mixta-linea-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 260 ± 1 | 2203 ± 30 | 50 ± 5 | 85 % ± 1 | 12.6 ± 0.2 | 12.8 ± 0.2 | 0 |
| t8-waves-mixta-arco-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 236 ± 0 | 2402 ± 7 | 52 ± 3 | 83 % ± 0 | 14.9 ± 0.2 | 12.8 ± 0.6 | 0 |
| t8-waves-mixta-escudo-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 538 ± 20 | 1648 ± 21 | 157 ± 7 | 0 % ± 0 | 15.8 ± 0.8 | 15.7 ± 0.9 | 1 |
| t16-moral-linea-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.4 ± 0.2 | 0.0 ± 0.0 | 336 ± 4 | 4507 ± 83 | 166 ± 16 | 88 % ± 1 | 13.0 ± 0.4 | 13.1 ± 0.2 | 0 |
| t16-moral-r0-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.8 ± 0.2 | 0.0 ± 0.0 | 342 ± 6 | 4568 ± 38 | 135 ± 8 | 86 % ± 1 | 12.7 ± 0.4 | 12.1 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t8-waves-mixta-linea-comida-base semilla 90700: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 40 de 40 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t16-moral-linea-nueva: enemy:explosion.player=3 enemy:mob=1
- t16-moral-r0-nueva: enemy:explosion.player=2

## Motivos de decisión (cambios registrados): ENGAGE 4021, LOW_HEALTH_RETREAT 22, MORALE_SHAKEN 278, MORALE_WAVERING 35, NONE 3124, OUT_OF_RANGE 56, RALLIED 3, REFUSE_ATTACK 5, ROUTED_FLEE 3, SEEK_ENEMY 970, STUCK 15, TOO_CLOSE 106

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t8-waves-mixta-escudo-comida-base - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
