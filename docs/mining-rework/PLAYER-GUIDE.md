# Guía de la reforma 7 — en desarrollo

**Esta guía describe el código de la rama, no una nueva descarga.** La reforma sigue abierta y aún no se ha publicado un JAR con todos estos cambios. El experimental dev.1 y alpha.59 son anteriores a las correcciones recientes; no contienen la salida lateral nueva de Ícaro ni todas las secundarias actuales.

Minecraft **1.20.1**, Forge **47.4.10**, Java **17**. [Estado y validaciones](STATUS.md) · [Cotejo de requisitos](ACCEPTANCE-7.md). Modelos/texturas y habilidades originales de Iridium/Strata se conservan.

## Controles predeterminados

| Tecla | Acción |
|---|---|
| R | Principal; pausa/reanuda un trabajo activo. Activa/desactiva el campo Stasis. |
| X | Secundaria; cancela primero un trabajo o vuelo activo. |
| C | Cambia entre las variantes reales de Ícaro o Stasis. |
| H | Activa un efecto del pico equipado en Curios; conserva la herramienta en mano. |
| I | Guía del pico en mano, o del equipado cuando corresponde. También permite elegir la copia de Worldbreaker. |
| G | Inventario de Curios; reservado por ese mod. |
| Agacharse + clic derecho al aire | Bolsa de materiales del pico. |

Las teclas son reasignables y la guía muestra las configuradas. Ya no se exige selección de esquinas/materiales para los picos rediseñados. La copia de Worldbreaker se elige en I, no con C.

## Once identidades, secundarias distintas

| Pico | Principal | Secundaria |
|---|---|---|
| Alba | Superficie minera amplia | Restaura y protege al portador y compañeros cercanos. |
| Faultsong | Frente sísmico en abanico | Onda de daño, impulso y ralentización contra hostiles. |
| Eventide | Abanico de excavación estrechado | Velo que rompe persecuciones y evita selección por IA nativa durante 20 s. |
| Paradox | Cuña causal minera | Devuelve proyectiles hostiles entrantes; conserva la velocidad manual. |
| Stasis/Éxtasis | Barrera fija o campo portátil | Aguja precisa de hasta 13 bloques naturales. |
| Worldloom | Terraza descendente | Puentes/escaleras pagados con materiales de mano secundaria; agachado, ancho de 3. |
| Ícaro | Alas ascendentes, frontales o anchas | Abre el techo y asciende físicamente hasta superficie; busca apoyo lateral seguro existente para salir. |
| Axiom | Núcleo profundo estrecho | Salto hacia la mira por una ruta libre hasta suelo firme y seco. |
| Exodium | Desmontaje de techo | Marca un hostil bajo la mira y ejecuta un golpe nativo tras un aviso breve. |
| Hellspec | Corte compacto alto | Funde/cocina el contenido simple de mano secundaria mediante recetas de horno. |
| Worldbreaker | Brecha compacta propia | Provoca/debilita hostiles y protege al portador; las copias ejecutan la secundaria del origen. |

**Iridium y Strata:** conservan sus habilidades originales. Consulta I para sus controles. No se cambian para homogeneizarlos con los once rediseñados.

## Curios, botín y seguridad

- H concede efectos propios del origen equipado; no inicia minería, construcción ni ascenso. Las pasivas son bonificaciones/efectos. Las copias equipadas usan el perfil del origen.
- Las habilidades mineras respetan claims, bloques colocados, contenedores, tiers, fluidos e irrompibles. Incluyen geología apropiada como arenisca/terracota y seguimiento acotado de arena/grava que caen.
- La bolsa guarda materiales nativos compatibles del botín de habilidades: hasta 64 tipos y 262144 unidades en total. Puede desactivarse; objetos con datos especiales conservan su ruta nativa. En la bolsa, clic izquierdo retira un stack y derecho una unidad.
- El loot abundante no pausa por sí solo el trabajo. El extractor sólo resalta drops de mena, no bloques del terreno.
- La salida de Ícaro exige apoyo seco/estable y corredor libre al lado; no crea plataformas ni fuerza un paso por paredes o fluidos. Cancelar el impulso conserva temporalmente la protección de caída.
- No hay HUD de equipamiento ni expansión larga con Shift. I reúne la información breve y las teclas reales.

## Movilidad sobre losas — fuente de desarrollo posterior al JAR de 727

- Axiom reconoce la altura real de losas secas inferiores, superiores y dobles. Sigue necesitando todo el trayecto libre y apoyo bajo ambos pies: no atraviesa paredes, no cruza fluidos ni crea suelo. Una diagonal que roce el suelo sigue pudiendo rechazarse.
- Ícaro puede encontrar un borde lateral de media altura y despegar desde una losa inferior seca colocada por el jugador, sin romperla. Un techo colocado o una losa inundada no recibe esa excepción. La salida mantiene la protección independiente de aterrizaje.
- Rosas del Wither y portales no se usan como rutas automáticas seguras. Esto no impide entrar a un portal caminando normalmente.

Validado en fuente `44ad965` / [CI47668391622](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/47668391622), **732 GameTests y 220 JUnit**, cliente y servidor completos. No está incluido en el JAR de 727 ya publicado; no confundir aprobación de desarrollo con una descarga nueva.

## Continuar una calzada de Worldloom — desarrollo posterior al JAR de727

Lleva en la mano secundaria el mismo material de la calzada y activa su secundaria mirando en la dirección deseada. Los bloques existentes que coincidan exactamente y tengan espacio libre se conservan; sólo se pagan y colocan los huecos. Funciona en calzada estrecha/ancha y escaleras con la misma orientación. No repara sustituyendo materiales distintos: éstos, los techos obstruidos y los tramos protegidos detienen el trazado. Si otro callback cambia la dirección, el ancho o la pendiente durante el permiso, la activación se rechaza sin cobrar ni forzar al jugador a volver a su orientación anterior.

Validado en `db3fe06` / [CI47671686421](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/47671686421): **736 GameTests y220JUnit**, cliente y servidor completos. No está en la descarga publicada de727. La mejora no crea materiales gratis: reutilizar significa dejar intactos bloques que ya estaban en el mundo.

## Faultsong y resistencia al empuje — desarrollo posterior al JAR de727

La sacudida mantiene su daño y ralentización, pero el lanzamiento adicional respeta la resistencia nativa del enemigo: 0 % conserva la fuerza anterior, 50 % la reduce a la mitad y 100 % no añade lanzamiento. No borra movimiento que el objetivo ya tuviera. Los mods pueden vetar, reducir o redirigir ese extra mediante LivingKnockBackEvent, con el máximo de fuerza de la habilidad conservado. El daño nativo previo mantiene sus propios eventos; vetar el extra no deshace el daño ni elimina el cooldown. Si un callback mueve al caster o al objetivo, no se añade un impulso desde la posición antigua.

Validado en `985d02a` / [CI47680708251](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/47680708251): **740 GameTests y220JUnit**, cliente y servidor completos. No está incluido en el JAR de727 ya publicado; los números no implican compatibilidad universal con todos los mods.

## Evidencia y límites

Integración `0faf4ba` / [CI47568218040](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/47568218040): **727 GameTests, 220 JUnit**, servidor empaquetado y cliente real completos. Incluye salida/aterrizaje de Ícaro, controles vivos, tarjetas breves, continuidad manual de minería con bolsa, botín encantado, equivalencia de plantillas y cancelaciones nativas/copiadas. Cambiar origen en Worldbreaker libera la habilidad persistente anterior; los campos copiados también rechazan un cambio directo de origen/modo durante callbacks. Cambiar modo de Ícaro detiene impulso sin retirar la protección de aterrizaje. Los cambios posteriores deben cotejarse con su CI exacta en [STATUS](STATUS.md); no se atribuyen automáticamente a esta aprobación.

Los números de tests no equivalen a habilidades nuevas ni demuestran FPS/TPS, compatibilidad universal o que la variedad/balance percibidos estén resueltos. No se declara terminada la reforma por tener una CI verde.

<details>
<summary>Guía histórica de alpha.59 — no describe la reforma actual</summary>

# Guía actual — 6.0.0-alpha.59

[Descargar JAR](https://github.com/Santi-PdR/Special-Pickaxes/releases/download/test-6.0.0-alpha.59-44979192554/special-pickaxes-1.20.1-6.0.0-alpha.59.jar) · [Release](https://github.com/Santi-PdR/Special-Pickaxes/releases/tag/test-6.0.0-alpha.59-44979192554) · [Validación y límites comprobados](STATUS.md)

## Instalación

Cierra Minecraft. Usa Minecraft 1.20.1 / Forge 47.4.10 / Java 17. Instala sólo un JAR de Special Pickaxes en `mods`, reemplazando su versión anterior. Curios habilita el slot `pickaxe` y las variantes equipadas.

JAR: **1001971 bytes**, SHA256 `f97c0edf008003ef338f624a673bfbdea5cdde64aa77096338d7a4c4938d3c16`.

## Controles predeterminados

| Tecla | Acción |
|---|---|
| R | Principal; durante un trabajo, pausa/reanuda. |
| X | Secundaria; cancela el trabajo o selección en curso. |
| H | Activa del pico equipado en Curios, conservando la herramienta en mano. |
| I | Abre la guía del pico en mano, o del equipado si no llevas un pico en mano. |
| G | Inventario de Curios, reservado por ese mod. |

Todos los controles del mod son reasignables. La guía muestra las teclas configuradas. Las selecciones regionales y la elección de copia de Worldbreaker se explican en esa misma guía.

## Uso de la minería frontal

Apunta a un bloque cercano (hasta seis bloques) y activa el pico. La excavación sigue el terreno conectado desde ese frente. Las variantes reformadas conservan su prioridad temática: Coro abre un frente ancho, Worldloom desmonta desde la base, Exodium prioriza arriba y Axiom profundiza en la masa. La secundaria amplía la demolición donde corresponde.

La habilidad intercala revisiones de las celdas despejadas mientras avanza y mantiene una ventana final acotada para minar bloques que caigan después. El loot abundante no pausa el trabajo. Sólo el extractor de menas resalta sus drops de mena.

- **Paradox:** principal por selección de dos esquinas y confirmación; secundaria de demolición causal inmediata. Conserva la velocidad manual tras usarla.
- **Ícaro:** secundaria de ascenso con apertura de techo y protección de caída.
- **Worldbreaker:** devastación frontal propia o habilidades de la copia elegida en la guía. Con Curios, H activa la variante equipada correspondiente.
- **Iridium y Strata:** habilidades originales conservadas; consulta I para sus controles y variantes equipadas.

La interfaz dentro del juego es la referencia breve para cada pico. Modelos y texturas se mantienen intactos.

## Validación

JAR publicado: CI `44979192554` SUCCESS, 216 JUnit / 584 GameTests / servidor y cliente real (32 escenas, 64 tooltips, H equipado, ascenso y activación/cancelación). Seguimiento sólo de tests: CI `44816553795` SUCCESS con 547 GameTests. No exige reinstalar el JAR.

Es una prerelease: no equivale a probar todos los modpacks, plugins de claims o escalas de interfaz ni a certificar Windows.


</details>

<details>
<summary>Guías históricas — habilidades, controles y entregas anteriores</summary>

# Rediseño 5.17.0 — build de prueba verificada

CI `44390344841` aprobada sobre `fc1fff5481e7fff576fb87c1d46fa035b7999dcc`:
175 JUnit y 418 GameTests, cliente gráfico y servidor empaquetado.
Selector de Rompemundos con flechas/Tab, Inicio/Fin, vista previa y Enter para copiar.
Ver `INTERFACE-5.12.md` para los nombres y el alcance de la revisión visual.
Sin garantía de compatibilidad Windows/Ghouls o revisión de todas las animaciones.

**Nuevo en 5.17:** el sondeo de Alba Eterna mantiene una guía al depósito
más cercano al punto sondeado durante diez segundos. La línea dorada del HUD
muestra rumbo cardinal, metros desde tu posición y desnivel Y (positivo=arriba).
La barra fina indica su duración. Repite la secundaria para cancelar.
No busca nuevas menas mientras caminas, no dibuja contornos a través de paredes y no
excava automáticamente. Se retira al minar/cambiar la mena, perder permiso,
salir de rango/dimensión o caducar; validar no renueva el plazo. Rompemundos
puede usarla al copiar esa secundaria. Ver `SURVEY-5.17.md`.

**Nuevo en 5.16:** la recuperación de Ocaso/Iridio mantiene la atracción hasta ocho
segundos mientras conservas el mismo stack; sigue tu posición, respeta propiedad y
claims en cada intervención, no atraviesa paredes ni fuerza la recogida.
Cancelar o cambiar de herramienta termina el trabajo. Telar acepta escaleras
vanilla en la mano secundaria para construir un ascenso; mira abajo más de 35°
para descender. Con bloques completos sigue construyendo una calzada plana.
Ambas opciones pagan una pieza por bloque sólo desde la mano secundaria.

El HUD derecho muestra principal/secundaria listas o su enfriamiento, cola y
pasos pendientes, botín en retorno o dominio activo. Datos del servidor con hasta
medio segundo de retardo; no se muestran en menús, F1, espectadores ni GUI <240.
Ver `GAMEPLAY-5.16.md` para límites y pruebas. Inventario acumulado de cambios en
`IMPROVEMENTS-47-AUDIT.md`, sin contar tests, atajos ni fotogramas.

Los 13 picos usan sprites originales de terceros (11 Mythic Metals y 2 Malum), sin retoques ni
arte generado. Las partículas de equipamiento/Curios y bordes persistentes se
retiran. Solo una activación válida muestra una ráfaga de partículas custom.
Cada pico tiene ahora una firma primaria y otra secundaria: símbolo animado,
trayectoria y distribución diferentes. Las secundarias también usan un sonido
Minecraft distinto de su primaria. No son sonidos externos originales.
Se mantienen 16 partículas por activación y 256 globales por tick; alternar
primaria/secundaria no evita ese límite. Las 26 firmas tienen cuatro imágenes
cada una, pero esto no equivale a 104 mejoras de juego. Se sustituyeron Alba Eterna y Axioma por originales de Malum; no se han revisado visualmente todas las animaciones.
Las excavaciones activas muestran impactos custom en su frente y un remate al
terminar sin cancelación. Alcance visual 48 bloques, ocho partículas cada diez
ticks por trabajo activo y dieciséis al acabar, dentro del límite global de 256.
Las pausas no mantienen un emisor ambiental. Las formas de los trece estilos
están implementadas; sólo se usan cuando la habilidad ejecuta una cola de trabajo.
El manual presenta tres bloques: principal, secundaria y controles actuales.

Corona de Stasis ya no extrae un solo bloque: Fractura Temporal abre un volumen
de11×11×11, extrayendo roca y mineral con drops normales. La cola evita ejecutar
1331mutaciones en un tick y conserva claims, bedrock y bloques construidos.
Axiom vacía ese volumen conservando menas; Crucible transmuta una esfera de
radio12; Choir abre una galería abovedada de9×7×48 (2832celdas); Hellspec una chimenea
de11×11×48 (5808celdas); ambas procesadas por turnos. Worldloom
construye un puente de64bloques pagados; Eventide atrae botín libre/propio en48
bloques; Worldbreaker tiene fractura nativa o secundaria copiada; Seam barre
15×15; Exodium baja hasta64. Icarus/Iridium conservan sus mecánicas principales.

Defaults de mundo nuevo:32intentos por jugador/tick,192globales, menas96,
secundaria mínima2segundos, primarias0.5segundos. Los mundos existentes conservan
los valores de su serverconfig: cambiarlo explícitamente si se quiere el nuevo
perfil; no borres configuraciones ajenas ni mundos. Las habilidades se pueden
cancelar con el control mostrado en el manual. Usa una copia de seguridad.

No hay publicación automática de binarios de estos assets personales; no es
una aprobación visual ni de compatibilidad con todo Ghouls.

## Historial

## Revisión 5.10.467 — CI completa correcta

Los campos no siguen entregando beneficios ni alterando proyectiles/drops
después de que otro mod invalide el contexto durante sus callbacks. En
particular Stasis corta entregas pendientes, Crucible respeta la nueva
propiedad/posición del proyectil y Eventide no carga desde copias de herramienta.
Worldloom vuelve a comprobar permisos en el ancla antes de devolver al objetivo.
Se conservan los beneficios ya autorizados: no hay rollback arbitrario de efectos.
El manual se recompone tras recargar idioma; Crucible tiene contraste adaptado
sin reemplazar el dibujo original. No se añade daño ni combate a secundarias.
126JUnit/382GameTests, cliente32escenas/64tooltips y servidor empaquetado verdes.
Esto es una prerelease de prueba, no aprobación del pack Ghouls completo.

## Historial de cambios (los pendientes inferiores son históricos)

## Revisión 5.10.463 — pendiente de CI

Las auras compartidas detienen entregas pendientes si un mod mueve al portador
o a un compañero durante un efecto. Los flashes de minería y varios contornos
respetan el presupuesto cosmético sin quitar sus beneficios. Las partículas
ya no revelan al portador invisible por comprobar la visibilidad al revés.
El manual vuelve a maquetar tras reinicializarse o cambiar la instancia de
idioma, incluso si el nombre del idioma no cambió. Crucible tiene una adaptación
reproducible de contraste conservando el dibujo original.

## Revisión 5.10.460 — CI completa correcta

Las roturas diferidas de Iridium sólo completan sus efectos si conservas la
herramienta y el mismo pico Curios: una copia nueva no hereda trabajo pendiente.
Si otro mod te mueve o quita la fuente al conceder Lode Surge, no se continúa
marcando drops ni compartiendo ese evento con compañeros desde otra posición.
Los efectos ya concedidos no se borran arbitrariamente. Interregnum recibe una
adaptación de contraste manteniendo el dibujo y la transparencia originales.
Daño reducido, potencia minera, cero recetas y secundarias mineras sin cambios.

## Revisión 5.10.458 (incluye457; CI completa correcta)

Los cambios de posición o permisos efectuados por claims durante una pasiva
no redirigen su respuesta a una ubicación nueva. Cambiar de herramienta antes
de confirmar una rotura diferida de Iridium, o pasar a espectador, descarta esa
observación: no añade ritmo minero ni marca drops ajenos. Los enlaces visuales
entre aliados comparten el límite cosmético; perder el enlace por saturación no
elimina la protección. No cambia el daño, las recetas ni las secundarias.

# Guía del catálogo minero

Forge 1.20.1, Java 17. Catálogo de **13 picos**, sin recetas de fabricación.
Esta guía describe el comportamiento implementado; el resultado de cada revisión
se registra en `STATUS.md`. No certifica compatibilidad con el pack Ghouls completo.

## Controles predeterminados

Se pueden reasignar en Opciones → Controles → Special Pickaxes; los tooltips usan
la tecla configurada, no una letra fija. Las instrucciones largas del manual y
de SHIFT también siguen las teclas de acción, modo y secundaria reasignadas.

| Tecla | Acción |
|---|---|
| R | Activar la técnica principal; con trabajo activo pausa/reanuda, y cuando está LISTO confirma. |
| X | Técnica secundaria de utilidad minera; si hay trabajo/selección activa, lo cancela primero. No ataca ni controla criaturas/proyectiles. |
| C | Cambiar modo cuando el pico tiene varios. |
| I | Abrir el manual del pico en mano, o del equipado en Curios si la mano no lleva uno. |
| B | Armar selección regional, cuando el modo lo permite. |
| Clic izquierdo | Marcar esquinas durante la selección. |
| Enter | Confirmar una región cuando termina el análisis y aparece LISTO. |
| K | Pausar/reanudar trabajo; confirmar también exige conservar la herramienta original. |
| V | Cancelar el trabajo o selección. |

El tooltip compacto muestra tres líneas; **mantén SHIFT** para ampliar instrucciones,
costes y controles. Las pasivas, el perfil completo y la lista de modos están en
el manual desplazable, evitando desbordar la pantalla con SHIFT. El manual permite elegir qué
pico copia Worldbreaker. Las teclas R/X actúan sobre la herramienta en la mano
principal: Curios aplica pasivas, no añade un segundo conjunto de habilidades activas.

## Qué hace cada pico

| Pico | Técnica principal R | Secundaria X |
|---|---|---|
| Palimpsest | Sigue una veta conectada de mena. | Sondea hasta 32 menas naturales cercanas al objetivo, sin romperlas. |
| Fault Choir | Túnel 2×2 hasta 20 bloques hacia delante. | Galería arqueada de 3 de ancho, 3 de alto y 8 de largo; conserva esquinas superiores. |
| Eventide | Campo gravitatorio marcado; C cambia su polaridad. | Atrae hasta 64 drops cercanos no reservados a otro jugador, en radio 16. |
| Paradox Crucible | Transmuta geología natural en una región o por proximidad; C selecciona material. | Convierte una muestra natural al material seleccionado. |
| Interregnum | Dominio de estasis marcado o aura, según el modo. | Extracción de precisión de un bloque natural picable; no mueve ni activa un campo contra criaturas. |
| Worldloom | Excava una esfera de geología natural de radio 8. | Pasarela de hasta 9 bloques desde tus pies hacia delante, pagada con bloques inertes sin NBT de la mano secundaria. |
| Icarus | Perforación hacia delante. | Ascensor minero 1×2 que desplaza de forma segura al propio minero; no funciona montado o durmiendo. |
| Hollow Axiom | Excava roca en un volumen radial conservando las menas. | Despeja geología de las seis caras contiguas a la mena apuntada, preservando el núcleo. |
| Worldbreaker | Cortes direccionales, pozo vertical, cuña escalonada y selección regional; puede copiar otro pico desde el manual. | Ejecuta la utilidad minera del pico copiado. Necesita elegir origen primero. |
| Exodium | Lanza minera 13×9 hasta 48 bloques hacia delante. | Pozo octogonal de sección 5×5 hasta 32 bloques hacia abajo. |
| Iridium | Busca y extrae menas cargadas desde el centro de un volumen elipsoidal 29×15×29, por tandas. | Recupera hasta 96 drops de tus menas marcadas por Iridium, en radio 48. |
| Hellspec | Cantera de cinco pétalos de geología y menas naturales. | Chimenea 3×3 hasta 12 bloques por encima del objetivo. |
| Seam Ripper | Filón conectado de piedra natural del mismo material, hasta 256 bloques. | Barrido 7×7 de la cara de piedra natural apuntada; conserva menas y bloques colocados. |

Las secundarias no tienen acciones de combate. Las **primarias de campo, pasivas
defensivas y firmas de golpe preexistentes** no se han eliminado: no confundas la
restricción de X con una eliminación global de toda interacción con criaturas.

## Coste y potencia minera

- Daño base melee sin encantamientos: **4 puntos**, no los 25 anteriores. No es un
  límite universal al daño final de encantamientos, otros mods o efectos.
- Tier V, durabilidad base 32.768 y velocidad minera base 64; los perfiles de cada
  pico aumentan la velocidad en sus materiales especializados.
- Las menas extranjeras pueden reconocerse aun sin tags vanilla de herramienta.
  La revisión 441 y posteriores respetan requisitos explícitos de tiers superiores
  registrados en Forge; esto no sustituye una prueba con cada mod instalado.
- Por defecto, activar cuesta 2 de durabilidad y la principal recarga 1 segundo.
  La secundaria recarga al menos 5 segundos. Configuración y encantamientos pueden
  modificar costes o trabajo; SHIFT/manual muestran el perfil sincronizado.
- Una activación necesita dejar **al menos un punto de durabilidad**. Si no alcanza,
  repara el pico. Una secundaria rechazada por falta de operación no consume su
  durabilidad de activación ni su enfriamiento.

## Si una técnica no funciona

1. Conserva el pico original en la mano principal. Cambiarlo por una copia con el
   mismo NBT no permite reanudar su trabajo anterior.
2. Revisa objetivo, modo y material. Eventide necesita drops elegibles; Iridium
   necesita tus drops marcados; Worldloom requiere material en la otra mano y la
   primera celda de suelo libre; Worldbreaker necesita un origen seleccionado.
3. Espera el enfriamiento indicado. Repara si no queda durabilidad suficiente.
4. Para regiones, espera el análisis y confirma; no basta con marcar esquinas.
5. Si hay congestión de drops, recógelos y reanuda. Si falta un chunk, vuelve a
   cargarlo normalmente; las habilidades no fuerzan su carga.
6. Revisa permisos del servidor, modo de juego y límites de trabajos activos.
   Un rechazo no autoriza a saltarse un claim ni a continuar tras un cambio de permisos.

Las operaciones de área se reparten por ticks y comprueban cada bloque. Las rutas
se detienen ante sus barreras; las operaciones protegen fluidos, bedrock, máquinas
y celdas no autorizadas. Los modos regionales reducen la velocidad manual durante
selección/preparación/ejecución para evitar roturas accidentales, no la ponen a cero.
El seguimiento de bloques colocados no reconstruye el historial anterior a la
instalación del mod: no puede identificar toda construcción antigua.

Los efectos y sonidos son cosméticos limitados. Si se agota el presupuesto de
partículas, puede omitirse una señal sin cancelar una excavación autorizada. Una
captura fija de CI no demuestra la animación completa ni una medición de TPS.

## Galería vinculada a una versión

`tools/fetch_ci_evidence.py` recupera la evidencia con manifiesto de un run.
`tools/gallery_deliverable.py <carpeta-client-smoke> <salida-vacía>` valida los
13 retratos, el commit y los iconos exactos antes de crear el PDF de 13 páginas,
26 imágenes individuales, HTML, procedencia y ZIP con hashes. Requiere Pillow;
no compila el mod, no arranca el juego y no controla la interfaz del usuario.

Las colocaciones pagadas rechazan cambios de creativo/supervivencia durante un
callback de permisos o colocación: no dejan material gratis ni gastan un pago
antiguo. Los previews usan hasta 24 muestras distribuidas por todo el plan,
incluido su extremo final, sin aumentar el presupuesto de partículas.

El ascensor de Icarus se detiene si sales de su eje o un mod te teletransporta
fuera del avance esperado: no continúa cortando ni te arrastra a tu posición
anterior. Las partículas de sintonía Curios pueden omitirse por presupuesto sin
impedir las pasivas. Al reconectar sólo se sincronizan recargas con plazos válidos.

</details>
