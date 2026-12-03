# Simulación Rally - lote 20261203-140440-t366-ender-suelo

Preset `t366-ender-suelo` · velocidad `sprint` · 63 corridas · 2 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| t366-b1 | 30 | 27 % ± 8 | 73 % ± 8 | 0.3 ± 0.1 | 0.7 ± 0.1 | 94 ± 5 | 264 ± 12 | 73 ± 4 | 0 % ± 0 | 5.4 ± 0.1 | 0.0 ± 0.0 | 2 |
| t366-b2 | 30 | 80 % ± 7 | 20 % ± 7 | 1.4 ± 0.1 | 0.2 ± 0.1 | 76 ± 2 | 329 ± 4 | 92 ± 5 | 0 % ± 0 | 5.8 ± 0.2 | 2.4 ± 0.2 | 0 |

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t366-b1 semilla 37300: sprint → red (0/1 vivos), normal → red (0/1 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Comprobación global: vida/daño/velocidad iguales al aparecer y al terminar en 32 de 32 corridas ✓

## Causas de muerte del bando azul (causa:tipo=bajas)
- t366-b1: enemy:indirectMagic=21 enemy:mob=1
- t366-b2: enemy:indirectMagic=17 enemy:mob=2

## Motivos de decisión (cambios registrados): ENGAGE 209, FORMATION_HOLD 1, LOW_HEALTH_RETREAT 180, SEEK_ENEMY 41, STUCK 23

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t366-b1 - 2 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
