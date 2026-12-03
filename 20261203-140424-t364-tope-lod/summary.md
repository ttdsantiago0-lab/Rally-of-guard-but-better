# Simulación Rally - lote 20261203-140424-t364-tope-lod

Preset `t364-tope-lod` · velocidad `sprint` · 62 corridas · 0 escenarios.

| Escenario | n | Victoria azul | Victoria rojo | Superv. azul | Superv. rojo | Tiempo (s) | Daño azul | Daño rojo | Precisión azul | Dist. | Cohesión | Sin contacto |
|---|---|---|---|---|---|---|---|---|---|---|---|---|

## Espejo (control: debe dar ≈50 %)

## Control de velocidad (misma semilla a velocidad normal)
- t364-550-lod2 semilla 37100: sprint → draw (163/169 vivos), normal → draw (231/258 vivos)
- t364-550-lod2 semilla 44877: sprint → draw (240/203 vivos), normal → draw (222/229 vivos)

## Jerarquía de órdenes
- Reglas con histéresis (39↔41 %, entrada 40 %, salida 20 %): 1 activación, 0 desactivaciones -> sin alternancia ✓

## Alarma anti-inflado: puntería y alcance (decisiones C1/C2, sin cambiar)
- Alcance por rango +15 % (tope +75 %, R5 = +75 %); dispersión −12 % por rango (suelo 30 %, R5 = 40 %); maestría: cada efecto ≤ 50 % (desde rango 0)

## Motivos de decisión (cambios registrados): COUNTERATTACK 12, ENGAGE 134339, LOW_HEALTH_RETREAT 37070, MORALE_SHAKEN 53312, MORALE_WAVERING 29572, NONE 21776, ORDER_OVERRIDE 28454, OUT_OF_RANGE 49939, RALLIED 52, REFUSE_ATTACK 14130, ROUTED_FLEE 37188, SEEK_ENEMY 9729, STUCK 96, TOO_CLOSE 161, UNIT_BROKEN 10949

## Qué aprendimos
- Sin diferencias significativas con el lote anterior y ninguna improvisación candidata.

## Hallazgos
- SIN ENFRENTAMIENTO: t364-550-lod2 - 20 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t364-600-lod2 - 20 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
- SIN ENFRENTAMIENTO: t364-600-ctl - 20 corrida(s) sin daño entre bandos (excluidas de las tasas; revisar hostilidad/objetivos)
