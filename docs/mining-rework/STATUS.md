## Correcciones tras dev.1 — validadas en desarrollo, reforma global abierta

### Última integración completa aprobada: resistencia y hooks nativos del impulso de Faultsong

Fuente `985d02a1119f6ad06ab11f89c96bca5250431bef`, CI [47680708251](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/47680708251): **SUCCESS, 740 GameTests (340 actuales +400 históricos), 220 JUnit sin fallos, errores ni omisiones**. Evidencia descargada `/tmp/quake-hooks-approved`, conteos contra esa fuente y cuatro logs runtime estrictos limpios. Cliente real y servidor empaquetado completos; los 58 hashes protegidos siguen idénticos.

El impulso adicional de Faultsong escala por resistencia nativa vigente, sin borrar velocidad anterior ni cambiar daño24/ralentización/radio24/cap32/cooldown. Publica su propio LivingKnockBackEvent después del daño y slow: admite veto, reducción y redirección, rechaza valores no finitos y mantiene el máximo autorado aunque un listener amplifique fuerza. Revalida caster/objetivo tras el evento antes de añadir movimiento; traslados externos se conservan. Daño o efectos ya concedidos siguen siendo una activación pagada, no un reintento gratis. No reemplaza ni cancela retroactivamente el knockback propio del daño nativo.

Cuatro GameTests nuevos/24casos en esa misma fuente: doce casos de resistencia estable o cambiada en el callback de slow (nativo/copia ×0/.5/1), ocho políticas de evento (veto, mitad+redirigir, NaN, amplificación limitada) y cuatro traslados de caster/objetivo con reentrada rechazada. Se captura velocidad después del daño y antes del extra; el control de resistencia parte de velocidad no nula. La base3c718e5/CI47680516695 también está descargada y aprobada738, pero no se usa para acreditar los eventos posteriores. WorldbreakerChallenge revisado mantiene su veto/redirección nativo de aggro y no necesitó empuje artificial ni cambios de IA.

Sustituye pendientes738/740 hasta985d02a, incluyendo regresiones anteriores de movilidad/calzada. No acredita compatibilidad universal con listeners, nuevos poderes, balance final ni rendimiento FPS/TPS. **El JAR directo publicado sigue siendo fuente0faf4ba/727 y no contiene estas mejoras posteriores.** No publicación nueva ni cierre global de reforma; los cambios documentales posteriores no se atribuyen a esta CI.

### Integración anterior aprobada: Worldloom reanuda calzadas y conserva intención de diseño

Fuente `db3fe0606098ec1be491f06aed52a390bbe06d3a`, CI [47671686421](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/47671686421): **SUCCESS, 736 GameTests (336 actuales + 400 históricos), 220 JUnit sin fallos, errores ni omisiones**. Evidencia descargada `/tmp/worldloom-design-approved`; conteos contra esa misma fuente, cuatro logs runtime estrictos limpios, cliente real y servidor empaquetado completos. Los 58 hashes congelados siguen idénticos.

Worldloom acepta tramos existentes del estado exacto elegido, con permiso y despeje comprobados; sólo los huecos se encolan y pagan mediante el colocador nativo ya existente. No reemplaza el suelo previo ni borra su procedencia. Se conserva la planificación de fila completa y el límite de64filas/192celdas. Material distinto, techo obstruido o tramo denegado detiene la planificación. La dirección horizontal, ancho y pendiente semántica se revalidan después de callbacks y antes de arrancar; no se construye usando una intención anterior a un giro/cambio externo. Mirar alrededor después de aceptar el trabajo conserva el comportamiento de la cola.

En esta fuente están aprobados cuatro GameTests nuevos: cuatro caminos estrechos/anchos nativos/copiados con pagos exactos de huecos; permiso denegado sobre suelo existente sin consumo; dieciséis escaleras (cuatro direcciones × ascenso/descenso × nativo/copia) con un solo bloque faltante pagado; siete mutaciones durante callbacks (origen/modo/posición/pago/dirección/ancho/pendiente), todas sin cola/cobro/cooldown y sin sobrescribir cambios externos. Incluye también las mejoras de losas aprobadas en732. La aprobación previa 0004d37/CI47670920403 tiene igualmente736, pero no se utiliza para acreditar los tres últimos casos de intención geométrica.

Sustituye pendientes734/736 hasta db3fe06. Hellspec conserva su transacción atómica revisada: no se relajaron límites ni preservación de datos/recipientes. Sin benchmark FPS/TPS, compatibilidad universal o cierre global. **El JAR directo ya entregado sigue siendo la fuente0faf4ba/727; esta ampliación no está en esa descarga ni la reemplaza silenciosamente.** Los cambios documentales posteriores no se atribuyen a esta CI.

### Integración anterior aprobada: movilidad segura sobre losas

Fuente `44ad965f1e41456c0120c27e29bc16843a790b77`, CI [47668391622](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/47668391622): **SUCCESS, 732 GameTests (332 actuales + 400 históricos), 220 JUnit sin fallos, errores ni omisiones**. Evidencia `/tmp/slab-launch-approved`, conteo contra esa fuente y cuatro logs runtime estrictos limpios. Cliente real y servidor empaquetado completos. Los 58 hashes congelados permanecen idénticos.

Axiom puede usar alturas de losa inferior, superior y doble, con ruta despejada y apoyo seco bajo toda su huella. Ícaro busca apoyos laterales a media altura y puede despegar desde una losa inferior colocada sin minarla ni borrar su procedencia. La excepción de arranque sólo afecta a la losa seca que queda debajo del cuerpo: agua y techo colocado siguen rechazados sin coste. Ambos movimientos rechazan rosa del Wither y disparadores de dimensión como rutas automáticas. No hay modificación de terreno para crear apoyos, phasing, subida de límites, chunks cargados bajo demanda o eliminación de guardia de caída.

Los cinco GameTests nuevos verifican soporte geométrico exacto/rechazos, seis saltos nativos/copiados, ascenso físico con salida a losa, cuatro obstáculos de daño/portal y seis arranques secos/inundados/bajo techo. Todas las regresiones previas del repertorio están en esta integración. Sustituye los pendientes 730/731/732 hasta esa fuente; no acredita balance universal, rendimiento causal o cierre de reforma.

**Entrega separada:** el enlace directo publicado a petición del usuario sigue siendo el binario exacto de fuente `0faf4ba` / CI47568218040, 727 GameTests. Estas mejoras posteriores NO están en ese JAR; no se ha reemplazado silenciosamente un archivo ya entregado. Los cambios documentales posteriores tampoco se atribuyen a la CI de 732.

### Integración anterior aprobada: leases de campos copiados

Fuente `0faf4ba3bcf2029d9bd3e59689c6d9260b5cae00`, CI [47568218040](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/47568218040): **SUCCESS, 727 GameTests (327 actuales + 400 históricos), 220 JUnit sin fallos, errores ni omisiones**. Evidencia descargada `/tmp/field-lease-approved`; conteos contra esa misma fuente y cuatro logs runtime estrictos limpios. Cliente real y servidor empaquetado completos. Los 58 hashes protegidos siguen idénticos.

En esta misma fuente están aprobados los 21 casos nuevos de lease de campos copiados: nueve retags previos (tres campos × origen/modo/retirada), tres cambios durante el primer efecto de Stasis, seis cambios durante permisos de criaturas ya congeladas (escaneo par/mantenimiento impar), y tres controles positivos de bolsa/desgaste/NBT ajeno. Al invalidar origen/modo, pertenencia/telemetría/relocate no autorizan el campo anterior, los callbacks no pueden conceder los efectos restantes ni volver a fijar criaturas, y el siguiente tick libera el campo. Las modificaciones no semánticas del stack conservan la habilidad y los materiales. La liberación conserva el contrato existente de restauración de impulso, sin teletransportar a la captura anterior.

La misma ejecución integra los 21/19 casos de cancelación del repertorio y los cambios de modo/copia aprobados en e71a98d. Sustituye pendientes de 725/726/727 hasta 0faf4ba; no convierte los conteos en mecánicas nuevas ni acredita rendimiento causal, balance completo o compatibilidad universal. La invalidación semántica añadida es sólo para campos creados con Worldbreaker; las herramientas nativas conservan la excepción explícita y los originales Iridium/Strata/DropRecall permanecen intactos. No publicación de JAR ni cierre global de reforma. Cambios documentales posteriores no se atribuyen a esta CI.

### Integración anterior aprobada: modos, copias persistentes y cancelación

Fuente `e71a98dc665b1d66ff4114cfc6fd3f71678421a1`, CI [47564727464](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/47564727464): **SUCCESS, 723 GameTests (323 actuales + 400 históricos), 220 JUnit sin fallos, errores ni omisiones**. Evidencia descargada `/tmp/air-mode-approved`; conteo contra esa misma fuente y cuatro logs runtime estrictos limpios. Servidor empaquetado y cliente real completos.

Esta ejecución integra cancelación inmediata de recuperaciones/campos/vuelo/marcas al seleccionar origen Worldbreaker, guardia contra selección reentrante durante liberación de Stasis, preservación de cambios externos y revalidación del cambio de modo nativo tras callbacks. Confirma 21 cancelaciones de primarias en el tick de activación y 19 de colas pausadas, con tres ticks posteriores sin trabajo residual; ambos sentidos del cambio de modo aéreo de Ícaro detienen impulso y mantienen guardia de aterrizaje. No se retira la guardia para forzar una cancelación aparente.

Marcadores de esta ejecución: `ROSTER_EMERGENCY_CANCEL profiles=21 paused=false subsequent_ticks=3 stale_work=0` y `profiles=19 paused=true subsequent_ticks=3 stale_work=0`. Los casos de callbacks de Stasis y las transiciones de campos Eventide/Crucible están en la misma fuente aprobada. Los 58 hashes congelados siguen idénticos. Sustituye notas pendientes hasta e71a98d; los números no equivalen a habilidades nuevas, mejoras FPS/TPS medidas, balance resuelto ni compatibilidad universal. No publicación de JAR ni cierre global de reforma. Los cambios documentales posteriores no se atribuyen a esa CI.

### Integración anterior aprobada: materiales, menú y formas autoradas
Fuente `ae200e750944f03276efaba3935fb0d17d43a520` / CI [47459916224](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/47459916224) **SUCCESS712GT=312actuales+400históricos/220JUnit**, sin fallos/errores/omisiones. Evidencia `/tmp/authored-approved`, conteo contra fuenteexacta y cuatro logs runtime estrictos limpios. Servidor empaquetado y cliente real completos.

Marcadores en esa mismaejecución: AUTHORED_TEMPLATES ordered_cases=60 live_wings=8 live_fans=4 legacy_forms=preserved; ROSTER_MATERIAL_BOUNDARY profiles=21 accepted=84 rejected=84 world_duplicates=0; ROSTER_POUCH_MENU profiles=21 invalid_clicks=inert partial_inventory=exact full_inventory=returned equal_replacement=revoked reopen=exact. Sustituye notas pendientes de estos tres bloques; no implica712habilidades niFPS/TPS/red/balance globalacreditados. Sin nueva publicación.

### Frontera de materiales del repertorio aprobada — ampliaciones posteriores separadas
Fuente `4fe35234437112bebd12b5822523fad74fdbcaa9` / CI [47459075274](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/47459075274) **SUCCESS710GT=310actuales+400históricos/220JUnit**, sin fallos/errores/omisiones. Evidencia `/tmp/materials-approved`: conteos revalidados contra fuente4fe3523 (no contra HEAD712), cuatro logs estrictos limpios, servidor empaquetado y cliente real completos. ROSTER_MATERIAL_BOUNDARY profiles=21 accepted=84 rejected=84 world_duplicates=0. Oncefuentesnativas+10copiasválidas, botínSedaexacto dearenisca/areniscaroja/terracota/terracotaroja yrechazo deagua/lava/bedrock/cofre sinmutarherramienta.

Menú9e3e9f7/CI47459795641 también SUCCESS711GT/220JUnit, evidencia `/tmp/menu-roster-approved` revalidada con311actuales+400históricos y cuatro logs estrictos limpios. Integraciónposterior completa ae200e7/CI47459916224 ya aprobada abajo; la aprobación710 no se usa para acreditar cambios posteriores. No publicación ni cierre de reforma/rendimientocausal/balance.

### Curios: contexto estable entre efectos, pendienteCI
CuriosEffectActive revisado para todas las once identidades y sus copias: conserva mundo/posición/noespectador entre callbacks de cada efecto y al terminar. Antes sólo revalidaba slot/copia/vida, pudiendo completar efectos restantes tras traslado deljugador. Mantiene primerbeneficio ya concedido y cooldown200, no devuelve ni fuerza posición. Iridium/Strata (también sus perfiles copiados) conservan explícitamente validación anterior; no se alteran sus originales silenciosamente.

UnGT recorre21casos válidos (11nativos+10copias; autocopiaWorldbreaker inválida excluida): mueve jugador dentrodeMobEffectEvent.Added, exige callbackúnico/efectonativoúnico/cooldownfuente/no reintento gratis tras restaurar posición/cero trabajos/cero impulso/terreno y manos intactos. GatePython protege excepciónoriginal y orden delcommit. Esperado709GT=309actuales+400históricos/220JUnit, pendienteJavaCI;203Python(1skip)/25recursos locales. Sin nueva habilidad ni publicación, no benchmarkFPS/TPS.

### Copia de construcción: lease dentro de colocación aprobado
WorldSafety.placePaidBridge ahora captura el origen/modo copiado antes del claim y lo revalida tras permiso y EntityPlaceEvent. Antes la cola detectaba retag sólo después de apply y podía haber colocado/pagado una celda con una copia revocada. Snapshotrollback existente restaura sólo el bloque todavía propiedad de la transacción; nunca revierte datos externos de copia ni consume pago al rechazar. Sólo ruta bridge con headroom; otros placers y originales protegidos conservan contrato.

UnGTnuevo/4casos cambia origen o modo deWorldbreaker durante permiso o colocación, exige callbackexacto1, cola terminada, aire restaurado,8materialesintactos y retagexterno conservado. Fuente `e5d91cc360255122941290e88b8118832ae7f1c1` / CI [46811238753](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/46811238753) **SUCCESS707GT=307actuales+400históricos/220JUnit**, sin fallos/errores/omisiones. Evidencia `/tmp/bridge-approved`, cuatro logs runtime estrictos limpios, servidor empaquetado y cliente real completos. Local202Python(1skip)/25recursos aprobados. No cambia alcance/forma/potencia ni publicaJAR.

### Revisión conjunta de objetivos — aprobada en c7f1995
Revisadas rutas vigentes de las once fuentes rediseñadas y copias: Alba/restauración, Faultsong/onda, Eventide/velo, Paradox/proyectiles, Stasis/barrera y aguja, Worldloom/construcción pagada, Ícaro/alas y vuelo físico, Axiom/ruta libre, Exodium/marca nativa, Hellspec/receta y Worldbreaker/desafío. No se sustituyen sus identidades por un excavador universal; Iridium/Strata siguen protegidos. La revisión de código no sustituye las pruebas runtime ni balance en juego.

Dos huecos concretos corregidos y aprobados: Alba congelaba origen del lanzador pero no posición de cada aliado a través del claim/curación/efectos; Faultsong tampoco congelaba posición del hostil entre claim/daño/slow/impulso. Un callback podía moverlo dentro del radio y recibir etapas restantes en posición no autorizada. Ahora cambios de posición/alianza/elegibilidad cortan etapas posteriores. Beneficios/daño ya concedidos permanecen nativos y conservan cooldown, sin rollback destructivo ni reintento gratuito. También aplica a copias. Otras rutas dirigidas revisadas (Eventide/Paradox/Exodium/Desafío) ya conservan snapshots tras claims; movimiento/construcción/receta tienen sus propias revalidaciones, no se cambian sin defecto demostrado.

DosGT nuevos,12casos nativo/copia×3fronteras×2habilidades: mover objetivo durante permiso, daño/curación y añadido deefecto. Exigen exactamenteunamutación, ausencia deetapas posteriores y cooldown. Faultsong fixture usa resistencia nativa al retroceso para aislar su impulso propio, sin cancelar daño ni eventos. Fuente `c7f19957593ca74cc902f5ede6cfc40a9db09f9e` / CI [46793441960](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/46793441960) **SUCCESS706GT=306actuales+400históricos/220JUnit**, sin fallos/errores/omisiones. Evidencia `/tmp/targets-approved`, cuatro logs runtime estrictos limpios, servidor empaquetado y cliente real completos. Modelos/texturas/daño/radios/cantidades originales sin cambios. Guía pública actualiza referencia704GT, no promete reforma global ni rendimiento causal resueltos.

### Once primarias: coherencia visible aprobada en c7f1995
Tarjetas breves y ambos tooltips de11identidades cotejados enEN/ES/es_uy. Corrige Faultsong (ya no cruzpequeña sino frentesísmico32) eÍcaro (ya noespaciohorizontal sinoalasascendentes32). Los otros nueve perfiles ya eran coherentes; gatePython protege los33grupos deconsumidores. Clavelegacytooltip.secondary.* conserva su significado real de descripciónprimaria. Local202Python(1skip)/25recursos; render de esta fuente ya incluido en CI46793441960 SUCCESS. No cambia arte,formas,cantidades,originales ni secundarias. Integración706GT/220JUnit de esta fuente aprobada, sin cierre del balance global.

### Sincronización, controles y minería manual continua aprobados
Fuente `10b8d1f11fca8028b3a58d70f2d688984c514e2a` / CI [46739493375](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/46739493375) **SUCCESS**. Evidencia verificada en `/tmp/continuity-approved`: **700GT=300actuales+400históricos**, **220JUnit** sin fallos/errores/omisiones; servidor empaquetado y cliente real completos. Cuatro logs runtime pasan detector estricto, conteos revalidados contra fuente10b8d1f antes de añadir tests nuevos. Incluye eliminación deHUDobsoleto, controles preflight, once tarjetas breves de secundarias reales en3idiomas y preservación de rotura manual ante cambios propios debolsa/UI. Los cambios de encantamientos/identidad/modo/copia/datosajenos sí reinician. Originales/modelos/texturas intactos.

### Guardias aéreas y firmas retiradas aprobadas
Fuente `a1b1f2be99f9a47efa02216ab3513f3f3e51fa8f` / CI [46756926453](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/46756926453) **SUCCESS**. Evidencia `/tmp/effects-approved`: **703GT=303actuales+400históricos**, **220JUnit** sin fallos/errores/omisiones; cuatro logs runtime pasan detector estricto. Servidor empaquetado y cliente real completos.

Mantenimiento de caída lenta de guardias aéreas usa buffer40/20 en vez de refrescar por tick. Guarda de caída, expiración y física siguen activas; efectos externos másfuertes/largos/infinitos no reciben refrescos propios. TresGT comprueban60ticks con3..4callbacks y protección continua en vuelo cancelado/cola, y conservación de efectos externos. Once firmas omiten geometría/audiencia de emisión retirada, conservando VFX actuales y originales. No equivale a medir ahorroTCP/FPS/TPS ni autoriza publicación/reforma final.

### Ráfagas vivas aprobadas; ampliación de conservación de botín pendiente
Fuente `901865cb6744fd2e71811fa6cdc50964ddfbbb11` / CI [46769413566](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/46769413566) **SUCCESS**. Evidencia `/tmp/burst-approved`: **703GT=303actuales+400históricos**, **220JUnit** sin fallos/errores/omisiones; cuatro logs runtime estrictos limpios, servidor empaquetado y cliente completos. Cast y feedback de excavación resuelven el registro de partícula una vez por ráfaga, después de aceptar presupuesto, no una vez por punto. Mismas coordenadas, variante, cantidades, destinatario y presupuestos; ningún asset modificado. No es una mediciónFPS/TPS.

Botín encantado aprobado: fuente `0557bb2eb9830b1eaf217cb852fb3b091172bac0` / CI [46780545065](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/46780545065) **SUCCESS703GT/220JUnit**, sin fallos/errores/omisiones; cuatro logs estrictos limpios en `/tmp/enchanted-approved`. Marcador POUCH_ENCHANTED_ROSTER sources=11 cases=22 save_load=exact world_duplicates=0. Cubre transacciónWorldSafety.mine, no sustituye controles/geometrías de cada habilidad.

**Aprobado:** fuente `b63ebd00a3b1687ba78922c068644ce2d96949da` / CI [46789118021](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/46789118021) **SUCCESS704GT=304actuales+400históricos/220JUnit**, sin fallos/errores/omisiones. Evidencia `/tmp/templates-approved`, cuatro logs runtime estrictos limpios, servidor empaquetado y cliente real completos. Huellas de SignatureExcavation reutilizan132plantillas relativas inmutables (11fuentes×6direcciones×2variantes); activación sólo traslada celdas, sin volver a generar candidatos/ordenarlos. No conserva posiciones absolutas, mundos ni jugadores. Originales mantienen generador previo; rutas especiales deÍcaro/Stasis no se sustituyen por firmas. NuevoGT compara coordenadas y orden con algoritmo anterior independiente,3semillas (cero/negativa/cerca delborde),6direcciones,2variantes y fuentes decompatibilidad; salida noaliasa seedmutable ni plantillas. EquivalenciaForge aprobada: SIGNATURE_TEMPLATES ordered_cases=828 seeds=3 directions=6 variants=2 compatibility_sources=included. Local201Python(1skip)/25recursos y58hashes congelados intactos. Sin publicación, cambios de potencia/forma/loot ni afirmaciónFPS/TPS.

### Salida física de Ícaro, pasivas y tiempos aprobados
Fuente `cffb4944a3584bf945414f85d7fdc422b44b4b8d` / CI [46537226546](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/46537226546) **SUCCESS**. Evidencia descargada en `/tmp/surface-final`: **692GT=292actuales+400históricos**, **220JUnit** sin fallos/errores/omisiones, servidor y cliente15variantes/30tooltips/bolsaviva completos; cuatro logs runtime pasan detector estricto. Revalidado contra conteo exacto de fuente cffb494 antes de añadir tests nuevos.

Ícaro: prueba nativa57materiales/rise64/104ticks y cliente53materiales/rise59.999875/maxStep1.100000, salida fuera del eje y aterrizaje arriba (ya no acepta volver al fondo). Claims de suelo y reemplazo por lava no pueden provocar impulso lateral. Los once perfiles nativos de pasivas y copias usan validación de slot, tiempos de secundarias coherentes con guía/reingreso. Las ejecuciones35e6f5f/46537110432 y ea3a51a/46536793953 también SUCCESS.

Fallo anterior08a31fe/46535369705 sigue registrado: no se identifica retrospectivamente su causa. El nuevo diagnóstico de cffb494 dice generated_above_old_cutoff=0; por tanto no demuestra que el terreno superior causara aquel fallo. Aislamiento de columna sigue siendo defensivo y la aserción57 permanece estricta.

Bloque deHUD ahora incluido en10b8d1f/46739493375 aprobado: once herramientas rediseñadas dejan de sincronizar contadores delHUD retirado. Limpia diez campos propios obsoletos y conserva bolsa/datosajenos/guía/modos/cooldowns reales; Iridium/Strata retienen telemetryprevia. No es una afirmación de reducción medida deTCP ni mejoraFPS/TPS. Sin publicación ni reforma final aprobada.

### Revalidación conjunta de controles y velocidad aprobada
Fuente `fe0a46a308e64639c951a916b9db66d7b015e5f0` / CI [46508351574](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/46508351574) **SUCCESS**. Evidencia descargada y verificada en `/tmp/roster-ok`: **685GameTests (285actuales+400históricos)**, compilación y218JUnit sin fallos/errores/omisiones. Logs de ambos shards, servidor empaquetado y cliente pasan el detector estricto. Cliente real confirma15variantes interactivas/30tooltips (13picos, más Ícaro/Stasis), todas las secundarias y bolsa viva10renders20diamantes/5oro. Los modos legacy retirados ya no inflan el recorrido ni se anuncian como habilidades.

Incluye guardas de intención previas a callbacks para11rediseñados y copias, controles vivos coherentes con guía, rechazo de modos retirados sin cancelar trabajo y recuperación de velocidad manual ante etiquetas antiguas. Originales/modelos/texturas intactos. CI anterior aeeb163/46508288665 falló por una aserciónPython de texto de cabecera desactualizada; fe0a46a ajusta esa expectativa a las variantes reales, no rebaja runtime.

Seguimiento histórico de esos bloques:08a31fe falló antes de los dosGT de salida lateral;35e6f5f y cffb494 ya aprueban692GT/220JUnit y cliente. Consulte la revalidación superior para no confundir ese fallo anterior con HEAD.

### Auditoría de activaciones parciales, ya incluida en CI aprobada
`6340e66` y `3b6ce0e` corrigen reintentos gratuitos tras callbacks nativos en Alba/Faultsong/Paradox: una vez iniciada la restauración, intento de daño autorizado o reescritura de proyectil, interrupciones posteriores cortan los objetivos/efectos restantes sin omitir cooldown. CuatroGT nuevos comprueban movimiento/desarme tras curación, movimiento tras daño y segundo claim tras devolver una flecha. Fuerza/radios/arte/Curios/originales no cambian. CI46440305401/3b6ce0e SUCCESS674GT; también incluida en la revalidación conjunta fe0a46a/685GT. Local191Python(1skip),25recursos y escaneo de secretos pasan.

Última integración anterior también aprobada: `47faa0400aa2c64d0c51ef596654ad6ca5ad1e8d` / CI46355634849 SUCCESS670GT y cliente completo; evidencia `/tmp/latest-reform`, incluidas capturas reales de las nuevas secundarias. No atribuir ese éxito a las cuatro regresiones nuevas.

Última ejecución completa aprobada: `369401f3db9282e042a23eb312610f71654c5d66`, CI [46353781295](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/46353781295) **SUCCESS**. Compilación/218JUnit, **670GameTests** (270actuales+400históricos), ambos procesos cierran sin errores, servidor empaquetado y cliente real completos. Evidencia `/tmp/shardok`, conteo total670 y logs estrictos revalidados tras descargar.

Cliente confirmó otra vez `EVENTIDE_VEIL_OK nativeTargetAttempts=40 removalAllowsTarget=true damage=none terrain=intact drops=unmoved`, `EXODIUM_JUDGMENT_OK windupObserved=true nativeHealth=138.56 terrain=intact` y `WORLDBREAKER_CHALLENGE_OK nativeTarget=true weakness=true absorption=40 resistance=4 damage=none terrain=intact`. El veto nativo de daño con relojexacto está incluido en270actuales; ningún test retirado para obtener verde.

Resueltos en esta ejecución: aislamiento del hook cancelable de Exodium y cierreOOM del harness mediante procesos/mundos separados (no sólo aumentarheap). Los commits posteriores hasta47faa04 sólo cambian generación de fixtures, documentación y prioridad de capturas en exportación, no mecánicas/resourcesdeusuario; no atribuir automáticamente el SUCCESS de369401f a sus nuevas validaciones. Sin publicación ni reforma global cerrada.

Seguimiento posterior `cb2bce2`/CI46346343529 **FAIL**: al añadir tres regresiones de Exodium, falla únicamente `nativeHurtCancellationPreventsDamageWithoutRetry`. El mensaje original no distingue hits/salud/job, por lo que se amplía diagnóstico antes de modificar la habilidad o rebajar la aserción. Pared durante windup y retag de copia pasan. CI46347318904/fb7de8a (heap del harness) todavía en curso; no atribuirle el éxito anterior. No nueva publicación ni cierre de reforma.

Seguimiento `542f8f7`/CI46352025004: **los670GameTests requeridos pasan**, incluido veto nativo de daño con relojexacto; después el proceso falla por OOM en cierre nativo. No es éxito global ni acredita cliente deHEAD. `369401f`/CI46353781295 resolvió ese cierre con270actuales y400históricos en procesos/mundos separados, cobertura estricta y fixtures fuera delJAR. El aumento3G por sí solo no lo arregló.

Avances posteriores al primer bloque Ícaro/Stasis/Faultsong:
- **Alba/Renacer Solar**: curación nativa y protección de portador/equipo, sin radar/minería; CI46208593699/078b2cd SUCCESS633GT, cliente `SOLAR_RENEWAL_OK health=20.0 cleansed=true protected=true terrain=intact`.
- **Worldloom/Calzada tejida**: construcción pagada de mano secundaria, puentes/escaleras/hasta3ancho, no minería; CI46216566334/d58007b SUCCESS y regresiones en CI46216867506/2b06465 SUCCESS641GT. Cliente `WORLDLOOM_CAUSEWAY_OK placed=9 paid=9 reserve=64 obstacle=intact`.
- **Paradox/Inversión causal**:32proyectiles entrantes/16bloques, mismas entidades y daño nativo, no transmutación/speedlock; CI46216867506/2b06465 SUCCESS641GT, `PARADOX_REVERSAL_OK returnObserved=true nativeHit=true enemyHealth=19.105455 terrain=intact miningSpeed=128.0`. Impacto físico al emisor, no sólo setter de velocidad.
- **Axiom/Salto del vacío**:movimiento propio hasta48 con ruta/cuerpo/suelo seco seguro y permisos/eventoForge, no atraviesa muros ni altera terreno; CI46219996545/eaebf7b SUCCESS648GT, `AXIOM_VOIDSTRIDE_OK distance=48.0 stableFloor=true terrain=intact`. Ícaro continúa sin TP.
- **Hellspec/Forja infernal**:receta nativa de horno en mismo slot offhand1..64, sinXP/combustible ni minería; rechazo intacto de datos especiales/restos/overflow, mantiene outputNBT y eventos nativos. CI46288047806/92d7bb7 SUCCESS653GT, `HELLSPEC_FORGE_OK input=64 output=64 reserve=32 pouch=16 xp=unchanged terrain=intact`.
- **Eventide/Velo nocturno**:estado personal de20s e invisibilidad/visiónnocturna, pulso32perseguidores24bloques y guard de targetnativo sin scanner por tick; sin dominio mundial/daño/invulnerabilidad/imán. Aprobado en CI46346248750 con clienteX y40intentos nativos; al quitar invisibilidad permite target otra vez.

Últimas secundarias implementadas y aprobadas en f551ba5 (regresiones posteriores aún abiertas):
- **Exodium/Sentencia estelar**: objetivo hostil bajo mira48, señal12ticks y daño nativo64 sin terreno; cancelación por obstáculo/herramienta/retag, claims y lease de copia. Tests y escenaX aprobados en CI46346248750.
- **Worldbreaker/Desafío del titán**: propia sin copia provoca32hostiles32bloques con target nativo y DebilidadV10s; protección personal ResistenciaIV/AbsorciónX20s. Sin cola/daño/dominio; copias siguen secundariafuente. Tests y escenaX aprobados en CI46346248750.
- **Eventide**: fixture sin imán corregida en adbfcc5 para eliminar velocidadaleatoria inicial del drop; diagnóstico de cada condición añadido. Corrección confirmada por cliente en CI46346248750.

Pendientes concretos: validar cambios posteriores de exportación/fixtures y revisar calidad jugable de primarias, no sólo formas y tests. Originales Iridium/Strata y assets congelados. Sin garantías globalesFPS/TPS/compatibilidad universal ni publicación parcial.

Primer bloque corregido, conservado como evidencia histórica de fe04b3e (CI46201040063 SUCCESS629GT, `/tmp/quakeclientok`):

- **Ícaro:** primaria de alas autoradas restaurada antes de interceptores; prueba distante12frente/8lateral/4arriba. Secundaria asciende físicamente hasta altura de superficie retenida al excavar, con límite temporal/bordes/claims/fluidos/irrompibles conservados. Cliente survival atraviesa53capas continuas, sube61.592921151501486 en total, paso máximo1.3076000118255422;53cobblestone exactos recogidos (0mundo/53inventario), aterriza sin daño. Guard independiente del empuje/cancelación y con vencimiento/consumo al aterrizar; noTP.
- **Éxtasis/Stasis:** restaurada barrera fija/móvil original autorada. Ambos modos producen `STASIS_BARRIER_OK remaining=1199`, sin cola minera. No se confunde campoactivo con campo invisible: conserva red de frontera visible y efectos previos.
- **Faultsong:** primaria frente sísmicoFAN amplio (prueba20frente/16lateral). Secundaria onda de choque, no excavación: daño24 nativo antes de armadura/eventos, lanzamiento y ralentizaciónV5s, radio24, máximo32hostiles y consulta1024; no jugadores/animales/aliados ni terreno. Los629GT incluyen40hostiles→32alcanzados, permiso de objetivo denegado y callback con movimiento/reentrada. Cliente survival con X/red aceptada informa `FAULTSONG_QUAKE_OK health=76.96 y=100.0 slow=true terrain=intact animal=intact`; aserción observa impulso vertical positivo o subida, no exige altura arbitraria tras13ms. Sin explosión real ni loot añadido.
- **Mano/pico:** `shouldCauseReequipAnimation` ignora cambiosNBT de estado/progreso/finalización; slot/ítem distintos siguen animando. Regresión aprobada; no constituye medición visual de todos los clientes/modpacks.

Fallos previos no se ocultan: CI45824957713 pasó624GT pero cliente rechazaba barreraStasis por contrato obsoleto; CI46180573776 falló cuatro casosFaultsong (tres exigían secundaria minera rechazada, uno fixture remoto con entidades no necesariamente consultables). Corregidos contratos preservando cooldown/eco/cancelación/sin cargar remotos y fixture de combate nativo en área cargada; nueva CI completa aprobada.

**Pendiente:** rediseñar las demás secundarias todavía equivalentes a primarias y revisar sus identidades/impacto jugable. No afirmar que estas validaciones prueban balanceOP, TPS/FPS ni compatibilidad universal. No nuevas texturas/modelos ni cambios a originalesIridium/Strata. No publicar alpha.60 ni reemplazo parcial de la reforma.

## Estado histórico de la descarga dev.1 (no incluye las correcciones anteriores)

## Reforma 7 — dev.1 publicada para prueba solicitada; revisión global aún abierta

Última fuente probada `7ac57b865208098355fc88f6121b49aea58029bb`, CI `45493428135` **SUCCESS**: 218 JUnit (0 fallos/errores/omisiones), **620 GameTests**, servidor y cliente real (32 escenas históricas/64 tooltips, no 32 habilidades nuevas). Evidencia descargada y examinada. `POUCH_MENU_OK` físico, Curios sin minería, Ícaro abre ambos techos, Worldbreaker brecha acotada, loot nativo Worldloom. Modelos/texturas y originales Iridium/Strata conservados.

JAR exacto probado y publicado como prerelease solicitada: `special-pickaxes-1.20.1-7.0.0-dev.1.jar`, **1010605 bytes**, SHA256 `6f64e4bb2edd22be02aa96de1da1e6971f75cdac4f5c5c018a706293b42f1237`. Alpha.59 queda como descarga anterior; no representa este rediseño. Alpha.60 no se publica.

### Bolsa: comprobación controlada

Misma huella Worldbreaker de **96 bloques**:

| Captura | Botín en mundo | Botín guardado | Entidades ítem añadidas |
|---|---:|---:|---:|
| Desactivada | 96 | 0 | 96 |
| Activada | 0 | 96 | 0 |

Conservación exacta y reducción de entidades confirmadas en el mismo escenario. Se preservan loot nativo Seda I/Fortuna III (regresión aprobada), overflow y datos especiales fuera de captura. Esto NO evita construir el objeto Java ItemEntity antes del evento ni prueba compatibilidad universal con listeners posteriores. Consultas NBT dejan de clonar toda la lista por cada slot; escrituras siguen copy-on-write y preview/retirada no comparten prototipos (regresión aprobada). Menú real revisado: título corto cabe, apertura/cierre físicos correctos.

### Escrituras de bolsa sin clonación profunda de entradas ajenas

Cada escritura aceptada sigue reemplazando la lista (token del menú), pero comparte sólo para lectura interna las entradas ajenas y clona la modificada. Se deserializan prototipos desde copia NBT para aislar normalización/capacidades. Regresiones aprobadas de snapshots previos, 400 operaciones contra modelo, guardado/carga independiente y tres páginas/compactación 3→2 con 12 retiradas exactas y otras 52 entradas intactas. No cambia capacidad/formato ni elimina la sincronización vanilla. Cotejo general y límites abiertos en `ACCEPTANCE-7.md`.

### Cooldown Curios ante activación parcial

Los once perfiles rediseñados reservan cooldown antes del primer callback de efecto. Si un mod revoca equipo o retaggea una copia durante el primer bonus, se aborta el segundo y queda el cooldown de la fuente activada: reequipar/restaurar copia no repite gratis el beneficio parcial. Regresiones aprobadas de Hellspec revocado y copia Ícaro retaggeada, incluido retry normal al expirar. No se borran efectos fusionados con los de otros mods. Iridium/Strata mantienen orden previo por protección explícita; no se cambia duración, nivel ni repertorio de efectos.

### Cola de excavación sin feedback retirado

SignatureExcavation ya no entra en la rama de feedback legacy cada cuatro ticks: consumía preparación/presupuesto aunque terminaba en emisores retirados sin salida. Los impactos/finales visibles actuales siguen en AbilityVfx y las rutas Iridium/Strata/otros programas no se cambian. Regresión de las once firmas confirma objetivo roto, job terminado y presupuesto cosmético legacy intacto. No reduce paquetes de esa rama (ya no emitía) ni demuestra por sí sola FPS/TPS.

### Menú actualizado durante uso

Bolsa abierta actualiza cantidades, nuevos materiales y preferencia durante broadcasts vanilla. Usa token interno de la lista copy-on-write: 20 broadcasts sin cambios no reconstruyen stacks visibles; cambios ajenos a almacenamiento tampoco. Si al hacer clic se detecta contenido cambiado desde la vista servidor, sólo refresca para no retirar silenciosamente otro material desplazado al mismo índice. Una segunda pulsación sobre la vista actual retira exactamente una vez. No sustituye stateId vanilla ni cubre mutaciones crudas in-place por terceros fuera de la API.

### Búsqueda de material optimizada

Inserción resuelve IDs mediante el registro y sólo reconstruye el prototipo del tipo coincidente; ya no crea stacks/capacidades de los otros tipos al recorrer la bolsa. Se mantiene validación completa de la coincidencia y copy-on-write. Regresión de 64 tipos aprobada: coincidencia en última entrada con ID antiguo sin namespace, otras 63 entradas intactas y retirada exacta. No hay caché que quede obsoleta ni porcentaje de TPS/FPS declarado.

### Saturación verificada

64 tipos × 4096 = **262144 unidades almacenadas**, 256 inserciones rechazadas sin modificar contenido. Una firma de 96 bloques termina con bolsa saturada: los 96 drops nativos quedan en el mundo, sin pérdida, duplicación ni pausa. Inserciones rechazadas ya no clonan la lista completa NBT; escrituras aceptadas conservan copy-on-write. Resultado confirmado por `POUCH_SATURATED` en el último CI. No hay cifra de TPS/FPS atribuible a este cambio.

### Carga simultánea verificada

Ensayo de ocho firmas, 768 bloques por ronda, cuatro rondas alternando captura: 47 ticks de planificador en todas, máximo 128 intentos/tick (límite 192), botín exacto y entidades 768→0. Tiempo acumulado de WorkQueue.tick: sin bolsa 46.106/47.801 ms, con bolsa 51.055/49.544 ms; máximos individuales 7.804/7.893 y 10.953/7.580 ms respectivamente. No demuestra ahorro de CPU inmediato ni TPS/FPS; no incluye ticking posterior de ítems ni red real. Método, tabla completa y límites en `PERFORMANCE-7.md`.

### Física posterior verificada; tiempos no concluyentes

Ensayo ABBA con 70 ticks naturales por ronda conserva 96 unidades en todas: sin bolsa quedan 24–25 entidades por fusión natural, con bolsa ninguna. 50 intervalos de tick de nivel medidos por ronda; hay deriva temporal pronunciada, y la última ronda sin bolsa fue la más rápida. **No demuestra mejora causal de TPS/FPS**. Método, números completos y fallos de aislamiento anteriores en PERFORMANCE-7.md. Ayuda/confirmación de restablecer copia ya no promete seis modos retirados.

### Límites de la evidencia y trabajo abierto

Perfilado anterior de 23 trabajos sintéticos sin bolsa: mediana acumulada de transacciones 0.21161 ms; máximo por transacción 0.688814 ms, máximo acumulado por trabajo 1.348172 ms. NO es coste total de tick, FPS, TPS ni comparación antes/después. El ensayo emparejado demuestra reducción de entidades y conservación, no una cifra de mejora de frame time. Los once perfiles de activación Curios rediseñados ya son distintos (tipos/niveles), conservan originales y la copia usa el perfil fuente. Regresiones aprobadas de perfil exacto, no repetición, cero minería/movimiento forzado, duración/partículas y efecto externo más fuerte. Ver REFORM-7-PLAN para tabla. Sigue abierta la revisión general de utilidad/balance, costes de sincronización y rendimiento con cargas/modpacks representativos. No presentar el estado integrado como reforma global terminada sólo por pasar tests.

## Alpha.60 — Ícaro equipada revalida durabilidad tras permiso, pendiente CI

IcarianFlight.startOnce comprueba la reserva de 8 puntos del source equipado después del callback y antes de registrar Flight. Evita aceptar vuelo y destruir el artefacto al cobrar si un listener reduce su durabilidad durante permiso. Conserva daño externo y no inicia cooldown. No cambia ruta sostenida, arte, habilidades originales Iridium/Strata ni DropRecall.

Un GameTest reduce source a exactamente 8 puntos restantes durante permiso, comprueba rechazo sin vuelo/coste extra/cooldown y reintento inmediato con el mismo source reparado que cobra 8 y aplica impulso. Local: 177 Python (una omisión), 25 recursos y diff check PASS. Forge/GameTests/cliente pendientes. Alpha.59 continúa como descarga validada.

## Alpha.59 — Ícaro valida cosechabilidad del techo antes de cobrar, SUCCESS

IcarianFlight.safeStart recibe la herramienta real y exige cosechabilidad de las celdas no vacías en el volumen inicial, antes y después del permiso. Evita cobrar activa equipada y cooldown por un techo que no podría abrir en el primer tick. Conserva barreras, leases, velocidad, duración y margen de caída. También protege la entrada sostenida; no cambia arte, Iridium/Strata ni DropRecall.

Dos regresiones: techo de diamante con pico de madera rechaza sin coste y permite reintento inmediato con diamante que abre el techo antes del impulso; permiso cambia piedra por mena extranjera superior y rechaza sin coste/revertir reemplazo. Local: 176 Python (una omisión), 25 recursos y diff check PASS. Fuente `8f5346a3b248e59160d6b69f85d522fbf31a9210`, CI `44979192554` SUCCESS: 216 JUnit, 584 GameTests, servidor/logs y cliente real (32 escenas/64 tooltips, dos techos Ícaro, Worldloom 5098 unidades/661 entidades). JAR 1001971 bytes, SHA256 `f97c0edf008003ef338f624a673bfbdea5cdde64aa77096338d7a4c4938d3c16`. Publicación confirmada SUCCESS por workflow `44980906831`, fijada a fuente/run/hash/tamaño, sin recompilar: https://github.com/Santi-PdR/Special-Pickaxes/releases/tag/test-6.0.0-alpha.59-44979192554 . Alpha.58 permanece como entrega anterior. Seguimiento anegados anterior confirmado SUCCESS en CI `44978220020`; detalle abajo.

## Seguimiento alpha.58 — objetivos anegados al activar, SUCCESS

Sólo pruebas: cuatro GameTests para losas de piedra anegadas, sostenido/equipado, tanto inicialmente como durante el callback de permiso. Comprueban bloque y agua intactos, sin trabajo/coste/cooldown; los dos casos iniciales secan la misma losa y verifican reintento inmediato que sí cosecha. Se usa la propiedad WATERLOGGED real y FluidState, no una simulación de agua como aire. No cambia producción, recursos, build.gradle ni release alpha.58. Fuente `339556be6619c36e978c15be4bc02e7ce14bc49e`, CI `44978220020` SUCCESS: 216 JUnit (0 fallos/errores/omisiones), 582 GameTests, servidor/logs y cliente real (32 escenas/64 tooltips, dos techos Ícaro, Worldloom 3992 unidades/414 entidades). Evidencia recuperada y revisada. JAR de release no sustituido.

## Seguimiento alpha.58 — tiers reales en Curios, SUCCESS

Sólo pruebas: no cambia producción, recursos, versión ni JAR publicado. Dos GameTests verifican que equipar Eventide no suba el tier del pico de madera ante mena de diamante (rechazo sin coste/cooldown y reintento con diamante que sí mina), y que un callback cambie piedra por mena extranjera superior al tier de un artefacto sostenido (rechazo sin coste para ambos stacks y reemplazo intacto). No modifica Iridium/Strata ni DropRecall. Fuente `3a93ca9a6554f2ab85181be1d76b4e39769e3d24`, CI `44973640952` SUCCESS: 216 JUnit (0 fallos/errores/omisiones), 578 GameTests; servidor/logs y cliente real, 32 escenas / 64 tooltips, dos techos Ícaro y Worldloom con 8242 unidades / 1232 entidades sin recoger loot. Evidencia recuperada y revisada; producción/recursos/build.gradle idénticos a fuente publicada alpha.58 `10dae282de5a37b84e7a975b5e79b77011fa3f08`. No se sustituye el JAR de release por el de seguimiento.

## Alpha.58 — frente sostenido sin cobro por tier insuficiente, SUCCESS

ConnectedExcavation.start valida cosechabilidad del objetivo inicial con la herramienta real antes y después del callback de permisos. Un objetivo cuyo tier Forge supera al artefacto ya no inicia un frente que fallaría después ni consume la activación. Revalida sustituciones externas sin restaurarlas ni saltarse tiers. Sólo cambia entrada de minería conectada, no habilidades originales Iridium/Strata, DropRecall ni arte.

Dos regresiones con TestOres.HIGHER_TIER_ORE: principal rechazada sin coste/cooldown y reintento inmediato en piedra que sí mina; secundaria con reemplazo por tier superior dentro de permiso, también sin coste/cooldown y bloque intacto. Local: 175 Python (una omisión), 25 recursos y diff check PASS. Fuente `10dae282de5a37b84e7a975b5e79b77011fa3f08`, CI `44970779846` SUCCESS: 216 JUnit, 576 GameTests, servidor/logs y cliente real (32 escenas, 64 tooltips, dos techos Ícaro, Worldloom sin recoger loot: 5686 unidades / 768 entidades). JAR 1001918 bytes, SHA256 `7d515040940231746846631169ed591a7fa99e299a0cb1d701d4130034b3f924`. Publicación confirmada SUCCESS por workflow `44972671355`, fijada a fuente/run/hash/tamaño, sin recompilar: https://github.com/Santi-PdR/Special-Pickaxes/releases/tag/test-6.0.0-alpha.58-44970779846 . Alpha.57 permanece como entrega anterior.

## Alpha.57 — activa equipada sin cobro por herramienta inadecuada, SUCCESS

La ruta de minería activa equipada comprueba WorldSafety.harvestable con la herramienta real en mano antes y después del callback de permisos. Antes podía cobrar ocho de durabilidad y cooldown por un frente incapaz de cosechar siquiera su objetivo inicial. Un reemplazo externo del bloque también se revalida y se conserva, sin restaurarlo. Las rutas especiales de ascenso/loot no se alteran. Arte y habilidades originales Iridium/Strata intactos.

Dos regresiones: pala sobre piedra rechazada sin coste/cooldown, seguida de reintento inmediato con pico que sí mina; callback cambia piedra a tierra y el pico ya no inicia ni cobra. Local: 174 Python (una omisión), 25 recursos y diff check PASS. Fuente `322f5d65655c7b418f4a4001869461de3657b2d8`, CI `44966048410` SUCCESS: 216 JUnit, 574 GameTests, servidor/logs y cliente real (32 escenas, 64 tooltips, dos techos Ícaro, Worldloom sin recoger loot: 3992 unidades / 435 entidades). JAR 1001883 bytes, SHA256 `69a6b1f572d75a0f3f92851f5d554ea64ebeef9641dba28dfa530f54c574773b`. Publicación confirmada SUCCESS por workflow `44968337189`, fijada a fuente/run/hash/tamaño, sin recompilar: https://github.com/Santi-PdR/Special-Pickaxes/releases/tag/test-6.0.0-alpha.57-44966048410 . Se ampliaron las notas tras publicar para detallar la corrección de herramienta; los assets no se sustituyeron. Alpha.56 permanece como entrega anterior.

## Alpha.56 — objetivo y dirección coherentes al activar, SUCCESS

La activación frontal sostenida/equipada captura dirección antes del permiso y la revalida después. Un listener podía girar al jugador sin cancelar, dejando el objetivo del raycast antiguo combinado con el frente nuevo y aceptando un trabajo sin minería. Ahora se rechaza sin coste/cooldown equipado y sin sobrescribir el giro externo. No limita mirar alrededor tras iniciar: el frente mantiene su orientación capturada. Arte y habilidades originales Iridium/Strata intactos; DropRecall congelado no se modifica.

Tres regresiones: giro durante permiso en ruta sostenida, equipada sin coste/cooldown, y giro normal después de activar que sí permite minar. Local: 173 Python (una omisión), 25 recursos y diff check PASS. Fuente `d48e69d574fff89ccbb5b0bc766e735c4059ac03`, CI `44962818642` SUCCESS: 216 JUnit, 572 GameTests, servidor/logs y cliente real (32 escenas, 64 tooltips, dos techos Ícaro, Worldloom sin recoger loot: 3992 unidades / 382 entidades). JAR 1001855 bytes, SHA256 `f70e9bec0f3890ac3a56b8dd3bf1d4795c6d64e64e83c6fb49a3f1ff7b1128d5`. Publicación confirmada SUCCESS por workflow `44965028888`, fijada a fuente/run/hash/tamaño, sin recompilar: https://github.com/Santi-PdR/Special-Pickaxes/releases/tag/test-6.0.0-alpha.56-44962818642 . Alpha.55 permanece como entrega anterior.

## Seguimiento de compatibilidad tras alpha.55 — llegada de agua/lava, SUCCESS

Dos GameTests nuevos introducen fuentes de agua/lava en la celda después de excavar el frente. Exigen que el bloque y la fuente sobrevivan 40 ticks de seguimiento, que el trabajo siga vigilando y que no se creen drops de fluido. No cambia producción, arte ni JAR. Se investigó extender el lease de copia a DropRecall, pero el contrato congelado de Iridium incluye ese archivo: se retiró el intento y se preservó su hash, sin rebajar la prueba ni declarar resuelto ese caso. Local: 172 Python (una omisión), 25 recursos y diff check PASS. Fuente `d77f72b4af9878675837576033c77f972037909d`, CI `44958321321` SUCCESS: 216 JUnit (cero fallos/errores/omisiones), 569 GameTests, servidor/logs y cliente real (32 escenas, 64 tooltips, dos techos Ícaro, Worldloom sin recoger loot: 7898 unidades / 841 entidades). Comparación Git contra la fuente publicada `51795cc6c26068687ccc52336ef68a9c6520d066`: producción/recursos/build sin diferencias. No sustituye el JAR publicado por otro compilado de pruebas. Alpha.55 continúa como descarga validada.

## Seguimiento de compatibilidad tras alpha.55 — caída de polvo/yunques, SUCCESS

Cuatro GameTests adicionales comprueban caída real de polvo de hormigón y yunques durante vigilancia de celdas despejadas: rutas sostenida y equipada (pala/pico adecuados). Exigen celda vacía después, drops nativos sin glowing y ninguna entidad todavía en vuelo. Reutilizan el escenario sellado frente a agua exterior. No cambia código de producción, versión ni JAR publicado: cobertura adicional, no habilidad nueva. Local: 171 Python (una omisión), 25 recursos y diff check PASS. Fuente final `9969c0773320a3e3d4b78a985c3b52a267223a8e`, CI `44955816770` SUCCESS: 216 JUnit (sin fallos/errores/omisiones), 567 GameTests, servidor/logs y cliente real (32 escenas, 64 tooltips, dos techos Ícaro, Worldloom sin recoger loot: 3992 unidades / 439 entidades). Comparación Git contra la fuente publicada `51795cc6c26068687ccc52336ef68a9c6520d066`: cero diferencias de producción/recursos/build; sólo cambian fixtures, contratos de pruebas y documentación/workflow de publicación. No se sustituye el JAR publicado por el generado en esta CI (su manifiesto identifica otra fuente). Alpha.55 sigue siendo la descarga publicada validada.

## Alpha.55 — modo original durante despacho pasivo síncrono, SUCCESS

El Scope de pasivas equipadas conserva HeldSkillLease, además de slot/pila y habilidad. Cambiar copiedMode durante callback de permisos o de aplicación de efecto invalida el despacho anterior; limpia el efecto propio invalidado y evita represalia/reducción de daño/cooldown obsoletos. No cambia las habilidades nativas ni el arte.

Dos regresiones: mutación durante aplicación de Searing Shell limpia efecto antiguo y una llamada nueva válida lo concede; mutación durante permiso de combate no cambia daño, prende enemigo ni consume cooldown. Local: 170 Python (una omisión), 25 recursos y diff check PASS. Fuente `51795cc6c26068687ccc52336ef68a9c6520d066`, CI `44953214803` SUCCESS: 216 JUnit, 563 GameTests, servidor/logs y cliente real (32 escenas, 64 tooltips, dos techos Ícaro, Worldloom sin recoger loot: 7165 unidades / 569 entidades). JAR 1001763 bytes, SHA256 `be5b4884ec069473aa2cc218966b60eb6b7b3c028efba831943f01b092c49f32`. Publicación confirmada SUCCESS por workflow `44954985730`, fijada a fuente/run/hash/tamaño, sin recompilar: https://github.com/Santi-PdR/Special-Pickaxes/releases/tag/test-6.0.0-alpha.55-44953214803 . Alpha.54 permanece como entrega anterior.

## Alpha.54 — rachas pasivas no mezclan modos copiados, SUCCESS

Coro y Paradox sólo reutilizan una racha/memoria anterior si su lease de equipo sigue activo. Antes se comparaba la identidad de pila y dimensión: cambiar copiedMode en Worldbreaker conservando la pila permitía sumar roturas antiguas a la nueva racha. Se mantiene el umbral original de seis/cuatro, cooldown y trabajo conectado. Arte y habilidades originales Iridium/Strata intactos.

Dos regresiones: seis roturas para Coro y cuatro para Paradox, con cambio de modo a una rotura del umbral. La primera del modo nuevo no dispara; una racha íntegra nueva sí. Local: 169 Python (una omisión), 25 recursos y diff check PASS. Fuente `036ab7d3366cc8268b87f0b976a605c8c9ee83ce`, CI `44949169146` SUCCESS: 216 JUnit, 561 GameTests, servidor/logs y cliente real (32 escenas, 64 tooltips, dos techos Ícaro, Worldloom sin recoger loot: 7525 unidades / 945 entidades). JAR 1001613 bytes, SHA256 `91c1a6861638db643c769142584ccc9ffdbe98adfbce7ba241197b04bf15e4bb`. Publicación confirmada SUCCESS por workflow `44952858243`, fijada a fuente/run/hash/tamaño, sin recompilar: https://github.com/Santi-PdR/Special-Pickaxes/releases/tag/test-6.0.0-alpha.54-44949169146 . Alpha.53 permanece como entrega anterior.

## Alpha.53 — lease del modo copiado en observación pasiva, SUCCESS

La observación de minería manual de Worldbreaker equipado conserva HeldSkillLease además del slot/pila y habilidad. Un cambio de copiedMode antes de confirmar el hueco invalida la observación, y uno durante BreakEvent revoca la celda actual y el resto del trabajo pasivo. La activa equipada sigue separada. Sin modificar arte ni habilidades originales Iridium/Strata.

Dos regresiones: cambio antes de flush sin trabajo y nueva observación válida sin cooldown consumido; cambio durante callback conserva bloque y cancela. Local: 168 Python (una omisión), 25 recursos y diff check PASS. Fuente `940762e6c3a985bbb07741cdf35aacbcd6a106ab`, CI `44929650776` SUCCESS: 216 JUnit, 559 GameTests, servidor/logs y cliente real (32 escenas, 64 tooltips, dos techos Ícaro, Worldloom sin recoger loot: 8274 unidades / 932 entidades). JAR 1001601 bytes, SHA256 `798f6999c93ca13b2db9bc503bf23ffc7bfcf972aca755e6d9c919d56550d40f`. Publicación confirmada SUCCESS por workflow `44932159860`, fijada a fuente/run/hash/tamaño, sin recompilar: https://github.com/Santi-PdR/Special-Pickaxes/releases/tag/test-6.0.0-alpha.53-44929650776 . Alpha.52 permanece como entrega anterior.

## Alpha.52 — lease del modo copiado en activa equipada, SUCCESS

La activa de Curios conserva HeldSkillLease del origen equipado además de su identidad de pila/slot y habilidad efectiva. Cambiar copiedMode de Worldbreaker invalida el trabajo anterior de minería o ascenso, incluso si copiedSkill no cambia. El mismo guard impide iniciar/cobrar un trabajo si un callback de permisos cambia ese modo. No afecta variantes nativas ni habilidades originales Iridium/Strata; arte intacto.

Tres regresiones: mutación durante permiso sin trabajo/coste/cooldown; mutación tras encolar conserva bloque y cancela; mutación durante ascenso cancela sin sobrescribir física ni quitar gracia de caída. Local: 167 Python (una omisión), 25 recursos y diff check PASS. Fuente `31e51284db15fb25a693c19e4318e91bae6d390a`, CI `44922502111` SUCCESS confirmado tras esperar reinicio del límite de API (no inferido del watch): 216 JUnit, 557 GameTests, servidor/logs y cliente real (32 escenas, 64 tooltips, dos techos Ícaro, Worldloom sin recoger loot: 7377 unidades / 781 entidades). JAR 1001521 bytes, SHA256 `5dcae8266c14913982c05d77725785501c08dbb39c349a33daad5dcf14fbc76c`. Publicación confirmada SUCCESS por workflow `44925066975`, fijada a fuente/run/hash/tamaño, sin recompilar: https://github.com/Santi-PdR/Special-Pickaxes/releases/tag/test-6.0.0-alpha.52-44922502111 . Alpha.51 permanece como entrega anterior.

## Alpha.51 — lease persistente del ascenso copiado, SUCCESS

Ícaro conserva HeldSkillLease durante todo el vuelo, igual que los trabajos de minería. Cambiar copiedMode en la misma pila Worldbreaker invalida el ascenso original antes de consultar techo o emitir otro impulso; antes sólo se verificaba que el origen siguiera siendo Ícaro. El cambio no elimina el efecto finito de protección de caída ni sobrescribe movimiento/posición al cancelar. Ícaro nativo y habilidades originales Iridium/Strata, modelos y texturas sin cambios.

Dos regresiones: cambio antes del primer tick con techo natural intacto y sin impulso; cambio después de un impulso, incluso en el mismo tick, cancela conservando física y gracia de caída. Local: 166 Python (una omisión), 25 recursos y diff check PASS. Primera CI `44917605725` falló en la regresión de caída de arena/grava (celda final no vacía); las nuevas pruebas de lease pasaron, por lo que esa fuente no se publicó ni se declaró validación completa. Se añaden trazas observacionales de edad, trabajo, bloque y entidades en caída para diagnosticar, sin cambiar plazos, física ni resultado exigido. Segunda CI diagnóstica `44918913018` identificó agua exterior en la celda a ticks 80/109/110 (antes aire a 10/25/50) y grava de worldgen en el volumen. No era una rotura rechazada de arena/grava: el mod preservó correctamente el líquido. Se aísla el fixture con envolvente bedrock y aire interior, manteniendo caída real, drops y plazos; trazas limitadas a ocho entidades por muestra. Fuente final `15031fdb613003ab35ab87702db5c0075f18f018`, CI `44919875327` SUCCESS: 216 JUnit, 554 GameTests, servidor/logs y cliente real (32 escenas, 64 tooltips, dos techos Ícaro, Worldloom sin recoger loot: 3993 unidades / 381 entidades). JAR 1001459 bytes, SHA256 `389a5ddf12a52ad21d6049eee48239e6f8b76eb585ff27d1a9de598a8634de56`. Publicación confirmada SUCCESS por workflow `44921623553`, fijada a fuente/run/hash/tamaño, sin recompilar: https://github.com/Santi-PdR/Special-Pickaxes/releases/tag/test-6.0.0-alpha.51-44919875327 . Alpha.50 permanece como entrega anterior.

## Alpha.50 — rechazar roturas fuera de plazo, SUCCESS

La aplicación de cada inspección conectada actualiza la hora y verifica el deadline absoluto, y en revisitas también la ventana final, antes de consultar/minar terreno. El scheduler podía consultar done() con el reloj del turno anterior y permitir una rotura tardía antes de actualizarlo. No amplía ventanas ni reduce presupuestos. Regresiones directas: primera inspección retenida hasta tick 241, y revisita al origen retenida hasta después de su ventana final. La aplicación antigua permite ambas roturas.

Local: 165 Python (una omisión), 25 recursos y diff check PASS. Fuente `845ad6ebc11369b720a2568949c8bbc099e382b1`, CI `44876262545` SUCCESS: 216 JUnit, 552 GameTests, servidor/logs y cliente real (32 escenas, 64 tooltips, dos techos de Ícaro y Worldloom sin recoger loot: 5438 unidades / 780 entidades). JAR 1001371 bytes, SHA256 `ea5eb602a9da22a5b4539c38ff6b107cc42a0a1ea2ed98d4de6bb94660f9e1a6`. Publicación confirmada SUCCESS por workflow `44917299206`, fijada a fuente/run/hash/tamaño, sin recompilar: https://github.com/Santi-PdR/Special-Pickaxes/releases/tag/test-6.0.0-alpha.50-44876262545 . Alpha.49 permanece como entrega anterior. Sin cambios de modelos/texturas ni habilidades originales Iridium/Strata.

## Alpha.49 — prioridad de excavación sin vectores temporales, SUCCESS

El comparador del frente calcula distancias y proyección con escalares, sin construir tres Vec3 por evaluación. Selecciona el estilo una vez al crear el trabajo y conserva el desempate por BlockPos.asLong. No cambia presupuestos, alcance, protección ni habilidades. Dos regresiones JUnit comparan bits del resultado con las fórmulas vectoriales anteriores (18 000 casos incluidos límites del mundo) y el orden completo de extracción de seis colas de 4913 posiciones. Es optimización interna, no una habilidad nueva ni un benchmark de TPS/FPS.

Local: 164 Python (una omisión), 25 recursos y diff check PASS. Fuente `ec6776973c6552ea911a3a76f1aaa5819c5c9eee`, CI `44863578241` SUCCESS: 216 JUnit, 550 GameTests; servidor/logs y cliente real (32 escenas, 64 tooltips, Ícaro con dos techos, Worldloom sin recoger loot: 3992 unidades / 384 entidades). JAR 1001300 bytes, SHA256 `8cb146c9d315f05bd5aa517b246ea144e7024816f780ff8fc856e3f76d227c4f`. Publicación confirmada SUCCESS por workflow `44875338405`, fijada a fuente/run/hash/tamaño, sin recompilar: https://github.com/Santi-PdR/Special-Pickaxes/releases/tag/test-6.0.0-alpha.49-44863578241 . Alpha.48 permanece como entrega anterior.

## Alpha.48 — menos revisiones repetidas durante seguimiento pequeño, SUCCESS

Un programa de minería conectada cuyo frente ya terminó limita su turno a una pasada por sus celdas vigiladas si son menos que el presupuesto normal. Los frentes activos y los conjuntos grandes mantienen su presupuesto anterior. No se reduce la frecuencia efectiva de una celda pequeña (ya se revisa cada turno), no se amplía el presupuesto global, y se libera presupuesto sobrante para otros jugadores.

Nueva regresión con dos jugadores y presupuesto global 16: el primero conserva una vigilancia pequeña, el segundo inicia un frente conectado, y se exige que el segundo mine en ese mismo tick sin cancelar la vigilancia ni superar 16 intentos globales. La versión anterior consume los 16 en la vigilancia del primero. Local: 164 Python (una omisión), 25 recursos, diff limpio. No es un benchmark de TPS/FPS ni prueba de un servidor concurrido. Fuente `d37b9dbba6ed86d504949c7477d19e6a588e041c`, CI `44861236206` SUCCESS: 214 JUnit, 550 GameTests, servidor/logs y cliente real (32 escenas, 64 tooltips, Ícaro con dos techos y Worldloom sin recoger loot: 8338 unidades / 1052 entidades).

JAR exacto `special-pickaxes-1.20.1-6.0.0-alpha.48.jar`, 998417 bytes, SHA256 `06933512653590a490a215dfa8d45f969ed7ce8ae53dd48fb6cd71b3765a50a3`. Publicación confirmada SUCCESS por workflow `44862985721`, fijada a fuente/run/hash/tamaño, sin recompilar: https://github.com/Santi-PdR/Special-Pickaxes/releases/tag/test-6.0.0-alpha.48-44861236206 . Alpha.47 permanece disponible como entrega anterior.

## Alpha.47 — revisión de llegadas durante el frente activo, SUCCESS

La minería conectada reserva una de cada dieciséis inspecciones para volver a una celda despejada mientras todavía queda frente. La revisión usa el mismo presupuesto global/por jugador, no un bucle adicional. Mantiene el presupuesto separado de llegadas introducido en alpha.46; agotarlo no termina prematuramente un frente que todavía puede excavar. No cambia las fronteras, permisos, procedencia, lease ni deadlines.

Nueva regresión live con presupuesto global de una inspección: abre el origen, introduce grava y exige que se recoja en dieciséis turnos, mientras la masa conectada sigue pendiente; verifica que ningún turno exceda una inspección. La implementación anterior no revisita el origen mientras queda ese frente. Local: 163 Python (una omisión), 25 recursos, diff check limpio. Fuente `2ff45d89154fd1534107ec3e99a14f94ac2d9d77`, CI `44859312447` SUCCESS: 214 JUnit, 549 GameTests, servidor/logs y cliente real (32 escenas, 64 tooltips, dos techos Ícaro y Worldloom sin recogida simulada: 8274 unidades / 1237 entidades). El reloj de asentamiento final no comienza por una llegada mientras queda frente.

JAR exacto `special-pickaxes-1.20.1-6.0.0-alpha.47.jar`, 998380 bytes, SHA256 `18010bf278f970eb2458bc55c41dcad2b5fe8eb1b2c40048a84751e9464735dc`. Publicación confirmada SUCCESS por workflow `44860962470`, fijado a fuente/run/hash/tamaño, sin recompilar: https://github.com/Santi-PdR/Special-Pickaxes/releases/tag/test-6.0.0-alpha.47-44859312447 . Alpha.46 permanece disponible como entrega anterior.

## Alpha.46 — seguimiento de caída tras agotar el frente, SUCCESS

Cambio funcional respecto a alpha.45: agotar el presupuesto de terreno ya no termina inmediatamente el programa. Detiene la expansión y conserva la vigilancia de celdas ya despejadas. Las llegadas tienen un presupuesto separado acotado a `min(cap,1024)`, bajo el mismo deadline absoluto de 240 ticks, las mismas comprobaciones de permisos/procedencia/equipo y los mismos presupuestos del scheduler. Una celda revisitada no expande el frente a terreno nuevo.

Nueva regresión live con tope 32: mina exactamente 32 de 60 bloques, comprueba que siga activa, cosecha grava llegada al origen, deja 28 bloques intactos, protege una llegada marcada como colocada y termina en plazo. La implementación anterior falla al exigir que el frente saturado siga vigilado. Local: 162 Python (una omisión), 25 recursos, diff check OK. Fuente `d93e92218cfeabfc424cd4f3d3cc8a1ba96184cf`, CI `44850183303` SUCCESS: 214 JUnit, 548 GameTests, servidor/logs y cliente real completos (32 escenas, 64 tooltips). Continúan pasando los techos de Ícaro y el loot nativo sin recoger de Worldloom (4671 unidades / 567 entidades en esta ejecución).

JAR exacto `special-pickaxes-1.20.1-6.0.0-alpha.46.jar`, 998287 bytes, SHA256 `dcb7fb9ce402a5bb60263aaaef3afe84d6cf012b2279cd896972e2782b088cc5`. Publicación directa confirmada SUCCESS por workflow `44852761448`, fijado a fuente/run/tamaño/hash: https://github.com/Santi-PdR/Special-Pickaxes/releases/tag/test-6.0.0-alpha.46-44850183303 . No se recompiló el JAR para publicarlo. Alpha.45 permanece disponible como entrega anterior.

## Ícaro: dos techos excavados en cliente supervivencia — SUCCESS

Fuente `d4d4335`, CI `44844430058` **SUCCESS**: 214 JUnit, 547 GameTests, servidor/logs y cliente real completos (32 escenas, 64 tooltips, Curios H, activación/cancelación, Worldbreaker y loot Worldloom sin recogida simulada).

La prueba de ascenso ahora coloca dos techos naturales de piedra de 3×3 a alturas 104 y 108. Exige que el cuerpo del jugador atraviese ambos centros, deje piedra lateral intacta, produzca drops nativos de adoquín y ascienda al menos ocho bloques, manteniendo los límites previos de desplazamiento por tick y protección de caída. Marcadores observados: `ICARUS_CEILINGS_OK` y `ICARUS_FLIGHT_OK rise=14.80619219342043 maxStep=1.8246480334777857`.

No hay teletransporte durante el ascenso: sólo se prepara la pose inicial del escenario, como antes. Los techos no se eliminan por el fixture durante la ejecución; los rompe la habilidad real activada por teclado. Local: 161 Python (una omisión), 25 recursos, diff limpio. Sólo cambia validación excluida del mod distribuido; alpha.45 publicada intacta, sin reinstalación necesaria.

## Cliente supervivencia sin recogida simulada — cierre SUCCESS

Fuente `a2def62`, CI `44841557428` **SUCCESS**: 214 JUnit, 547 GameTests, servidor empaquetado/logs y cliente real (32 escenas / 64 tooltips / Ícaro / Curios H / activación-cancelación / Worldbreaker).

El escenario de Worldloom ahora usa supervivencia, deja todo el loot en el mundo y falla si hay pausa por drops; se retiraron la recogida simulada y la reanudación automática. Exige al menos 256 unidades de loot nativo, sin brillo, antes de aceptar la escena. Evidencia final: `WORLDLOOM_NATIVE_LOOT_OK items=8316 entities=4265`, conservadas al terminar. No equivale a un benchmark de rendimiento ni a probar sesiones de larga duración.

La ejecución anterior `44839638540` terminó la escena (`items=6558 entities=511`) pero falló el verificador de tooltips porque latest.log rotó a medianoche. Se corrigió para escanear conjuntamente el log del cliente y la transcripción completa de consola, manteniendo tanto marcadores anteriores como errores. No se ampliaron deadlines ni se omitieron comprobaciones. La evidencia anterior recuperada contiene los 64 marcadores y cero incidencias del escáner; la repetición final completa confirma SUCCESS.

Local: 160 Python (una omisión), 25 recursos. Cambios sólo en el paquete de pruebas excluido del JAR y en sus herramientas: la alpha.45 publicada y su SHA256 permanecen intactos; no requiere reinstalar.

## Seguimiento posterior a la publicación — regresiones por rutas live

Commit `095a898feab733199b12862069e186439c2bd2e4`, CI `44816553795` **SUCCESS**. Sólo cambia tests excluidos del JAR: nueva regresión Eventide alterna con 256 entidades de loot (verifica umbral real, frente de terracota, drops nativos, ausencia de pausa/borrado/brillo), y regresión de retag durante permiso de Worldbreaker trasladada de `ExodiumMeteorShower.start` a `ArtifactActions.primary`. No se añade una nueva mecánica ni se cambia el binario alpha.45 publicado.

Local: 158 Python (una omisión), 25 recursos, diff check OK. Cierre confirmado: 214 JUnit, **547 GameTests**, servidor empaquetado/logs y cliente real completos. Cliente: 32 escenas, 64 tooltips, ascenso Ícaro, H con slot Curios real, activación/cancelación y frente Worldbreaker (8172 bloques en esta ejecución). Las nuevas regresiones de loot denso y cambio de copia durante permiso pasaron. La descarga publicada alpha.45 se mantiene intacta; no hace falta reinstalar por estos cambios exclusivos de tests.

## Alpha.45 — ejecución exacta completa en verde, descarga solicitada

Fuente `1134994a08bb1b4aa96a35ce10da01d1b2bed962`, CI `44811466825` SUCCESS. Predecesora funcional alpha.44 / `44809755725` también SUCCESS. Última ejecución: 214 JUnit, 546 GameTests, servidor empaquetado/logs, cliente real 32 escenas y 64 tooltips, activación/cancelación, ascenso Ícaro y H con slot Curios real. Worldbreaker removió 6977 bloques en la escena final, respetando los probes fuera de alcance y bedrock. Local 158 Python (una omisión), 25 recursos.

La regresión de gravedad retiene los drops sobre un piso completo: antes rodaban fuera del pedestal de un bloque y caían fuera del volumen observado. Se conservaron las aserciones de loot nativo de arena y grava/pedernal y ambas fases reales de FallingBlockEntity. Alpha.43 y .44 superaron esa fase; no se modificaron loot tables ni la producción para satisfacer el fixture.

Cliente: reconstrucción del tooltip al final del evento evita la línea añadida después por Curios; se mantiene el contrato de tres líneas. Capturador Robot precompilado una sola vez sin ampliar deadline. Escena final valida el frente conectado actual, no la cuña histórica. Capturas alpha.45 revisadas directamente: `manual-worldloom-quarry.jpg` (resúmenes legibles, Excavación frontal, H) y `supreme-complete.jpg` (excavación real). No equivale a revisar todas las capturas ni todos los modpacks/escalas GUI. No se cambia la aprobación visual histórica global.

JAR exacto `special-pickaxes-1.20.1-6.0.0-alpha.45.jar`, 998212 bytes; SHA256 `e868b8a8bc140f14cdca02c73250340f753a918fb244c1780f6c2f24f1566f34`. Se prepara publicación directa explícitamente solicitada mediante workflow fijado a fuente/run/hash/tamaño, sin recompilar ni alterar el binario. Publicación confirmada SUCCESS por workflow `44814703908`: https://github.com/Santi-PdR/Special-Pickaxes/releases/tag/test-6.0.0-alpha.45-44811466825 . El commit de publicación sólo añade workflow/documentación; el JAR corresponde exactamente a la fuente validada indicada.

## Revisión frontal — alpha.42, cierre gráfico pendiente

Alpha.41 `2e47125f534be52c593688f09e120e4ba40389c7`, CI `44804429368`: GameTests y servidor empaquetado/logs superados; cliente gráfico todavía en ejecución al registrar esta nota. Incluye la corrección de seguimiento de arena y grava reales; se amplió la fase de asentamiento a 120 ticks bajo el deadline absoluto original de 240 ticks. No se amplían timeouts del smoke ni se omiten pruebas fallidas.

Detectado en el código fuente de Curios 1.20.x que su inventario usa G. Alpha.42 `a884f7267a9ef254bbd156b61fec7bfd5fadd94b`, CI `44807152424`, mueve la activa equipada a H y hace que todos los resúmenes Curios interpolen la tecla real reasignada. Curios conserva G para su inventario. Prueba Robot actualizada a H; validación física aún pendiente. Local: 157 Python (una omisión), 25 recursos, hashes de arte/mecánicas congeladas intactos.

El alcance solicitado ya está implementado en código (minería frontal conectada, asentamiento de bloques, compatibilidad ampliada, brillo sólo en menas del extractor, continuidad con loot denso, ascenso excavador, velocidad de Paradox y resúmenes positivos). No equivale a validación final: falta confirmar el cliente de la fuente exacta y revisar las capturas actuales. No publicar ni pedir al usuario que pruebe de nuevo antes de cerrar esto.

## Revisión frontal — alpha.39 en validación, no aprobada

R/X mineros de las fuentes reformadas y sus copias usan ConnectedExcavation: objetivo a un máximo de seis bloques, expansión sólo tras rotura real a vecinos conectados, mitad frontal y alcance limitado, sin saltos por aire a islas remotas. Stasis conserva su dominio primario; Paradox conserva selección primaria, pero su secundaria es demolición frontal inmediata. Ícaro conserva ascenso con apertura de techo; Iridium/Strata nativos intactos.

Perfiles de recorrido: Coro frente ancho por capas, Exodium de arriba abajo, Worldloom desde la base, Axiom penetración profunda, Hellspec masas verticales. Worldbreaker tiene el mayor alcance y respeta la fuente copiada. G minero y disparadores equipados comparten el motor con lease de slot/origen; los programas geométricos antiguos ya no son las rutas R/X vivas.

La fase de asentamiento vuelve a inspeccionar celdas vaciadas bajo el mismo lease; presupuesto global por tick, tamaño de frontera/visitados y duración absoluta limitados. Se añadieron seis GameTests nuevos, incluida caída real de arena y grava sobre una celda previamente vaciada y revocación del slot durante asentamiento. Guía visible principal/secundaria/Curios resumida, positiva, completa en en_us/es_es/es_uy.

Validación todavía abierta. Alpha.35 mostró seis fallos (nueva compatibilidad glass/tier, preflight Ícaro y expectativa regional antigua). Alpha.36 compiló pero los tests mostraron expectativas de formas ya rechazadas y jobs de asentamiento que sus helpers síncronos nunca finalizaban al no avanzar tiempo. Alpha.37 detectó dos llamadas Queue.addLast al cambiar el orden de la frontera; corregidas en .38. No se ha relajado el escaneo de errores ni el gate de GameTests.

Los tests de geometrías históricas conservan sus aserciones exactas llamando explícitamente a esos algoritmos antiguos; no se presentan como validación de las rutas nuevas. ConnectedExcavationGameTests prueba las rutas actuales y sus permisos. Los fixtures síncronos avanzan/restauran sólo el reloj para los programas de asentamiento; la prueba de caída real es asíncrona y no usa ese helper. Fuente, coste, loot y callbacks no se simulan.

Curios dev: ForgeGradle registra runClient después del script y genera TSRG por defecto. .38 corrige registro tardío y solicita SRG explícito para su refmap. Sigue pendiente confirmar el cliente G real. No hay otra publicación ni petición de prueba al usuario hasta terminar validación.

## Alpha.35 — correcciones tras rechazo de la prueba

El usuario rechaza anillos/túneles ornamentales y no volverá a probar hasta rehacerlos. [Dirección vigente, implementación y pendientes](FEEDBACK-OP-REVISION.md). Sin aprobación ni nueva publicación de esta tanda.

Retirado glow de Alba y sus copias; sólo extractor conserva marcado de menas. Eliminado bloqueo de minería por densidad de drops. Ampliada elegibilidad compartida a bloques rompibles como areniscas, terracotas, arena y grava. Ascenso Ícaro abre techo con minería validada antes del impulso. Secundaria Paradox limpia selección sólo tras aceptar el job, corrigiendo una ruta de velocidad cero. Curios resumido en los tres idiomas. Tests previos de brillo/pausa/techo actualizados al nuevo comportamiento; nueva regresión real de siete materiales. Local: 152 Python (una omisión), 25 recursos y archivos congelados intactos; Java/Forge pendiente.

Aún faltan: rediseño frontal de habilidades rechazadas, bloques que caen en celdas ya visitadas, filtros particulares restantes, resúmenes principal/secundaria y validación gráfica. No representar esta corrección parcial como reforma lista.

## Alpha.34 — remapeo del cliente Curios en desarrollo

Alpha.33 CI `44789030366` y `44790381506` alcanzan el cliente, pero Curios falla antes de entrar al mundo: su AccessorEntity conserva `f_19803_` SRG frente a nombres oficiales del entorno ForgeGradle. No es un resultado aprobado ni prueba de un fallo en el JAR de producción. Se habilita remapeo de refmap y dependencia createSrgToMcp sólo para `-PclientSmoke`; no se deshabilitan mixins ni se simula G. Pendiente CI para confirmar arranque/slot/teclado y capturas.

Publicada para prueba manual alpha.31 desde el artefacto original verificado de CI `44783621237`: tag `test-6.0.0-alpha.31-44783621237`, JAR 991442 bytes, SHA256 `a52e8e8a89a6258aa7ad92ab3975ee7526df5feeed69765a49863a07c8f429a7`. Publicación `44790381545` SUCCESS por solicitud expresa. No equivale a revisión final ni aprobación de G físico. Texturas y habilidades nativas Iridium/Strata sin cambios.

## Cierre de validación 6.0 — alpha.32 y capturas pendientes

Alpha.31 `031b70ac9fb770c940add8493e4f480793600656`, CI `44783621237` SUCCESS: 539 GameTests requeridos, cliente gráfico y servidor empaquetado pasan. Evidencia descargada y verificada por SHA256. Esto confirma la tanda de trece activas, no constituye aprobación visual final.

Alpha.32 `e7c19ba89de1ce32a44e40bccaf6ef615e3601c7`, CI `44787337101` falló al descargar bibliotecas del instalador Forge (ForgeAutoRenamingTool/srgutils), antes de arrancar cliente; GameTests pasaron. No se ha validado G físico. Esta versión añade Curios real sólo a clientSmoke y G físico, con comprobaciones de coste/origen/herramienta/núcleo preservado. Guía actualizada en los tres idiomas.

La revisión detectó que el fixture CI dibujaba el tooltip de tres líneas durante las capturas de acción, pareciendo un HUD. No existe ese overlay en producción. Ahora el fixture sólo lo dibuja durante las capturas explícitas de tooltip. Se capturan todas las escenas activadas y se priorizan las siete acciones pendientes, Worldbreaker y G en el export limitado; sin imágenes sintéticas ni relajar validadores. Nueva CI y revisión de esas capturas aún pendientes. Sin release pública 6.0 ni aprobación anticipada.

## Reforma 6.0 — alpha.31 activas G de las trece fuentes implementadas

Ocho restantes: Alba ilumina drops (sin radar/imán), Coro REPLICA, Ocaso AFTERGLOW, Paradox eco 27 celdas (sin transmutar), Stasis lámina horizontal, Ícaro ascenso por velocidad con lease, Iridium pulso limitado de drops de mena propios, Strata cara equipada 7×7 separada de su habilidad nativa 15×15. Worldbreaker resuelve todas por copia. Coste 8/recarga 8 s; slot/origen revocables, sin swaps de mano ni teleport. Cuatro GameTests nuevos; local 145 Python (una omisión), 25 recursos y 58 hashes intactos. [Diferencias y límites](WORLDBREAKER-6.0.md).

Alpha.30 CI `44779978500` SUCCESS. Forge alpha.31, G físico y revisión de capturas pendientes; todas las rutas implementadas no equivale a reforma aprobada. Sin release pública.

## Reforma 6.0 — alpha.30 primeros controles activos equipados

Tecla G reasignable, paquete con secuencia/item/identidad del slot Curios fresco, sin intercambio de mano. Activas mineras pequeñas de Worldbreaker/Axiom/Worldloom/Exodium/Hellspec y sus copias: coste 8 en pico equipado, recarga 8 s por origen, herramienta en mano realiza minería; lease de slot/origen durante callbacks. Fuentes aún no soportadas rechazan sin coste ni fallback. Tres GameTests y dos Python de controles; local 145 Python (una omisión), 25 recursos, hashes congelados intactos. Forge/G físico/revisión visual pendientes. [Contrato](WORLDBREAKER-6.0.md).

Alpha.29 CI `44746077743` pasó fase GameTests pero cliente no entró en galería dentro del plazo. Sin aprobación extremo a extremo. Faltan controles equipados de otras ocho fuentes y cierre de revisión visual; sin release pública ni reforma completa.

## Reforma 6.0 — alpha.29 aislamiento de configuración y paridad pasiva

Alpha.28 CI `44649509385`: 530 GameTests pasan, pero logs estrictos detectan ConfigLoadingException/tabla TOML [work] duplicada en FileWatcher durante cambios de límites por tests. No era el supuesto fallo de resumen nocturno. Fixture sólo de pruebas liga configuración corregida en memoria al iniciar servidor GameTest/clienteSmoke, excluida del JAR; producción/validador sin excepciones ni cambios de límites. Un Python de regresión y dos GameTests de paridad Ícaro/Strata; local 143 Python (una omisión), 25 recursos, hashes congelados intactos. [Detalles](WORLDBREAKER-6.0.md).

Forge alpha.29/revisión visual pendientes; controles equipados y lifecycle completo de copias todavía abiertos. No se inventan disparadores mineros para fuentes cuya variante Curios original es pasiva. Sin release pública ni reforma completa.

## Reforma 6.0 — alpha.28 seguridad de copias en mano

Lease de copiedSkill/copiedMode para contextos de utilidad, jobs y rotura nativa: cambiar copia/modo en el mismo stack invalida trabajo anterior, incluso el bloque actual durante callback. No invalida desgaste/encantamientos/status ni modifica picos nativos no Worldbreaker. Tres GameTests; local 142 Python (una omisión), 25 recursos, 58 hashes intactos. Forge alpha.28 pendiente; controles equipados/paridad restante y revisión visual siguen abiertos. [Detalles](WORLDBREAKER-6.0.md).

Alpha.27 fuente `fa1cea44db69e3b06e1c94ca7d135576099f346c`, CI `44645297618` SUCCESS, 527 GameTests, cliente/input y servidor pasan. Sustituye el fallo previo de verificación post-GameTest; no aprueba cambios alpha.28. Sin release pública.

## Reforma 6.0 — alpha.27 copia minera Iridium y robustez de CI

Worldbreaker Curios copia disparador minero Iridium con racha/propiedad de drops originales y lease de slot/origen; rechaza fuente cambiada y duplicación con Iridium nativo en mano. Dos GameTests; no modifica habilidades nativas/ficheros congelados. Local 142 Python (una omisión), 25 recursos, 58 hashes intactos. Forge/revisión visual pendientes. [Detalles](WORLDBREAKER-6.0.md).

Alpha.26 CI `44641371608`: compilación, 214 JUnit sin fallos/errores/omisiones y 525 GameTests pasan; fallo posterior en paso de verificación de registros, antes de cliente/servidor empaquetado. Transcripción estricta limpia. Ejecución cruzó medianoche; posible latest.log rotado. Workflow exige ahora resumen exacto en tee completo y escanea ambos registros sin relajar errores; regresión para rotación añadida. Causa exacta remota no confirmada (CDN logs EOF), corrección pendiente de CI. Controles equipados/paridad restante de copia y revisión visual siguen pendientes; no reforma final ni release pública.

## Reforma 6.0 — Worldbreaker alpha.26 pasivas Curios copiadas

Dispatch de estado/combate usa origen copiado en lugar de acumular Égida nativa. Lease síncrono de stack/slot/origen protege contextos de aura/reacción y limpia efectos propios tras revocación. Reconoce copias Heartwood/Null Veil para evitar doble reacción compartida. Resuelve doce orígenes no recursivos; picos nativos preservados y archivos congelados intactos. Cinco GameTests, 141 Python locales (una omisión), 25 recursos. Forge/revisión visual pendientes. [Límites](WORLDBREAKER-6.0.md).

Copia Curios global sigue incompleta: controles equipados y disparadores restantes Ícaro/Iridium/Strata pendientes; no afirmar stress test dedicado de todos los efectos asíncronos. CI alpha.24/25 aún en ejecución al iniciar esta tanda. Sin release pública.

## Reforma 6.0 — Worldbreaker alpha.25 seguridad de región/cuña

Region Break ahora analiza/mina sólo roca y menas naturales, omite procedencia de jugador y revalida durante callbacks con minería natural. World Shatter conserva la gran cuña, pero detiene ruta ante construcciones/no geología y usa minería natural. Son correcciones de seguridad con geometrías retenidas intencionadamente, no dos habilidades nuevas. Tres GameTests; 141 Python locales (una omisión), 25 recursos y 58 hashes intactos. Forge/capturas pendientes; copia Curios global/controles y revisión visual aún incompletas. [Detalles](WORLDBREAKER-6.0.md).

Alpha.23 `b122931ea89ff713d94d313a79c8f35814362085`, CI `44637244361` SUCCESS: 213 JUnit sin fallos/errores/omisiones, 515 GameTests, cliente/input y servidor. Confirma fixture Cataclismo y Curios nativo/copia minera; no valida alpha.24/25. Alpha.24 CI `44637858136` aún en ejecución al comprobarla. Sin release pública.

## Reforma 6.0 — Worldbreaker alpha.24 Descenso al Manto

Modo 3 reemplaza pozo estrecho por cuatro terrazas de radios 12/9/6/3 hasta profundidad 24, 6485 candidatos de roca/menas. Queue reconoce el nuevo programa para guardia de caída durante trabajo y gracia posterior hasta aterrizar. Un JUnit y dos GameTests nuevos; local 141 Python (una omisión), 25 recursos y hashes congelados intactos. Forge/capturas pendientes; CI alpha.23 `44637244361` aún en ejecución al comprobarla. [Contrato](WORLDBREAKER-6.0.md). Modos 4/5 y copia Curios completa pendientes; no release pública.

## Reforma 6.0 — Worldbreaker alpha.23 Curios nativo e investigación de CI

Curios sin copia: Fractura del Núcleo, 702 candidatos 9×9×9 menos núcleo 3×3×3, cada 8 s tras mena natural manual confirmada; conserva construcciones. Seleccionar copia o retirar slot revoca lease incluso en callback. Un JUnit y dos GameTests; local 141 Python (una omisión), 25 recursos, hashes congelados intactos. Forge/capturas pendientes. [Contrato y límites](WORLDBREAKER-6.0.md).

Alpha.19 CI `44633175036` y alpha.20 `44633627986` SUCCESS. Alpha.21 `44634804567` y alpha.22 `44635858293` fallaron la misma aserción de cosecha Cataclismo. Se aísla toda su geometría en el fixture disperso (el helper limpiaba menos volumen que el programa), conserva aserciones y añade diagnóstico por posición. Causa de contaminación sospechada, no confirmada aún; límites y seguridad producción sin relajar. Siguen pendientes pasivas copiadas/controles equipados/copia Ícaro-Iridium-Strata y modos nativos 3..5. No release pública.

## Reforma 6.0 — Worldbreaker alpha.22 coronas y cisma implementados

Modo Fractura ahora abre tres coronas concéntricas (radios 6..8 / 14..16 / 22..24, altura 13, 7228 candidatos); Corte abre dos planos verticales perpendiculares (radio 24, altura 25, 6925 candidatos). Conservan espacios entre cortes, construcciones y protecciones; drops naturales de roca/menas. Copias en mano y claves/índices de modos intactos. Dos JUnit y dos GameTests nuevos; local 141 Python (una omisión), 25 recursos, 58 hashes intactos. [Detalles](WORLDBREAKER-6.0.md).

Forge/capturas alpha.22 pendientes. CI alpha.19 `44633175036`, alpha.20 `44633627986` y alpha.21 `44634804567` seguían ejecutándose al comprobarlas. Tres modos nativos restantes y copia Curios global siguen pendientes; no reforma completa ni release pública.

## Reforma 6.0 — Worldbreaker alpha.21 copia minera Curios parcial

Curios Worldbreaker reenvía minería manual confirmada a nueve rutas originales: Alba/Coro/Ocaso/Paradox/Stasis/Worldloom/Axiom/Exodium/Hellspec. Conserva condiciones, recargas y geometrías; lease exige stack, slot original y origen copiado inmutables durante callbacks. Siete GameTests nuevos, local 141 Python (una omisión), 25 recursos, 58 hashes congelados intactos. Forge/capturas pendientes. [Detalles y límites](WORLDBREAKER-6.0.md).

NO es copia Curios global completa: faltan pasivas copiadas de estado/combate, controles equipados y copia Ícaro/Iridium/Strata. Esos dos picos conservados no se modifican. Otros cinco modos nativos Worldbreaker también pendientes; CI alpha.19/20 aún ejecutándose al preparar esta tanda. No release pública.

## Reforma 6.0 — Worldbreaker alpha.20 secundaria nativa parcial

Cizalla Continental reemplaza el rift pequeño: tres discos horizontales radio 24 a alturas -6/0/+6, 5379 candidatos, conserva roca entre planos. Copias en mano siguen despachando la secundaria elegida; regresión Axiom verifica que no cae en la nativa. Un JUnit y dos GameTests nuevos; local 141 Python (una omisión), 25 recursos y 58 hashes intactos. Forge alpha.20 y capturas pendientes; alpha.19 CI `44633175036` todavía en ejecución al preparar esta tanda. Otros cinco modos nativos y copia Curios global sin completar. [Contrato](WORLDBREAKER-6.0.md). No release pública.

## Reforma 6.0 — Worldbreaker alpha.19 Cataclismo nativo parcial

Primer modo nativo reemplaza túnel por cámara biselada 33×17×33, 14801 candidatos; límite por defecto 8192 bloques realmente minados. Otros cinco modos, secundaria y Curios/copia global sin reformar. Dos JUnit y dos GameTests; local 141 Python (una omisión), 25 recursos; 58 hashes congelados intactos. Forge y captura pendientes. [Detalles](WORLDBREAKER-6.0.md). No release pública.

Hellspec alpha.18 CI `44630552998`: 500 GameTests pasan, pero cliente falla por timeout de activación de `eventide-gravity_out` a 45 s. No es fallo de ACK de modo; no se relaja ni simula activación. Validación final de Hellspec sigue abierta.

## Reforma 6.0 — Hellspec alpha.18 implementado; Worldbreaker pendiente

Secundaria Erupción Infernal: cono ascendente de 19 capas, radios 3..12, 3571 candidatos. Curios Anillo de Ceniza: 168 candidatos en tres capas/radios 3..5, cada 8 s tras minería natural manual confirmada, conserva menas y núcleo, lease de slot durante callbacks. Dos JUnit y cuatro GameTests nuevos; 141 Python locales (una omisión), 25 recursos. Forge alpha.18 y capturas dedicadas pendientes, no identidad visualmente aprobada. [Detalles](HELLSPEC-6.0.md).

CI alpha.17 `44626533396`, fuente `09afad161605683eaf0d1f4ac697088401183d2e`: SUCCESS, 205 JUnit sin fallos/errores/omisiones, 496 GameTests, cliente/input y servidor. Valida primaria Hellspec y corrección ACK, además de implementación Axiom/Exodium anterior; no sustituye revisión visual dedicada. Exodium alpha.16 CI `44624910270` SUCCESS. No siguen abiertas como fallos actuales las CI anteriores; se conservan abajo como historial. Worldbreaker nativo y copia Curios global todavía sin reformar. Sin release pública.

## Reforma 6.0 — Hellspec alpha.17 primaria y sincronización cliente

Ocho grietas radiales, radio 18, altura 13, 4049 candidatos, roca y menas naturales con drops normales, VFX infernal personalizado sin modificar arte. Reemplaza primaria antigua y copia en mano. Dos JUnit y tres GameTests nuevos; local 141 Python (una omisión), 25 recursos. Secundaria/Curios Hellspec y Worldbreaker/copia global pendientes. [Contrato y límites](HELLSPEC-6.0.md).

Fixture de cliente corregida para esperar el modo real después del ACK de captura, máximo 100 ticks; sin asignar modo ni reenviar teclas. Aborda una posible carrera entre filesystem y paquete C en el fallo de Ocaso. Confirmación runtime pendiente. CI alpha.15 `44623954610` y alpha.16 `44624910270` seguían ejecutándose al iniciar esta tanda; no afirmar resultados aún. Forge alpha.17 y capturas pendientes; no release pública.

## Reforma 6.0 — Exodium alpha.16 secundaria y Curios implementados, validación pendiente

Secundaria Cuenca de Impacto radio/profundidad 16, 6789 candidatos; Curios Estrella Fugaz radio 5/profundidad 4, 201 candidatos cada 8 s tras mena manual confirmada, lease de slot original revalidado durante callbacks. Conserva protección estelar; no es lanza ni pozo estrecho. Dos JUnit y cuatro GameTests nuevos; local 140 Python (una omisión), 25 recursos; 58 hashes congelados intactos. [Detalles](EXODIUM-6.0.md). Forge alpha.16 y capturas pendientes; no contar identidad validada todavía. Hellspec y Worldbreaker/copia Curios global siguen pendientes.

Axiom alpha.14 fuente `18994e99d1f3ce6edbb40c327d87486c48c678a8`, CI `44621956811`: 199 JUnit sin fallos/errores/omisiones y 486 GameTests pasan. CI completa falló en cliente: `Real C key did not change mode: EVENTIDE expected 1`. No se relaja ni elimina esa prueba; Axiom no está validado extremo a extremo ni tiene captura de acción inspeccionada. Exodium alpha.15 `44623954610` aún en ejecución al iniciar esta tanda. Sin release pública.

## Reforma 6.0 — Exodium alpha.15 primaria implementada, identidad parcial

Lluvia de cinco cráteres, 3511 candidatos, excavación de roca y menas naturales de arriba abajo. Reemplaza lanza lineal pública y su copia en mano. Partícula temática de descenso estelar con presupuesto. Dos JUnit y tres GameTests nuevos; 140 Python locales (una omisión), 25 recursos. Forge y captura de acción pendientes; secundaria y Curios sin reformar. [Detalles y límites](EXODIUM-6.0.md). Axiom alpha.14 sigue esperando validación de `18994e99d1f3ce6edbb40c327d87486c48c678a8`; el fallo previo `44621882371` era la expectativa heredada de vaciar el núcleo adyacente, actualizada al contrato nuevo sin retirar la prueba de protección. Hellspec y Worldbreaker/copia Curios global siguen pendientes. Sin release pública.

## Reforma 6.0 — Axiom alpha.14 implementado, validación pendiente

Cámara octaédrica primaria de 8446 candidatos, secundaria de tres planos circulares radio 16 y réplica Curios radio 6 / 350 candidatos / 8 s, conservando menas y núcleo. CI alpha.13 `44617863959` falló una prueba de copia en mano: el tope de candidatos truncaba la geometría cerca del centro. Se mantiene la prueba y el límite 8192, ahora aplicado a bloques realmente minados. Nuevos tests de secundaria y lease Curios; 140 Python locales (una omisión), 25 recursos. Arte congelado. Forge alpha.14 y captura de acción pendientes; no contar Axiom como validado. [Detalles](AXIOM-6.0.md). Exodium, Hellspec y Worldbreaker/copia Curios global siguen pendientes. No release pública.

## Reforma 6.0 — Worldloom alpha.12 validado, reforma global incompleta

Fuente `dde36814a8a0cef56166e509fd42e63d2e9ebe6c`, CI `44609459397` **SUCCESS**: 195 JUnit sin fallos/errores/omisiones, 479 GameTests, cliente 32 escenas/64 tooltips, controles reales y servidor empaquetado aprobados, sin relajar logs. Primaria cantera escalonada 4164 candidatos, secundaria cosecha de menas expuestas y raíces Curios 156 candidatos cada 8 s. Capturas ES de cantera activa y guía inspeccionadas y guardadas. [Evidencia, fallos anteriores y límites](WORLDLOOM-6.0.md). Un rótulo corto heredado visto en la captura se corrige en locales de la siguiente tanda. Quedan cuatro identidades y copia Curios global de Worldbreaker; no release 6.0 pública. Siguiente Axiom, todavía no terminado.

## Reforma 6.0 — Worldloom alpha.12 Curios implementado; aprobación final abierta

Runtime `4530594f797e98cb0951507da49822f27e7750b0`, CI `44605433716`: **195 JUnit / 479 GameTests / servidor pasan**, pero no CI verde: logs del cliente rechazan HTML del servicio externo de autenticación. Curios incorpora raíces de cantera (156 candidatos descendentes, recarga 8 s tras mena manual confirmada, conserva menas y valida slot durante callbacks). Escenario de cantera real por teclado comprueba excavación y menas intactas; captura generada pero omitida por el límite de exportación, aún no inspeccionada. Se priorizan sus dos imágenes en el siguiente export. GameTests aislados de aldeanos naturales tras detectar actualización recursiva vanilla, sin relajar logs. [Detalles y límites](WORLDLOOM-6.0.md). Local 140 Python (una omisión), 25 recursos; 58 hashes intactos. No contar Telar como identidad plenamente validada aún; reforma global y copia Curios de Worldbreaker incompletas. Sin release pública.

## Reforma 6.0 — Worldloom alpha.11 secundaria implementada, CI final pendiente

Fuente `e844013d906b9d2612321ac15bdb230021044ba0`: puente público retirado, cosecha de menas naturales expuestas en cilindro radio 12 / alto 25, sin materiales ni construcciones. Revalida exposición durante callbacks; copia en mano adaptada. CI `44598734141`: 193 JUnit / 476 GameTests / servidor pasaron, pero cliente falló validación estricta de logs por respuesta HTML de autenticación externa; **no CI verde**. Guía ES inspeccionada (encabezado y secundaria correctos). Reintento directo rechazado por GitHub; nuevo push solicita otra ejecución. [Detalles y límites](WORLDLOOM-6.0.md). Curios y captura de cantera activa siguen pendientes; cinco identidades globales incompletas y copia Curios global de Worldbreaker. No release pública.

## Reforma 6.0 — Worldloom alpha.10 primaria validada; identidad parcial

Runtime `914ec0aed0639a7e4f66b9f5c10a4d910de07827`, CI `44590848623` **SUCCESS**: 191 JUnit sin fallos/errores/omisiones, 473 GameTests, cliente 32 escenas/64 tooltips, controles y servidor empaquetado aprobados. Primaria Telar sustituye túnel por cantera de cuatro terrazas: radio 12, profundidad 12, 4164 candidatos, menas expuestas sin cosechar. Copia en mano adaptada; 58 hashes congelados intactos. Guía ES inspeccionada detectó encabezado heredado de túnel, corregido después en textos con pruebas locales (139 Python, una omisión; 25 recursos); esa corrección de encabezado aún no tiene captura nueva inspeccionada. [Evidencia y límites](WORLDLOOM-6.0.md). Secundaria puente y Curios antiguos siguen pendientes, sin aprobación visual de acción. Siguen cinco identidades globales incompletas y copia Curios global de Worldbreaker; no release pública.

## Reforma 6.0 — Stasis alpha.9 implementado y validado; reforma global incompleta

Fuente `0227115609126603e9237ec2bb9d2eeee80429e6`, CI `44549253542` **SUCCESS**: 189 JUnit sin fallos/errores/omisiones, 470 GameTests, cliente 32 escenas/64 tooltips, teclado real y servidor empaquetado aprobados. Dominio fijo 33×17×33 con bordes y reloj en el mundo, aura personal 5×5×5, secundaria reloj de arena de 4773 candidatos y corte Curios de 112 tras mena natural cada 8 s. Copia en mano respeta el modo copiado. Captura real de dominio activo inspeccionada; no aprobación de toda la animación/escalas. [Evidencia, intento fallido externo y límites](STASIS-6.0.md). 139 Python locales (una omisión), 25 recursos; arte y mecánicas conservadas intactos. Quedan cinco identidades y copia Curios global de Worldbreaker. No release pública 6.0.

## Reforma 6.0 — Stasis Curios alpha.8 validado; primaria aún pendiente

Runtime `f1b60336cad1079b2ee650d05d70581d85403484`, CI `44537195139` **SUCCESS**: 189 JUnit sin fallos/errores/omisiones, 468 GameTests, cliente 32 escenas/64 tooltips, teclado real y servidor empaquetado aprobados. Curios Stasis libera corte horizontal de radio 6 y 112 candidatos tras mena manual natural confirmada, cada 8 s, con lease del slot revalidado incluso durante callbacks. Conserva su defensa compartida. Guía ES inspeccionada y guardada; no captura de acción. 139 Python (una omisión), 25 recursos; 58 hashes congelados intactos. [Alcance y evidencia](STASIS-6.0.md). Faltan primaria completa y revisión visual del dominio; seis identidades globales siguen incompletas, además de copia Curios global de Worldbreaker. No release pública 6.0.

## Reforma 6.0 — Stasis alpha.7 parcial, runtime validado

Fuente `f837d8cda54b9e0a96fe1598a9e7760aae0ec513`, CI `44525770020` **SUCCESS**: 187 JUnit sin fallos/errores/omisiones, 465 GameTests, cliente 32 escenas/64 tooltips, controles y servidor empaquetado aprobados. Se restauró el envío vacío de bordes de Stasis y se añadieron pilares de tiempo en el mundo, sin HUD. Secundaria: reloj de arena de 4773 candidatos, hasta 25 bloques alto/ancho, cintura estrecha y cámaras polares; drops naturales, claims y procedencia conservados. 139 Python locales (una omisión), 25 recursos; 58 hashes congelados intactos. [Alcance y límites](STASIS-6.0.md). Falta inspección visual de acción, primaria completa y variante Curios de Stasis; siguen seis identidades globales incompletas y copia Curios de Worldbreaker. No release pública 6.0.

## Reforma 6.0 — Paradox alpha.6 validado, reforma global incompleta

Runtime `20e2a1124560a1b1f21c024da83fcf496b2c1bb6`, CI `44515980736` **SUCCESS**: 182 JUnit sin fallos/errores/omisiones, 462 GameTests, cliente 32 escenas/64 tooltips, controles reales y servidor empaquetado aprobados. Local 139 Python (una omisión), 25 recursos; 58 hashes congelados intactos. Paradox: registro regional y detonación explícita con loot nativo, doce órdenes causales, retícula de 6101 candidatos y cuatro ecos Curios (hasta 108 celdas). Sin transmutación pública. [Alcance, captura de guía ES inspeccionada y límites](PARADOX-6.0.md). Quedan seis identidades y copia Curios global de Worldbreaker; sin release pública 6.0.

## Reforma 6.0 — Ocaso alpha.5 validado, reforma global incompleta

Runtime `6d3439dfe3cc2a09e8e2e206018823bfcb72f992`, CI `44461111246` **SUCCESS**: 179 JUnit sin fallos/errores/omisiones, 454 GameTests, cliente 32 escenas/64 tooltips, controles reales y servidor empaquetado. Local 139 Python (una omisión), 25 recursos; 58 hashes congelados intactos. Ocaso reemplaza campo/imán por eclipse horizontal/creciente vertical de 7063 candidatos, horizonte anular de 5480 y réplica Curios de 312 tras una mena natural cada 8 s. Copia en mano con modo seleccionado. [Guía ES inspeccionada, límites y alcance](EVENTIDE-6.0.md). Quedan siete identidades y copia Curios global; no release 6.0 final.

## Reforma 6.0 — Coro alpha.4 validado, reforma global incompleta

Runtime `6915c714dade84828787567533fc24eddc7c1135`, CI `44457002693` **SUCCESS**: 176 JUnit sin fallos/errores/omisiones, 447 GameTests, cliente 32 escenas/64 tooltips, controles reales y servidor empaquetado aprobados. Local: 139 Python (una omisión sin Java), 25 recursos; 58 hashes congelados intactos. Coro: abanico de 5310 candidatos, cascada de cuatro fallas (4100), réplica Curios de 99 tras seis cicatrices naturales, lease revalidado durante callbacks y copia en mano. La inspección de la captura detectó y permitió corregir la omisión de detalles Curios en la guía de los trece picos. [Captura ES correcta, límites y fallos resueltos](FAULTSONG-6.0.md). Ocho identidades y copia Curios global aún pendientes; no presentar alpha.4 como reforma final.

## Reforma 6.0 — Alba alpha.3 validada, reforma global incompleta

Runtime `d48cc5364253a6daee0a74678a92fe9a326c7996`, CI `44450388632` **SUCCESS**: 173 JUnit sin fallos/errores/omisiones, 437 GameTests, cliente 32 escenas/64 tooltips y servidor empaquetado aprobados. Python 138 (una omisión sin Java), recursos 25 correctos; 58 hashes congelados intactos. Rayos de ocho brazos y nova de radio 12 sustituyen veta y sondeo; radar retirado, Glowing conservado y añadido a variante Curios con lease del slot. Defensa Curios del 65% cada ocho segundos. [Límites, fallos corregidos y alcance](DAWNBREAKER-6.0.md). No se inspeccionó una nueva captura de acción solar; la comprobación gráfica automatizada no equivale a una revisión estética completa. Quedan nueve identidades y la copia Curios global de Worldbreaker.

## Reforma 6.0 — Ícaro alpha.2 validado, reforma global incompleta

Runtime `98f5c06c900461b16cca18d1a177c3d178adf231`, CI `44442689638` SUCCESS: **177 JUnit** sin fallos/errores/omisiones, **436 GameTests**, cliente 32 escenas/64 tooltips, servidor empaquetado y vuelo real de supervivencia por tecla X aprobados. Local: 138 Python (una omisión sin Java), 25 recursos correctos. Ícaro: alas naturales de 32 bloques / 37–49 de envergadura sin desplazamiento, impulso de 32 ticks por velocidad, Pluma temporal 120 ticks, variante aérea Curios, copia en mano y hélices custom activas. Ascensor/anclas TP retirados completamente; se sustituyeron sus pruebas, no se cambiaron Iridium ni Strata. [Detalle, límites, fallos corregidos y captura real](ICARUS-6.0.md).

Vuelo observado: subida 14,21545 bloques, máximo paso entre muestras servidor 1,30760; no confundir muestreo de paquetes con velocidad impuesta por tick. Captura ES inspeccionada: `review/icarus-ascent-6.0.0-alpha.2-es.jpg`. Modelos/texturas de picos intactos según hashes. JAR alpha 824530 bytes, SHA256 `941f79ecb3cdde57c816d872740533fc82cfa25b8951a355c0066bae3fb1bbe0`. No release final: quedan otras diez identidades y variantes/copia Curios global. La base de interfaz se conserva.

## Reforma 6.0 — base alpha.1, incompleta

Fuente `5d0c8491d72f13de1fd6b702267f75b90d08af39`. CI `44433168671`: SUCCESS; 179 JUnit sin fallos/errores/omisiones, 426 GameTests, cliente 32 escenas/64 tooltips y servidor empaquetado aprobados. Local: 137 Python (una omisión sin Java), 25 recursos correctos. Eliminación efectiva del renderer de HUD, tooltips idénticos con/sin SHIFT, errores breves, catálogo completo es_uy, tarjeta Curios actual en I y render real ampliado. Arte y clases dedicadas de Iridium/Strata congelados por SHA256. Capturas finales ES de manual/SHIFT inspeccionadas en `review/*6.0.0-alpha.1-es.jpg`. [Contrato, historial de correcciones y trabajo pendiente](REFORM-6.md).

No se reemplazaron todavía las 11 identidades ni sus variantes Curios. No se presenta la tabla de diseño como habilidades implementadas. No publicar alpha como reforma final. El enfoque de calzada 5.19 queda sustituido por la petición mayor del usuario; aunque su CI `44426271408` pasó, eso no valida 6.0 ni convierte su diseño en el objetivo nuevo.

## 5.18.0 — instalable personal, CI aprobada

Fuente `5c10ccb452afbeb667cd4c2e4ef8e4c65eed5282`, CI `44416777028`: SUCCESS. 178 JUnit sin fallos/errores/omisiones, 420 GameTests obligatorios, 32 escenas/64 tooltips, servidor empaquetado y logs aprobados. Kit de 13 picos con rechazo íntegro si falta espacio, HUD adaptable y causas de pausa localizadas, lectura de cooldown coherente con validación de servidor. [Instalación, descarga y límites](PLAY-5.18.md).

JAR 804691 bytes, SHA256 `c47921400e6865fcdfa86c96b958bd8e07b6d14bb78a5eec191570554e5ee54c`. Artefacto personal `14480089792`, evidencia `14480139804`, retención 7 días. Posteriormente se publicó el JAR exacto por solicitud expresa: release `test-5.18.0-44416777028`, workflow `44421388453` aprobado, tamaño y digest confirmados por API. Primer run falló en fixture preexistente de Ícaro; segundo pasó con diagnósticos más estrictos, sin relajar aserciones. Causa intermitente sin confirmar. No certificación Windows/modpacks ni 50 nuevas mecánicas.

## 5.17.0 — guía activada de sondeo, CI aprobada

Runtime `fc1fff5481e7fff576fb87c1d46fa035b7999dcc`, [CI 44390344841](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/44390344841): SUCCESS. **175 JUnit**, cero fallos/errores/omisiones; **418 GameTests**; cliente gráfico 32 escenas/64 tooltips, servidor empaquetado y logs estrictos aprobados. Local: 132 Python sin fallos, una omisión sin Java; 25 recursos correctos.

Alba Eterna y su copia de Rompemundos pueden guiar durante diez segundos al depósito sondeado: dirección/distancia/desnivel y barra temporal. Cancelación con la secundaria registrada; sin nueva búsqueda pasiva, no X-ray, no partículas ambientales ni autoridad de minería devuelta por el cliente. Fuente autorizada, dueño, caducidad, distancia/dimensión y cambios de claim/mena revalidados. Ocho GameTests y cuatro JUnit nuevos.

Smoke gráfico pulsa la secundaria real, espera un readout válido del cliente y captura `survey-guide`, después activa la primaria real. Captura real 1280×720/GUI640×360 inspeccionada y guardada como `review/survey-guide-5.17.0-es.jpg`; todos los campos visibles y mira despejada. Sólo esa escena/idioma inspeccionada, no todas las escalas. Ver `SURVEY-5.17.md` para hash/procedencia y límites.

JAR `special-pickaxes-1.20.1-5.17.0.jar`: **801313 bytes**, SHA256 `ff7567bce1be636232f037d5c5e4ca05fa64c07b94553f8548faa0e0550779fc`. Personal `14468589157`, evidencia `14468394369`, retención 7 días; sin release pública. Evidencia temporal `/tmp/sp517green`. Una mejora funcional adicional a las 47 del inventario histórico de 5.16, sin inflar campos/tests/capturas. Sin nuevos assets de picos ni certificación Windows/Ghouls.

## 5.16.0 — recuperación sostenida, arquitectura y HUD, CI aprobada

Runtime `b904be503ed9a19cc9e34039f57d949abed56928`, [CI 44383199553](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/44383199553): SUCCESS. **171 JUnit**, cero fallos/errores/omisiones; **410 GameTests**; cliente gráfico 32 escenas/64 tooltips, servidor empaquetado y logs estrictos aprobados. Local: 131 pruebas Python sin fallos, una omitida por falta de Java; 25 pruebas de recursos correctas. Evidencia temporal `/tmp/sp516green`.

Ocaso/Iridio mantienen ocho segundos una recuperación activa y acotada de sus objetivos seleccionados, sin teleport/robo/colisiones desactivadas, revalidando claims y contexto por intervención. Telar construye escaleras vanilla ascendentes/descendentes pagadas y con gálibo, sin ampliar los estados de transmutación de Crisol. HUD server-owned con dos cooldowns, progreso y actividad. Ver `GAMEPLAY-5.16.md` y el inventario acumulado `IMPROVEMENTS-47-AUDIT.md` (47 cambios, no 47 mecánicas; no incluye tests/atajos/fotogramas).

Primer run 44380776387 pasó 171 JUnit/410 GameTests pero falló el smoke gráfico en la primera escena. Captura mostraba la mena fuera de mira. El fixture ahora restaura una vez su pose mediante handshake después de cerrar el manual; la activación sigue usando tecla real y paquete autorizado. Sin reintentos ni éxito sintético, sin cambiar el raycast del mod. Segundo run completamente verde.

Dos capturas reales del HUD inspeccionadas/conservadas como `review/hud-{palimpsest,eventide}-5.16.0.jpg`, 640×360: textos/barras caben y mira despejada; no todos los estados/escalas. JAR `special-pickaxes-1.20.1-5.16.0.jar`: **793992 bytes**, SHA256 `623c2ca70156c84649fe2ef09b1e6763f21005195a7d662bd546c85c1a9c2caf`. Personal `14465283390`, evidencia `14465963235`, retención 7 días. Sin release pública ni certificación Windows/Ghouls.

## 5.15.0 — impactos activos y dos originales Malum, CI aprobada

Runtime `a527ffbfd83931c57af9266e0865ef3eca3e60d1`, [CI 44375291707](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/44375291707): SUCCESS. 168 JUnit, cero fallos/errores/omisiones; 400 GameTests; cliente gráfico y servidor empaquetado aprobados, logs estrictos. 130 pruebas Python locales sin fallos (una omitida sin Java), 25 pruebas de recursos correctas. Evidencia temporal `/tmp/sp515green`.

Impactos custom en el frente de las colas activas y remates exitosos, con geometría por estilo, presupuesto compartido con casts. No partículas ambientales ni emisión durante pausas. Dos sprites originales Malum importados byte por byte para Alba Eterna/Axioma, SHA/commit/procedencia actualizados, sin inferir permisos de redistribución. Capturas reales de ambos en mano inspeccionadas y conservadas en `review/portrait-*-5.15.0.jpg`.

JAR `special-pickaxes-1.20.1-5.15.0.jar`, 782740 bytes, SHA256 `ce337b3b683d135c4860d8a8b18f8f27db0552b0781b9384cbc83068e1eda33e`. Personal `14462437214`; evidencia completa `14462112977`, 7 días. No publicación pública. Ver `EXCAVATION-5.15.md`. No se afirma reforma de 50 completada, nueva mecánica de excavación ni revisión visual de todas las animaciones.

## 5.14.1 — firmas primarias/secundarias, validación completa aprobada

Runtime `8722f0c4b59a419da6637cc1c444be06a83d52f0`, [CI 44367188726](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/44367188726): SUCCESS. **166 JUnit**, cero fallos/errores/omisiones; **400 GameTests obligatorios**; cliente gráfico (32 escenas/64 tooltips) y servidor empaquetado aprobados, incluidos logs estrictos. Evidencia recuperada a `/tmp/sp5141green` (temporal). Local: 128 pruebas Python sin fallos, una omitida por falta de Java local; 25 pruebas de recursos correctas.

26 firmas registradas exclusivamente custom: primaria/secundaria por pico, 104 imágenes de partículas de 32×32. Símbolos, trayectorias y siluetas secundarias diferentes; 13 sonidos secundarios distintos de la primaria. Límite compartido 16 por cast/256 globales por tick, una ráfaga por jugador/tick. GameTest comprueba registros únicos y cobertura de los 13 picos reales. No VFX ambientales, no iconos de pico dibujados, no nuevas texturas de objetos integradas. No presentar el número de fotogramas como mejoras independientes ni esta tanda como la reforma de 50 mejoras terminada.

5.14.0 falló por cargar registros de sonido desde un test unitario puro. Comprobación real trasladada a GameTest; test geométrico sin bootstrap. Primer 5.14.1 detectó un Holder de sonido sin `.value()`, corregido. No se omitió ningún test Java ni se redujeron las 400 pruebas para obtener el verde.

JAR `special-pickaxes-1.20.1-5.14.1.jar`: **778556 bytes**, SHA-256 `9912f571f45c6e412fad1f6f34474ed670a8d63f1968d00bc4a740f5567636bc`. Artefacto personal autenticado `14459196289`, evidencia completa `14459910206` (retención 7 días). Sin nueva release pública. El smoke gráfico no equivale a inspección de las 26 animaciones en movimiento, aprobación visual del usuario ni prueba Windows/Ghouls.

### Historial

## 5.13.0 — first broad-review batch verified

Runtime `6aed2b07962f8511d86c4061a1b8e1181774c033`, [CI 44234259503](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/44234259503): SUCCESS. 161 JUnit, zero failures/errors/skips; all 400 required GameTests; graphical client and packaged server checks passed with strict log validation. Local 125 Python tests without skips, 25 resource checks and secret scan passed. Evidence retrieved to `/tmp/sp-ci5130-green` (temporary).

Explicit scope: 20 applied changes and 30 pending proposals in `IMPROVEMENT-BATCH-5.13.md`, not 50 completed improvements. Includes pending 5.12.2 keyboard navigation. Immutable mode catalog preserves all saved keys/order and defensive-copy compatibility; a new real GameTest covers every playable kind and extreme mode values. Copy selector navigation/preview/cache/input coordination improved; no registry, asset, VFX or power changes.

The Icarian departure test first failed only its second-block assertion, while departure and position checks passed. Its isolated elevated fixture now proves exactly one pre-departure step and an intact second block before departure; final checks are unchanged and full CI passed. No production lift behavior was modified.

Inspected final Worldbreaker manual screenshot at 1280×720 / GUI 640×360: keyboard help fits without card overlap. Unmodified capture saved as `review/manual-5.13.0-es.jpg`, provenance in `INTERFACE-5.12.md`. Limited visual inspection, not all scales/locales or physical keyboard paths; no Windows/Ghouls certification.

JAR `special-pickaxes-1.20.1-5.13.0.jar`: 593475 bytes, SHA-256 `29e72e8582dcbb9a6b8da144a738a7f240644535c866122620a8511577a8aa22`. Personal authenticated artifact `14397750757` (7 days), full forge-validation artifact `14397940289`. No public release.

### Historical progress notes

## 5.13.0 — broad review first batch; validation pending

User requested roughly 50 improvements and 20–30 necessary changes. `IMPROVEMENT-BATCH-5.13.md` records 50 explicit work points: 20 applied changes and 30 pending proposals; tests are not counted as extra features. First batch extends keyboard copy navigation, preview/invalid-NBT handling, input coordination, context-aware help/cache and allocation reduction through an immutable mode catalog. Saved mode IDs/order and registry/assets/VFX remain unchanged. Copied regional SELECT uses the stack's saved mode. The previous 5.12.2 independent Java model CI passed, but Forge run 44212796462 failed the historical Icarian departure regression; its fixture now explicitly clears natural-block provenance and splits assertions for diagnosis, without changing production lift logic. Local 125 Python tests and 25 resource checks passed. First full run 44233460425 compiled and passed the new catalog contract but the historical Icarian departure test still failed: split assertions localized it to the second shaft block, not departure or position. Elevated that fixture away from other test terrain and added pre-departure assertions for exact budget/step count and the untouched second block. No production lift change or weakened final assertion. Full CI pending; 5.12.1 remains the latest fully verified runtime.

## 5.12.2 — keyboard copy picker; validation pending

Worldbreaker manual copy picker now supports Left/Right focus and Enter/keypad Enter confirmation. Browsing does not send a copy intent. Focus is highlighted and revealed inside narrow scrolled strips. Enter repeats are suppressed until release, preventing held-key copy spam; mouse selection remains supported. EN/ES header explains the keyboard controls. Added four pure navigation JUnit tests and model-runner coverage over every viewport 24–760 and all thirteen choices. Local 122 Python tests without skips, 25 resource checks, secret scan and diff whitespace checks passed. Runtime candidate `bd1e32ce4eb2291d5eb2085cbc24b8c39e053c62`; Forge run `44212796462`, independent Java model run `44212796486`. Status monitoring stopped after GitHub returned API rate-limit HTTP 403; outcomes unconfirmed, no release promotion or graphical keyboard-interaction claim. 5.12.1 remains the latest verified build. No ability, registry, asset or VFX changes.

## 5.12.1 — complete CI verified

Runtime `92561baa0d0e1ff43fa89f9eded7b2ea33c1c7e2`, [CI 44208279107](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/44208279107): SUCCESS. 157 JUnit, zero failures/errors/skips; all 399 required GameTests; graphical client and packaged server checks passed. Local 122 Python tests without skips, 25 resource checks and secret scan passed. Retrieved evidence: `/tmp/sp-ci5121-green` (temporary).

All active mode labels now have readable EN/ES names; no NBT mode IDs/order changes. Manual adds small-step Up/Down scrolling, preserving other navigation. Inspected the final actual Worldbreaker rounded-tunnel manual screenshot at 1280×720 / GUI 640×360: localized mode label and readable cards, selector and footer. Unmodified reference image saved under `review/manual-5.12.1-es.jpg`, provenance/hash in `INTERFACE-5.12.md`. Limited scene inspection only, not blanket visual/user approval or Windows/Ghouls certification.

JAR `special-pickaxes-1.20.1-5.12.1.jar`: 590273 bytes, SHA-256 `4265d89dc6206fd4742941eaee8992a250c3d6f117804bdc7018b084708ecc55`. Personal authenticated artifact `14384759934` (7 days), full forge-validation artifact `14385682682`. No public release.

### Historical progress notes

## 5.12.1 — localization and keyboard polish; validation pending

Visual inspection of two real 5.12.0 manual screenshots found remaining raw English mode labels in Spanish (VEIN/CARVE). All active mode labels now use concise EN/ES display names, without changing NBT mode keys or order. Added Up/Down small-step keyboard scrolling, retaining wheel/trackpad, page, home/end and drag behavior. Two new presentation tests cover readable active-mode labels and arrow hints. Local 122 Python tests and 25 resource checks pass; full CI pending. Latest fully verified build is 5.12.0.

## 5.12.0 — complete CI verified

Runtime `ebea26e8a6425e0e794cfcd509a0b0646ec71912`, [CI 44197698594](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/44197698594): SUCCESS. 157 JUnit, zero failures/errors/skips; 399 required GameTests; graphical client and packaged server checks passed, including strict logs. This also validates the 5.11.12 survey optimization. Evidence retrieved to `/tmp/sp-ci5120-green` (temporary).

Inspected actual `manual-palimpsest-vein.jpg` and `manual-worldbreaker-carve.jpg` screenshots, 1280×720 / GUI 640×360: readable card hierarchy, copy selector and footer without overlap in those scenes. This is limited agent visual inspection, not user approval, not all modes/scales/locales, and not Windows/Ghouls compatibility certification.

JAR `special-pickaxes-1.20.1-5.12.0.jar`: 590269 bytes, SHA-256 `a0b184f99bfa4f273f76a0f373139c3960a6ecee58fbf7d78931a55f644a5c7a`. Authenticated personal artifact `14379864415` (7 days), full validation artifact `14380154242`. No public release.

### Historical progress notes

## 5.12.0 — interface and naming revision; validation pending

User-requested presentation pass: shorter coherent names for the 13 playable picks in EN/ES, without registry/model/save ID changes or asset edits. Manual header now emphasizes the active mode and ability accent; numbered cards separate primary, secondary and controls. Width-bounded text uses ellipses, including the live-key footer and copy selection, avoiding overlap at compact scales. Added an overflow navigation hint. SHIFT instructions reuse concise mode-specific functional summaries and remove retired border/particle promises. Core dimensions, ore limits and payment descriptions remain explicit. Four localized presentation regression tests added. This includes the pending 5.11.12 survey optimization. First CI 44194792592 compiled and passed all 399 GameTests; graphical validation exposed a smoke assertion coupled to old prose punctuation (` key.`) rather than the new key-led label (`key · summary`). Updated that assertion to require the exact new label while retaining real key rebinding and placeholder checks. Prioritized two real manual captures in the bounded evidence export for visual inspection. Final CI 44197698594 on `ebea26e8a6425e0e794cfcd509a0b0646ec71912` started; status monitoring stopped when GitHub returned API rate-limit HTTP 403 (not an authentication request). Outcome currently unconfirmed. Local 120 Python tests, 25 resource checks and secret scan passed. Naming table and interface scope: `INTERFACE-5.12.md`. Full clean Forge/client CI pending; 5.11.11 remains the last fully verified build. No manual visual approval or Windows/Ghouls certification.

## 5.11.12 — validation pending

Palimpsest survey now uses shared prewarmed distance-ordered offsets and stops after the complete distance group containing the 32nd eligible ore. Preserves exact world-coordinate `asLong` tie ordering, loaded/natural-ore filtering, immutable results and existing post-selection claim/context validation. Dense all-ore geometry requires 33 predicate inspections rather than 2,197; sparse/empty scans remain bounded by the same 13³ cube. No radius/result-cap changes, no new VFX, and no measured wall-clock claim. Added three unit tests (80 seeded oracle comparisons, signed-coordinate ties, empty scan, mutability) and a real-world dense/sparse oracle GameTest. Runtime commit `a44667937b950dd5cbb826e1fc598eb965f4e18c`: CI 44188568265 compiled and passed 157 JUnit (zero failures/errors/skips), all 399 GameTests, packaged server and every graphical scene. The overall run FAILED strict graphical runtime-log validation: Mojang profile/skin lookup for the disposable ArtifactTester received HTML instead of JSON, producing AuthenticationUnavailableException. No validator relaxation or release promotion. Evidence retrieved to `/tmp/sp-ci51112-failed` (temporary). Local 116 Python tests (no skips), 25 resource checks and secret scan passed. Full clean CI remains pending; 5.11.11 is still the last verified build.

## 5.11.11 — complete CI verified

Runtime commit `b8ea8da5e484be2cb04b4eef7c2a1c742fb91b7d`, [CI 44181772480](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/44181772480): SUCCESS. 154 JUnit with zero failures/errors/skips, all 398 required GameTests, packaged server and graphical client checks passed, including strict runtime-log validation. Local 116 Python tests (no skips), 25 resource checks and secret scan passed. Retrieved evidence: `/tmp/sp-ci51111-green` (temporary, not a durable publication).

Hellspec primary grows from 353 to 1,679 cells (~4.76×), retaining the whole previous quarry. Five-petal envelope is 25×7×25 with radius 12 and half-height 3. Exact surface geometry is cached immutable and derived from the same predicate as mining. A full-volume GameTest harvests exactly 1,675 cells after four exclusions: player-placed rock, denied claim, machine and bedrock. Outer-petal ore is harvested and an immediately exterior block is untouched. Three JUnit tests prove volume, symmetry, old-volume retention and exact six-face boundary. EN/ES summaries updated. No combat change, fluid/lava placement or new particle emissions.

Initial CI 44177744653 completed gameplay and graphical scenes but failed the strict log scan due to Mojang authentication returning HTML instead of JSON. No log filter was relaxed. GitHub refused an explicit rerun; after adding the previous-quarry containment test, the next full run passed cleanly. Neither successful graphical smoke nor this evidence is manual visual approval or Windows/Ghouls certification.

JAR `special-pickaxes-1.20.1-5.11.11.jar`: 590258 bytes; SHA-256 `5ef01cbb5e801deef17fce42c2f0dbf4d515564c21988757119a2c5a95dec615`. Authenticated personal artifact `14374521019` (7 days), full forge-validation artifact `14372844769`. No public release created; third-party artwork redistribution remains unapproved.

### Historical progress notes

## 5.11.11 — validation pending

Hellspec primary expanded from 353 to 1,679 candidate cells (five overlapping ellipsoidal petals, envelope 25×7×25, radius 12 and half-height 3). Mining remains scheduler-budgeted with existing natural-block, ore, claim, machine, bedrock and drop-pressure protections. Shared radial geometry and cached immutable six-face boundary use the same definition. No combat buff, fluids, lava placement, ambient VFX or new particle emissions. EN/ES summaries updated. Added three geometry/boundary JUnit tests (including retention of all 353 previous cells) and a full-volume Minecraft safety regression; updated the historical shape contract to the new intended bounds. CI 44177744653 passed 153 JUnit and all 398 GameTests, packaged server and every graphical scene. Strict client log validation failed on Mojang authentication service unavailability (HTML response parsed as JSON), not a mod exception. Kept the strict scanner unchanged; requested rerun was refused by GitHub. Added the previous-volume containment test and triggered fresh full CI. 5.11.10 remains the verified build until a completely clean run.

## 5.11.10 — complete CI verified

Runtime commit `45d5cbbe02e4814c807d36458b0460ed4ded5eff`, [CI 44170280427](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/44170280427): SUCCESS. 151 JUnit with zero failures/errors/skips, all 397 required GameTests, packaged-server smoke and graphical-client smoke passed. Client log confirms 32 manual renders and 32 closes. Local 116 Python tests (no skips), 25 resource checks and secret scan passed. Retrieved evidence: `/tmp/sp-ci51110-green` (temporary, not a durable publication).

Radial abilities now use prewarmed immutable plans, eliminating per-cast volume counting and shell searching from scheduler peeks. All four shapes and radii 0–12 are compared with historical traversal; geometry, ordering, attempt caps and execution-time protections are preserved. Coordinate objects are shared across plans; cursors and centers remain per cast. Copied manual-header icons share the existing bounded display cache. No measured FPS/timing claim, no potency reduction, no new particles or combat changes.

First CI 44167246767 passed JUnit/GameTests/server but failed graphical activation after a manual capture (no input edge logged). Client smoke now waits for real render and close acknowledgements before pressing activation; no retry or synthetic success. Four Python ordering tests enforce the handshake. The final CI passed every graphical scene; this is automated smoke coverage, not manual visual approval or Windows/Ghouls certification.

JAR `special-pickaxes-1.20.1-5.11.10.jar`: 590073 bytes; SHA-256 `49b497246fab43a7caf87a4924d1209df2c7c566e0eef5ca05ae48d62634fccc`. Personal authenticated artifact `14369880511` (7 days), full validation artifact `14369501040`. No public release created; third-party artwork redistribution remains unapproved.

### Historical progress notes

## 5.11.10 — validation pending

Replaced per-activation radial candidate counting and repeated shell searching with shared immutable geometry prepared during mod setup. Every shape/radius preserves the original Chebyshev-shell / x / y / z traversal. Coordinates are shared between plans; each cast owns only its cursor and center. Configured attempt caps and execution-time permission, provenance and drop-pressure checks remain unchanged. Completion at the final candidate remains exact. Added exact-order/unit invariants for all four shapes and radii 0–12, plus a Minecraft independent-cursor/config-cap regression. Manual copied-header icons now reuse the same bounded display cache as the picker instead of allocating ItemStacks per render. No new VFX or power/geometry changes. CI 44167246767 passed 151 JUnit, all 397 GameTests and the packaged server. Client smoke failed waiting for an activation edge after the manual capture; no edge was logged. Replaced fixed-delay manual open/close sequencing with render and close acknowledgements, fail-closed with no retry, and four Python state-order tests. Full validation pending; 5.11.9 remains the last verified build.

## 5.11.9 — complete CI verified

Restored the alternate-started feedback for the streaming Choir/Hellspec jobs, reporting the actual configured number of scheduled cells without building a preview list or scanning the world. Added a Minecraft ceiling-boundary regression for both shapes and a geometry translation test over every cell in all horizontal orientations. No extra particles, combat changes or permission relaxations. Verified runtime commit `462e6ba97649bc7938f775fb611b637874d9a90e`: [CI 44162211767](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/44162211767) SUCCESS; 148 JUnit with zero failures/errors/skips, all 396 required GameTests, packaged server and graphical client checks passed. Local 112 Python tests passed without skips, 25 resource checks and secret scan passed. Evidence retrieved to `/tmp/sp-ci5119-green` (temporary). No manual visual, Windows or Ghouls approval.

JAR `special-pickaxes-1.20.1-5.11.9.jar`: 585686 bytes, SHA-256 `89873dc47136ce970fe108c9ea6b07aeed0506a2c472f3a78c36b12fc35ac01d`. Authenticated personal artifact `14365576665` (7 days), full forge-validation artifact `14363909299`. No public release.

## 5.11.8 — complete CI verified

Runtime commit `61101827ef922bfb53f1fe6f9b781e4e9c66b3f2`, [Forge run 44157295693](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/44157295693): SUCCESS. 147 JUnit (zero failures/errors/skips), all 395 required Minecraft GameTests, packaged server and graphical client smoke checks passed. Evidence retrieved to `/tmp/sp-ci5118-green` (temporary workspace location, not a published archive). No manual visual approval or Windows/Ghouls compatibility claim.

Choir alternate streams a roof-clipped 9×7×48 vault (2,832 cells); Hellspec alternate streams an 11×11×48 chimney (5,808 cells). Constant plan memory and scheduler-budgeted execution. Regression coverage includes exact geometry, natural/placed blocks, denied cells, machines, bedrock, ore harvesting, unloaded chunks, drop-pressure cursor preservation/resume and callback tool swaps. EN/ES tooltips and manual descriptions match. No combat or ambient-VFX changes.

The first full run (44155208932) passed the new excavation tests but failed the historical Worldloom root timing fixture. Isolated that fixture using fixed-size, separated, gravity-free targets and explicit velocities; no production snare changes. The following compile caught an unqualified test cleanup reference, corrected before the final green run. Neither failed run is release evidence.

JAR `special-pickaxes-1.20.1-5.11.8.jar`: 585604 bytes; SHA-256 `299c30b1f31e5c6a1633f0fa76b7f6c20e85567aa24b5fd17727093bce4cb540`. Authenticated personal artifact `14363880574`, retained 7 days; full forge-validation artifact `14363601441`. No public release created; third-party artwork redistribution remains unapproved.

### Historical progress notes

## 5.11.8 — validation pending

Choir alternate now streams a 9×7×48 roof-clipped vault (2,832 cells); Hellspec streams an 11×11×48 chimney (5,808 cells). Constant plan memory; scheduler-budgeted execution and existing natural-block, claims, harvest, chunk and drop-backpressure checks. Three geometry unit tests and five Minecraft regression tests added, including cursor-preserving drop backpressure/resume and tool swaps inside claim callbacks. EN/ES descriptions updated. No combat-radius changes or new ambient effects. CI 44155208932 compiled successfully: 147 JUnit passed and the five new excavation GameTests passed. Full runtime validation failed in the historical Worldloom root timing test. Its fixture now uses a fixed-size slime, separated airborne targets and controlled velocity rather than random size, collision overlap and physics drift. No production snare logic changed. Full CI rerun pending; 5.11.7 remains the last verified build.

## 5.11.7 — calzada de 64 bloques validada

Commit probado `bb023afbe741a5e1058bfe046c6da693de4d8b5a`.
CI https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/44146556631 — success.
144 JUnit sin fallos/errores/omitidos; 390 GameTests requeridos aprobados;
cliente gráfico y servidor empaquetado aprobados. Local: 112 Python sin omitidos
con Pillow, 25 recursos; secrets 322 sin firmas.

Nuevos GameTests confirman 64 colocaciones por 64 bloques de offhand, reserva
de inventario intacta y celda 65 intacta. Denegación en celda 40: se detiene
con 39 colocaciones y 25 bloques restantes, sin saltar el claim.

JAR `special-pickaxes-1.20.1-5.11.7.jar`: 580224 bytes.
SHA256 `3131a2a7e15f22f5e671a5176703f20bf32484691e8f2a93fed545d2dc7c1dca`.
Descarga autenticada temporal (7 días):
https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/44146556631/artifacts/14357583794
No hubo release pública nueva. No certifica Windows/Ghouls ni todas las animaciones.
El subconjunto Checks no retuvo manual-worldloom: no se afirma inspección visual
nueva de esa escena. La CI de modelos puros anterior sigue como evidencia separada,
no se atribuye un rerun nuevo a este commit que no cambia esos modelos.

## 5.11.7 — calzada Worldloom de una pila completa (CI pendiente)

Secundaria ampliada de 32 a 64 bloques, constante BRIDGE_LENGTH. Conserva
pago exacto solo desde mano secundaria, rechazo de material con NBT,
planificación sin saltar obstáculos y cancelación al fallar un paso.
No carga chunks ni cambia permisos, materiales o efectos de combate.
Textos bilingües de secundaria actualizados a 64.

Dos GameTests nuevos: colocar exactamente 64 con una pila de offhand sin tocar
reserva de inventario ni celda 65; denegar celda 40 y exigir solo 39 pagos,
25 bloques restantes en mano y ninguna colocación a partir de la zona denegada.
La versión verde anterior sigue 5.11.6 hasta completar esta nueva cadena CI.

## 5.11.6 — cadena completa en verde

Commit probado: `95fe6729e0483043d2e906d31b0001f20652ac4f`.
- Forge CI: https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43998074898 — success.
- 144 JUnit: cero fallos, errores u omitidos; incluidos los cinco de ManualWheelScroll.
- 388 GameTests requeridos aprobados: incluye Worldloom 2350/2352 celdas con mena
  y roca colocada intactas, límites exactos y parada de sección ante máquinas.
- Cliente gráfico y servidor empaquetado aprobados; 32 manuales renderizados.
- CI independiente: https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43998074916 — success.
  Compila producción con Java 17 y exige más de 10.000 comprobaciones de modelos.
- En este run Forge el wrapper usó un solo intento. Los bloqueos de dependencias
  anteriores son históricos: no se deben presentar como el estado actual.

JAR `special-pickaxes-1.20.1-5.11.6.jar`: 580190 bytes.
SHA256: `f6396605365a18a8a990cb0a5586c4b9724787e95c9ab2790e9a304b199870b6`.
Descarga autenticada temporal (7 días):
https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43998074898/artifacts/14291349249
Evidencia de modelos puros:
https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43998074916/artifacts/14291260633

No se publicó una release nueva. No certifica Windows/Ghouls, animaciones completas
ni aprobación estética. El export Checks acotado no incluyó la captura del manual
Worldloom: no se afirma inspección visual de esa escena en esta versión.

## CI Java independiente para los modelos del manual (pendiente primera ejecución)

Se añade workflow `Pure Java manual models`: JDK 17, javac --release 17 y un
harness sin Gradle/Maven/Forge/JUnit. Compila las tres clases de PRODUCCIÓN
ManualScreenLayout/ManualScrollModel/ManualWheelScroll y ejecuta acumulación,
extremos, inversión, reset, 10000 entradas aleatorias, layouts pequeños/extremos,
selector y 260 alturas de barra. No usa una traducción del algoritmo a Python.

Genera evidencia con SHA de commit y hash de cada fuente solo tras completar
las comprobaciones. Los fallos borran cualquier informe verde anterior.
Tres tests Python comprueban ese contrato del ejecutor; no son las pruebas Java.
Workflow separado, sin permisos de escritura, sin exportar binarios del mod.
Su éxito NO equivaldrá a build Forge, renderizado, JUnit ni GameTests aprobados.

## Resultado CI del scroll preciso

Run 43925814163, SHA `6c21d3caf75c2b8a988b2e864cda531497bbe7d7`: failure
antes de compilar por dependencias Forge. Primer intento: timeout de DiffPatch y
JarJarMetadata. El wrapper hizo su único reintento autorizado; segundo intento:
DiffPatch ausente. Se conservó fallo final, sin JUnit/GameTests ejecutados.
Los cinco JUnit del scroll siguen pendientes. No hay captura ni binario nuevo
validado. Local: 109 Python, 25 recursos, parser 166 Java; secrets 318 sin firmas.
No confundir esas comprobaciones locales con compilación del mod o test visual.

## Manual: scroll preciso para trackpad (pendiente CI)

Se añadió `ManualWheelScroll`, un acumulador fraccional independiente para el
contenido y el selector de copias. Sustituye el salto fijo por cada evento mínimo:
un notch conserva el recorrido habitual, pero los deltas pequeños se acumulan.
La inversión de dirección descarta el residuo anterior; los extremos no acumulan
presión. NaN/infinito se rechazan y desplazamientos enormes se saturan sin overflow.
Resize, cierre, navegación por teclado y arrastre reinician el residuo correspondiente.

Cinco JUnit nuevos cubren fracciones, extremos, inversión/reset, entradas inválidas
y separación de regiones. Aún NO ejecutados: falta CI/Java funcional. Localmente
109 Python, 25 recursos y análisis sintáctico de 166 Java correctos; el parser no
sustituye compilación ni validación visual. Se conserva versión 5.11.6 sin publicar,
con Worldloom y este cambio pendientes. Último binario validado sigue 5.11.5.

## Última comprobación43923206173: Forge sigue sin servir dependencias

SHA `cf067062d49472ea36677e10e502dc6f00b97608`: failure de :classpath,
antes de Java/tests. Ahora faltan POMoficiales de unsafe0.2.0,srgutils0.6.2,
DiffPatch2.0.12yJarJarSelector0.3.19. Los404no son prueba de que esas versiones
sean inválidas: el upstream devolvió distintos artefactos ausentes entre runs.
No se aplican más cambios arbitrarios de resolución ni versiones para ocultarlo.
El wrapper transmitió la evidencia y mantuvo salida no-cero, sin reintento de
artefactos ausentes. Local109Python sin omitidos con Pillow y25recursos correctos.

Inicio manual por workflow_dispatchsigue403por permisos de la integración;
push sí funciona y los cambios están guardados. No hay build5.11.6aprobada.
Última build verde5.11.5. Retomar cadena CI completa cuando Forge se recupere;
no declarar las mejoras Worldloom verificadas por disponer solo de testsPython.

## Diagnóstico Gradle con memoria acotada y salida en vivo

workflow_dispatch rechazado403Resource not accessible by integration; no es
necesario pedir tokens al usuario. Nueva CI se dispara por push del ejecutor.
El wrapper deja de acumular stdout completo en memoria: transmite todo a CI
y guarda cola256000caracteres. Si hubo truncado, no reintenta con evidencia
incompleta. Estado final real, límite2y exclusión de fallos de pruebas intactos.
Tres tests nuevos ejecutan subprocesos Python reales y verifican log sin duplicar,
estado9preservado y truncado acotado que deniega reintento. CI nueva pendiente.
No se afirma compilación5.11.6ni recuperación del artefacto mergetool hasta verla.

## Resultado último run43919178874: bloqueo externo concreto, sin reintento indebido

SHA probado `f6575a8e0df327f300603fb39c3720c7707154d5`: failure antes de
compilar, ya con classpath de plugin resuelto. Falta el artefacto oficial
`net.minecraftforge:mergetool:1.1.7:api`, URL:
https://maven.minecraftforge.net/net/minecraftforge/mergetool/1.1.7/mergetool-1.1.7-api.jar
Log contiene DEPENDENCY_ATTEMPT1/2y Could not find; correctamente NO hubo
segundo intento. No hubo JUnit/GameTests ni binario5.11.6validado. No sustituir
mergetool por otra versión/artefacto arbitrario para eludir el fallo upstream.

Local106Python sin omitidos(Pillow instalado),25recursos; secrets316sin firmas.
Cambios y diagnóstico guardados en la rama. Última entrega validada continúa
5.11.5(ec7b0f0/CI43904324802). Próximo paso es comprobar recuperación de este
artefacto y ejecutar la cadena completa; no seguir acumulando buffs sin validación.

## Reintento acotado de resolución, no de pruebas

Run43917878613superó classpath de plugins y falló configurando _compileJava_1
por Read timed out en eventbus6.0.5.module oficial. No compiló ni ejecutó testsJava.
Se incorpora tools/gradle_dependency_retry.py: como máximo2intentos, espera60s,
solo fallo de configuración/resolución con timeout/429 y ANTES de cualquier
>Task. Compilación/tests, artefactos ausentes, fallosTLS/autorización y señales
no se reintentan. Siempre devuelve el estado final y conserva todos los logs.
Cinco pruebas de wrapper cubren éxito tras timeout, límite2, exclusiones,
clasificación429y señales. La suiteCI de juego/cliente sigue sin omisiones.
Nueva ejecución pendiente; no afirmar validación antes del resultado real.

## 5.11.6 — aislamiento del classpath de plugins (CI pendiente)

settings.gradle ahora separa ForgePluginArtifacts(solo net.minecraftforge y
subgrupos)de CentralPluginDependencies(resto, endpoint oficial repo1).
Esto corrige el caso previo donde Gradle encontraba el POM de gson/jsr305 en
el proxy Forge y quedaba vinculado a ese repositorio aunque allí faltara el JAR.
Se elimina el fallback de Plugin Portal: los únicos plugins son Java incorporado
y ForgeGradle directo. Sin cambios de versiones ni de pruebas de juego.
Nuevo test de fuente cubre ambos filtros. No garantiza disponibilidad del upstream;
JarJarSelector/srgutils aún requieren que Forge sirva sus artefactos oficiales.

## 5.11.6 — último resultado: plugin resuelto, JARs de dependencias ausentes

HEAD probado `3af29cd1f8a3e23ac1c175bcf253f454b6d8c072`, run43916095262:
failure durante configuración:classpath. ForgeGradle6.0.54ya se resuelve,
pero el repositorio oficial devolvió Resource missing para JARs requeridos:
net.minecraftforge:JarJarSelector:0.3.19,net.minecraftforge:srgutils:0.6.2,
y artefactos proxy como gson2.10.1/jsr305/checker-qual. No hubo compilaciónJava,
JUnit/GameTests ni nuevo binario. No cambiar versiones de esas dependencias
al azar ni añadir repositorios ajenos para ocultar el fallo del upstream.

Quedan guardados diagnóstico--info, resolución directa/pin del plugin y
selección oficial de Central. Local100Python sin omitidos con Pillow y25recursos
correctos. Estos tests son de fuente/recursos, NO prueba de disponibilidad Maven.
Último binario validado sigue5.11.5/CI43904324802. Worldloom5.11.6implementado
pero pendiente de que se recuperen las descargas y pase toda la cadena de CI.

## ForgeGradle fijado a la versión observada en evidencia

Run43915566706mostró404(Resource missing)para maven-metadata.xml de ForgeGradle
en ambos repositorios. Se fija6.0.54, cuya descarga/carga exacta consta en el
run43912465024(POM,module,JAR). No es una versión inventada ni actualización
aotra rama: evita metadata de rango dinámico y hace reproducible la resolución.
Los tests de dependencias nuevos comprueban versión fija, módulo oficial y
exclusión de coordenadas que no corresponden a Maven Central. CI pendiente.

## Diagnóstico HTTP confirmado y selección de repositorios

Run43912465024sí descargó y cargó ForgeGradle6.0.54 desde el repositorio
oficial: el paso useModule superó el fallo inicial. Luego falló al resolver
_compileJava_1por HTTP429Too Many Requests de Maven Central, incluso para
coordenadas Forge/Minecraft inexistentes allí; también registró timeout de Forge.
No se ejecutaron testsJava. No afirmar corrección completa de infraestructura.

Se prioriza Forge oficial para plugins y se usa el otro endpoint oficial de
Central(repo1.maven.org)para dependencias generales, excluyendo grupos
net.minecraft/net.minecraftforge/cpw.mods de consultas a Central. No se cambia
versión de Forge/Gradle ni se usan repositorios no oficiales ni TLS inseguro.
Nueva ejecución pendiente; los errores de red no se convierten en aprobaciones.

## 5.11.6 — corrección de resolución de plugin en validación

Se conserva ForgeGradle[6.0,6.2)y el repositorio oficial. settings.gradle
resuelve explícitamente `net.minecraftforge.gradle:ForgeGradle` por useModule,
sin depender del artefacto marcador separado que falló en ambos runs anteriores.
Coordenadas contrastadas con build.gradle oficial FG_6.0(groupnet.minecraftforge.gradle,
proyectoForgeGradle, idnet.minecraftforge.gradle). No se sustituye por mirrors ni
se deshabilita TLS. CIbuild añade--info para guardar causas HTTP/resolución
si el módulo también falla. Esto es una corrección pendiente, no CIverde.

## 5.11.6 — implementación guardada; validación bloqueada en dependencias

Segundo run43910619548(884282d68e126fb42aa9eccfbf72545d40bf8a5e)también
falló al resolver ForgeGradle, antes de compilar. Evidencia descargada y comprobada:
no hay JUnit/GameTests ni JAR5.11.6validado. No se cambió arbitrariamente versión
del plugin ni se omitió validación. Último binario verde sigue5.11.5/CI43904324802.
Los cambios Worldloom y nuevas pruebas están subidos;97Python sin omitidos
con Pillow y25recursos correctos. Secrets313sin firmas. JUnit de geometría y
GameTests nuevos siguen pendientes de ejecución por la resolución de dependencias.
Próximo paso: recuperar acceso al repositorio de ForgeGradle y volver a ejecutar
build/test/GameTests/cliente/servidor antes de entregar binario5.11.6.

## Diagnóstico inicial 5.11.6

Run43910083914falló ANTES de compilar: no se resolvió el plugin
net.minecraftforge.gradle:[6.0,6.2)desde los repositorios de plugins.
No hubo ejecución JUnit/GameTests ni JAR validado. Se intentó rerun fallido,
pero GitHub lo rechazó. Nuevo commit añade geometría Worldloom en seis ejes
y dispara otra ejecución sin saltar fases ni rebajar pruebas. Local97Python
sin omitidos con Pillow y25recursos correctos. Nueva CI pendiente.

## 5.11.6 — Worldloom ampliado (CI pendiente)

Primaria de5×5×16a7×7×48:2352celdas potenciales frente a400. Sin cambiar
presupuestos por turno, carga de chunks ni seguridad de secciones. Conserva
menas y roca colocada; máquinas/fluidos/claims siguen siendo barreras que
terminan la ruta antes de atravesarlas. Secundaria conserva puente pagado32.
Textos bilingües principales/secundarios corregidos: sin contorno verde retirado
ni antigua promesa de inmovilización de hostiles en la secundaria block-only.

Nuevo GameTest exige2350bloques extraídos de2352, preserva mena/placed y
límites laterales/de profundidad. Otro exige que una máquina en el borde nuevo
cancele antes de excavar la sección. JUnit de perfiles ahora exige identidad
única SIN la excepción anterior de Worldloom/core drill; área actual49.
Pendiente CI antes de afirmar compilación y cliente/servidor aprobados.

## 5.11.5 — Fault Choir validado

Commit probado `ec7b0f0e2de3ec343e46ebaedee7e500a5dde4e4`.
CI https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43904324802 : success.
138JUnit sin fallos/errores/omitidos;386GameTests aprobados;cliente gráfico y
servidor empaquetado aprobados. Local96Python con Pillow sin omitidos,25recursos.
Inspeccionado manual Choir español1280×720: descripción5×5/48correcta, sin recortes.

Primer run43903383765detectó perfil idéntico al taladro centrado en el test de
identidad geométrica. Corregido sin quitar la aserción: sección Choir alineada
con pies(-1..3respecto al origen de cabeza),5×5completa/1200celdas. Conserva
pruebas de barreras, exactitud de longitud y celdas exteriores intactas.

JAR `special-pickaxes-1.20.1-5.11.5.jar`,579138bytes;
SHA256 `8081ee1275b83da7e252479f32c24f0bb2eb818824fdad28b5413dcba996a388`.
Artefacto autenticado temporal:
https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43904324802/artifacts/14246481087
Sin release público ni afirmación de compatibilidad Windows/Ghouls/animaciones completas.

## 5.11.5 — galería Fault Choir (CI pendiente)

Primaria ampliada de2×2×20(80celdas) a5×5×48(1200celdas),15veces el
volumen potencial. Sigue comprobación previa por sección, revalidación antes
minado, scheduler compartido y pausa por drops. Secundaria mantiene galería
abovedada7×5×24. Sin aumentar partículas ni reactivar contornos retirados.
Textos bilingües sincronizados; tooltip secundario ya no promete combate obsoleto.

JUnit nuevo verifica1200celdas únicas en seis direcciones y límites de sección.
GameTest de recorrido comprueba último bloque47, preserva48y borde lateral3,
modelando recogida entre ticks manuales sin relajar límite de drops. Se conservan
pruebas de funciones antiguas de feedback, que no reactivan emisiones.
Pendiente CI antes de afirmar compilación/juego/cliente aprobado.

## 5.11.4 — buff Seam validado

Commit probado `bba971017124e3d4be5bebcfade52ba4fab4f4b0`.
CI https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43891412754 : success.
137JUnit sin fallos/errores/omitidos;386GameTests aprobados, incluido el nuevo
fixture de1331bloques con exactamente1024retirados y protección de mena/placed.
Cliente gráfico y servidor empaquetado aprobados. Local96Python sin omitidos,
25recursos correctos; secrets311sin firmas. Inspeccionada captura real Seam
español1280×720: alcance1024/15×15correcto y controles visibles sin recortes.

JAR `special-pickaxes-1.20.1-5.11.4.jar`,579210bytes;
SHA256 `437fb6e66ebf1ebd08d8ea0460edaad61bf44763a8db64a1913c4d58d2b9d2bf`.
Artefacto autenticado temporal:
https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43891412754/artifacts/14238671596
Sin release público ni afirmación de compatibilidad Windows/Ghouls/animaciones completas.

## 5.11.4 — Seam Ripper ampliado (CI pendiente)

Primaria: tope1024bloques (antes256), búsqueda hasta2048posiciones (antes512).
La búsqueda termina al reunir1024candidatos: evita inspeccionar roca que ya
no se extraería. Sin cambiar presupuesto por turno, pausa por drops, chunks,
material exacto ni revalidación de claims/bloques colocados antes de excavar.
Textos bilingües Seam sincronizados con1024y secundaria15×15; se elimina una
promesa de rastro luminoso continuo que el rediseño event-only ya no emite.

Nuevo GameTest construye1331bloques aislados, modela recogida entre turnos y
exige exactamente1024retirados preservando mena y roca marcada por jugador.
Python impide reintroducir límites256/512o cara7×7en los textos Seam.
Pendiente compilación/cliente/servidor CI; no se declara verde anticipadamente.

## 5.11.3 — conexión recuperada y CI verde

Se recuperó la conexión; se restauraron los cambios pendientes sobre el HEAD
remoto sin sobrescribir trabajo. Commit probado `651b7538ff39cee09f738a776d2097130980c5d6`.
CI https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43884854097 : success.
137JUnit sin fallos/errores/omitidos;385GameTests aprobados;cliente gráfico,
32manuales renderizados y servidor empaquetado aprobados.

Inspeccionadas capturas reales Crucible-stone e Interregnum-aura a1280×720/español:
texto visible, instrucciones contextuales correctas y panel compacto sin clipping.
No certifica todas las escalas/idiomas/animaciones ni Windows/Ghouls.

JAR `special-pickaxes-1.20.1-5.11.3.jar`,579220bytes;
SHA256 `315ca708224193c88dfc8b93f81beb6ce55c2eebdd88712a4d50183f1c76d238`.
Artefacto autenticado temporal:
https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43884854097/artifacts/14236145832
Sin release público nuevo. Las notas de bloqueo siguientes son históricas/resueltas.

## Estado local 5.11.3: subida bloqueada por conexión

Commit de implementación `f5e49eb`. Los intentos de push devolvieron
`gnutls_handshake() failed: The TLS connection was non-properly terminated`;
`gh api rate_limit` devolvió EOF. No fue un error de credenciales y no se pidieron.
Cambios guardados localmente, aún sin CI nueva ni binario5.11.3validado.
Local:95Python sin omitidos con Pillow,25recursos,162Java parseados sin errores;
el parser no sustituye javac/JUnit/GameTests. Secrets311entradas sin firmas.
Último binario validado sigue siendo5.11.2/441d256/CI43796976117.

## 5.11.3 — controles claros y manual compacto (CI pendiente)

El manual diferencia activación/pausa, campos que se desactivan con la misma
tecla, regiones que requieren esquinas y alternativa que cancela trabajo/selección.
Regiones muestran el gesto real de clic izquierdo para ambas esquinas; teclas
siguen resolviéndose en vivo y el contexto sigue la habilidad copiada.
Panel máximo reducido340→260píxeles de GUI para evitar grandes zonas vacías.
Scroll, clipping, teclado y selector se conservan.

Tres JUnit nuevos cubren128combinaciones de geometría GUI, panel compacto y
los260altos de scrollbar. Python cubre traducciones de los cinco controles.
Pendiente CI/inspección gráfica; no se asume resultado antes de ejecutarla.

## 5.11.2 — validación confirmada

Commit probado `441d2569bd03e8d2ae81c39d45ddbf824d958676`.
CI https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43796976117 : success.
134JUnit sin fallos/errores/omitidos;385GameTests aprobados;cliente gráfico,
32manuales renderizados y servidor empaquetado aprobados. Local94Python sin
omitidos y25recursos correctos. Inspeccionadas capturas reales de Icarus-wide y
Eventide-gravity_out en1280×720: descripción específica correcta y texto visible.
No es una evaluación visual completa de VFX, otros tamaños/idiomas o modpacks.

Primer intento43796716602falló en JUnit por inicializar ArtifactKind/SoundEvents
sin bootstrap de Minecraft. Se desacopló la geometría pura mediante Shapeenum;
no se omitieron pruebas ni se relajaron sus aserciones. Nuevo intento todo verde.

JAR `special-pickaxes-1.20.1-5.11.2.jar`,577902bytes;
SHA256 `fd8db251184a4a282a31e798fcecbaf10a9834fe91229844b37bfa7383e04ab7`.
Artefacto autenticado temporal:
https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43796976117/artifacts/14195168983
Sin release público. No afirma redistribución autorizada de assets ni prueba Windows/Ghouls.

## 5.11.2 — identidad visual de activación y manual por modo (pendiente CI)

Las ráfagas custom dejan de usar un anillo idéntico: alas ascendentes Icarus,
espiral Iridium, retícula Seam, onda Choir, caída Exodium, hélice Hellspec/Crucible,
raíles Worldloom, corte circular Axiom y pulso Palimpsest. Mismos16puntos por
activación,256globales/tick y deduplicación por jugador; sin suscriptor ambiental
ni texturas generadas. Marco horizontal estable incluso mirando arriba/abajo.
Pruebas JUnit nuevas: puntos únicos/finitos/acotados, orientación y rechazo de índices.

Descripciones específicas bilingües para TODOS los modos de picos multimodo,
incluyendo los12materiales de Crucible y6excavaciones Worldbreaker. El manual
conserva sus tres bloques, controles reasignables y seguimiento del modo copiado.
Python comprueba cobertura/distinción/longitud de cada descripción. No se afirma
aprobación estética ni compatibilidad con Ghouls/Windows; nueva CI pendiente.

## 5.11.1 — CI verde y manual capturado

Commit probado `ed4410bbec763561d11370f3f230ca7e40c107c8`, ejecución
https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43794533685 : success.
131JUnit sin fallos/errores/omitidos;385GameTests aprobados;cliente gráfico y
servidor empaquetado aprobados.32aperturas reales de manual confirmadas por
ScreenEvent.Render.Post y capturas requeridas antes de activar cada escena.
Inspección visual local de la captura Icarus-forward: tres bloques concisos,
texto11×7correcto, controles visibles y sin desbordamiento en1280×720.
Esto no certifica visualmente los demás tamaños/idiomas/copia ni todas las animaciones.

JAR `special-pickaxes-1.20.1-5.11.1.jar`:573312bytes,
SHA256 `1d985e616b468ca552943a78c501fbf8ad53ba5ae45e0b1e7123937454927a70`.
Descarga autenticada temporal:
https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43794533685/artifacts/14194616616
Sin release público nuevo. Capturas completas en forge-validation del mismo run.
Local actualizado:93Python sin omitidos tras instalar Pillow;25recursos correctos.

## 5.11.1 — segunda fase en validación

- Icarus: cortes específicos ampliados de7×5/9×7 a11×7/15×9. Conserva
  comprobación previa por sección, movimiento seguro y presupuesto compartido.
  La secundaria conserva el ascenso hasta superficie y sus barreras de fluidos.
- Iridium: extracción elipsoidal de radio24/altura±12 (antes14/±7).
  Plan único inmutable precalculado; el mundo solo se consulta gradualmente
  bajo ORE_SCAN_BUDGET y presupuesto global, sin forzar chunks. Añadido rechazo
  explícito de alturas fuera del mundo. Recall sigue48/96 y ownership intactos.
- Manual: descripción primaria sensible al modo real, incluido modo copiado de
  Worldbreaker; Icarus muestra la geometría del corte elegido. Iridium explica
  alcance y recall sin relleno. Continúan tres bloques: primaria/secundaria/teclas.
- Nuevos JUnit: unicidad/orden/límites/inmutabilidad del plan Iridium y geometría
  Icarus en las seis direcciones. Pendientes de compilación/ejecución en CI.
- Local:93Python (1omitido sin Pillow),25recursos; no Java local.
- No se afirma validación visual del manual ni compatibilidad Windows/Ghouls.

## 5.11.0 — validación verde confirmada

- Commit probado: `9ca5fa1a16244697aab6baccbeb37f68178acffd`.
- CI: https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43735290477 — success.
- 129JUnit, sin fallos/errores/omitidos;385GameTests requeridos aprobados.
- Cliente real, controles reasignados, tooltips y servidor empaquetado: pasos CI aprobados.
- Galería de13páginas/26imágenes generada a partir de capturas y recursos verificados.
- JAR: `special-pickaxes-1.20.1-5.11.0.jar`,572854bytes.
- SHA256: `c4eb4acf51f8ebc7e8ad3292f4a003238968b68ff429dcb2f360096b56a98643`.
- Descarga autenticada temporal (7días): https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43735290477/artifacts/14170384567
- Sin release público nuevo. Autenticación no equivale a permiso de redistribución de assets.
- No valida Windows/Ghouls, todas las animaciones, ni aprobación estética. Manual
  simplificado; su revisión visual completa y mejoras específicas de Icarus/Iridium
  siguen pendientes. Buffs compartidos sí integrados. No afirmar rediseño total terminado.

## Cliente real detectó una regresión de traducción

CI43733821509 llegó al cliente gráfico tras las pruebas de servidor, pero su
comprobación de teclas reasignadas detectó que la nueva descripción ampliada
Eventide había perdido%1$s/%3$s. Restaurados ambos controles dinámicos, sin
volver a la prosa larga del manual. Nuevo Python cubre los dos idiomas.
El fallo se repitió por frame y el ZIP comprimido superó128MiBdescomprimido:
el extractor mantuvo su límite y se usó el Check de diagnóstico acotado,
sin elevar presupuestos ni declarar aprobado el run fallido. Nueva CI pendiente.

## Diagnóstico de la segunda regresión Axiom

CI43733112154 mostró status=paused y885pasos pendientes: el scheduler se
había detenido correctamente por acumulación de drops en el test de ticks
manuales sin tick de entidades (sin merge/recogida). La prueba ahora modela
recogida entre turnos y reanuda por el control normal, sin subir ni quitar el
límite de256drops. El radio ampliado de Eventide también requería aislar el
fixture negativo de botín a100bloques de altura y limpiar todo su radio50,
no solo20. Conserva rechazo/cooldown/durabilidad y contexto mutado intactos.
Los runs fallidos no se consideran aprobación de5.11.0.

## Primera compilación5.11.0:129JUnit correctos; dos expectativas históricas actualizadas

CI43731818984 compiló y pasó129JUnit. GameTests detectó dos contratos antiguos:
Seam aún exigía preservar la fila4del barrido anterior7×7y Axiom esperaba
extraer una celda a9cuando el radio por defecto ahora12deja esa celda dentro
del núcleo preservado. Se actualizan fixtures a borde7/fuera8para15×15y
radio_configurado−1para la envolvente de Axiom. Se conservan las aserciones de
ore/build protection, cara posterior intacta y núcleo preservado. No se
eliminan pruebas ni se acepta ese run fallido como validación del rediseño.

# 5.11.0 — reestructuración visual y habilidades OP; pendiente de CI

## Cambio visual solicitado
Los13modelos apuntan a sprites originales de Mythic Metals, sin editar píxeles,
recolorear, escalar ni generar arte. Fuente fija1cc825572b1e3a8697af197fa58da34636521ce4;
manifest registra ruta/dimensiones/SHA256de cada fuente. Créditos y términos
originales incluidos. Son assets reservados para la compilación personal
solicitada: publicación automática de binarios desactivada, también enChecks.
No se afirma permiso general de redistribución ni aprobación estética del usuario.

## VFX y UI
Se retira el suscriptor de auras de mano/Curios. Todos los emisores antiguos
pasan por la API retirada que no emite. No quedan envíos vanilla en el paquete
artifact: solo AbilityVfx emite una ráfaga breve de sprites custom, tras éxito
de activación/confirmación;16partículas por jugador/tick,256globales. Los campos
persistentes no mandan bordes/partículas y los efectos no muestran partículas
de poción. Se conservan las geometrías antiguas para regresiones y futura limpieza.
Manual: solo habilidad principal, secundaria y controles reasignados; sin perfil,
melee, costes, límites, curios ni párrafos de relleno. Panel más compacto,
colores neutros, scroll/clipping y selector de copia conservados.

## Potencia sin tick spikes
Presupuesto base8→32por jugador,96→192global; escaneo de menas32→96;
vein limit256→1024; campo600→1200ticks; enfriamiento principal20→10ticks,
secundarias mínimo100→40ticks. Las configs existentes no se sobrescriben.
Stasis cambia un bloque por Fractura Temporal11×11×11streaming con drops,
protección de construcciones, bedrock y claims. Axiom expone ese volumen sin
romper menas; Crucible transmuta esfera radio12; Choir galería7×5×24;
Hellspec chimenea7×7×32; Worldloom puente32; Eventide botín256/radio48;
Worldbreaker obtiene secundaria nativa11cúbicos; Seam barrido15×15;
Exodium pozo hasta64. Icarus e Iridium conservan sus mecánicas y reciben
las mejoras compartidas de velocidad/enfriamiento; no se afirma un rediseño
completo de todas sus primarias. Se mantienen daño4y secundarias mineras.

## Pruebas
TresJUnit nuevos:1331celdas únicas, centro primero/copia inmutable e índices
inválidos. TresGameTests nuevos: excavación volumétrica real, claims en ejecución
y registros custom/deduplicación VFX. Esperados129JUnit/385GameTests.
Local25recursos/87Python/parser158Java verdes; falta javac/Forge/cliente real.
La entrega467 inferior es histórica, no certifica esta reestructuración.

## Historial

# Estado vigente — 5.10.467 verificada

## Entrega verificada 5.10.467

- Runtime: `fe56becab9ce5d368116d031d3f7bca6b9a2dcf7`.
- [CI43683204081](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43683204081): completed/success.
- **126JUnit**, cero fallos/errores/omisiones; **382GameTests** completos.
- Cliente real:32escenas/64tooltips; `ALTERNATE_BINDINGS_REBOUND_OK`.
- Servidor empaquetado: `PACKAGED_SERVER_SMOKE_OK`; logs de runtime limpios.
- [Prerelease de prueba](https://github.com/Santi-PdR/Special-Pickaxes/releases/tag/test-5.10.467-43683204081).
- JAR: **567058bytes**. SHA256:
  `957c7481a45fac57cb5a1ed543453edbed57c4dbc250c90123e9b0e831c6d626`.
  Tamaño/digest del asset GitHub coinciden con RELEASE.json y SHA256SUMS de CI.
- Galería `artifacts/picos-5.10.467/`:13páginas PDF,26imágenes reales enZIP;
  CRC, traducciones es_es y assets comprobados contra el commit del runtime.
- Local:87Python conPillow,25recursos,parser155Java,secretos/diffcheck correctos.
- Sin compilación local Java ni instalaciónWindows; no certifica Curios instalado,
  Ghouls completo ni animaciones completas. Las esperasCI no son trabajo efectivo.

### Cambios acumulados desde460

- Manual: reconstruye tarjetas tras recargar el idioma, reinicializar y cerrar;
  misma cadena de locale no equivale a mismos recursos.
- Cosméticos: presupuesto real por audiencia y revalidación de visibilidad/rango
  aun al reutilizar una audiencia cacheada en el mismo tick.
- Curios: confirmación fresca sólo en la ranura original, sin rescaneo completo
  por cada callback; identidad exacta de la fuente preservada.
- Stasis: detiene beneficios pendientes al detener/reemplazar el campo o mover
  al portador/receptor durante permisos o efectos; no revierte beneficios previos.
- Crucible: selección acotada sin callbacks de permisos en el iterador; revalida
  proyectil, propietario, posición exacta y contexto antes del desvío.
- Eventide: sólo carga la herramienta capturada; un cambio de contexto cancela
  pulls pendientes y la confirmación cosmética del colapso invalidado.
- Worldloom: exige permiso también en el ancla antes de devolver un objetivo.
- CI: logs vacíos no cuentan como evidencia, GameTests requieren éxito explícito,
  retirada histórica idempotente y espera por run/SHA con salida inequívoca.
- Se mantienen13picos jugables, daño4, cero recetas y secundarias sólo mineras.

## Historial técnico (los pendientes siguientes son históricos)

## Esperas CI con resultado inequívoco y menor uso de API

wait_ci.py consulta sólo los metadatos de un run concreto a intervalos
limitados, sin descargar repetidamente todos sus jobs/Checks. Comprueba ID y
SHA completos; sólo conclusion=success termina con0. Fallos/cancelaciones
terminan con1, errores de consulta/identidad con2 y vencimiento con124.
La consulta fallida por cuota/autenticación no se reintenta en bucle. Diez
Python verifican transiciones, identidad, códigos, timeout y entradas inválidas.
Total local87Python conPillow. La espera sigue sin contarse como trabajo activo.

# 5.10.467 — contexto de colapso Eventide; pendiente de CI

Eventide no acepta cargas provenientes de una copia separada de la herramienta
del campo. Su colapso conserva la posición del portador al seleccionar drops:
si un listener lo mueve o reemplaza/detiene el campo, termina el lote y no
emite una confirmación de colapso desde el contexto invalidado. También exige
posición exacta del drop después del permiso, no sólo coincidencia de bloque.
Tres GameTests312–314 verifican desplazamiento sub-bloque del drop, movimiento
del portador y copias de herramienta sin carga; comprueban que24roturas con
la herramienta real siguen alcanzando el umbral normal.
Incluye465/466. Esperados126JUnit/382GameTests, pendientes de CI.
Local77Python conPillow/25recursos/parser155Java/secretos/diffcheck correctos.

## 464: verificación completa recuperada

Run43681728499 completed/success, commit7471264a42d254c3d6034706bcb24f3eeb80988f.
EvidenciaChecks descargada y SHA de cada archivo comprobado:126JUnit sin
fallos/errores/omisiones;372GameTests. Logs de GameTests,cliente y servidor
empaquetado limpios. Cliente32escenas/64tooltips. Se generó galería464 con
13páginas y26imágenes comprobando assets/nombres españoles contra el commit.
Inspección de la captura Crucible confirma el pico en mano, no toda su animación.
JAR566321bytes, SHA256d8df8ab1220d1d4fc5d939dbf235dbee6227783e4dbe0933fcf54fb35adb33ab.
Esta evidencia no valida465–467. La API GitHub alcanzó su cuota de lectura;
no se confunde con fallo de credenciales ni se omiten validaciones por ello.

## Endurecimiento de evidencias CI (sin omitir fallos)

El verificador de GameTests exige ahora tanto el conteo completo como la línea
All N required tests passed con el mismoN. También rechaza fallos individuales
o líneasERROR aunque aparezca una confirmación posterior contradictoria.
El escáner de runtime rechaza logs vacíos/blancos como evidencia insuficiente.
Cuatro pruebas Python adicionales cubren estos falsos positivos;77Python
conPillow y25recursos correctos localmente. No prueba por sí mismo Minecraft.

# 5.10.466 — desvío Crucible con permiso en ejecución; pendiente de CI

La selección de proyectiles del campo Crucible deja de ejecutar listeners de
permisos dentro de la iteración de entidades. Primero reúne hasta32candidatos
con presupuesto de inspección256; después comprueba permisos por candidato y
revalida identidad/contexto del campo, posición exacta del proyectil, vida,
dimensión, propietario hostil y trayectoria antes de cambiar la velocidad.
Una traslación sub-bloque o cambio a propietario aliado cancela el desvío;
si se mueve el portador, termina el lote. No añade daño ni altera entidades
aliadas. Tres GameTests309–311 cubren esos cambios durante el callback.
Incluye465. Esperados126JUnit/379GameTests; pendientes de CI.
Local parser155Java,25recursos,73Python conPillow y diffcheck correctos.

# 5.10.465 — entregas de campos resistentes a callbacks; pendiente de CI

Revisión de Stasis colocado: sus entregas de efectos podían continuar después
que un listener detuviera/reemplazara el campo o moviera al portador/receptor.
Ahora se revalida identidad exacta del campo y herramienta, vida, dimensión,
posición capturada, vencimiento y pertenencia al campo antes/después de cada
efecto. Para compañeros se exige alianza recíproca y no espectador. Si cambia
el contexto se detienen los siguientes efectos/alimento, sin revertir efectos
ya autorizados ni eliminar un campo sustituto. Eventide también revalida tras
su efecto de prisa antes de continuar. La posición de entrada al tick se
conserva a través del callback de permisos inicial.

Cuatro GameTests nuevos305–308: detener durante Dominion, mover receptor
sin salir del campo, sustituir por otro campo y mover portador en permisos.
Esperados126JUnit/376GameTests. Local73Python conPillow,25recursos,
parser155Java,escáner secretos y diffcheck correctos; no compilación local.
Incluye464, cuya ejecución43681728499 seguía pendiente al preparar este cambio.

## CI464: correcciones tras dos fallos, nueva ejecución pendiente

43681212818 compiló pero falló en dosGameTests. La audiencia revalidada había
perdido la identidad de lista estable que comprueba el test77: se conserva la
lista original sólo si todos sus miembros siguen siendo elegibles; si no,
se devuelve la filtrada sin repetir el escaneo. La prueba nueva304 se ejecuta
ahora síncronamente con reloj restaurado en finally, sin81ticks de otros
subsistemas; separa las aserciones para identificar un eventual fallo.
No se declara verde ni se publica galería464 con este resultado.

## Corrección de compilación del manual

CI43681067221 confirmó retirada histórica sin escrituras (40Checks,0updates),
pero detectó dos referencias a campos sustituidos en removed() del manual.
Corregidas a layoutRevision.invalidate(), igual que init(). El parser local
sólo comprueba sintaxis, no resolución de símbolos; no sustituye javac/Forge.
La corrección y464 siguen pendientes de compilación y pruebas completas.

# 5.10.464 — permiso en el ancla de raíces; pendiente de CI

WorldloomSnare ya comprobaba permisos en la posición actual, pero no en el
ancla capturada cuando el objetivo había sido desplazado a otro bloque.
Ahora verifica ambos destinos antes de devolverlo, incluyendo identidad del
binding, posición y elegibilidad después del callback. Una denegación libera
el vínculo sin teletransportar ni bloquear el movimiento. Un GameTest con
windup real, objetivo desplazado y ancla denegada verifica también que pueda
iniciarse un vínculo nuevo después. No cambia las secundarias mineras.
Incluye463. Esperados126JUnit/372GameTests; pendientes de CI.

## Seguridad CI: retirada histórica idempotente, sin fail-open

El run43680877100 falló antes de compilar en withdraw_unvalidated.py; no había
log exportado de ese paso. No se atribuye una causa concreta sin ese stderr.
La rutina anterior reescribía todos los Checks históricos ya retirados en cada
run. Ahora sólo modifica los que aún no tienen el marcador completo, pagina
más allá de100resultados y exporta verification-withdraw.log también al fallar.
Reintenta de forma limitada sólo errores transitorios; autenticación o fallo
persistente siguen bloqueando. Es compatible con gh antiguo sin --slurp.
Siete Python verifican idempotencia, alcance, paginación y bloqueo de errores.
Local73Python conPillow/25recursos/parser155Java/diffcheck correctos.

## Regresión intermitente detectada en CI histórica460

El run43679707143 (commit sólo de documentación2248a09) falló en
primaryRecoversItsImpossiblePersistedDeadline. Ese test activaba Stasis colocado
sin crear un objetivo: dependía de que el raycast encontrase otra estructura
vecina. La prueba de plazo usa ahora el modo aura, cuyo objetivo es el propio
portador. Se añade otra prueba del modo colocado con bloque propio, mirada y
comprobación explícita del raycast antes de activar; conserva las aserciones
reales de campo activo y deadline configurado. No se ignoran fallos ni se
relaja el escáner. Esperados126JUnit/371GameTests en463, pendientes de CI.

# 5.10.463 — manual tras recargas y contraste Crucible; pendiente de CI

ManualLayoutRevision liga las tarjetas envueltas al ancho, controles/contenido
y a la identidad de Language, no sólo al nombre es_es/en_us. Una recarga de
recursos con el mismo idioma invalida el texto cacheado. init también invalida
las tarjetas y termina un arrastre de scrollbar pendiente, manteniendo el
scroll sujeto al nuevo tamaño de contenido. Cuatro JUnit puros comprueban
caché estable, identidad tras recarga, controles/ancho e invalidación explícita.
No se afirma haber probado un resourcepack externo real.

Paradox Crucible recibe la décima adaptación de contraste reproducible,
gamma.86, con original, alpha y silueta conservados. Se mantiene el modelo
handheld y el nombre canónico del pico. No es un redibujo original.
Incluye461/462. Esperados126JUnit/370GameTests; sin build local.
Local25recursos/66Python conPillow/parser155Java/secrets/diffcheck correctos.
Sin daño/ataques/recetas nuevos; las secundarias siguen siendo mineras.

# 5.10.462 — consultas de ranura, privacidad y partículas; pendiente de CI

Las observaciones del puente Curios conservan la ranura descubierta y la leen
fresca directamente al confirmar, en vez de recorrer hasta64entradas en cada
revalidación. El evento pasa Equipped a la captura para no repetir la búsqueda
inicial. La fuente no migra a otra ranura ni acepta una copia equivalente.
CurioSlotScan.contains impide índices negativos, fuera de inventario o más allá
del límite. Dos JUnit nuevos cubren fronteras. Se contrastaron las firmas de
CuriosApi/ICuriosItemHandler/ICurioStacksHandler/IDynamicStackHandler con la rama
oficial1.20.x commit a91da6ba2396f6ed9042c8a47a471ca5efc97da8; esto no sustituye
probar Curios instalado.

Los flashes mineros Strata/Stasis ahora reservan el coste real para toda su
audiencia (máximo4personas), con conteos primario/acento limitados a3cada uno.
PicoStrata, órbita/borde/desvíoCrucible, progresoWorldloom, carga/colapsoEventide
y wireframes de dominio también descuentan partículas. La lógica y mensajes
siguen funcionando al omitir cosméticos. Tres JUnit verifican el coste clamped.

Se corrige la dirección de visibilidad: se pregunta si el portador es invisible
al observador, no al revés. La audiencia cacheada filtra de nuevo distancia,
dimensión, vida/espectador y visibilidad antes de reutilizarse dentro del tick.
Seis GameTests cubren privacidad, salida del radio, reserva exacta de20/58motes
y Stasis bajo saturación cosmética. Incluye461. Esperados122JUnit/370GameTests.
Local25recursos/66Python conPillow/parser153Java/secrets/diffcheck correctos;
sin build local. Sin ataques/daño/recetas nuevos ni cambios de secundarias.

# 5.10.461 — entregas de auras coherentes; pendiente de CI

AuraShareContext congela el nivel y posición del portador y revalida cada
aliado antes/después de callbacks de efectos. Once auras compartidas ya no
continúan una selección vieja si el portador se mueve, un aliado sale del
rango, cambia su relación o deja de ser elegible. Stasis comprueba de nuevo
entre absorción y ward; Heartwood entre renovación y alimento. Icarus exige
que ambos sigan en el aire. La parte ya autorizada no se revierte arbitrariamente.
El tick completo tampoco sigue al portador movido al conceder Night Vision o
su firma propia. Los enlaces de éxito exigen que el efecto se haya concedido.

Seis GameTests nuevos cubren movimiento del destinatario/portador, concesión
doble, salida de rango y veto real de MobEffectEvent.Applicable sin enlace
engañoso ni gasto cosmético. Esperados117JUnit/364GameTests; sin build local.
Local25recursos/66Python conPillow/parser151Java/secrets/diffcheck correctos.
No añade ataques, daño, recetas ni cambios en las secundarias mineras.

## Entrega verificada 5.10.460

- Fuente runtime: `c39a7b9df7bceee184ff3f264571e7108421a508`.
- CI43678491078 completed/success:117JUnit sin fallos/errores/omisiones,
 358GameTests; servidor empaquetado y logs validados.
- Cliente real:32escenas/64tooltips; ALTERNATE_BINDINGS_REBOUND_OK presente.
- Prerelease: https://github.com/Santi-PdR/Special-Pickaxes/releases/tag/test-5.10.460-43678491078
- JAR559543bytes,SHA256`381b5279d3e914c1ec3a74ed995a6882cfa6a248957209dc7f759bb7db36db10`.
- Asset749898528 uploaded; tamaño/digest API coinciden con RELEASE.json CI.
- Evidencia:/tmp/sp-ci460,recuperable por fetch_ci_evidence con fuente/run.
- Galería:artifacts/picos-5.10.460/ PDF13páginas/ZIP26imágenes;CRC/procedencia
 correctos. Nombres es_es y SHA256 de traducciones ligados al commit del JAR.
- Local25recursos/66Python conPillow/parser150Java/secrets/diffcheck correctos.
- No buildlocal ni accesoWindows ni certificaciónCurios/Ghouls real/animaciones completas.

## Galería 460 — etiquetas verificadas en español

El PDF y HTML muestran los nombres españoles del propio mod, no títulos
inventados a partir del ID. Se exige que es_es.json coincida byte a byte con
el commit del JAR capturado; su SHA256/locale quedan en PROVENANCE.json. Tres
pruebas rechazan traducciones de otra versión, nombres ausentes y valores que
no son texto. Los nombres HTML se escapan; los títulos PDF ajustan tamaño y
eliden sólo si no caben, conservando el nombre completo en la procedencia.
Los ZIP mantienen IDs canónicos en los nombres de archivo y las26imágenes
exactas. Local66Python conPillow/25recursos/parser150Java/diffcheck correctos.

# 5.10.460 — revalidación tras efectos e Interregnum legible; CI correcta

MiningObservations vuelve a validar herramienta, fuente Curios y actor después
de Lode Surge: MobEffectEvent también puede cambiar el equipo o mover al minero.
No continúa con propiedad de drops ni comparte a compañeros desde el nuevo
contexto. Lode Surge conserva la concesión ya autorizada, pero omite pulsos y
transferencias pendientes si se invalida la fuente durante el callback; no
revierte efectos ajenos. También revalida al portador y a cada aliado entre las
concesiones compartidas. Dos GameTests usan MobEffectEvent.Added real para
quitar la fuente o mover al portador durante la concesión.

Interregnum añade la novena adaptación de contraste reproducible, gamma.86,
con referencia/alpha/silueta preservados. Los créditos distinguen ahora el
redibujo histórico Worldbreaker de su adaptación runtime actual, eliminando
la afirmación contradictoria. No cambia daño, recetas ni secundarias.

El puente opcional ignora respuestas incompatibles/null del proveedor en vez
de hacer casts ciegos, y limita el escaneo de la ranura pickaxe a64entradas
(el slot predeterminado sigue siendo1). Tres JUnit cubren límites normales,
negativos y extremos. Incluye459. Esperados117JUnit/358GameTests. Local25recursos/
63Python conPillow/parser150Java/secrets/diffcheck correctos; no build local.
Verificado por CI43678491078:117JUnit/358GameTests.

# 5.10.459 — equipo diferido y firmas adicionales seguras; pendiente de CI

Iridium Curios conserva un EquipmentLease de identidad: se consulta la ranura
actual al admitir y confirmar la observación; una copia equivalente no sustituye
la fuente original. Cambios/quitar/vaciar el pico invalidan ritmo y marcado de
drops pendientes. Los adaptadores de inventario pueden proporcionar un lookup
vivo; el puente integrado usa CuriosCompat.currentPick/findFresh, sin reutilizar
la caché del tick en estas fronteras. Las consultas visuales conservan caché.
Los eventos de minería y daño del mod obtienen equipo fresco. No se añaden
recetas, daño ni secundarias de combate.

Se rechazan observaciones con actor inválido/herramienta vacía o distinta antes
de consultar drops. ArtifactItem reutiliza PassiveReactionContext antes de
las firmas adicionales de un golpe normal: si claims mueven alguno de los
actores, conserva el bookkeeping nativo pero no añade el efecto obsoleto.

Cuatro JUnit de identidad de equipo y siete GameTests nuevos. Los tests de
inventario usan proveedores de ranura simulados explícitos, no una instalación
real de Curios ni una certificación de esa integración. Pruebas anteriores de
LodeSurge ahora declaran ese adaptador en vez de fingir equipo real.
Esperados114JUnit/356GameTests. Local25recursos/63Python conPillow/parser148Java,
secrets/diffcheck correctos; sin build local. CI pendiente.

## Entrega verificada 5.10.458

- Fuente runtime: `f5082b28de716b0f0089946a34b1f2e42a8b909a`.
- CI43676520675 completed/success:110JUnit sin fallos/errores/omisiones,
 349GameTests, servidor empaquetado correcto y logs validados.
- Cliente real:32escenas/64tooltips; ALTERNATE_BINDINGS_REBOUND_OK presente.
- Prerelease: https://github.com/Santi-PdR/Special-Pickaxes/releases/tag/test-5.10.458-43676520675
- JAR555724bytes,SHA256`3d763a1c7218094f92367fe21d48f404277d08c59f3a13317ddbb6fac8d3a83b`.
- Asset749837917 uploaded: tamaño/digest API coinciden con RELEASE.json CI.
- Evidencia:/tmp/sp-ci458; galería artifacts/picos-5.10.458/ PDF13páginas,
  ZIP26imágenes, procedencia exacta por commit/manifest y CRC correcto.
- Local25recursos/63Python conPillow/parser146Java/secrets/diffcheck correctos.
- No build local, no instalaciónWindows ni certificación de Ghouls/animaciones completas.

# 5.10.458 — regresiones de defensa propia y contraste Worldbreaker; CI correcta

Distingue las firmas Curios de defensa propia de las respuestas que consultan
claims: Palimpsest, Worldbreaker e Iridium conservan su defensa en aventura sin
permiso de construcción. Un GameTest recorre los tres. Otro cubre Null Veil
compartido: no gasta recarga si un claim mueve al atacante; tras estabilizarse,
recupera un plazo corrupto pero mantiene los ocho segundos reales.

Worldbreaker_v2 se reproduce ahora desde la referencia conservada mediante
item_readability_asset.py con gamma.86. Es la octava adaptación reproducible;
no un redibujo. Tests verifican alpha/silueta, brillo no decreciente, modelo y
bytes reproducidos. Conserva su nombre de textura runtime para compatibilidad.

Incluye457. Verificados110JUnit/349GameTests; sin build local. Local25recursos,
63Python conPillow/parser146Java/secrets/diffcheck correctos. CI43676520675 verde.

# 5.10.457 — pasivas seguras y presupuesto de enlaces; incluidas y verificadas en458

PassiveReactionContext fija jugador, atacante, nivel y posiciones antes de
consultar claims. Tras callbacks no aplica represalias a actores movidos,
muertos, aliados o desautorizados; Null Veil no consume su recarga si el
contexto dejó de ser válido. Heartwood conserva su defensa propia, pero no
aplica raíces a un atacante movido por otro mod. No se añaden ataques ni se
modifican las secundarias mineras. Cuatro GameTests nuevos cubren movimiento
del atacante/del portador, revocación de construcción y defensa Heartwood.

MiningObservations exige la herramienta original también en observaciones
Iridium encoladas/Curios, y descarta al pasar a espectador. Dos GameTests
comprueban que no conceden Lode Surge ni propiedad de drops tras invalidarse.
Los siete enlaces antiguos de efectos compartidos también reservan ahora su
coste real para ambos espectadores, incluyendo el acento de Worldbreaker.
Un GameTest exige exactamente 58 partículas para los siete enlaces juntos.

Local: 25 recursos, 63 Python con Pillow, 146 Java parseados, secrets y diffcheck
correctos. Sin build local. Esperados 110 JUnit y 347 GameTests; no afirmar
resultados remotos hasta recuperar evidencia CI. Base visual preservada.

## Entrega verificada 5.10.456

- Fuente: `95b36f35908e32db1f630dfd6523cb2704da0da1`.
- CI: https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43674513875
- Prerelease: https://github.com/Santi-PdR/Special-Pickaxes/releases/tag/test-5.10.456-43674513875
- JAR 553744 bytes; SHA256 `40700d0844c55e267ba41349c5022bb1969a15ca0d46e333df99b3cb557cbdfa`.
- Asset GitHub749778973 uploaded: tamaño y digest API coinciden con RELEASE.json.
- Marcadores reales de cliente: ALTERNATE_BINDINGS_REBOUND_OK e INSTRUCTION_BINDINGS_REBOUND_OK.
- Galería: `artifacts/picos-5.10.456/`, PDF13páginas, ZIP26imágenes con CRC correcto;
  procedencia vinculada a manifest CI y recursos exactos del commit.
- No certifica todas las animaciones, Ghouls ni una instalación Windows.

# 5.10.456 — CI completa correcta; prerelease de prueba publicado

WorldSafety.exchange conserva nivel, posición y herramienta originales desde
antes del primer permiso. Revalida ambas posiciones antes de escribir, entre
los dos callbacks de colocación y al confirmar. Si un listener mueve al actor o
revoca construcción, no confirma; revierte sólo escrituras que todavía le
pertenecen, sin deshacer el movimiento externo. Cuatro GameTests cubren cambios
en permisos, rotura, primera y segunda colocación.

Los plazos de ocho segundos de los contadores Curios y de Heartwood/Null Veil
compartidos usan la política validada PersistedCooldown: un plazo imposible no
bloquea la pasiva indefinidamente. Dos GameTests nuevos comprueban recuperación
y bloqueo de repetición real. CI 43674513875 completed/success: 110 JUnit sin
fallos/errores/omisiones y 340 GameTests; servidor empaquetado correcto, logs
validados, cliente con 32 escenas y 64 tooltips. Sin build local. La CI 455 inicial falló por tres pruebas que publicaban login Forge
con una conexión simulada: se extrajo restoreCooldowns, usada tanto por login
real como por pruebas; no se omitieron pruebas ni se relajaron los logs.

# 5.10.455 — recargas y referencias secundarias, pendiente de CI

Al reconectar se sincroniza sólo el tiempo restante de plazos válidos, no un
Integer.MAX_VALUE derivado de NBT corrupto. Tres JUnit y tres GameTests cubren
plazos válidos, inválidos y el mayor intervalo legítimo de principal/secundaria.
Las descripciones de secundarias también usan keybinds, no letras R/X fijas;
el cliente reasigna principal a O y secundaria a P para validar Eventide, además
del test de instrucciones principal existente. Sintonía Curios reserva20partículas
antes de emitir; saltarla no impide pasivas. Palimpsest: séptima adaptación de
contraste reproducible, gamma.84, alpha/silueta/original preservados.
454/run43672786521 pasó CI completa.455 debe repetirla:110JUnit/334GameTests
esperados; local25recursos/63Python/parser145Java/diffcheck correctos.

# 5.10.454 — ascenso sin recaptura; CI correcta

Icarian Lift detecta que el minero salió de su eje o fue teletransportado fuera
del progreso esperado. Termina sin seguir cortando ni arrastrarlo de vuelta;
respeta saltos normales con tolerancia vertical. Salir no provoca carga de chunks
ni consultas de congestión antes de parar. Mensaje ES/EN explica la detención.
Tres GameTests y cinco JUnit nuevos: esperados330GameTests/107JUnit. Mantiene
ascenso normal, barreras y fluidos bajo sus regresiones existentes. Local25recursos,
63Python/parser145Java/diffcheck correctos. Sin build local. CI43672786521
completed/success:107JUnit sin fallos/errores/omisiones y330GameTests.
Estos cambios quedan incluidos en456, cuya CI completa también pasó.

# Resultado actual: 5.10.453 verificada y publicada como prueba

- **Fuente:** `25fd933b670bae285c37b90059971e38ef1946ea`.
- **CI:** [43671030909](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43671030909), completed/success.
- **Java:** 102 JUnit, cero fallos/errores/omisiones; 327 GameTests completos.
- **Recursos:** 25 pruebas en CI. Herramientas Python: 63 pasan localmente con
  Pillow; en CI sin Pillow pasan 62 y se omite sólo el renderer opcional del PDF.
- **Runtime:** servidor empaquetado y logs de servidor/GameTests/cliente limpios.
  Cliente con 32 escenas, 64 comprobaciones de tooltip final y altura, controles
  al servidor y WorldShatter de 9.341 bloques. Marcador nuevo
  `INSTRUCTION_BINDINGS_REBOUND_OK` observado una vez tras reasignar activación a O.
- **JAR:** `special-pickaxes-1.20.1-5.10.453.jar`, 551.671 bytes, SHA-256
  `8d9a95ad465fec905eb1724e6c592640d64362bdbec45fd9566f9b07183a7967`.
  Recuperado íntegro mediante Checks; tamaño/hash/CRC correctos. Los trece modelos
  y recursos coinciden con sus fuentes y procedencia. Sin recetas, worldgen ni fixtures.
- **Publicación:** prerelease `test-5.10.453-43671030909`, asset 749676275 uploaded;
  tamaño y digest de API coinciden con el JAR verificado.
- **Galería:** `artifacts/picos-5.10.453/los-13-picos.pdf`, 13 páginas, 26 imágenes
  exactas, HTML, PROVENANCE y SHA256SUMS. ZIP con CRC correcto. Se inspeccionaron
  el retrato Icarus y SHIFT Fault Choir de esta revisión; no se certifican todas
  las animaciones ni el pack Ghouls/shaders/TPS.

## Cambios comprobados en esta tanda

1. La colocación pagada conserva el contexto creativo inicial, revalida antes de
   escribir y después del evento, y revierte su propia escritura si el modo cambia.
   Cuatro regresiones cubren ambas direcciones en claims y eventos de colocación.
2. Seam Ripper no admite un bloque marcado por un callback como origen de
   descubrimiento de más terreno. Se revalidan contexto, estado y procedencia.
3. Preview de hasta 24 puntos uniformes, incluyendo ambos extremos. Cinco JUnit
   cubren límites, planes pequeños, unicidad, espaciado y aritmética con int máximo.
4. Instrucciones de manual/SHIFT con keybinds para acción, modo y secundaria.
   El regenerador conserva placeholders; regresión recorre modos de los 13 picos.
5. Sexta adaptación de legibilidad: Icarus, gamma .82, alpha/silueta/original intactos.

452/run43669594248 pasó 102 JUnit y 326 GameTests antes del cambio de instrucciones.
El verificador histórico debe usar 326 para ese log: compararlo con el catálogo
actual de 327 lo rechaza correctamente. 453 repitió toda la CI con 327 completos.

No hubo checkout, build local, instalación Windows ni automatización de interfaz
local. La publicación de prueba sigue separada del gate visual estable.

## Historial (las notas «pendiente» siguientes preceden al resultado actual)

# 5.10.453 — instrucciones reasignables y legibilidad: pendiente de CI

Las instrucciones largas ya no fijan las letras R/C/X: se traducen con componentes
keybind para acción, modo y secundaria, en SHIFT y manual. El regenerador de
catálogo conserva el contrato. Cliente CI comprueba instrucciones con activación
reasignada a O, además del tooltip compacto. Una regresión recorre los modos de
los13picos; dos Python y una prueba de recursos comprueban traducciones.
Icarus usa una sexta adaptación reproducible de contraste (.82), conservando
alpha/silueta y el original; no se declara redibujo ni aprobación visual completa.
Local25recursos/63Python/parser143Java/diffcheck; esperados102JUnit/327GameTests.
452/run43669594248 ya completó CI correctamente;453 debe repetirla con cambios.

# 5.10.452 — previsualización completa: pendiente de CI

El muestreo de previews ahora incluye el principio y el final del plan y reparte
hasta 24 puntos uniformes. El stride anterior sólo mostraba la primera mitad de
planes de 25–47 pasos y omitía finales de chimeneas/caras mayores. No aumenta
paquetes ni toca bloques para dibujar. Cinco JUnit puros prueban orden, unicidad,
intervalos, casos pequeños e índices de tamaño Integer.MAX_VALUE sin overflow.
Conserva las transacciones y descubrimiento natural de451. Esperados102JUnit,
326GameTests. Local24recursos/61Python/parser143Java/diffcheck correctos.
No verificada todavía; última validación completa:450.

# 5.10.451 — construcción y descubrimiento: pendiente de CI

Una transacción de colocación pagada conserva el estado creativo inicial y rechaza
cambios durante claims o eventos de colocación. Evita material gratuito al pasar
a creativo y consultar el slot -1 al pasar de creativo a supervivencia. Cuatro
regresiones cubren ambas direcciones y ambas fases sin perder material.
El descubrimiento de Seam Ripper revalida actor y procedencia después del claim:
un bloque recién marcado no sirve de puente para descubrir terreno detrás.
Una regresión adicional; 326 GameTests y 97 JUnit esperados, no confirmados aún.
Local: 24 recursos, 61 Python con Pillow, parser de 141 Java y diffcheck correctos.
Sin build local ni automatización de interfaz local; última verificada: 450.

# Resultado actual: 5.10.450 verificada y publicada como prueba

- **Fuente:** `b1f495880c1debcc029422e3841120b52992e9a9`.
- **CI:** [43667431107](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43667431107), completed/success.
- **Pruebas Java:** 97 JUnit, cero fallos, errores u omisiones; 321 GameTests completos.
- **Recursos/herramientas:** 24 pruebas de recursos en CI; 61 Python correctas en
  venv local con Pillow. En el unittest de CI sin Pillow se omite únicamente el
  render opcional del PDF: 60 pasan y 1 se omite. No se confunde con JUnit.
- **Servidor/cliente:** servidor empaquetado y logs limpios. Cliente completo:
  32 escenas, 64 tooltips, 64 comprobaciones de viewport y del evento final,
  controles al servidor y WorldShatter de 9.341 bloques.
- **JAR:** `special-pickaxes-1.20.1-5.10.450.jar`, 550.032 bytes, SHA-256
  `ac50c5e88fbec79089708136b36997bd2adc7feb3f1e0ea35c8d71ce866c0fb5`.
  Recuperado íntegro mediante Checks; tamaño, hash y CRC correctos. Trece iconos
  y modelos coinciden con la procedencia exacta; sin recetas, worldgen ni fixtures.
- **Publicación:** prerelease `test-5.10.450-43667431107`, asset 749577195 uploaded;
  digest y tamaño de la API coinciden con el archivo verificado.
- **Galería:** `artifacts/picos-5.10.450/los-13-picos.pdf` (13 páginas), ZIP con
  26 imágenes exactas, HTML, procedencia y SHA256SUMS; CRC del ZIP correcto.
  Revisada vista comparativa de los 13 retratos reales. Esto no aprueba toda la
  animación temporal ni todo el pack Ghouls.

## Cambios de esta tanda

1. Tickets de limpieza de procedencia: recolocar un bloque invalida observaciones
   antiguas sin borrar la marca nueva; sólo se mantienen tickets pendientes.
2. Forge EntityMultiPlaceEvent: cada snapshot válido del mismo mundo se registra,
   con exclusiones de fluidos y contenedores; no se fuerzan chunks.
3. Lode Sense: se revalidan permisos, actor y stack exacto después de callbacks.
4. Contornos de selección y trazas comparten presupuesto visual. Agotarlo no
   cancela la selección ni la minería autorizada.
5. Eventide: quinta adaptación de legibilidad reproducible, sin cambiar alpha,
   silueta ni el original preservado.
6. Controles: recuperación ante inputTick corrupto por overflow; una reanudación
   denegada ya no devuelve éxito ni emite su señal de confirmación.
7. Evidencia Checks: selección por intento/digest, rechazo de exportaciones
   incompletas nuevas sin recurrir a una antigua; compatible con historial.

449 falló por AuthenticationUnavailableException del servicio externo Minecraft,
aunque completó las escenas y las pruebas de servidor. No se ignoró el escáner:
450 repitió la validación completa y sus logs están limpios. Se conservan las
notas históricas siguientes para no reescribir ese fallo como éxito.

No hubo checkout, build local, instalación Windows ni automatización de interfaz
local. La publicación es de prueba; el gate visual de versión estable sigue separado.

## Historial (las notas «pendiente» siguientes son anteriores al resultado actual)

# 5.10.450 — validación repetida y evidencias por intento, pendiente de CI

449/run43666174413 pasó97JUnit(cero fallos/errores/skips),321GameTests y
servidor empaquetado. Cliente completó escenas/controles/WorldShatter9341pero
logs detectaron AuthenticationUnavailableException al contactar servicio externo
Minecraft. No se ignora el error ni se certifica449verde. Se repite CI íntegro.

Exportación Checks identifica intento; recuperación selecciona un conjunto completo
por intento/digest, nunca mezcla chunks ni cae a evidencia vieja si el intento más
reciente está incompleto. Compatible con exports históricos, siete regresiones
Python y límite de128chunks. Local24recursos/61Python pasan conPillow; sinPillow
60pasan/1skip(rendereropcional). Runtimegameplayidéntico449,versión450.

# 5.10.449 — colocación múltiple Forge, pendiente de CI

EntityMultiPlaceEvent hereda EntityPlaceEvent, pero getPos sólo cubre la primera
celda. El rastreador ahora recorre snapshots del mismo nivel, sin cargar chunks,
con las mismas exclusiones de fluidos/blockentities. Protege construcciones de
colocación múltiple frente a minería de terreno natural. Tres GameTests cubren
todas las celdas/cancelación/exclusiones.321GameTests y97JUnit esperados.
Conserva447/448. Local24recursos/54Python/parser141Java/diffcheck correctos.
Aún no verificada;446permanece la última confirmada.

# 5.10.448 — controles recuperables, pendiente de CI

El throttle de inputs rechaza diferencias negativas por overflow: inputTick
Long.MIN_VALUE no puede bloquear controles indefinidamente. Cinco JUnit puros
cubren límites/rollback/extremos. Pausa/reanudación ya propaga un rechazo real
por chunks/drops envezde informar éxito y emitir cue. Dos GameTests nuevos.
Conserva cambios447: procedencia con tickets,passivepull,Eventide y contornos.
Esperados97JUnit/318GameTests. Local24recursos/54Python/parser141Java correctos.
No buildlocal ni lanzamiento de interfaz local.446sigue última verificada.

# 5.10.447 — nueva tanda integral pendiente de CI

La limpieza diferida de procedencia usa tickets: una colocación/recolocación
invalida el break anterior, sin borrar la protección del bloque nuevo. El mapa
transitorio sólo conserva posiciones con limpieza pendiente; no se serializa.
Lode Sense revalida mayBuild/actor y stack exacto tras claims. Wireframes y trazas
comparten presupuesto cosmético sin impedir selección. Eventide obtiene adaptación
RGB reproducible 32px, conserva alpha/silueta/original. Siete regresiones nuevas,
316GameTests esperados. Local24recursos/54Python/parser139Java correctos.
Sin buildlocal; compilar/servidor/cliente/publicación pendientes de CI.

# Resultado actual — 5.10.446 verificada y publicada como prueba

Fuente `63057f66abb6acd765f2dc5172c3f6fdd02a7c92`.
CI [43663630681](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43663630681)
completed/success. Evidencia Checks recuperada con manifiesto verificado.

-92JUnit,0fallos,0errores,0skips;309GameTests completos.
-Servidor empaquetado y escaneo de logs de servidor/GameTests/cliente limpios.
-32escenas,64tooltips normales/SHIFT,64marcadores viewportfit/stackevent;
 controles de teclado al servidor yWorldShatter9341completados.
-24recursos enCI;54Python envenvlocal conPillow. El render PDF opcional se
 omite enel unittestCI sinPillow;53restantes pasan. No se confunde conJUnit.
-JAR548113bytes,SHA256`ebf010a1ca26379eaed0f4428323e73485a57bf5757bbd24661a7522ed3c0bb0`;
 JARrecuperado íntegro,CRC/hashOK,sinrecetas,worldgen,clases/tags de fixtures.
-Release`test-5.10.446-43663630681`,prerelease=true,asset749449808uploaded;
 tamaño/digestAPI coinciden. No se afirma descargaCDN desdeWindows.
-Galería`artifacts/picos-5.10.446/`:PDF13páginas,26imágenes originales,
 HTML,PROVENANCE,SHA256SUMS yZIPCRCcorrecto. Íconos ligados acommit exacto.
 Capturas reales, no equivalen a aprobación de animación completa.

Inspeccionadas capturasSHIFTWorldbreaker446 ySeamRipper446. Worldbreaker ya
muestra nombre/qué/cómo/alternativa/coste/tecla manual sinclipping visible enesa
captura. No se aprueba automáticamente todo el catálogo niGhouls/shaders/TPS.

Fallos441/443/444 por tagfixture requerido encliente no se reescriben como éxito;
445 corrige referencia opcional.446 añade referenciaSHIFT legible con gatealtura.
No hubo checkout,buildlocal,instalaciónWindows ni automatización de interfaz local.

## Historial de desarrollo (las notas «pendiente» siguientes son históricas)

# 5.10.446 — SHIFT legible, pendiente de CI

Inspección de la captura real444worldbreaker-carve: SHIFT recuperó detalles pero
la ficha completa se salía por arriba. Separa referencia rápida de12líneas lógicas
(qué/cómo/alternativa/coste/tecla de manual) y manual completo desplazable, que
conserva pasivas/perfil/modos. Cliente CI ahora calcula wrapping a320px y exige
que tooltip completo quepa enel viewport capturado. No seoculta clipping
suprimiendo la prueba. Una regresión recorre13picos.309GameTests esperados.
24recursos/54Python local, parser139Java; compilación/runtime pendientes.

# 5.10.445 — corrección de tag de fixture, pendiente de CI

444/run43662073543 falló al escanear logs del cliente: needs_higher_tool exigía
superior_ore aunque testOres no registra el bloque enrunClient. No se silencia el
escáner: referencia opcional como las demás fixtures; regresión recorre tags de
fixtures y exige optional enreferencias ajenas. Los GameTests conservan asserts
de membership/tier para que optional no oculte una fixture ausente enservidor.
444 sí pasó92JUnit(sinfallos/errores/skips),308GameTests,servidor empaquetado;
cliente llegó a32escenas/64tooltips/WorldShatter9341pero no se certifica verde.
445mantiene las mejoras runtime y debe repetir todaCI.

# 5.10.444 — pendiente de CI

Mantenimiento integral: el actualizador del catálogo ya no elimina iconos_v2,
fuentes preservadas ni metadatos de animación. Regresión con árbol desechable.
Guía de13picos actualizada: elimina secundarias obsoletas de combate y explica
controles, durabilidad, permisos y alcance real de las comprobaciones.
La prueba multivariante de revocación sólo declara éxito al terminar las4familias.
Exportador PDF/ZIP comprobado con fixtures temporales:13páginas,26imágenes,
bytes originales, hashes yCRC; no son fotos de juego ni se entregan como tales.
Local:23recursos y54Python pasan envenvconPillow (sinPillow:53pasan/1skip),
parser139Java/diffcheckOK.308GameTests/92JUnit esperados pendientes deCI.

# 5.10.443 — revisión integral pendiente de CI

Cierra la ventana entre WorkProgram.next y apply: no aplica pasos con actor
invalidado. Secundarias mineras rechazan permisos revocados en callbacks;
Starfall y Seam Ripper comparten la captura de contexto del resto de utilidades.
308GameTests esperados,92JUnit esperados (no confirmados en esta revisión).
Local:23recursos,52Python,parser139Java,diffcheck. Galería reproducible con
`tools/gallery_deliverable.py`, sin arrancar juego ni automatizar interfaz local.
No entregar443como verificada sinCI;439sigue siendo la última confirmada.

# 5.10.442 — pendiente de CI, no entregar como verificada

Mensajes ES/EN de secundaria sin objetivo incluyen una orientación específica
por pico; cooldown principal/secundario muestra segundos restantes y el rechazo
por durabilidad explica el mínimo necesario. Reanudación y ejecución de colas
revalidan actor, herramienta exacta y permiso de construcción también después
de callbacks. Tres regresiones adicionales:305GameTests esperados, no comprobados.
Local:22recursos,49Python y parser139Java pasan; no se ejecutó build local.

# Estado actual — 5.10.441: segunda fase pendiente de CI

441: tiers explícitos Forge respetados aunque la mena se reconozca por nombre;
regresiones mantienen tier5/velocidad64+ en bloques vanilla y menas extranjeras.
SeamRipper32px: adaptación de contraste reproducible, alpha/silueta/fuente intactos.
Bursts/previews y pulsos de trabajo de las13familias cubiertos por reservas para
más rutas mineras (no se afirma que todo feedback legado use el mismo presupuesto).
Paleta de bursts reutilizada; saturación visual nunca cancela minería.
Cinco GameTests adicionales,302esperados;92JUnit esperados. Local22recursos,
49Python, parser139Java ydiffcheck pasados. Java/cliente pendientes, sin buildlocal.

# Estado actual — 5.10.440: primera fase pendiente de CI

440: snapshot de actor/herramienta y posición/stack exactos de drops tras permisos
para Eventide/Iridium. Movimiento de drops finito y acotado, incluso con
velocidades inválidas/extremas de otros mods. Tooltip SHIFT reconstruido también
en ItemTooltipEvent; CI ahora valida getTooltipLines completo, no sólo el builder.
Diez GameTests nuevos (297 esperados), seis JUnit nuevos (92 esperados).
Local:22recursos/49Python/parser139Java/diffcheck. Sin build local.

# Estado actual — 5.10.439: CI completo y prerelease de prueba verificados

## Resultado verificado — 5.10.439

Fuente `f07795818b39ce3d7172d7c175cb06a8992bff10`;
[CI43562331609](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43562331609)
completed/success. 86JUnit, 0fallos/errores/omitidos; 287GameTests completos.
Servidor empaquetado y logs limpios; cliente32escenas/64tooltips, teclas reales
activar/cancelar y WorldShatter9341bloques verificados. 49Python y22recursos
pasados en el workflow. No build local ni instalación Windows.

[Prerelease de prueba](https://github.com/Santi-PdR/Special-Pickaxes/releases/tag/test-5.10.439-43562331609),
no latest estable ni aprobación visual completa. JAR `special-pickaxes-1.20.1-5.10.439.jar`:
541982bytes; SHA256 `37069f2693c3cbe3eb2cd7c9b65ff17dd4e266fdc9fae6d43416d5ea3b1e5c44`.
Asset746466840 uploaded y digest API coincidente. Bytes recuperados por Checks,
CRC/commit/hash y13modelos/texturas runtime verificados; no afirmar descarga CDN.

Cambios de esta tanda: pasarela sin raycast y pago sólo offhand, detención ante
obstáculo/claim/material agotado; sondeo nearest32natural con coordenadas;
revalidación de actor/procedencia/permiso en minería nativa, radiales, IcarianLift,
SeamRipper y rutas naturales; transmutación/pago con rollback tras callbacks;
firmas orientadas; tres adaptaciones de legibilidad sin cambiar alpha/silueta;
manual/SHIFT coherentes con copia, teclas reasignadas, costes y scroll/nombres.
Conserva13picos, daño base4, tier5, velocidad de tier64 y32768usos; cero recetas.

Fotos439: `artifacts/picos-5.10.439/` (ignorado por Git): PDF13páginas,
ZIP26fotos+HTML+PDF+vista general+PROVENANCE.json. Capturas genuine del cliente
439, hashes/commit/run verificados. No son imágenes generadas ni prueba de todas
las fases de animación. Los registros «pendiente» que siguen son históricos.


433 (pendiente CI): tres adaptaciones reproducibles de legibilidad, sin cambiar
silueta/alpha ni archivos originales. Manual respeta teclas reasignadas, invalida
caché de idioma/controles y evita desbordar nombres largos. Pasarela/transmutación
revalidan actor, permisos y procedencia tras eventos externos; rollback y pago
protegidos. Cuatro GameTests nuevos (277 esperados), cinco Python nuevos (33
pasados localmente); 22 validaciones de recursos y parser de 136 Java pasados.
No build local. Resultados Java/cliente todavía pendientes; no aprobación visual.

429: nuevas secundarias mineras para siete familias, sin interacciones de combate
en X; conserva utilidades de las restantes y copia Worldbreaker. Daño melee base
25→4; mineríaOP conservada. Trece firmas visuales propias, traducciones ES/EN y
galería genuine icono+mano en preparación. 263 GameTests/83JUnit esperados, pendientes.

431 fuente `47e535100fbb348e809e7a68927819f3f83700b2`,
[run43557399012](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43557399012)
completed/success. 83JUnit/263GameTests pasados, cliente32escenas/64tooltips,
teclado-servidor yWorldShatter9341. Prerelease público
[test-5.10.431-43557399012](https://github.com/Santi-PdR/Special-Pickaxes/releases/tag/test-5.10.431-43557399012)
con JAR/RELEASE.json/SHA256SUMS, no marcado latest estable. Sin aprobaciónvisual
completa. JAR536128bytes,SHA256
`6b388089413289bc53253529a31d2d6e2d8f5f1ea070584bcd20835cfa32ae46`.
Bytes recuperados por Checks y estructura/hash verificados; digest público del
asset746333222 coincide. CDN de release bloqueado en este sandbox; no afirmar
una descarga directa CDN completada ni instalación en Windows.

**430 fuente `5f7f8443d1b6a16a80e8859d156f0d47399e9f49`,
[run43551696313](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43551696313): completed/success.**
83 JUnit cero fallos/errores/skips;263GameTests pasados. JAR/servidor/logs y
cliente32escenas/64tooltips, teclado y WorldShatter9341. Bundle54fragmentos
recuperado/verificado con13capturas de mano. GaleríaPDF/HTML/ZIP en
`/home/user/entrega-picos-5.10.430`; trecepares revisados en vista general, no
aprobación temporal completa. Publishskipped, no instalación Windows.
Detalle: [MINING-ALTERNATES-430.md](MINING-ALTERNATES-430.md).

**Fuente `7904bf8a6be920e4b6227620cb3addd5a4a10e20`,
[run 43548490641](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43548490641): completed/success.**
81 JUnit sin fallos/errores/skips y All 261 required tests passed. JAR/servidor/logs
correctos; cliente real 32 escenas/64 tooltips, teclado-servidor y World Shatter
9341. Bundle Checks54 recuperado/verificado `/tmp/sp-ci428`; logs GameTest y cliente
reescaneados localmente, limpios. Sin inspección visual de esta galería, no aprobación
visual completa/temporal. Publicación binaria skipped; no instalación Windows.
Artifact forge-validation 14095304337 (40237972 bytes). RELEASE.json verificado:
JAR533981 bytes, SHA256 `32fc53ed93f7a6003554d276faa94d63bfe9c6f5cb09704d35fe49c64046de03`.
Se verificó el manifiesto del bundle, no una descarga/instalación del JAR.

427: aterrizajes Eventide protegidos frente a reentrada/cambios durante permisos;
Icarus valida caídas finitas; Starfall/Lode Sense/escaneos aliados recuperan plazos
imposibles. Flashes Starfall y ripple Eventide tienen presupuesto global. Once
GameTests (261 totales) y tres JUnit nuevos, ejecutados y pasados en 428.

427 `aa73158` / run43547927879 completed/failure: 81 JUnit pasados,
260/261 GameTests. Falló únicamente exodiumStarfallCatchRechargesAfterThirtyTicks,
que llamaba a tryCatchIncoming sin aplicar STARFALL_WARD. 428 añade la protección
al fixture y conserva la comprobación en producción; CI propio exitoso indicado arriba.

426: Estasis compartida protegida frente a reentrada, eventos inválidos y cambios
en callbacks; recuperación de cooldown y arrastre Gravitic acotado. Tres auras
beneficiosas sobre mobs ahora respetan audiencia/coste global. Diez GameTests
(250 totales) y tres JUnit añadidos: ejecutados y pasados.

**Fuente `4262a10c219873d49abba6a53509ed352b5a3c45`,
[run 43546125974](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43546125974): completed/success.**
78 JUnit, cero fallos/errores/skips; All 250 required tests passed. JAR/servidor/logs
success; cliente real 32 escenas/64 tooltips, teclado-servidor activate/cancel y
World Shatter 9341. Bundle 56 fragmentos recuperado/verificado `/tmp/sp-ci426`.
Sólo una captura 426 inspeccionada, no aprobación visual completa/temporal.
Publicación binaria skipped; no instalación Windows. Artefacto forge-validation
14094209314 (43789979 bytes). Manifiesto de JAR 532425 bytes, SHA256
`18f357ac5b551b744c626461bfaed64f3647f3fb04ba7f5843c8abfd8ddc32f0`.
Se verificó el manifiesto del bundle, no una descarga/instalación del JAR.

425 / `a9016dd` / run 43545570252: failure global. Build y 78 JUnit OK;
250 GameTests pasados. Escaneo de logs rechazó el error deliberado emitido por
Forge al lanzar la excepción del fixture179. Servidor empaquetado y cliente
omitidos. En 426 se conserva el escaneo sin excepciones/allowlists y se sustituye
el fixture por denegación/reintento; no cambia el código de gameplay de 425.

## Evidencia verificada el 2026-11-13

Rama de sesión: `arena/cec54523-special-pickaxes`. No instalación Windows ni
control de la PC. Las validaciones de una fuente no certifican cambios posteriores.

| Versión | Fuente / run | Resultado comprobado |
|---|---|---|
| 5.10.411 | `e2c3699` / [43443796300](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43443796300) | Build/JUnit, 182 GameTests, servidor y cliente completos. Falló después al exportar evidencia. Sin aprobación visual/global. |
| 5.10.412 | `3cd8c71` / [43447050583](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43447050583) | Build y 60 JUnit OK; 187 GameTests, uno fallido en fixture de propiedad Iridium. Bundle Checks recuperado y verificado. Cliente omitido. |
| 5.10.413 | `460a5af` / [43447481028](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43447481028) | Build y 60 JUnit OK; 190 GameTests, mismo único fallo. Bundle recuperado y verificado. Cliente omitido. |
| 5.10.414 | `1bbd645` / [43448248860](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43448248860) | CI global success: build/JUnit, 197 GameTests, servidor, logs, cliente y exportación de evidencia. 32 escenas/64 tooltips, 9341 bloques. Publicación binaria omitida; sin revisión visual completa. |
| 5.10.415 | `74c4481` / [43449061170](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43449061170) | CI global success confirmado. Sin inferir aprobación visual ni instalación. |
| 5.10.416 | `3e4eecb` / [43450387194](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43450387194) | CI global success; evidencia cliente recuperada/verificada (32 escenas, 64 tooltips y World Shatter). Sin aprobación visual completa ni instalación. |
| 5.10.417 | `5ec7288` / [43452383160](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43452383160) | Failure cliente por autenticación devolviendo HTML; bundle recuperado. Build/JUnit, 207 GameTests, servidor y logs pasaron. |
| 5.10.418 | `cb2c5be` / [43452644898](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43452644898) | CI global success, evidencia cliente recuperada/verificada. Sin aprobación visual completa ni instalación. |
| 5.10.419 | `4e6e60b` / [43537824437](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43537824437) | Build/JUnit, 215 GameTests, JAR, servidor y logs success; cliente en curso. |
| 5.10.420 | `0bade7a` / [43537968640](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43537968640) | Build/JUnit, 218 GameTests, JAR, servidor y logs success; cliente en curso. |

5.10.424 mejora caché térmica sin cargar chunks, deduplicación/clock de roturas,
recuperación y overflow de rachas, y presupuesto cosmético de Iridium. Ocho
GameTests y tres JUnit añadidos. Fuente `328077af660e9873578d100d5417924af0314cb8`,
[run 43543547256](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43543547256)
completed/success: 75 JUnit sin fallos/errores/skips y 240 GameTests pasados.
JAR/servidor/logs y cliente 32 escenas/64 tooltips, teclado-servidor y World Shatter
9341 correctos. Bundle de 55 fragmentos recuperado/verificado en `/tmp/sp-ci424`.
No revisión visual completa de esta galería; publicación binaria skipped, no instalación Windows.
Artefacto `forge-validation` 14092744566. Manifiesto: JAR 532550 bytes, SHA256
`1c32c52fa672b9e3ef72c1d8f70669f43afefe64e7357c79ed5a22f5bcb8615c`.
El manifiesto se verificó dentro del bundle; no se descargó/instaló el JAR aquí.

**Fuente `72b7b8b432913b3d78ba906920b5c7e88edce2ae`: [run 43540141390](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/43540141390) completed/success.**
72 JUnit sin fallos/errores/skips, 232 GameTests completos, JAR/servidor/logs y
cliente real (32 escenas, 64 tooltips, controles y 9341 bloques World Shatter).
Bundle Checks recuperado/verificado en `/tmp/sp-ci423`; tres capturas revisadas,
no galería completa. Publicación binaria skipped; no instalación Windows.

421/422: build y 72 JUnit correctos, runs globales fallidos en un GameTest espacial
distinto cada uno. Bundles recuperados. 423 aísla los fixtures sin borrar sus
aserciones de gameplay; 232 GameTests ya pasados por el CI de esta nueva fuente.

5.10.422 extiende guardas/revalidación a la ruta real de controles, recupera sus
cooldowns y prueba Worldbreaker copiado. Cinco GameTests adicionales; total 232
en fuente, ya pasados por el CI de 423, que conserva estos cambios.

5.10.421 reúne cambios de combate, reentrada de alternativos, memorias tipadas y
caducidad, presupuestos cosméticos y fundido de siete partículas. Añade nueve
GameTests y ocho JUnit; 227 GameTests al añadirse; los cambios se conservan en 423, cuyo CI pasó 232.

5.10.420 añade cuatro JUnit y tres GameTests de recuperación de cooldowns
persistentes sin cambiar cadencia normal. 218 GameTests pasados
en su propio CI; cliente y resultado global aún pendientes.

5.10.419 añade cuatro regresiones de movimiento/recolocación; 215 GameTests
pasados en su propio CI; cliente y resultado global aún pendientes.

5.10.418 añade cuatro regresiones de Hellspec: atribución, reemplazos externos y
objetivos movidos en callbacks; total 211 GameTests ya pasados por el CI de esa fuente.

5.10.417 añade cinco regresiones de cancelación/sustitución/pausa y reentrada del
scheduler; 207 GameTests pasados en su propio CI.

5.10.414 corrige la confusión entre lanzador de `ItemEntity` y reserva vanilla de
recogida, refuerza permisos tras callbacks y tolera cancelación reentrante de
raíces/campos/selecciones. 5.10.415 extiende la corrección al alternativo Eventide.
Tier OP, herramienta correcta al minar y cero recetas conservados. Validación
local: 22 pruebas de recursos, 28 Python y parser de 124 archivos Java; no build local.

## Registro histórico: 5.0.0

# Rework minero — 5.0.0 validado y publicado

Se mantiene el diseño de nueve artefactos de 5.0.0. La fuente, revisión visual y reproducción binaria están aprobadas. El JAR final está publicado.
Los resultados de un commit anterior no certifican sus correcciones posteriores.

## Correcciones verificables

- Nueve herramientas combinadas; 23 modos; retiradas las expectativas de los once
  artefactos eliminados. Referencias y ocho texturas archivadas conservadas.
- Modos y manuales específicos, etiquetas españolas de Worldloom, README actual,
  migración `miningSchema=5` que no convierte modos antiguos de Worldbreaker/Crisol
  en operaciones nuevas. Eliminado el texto de construcción de costes genéricos.
- Selección con esquinas distintas, propiedad de herramienta y modo; paquetes con
  UUID y secuencia; latch físico y guardas contra reentrada de activación/scheduler.
- Bedrock, fluidos source/flowing y fluido Forge externo, claims, bloques con
  entidad, fronteras, chunks y barreras de rutas cubiertos por pruebas nativas.
- Rotura nativa revalida el objetivo tras callbacks Forge. Las reversiones de
  colocación, transmutación e intercambio no sobrescriben barreras o máquinas
  introducidas por otro listener. Dos regresiones nuevas cubren estos casos.
- Worldloom: tres estructuras pagadas y orientadas. Crisol: regional y radial.
  Axiom no muestra candidatos ocultos antes de excavar. Estasis libera velocidad
  acotada, sin aumentarla. Niveles altos de encantamiento conservados y probados.

## Evidencia reciente — no mezclar identidades de build

| Fuente | Run de Actions | Resultado observado |
|---|---|---|
| `9fc9542` | `37681746690` | Éxito completo. 55 GameTests; cliente con 23 activaciones y 46 tooltips. WORLD SHATTER retiró 9341 bloques reales y conservó la barrera. Se inspeccionaron sus dos capturas supremas, no toda su galería. No aprobado para publicación. |
| `44577ce` | `37682889162` | Run completo exitoso; anterior al endurecimiento de rollback. No certifica el candidato actual. |
| `a5c2554` | `37683328797` | Build Java 17 y los 57 GameTests aprobados; servidor empaquetado superó su etapa. Cliente falló antes de producir capturas: timeout de la ventana temprana de Forge. Run fallido, no publicable. |
| `0c7233659d3b695da9211575f3356d81a1aeb1a8` | `37685753507` | Éxito completo: 20 JUnit, 57 GameTests, 8 pruebas de recursos, servidor empaquetado, 23 modos y 46 tooltips; 9341 bloques en la escena suprema. Deshabilita únicamente el splash temprano de Forge en la configuración desechable de CI para evitar el fallo anterior. Conserva la ventana real, capturas y todas las aserciones del cliente. |

El conjunto actual contiene 20 JUnit, 57 GameTests y 8 pruebas Python de recursos.
Las ocho pruebas Python y el chequeo de diff pasaron localmente; Java se ejecuta
con Java 17 en Actions, no se afirma una ejecución Java local.

## Galería y publicación

La galería exige inventario, vista de los nueve items, 23 normales, 23 SHIFT,
cambios de modo, ejecuciones, controles físicos y escena suprema. El cliente usa
Xvfb/renderizado por software. La escena suprema tiene visión nocturna VANILLA
concedida exclusivamente por el fixture de prueba y cámara en primera persona;
no es una habilidad del artefacto ni se incluye el fixture en el JAR distribuible.
Los JPG de revisión proceden del mismo frame Robot que los PNG, vinculados por
`image-manifest.json` y hashes; no son imágenes generadas ni recreaciones.

Se revisaron las 95 copias JPG, con hashes contrastados: 23 normales, 23 SHIFT,
23 ejecuciones, 14 cambios de modo y 12 vistas adicionales. Los tooltips se
inspeccionaron en planchas de sus regiones completas; las escenas, en planchas
y vistas completas de inventario, galería y suprema. `VISUAL-REVIEW.json` registra
la procedencia y las limitaciones visuales: túneles oscuros de Ícaro/CORE DRILL,
ancla elevada de Worldloom y cancelación de seguridad ante la barrera suprema.
La publicación reconstruyó el commit exacto y comprobó SHA-256 idéntico al JAR
ya sometido a la suite completa. El workflow `37687885085` terminó exitosamente;
la descarga recuperada también pasó comparación binaria, ZIP/Java 17, catálogo
y escáner de secretos. No se publica un JAR provisional.

## Limitaciones pendientes de pruebas reales

No se usó ni modificó el repositorio siege, ni se accedió a test-1. No se probó el
modpack completo, shaders, LOD, configuraciones reales de claims ni TPS
multijugador. Las pruebas de Forge/claims no equivalen a certificar SecurityCraft,
Create, ToolLeveling, Better Combat, Relics o las configuraciones del servidor real.
La protección frente a callbacks cubre los casos descritos, no una garantía ante
modificaciones arbitrarias del mundo por cualquier otro mod.

## Identidad de la entrega final

- Fuente: `0c7233659d3b695da9211575f3356d81a1aeb1a8`. Run de suite: `37685753507`.
- JAR: `special-pickaxes-1.20.1-5.0.0.jar`, 186554 bytes.
- SHA-256 esperado: `c4b7a6f2b3041532cd4dff9823b5e8adbfc317b169153491f69f916fb0635857`.
- Publicación: run `37687885085`, aprobado. Commit de aprobación: `fb6dd2d064a9a986dd0f8259438922e5bce660f0`.
- Artefacto: [special-pickaxes-5.0.0-verified](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/37687885085/artifacts/11512342063).
- Copia local: `artifacts/5.0.0/special-pickaxes-1.20.1-5.0.0.jar`.
- Galería autocontenida: `artifacts/5.0.0/GALERIA.html` (95 capturas y hashes).
- Los commits posteriores de documentación no cambian la identidad de la fuente compilada.

429 run43551389102: failure JUnit por bootstrap de ArtifactKind en los dos nuevos tests de geometría; 81/83 pasados. 430 separa geometría pura y añade verificación de trabajo completado. CI propio pendiente.

434 pendiente CI: contexto de rotura nativa captura nivel/posición/permisos;
propaga naturalOnly a Seam Ripper, radiales, Icarian Lift y rutas naturales
Worldloom/Exodium. Tres regresiones adicionales (280 GameTests esperados).
432 terminó con 86 JUnit pasados y 272/273 GameTests: falló la comprobación
combinada de la pasarela sin apuntar. Fixture ahora despeja columna vertical y
separa las aserciones de raycast/activación. No se publicó432. 433 sigue en CI.

435 pendiente CI: SHIFT y manual comparten identidad/modo copiado; mantienen
pasivas propias. Tooltips no anuncian cambio de modo inexistente en picos de un
solo modo o copias. Costes usan teclas reasignadas y aritmética long; caché y
manual consumen la misma tarjeta de coste. Cinco regresiones nuevas (285
GameTests esperados). La rotura captura actor antes, no después, del callback
de permisos. Validadores estáticos pasados, Java/cliente aún pendientes.

436 pendiente CI: galería atada a commit/run/manifest y hashes de retratos;
verificación de bytes exactos y procedencia de modelos/texturas/animaciones del
JAR. Dieciséis pruebas Python nuevas (49 pasadas localmente), sin build local.
433 completó86JUnit y276/277GameTests: sólo falló el test combinado de pasarela
anterior a separar/despejarfixture; sus cuatro nuevas regresiones de pago/Crisol
pasaron. Ningún JAR432/433 publicado. 434/435 todavía en CI.

437 pendiente CI: Barrido de Falla reutiliza la cara del único raycast que evita
chunks descargados, sin segundo clip de24bloques; conserva procedencia natural
también tras preview y valida actor tras callbacks. Dos regresiones nuevas:
287GameTests esperados. 49Python/22recursos/parser136Java/diffcheck locales OK.

438 pendiente CI: estabiliza la regresión histórica de cancelación reentrante de
Worldloom. En435 falló sólo ese test (284/285GameTests), no los nuevos tests de
guía/contexto. El fixture ahora espera la cadencia real del mundo en lugar de
suponer un offset entre GameTest y ticks; slimes suspendidos fuera de paredes.
Sin cambiar la habilidad ni relajar sus aserciones. 287GameTests esperados.

439 pendiente CI: la espera en438 no estabilizó el fixture histórico (286/287
GameTests; sólo falló126). Regresión reentrante ahora síncrona: presta un instante
del reloj alineado, ejecuta tick/restablece reloj/listener/bindings en finally.
Evita ticks de entidades entre setup y aserción, sin cambiar la habilidad ni
reducir las dos vinculaciones/assertcalls==1. 86JUnit observados pasados en437.

### Actualización visible con bolsa abierta (577582c)

Cliente real aprobado: captura inicial con 17 diamantes, inserción servidor mediante API de 3 diamantes/5 lingotes, observación de slots tras render durante 10 frames estables y captura final revisada con 20 diamantes/5 lingotes. Sin pulsar slots ni cerrar la GUI entre capturas; sólo después se pulsa Escape y se comprueba conservación/cursor en servidor. Marcadores POUCH_LIVE_RENDER_OK, POUCH_MENU_UPDATED y POUCH_MENU_OK obligatorios. Conexión integrada/interna: no acredita TCP, latencia, bytes de red ni FPS/TPS. El ensayo adicional de codec aa825b5 está aprobado en b3737d8 y no sustituye este cliente.

### Codec nativo de inventario aprobado

CI 45420018800 SUCCESS: 216 JUnit, 615 GameTests requeridos y cliente real 32 escenas/64 tooltips; render vivo de bolsa repetido. ClientboundContainerSetSlotPacket.write/read conserva framing/NBT, 64 tipos y 262144 unidades, snapshot previo tras mutar la bolsa e independencia de copia decodificada. Registro POUCH_SLOT_CODEC: vacío 25 bytes, lleno 3912 bytes, cambio de una cantidad 3912 bytes (262143 unidades). Son bytes del payload de ese paquete, no tráfico TCP/comprimido ni latencia. La tabla completa sigue enviándose en cada actualización del stack; no es sincronización delta. Primera ejecución 45419913390 bloqueada por Maven HTTP429, sin atribuirlo al mod.

### Lectura única por slot aprobada

Fuente 3ba3f77 / CI45438613414 SUCCESS: 216JUnit sin fallos/errores/omisiones, 616GameTests requeridos, cliente32escenas/64tooltips y POUCH_LIVE_RENDER_OK10frames20/5, cierrePOUCH_MENU_OK. SlotView entrega stack separado y cantidad tras una única validación/deserialización; el menú deja de llamar preview+amount para el mismo slot. Lecturas públicas conservan validación; cantidades inválidas se descartan antes de construir el prototipo. Regresión aprobada de4096unidades/icono64/nombre4096, cero/sobrecapacidad/aire/noapilable/tagajeno/lista65 rechazados sin retirada ni reescritura, y restauración válida. No son deltas de red ni una mejora FPS/TPS medida.

### Refresco incremental aprobado

Fuente c0bf7e5 / CI45444309796 SUCCESS: 216JUnit sin fallos/errores/omisiones, 617GameTests requeridos, cliente32escenas/64tooltips y bolsa viva20/5 durante10renders estables, cierre físicoPOUCH_MENU_OK. Tokens de entrada copy-on-write permiten conservar displays detached de materiales no modificados en su slot. Aprobados cambio de una cantidad sin reconstruir el oro, toggle sin reconstruir materiales, append y compactación con limpieza del tail, paginación3→2 y clic obsoleto. El token global se sigue renovando para protección de clics. No se promete protección de mutaciones NBT crudas in-place ni reducción de paquetes/FPS/TPS; sincronización vanilla del stack aún envía tabla completa.

### Base yaw reutilizada en VFX, coordenadas preservadas

488215b / CI45453539106 SUCCESS:217JUnit sin fallos/errores/omisiones,617GameTests y cliente32escenas/64tooltips,bolsa viva10renders20/5. Cast y feedback de excavación calculan forward/right una vez por ráfaga, en lugar de por partícula. Prueba aprobada compara bits de las coordenadas con la fórmula anterior:13formas×2variantes×16puntos×107direcciones. Conserva orden de operaciones, fallback vertical/cero, formas, cantidades, presupuestos y destinatarios; no cambia habilidades/modelos/texturas. No se afirma ahorro de paquetes ni una mejora FPS/TPS medida.

### Puntos locales de impacto/final precalculados

Fuente5e7a45f/CI45471762752 SUCCESS:218JUnit sin fallos/errores/omisiones,617GameTests requeridos y cliente32escenas/64tooltips,bolsa viva20/5 durante10renders y cierrePOUCH_MENU_OK. RelicWorkShape conserva312Vec3 inmutables en tablas privadas; no retiene mundos/jugadores/posiciones. Coordenadas comparadas bit a bit con implementación previa, identidad reutilizada y transformaciones consumidoras sin mutación del punto. Cantidades, límites, destinatarios, presupuesto y dibujos no cambian; originales/modelos/texturas intactos. No acredita FPS/TPS ni reduce paquetes.

El primer run45469198953 falló en logs del servidor empaquetado por MonsterRoomFeature vanilla: faltó entidad spawner durante generación aleatoria, pese a JUnit/GameTests aprobados. No se filtra ese error: regresión exige que siga rechazándose. Fixture de arranque usa ahora mundo plano/semilla749123 sin estructuras/features/lakes; el run completo pasó con detector estricto intacto. Ese smoke acredita arranque/IDs/guardado/cierre, no generación survival/modpacks.

### Transición a seguimiento de caídas sin intentos sobrantes

Fuente3ad309c/CI45476450660 SUCCESS:218JUnit sin fallos/errores/omisiones,618GameTests requeridos y cliente32escenas/64tooltips con bolsa viva10renders20/5. El último turno inicial de SignatureExcavation recibe min(16,celdas pendientes), no16incondicionales: evita revisar de inmediato celdas recién abiertas usando el sobrante. Siguiente turno conserva seguimiento y límites64roturas/40ticks/deadline160. Fixture22variantes registra144intentos redundantes de transición evitados en total; no es porcentaje deCPU ni benchmarkFPS/TPS. Seguimiento real de grava que cae y material tardío siguen aprobados, al igual que conservación/budgets globales. Iridium/Strata y perfilesCurios no cambian.

### Cola mixta realmente saturada: conservación y rotación

Fuente f14d6fd / CI45486767302 SUCCESS:218JUnit sin fallos/errores/omisiones,619GameTests requeridos,cliente32escenas/64tooltips y bolsa viva10renders20/5. Fixture aislada:16trabajos,oncefirmas/primarias-secundarias,1037bloques→1037guardados,conservación por jugador y agregado,baseline/final ceroentidades en cadaAABB. Finaliza en52turnos,43alcanzan192intentos (máximo192), intervalo máximo de servicio2turnos frente al límite3, sin pausas por botín. Los intentos incluyen seguimiento/celdas vacías; NO192roturas/tick ni16clientes/TCP ni tiempo de tick completo. Sólo nueva evidencia de planificación; no cambia habilidades ni acredita rendimientoFPS/TPS o balance.

Primer run45484474986/bfdd413 falló por entidades próximas al jugador0 con su bolsa ya exacta; origen de esos ítems no identificado. Segundo escenario se separa4096Z y en altura, establece baselines antes de arrancar ningún trabajo y mantiene comprobaciones estrictas de todas las entidades, sin filtrar IDs/UUIDs. Aprobación aislada no identifica retrospectivamente el origen del fallo ni prueba compatibilidad universal.

### Botín con significado a nivel entidad permanece nativo

Fuente7ac57b8/CI45493428135 SUCCESS:218JUnit sin fallos/errores/omisiones,620GameTests requeridos y cliente32escenas/64tooltips con bolsa viva10renders20/5. Captura excluye ItemEntity con nombre custom, persistent data Forge no vacía o subclase custom aunque ItemStack sea ordinario. ListenersForgeNORMAL reales decoran/reemplazan botín antes del capturadorLOWEST: misma instancia/reemplazo, nombre/datos/tipo y unaunidad en mundo intactos, bolsa vacía. Tras retirar listener, control ordinario vuelve a guardarse una vez y sin entidad duplicada. No se serializa entidad en ruta caliente; Iridium/Strata conservan exclusión previa.

Alcance conservador, no universal: no detecta toda metadata/capability arbitraria de entidad, ni garantiza control sobre listeners posterioresLOWEST. Pueden quedar más entidades nativas cuando un mod aporta estos datos; preservar su significado prima sobre capturarlas. No se atribuye mejoraFPS/TPS. Carga mixta16trabajos/1037materiales/max192/intervalo2 sigue aprobada.

### Publicación experimental solicitada y PowerShell

Usuario pidió «Sigue y pasa shell». Publicación45501071537 SUCCESS desde fuente probada7ac57b8/CI45493428135, sin recompilar; descarga/manifest/tamaño/hash/ZIP/JARsinfixtures verificados por workflow. Release test-7.0.0-dev.1-45493428135 confirmada como prerelease,asset1010605bytes. URL: https://github.com/Santi-PdR/Special-Pickaxes/releases/download/test-7.0.0-dev.1-45493428135/special-pickaxes-1.20.1-7.0.0-dev.1.jar . SHA2566f64e4bb2edd22be02aa96de1da1e6971f75cdac4f5c5c018a706293b42f1237. No alpha.60, no estable, no balance/rendimiento global resueltos. PowerShell descarga temporal, valida bytes/hash antes de instalar y elimina sólo otros special-pickaxes-*.jar tras comprobar copia instalada; destinoD:\Minecraft\SKLauncher\sklauncher-data-v4\instances\test-1\mods. Usuario debe cerrarMinecraft y respaldar mundo.


### Corrección de fixture Curios tras CI47004286999
Fuente b2052f62ba9d46ccfe45fd1c78499f2552cf9c35 / CI47004286999 FAIL: una regresión nueva falla en WORLDBREAKER copy=true porque sourceKind rechaza explícitamente autocopia. No acredita integración708 ni cliente. Evidencia descargada `/tmp/curio-failed`, logverification-gametest conserva fallo. Corregida fixture para11perfilesnativos+10copiasválidas,21casos; las anotaciones previas de22casos eran incorrectas. No se cambia producción ni se relajan aserciones de perfilesválidos. NuevoGT separado exige autocopiainválida rechazada sincallback/efecto/cooldown y activaciónnativa inmediata al retirar etiqueta. Esperado709GT=309actuales+400históricos/220JUnit, pendienteCI exacta. Base e5d91cc/CI46811238753 SUCCESS707GT sigue última aprobación completa.


### Revalidación Curios709 y frontera de materiales de todo el repertorio
Fuente `c0b0e215eb52a0a41a06341b9b9721ce70cf8237` / CI [47009674068](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/47009674068) **SUCCESS709GT=309actuales+400históricos/220JUnit**, sin fallos/errores/omisiones; cuatro logs estrictos limpios, servidor empaquetado y cliente real completos. Evidencia descargada `/tmp/curios-approved`. Marcador CURIO_MOVED_CALLBACK sources=11 native=11 valid_copies=10 cases=21 added_per_case=1 world_work=0. Sustituye anotaciones pendientes anteriores del contextoCurios; fallo47004286999/autocopia sigue histórico, no se oculta ni se atribuye su fallo a producción.

Nueva regresión transversal pendienteForge: once fuentes nativas y diez copiasválidas, cada una con arenisca/areniscaroja/terracota/terracotaroja bajoSeda y bolsaactiva. Exige84roturas conlootnativoexacto retirado una vez y84rechazos deagua/lava/bedrock/cofre sinmutar estado delbloque ni NBT/desgaste completo deltool. Sinentidadesduplicadas. Se invoca WorldSafety.mine: acredita frontera transaccional compartida, no reemplaza pruebas decontroles/huellas/claims ni convierte barreraStasis enprimariaminera. OriginalesIridium/Strata sin cambios, autocopiaWorldbreaker inválida no cuenta como perfilválido. UnGTnuevo esperado710GT=310actuales+400históricos/220JUnit, pendienteCI exacta;203Python(1skip)/25recursos locales. Ningúncambio depoder/arte/loot tables ni publicación; no benchmark causalFPS/TPS ni compatibilidaduniversal.


### Integración conjunta posterior: menú de todos los dueños y formas autoradas
Trabajo posterior a basec0b0e21/709GT aprobada, aún pendiente deCIexacta. UnGTmenú recorre21dueñosválidos (11nativos+10copias): clics prohibidos/slots-botonesinválidos inertes, derecha1, retiradaparcial1+retorno63, inventariolleno sinpérdida, stackigualreemplazado revoca menú, preferencia y126unidades trasreabrir. No cambia código deproducción delmenú por no encontrar defecto en esas rutas; no cuenta casos como habilidades. Se suma alGTmateriales previo(84aceptaciones+84rechazos), no se atribuye aCI709 anterior.

Optimización deproducción: IcarianWingcut conserva8plantillasrelativas (4orientaciones×2variantes), ResonantFault conserva4frentesFAN. El generador previo construía todas las posiciones intermedias y, enFaultsong, ordenaba de nuevo en cadaactivación. Ahora sólo traslada celdasfinales a nuevalista inmutable; sin mundo/jugador/posiciónabsoluta ni crecimiento porusuarios. CASCADE/REPLICAlegacy mantienen generador anterior. No cambia celdas/orden/geometrías/caps/config/cola/ritmos/claims ni convierteÍcaro enTP. Memoriafija adicional, no ceroasignaciones ni benchmarkFPS/TPS. OriginalesIridium/Strata sin cambios.

UnGTdeequivalencia usa algoritmosanteriores independientes:60listasordenadas (3semillas×4orientaciones×5formas), origennegativo/cercaborde, seedmutable sin alias y listasinmutables. GatePython protege tablasacotadasZERO/excepciónlegacy/noestadomundo. Esperado712GT=312actuales+400históricos/220JUnit para conjuntoexacto(materiales+menú+formas), pendienteForge. Local204Python(1skip)/25recursos; arteprotegido sinmodificar. Sin publicación ni reforma globalterminada.


### Cola viva: no leer terreno para una pausa de loot retirada — pendienteCI
IcarianWingcut.backpressured consultaba chunk/procedencia/estado/eligibilidad antes de llamar WorldSafety.backpressuredMine, que devuelvefalse incondicionalmente desde reforma7. Ahora hereda defaultfalse puro deWorkProgram. ResonantFault hace earlyreturn sólo source==null&&FAN (frente enmano); CASCADE/REPLICA/equippedlegacy mantienen ruta previa. Evita consultasrepetidas del siguiente candidato en cada intentodelscheduler; no suprime validación transaccional. apply conserva chunk/altura/bloquescolocados/elegibilidad y WorldSafety.mineNaturalQueued con permisos y cosechabilidad nativos. Copias usan mismo programa. OriginalesIridium/Strata no cambian; no se toca cola global ni presupuesto ni geometría/ritmos.

UnGTnuevo consulta100veces cadauna de12formasvivas conactornull (debe serfunciónpura, no leer mundo/jugador), sin consumir celdas; gatePython exige earlyreturn antesdemundo y conserva chequeosdeapply. Regresionesruntime existentes depermisos/cosecha/loot/formas siguenincluidas. Esperado713GT=313actuales+400históricos/220JUnit pendienteCIexacta;205Python(1skip)/25recursos locales. No mideFPS/TPS/tiempodetick/TCP ni cambia loot. Baseaprobada ae200e7/CI47459916224 sigue712GT/220JUnit. Sin publicación ni reforma globalcerrada.


### Selector Worldbreaker: cancelar recuperación copiada antes de cambiar origen — pendienteCI
acceptCopy validaba identidad/secuencia/estado y escribía nuevoorigen sin detener DropRecall. UnarecuperacióndeIridium copiada seguía tickeando tras elegir otroperfil. Ahora selecciónválida detiene recuperaciónantesdemutar origen/modo; reelecciónmismafuente y volveranativo tambiénson transiciones explícitas. Identidadincorrecta/seleccióninválida/trabajoocupado no cancelan una acciónválida. Sólo entradaWorldbreaker; el archivo protegidoDropRecall.java y los58hashes permanecenidénticos. Se descartó modificar ese núcleo compartido precisamente por laprotección deloriginal.

UnGTnuevo recorre13seleccionesjugables: inicia recuperacióncopiada real conentidadpropia marcada, rechazaidentidadincorrectasinpararla, aceptaselecciónválida y exige cancelacióninmediata/ningúnimpulsoposterior/mismaentidadycantidad/copiaelegidapersistente. GatePythonprotege ordenvalidar→stop→escribir. Esperado714GT=314actuales+400históricos/220JUnit incluyendooptimizaciónpendiente713;206Python(1skip)/25recursoslocales. No se promete protección general frente a retagNBTcrudo de terceros entre ticks, porque eso requeriría tocar núcleo protegido o un contrato adicional. No cambia originalIridium/Strata ni convierteotrasidentidadesenimanes; sin publicación/cierreglobal.


### Revalidación714 y selección de todas las copias persistentes
Fuente `26400c15d5e1b10f411a5be6b55118c1b1b674d8` / CI [47463017244](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/47463017244) **SUCCESS714GT=314actuales+400históricos/220JUnit**, sin fallos/errores/omisiones. Evidencia `/tmp/copy-selector-approved`, conteos exactos y cuatro logs runtime estrictos limpios; servidor empaquetado y cliente real completos. Incluye salto deconsultasdrop retiradas y cancelaciónrecall al seleccionar Worldbreaker. Sustituye sus notaspendientes previas, no acredita cambiosposteriores.

Ajusteposterior pendienteCI: selectorWorldbreaker cancela también DomainFields/IcarianFlight/ExodiumJudgment antes decambiarorigen. Stasis carecía deinvalidaciónporretag y podía mantener campoanterior; vuelo/marca tenían invalidaciónaltick pero ahora cesaninmediatamente también alreelegirmismafuente ovolvera nativo. IcarianFlight.stop (nunca forget) mantiene guardiaindependientedeaterrizaje. Validacionesidentidad/secuencia/ocupado/fuente precedenlateardown; se revalidan actor/mundo/posición/stack/controlIdentity/origen/modo trasliberarStasis porposiblescallbacksnativos. No se copiaNBTdebolsa ni se sobrescribemutaciónexterna. OriginalesIridium/Strata/DropRecall.java siguenintactos.

TresGTnuevos,39casos (13destinos×barrera/vuelo/marca): identidadinválida nointerrumpe; selecciónválida desactiva enelmismoinstante; barrera/telemetría dejan pertenencia, vuelo conserva guardiadecaída, marca no daña ni iniciaexcavación. GatePython conserva stop-no-forget yrevalidación trasliberación. Esperado717GT=317actuales+400históricos/220JUnit, pendienteForge;207Python(1skip)/25recursos locales. No nueva habilidad ni resultadosFPS/TPS/compatibilidaduniversal; sinpublicación ni cierre de reforma.


### Liberación deStasis: impedir selección reentrante y secuencia fantasma — pendienteCI
Al liberar efectos nativos, un listener puede intentar llamar acceptCopy dentrodeacceptCopy. Se añade guardiaUUIDsíncrona antes de tocarSEEN y finalmente se retira enfinally; la secuencia anidada rechazada no debe bloquear la próxima selección real. No es un lockpersistente ni una nueva habilidad. Snapshots de actor/origen/modo trasliberación del bloque anterior siguenvigentes; no se sobrescriben movimientos o cambiosfuente/modo externos.

UnGTnuevo/4casos establece barreracopiada+Dominionnativo conlease y escuchaMobEffectEvent.Remove real. En todos intenta selecciónanidada99 (rechazada); luego mueve actor/retaggeaorigen/cambiamodo o deja contexto intacto. Exige uncallbackexacto, rechazoexterno salvo contextointacto, mutaciónexternapersistente, campoliberado y siguienteselecciónreal2 aceptada (guardialimpiaySEQ99noconsumida). Amplía comprobación de39destinos persistentes anterior, no atribuye su aprobación a fuenteanterior. Esperado718GT=318actuales+400históricos/220JUnit, pendienteForge deesta fuenteexacta;208Python(1skip)/25recursos localesOK. Última base descargada26400c1/CI47463017244 SUCCESS714GT/220JUnit; CI9bbe33d/47467388693 de717 aúnencurso alregistrar. OriginalesIridium/Strata/58hashes intactos; sinpublicación ni reforma globalcerrada.


### Integración718 verificada; cobertura adicional de campos y reemplazos — pendiente fuente siguiente
Fuente `31ee7bd5533ae26946fcddc80d999cd1adb8034c` / CI [47467599875](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/47467599875) **SUCCESS718GT=318actuales+400históricos/220JUnit0fallos/0errores/0omitidos**. Descarga `/tmp/copy-release-approved`; verify_gametests718, cuatro logs estrictos limpios; cliente real y servidor empaquetado completos. Sustituye pendientes717/718 anteriores sólo hasta esa fuente.

Ampliaciónposterior de pruebas (sin modificar gameplay): GTnuevo26casos para camposcopiadosEventide/Crucible×13destinos; identidadinválida nodebecancelar, selecciónválida cancela y tickposterior noresucita campo. Junto con39casosprevios cubre65transiciones de5continuaciones (Stasis/vuelo/marca/velo/gravedad), además de13recall. CallbackGT existente aumenta4→6casos: reemplazomismotipo/copiamismoNBT noautoriza escrituraenstacknuevonienviejo; controlIdentitymutado persisteysincommitobsoleto; siguienteselección2conidentidadvigente seacepta. Esperado719GT=319actuales+400históricos/220JUnit, pendienteCIexacta;208Python1skip/25recursoslocalesOK. Frozen58intactos; sinJARnuevo/cierreglobal ni promesadeFPS/TPS.


### Integración 719 verificada y transición de modo nativo — pendiente de nueva CI

Fuente `1b1b37835f2c229258a185295b705f3902e1b7a1`, CI [47470683002](https://github.com/Santi-PdR/Special-Pickaxes/actions/runs/47470683002): **SUCCESS, 719 GameTests (319 actuales + 400 históricos), 220 JUnit sin fallos, errores ni omisiones**. Evidencia descargada en `/tmp/copy-fields-approved`; conteo validado y cuatro logs runtime estrictos limpios. Cliente real y servidor empaquetado completos. Esta aprobación sustituye los pendientes anteriores hasta esa fuente, no los cambios posteriores.

La revisión posterior detecta la misma ventana de callback en el cambio de modo nativo de Stasis: `DomainFields.stop` libera Dominion mediante un evento nativo antes de rotar el modo y escribir `artifactMode`. Ahora MODE captura `HeldUtilityContext` y el modo anterior antes de liberar; después exige contexto válido y modo sin cambios antes de cualquier escritura. No sigue a un actor movido, no escribe sobre una herramienta reemplazada y no sobrescribe un modo alterado por otro listener. El vuelo sigue usando stop, no forget, para conservar la protección de aterrizaje. Los originales protegidos no tienen modos vivos y no se modifica su ruta.

Un GameTest nuevo recorre cinco callbacks nativos de eliminación de Dominion: movimiento, reemplazo de stack con copia NBT idéntica, cambio externo de modo, retirada del permiso de construcción y callback sin mutación. Exige un evento exacto, campo liberado, rechazo en los cuatro casos mutados, preservación del cambio externo y aceptación normal sólo cuando el contexto sigue intacto. Gate Python comprueba el orden captura → liberación → revalidación → escrituras. Esperado: **720 GameTests (320 + 400) / 220 JUnit**, pendiente de CI de la nueva fuente; 209 Python (una omitida) y 25 recursos locales. No se declara compatibilidad universal ni rendimiento FPS/TPS medido; sin publicación de JAR ni cierre global de reforma.


### Cancelación de emergencia del repertorio completo — pruebas pendientes de CI

Dos GameTests nuevos ejercitan controles públicos reales de los 21 perfiles rediseñados (11 nativos + 10 copias válidas): ACTIVATE seguido de CANCEL en el mismo tick, con `inputTick` todavía vigente. El segundo repite en los 19 perfiles con excavación en cola, pausando realmente antes de cancelar; Stasis nativo/copiado son campos, no colas. Exigen desaparición inmediata del trabajo, tres ticks posteriores sin cambios de bloque objetivo/NBT de herramienta/bolsa, cancelación repetida inerte y conservación del origen/modo copiado. Marcadores `ROSTER_EMERGENCY_CANCEL profiles=21 paused=false` y `profiles=19 paused=true`, ambos con `stale_work=0`. Esto no mide rendimiento ni sustituye geometría/loot de cada primaria; verifica exclusivamente el control de cancelación.

No hay cambio adicional de gameplay en esta tanda de pruebas. Se acumula con la revalidación de modo nativo posterior a la base aprobada 719: esperado **722 GameTests (322 actuales + 400 históricos) / 220 JUnit**, pendiente de nueva CI exacta. Local: 209 Python (una omitida), 25 recursos; manifiesto congelado sin cambios. Sin publicación de JAR ni cierre de la reforma.


### Cambio de modo aéreo: regresión de seguridad en ambos sentidos — pendiente CI

Se añade un GameTest con vuelo físico real para cada modo nativo de Ícaro: 0→1 y 1→0. Tras establecer impulso y guardia independiente, el control público MODE debe detener el vuelo sin retirar protección de caída, sincronizar modo persistente y `artifactMode`, y rechazar una repetición rápida sin ciclar de nuevo. Complementa los cinco callbacks de Stasis y las 40 cancelaciones públicas del repertorio; no crea nueva física ni promete aterrizaje seguro en terreno sin apoyo. Esperado acumulado **723 GameTests (323 + 400) / 220 JUnit**, pendiente de CI exacta. Base aprobada descargada: 719; no se acredita la ampliación con evidencia anterior. Local: 209 Python (una omitida), 25 recursos; sin modificar originales congelados ni publicar JAR.


### Campos copiados: invalidación semántica fuera del selector — pendiente de CI

Cambio posterior a la aprobación e71a98d/723. `DomainFields.Field` captura el mismo `HeldSkillLease` de vuelo, marcas y cola: origen/modo/presencia de copia Worldbreaker. Si un listener retaggea el mismo stack directamente, la transición no depende de que haya usado `acceptCopy`. Las consultas contains/remainingStasisTicks rechazan inmediatamente el campo obsoleto; relocate revalida antes y después del callback de permiso; trabajo/efectos/pinning revalidan la lease y el siguiente tick libera el campo y su frontera. No se reescribe el NBT externo ni se convierte una invalidación en otro campo. `active` sigue indicando existencia pendiente de teardown, no autorización para aplicar efectos. Un primer beneficio ya concedido no se revierte artificialmente dentro del callback; no se conceden los restantes y la liberación posterior conserva el contrato de propiedad de efectos.

Se conserva explícitamente `HeldSkillLease.valid` verdadero para herramientas nativas: no cambia la semántica de campos nativos ni los originales protegidos. No se extiende la nueva regla al pulso nativo legacy de Stasis ni al archivo congelado DropRecall; los cambios de recuperación copiada por el selector siguen cubiertos por la aprobación anterior.

Dos GameTests nuevos: nueve casos de tres campos (Stasis/Eventide/Crucible) × tres cambios directos (origen/modo/retirada), con consultas inmediatas sin pertenencia/telemetría, relocate rechazado y teardown sin reescribir herramienta; tres callbacks reales de primer efecto Stasis que invalidan la copia e impiden todos los efectos restantes del mismo tick. Gates Python comprueban las fronteras y excepción nativa. Esperado **725 GameTests (325 actuales + 400 históricos) / 220 JUnit**, pendiente de CI exacta; **211 Python (una omitida), 25 recursos** locales. 58 hashes congelados intactos; sin publicación de JAR ni cierre de reforma.


### Copia invalidada durante permiso de pinning — pendiente de CI exacta

Se amplía la regresión de campos copiados con seis casos: tres mutaciones semánticas en los dos caminos de Stasis (escaneo par y mantenimiento impar). Un zombi real se congela primero y luego se desplaza; un listener de AbilityUseEvent retaggea la copia al pedir permiso en su posición actual. Se exige un callback, ningún retorno a la posición de captura tras invalidar, y liberación posterior de la membresía congelada/restauración del impulso capturado sin teletransporte. El impulso restaurado pertenece a la liberación existente, no a un nuevo golpe o lanzamiento. Complementa los nueve casos de retag previo y tres callbacks de primer efecto. Esperado acumulado **726 GameTests (326 + 400) / 220 JUnit**, pendiente CI; 211 Python (una omitida), 25 recursos locales. No acredita compatibilidad universal con todos los listeners ni cambia el pulso legacy nativo. Base íntegra aprobada sigue e71a98d/723.


### Lease semántica, no igualdad NBT completa — pendiente de CI

Un GameTest de control positivo recorre los tres campos copiados: tras iniciar cada uno cambia desgaste, añade NBT ajeno e inserta siete diamantes con la API real de bolsa. El campo debe seguir activo sin reescribir herramienta; al retirar los materiales debe seguir activo y la bolsa quedar vacía. Stasis conserva pertenencia y telemetría. Evita que la protección contra cambios de origen se amplíe accidentalmente a invalidar toda modificación del mismo stack. Esperado acumulado **727 GameTests (327 + 400) / 220 JUnit**, pendiente de CI exacta; 211 Python (una omitida), 25 recursos locales. No se presenta como benchmark de NBT o red.


### Mejora de movilidad: apoyo seco en losas para Axiom e Ícaro — pendiente CI

Cambio posterior al JAR de prueba 727 publicado a petición del usuario. Helper compartido `SafeLandingSupport` reconoce alturas exactas de bloques completos y losas (inferior/superior/doble), sin generar bloques ni cargar chunks. Comprueba toda la huella del jugador: rechaza vacío parcial, suelo con fluidos, bloques de caída y apoyos peligrosos. Axiom busca medias alturas y mantiene barrido de ruta, permisos, veto Forge, límites 4..48 y revalidación final de suelo; no convierte el salto en atravesar paredes ni en subir escalones por teletransporte. Algunas rutas diagonales hacia abajo siguen rechazadas si rozan el suelo de origen: aceptar losas no elimina colisiones. Ícaro busca hasta diez alturas acotadas de salida, conserva corredor seco y descenso libre y consulta permisos en todo el apoyo usando la altura real, incluida losa inferior. No cambia velocidad/guardia ni fabrica plataformas.

Tres GameTests nuevos: soporte exacto en tres tipos de losa y rechazo de agua/hueco parcial; seis saltos reales Axiom nativo/copiado sobre los tres tipos sin alterar terreno; ascenso físico de Ícaro bajo techo de losa con salida lateral sobre apoyo existente y guardia conservada. Gates Python exigen soporte compartido, huella completa y revalidación de ruta/apoyo. Esperado **730 GameTests (330 actuales + 400 históricos) / 220 JUnit**, pendiente de CI exacta; **213 Python (una omitida), 25 recursos** locales. Modelos/texturas y originales Iridium/Strata intactos; no se modifica el JAR ya entregado ni se declara cerrada la reforma.


### Movilidad: no confundir aire sin colisión con una ruta inocua — pendiente CI

Axiom e Ícaro comparten ahora la lista de peligros de cuerpo/apoyo. Además de fuego, nieve en polvo, bayas y apoyos peligrosos existentes, se excluyen rosa del Wither y los bloques de portal Nether/End/gateway. Evita aceptar una ruta aparentemente libre que aplique Wither o dispare una transición dimensional. No cancela los portales del mundo ni impide usarlos caminando; sólo rechaza basar esta movilidad automática en ellos. Se mantienen checks de fluidos y colisión nativos, sin convertir el helper en un detector universal de bloques de mods.

Un GameTest nuevo recorre cuatro obstáculos realmente colocados en el aire intermedio de una ruta Axiom que, de otro modo, tendría un aterrizaje válido al otro lado de una brecha. Exige rechazo sin movimiento ni cooldown; el gate local verifica que ambos movimientos compartan esos peligros. Esperado acumulado **731 GameTests (331 + 400) / 220 JUnit**, pendiente CI exacta; **214 Python (una omitida), 25 recursos** locales. El JAR publicado de 727 sigue inalterado; sin publicación automática de esta ampliación.


### Ícaro: despegar desde losa colocada sin confundir apoyo con obstrucción — pendiente CI

La revisión del arranque y headroom encontró que enumerar la celda de los pies incluye una losa inferior incluso cuando su colisión termina justo debajo del jugador. Ahora ambas comprobaciones omiten sólo una losa inferior seca cuyo techo no exceda la altura de los pies, después del check de chunk cargado. No se mina ni se solicita permiso para romper el apoyo porque no se toca; su marca de bloque colocado permanece. No se omiten losas superiores que intersecten el cuerpo, fluidos, techos colocados ni cualquier otro bloque protegido. El barrido de colisión ascendente sigue aplicándose.

Un GameTest nuevo ejecuta la secundaria real en seis casos: nativo/copia × suelo de losa colocado seco/inundado/techo colocado. Sólo el caso seco despega: primer impulso ascendente real y guardia de caída activos; apoyo intacto, misma procedencia colocada y bolsa vacía. Los bloqueados no cambian NBT de herramienta ni gastan cooldown. Gate Python comprueba la excepción estrecha tanto en arranque como en despeje. Esperado acumulado **732 GameTests (332 actuales + 400 históricos) / 220 JUnit**, pendiente de CI exacta; **215 Python (una omitida), 25 recursos** locales. Sin cambios a originales congelados ni al JAR publicado de 727.


### Worldloom: continuar calzadas existentes pagando sólo huecos — pendiente CI

Cambio posterior a la integración 732 aprobada. La planificación acepta bloques ya existentes sólo si coinciden exactamente con el estado del material elegido (incluida orientación de escaleras), tienen el mismo despeje exigido y pasan permiso de habilidad. Revalida actor/lease, estado y techo tras el callback. Esos bloques no generan WorkSteps, eventos de colocación ni cobro; su marca de colocado permanece. Cada fila se examina completa antes de encolar sus huecos, manteniendo el contrato de detenerse ante un hombro obstruido. Materiales distintos, fluidos, contenedores y techos bloqueados siguen terminando el trazado; no se reemplazan ni minan. Se conserva el límite geométrico de64filas/192celdas y el colocador pagado nativo, con veto Forge y rollback por celda. No se convierte la calzada en restauración gratuita: sólo los bloques que ya estaban exactamente en el mundo se omiten.

Dos GameTests nuevos: cuatro calzadas reales (nativo/copia × estrecha/ancha) con primera fila completa y centro de segunda existentes; sólo uno/cinco huecos generan colocaciones nativas y consumen exactamente uno/cinco bloques. Exigen trazado final completo, procedencia anterior intacta y barrera distinta conservada. Otra prueba deniega el permiso en el tramo existente inicial y exige no construir más allá, sin pago ni cooldown. Gates Python comprueban igualdad exacta, permiso+revalidación, fila completa y uso del colocador existente. Esperado **734 GameTests (334 actuales + 400 históricos) / 220 JUnit**, pendiente CI exacta; **217 Python (una omitida), 25 recursos** locales. Hellspec conserva su transacción atómica actual: no se relaja la protección de NBT/capabilities ni se inventan materiales. No cambia el JAR ya publicado ni cierra la reforma.


### Continuación de Worldloom: escaleras y callbacks del tramo reutilizado — pendiente CI

Dos GameTests adicionales: dieciséis continuaciones de escaleras exactas (nativo/copia × cuatro direcciones × ascenso/descenso), con dos peldaños existentes y un hueco; exigen un solo bloque pagado, orientación exacta conservada y barrera distinta intacta. Cuatro callbacks de permiso sobre el tramo reutilizado intentan reentrar y cambian origen, modo copiado, posición o reemplazan la mano secundaria por un stack igual. Todos deben abortar la activación sin cola/cobro/cooldown ni sobrescribir la mutación externa. No se permite usar la reutilización como nueva ruta para eludir el contrato de contexto.

Esperado acumulado **736 GameTests (336 actuales + 400 históricos) / 220 JUnit**, pendiente de fuente exacta; 217 Python (una omitida), 25 recursos locales. La última aprobación integral descargada sigue siendo 732; no se atribuyen las pruebas nuevas a esa fuente. Sin nueva publicación binaria ni cierre de reforma.


### Worldloom: intención geométrica vigente al confirmar permisos — pendiente CI

La activación revalida dirección horizontal, ancho (agachado) y pendiente semántica de escaleras tras permisos de tramos existentes y antes de iniciar la cola. Antes un listener podía girar al actor o cambiar ancho/pendiente y dejar un trazado aceptado con el diseño viejo. No se fuerza el giro ni se restaura agachado/pitch; se rechaza sin cobro/cooldown. Cambios de pitch que no alteran la pendiente no invalidan un puente plano. La regla también cubre el permiso inicial del camino sin tramos reutilizados. No impide mirar alrededor una vez que la construcción está aceptada; la cola existente mantiene sus demás invariantes.

El GameTest de callbacks amplía cuatro→siete casos: giro, agachado y pendiente de escalera además de origen/modo/traslado/pago. Exige un callback, rechazo sin cola ni cobro/cooldown, terreno intacto y mutación externa conservada. Gate local protege ambos puntos de revalidación. Sigue esperado **736 GameTests (336 + 400) / 220 JUnit**, ahora pendiente de esta fuente posterior; **218 Python (una omitida), 25 recursos** locales. No se acredita con ejecuciones anteriores, aunque lleven el mismo conteo. JAR publicado de727 inalterado.


### Faultsong: impulso sísmico adicional respeta resistencia nativa — pendiente CI

Cambio posterior a la integración736. La sacudida leía permisos/identidad/callbacks pero añadía un `push(.9,.65)` sin consultar KNOCKBACK_RESISTANCE. Ahora el impulso adicional se multiplica por 1−resistencia, acotada0..1; valor no finito se trata conservadoramente como ausencia de impulso. Se lee después del callback nativo de ralentización y de revalidar caster/objetivo. Resistencia0 conserva el vector previo, .5 lo reduce a la mitad, 1 no añade impulso. No sobrescribe la velocidad existente ni cambia daño24, slowV100, radio24, cap32, cooldown, selección de hostiles o claims. No se presenta como un evento nuevo LivingKnockBackEvent: se corrige la porción adicional específica de la habilidad; el daño nativo conserva sus propios hooks.

Dos GameTests nuevos,12casos: nativo/copia × resistencia0/.5/1 × estable/cambiada dentro del primer callback de slow. Capturan velocidad real después del daño y antes del impulso para separar knockback vanilla del extra sísmico; exigen suma vectorial exacta, daño+slow presentes y repetición bloqueada por cooldown. Gate Python protege lectura posterior al callback, finitud y acotación. Esperado **738 GameTests (338 actuales +400 históricos) /220JUnit**, pendiente CI exacta; **219 Python (una omitida),25 recursos** locales. WorldbreakerChallenge conserva su setTarget nativo con veto/redirección Forge; no se añade un empuje ni se fuerza IA. Originales/modelos/texturas congelados intactos. Sin nueva publicación de JAR ni cierre global.


### Faultsong: veto/redirección nativos del impulso adicional — pendiente CI exacta

Ampliación posterior a la fuente de resistencia738: la porción sísmica adicional publica ahora `LivingKnockBackEvent`, separada del knockback que pueda haber producido el daño nativo. Los listeners pueden cancelarla, reducirla o redirigirla. Fuerza negativa/cero/no finita o componentes no finitos no producen movimiento; una fuerza amplificada se limita al máximo autorado anterior (.9horizontal/.65vertical). Se revalida contexto, objetivo/posición y hostilidad después del evento; después se lee la resistencia nativa vigente. No se modifica posición ni se devuelve daño/slow ya aplicados: la activación parcial sigue pagada, sin reintento gratis. La nota anterior que decía que no había un evento adicional describe sólo la fuente3c718e5 y queda sustituida aquí para esta ampliación.

Dos GameTests más,12casos: ocho políticas de listeners (nativo/copia × cancelar, mitad+redirigir, NaN, amplificar×10) con vector final exacto y cooldown; cuatro traslados de caster/objetivo durante ese nuevo evento, con intento recursivo rechazado, ningún impulso posterior obsoleto y mutación externa conservada. Los doce casos previos de resistencia también parten ahora de velocidad inicial no nula para demostrar que no se borra movimiento previo. Gate Python protege el orden evento→contexto→resistencia→push y límites/finitud. Esperado acumulado **740 GameTests (340 actuales+400 históricos) /220JUnit**, pendiente CI exacta; **220 Python (una omitida),25recursos** locales. WorldbreakerChallenge ya conserva su propio veto/redirección nativo de aggro y no necesitó un empuje artificial ni cambio de IA. JAR publicado de727 inalterado; originales58 intactos.
