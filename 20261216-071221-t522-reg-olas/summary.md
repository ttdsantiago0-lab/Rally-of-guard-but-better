# Simulación Rally - lote 20261216-071221-t522-reg-olas

Preset `t522-reg-olas` · velocidad `sprint` · 85 corridas · 10 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t522-r5-t8-waves-mixta-linea-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 260 ± 2 | 2186 ± 30 | 48 ± 3 | 85 % ± 1 | 13.1 ± 0.4 | 13.0 ± 0.4 | 0 |
| t522-sp-t8-waves-mixta-linea-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 262 ± 2 | 2209 ± 35 | 44 ± 3 | 84 % ± 1 | 12.9 ± 0.3 | 14.2 ± 0.2 | 0 |
| t522-r5-t8-waves-mixta-arco-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 239 ± 1 | 2393 ± 7 | 43 ± 2 | 81 % ± 1 | 16.6 ± 0.2 | 13.5 ± 0.4 | 0 |
| t522-sp-t8-waves-mixta-arco-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 241 ± 2 | 2396 ± 10 | 50 ± 2 | 83 % ± 1 | 17.1 ± 0.8 | 14.6 ± 0.8 | 0 |
| t522-r5-t8-waves-mixta-escudo-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 507 ± 21 | 1626 ± 17 | 175 ± 9 | 0 % ± 0 | 14.3 ± 1.3 | 14.2 ± 1.2 | 2 |
| t522-sp-t8-waves-mixta-escudo-comida-base | 7 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 481 ± 23 | 1663 ± 20 | 138 ± 3 | 0 % ± 0 | 14.8 ± 0.8 | 14.6 ± 1.5 | 2 |
| t522-r5-t16-moral-linea-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.5 ± 0.3 | 0.0 ± 0.0 | 410 ± 9 | 4206 ± 112 | 198 ± 7 | 80 % ± 2 | 20.7 ± 0.5 | 19.2 ± 0.8 | 1 |
| t522-sp-t16-moral-linea-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.8 ± 0.3 | 0.0 ± 0.0 | 398 ± 23 | 4163 ± 91 | 187 ± 26 | 81 % ± 2 | 19.0 ± 1.7 | 17.1 ± 1.2 | 0 |
| t522-r5-t16-moral-r0-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.1 ± 0.5 | 0.0 ± 0.0 | 436 ± 27 | 4336 ± 108 | 218 ± 31 | 81 % ± 3 | 21.5 ± 2.2 | 18.5 ± 1.7 | 0 |
| t522-sp-t16-moral-r0-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.5 ± 0.2 | 0.0 ± 0.0 | 410 ± 8 | 4233 ± 83 | 189 ± 11 | 82 % ± 1 | 19.2 ± 0.9 | 18.9 ± 1.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t522-r5-t8-waves-mixta-linea-comida-base semilla 70100: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 79 de 79 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t522-r5-t16-moral-linea-nueva: enemy:explosion.player=1 enemy:mob=2
- t522-sp-t16-moral-linea-nueva: enemy:arrow=1
- t522-r5-t16-moral-r0-nueva: enemy:explosion.player=1 enemy:mob=3
- t522-sp-t16-moral-r0-nueva: enemy:mob=2

## Motivos de decisión (cambios registrados): COUNTERATTACK 80, COVER_AVAILABLE 16, ENGAGE 15218, FOCUS_FIRE 3541, FORMATION_HOLD 226, LOW_HEALTH_RETREAT 323, MORALE_SHAKEN 82, MORALE_WAVERING 16, NONE 6432, OUTNUMBERED 3155, OUT_OF_RANGE 2198, PAIR_BOUND 3369, RALLIED 4, ROUTED_FLEE 4, SEEK_ENEMY 4156, SHOOT_AND_MOVE 1855, STUCK 59, TARGET_PRIORITY 6355, THREAT_MEMORY 111, TOO_CLOSE 159

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t522-r5-t16-moral-linea-nueva - 1 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t522-sp-t8-waves-mixta-escudo-comida-base - 2 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t522-r5-t8-waves-mixta-escudo-comida-base - 2 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
