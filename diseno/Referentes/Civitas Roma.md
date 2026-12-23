---
tags: [referente]
temas: [Battle Planner, Interfaz, Motor táctico, Aldeanos y población, Historias y memoria, Moral]
---
# Civitas Roma (Superbloom Labs, preview)

Trajo David el 2026-12-23. Mod de Minecraft: constructor de ciudades, RTS y simulación en la conquista de la Galia.
Videos: "[MOD PREVIEW] Civitas Roma" (4:16) y "Romans march on Gaul oppidum to collect tribute (part 1)" (14:37).
Claude los vio por fotogramas, sin audio. **Son videos promocionales**: lo que dicen de su IA (red neuronal local
entrenada con cientos de miles de formaciones, decenas de miles de personajes) no está comprobado, y parte puede
estar coreografiada. No se copia código, arte, iconos ni textos: solo ideas.

## Lo que se ve
- **Entrar al mando:** una rueda con dos opciones (órdenes / águila). El águila despega y la cámara sube con ella hasta
  la vista cenital **del campo real**, no de un mapa.
- **La vista de mando:** tarjetas de cada centuria arriba (número y hombres: 5 de 80), selección con recuadro, y abajo
  una sola fila de formaciones más tres posturas (avanzar, alto, atrás).
- **Fantasma de la orden:** al elegir formación sale un punto en el suelo **por cada soldado**, con flecha de avance y
  tres botones junto al cursor: confirmar, cancelar, girar. Los hombres caminan a su punto y se ve cómo se llena.
- **El capitán grita la orden:** "Form the testudo!", "Hold the line!", y la tropa cambia. Se entiende qué pasa sin HUD.
- **La secuencia de una línea:** avanza en tortuga bajo proyectiles, se abre en línea, lanza jabalinas, saca espadas y
  aguanta. Cada centuria cambia por su cuenta; las que no chocan siguen formadas detrás.
- **El cerco:** al final, frente a la puerta, **una línea continua dobla sus puntas** y encierra al enemigo contra su muro.
  No reparte la fuerza en trozos.
- **El final no es matar a todos:** el jefe rodeado se rinde y pide por su gente; después parece haber prisioneros y el ejército
  se ocupa del campo.
- **La columna en marcha** lleva carretas detrás de la tropa.
- **La ciudad:** plano cenital donde se marca la obra, se asigna al trabajador y los aldeanos la construyen con andamios
  y grúas; cada uno tiene su oficio visible.

## Para Rally (propuestas; decide David)
1. **Fantasma de la orden** en el modo general y en la mesa: un punto por guardia, confirmar / cancelar / girar.
   Es la forma directa de "que ejecuten el plan como me lo imagino" ([[D-0017 Qué es coordinación]]).
2. **Vista del águila** (o halcón): cámara cenital del campo real al entrar al modo general ([[D-0021 Modo general]]).
   Encaja con "no se puede pelear y comandar a la vez": tu cuerpo queda abajo, en la carpa de mando.
3. **El capitán dice la orden:** una línea corta sobre su cabeza cuando la escuadra cambia de formación, aguanta o se
   retira. Barato, y resuelve la mitad de "lo que hicieron los guardias se entiende en pantalla" ([[Momentos jugables]]).
4. **La línea que se dobla** (laboratorio, O7): la pinza y el yunque perdían por partir 24 guardias en tres trozos de 8
   (F643–F648). Probar lo contrario: una sola línea que recibe el choque y **solo entonces** adelanta las puntas.
   Medir contra el asalto concentrado y contra la misma línea sin doblar.
5. **Rendición del rodeado:** un grupo cercado y con la moral rota se rinde en vez de pelear hasta el último
   ([[D-0008 Moral desde el motor]], [[D-0028 Coliseo, prisioneros, memoria y estética]]). Da un final a la batalla y
   prisioneros.
6. **Obra marcada en planta y construida a la vista** ([[D-0035 Aldeas que crecen por blueprints]]): confirma el camino.

## Evitar
- Perseguir la escala: decenas de miles exige un motor de dibujo propio. Lo nuestro son decenas o cientos de guardias
  con nombre e historia ([[D-0007 Identidad e historia de las unidades]]).
- Una red neuronal para el general: no se podría explicar por qué hizo algo, y [[D-0003 El motor ejecuta, el jugador decide]].
