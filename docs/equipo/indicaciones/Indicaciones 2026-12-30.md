# Indicaciones 2026-12-30 · Versión para el servidor con amigos

De David (en el chat con Claude). **Única prioridad desde que termine la parada (viernes 1-ene, 17:00 Bogotá).** La pausa y
el presupuesto 4 / 4 / 5 siguen iguales; no se adelanta nada.

> "Que me gustaría que entrara: lucha entre guardias de diferentes jugadores, que los guardias puedan utilizar todo tipo
> de armas de otros mods, y ojalá la versión más básica del tributo."

Se jugará en un servidor dedicado (Azure) con el modpack "veamos" de David. Las tres piezas forman un ciclo: **las aldeas dan
tributo, el tributo mejora al ejército y el tributo ajeno se roba.** Lo marcado *(propuesta)* lo puede cambiar David.

## 1. Guerra entre jugadores (primero)
Sale de [[D-0023 Multijugador]]: declaración como forma limpia, y libertad de atacar por la espalda.
- **Estado por pareja de jugadores:** neutral (como hoy), guerra o alianza. Se guarda con el mundo.
- **En guerra**, los guardias de los dos bandos son enemigos desde que se ven (la regla de `war:foreign`, ahora por pareja y
  en el juego). En neutral sigue la regla de hoy: responden si los atacan.
- **Aliados:** no se disparan, no se pisan las minas y no se cuentan como enemigos.
- Se declara y se propone la paz desde el Libro, y con un comando que **no exige ser operador**. Aviso a los dos jugadores.
- *(Propuesta)* La guerra solo actúa con los dos dueños conectados; clave de config para cambiarlo.
- F656 midió que la hostilidad inmediata empeora el cebo de O11 y es neutra en `m80`: se acepta, es lo que un jugador espera.
- Prueba: dos dueños en servidor dedicado: neutral no pelea, guerra pelea, alianza no pelea, paz detiene la pelea.

## 2. Armas de otros mods
Regla: **si el arma es del modpack y un guardia la tiene en la mano, no puede quedar inútil.**
- **Nivel A, debe quedar bien:** espadas, hachas, lanzas, dagas y mazas; arcos y ballestas; armas de Scorched Guns. Mods:
  Ice and Fire, Cataclysm, Alex's Caves, Alex's Mobs, Better End, Alloyed, Farmer's Delight, Ends Delight, Azazel, Ars
  Nouveau (arco, ballesta y espada), Quark.
- **Primero medir:** una sola corrida que ponga cada arma del modpack en un guardia contra un blanco y diga: pega / dispara /
  no hace nada. Esa lista decide el trabajo; no se adivina arma por arma.
- **Nivel B, habilidades propias:** elegir las 3–5 más vistosas de la lista (Cataclysm, Alex's Caves) y hacer que el guardia
  use su habilidad con pausa entre usos. Lo demás del nivel B pega como arma normal.
- **Fuera de esta versión:** magos de Ars Nouveau y cañones de Create.
- Los guardias eligen la mejor arma de su mochila sin perder la de maestría.

## 3. Tributo mínimo
Versión pequeña de [[D-0029 Tributo físico, diario y local]]; sin lealtad, sueldos ni carretas todavía.
- **Se gana:** cada mañana, la aldea donde tienes tu cuartel entrega Tributo físico: 1 por cada 3 aldeanos con oficio, y al
  menos 1 *(propuesta)*. Solo si hay guardias tuyos defendiéndola. Vale para aldeanos normales y de MCA.
- **Aparece** en un cofre o bloque junto al cuartel. **Cualquiera lo puede robar:** ese es el motivo de la guerra.
- **Una aldea paga a un solo dueño:** el del cuartel más antiguo que siga en pie.
- **Se gasta:** consagrar armas (ya existe) y contratar guardias con más rango *(propuesta)*.
- Se quita el aviso de "solo creativo" del ítem.

## 4. Listo para servidor
- **Arranque con el modpack completo** en servidor dedicado, sin los mods que son solo de cliente: sin caídas, y con la
  lista exacta de mods para el servidor y para los jugadores en `docs/SERVIDOR.md`.
- **Dos dueños a la vez** en la regresión; guardar, apagar, encender, y que sigan guardias, escuadras, guerras y tributo.
- **Tope de guardias por jugador** en la config; 20 por defecto en esta versión *(propuesta)*.
- **Rendimiento** con el modpack y 4 dueños de 20 guardias. Ojo con Alex's Caves y los objetos en el suelo (F204, F210, F227).
- `/rally demo`, `/rally debug` y `/rally sim` siguen siendo solo de operador.
- Guía de una página para los amigos, en español, sin tecnicismos: `docs/GUIA_AMIGOS.md`.

## Orden y cierre
Guerra → barrido de armas → tributo → servidor → habilidades del nivel B. Laboratorios de táctica en pausa. Si algo no llega,
se quita y se dice. Al terminar, issue "Versión de amigos lista" con el commit, las corridas verdes y qué quedó sin probar a
la vista. Claude lo instala con permiso de David.
