# Servidor con amigos: qué mods van dónde (30-dic-2026)

Probado en un servidor dedicado NeoForge 21.1.249 con los 130 mods de servidor del paquete "veamos (1)": arranca, crea un mundo
nuevo y pasa las autopruebas de Rally. **No se ha probado un cliente conectándose.**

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
- Memoria: la prueba corrió con 5,5 GB y sin jugadores. Con cuatro, calcular 8 GB o más.
