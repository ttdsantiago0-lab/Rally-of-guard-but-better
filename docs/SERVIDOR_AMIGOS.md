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

## Mod nuevo: muñeco de práctica
- **`dummmmmmy-1.21-2.0.12-neoforge.jar`** (MmmMmmMmmMmm, Modrinth), en el servidor y en los cuatro clientes. **No la 2.1.2:** pide un
  Moonlight más nuevo que el del paquete (2.29.33). Sirve para `/entrenar`; sin él, los guardias entrenan con soportes de armadura.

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
- **Distant Horizons en los clientes (probado el 31-dic con Rally y 99 mods, versión 3.3.3):** carga, entra al mundo y se juega. Avisa de tres
  cosas: pide **4 GB o más** para Minecraft, recomienda el recolector **ZGC** (argumento de Java `-XX:+UseZGC`) y pide ajustar Alex's Caves
  para que se dibuje bien el fondo (en `config/alexscaves-client.toml`, probar `biome_sky_fog_overrides = false`). Mientras dibuja el terreno
  lejano por primera vez ocupa un núcleo entero.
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

### Lo nuevo del 31-dic por la tarde (30 minutos más)
14. **Planificador fácil:** fabricar el Mapa de Batalla (mapa, 4 papeles y 4 palos), clic derecho. "Formar mi ejército", elegir uno de los seis
    planes, clic en el mapa y "¡Adelante!". "Avanzado" abre el planificador de siempre.
15. **Magos:** un guardia con libro de Ars Nouveau; al subir a rango 1 elige escuela (panel, Roles). A rango 2 y 3 gana hechizos de área.
16. **Entrenar:** muñecos o soportes de armadura cerca y `/entrenar`. Lleva hasta rango 1, no más.
17. **Coliseo grande:** `/obra coliseo` (113 x 97; hace falta un llano), o `/obra coliseo chico`. Los aldeanos cercanos van a la grada y apuestan.
18. **Aldea y muralla:** `/obra aldea`, `/obra casa <tipo>` y `/obra muralla` (se pide dos veces). Una de cada tres aldeas que nadie ha visto ya trae muralla.
19. **Torreta, radar y artillero:** ingeniero, `/ingeniero torreta` y `/ingeniero radar`. Un guardia con el atacador sirve la pieza.
20. **Piratas y abordaje** (operador): `/faccion aparecer piratas` en el mar; con guardias en el barco propio, `/abordar` al de ellos.
21. **Facciones vestidas** (operador): `/faccion aparecer fortaleza`. El jefe con menos del 60 % de vida llama a su bestia.
22. **Prisioneros:** 3 de cada 10 enemigos vencidos en guerra quedan presos. Mercado, pestaña Prisioneros, o panel, Guerra.
23. **Asesinar** (los dos conectados y en guerra): `/mision asesinar <jugador>`, 5 de Tributo.
24. **Silla de dos plazas** para dragones de Ice and Fire: clic derecho con la silla en el dragón propio y domado. Sube primero el dueño y el otro
    jugador hace clic con la mano vacía. Agachado + clic, el dueño sube o baja a uno de sus guardias, que dispara desde atrás.
25. **Se busca:** en el mercado, la cabeza de cada jefe de banda paga Tributo al primero que llegue; "Rastro" dice dónde está.
    `/recompensa poner <jugador> <tributo>` pone precio a un amigo: se cobra solo si cae en guerra.
26. **Radar y torretas de Create:** radar encendido, controlador de red y torreta con sus controladores de apuntado. El ingeniero junto al
    controlador y `/ingeniero operar`. Ojo: los autocañones cargan **cartuchos completos** (`autocannon_cartridge`), no balas sueltas.
27. **Trabuquete:** ingeniero de rango 2 (o con los planos), `/ingeniero trabuquete`: de 26 a 120 bloques. Piedra o TNT en un cofre al lado.
28. **Cuadrilla:** `/obra aldea` con dos o más ingenieros cerca y sin seguirte: se suman solos y aprenden. El ingeniero llega a rango 2
    peleando; de ahí en adelante solo construyendo. Coliseo grande: rango 3, o rango 2 con los planos.
29. **Mapa de guerra:** 8 tablones alrededor de un Mapa de Batalla dan 6 hojas. Pegarlas en una pared, mesa o piso. Clic abre el
    planificador en ese punto; agachado + clic cambia la escala.

**Anotar** lo que se vea raro con la hora: el registro del servidor (`logs/latest.log`) lo explica casi siempre.

### Lo nuevo de la noche del 1-ene (40 minutos más; cada paso va suelto)
30. **Técnicas:** un guardia de rango 2 o más, con práctica en su arma, las hace solo en combate: descarga de flechas, tiro que atraviesa,
    remolino, puñalada, golpe que quiebra el suelo. El nombre le sale encima.
31. **Armas especiales:** dale a un guardia un arma con poder de Cataclysm, Ice and Fire, Alex's Caves o Alex's Mobs. La usa solo, no hiere a
    los tuyos ni rompe bloques. La lista está en `config/rallyguard-common.toml`, `weaponArts`.
32. **Botín:** al acabar una pelea se reparten lo que dejaron los caídos, se ponen lo mejor y llevan el resto a los cofres del cuartel.
    Un cofre llamado "privado" no lo toca nadie.
33. **Lealtad:** `/lealtad` la muestra; `/lealtad premiar` la sube. Sin paga baja; por debajo de 15 se pueden ir, pasarse al enemigo o
    fundar una banda. Solo con el dueño conectado.
34. **Diplomacia:** `/faccion fama`, `/faccion regalo <tributo> <banda>`, `/faccion pacto <banda>`, `/faccion rehen <banda>` (queda allá un
    guardia tuyo y el pacto sale más barato). Si matas a un jefe, alguien de su sangre puede volver a cobrarlo.
35. **Espía y mensajero:** `/espia ver <jugador o banda>`, `/espia sobornar <jugador>` (10 de Tributo, solo en guerra y con el otro
    conectado), `/mensajero <escuadra>`.
36. **Hipogrifo o anfíptero** de Ice and Fire, domado y con montura: monta a un guardia y dale un enemigo. El arquero da vueltas arriba; el de
    espada baja en picada.
37. **Trenes y naves de Create:** sube guardias a los asientos con agacharse + G sobre uno o `/abordo`; `/abordo bajar` (en el aire, con
    paracaídas). Disparan desde ahí.
38. **Mar (Small Ships):** con guardias a bordo y balas de cañón en la bodega, disparan los cañones. `/timonel seguir|ir|quieto` da el timón a
    un guardia. El **arpón** (3 de hierro, un palo y una cadena) engancha un barco a 30 bloques y lo acerca.
39. **Página Obras del planificador:** dibuja en el mapa casas, aldea, mercado, coliseo y una muralla trazada punto a punto, con altura y
    puertas. La cuadrilla va hasta allá a construirla.
40. **Aldeas que crecen:** con cuartel y tres guardias o más, cada tantas mañanas levantan otra casa y llega alguien. Un asalto las atrasa.
41. **Caravana fija:** `/caravana ruta <tributo> <mercado > mercado>` va y viene sola; `/caravana parar`.
42. **Nether y End:** el pueblo de la Ceniza tiene campamentos en el Nether. El del Vacío se instala en el End unos días después de que alguien
    llegue y muera el dragón; luego visita de vez en cuando a quien lo despertó. Para verlos ya, con permisos: `/faccion aparecer ceniza` o
    `/faccion aparecer vacio`, estando en esa dimensión.
43. **Acémila:** un burro, mula o llama tuya con cofre y flechas dentro, y `/acemila` al lado. Va detrás del ejército; quien se queda sin
    flechas va por ellas. Todo lo de esta lista está también en el panel de campaña, con botones.

### Lo nuevo del mediodía del 1-ene (30 minutos más)
44. **Turnos en los campamentos:** cada banda reparte oficios: muralla, puerta, ronda, patrulla por fuera, artillero, patio. De noche unos
    duermen. El que te ve toca el cuerno y los demás acuden. Entrar callado, de noche y por el lado de los dormidos, sirve.
45. **Ronda propia:** guardias elegidos y `/ronda` (o `/ronda 30`): dan la vuelta al lugar donde estás. `/ronda parar`.
46. **Camas en el cuartel:** los guardias en descanso a menos de 20 bloques usan las camas libres de noche y se curan. Siempre queda alguien
    despierto.
47. **Aviso de territorio:** si entra un enemigo al cuartel (48 bloques) o a un trozo reclamado en el mapa, le llega un aviso al dueño con el lugar.
48. **Módulos y reclamos:** planificador, página Obras: casona, cuartel, capilla, torre, puestos, fuente, huerto y los de antes. Ninguno sale
    igual a otro. Rally no toca la generación de aldeas de Minecraft. En tierra reclamada por otro no se construye, y si la campana de la aldea
    está en un trozo reclamado, la aldea solo crece dentro de lo reclamado: más trozos, más casas (hasta 24).
49. **Magos con Ars Nouveau:** con un cetro, el mago lanza hechizos de Ars según su escuela y su rango: volcán, prisión de hielo, trueno,
    colmillos, curación y otros siete. No hieren a los tuyos ni rompen bloques.
50. **Rasgos raros:** los nueve que solo tenían nombre ya hacen algo (matadragones, corazón de hierro, maestro de armas, instructor, cazador de
    gigantes, rompepuertas, cebo, muro, escolta). El instructor enseña a los novatos que tenga cerca.
51. **Escudo de energía (ShieldGrid):** ingeniero y `/ingeniero escudo` junto a un controlador, o con las piezas en un cofre al lado
    (controlador, módulo, estabilizador, generador y baterías): lo arma, le echa carbón y le da energía. Desde rango 3, mientras siga ahí y haya
    energía, se traga las bombas enemigas a 32, 48 o 64 bloques (rangos 3, 4 y 5). Cada bomba cuesta según su tamaño: TNT 25, x100 160, nuclear
    450, x2000 600, zar 1200; a rango 5 cuesta el 60 %. Un escudo de netherita con tres baterías guarda 2200: con rango 5 aguanta tres bombas zar seguidas y el ingeniero repone 17 por segundo.
    Si no alcanza, avisa y la bomba pasa.
52. **Bombas:** un ingeniero de rango 2 corre a apagar TNT enemiga encendida a 12 bloques y se queda con ella. `/ingeniero bomba`, mirando un
    bloque: pone la TNT o Lucky TNT que tenga en la mano o en un cofre, la enciende y se aleja. La explosión sí rompe el terreno.

**ShieldGrid** echaba de su escudo a los guardias del propio dueño y a los aldeanos. Con Rally entran y salen los del dueño y sus aliados, con sus
flechas y monturas. Los enemigos siguen afuera.

**Mapa que "se borra":** Xaero guarda lo explorado en una carpeta por dirección del servidor (`xaero/world-map/Multiplayer_<dirección>` y
`xaero/minimap/Multiplayer_<dirección>`). Si cambia la IP, empieza otra. No se perdió: con el juego cerrado, se copia la carpeta vieja con el
nombre de la nueva. Para que no vuelva a pasar, darle a la máquina de Azure una IP fija o un nombre DNS y entrar siempre por ese nombre.

**Explosion Overhaul:** ese mod abría cráteres hasta con las explosiones que no deben romper nada (minas, TNT del bombardero, armas
especiales). Rally ya lo evita para las suyas; las de creepers y TNT normales siguen igual.
