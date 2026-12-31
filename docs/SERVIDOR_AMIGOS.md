# Servidor con amigos: qué mods van dónde (30-dic-2026)

Probado en un servidor dedicado NeoForge 21.1.249 con los 130 mods de servidor del paquete "veamos (1)": arranca, crea un mundo
nuevo y pasa las autopruebas de Rally. El 31-dic se probó además: dos clientes de verdad conectados a la vez (guerra, uniformes, panel),
y un cliente normal con los 176 mods del paquete más Rally, que carga hasta el menú; con 99 de ellos (Sodium, Iris, MCA, Create,
Scorched Guns...) se entró a un mundo y se abrió el panel. **Sin probar:** el paquete entero jugando contra el servidor de Azure.
**El mismo `.jar` de Rally va en el servidor y en los cuatro clientes.**

## Al servidor van todos los `.jar` activos, menos estos 46
Visuales o de cliente: AsyncParticles, BadOptimizations, BetterAdvancements, Controlling, DetailArmorBarReconstructed, Ding,
Essential, GPUTape, ImmediatelyFast, Ixeris, MouseTweaks, Not Enough Recipe Book, ParticleEffects, Resourcify, Searchables,
Updating World Icon, betterbiomeblend, chat_heads, continuity, dynamic-fps, eatinganimation, eg-inventory-blur, emixx,
entity_model_features, entity_texture_features, entityculling, flerovium, iris, iris-flywheel-compat, lambdynamiclights,
modelfix, moreculling, notenoughanimations, polytone, reeses-sodium-options, smoothswapping, sodium, sodium-extra, sounds,
statuseffectbars, toomanyrecipeviewers, zume.

Con motivo propio:
- **ModpackUtils:** tumba el servidor al arrancar (es solo de cliente).
- **SmartBlockPlacement:** es de Fabric; el servidor lo rechaza.
- **e4mc:** abre partidas de un jugador a internet; en un servidor dedicado solo da un error.
- **geckolib 4.8.4:** está repetido; se queda la 4.9.2.

## Reglas
- **Railways Untold se queda en 1.2.2.** Con la 1.2.4.2, Infinite Railways 0.3.1 no carga.
- **Mundo nuevo**, y de prueba hasta que Rally cambie de nombre interno.
- **Pregenerar el mapa con Chunky** (ya está en el paquete) antes de invitar: generar terreno es lo más pesado; en la prueba, crear
  unos 1.000 chunks de golpe congeló el servidor más de dos minutos (máquina de 2 núcleos).
- **Entra tú solo primero** a un mundo nuevo y espera a que desaparezca la barra "Infinite Railways: ..." de arriba. Mientras planea los
  trenes el servidor se congela (en la prueba, más de un minuto) y parece que los clics no funcionan.
- **Rally ya compensa a Alex's Caves:** con 80 guardias de hierro ese mod solo se comía 20 de los 50 ms de cada tick; ahora casi nada.
- Medido con los 130 mods en una máquina lenta de 2 núcleos: 80 guardias quietos, 10 ms por tick; cuatro ejércitos de 20 en guerra, 17 ms.
- **`allow-flight=true` en `server.properties`.** Si no, Minecraft expulsa por "volar" a quien pase más de 4 s en el aire (naves, monturas).
- **Distant Horizons fuera del servidor:** sus hilos gastaron un tercio de toda la CPU en la prueba. En los clientes sigue funcionando con lo que cada uno ve.
- **Distancias:** `view-distance=8` y `simulation-distance=6`. Con cuatro jugadores separados, lo que más pesa son las criaturas (unas 1.000).
- **Arreglado dentro de Rally (31-dic, medido con cuatro jugadores simulados en un mundo normal):**
  - Alex's Caves tomaba un candado global en **cada** consulta de chunk: 13 % del tick, ahora menos del 2 %.
  - Alex's Caves revisaba 68.921 puntos por cada portal en ruinas posible: 8,5 % de la generación de mundo, ahora nada.
  - Quark desbloquea todas las recetas a quien entra por primera vez: congelaba el servidor unos 8 s por persona, ahora 0,5 s.
  - Las criaturas a más de 48 bloques de todos, sin pelear, piensan una vez cada 3 ticks (`farMobThinkEvery`; 1 = apagado).
- Memoria: la prueba corrió con 5,5 GB y sin jugadores. Con cuatro, calcular 8 GB o más.

## Guion de 20 minutos para la primera vez
1. **Entrar todos** y leer el primer mensaje: la guía va paso a paso (`/guia`). **Shift + J** abre el panel de campaña; **J**, el Libro.
2. **Contratar** dos o tres guardias en una aldea (3 esmeraldas, clic derecho). Estandarte en la mano y `/uniforme`: el ejército toma ese color.
3. **Órdenes:** mirar un bloque y G (van), G al cielo (siguen), G a un enemigo (atacan).
4. **Arena:** panel, Guerra, Crear; cada uno entra con los suyos en rojo o azul. Nadie muere y la arena presta la munición.
5. **Bandidos sin esperar días** (operador): `/faccion aparecer bandidos`, y después `/faccion asalto` cerca del cuartel.
6. **Guerra:** panel, Guerra. Vale solo con los dos conectados. Paz y alianza las tienen que aceptar los dos.
7. **Ingeniero:** pala en la mano de un guardia; panel, Obras. Con Create: un plano ubicado en el mundo, materiales en un cofre al lado.
8. **Cañón:** armar el soporte de Create Big Cannons con redstone, cofre con cargas de pólvora y proyectiles al lado, panel, Obras, cañón.

9. **Obras** (panel, Obras): en un llano, coliseo o plaza de mercado. Cada una avisa al dueño de su secreto. En la arena del coliseo, `/arena desafio`.
10. **Poderes:** elegir guardias y Alt + G. El panel, Roles, dice qué objeto hace cada rol. Báculo del Osario = nigromante.
11. **Reliquias:** cada jefe de banda lleva la de su cultura y la suelta. Para verlas ya (operador): `/faccion aparecer fortaleza`.
12. **Asedio:** ingeniero, `/ingeniero catapulta`, piedra en un cofre al lado. `/ingeniero catapulta fuego` apunta a lo que miras.
13. **Emboscada:** guardias sobre tierra y `/emboscada`; salen juntos cuando pasa un enemigo.

**Anotar** lo que se vea raro con la hora: el registro del servidor (`logs/latest.log`) lo explica casi siempre.
