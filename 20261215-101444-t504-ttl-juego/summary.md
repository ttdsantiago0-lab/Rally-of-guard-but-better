# Simulación Rally - lote 20261215-101444-t504-ttl-juego

Preset `t504-ttl-juego` · velocidad `sprint` · 182 corridas · 0 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t504-400-def semilla 63100: sprint → draw (86/37 vivos), normal → draw (93/109 vivos)
- t504-400-def semilla 70877: sprint → draw (88/132 vivos), normal → draw (124/100 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Motivos de decisión (cambios registrados): ENGAGE 256840, LOW_HEALTH_RETREAT 77438, MORALE_SHAKEN 92521, MORALE_WAVERING 45244, NONE 59901, ORDER_OVERRIDE 40584, OUT_OF_RANGE 125751, RALLIED 232, REFUSE_ATTACK 22830, ROUTED_FLEE 67147, SEEK_ENEMY 13361, STUCK 48, UNIT_BROKEN 26567

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t504-400-def - 60 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t504-400-ttl20 - 60 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t504-400-ttl100 - 60 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
