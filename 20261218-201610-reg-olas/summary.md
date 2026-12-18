# Simulación Rally - lote 20261218-201610-reg-olas

Preset `reg-olas` · velocidad `sprint` · 42 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t8-waves-mixta-linea-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 258 ± 1 | 2186 ± 34 | 53 ± 4 | 85 % ± 1 | 12.3 ± 0.2 | 12.9 ± 0.3 | 0 |
| t8-waves-mixta-arco-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 237 ± 0 | 2381 ± 8 | 46 ± 2 | 82 % ± 1 | 15.0 ± 0.3 | 13.0 ± 0.5 | 0 |
| t16-moral-linea-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.8 ± 0.2 | 0.0 ± 0.0 | 338 ± 4 | 4368 ± 92 | 150 ± 14 | 85 % ± 1 | 13.6 ± 0.3 | 13.8 ± 0.4 | 0 |
| t16-moral-r0-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 346 ± 5 | 4506 ± 74 | 160 ± 9 | 86 % ± 1 | 13.2 ± 0.3 | 12.9 ± 0.3 | 0 |
| t8-waves-mixta-escudo-comida-base | 7 | 100 % ± 0 | 0 % ± 0 | 7.7 ± 0.3 | 0.0 ± 0.0 | 492 ± 17 | 1621 ± 19 | 152 ± 13 | 0 % ± 0 | 15.2 ± 1.2 | 16.1 ± 1.1 | 2 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t8-waves-mixta-linea-comida-base semilla 82100: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 39 de 39 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t16-moral-linea-nueva: enemy:explosion.player=2
- t8-waves-mixta-escudo-comida-base: enemy:explosion.player=2

## Motivos de decisión (cambios registrados): COUNTERATTACK 1, ENGAGE 3964, LOW_HEALTH_RETREAT 47, MORALE_SHAKEN 413, MORALE_WAVERING 57, NONE 2971, OUT_OF_RANGE 81, RALLIED 7, REFUSE_ATTACK 9, ROUTED_FLEE 20, SEEK_ENEMY 850, STUCK 3, TOO_CLOSE 110

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t8-waves-mixta-escudo-comida-base - 2 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
