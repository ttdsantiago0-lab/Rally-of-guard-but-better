# Indicaciones 2026-12-26

De David (en el chat con Claude). **Prioridad número uno hasta que esté hecha; va antes que los laboratorios.**

> "Me gustaría jugar en 40 % a 50 % de jugabilidad, en especial ya ver algunos ítems nuevos, quizá correr un comando que
> me deje claro qué probar en 10 minutos y listo."

David no juega una versión nueva desde el 11 de octubre: todo lo de noviembre y diciembre es nuevo para él. No va a leer
una lista ni a preparar un mundo. **Meta del equipo: entregarla el 3 de enero.**

## 1. El comando: `/rally demo`
Un solo comando arma todo y lleva a David de la mano. No debe necesitar documentos, comandos extra ni otro jugador.

- **Monta la escena** cerca del jugador, en terreno despejado: dos escuadras con nombre, cuartel, refugio con puerta, mesa
  con el pergamino, y un cofre con los ítems nuevos. No toca bloques que no puso ni guardias que ya existían.
- **Guía en pantalla:** paso N de 7, qué hacer en una frase (con la tecla real configurada) y qué debe pasar. Cada paso se
  completa solo cuando el juego detecta que ocurrió. En los cuatro idiomas.
- **Cada paso monta su propio enemigo** y se reinicia si sale mal.
- `/rally demo siguiente` salta, `/rally demo repetir` repite, `/rally demo limpiar` quita solo lo que puso la demo.
- **Al final:** resumen de pasos, y dos botones en el chat por paso (bien / mal) que quedan en un archivo de texto en
  la carpeta del juego, para que Claude lo lea.

| Paso | ~Tiempo | Qué vive David |
|---|---|---|
| 1 | 1 min | Abre el cofre: los ítems nuevos, cada uno con una línea que dice para qué sirve |
| 2 | 1,5 min | Forma una línea con el fantasma en el suelo; el capitán grita la orden |
| 3 | 1,5 min | Vista del águila: mueve las dos escuadras desde arriba |
| 4 | 2 min | La mesa: dibuja la línea de cada escuadra, pone minas y sacos, llega la incursión y el plan se cumple |
| 5 | 1 min | Herido y en apuros: toca el cuerno y vuelven al refugio |
| 6 | 1 min | Un veterano con rasgo raro (Tirador de élite) junto a un guardia normal: se nota la diferencia |
| 7 | 2 min | Los elfos del bosque: una banda de arqueros ataca desde la linde; al final, crónica e informe |

## 2. Ítems nuevos (versión mínima, de [[D-0027 Ítems de Rally]])
1. **Mina:** la ponen jugador y guardias; oculta; explota al pisarla un enemigo. No rompe bloques por defecto.
2. **Saco de arena:** media cobertura; frena balas y flechas, y se dispara por encima.
3. **Lanza:** más alcance que la espada; los guardias la saben usar.
4. **Cuerno de retirada:** el ítem que da la orden que ya existe.

En la pestaña creativa y en la demo, con textura propia sencilla y hecha por el equipo (no se copia arte de nadie). La
receta es provisional. Cada uno se apaga con su clave de config.

## 3. Qué cuenta como 40–50 %
La cifra es el promedio de las 5 sesiones de [[Momentos jugables]]; una pieza solo suma si se puede jugar, no si solo
está en la sim.

| Sesión | 20-dic | Meta | Lo mínimo que falta |
|---|---|---|---|
| 1 Motor y retirada | 70 | 85 | cuerno, caído recogido en calma |
| 2 Mando | 40 | 75 | fantasma, águila y mesa jugados de corrido |
| 3 Gente | 35 | 55 | dos rasgos raros visibles y crónica |
| 4 Economía | 0 | 15 | un bloque de tributo que da una sola ventaja visible (fuera de la demo si no llega) |
| 5 Mundo | 0 | 10 | una banda de elfos del bosque ([[D-0038 Culturas por bioma]]) |
| **Promedio** | **29** | **48** | |

## 4. Reglas
- Orden: comando con los pasos 2, 3 y 5 (ya existen sus piezas) → ítems → pasos 1, 4 y 6 → elfos y paso 7 → tributo.
- El tope de 3–4 fichas de producto al día **no aplica** a la demo. Laboratorios: solo los que la desbloqueen.
- **No se entrega sin ensayo:** la CI levanta un servidor, corre la demo de punta a punta con jugador simulado y comprueba
  que cada paso se arma, se completa y se limpia. Lo que solo se ve en el cliente se marca "sin probar a la vista".
- Si un paso no queda bien para el 3 de enero, se quita de la demo y se dice; no se entrega roto.
- Cuando esté lista, abrir un issue "Demo lista" con el commit y la corrida verde. Claude la instala con permiso de David.
