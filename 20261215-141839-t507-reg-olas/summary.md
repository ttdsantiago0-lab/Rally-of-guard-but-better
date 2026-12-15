# Simulación Rally - lote 20261215-141839-t507-reg-olas

Preset `t507-reg-olas` · velocidad `sprint` · 44 corridas · 5 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t507-paq-t8-waves-mixta-linea-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 259 ± 1 | 2225 ± 34 | 53 ± 4 | 84 % ± 1 | 12.3 ± 0.3 | 13.1 ± 0.3 | 0 |
| t507-paq-t8-waves-mixta-arco-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 237 ± 1 | 2408 ± 5 | 45 ± 1 | 81 % ± 1 | 15.4 ± 0.3 | 13.9 ± 0.5 | 0 |
| t507-paq-t8-waves-mixta-escudo-comida-base | 8 | 100 % ± 0 | 0 % ± 0 | 8.0 ± 0.0 | 0.0 ± 0.0 | 480 ± 17 | 1652 ± 19 | 145 ± 9 | 0 % ± 0 | 15.1 ± 0.8 | 16.9 ± 1.1 | 3 |
| t507-paq-t16-moral-linea-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.5 ± 0.4 | 0.0 ± 0.0 | 340 ± 7 | 4504 ± 64 | 159 ± 11 | 87 % ± 0 | 13.0 ± 0.2 | 13.6 ± 0.3 | 0 |
| t507-paq-t16-moral-r0-nueva | 8 | 100 % ± 0 | 0 % ± 0 | 7.9 ± 0.1 | 0.0 ± 0.0 | 341 ± 4 | 4522 ± 80 | 165 ± 13 | 87 % ± 1 | 13.2 ± 0.4 | 12.9 ± 0.3 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t507-paq-t8-waves-mixta-linea-comida-base semilla 66100: sprint → blue (8/0 vivos), normal → blue (8/0 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 40 de 40 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t507-paq-t16-moral-linea-nueva: enemy:explosion.player=3
- t507-paq-t16-moral-r0-nueva: enemy:explosion.player=1

## Motivos de decisión (cambios registrados): ENGAGE 4374, LOW_HEALTH_RETREAT 42, MORALE_SHAKEN 588, MORALE_WAVERING 101, NONE 3149, OUT_OF_RANGE 47, RALLIED 7, REFUSE_ATTACK 7, ROUTED_FLEE 18, SEEK_ENEMY 957, STUCK 24, TOO_CLOSE 111

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t507-paq-t8-waves-mixta-escudo-comida-base - 3 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
