# Módulo 3 · Inventario y objetos

## Cómo está organizado

| Ruta | Contenido |
| --- | --- |
| `inventario/*.java` | Clases del contrato v3 implementadas, más `VistaInventario` (propuesta). |
| `inventario/recursos/catalogo_objetos.properties` | Catálogo del Anexo C.2 y C.3 (14 objetos). |
| `inventario/pruebas/` | 52 pruebas JUnit 5 y dobles de Personaje, BusEventos, ReceptorDeObjeto y la vista. |
| `inventario/diagrama/` | Diagrama de clases del módulo (PlantUML, SVG y PNG). |

Las pruebas se ejecutaron con Java 21, gdx 1.13.1 y JUnit 5.11 (52 de 52 en verde). El repositorio todavía no tiene Gradle; ver pedidos a M0.

## Decisiones de diseño (para exponer)

- **Responsabilidad única.** `Inventario` coordina las reglas de la barra; `Slot` guarda objeto y cantidad; `CatalogoObjetos` es la única fábrica de objetos; cada `Objeto` conoce sus propias reglas.
- **Abierto/cerrado.** Agregar un objeto nuevo es una línea del catálogo. La regla de apilamiento está en `Objeto.puedeApilarseCon` (una unidad por espacio) y solo `Consumible` la sobrescribe (hasta 10).
- **Sustitución de Liskov.** `ConsumibleEvolucion` es un `Consumible`: se apila igual y solo cambia el efecto (`aplicarEvolucion` en vez de `recuperar`).
- **Segregación de interfaces.** Tres interfaces pequeñas (`AplicableAPersonaje`, `Equipable`, `UtilizableEnEscenario`): Mundo solo ve `UtilizableEnEscenario` y Personajes solo `AplicableAPersonaje`.
- **Inversión de dependencias.** Inventario habla con otros módulos solo mediante interfaces compartidas (`ReceptorDeObjeto`, `ReceptorRecompensa`) y con la pantalla mediante `VistaInventario`, sin conocer LibGDX.
- **Pedir acciones, no datos.** Combate no lee el bono del arma: pide `calcularAtaqueConArma`. La puerta no lee la llave: pregunta `esCompatibleCon`. La pantalla no lee los slots: el inventario se dibuja con `mostrarEn(vista)`.
- **Capacidad sin efectos secundarios (rfao6).** `hayCapacidad` simula la entrega sobre copias de los slots. Si no cabe, el inventario real no se toca.
- Los constructores de los objetos son de paquete: solo el catálogo crea objetos, y eso no agrega firmas públicas.

## Supuestos usados (confirmar)

1. Una entrega es una lista de ids; un id repetido equivale a una unidad más (`["bebida_energetica","bebida_energetica"]` = 2 unidades).
2. `OBJETO_OBTENIDO` se publica una vez por unidad con `idReferencia` = id del objeto. `EventoJuego` no tiene campo cantidad, y la tupla del ERS es (tipo, id, cantidad).
3. Una entrega rechazada por falta de espacio no queda registrada y se puede reintentar con el mismo `idEntrega`. Una entrega ya registrada devuelve `false`, sin cambios y sin evento.
4. Los ids de las puertas de nivel son `puerta_nivel_2` y `puerta_nivel_3`; el ERS no los fija.
5. `herramienta_laboratorio` es compatible con un elemento cuyo id es `barricada` o empieza por `barricada_`.
6. Esenciales (no se descartan): `llave_mecanica`, `llave_administrativa` y `sello_excelencia_epn`. El ERS no los enumera.
7. El arma usa su propio tiempo de recarga (0,5 s o 0,8 s), que reemplaza al base de 0,40 s. El ataque es base + bono.
8. Seleccionar una posición vacía deja el inventario sin selección.
9. Textos de mensajes que el ERS no fija: «Este objeto no se puede descartar» y «No se puede usar aquí». «Inventario lleno» sí es literal del ERS.

---

```
REPORTE DE INTEGRACIÓN
Módulo: 3 · Inventario y objetos
Fecha: 19/12/2026
Contrato base: versión 3
Estado:
  Terminadas: Slot, CatalogoObjetos, Objeto, Consumible, ConsumibleEvolucion, Arma,
    Herramienta, Llave, ObjetoEspecial (AplicableAPersonaje, Equipable y UtilizableEnEscenario sin cambios).
  En curso: Inventario (todo listo salvo recibirRecompensa, bloqueado por Recompensa; ver pedidos).
  Pendientes: conservación del Anexo C.5 (reinicio manual del nivel y guardado/restauración), sin firmas en el contrato.
Cambios en firmas públicas o protegidas (piden aprobación de M0):
  1. Agregar +Inventario(catalogo: CatalogoObjetos, bus: BusEventos). Motivo: el contrato no fija el constructor
     y "las clases que publican reciben el BusEventos por constructor" (OBJETO_OBTENIDO, rfao5).
  2. Agregar «interface» VistaInventario y +Inventario.mostrarEn(vista: VistaInventario): void. Motivo: rfgi1 y
     rfgi3 (barra, nombre/tipo/función) y los mensajes de rfao6 y rfgi4. Se piden acciones en vez de getters.
  3. Agregar +Inventario.estaEnAlcanceConArma(distancia: float, alcanceBase: float): boolean y
     +Inventario.calcularRecargaConArma(recargaBase: float): float. Motivo: Anexo C.3 y G.2 (Combate necesita
     alcance y recarga del arma, no solo el ataque). Ya están implementados con visibilidad de paquete.
Cambios que pido a otros módulos:
  - M5 Misiones, Recompensa: permitir que el receptor conozca id, idReferencia y cantidad (p. ej. +getId(),
    +getIdReferencia(), +getCantidad()). Sin eso Inventario.recibirRecompensa no puede cumplir el punto 9
    (rfmp8, RN-14, RN-18). La lógica ya existe: entrega con idEntrega "recompensa:<id>".
  - M1 Personajes, Personaje: al construir su Inventario debe pasarle CatalogoObjetos y BusEventos; hoy
    Personaje(nombre, apariencia) no los recibe (punto 2).
  - M1 Personajes / M0 Juego: equiparArma(indice) no recibe al personaje; quien la invoque debe comprobar antes
    personaje.puedeActuar() (rfuo13, RN-16). Alternativa: cambiar a equiparArma(personaje, indice).
  - M0 Juego/Jugador: tecla Q → si el seleccionado es consumible, usarSobrePersonaje; si es arma, equiparArma;
    si es herramienta o llave, usarSobreElemento con el ReceptorDeObjeto cercano (Escenario.buscarElementoCercano).
    Tecla X → descartarSeleccionado. Rueda o clic → seleccionarSlot (sección de controles del ERS).
  - M0: proyecto Gradle con LibGDX y JUnit 5, y ubicación definitiva de recursos/catalogo_objetos.properties en assets.
  - M0: firmas para el Anexo C.5 (guardar estado al ingresar al nivel, restablecerlo en el reinicio manual,
    y exportar/restaurar para GestorGuardado), RN-39 y RN-40.
  - M2 Mundo: confirmar los ids de puerta y barricada (supuestos 4 y 5) y que Puerta/Barricada llamen a
    objeto.esCompatibleCon(id) dentro de recibirObjeto.
Puntos de integración listos para probar: 2, 5, 6, 8 (publicación de OBJETO_OBTENIDO). El 9 está bloqueado por Recompensa.
Supuestos o dudas sobre el ERS: los 9 supuestos de la sección anterior.
```
