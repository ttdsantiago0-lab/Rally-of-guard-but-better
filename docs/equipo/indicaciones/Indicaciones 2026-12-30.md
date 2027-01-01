# Indicaciones 2026-12-30 · Versión para el servidor con amigos

De David (en el chat con Claude). **Única prioridad desde que termine la parada (viernes 1-ene, 17:00 Bogotá).** La pausa y
el presupuesto 4 / 4 / 5 siguen iguales; no se adelanta nada.

> "Que me gustaría que entrara: lucha entre guardias de diferentes jugadores, que los guardias puedan utilizar todo tipo
> de armas de otros mods, y ojalá la versión más básica del tributo."

Se jugará en un servidor dedicado (Azure) con el modpack "veamos" de David. Las tres piezas forman un ciclo: **las aldeas dan
tributo, el tributo mejora al ejército y el tributo ajeno se roba.** Lo marcado *(propuesta)* lo puede cambiar David.

## 0. YA CONSTRUIDO (30-dic, sesión de Claude con David). No rehacer: revisar, medir y pulir
Todo vive en el paquete `friends/` y en la sección `[friends]` de la config. Está probado en un servidor dedicado con 54 mods
reales del paquete de David, **sin jugadores**: falta la prueba con dos clientes y ver en pantalla lo que es visual.

| Pieza | Dónde | Cómo se usa | Falta |
|---|---|---|---|
| Guerra, paz, alianza | `WarRegistry`, `WarCommands` | `/guerra declarar\|paz\|alianza\|estado` | botón en el Libro; prueba con 2 clientes |
| Tributo y sueldos | `VillageTribute` | cofre junto al CG cada mañana | números, a los tres días de jugarlo |
| Barcos (botes y Small Ships) | `Boarding` | agachado + G sobre el barco | cañones; asientos de Create |
| Bombardero | `Bomber` | guardia con TNT en la mano | que Lucky TNT vuele con su propio efecto |
| Mago | `Mage` | guardia con un libro de Ars Nouveau: lanza el hechizo escrito en él | equilibrio, animación, rol en el Libro |
| Duelos | `Duels` | `/duelo` | |
| Coliseo | `Arena` | `/arena crear\|equipo\|criatura\|apostar\|empezar\|estado` junto a un estandarte | probarlo con 2 jugadores; pelea de jugadores; menú |
| Uniformes | `Uniforms`, `client/UniformLayer` | `/uniforme` con un estandarte en la mano | **nadie los ha visto en pantalla** |
| Alarma, entregar, médico | `HqAlarm`, `GiftGuard`, `Medic` | `/entregar`, pociones arrojadizas | |
| Rasgos raros (3) | `RareEffects` | | |
| Crímenes de guardias | `GuardCrimes` | con MCA Crime cuentan para el dueño | el dueño debe estar conectado; secuestro por orden |


### Segunda tanda (30-dic, noche): el contenido, versión simple. Paquete `campaign/`, config `[campaign]`
| Pieza | Dónde | Cómo se usa | Falta |
|---|---|---|---|
| Mercado y reserva | `Markets`, `MarketBlock` | mesa de mercado; clic derecho = lista en el chat; `/mercado` | pantalla propia; precios |
| Carga sellada (49) | `SealedTributeBlock` | `/mercado sellar`, `registrar`; se mueve con Carry On, Create o caravana | probar en trenes y naves de Create |
| Armas consagradas con carga | `ConsecratedPower`, altar | cada Tributo = 100 golpes con +35 %; el guardia recarga solo de su mochila; el jugador paga 14 por un día (agachado) | números; que caiga al morir (TRIBUTO §9) |
| Venta y contratación de guardias | `Markets` | `/mercado vender`, `comprar`, `contratar`, `valorar` | |
| Caravanas | `Caravans`, `Travel` | `/caravana enviar <mercado> <tributo>` con guardias elegidos | carreta visible; rutas con puntos |
| Misiones | `Missions` | `/mision explorar x z`, `quemar`, `saquear`, `secuestrar` | rescatar; horarios; Battle Planner |
| Ingenieros | `Engineers`, `PontoonBlock` | guardia con pala: `/ingeniero puente`, `parapeto`; cava solo si queda encerrado | trinchera |
| Bandas (bandidos, guerrilla, milicia) | `Bands` | aparecen, acampan, emboscan caravanas, asaltan cuarteles; `/faccion lista`, `tregua`, `contratar` | que crezcan, conquisten y se alíen; bases por cultura |
| Crónica, rumores, títulos | `Chronicle` | `/cronica`; aldeanos por la mañana; tres hazañas = un nombre | |
| Primeros minutos | `Guide` | `/guia`, `/guia todo` | verlo con alguien que no conozca el mod |

- **Prueba:** `./gradlew runServer -PcampaignTest=true -Prally_mods_dir=` (42 comprobaciones; 44 con el paquete).
### Tercera tanda (31-dic): lo que faltaba, versión simple
| Qué | Dónde | Cómo se usa | Queda |
|---|---|---|---|
| Planos de Create | `Blueprints` | `/ingeniero plano` con el plano en la mano; repetir la orden repara | que siga tras reiniciar el servidor |
| Manivela, cañón de Big Cannons | `Duties` | `/ingeniero manivela`, `canon`, `libre`; el puesto sobrevive a reinicios | carreta de cañón, radar, minas |
| Trinchera | `Engineers` | `/ingeniero trinchera` | taparla |
| Bandas que crecen, toman aldeas y pelean entre sí | `Bands` (`parent`, `politics`) | solas; `/faccion ocupar` (operador) | que un jugador reciba tributo de una aldea liberada |
| Alianza con milicia | `Bands.help` | `/faccion aliar`: 14 de Tributo, 7 días, 4 hombres en cada asalto | |
| Bases por cultura | `Camps` | cerca desde 8 personas, torre desde 11 | |
| Cautivos y rescate | `Captives` | un asalto sin botín puede llevarse a un aldeano; `/mision rescatar` | |
| Carreta | `Carts` | sale con cada caravana (block displays) | |
| Panel de campaña | `Panel` (servidor) + `CampaignScreen` | Shift + J, o el botón del Libro | |

### Cuarta tanda (31-dic, tarde): roles, reliquias y obras
| Qué | Dónde | Cómo se usa | Queda |
|---|---|---|---|
| Reliquia por cultura | `power/Relics`, `RelicItem` | clic derecho; un guardia que la lleva la usa solo | equilibrio |
| Poder por rol | `power/Powers` | Alt + G, `/poder`, panel Roles | |
| Nigromante y rito | `power/Necromancer` | Báculo del Osario; `/nigromante caidos` junto a una fogata de almas | la Parca de MCA |
| Paracaídas | `power/Parachutes` | en el inventario, o en la mochila del guardia | |
| Emboscada bajo tierra | `power/Ambush` | `/emboscada` | |
| Jefes y sótanos de campamento | `campaign/Chiefs` | solos | |
| Fortalezas | `campaign/Forts` | bandas con 12 o más; `/faccion aparecer fortaleza` (operador) | |
| Coliseo y plaza de mercado | `campaign/Grand`, `Coliseum`, `Bazaar`, `Stone` | `/obra coliseo`, `/obra mercado` | más obras con el mismo motor |
| Desafío por oleadas | `friends/Arena` (`wave`) | `/arena desafio` | jefes de otros mods |
| Catapulta, barco, muelle, molino | `campaign/Catapults`, `Crafts` | `/ingeniero catapulta, barco, muelle, molino` | más máquinas de Create |

### Quinta tanda (31-dic, tarde y noche): pedidos de David
| Qué | Dónde | Cómo se usa | Queda |
|---|---|---|---|
| Escuelas de magia (6) | `power/Schools`, `CasterGoal` | `/mago escuela`, panel Roles; área a rango 2, maestra a rango 3 | equilibrio |
| Nigromante con veteranía | `power/Necromancer` | gana experiencia; levanta 2, 3, 4, 6, 8 o 10 según rango | equilibrio |
| Entrenar | `power/Training` | `/entrenar` con muñecos o soportes de armadura | |
| Lucky TNT | `friends/Bomber`, `LuckyBlastMixin` | el bombardero lanza la dinamita del mod | |
| Culturas (bosque, desierto, nieve, llanura, salvaje, mar) | `faction/Culture`, `Look`, `OutfitItem`, `campaign/Kin` | bandas con ropa, armas, monturas, estandarte y jefe | |
| Bestias de guerra | `faction/WarBeasts` | sellos, y los jefes al bajar del 60 % de vida; de Cataclysm, Ice and Fire o Minecraft | |
| Coliseo grande | `campaign/Amphitheatre`, `friends/Public` | `/obra coliseo`; público, apuestas, entradas | |
| Armas de arena y bardas | `friends/Gladiators`, `BardingLayer` | red, tridente; barda de hierro, oro o diamante en lobo, oso, caballo... | |
| Aldea, casas, murallas | `campaign/Hamlet`, `Walls`, `WorkPlanItem` | `/obra aldea, casa, muralla`; los planos se venden y bajan el costo a la mitad | |
| Torreta, radar, artillero | `campaign/Catapults`, `Gunner` | `/ingeniero torreta, radar` | |
| Piratas y abordaje | `campaign/Pirates`, `friends/Boarders` | `/abordar` | verlo con dos jugadores |
| Mercado con pantalla y rarezas | `campaign/Stall`, `MarketScreen` | clic derecho en la mesa | precios |
| Prisioneros | `campaign/Prisoners` | mercado o panel | |
| Asesinos | `campaign/Missions` | `/mision asesinar` | |
| Silla de dos plazas | `friends/TandemSaddle` | clic derecho en el dragón; agachado + clic sube a un guardia (visto en pantalla) | verlo con dos jugadores |
| Se busca | `campaign/Bounties` | mercado; `/recompensa poner` | precios |
| Planificador fácil | `force/EasyPlans`, Mapa de Batalla | seis planes a un clic | |

### Sexta tanda (31-dic, noche): radares, oficio de ingeniero, artillería grande y mapa de guerra
| Qué | Dónde | Cómo se usa | Queda |
|---|---|---|---|
| Create: Radars | `campaign/CreateRadars`, `RadarNetworkMixin` | El radar del mod da la alarma y alarga las máquinas; `/ingeniero operar` en el controlador de red: elige blancos y nunca a los suyos; las torretas con controladores de apuntado disparan solas y un guardia las recarga | verlo con dos jugadores |
| Oficio de ingeniero | `campaign/Trade`, `Grand` (cuadrillas) | peleando no pasa de rango 2; el resto sale de construir. Rango = obras nuevas, más barato, más rápido. Hasta 8 en una obra, martillando | números |
| Artillería grande | `campaign/Catapults`, `Bolts` | balista y catapulta más grandes, `/ingeniero trabuquete`: de 26 a 120 bloques; giran poco a poco | |
| Mapa de guerra | `campaign/WarMapBlock`, `client/WarMapRenderer` | bloque en pared, mesa o piso; juntos forman un mapa de hasta 8 x 6; clic = planificador en ese punto; agachado + clic = escala | |

### Séptima tanda (noche del 1-ene): lo que seguía simple, técnicas, botín, aire, mar, lealtad, Nether y End
| Qué | Dónde | Cómo se usa | Queda |
|---|---|---|---|
| Técnicas de veterano | `power/Techniques` | solas, rango 2 y algo de maestría; nunca al primer golpe | |
| Armas especiales de otros mods | `power/Arts`, config `weaponArts` | solas; un jugador suplente invisible las usa. `-Drally.artsSweep=list` las prueba una por una | 7 quitadas porque no hacían nada |
| Botín, almacén común, apego a un arma | `campaign/Spoils` | tras la pelea; los cofres "privado" no se tocan | |
| Lealtad, diplomacia, espía, mensajero | `campaign/Loyalty`, `Diplomacy`, `Agents` | `/lealtad`, `/faccion fama\|regalo\|pacto\|rehen`, `/espia`, `/mensajero` | con jugadores de verdad |
| Hipogrifos y anfípteros | `campaign/Wings` | montarlos y dar un enemigo | |
| Asientos de Create, trenes, naves de Aeronautics | `campaign/Seats` | agacharse + G o `/abordo` | visto en nave; un tren en marcha, no |
| Cañones, arpón y timón | `campaign/Fleet` | Small Ships; `/timonel` | combate naval entre jugadores |
| Obras en el planificador, muralla trazada | `campaign/Drafts`, `Walls`, `BattlePlannerScreen` | botón Obras | |
| Aldeas que crecen, caravana fija, planes aprendidos | `campaign/Growth`, `Caravans`, `force/Lessons` | solas; `/caravana ruta` | |
| Ceniza (Nether) y Vacío (End) | `campaign/Beyond`, `Kin`, `Forts` | `/faccion aparecer ceniza\|vacio` (operador) | que lleguen solas en una partida larga |
| Acémila con munición | `campaign/PackMule` | `/acemila` junto a un burro con cofre | |
| Escudo bajo el fuego | `combat/Brace` | un escudo que para una flecha ya no retrocede; flechas a guardias y jugadores x0,75 | |
- **Suites nuevas:** `-Drally.nightTest=true` (48 pruebas) y `-Drally.balanceTest=5` (siete contra siete, 26 parejas, 2 min).
- **Ballestas:** el objetivo de Guard Villagers borraba el blanco cada vez que arrancaba; un guardia con ballesta casi no disparaba (`GuardCrossbowGoalMixin`).
- **Explosion Overhaul** abre cráteres aunque la explosión diga que no rompe nada; `CraterMixin` lo evita para las nuestras.

- **Partes de la suite por separado:** `-Drally.from=magic|kin|oval|town|sea|trade|plan|craft`. La suite entera tarda unos 13 minutos.
- **Prueba:** `-Drally.powersTest=true`. **Rendimiento con jugadores simulados:** `-Drally.playersPerf=4` en un mundo normal; deja grabaciones JFR en `/tmp/players-*.jfr`.

- **Moral en campo abierto (31-dic), fuera de simulación:** un guardia roto sin capitán ni cuartel huía a ninguna parte y no se recuperaba nunca; cuatro
  ejércitos quedaban parados a 5 bloques. Ahora huye hacia su jugador o lejos del enemigo (`Tactics.flight`) y se recompone junto a su jugador, tras 5 s sin
  peligro, o si el enemigo de alrededor también está roto (`Morale.openField`, config `openFieldRally`). Contra otros guardias el miedo pesa `warFear` = 0,4.
  Medido con `-Drally.armiesPerf=20 -Drally.armies=2`: 20 contra 20 dura ~75 s y acaba 12-4 y 15-5 (antes: 15 s, 15 % de bajas y nadie ganaba).
- **Alex's Caves costaba 20 de los 50 ms por tick** con 80 guardias de hierro (busca imanes en 2.662 bloques por criatura y tick). `MagnetScanMixin` lo
  salta cuando no hay imanes cerca: con el paquete entero, 28 a 10 ms quietos y 40 a 17 en guerra. Rally gasta 0,6 a 1,8 ms.
- **MCA Mob Compat pone un aldeano encima de cada guardia:** no es un civil. Usar `McaMobCompat.standIn(e)` antes de contar o perdonar aldeanos.
  También quita el puesto del guardia por un instante; `GuardModes` lo devuelve en menos de un segundo.
- **Prueba de Create:** `-Drally.createTest=true` en un servidor con Create y Create Big Cannons (13 comprobaciones).
- **Otros mods, sin dependencia:** `campaign/Reflect`.
- **Verlo sin esperar días (operador):** `/faccion aparecer bandidos|guerrilla|milicia` levanta un campamento a unos 40 bloques; `/faccion asalto` manda un asalto ya.
- **Con un cliente de verdad:** servidor local y `./gradlew runClient -PjoinLocal=true -Prally_mods_dir=` (entra solo a 127.0.0.1, usuario Prueba). Así se
  vieron la guía, el mercado, la arena, el campamento, el puente, la llegada de la caravana y el Libro (se cortaban tres textos, corregido).
  **Sin ver:** dos jugadores reales a la vez y un cliente con el modpack completo.
- **Cambios en el motor que salieron de aquí:** (1) en guerra declarada, la postura DEFENSIVA también ataca al enemigo a la vista (20 bloques):
  antes dos ejércitos con la postura normal no peleaban; (2) un guardia con la moral rota y un enemigo de guerra a menos de 3,5 bloques se
  defiende: antes ambos bandos rotos se quedaban quietos frente a frente. Solo actúan con `WarRegistry.atWar`; los laboratorios no cambian.
- **Reglas que no se tocan sin David:** nadie es atacado estando desconectado; el Tributo no entra en mochilas (`PackRules`); todo bloque se
  toca en nombre del dueño (las zonas protegidas mandan).

- **Prueba en limpio:** `./gradlew runServer -PfriendsTest=true -Prally_mods_dir=` (57 comprobaciones).
- **Prueba con el paquete:** `PackSelfTest`, un servidor con `-Drally.friendsTest=true -Drally.packTest=true`: pone cada arma del
  paquete en un guardia, 14 monturas, los barcos y dos magos. El equipo de fábrica del guardia llega unos ticks después de
  aparecer: cualquier prueba que le dé un arma antes la pierde.
- **Fallos que solo salieron con los mods de verdad:** las monturas de Citadel e Ice and Fire rechazan velocidades de más de 2.0
  (Rally pedía 3.0: quietas y un error en el log por intento); Small Ships rechaza a quien ya va sentado (no subía nadie).
- **Armas:** cerradas: las 264 armas de otros mods hacen daño en manos de un guardia (206 en el barrido, las otras 58 aisladas).
  Los fallos del barrido eran del montaje: 7 s no alcanzan para recargar armas lentas (hasta 140 ticks) y los guardias se estorban.
  Las habilidades propias (bastones, armas de Cataclysm) no están: pegan como un arma normal.
- **Monturas, cerradas:** 12 especies, tres copias cada una, 36 de 36 llegan a su puesto (`PackTrace`). Causa: Minecraft sienta a
  todo animal domado cuyo dueño no está conectado; `MountDriver.keepStanding` lo evita mientras un guardia lo monta.
  Subterranodon (voladora): el guardia muere; no se usa.
- **Servidor completo:** 130 mods, ver `docs/SERVIDOR_AMIGOS.md`.
- **Prueba fina:** `-Drally.packTrace=id,id,last:N` (y `-Drally.packCopies=N`): armas o monturas aisladas, con traza por segundo. Las
  órdenes de prueba van por `GuardModes`, no por `GuardPosts`: si no, Rally devuelve al guardia a su modo anterior.
- **Infinite Railways 0.3.1 solo arranca con Railways Untold 1.2.2.** Con la 1.2.4.2 el juego se cae al cargar.

### Octava tanda (mañana del 1-ene): oficios, camas, módulos, hechizos de Ars, escudo
| Qué | Dónde | Cómo se usa | Queda |
|---|---|---|---|
| Oficios y alarma en los campamentos, ronda propia | `campaign/Watch` | solos; `/ronda [radio]`, `/ronda parar` | |
| Camas del cuartel, aviso de territorio | `campaign/Barracks`, `compat/Claims` | solos; Open Parties and Claims por reflexión | con dos jugadores |
| Los nueve rasgos raros que faltaban | `friends/RareDeeds` | solos | |
| Repertorio de Ars Nouveau | `friends/Mage`, config `arsRepertoire` | cetro en la mano; 12 hechizos por escuela y rango | |
| Módulos de aldea con semilla, crecimiento por reclamos | `campaign/Quarter`, `Hamlet`, `Growth` | planificador, Obras | no toca la generación del mundo |
| Escudo de ShieldGrid, cúpula, zapador | `campaign/Bulwark`, `mixin/compat/ShieldGridMixin`, `LuckyBlastMixin` | `/ingeniero escudo`, `/ingeniero bomba` | contra bombas de otro jugador real |
Pruebas: `-Drally.dayTest=true`, marca `[DAY] END`. Las del escudo solo corren con ShieldGrid y Lucky TNT puestos.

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
- **Fuera de la entrega 1:** magos de Ars Nouveau (van en la entrega 2, punto 7) y cañones de Create.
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
- **Mods que David agrega al modpack:** Small Ships, Create: Infinite Railways y el que este exige, Railways Untold (distinto del
  `railways` que ya está). Van en la prueba de arranque; genera vías en el mundo, así que se instala **antes de crear el mundo**.
- **Dos dueños a la vez** en la regresión; guardar, apagar, encender, y que sigan guardias, escuadras, guerras y tributo.
- **Tope de guardias por jugador** en la config; 20 por defecto en esta versión *(propuesta)*.
- **Rendimiento** con el modpack y 4 dueños de 20 guardias. Ojo con Alex's Caves y los objetos en el suelo (F204, F210, F227).
- `/rally demo`, `/rally debug` y `/rally sim` siguen siendo solo de operador.
- Guía de una página para los amigos, en español, sin tecnicismos: `docs/GUIA_AMIGOS.md`.

## 5. Uniformes, versión mínima (David preguntó por ellos; nunca se construyeron)
Con cuatro ejércitos hay que saber de quién es cada guardia. Primera parte de E3-B (`docs/PLAN_ENTREGAS.md`):
- **Tabardo o capa con el color y el diseño del estandarte del jugador**, dibujado sobre la armadura del guardia. Se elige
  una vez, usando un estandarte; se aplica solo a todos sus guardias y se guarda con el mundo.
- El capitán lleva una variante que se note de lejos. Sin efectos en combate. Clave de config para apagarlo.
- Sin ítems de uniforme, recetas ni cohesión por ahora. Lo visual se marca "sin probar a la vista".

## 6. Monturas de Alex's Mobs y Alex's Caves
`MountDriver` ya acepta en teoría cualquier animal terrestre que no sea enemigo; **solo están probados caballo y camello.**
- **Medir primero, en una corrida:** subir un guardia a cada una y ver si monta, sigue, carga y pelea sin caerse ni atacar a
  los suyos. Terrestres: oso grizzly, elefante, dragón de Komodo, tusklin (Alex's Mobs); tremorsaurio, candicornio y
  atlatitán (Alex's Caves).
- **Entran las que pasen**, a la etiqueta `guard_mounts`; las que no, quedan bloqueadas para que no fallen a medias.
  Prioridad si hay que elegir: **grizzly, elefante y tremorsaurio.**
- Tremorzilla y las voladoras (subterranodonte, cosmaw, hipogrifo) no entran: piden un conductor de vuelo propio.

## 7. Entrega 2: el mago
De [[D-0026 Roles por uso]]: mago primero, con soporte; magia rara y cara. Va **después** de que la entrega 1 esté lista.
- **Rol por equipo:** un guardia con libro de hechizos o tomo de Ars Nouveau en la mano lanza el hechizo que tenga grabado.
  El mod trae lanzadores para seres que no son jugadores (`LivingCaster`, `EntitySpellResolver`): usar esa vía, verificada
  en el jar, solo si el mod está instalado.
- **Dos conductas:** apoyo (cura o protege a los aliados heridos cercanos) y ataque (a distancia, detrás de la línea).
- Pausa entre hechizos según su costo; el rango de veteranía la acorta. Nunca un hechizo de área con aliados dentro.
- Prueba: escuadra con mago de apoyo frente a la misma sin mago; que cure, que no dañe a los suyos.

## 8. Barcos de Small Ships, versión simple
David: "nada súper complejo; que se monten, que reconozcan que están ahí y disparen". Small Ships **no está en el modpack**:
hay que agregarlo (NeoForge 1.21.1) en el servidor y en los cuatro clientes. Compatibilidad opcional, sin dependencia dura.
- **Subir y bajar:** agachado + G sobre un barco llena los asientos libres con los guardias a tus órdenes; otra vez, bajan. Vale
  también para el bote normal y, si sale gratis, los asientos de Create.
- **Quedarse:** hoy varias órdenes los bajan (`MountDriver.dismountIfUndrivable`). Sentados, las órdenes de moverse no los
  bajan; solo la de bajar, o si el barco se hunde. Nunca bajar al agua profunda por una orden de formación.
- **Disparar sentados:** arcos, ballestas y pistolas contra lo que tengan a tiro, sin intentar caminar.
- **El jugador conduce.** Los guardias no navegan en esta versión.
- **Cañones del barco: solo en la entrega 2** y solo si el jar deja dispararlos desde el servidor sin trucos. Primero leerlo.

## 9. Extras fáciles (David, 30-dic: "lo que sea fácil de resolver y no dé muchos problemas, podemos agregarlo")
Uno por uno, cada uno con su clave de config. **Regla:** si uno falla dos veces, se quita y se sigue. Ninguno atrasa los
puntos 1 a 6; los que no quepan pasan a la entrega 2.
1. **Cuerno:** encender `retreatTargetGate` (F691, F692: de ~38 a ~50 % dentro a los 20 s, sin más muertos). Decisión del
   issue #9, opción (a). No vuelve a la demo todavía.
2. **Saco de arena de un bloque de alto,** para que cubra de verdad (F685: el de medio bloque para ~5 % de los tiros).
3. **Alarma del cuartel:** cuando lo atacan, el estandarte emite redstone de 1 a 15 según la gravedad, además del aviso en
   el chat. Con eso cada uno conecta campanas, puertas o trenes.
4. **Pasar un guardia a otro jugador:** desde el Libro, con confirmación del que recibe. Conserva nombre, rango y rasgos.
5. **Portaestandarte:** un guardia con estandarte en la mano lo conserva y lo muestra. Solo visual.
6. **Paracaídas:** un ítem en la mochila que se abre al caer más de 6 bloques. Útil con las naves de Aeronautics.
7. **Soporte con pociones:** un guardia con pociones arrojables de curación se las lanza a los heridos cercanos, como hace la
   bruja con los saqueadores. Es el paso previo al mago de apoyo.
8. **Tres rasgos más de [[D-0037 Rasgos raros]]:** Jinete nato, Cazapistoleros y Lobo de mar (no se ahoga). Son mejoras simples.

**No entran ahora, porque parecen fáciles y no lo son:** guerrillas y facciones, sueldos y lealtad, caravanas, bombardero con
Lucky TNT, monturas voladoras, rendición, coliseo, ingenieros y artilleros.

## Gasto (David, 30-dic, pidió una estimación)
Medido el 26-dic (equivalente en precio de API): la demo costó ~52 USD; un turno de ejecutor ~3,8, de orquestador ~0,6, de
analista ~0,2. **El ejecutor es casi todo el gasto**: fichas bien cerradas y agrupadas, y nada de reintentar lo mismo una tercera vez.
Tope orientativo: entrega 1, 130 USD; entrega 2, 45. Si la entrega 1 va a pasarse, se recortan extras.

## Orden y cierre
**Entrega 1 (puntos 1 a 6, más subir y disparar en barcos y los extras que quepan)** y luego **entrega 2 (mago, cañones de
barco y lo que falte)**. Son 4 jugadores; David confirma que la máquina de Azure aguanta el
modpack. Guerra → uniformes → armas → monturas y barcos → tributo → extras → servidor → habilidades del nivel B. Laboratorios de táctica en pausa. Si algo no llega,
se quita y se dice. Al terminar, issue "Versión de amigos lista" con el commit, las corridas verdes y qué quedó sin probar a
la vista. Claude lo instala con permiso de David.
