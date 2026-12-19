# Simulación Rally - lote 20261219-031244-reg-olas

Preset `reg-olas` · velocidad `sprint` · 42 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t8-waves-mixta-linea-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 260 ± 1 | 2239 ± 20 | 54 ± 4 | 85 % ± 1 | 11.8 ± 0.2 | 12.4 ± 0.3 | 0 |
| t8-waves-mixta-arco-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 236 ± 1 | 2395 ± 4 | 50 ± 2 | 83 % ± 1 | 15.2 ± 0.2 | 13.8 ± 0.6 | 0 |
| t8-waves-mixta-escudo-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 515 ± 17 | 1639 ± 20 | 141 ± 8 | 0 % ± 0 | 16.5 ± 0.6 | 17.3 ± 0.9 | 1 |
| t16-moral-linea-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 336 ± 5 | 4422 ± 77 | 156 ± 9 | 87 % ± 1 | 13.3 ± 0.4 | 14.0 ± 0.4 | 0 |
| t16-moral-r0-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 331 ± 3 | 4440 ± 51 | 152 ± 8 | 88 % ± 0 | 12.3 ± 0.1 | 12.8 ± 0.1 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t8-waves-mixta-linea-comida-base semilla 82700: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 40 de 40 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t16-moral-linea-nueva: enemy:explosion.player=1

## Motivos de decisión (cambios registrados): COUNTERATTACK 1, ENGAGE 4123, LOW_HEALTH_RETREAT 31, MORALE_SHAKEN 424, MORALE_WAVERING 40, NONE 3139, OUT_OF_RANGE 50, RALLIED 8, REFUSE_ATTACK 7, ROUTED_FLEE 12, SEEK_ENEMY 983, STUCK 8, TOO_CLOSE 103

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t8-waves-mixta-escudo-comida-base - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
