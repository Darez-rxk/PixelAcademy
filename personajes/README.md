# Módulo 1 · Personajes (`pixelacademy.personajes`)

Basado en el ERS v1.4 y en `contrato_integracion_v3.md`. Diagrama del módulo: [`diagrama_personajes.puml`](diagrama_personajes.puml) (PlantUML).

## 1. Revisión de las clases contra el ERS

| Requisito / regla | Dónde se cumple |
| --- | --- |
| rfcp1 nombre de 3 a 20 alfanuméricos | Lo valida `Juego.validarNombre` (M0). `Personaje` recibe el nombre ya validado. |
| rfcp2 apariencia, rasgos por defecto | `Apariencia`: un rasgo nulo o vacío toma el valor por defecto. |
| rfcp3 seleccionar personaje | `Juego.seleccionarPersonaje` (M0) usa `Personaje.tieneNombre` (propuesto). |
| rfcp4, RN-01 salud 100, maná 20, ataque 10, defensa 5 | Constructor de `Personaje` + `inicializarAtributosBase`. |
| rfa5 daño sin bajar de cero; RN-25 invulnerabilidad 0,60 s | `Personaje.recibirDanio`. |
| rfa6 / rfa10 recuperar salud o maná sin superar el máximo | `Personaje.recuperar` (devuelve true solo si se aplicó). |
| rfa7, rfa8, RN-04, RN-24 derrota declarada solo por Personajes | `alSerDerrotado` publica `PERSONAJE_DERROTADO` una sola vez; `puedeActuar` = no derrotado. |
| rfa9, RN-41 reaparición | `Personaje.reaparecer(puntoInicio)`: salud y maná al máximo; conserva mejoras, experiencia y habilidades. |
| rfa11, RN-05 conservar estado al cambiar de nivel | El mismo objeto `Personaje` pasa de un nivel a otro; no se reinicia nada. |
| rfh12, rfh13, RN-07 desbloquear y equipar (máx. 3, sin duplicados) | `GestorHabilidades.desbloquear` / `equipar`. |
| rfh14, rfh15, RN-03 ejecutar con validación de maná | `Habilidad.ejecutar` → `Personaje.consumirMana`. |
| Anexo A.3 costos, duración y recarga | `DobleSalto` (4, instantánea, 1 s), `CarreraVeloz` (6, 3 s, 5 s, +50 %, 0,25 s invulnerable), `RegeneracionMana` (2, 5 s, 15 s, 2 maná/s). |
| rfep16, rfep17, rfep19, RN-06 mejoras con tope 200 / 50 | `Personaje.aplicarEvolucion` + `EvolucionPersonaje.autorizarMejora`. |
| rfep18 contar mejoras | `EvolucionPersonaje` (contador privado). |
| rfep20 recompensas EXPERIENCIA y PODER | `EvolucionPersonaje.recibirRecompensa` y `GestorHabilidades.recibirRecompensa` (publica `PODER_DESBLOQUEADO`). |

**Qué falta en el contrato** (ver pedidos en el reporte): Combatiente no tiene constructor ni forma de leer la posición; Recompensa no permite leer su tipo, cantidad ni referencia; Personaje no recibe el bus aunque publica eventos; nadie puede equipar una habilidad ni registrar los receptores de recompensas desde fuera del paquete.

**Qué sobra:** nada. Todas las clases del módulo cubren algún requisito.

## 2. Decisiones de diseño (para exponer)

- **Herencia (punto 1):** `Personaje extends Combatiente`. Salud, ataque, defensa y posición viven en Combatiente; Personaje agrega solo lo suyo (maná, invulnerabilidad, movimiento, habilidades). Sobrescribe `recibirDanio` para la invulnerabilidad y `alSerDerrotado` porque la derrota la declara Personajes (RN-24).
- **Responsabilidad única (S):** `Personaje` coordina, `GestorHabilidades` decide qué habilidad hay en cada ranura, `EvolucionPersonaje` conoce los topes y la experiencia, `Apariencia` solo guarda rasgos.
- **Abierto/cerrado (O) con Método Plantilla:** `Habilidad.ejecutar()` fija los pasos comunes (recarga → validar y descontar maná → efecto → iniciar recarga). Cada subclase solo escribe `aplicarEfecto`. Una habilidad nueva no cambia `Habilidad` ni `GestorHabilidades` (solo se agrega al catálogo).
- **Sustitución (L):** cualquier `Habilidad` sirve en cualquier ranura; ninguna puede saltarse la validación de maná porque `ejecutar` no se sobrescribe.
- **Segregación de interfaces (I):** Misiones ve a `EvolucionPersonaje` y a `GestorHabilidades` solo como `ReceptorRecompensa`; Mundo ve elementos como `Interactuable`.
- **Inversión de dependencias (D):** Personaje publica en `BusEventos` sin conocer a quién escucha (Juego, Combate, Misiones).
- **Pedir acciones, no datos:** Inventario no lee la salud; llama a `recuperar` o `aplicarEvolucion` y Personaje responde true/false. `Direccion` sabe hacia dónde mueve, así `mover` no necesita un `switch`.
- **Efectos sostenidos:** Carrera veloz y Regeneración de maná duran varios segundos. Personaje lleva esos temporizadores en atributos privados y los avanza en `actualizarRecarga(delta)` (redefinido de Combatiente), que también avanza la invulnerabilidad, el salto y las recargas de las habilidades.
- **Métodos de paquete:** las habilidades piden su efecto a Personaje con métodos sin modificador (`acelerar`, `regenerarMana`, `saltarEnElAire`), que no forman parte de la API pública.

## 3. Pruebas

`test/personajes/` (JUnit 5): 57 pruebas para `Personaje`, `GestorHabilidades`, `Habilidad`, `EvolucionPersonaje` y `Apariencia`.

Dobles de otros módulos: `BusEventosEspia` (M0), `InventarioDoble` (M3), `InteractuableEspia` (M2), `GestorMisionesEspia` (M5).

Hoy pasan las 57 **en una compilación local** que simula lo que pedimos a Combate (constructor, `getPosicion` y el comportamiento de `recibirDanio`, `curar`, `restablecer`, `desplazar`), a Misiones (constructor y lectura de `Recompensa`) y a M0 (`BusEventos`, `EventoJuego`). Contra el repositorio actual **no compilan** hasta que esos módulos agreguen lo pedido.

## 4. REPORTE DE INTEGRACIÓN

```
REPORTE DE INTEGRACIÓN
Módulo: 1 · Personajes
Fecha: 19/12/2026
Contrato base: versión 3
Estado:
  Terminadas: Personaje, EvolucionPersonaje, Apariencia, GestorHabilidades, Habilidad,
    DobleSalto, CarreraVeloz, RegeneracionMana, Direccion, AtributoVital (57 pruebas JUnit 5).
  En curso: ninguna.
  Pendientes: compilar contra el repositorio cuando Combate y Misiones agreguen lo pedido.
Cambios en firmas públicas o protegidas:
  1. Personaje(nombre, apariencia) → Personaje(nombre, apariencia, bus: BusEventos).
     Motivo: Personaje publica PERSONAJE_DERROTADO (rfa8) y PODER_DESBLOQUEADO (rfep20) y el
     contrato dice que "las clases que publican reciben el BusEventos por constructor".
  2. Nuevo +equiparHabilidad(idHabilidad: String, ranura: int): boolean en Personaje.
     Motivo: rfh13 / CU-PER-012; GestorHabilidades es privado de Personaje y la pantalla no
     tiene otra forma de equipar.
  3. Nuevo +registrarReceptores(gestor: GestorMisiones): void en Personaje.
     Motivo: punto 9; Juego no puede llegar a EvolucionPersonaje ni a GestorHabilidades
     para registrarlos como receptores de EXPERIENCIA y PODER.
  4. Nuevo +tieneNombre(nombre: String): boolean en Personaje. Motivo: rfcp3, para
     Juego.seleccionarPersonaje(nombre) sin exponer el nombre.
  5. Personaje redefine +actualizarRecarga(delta) de Combatiente (misma firma) para avanzar
     invulnerabilidad, salto, efectos y recargas de habilidades.
  6. Consultas para pantalla (regla 5): Personaje.getNombre(), getManaActual(),
     getManaMaximo(), estaEnElAire(); EvolucionPersonaje.getExperiencia(), getMejorasAplicadas().
  7. Direccion conserva sus 4 valores; solo agrega datos privados de sentido (x, y).
Cambios que pido a otros módulos:
  - Combate (M4), Combatiente:
    a) #Combatiente(saludMaxima: int, ataqueBase: int, defensa: int, posicion: Vector2).
       Requisito: rfcp4 / RN-01 (los atributos son privados y Personaje no puede iniciarlos).
    b) +getPosicion(): Vector2 (copia). Requisito: regla 5, la pantalla debe dibujar al
       personaje; también para que Mundo valide límites (rfmn1).
    c) Acordar el comportamiento que Personaje espera: recibirDanio deja la salud en 0 como
       mínimo y llama a alSerDerrotado al llegar a 0; curar devuelve false si la salud es 0 o
       ya está al máximo (rfa6); ampliarSaludMaxima no cambia la salud actual;
       restablecer(posicion) pone salud al máximo, estado ACTIVO y la posición;
       desplazar(direccion, distancia) mueve "distancia" en el sentido de "direccion";
       calcularAtaque() devuelve ataqueBase; recibirDanioPorcentual llama a recibirDanio.
    d) Combate no debe activar la invulnerabilidad de 0,60 s (RN-25): ya la aplica
       Personaje.recibirDanio, y solo tiene que enviar el daño neto.
  - Misiones (M5), Recompensa:
    a) +Recompensa(id: String, tipo: TipoRecompensa, idReferencia: String, cantidad: int).
    b) +esDeTipo(tipo: TipoRecompensa): boolean, +cantidad(): int, +idReferencia(): String.
       Requisito: rfep20 / CU-PER-019 (el receptor debe saber el tipo, la cantidad de
       experiencia y qué habilidad desbloquear).
  - Inventario (M3): mantener un constructor sin parámetros en Inventario (Personaje lo
    crea por composición) y que calcularAtaqueConArma(base) devuelva base si no hay arma.
  - Núcleo (M0): llamar una vez por fotograma a personaje.actualizarRecarga(delta) (y que
    SistemaCombate no lo llame también, para no duplicar el tiempo); suscribirse a
    PERSONAJE_DERROTADO y ejecutar la secuencia de RN-41.
Puntos de integración listos para probar: 1, 2, 8 y 9 (con dobles; falta compilar contra M4 y M5).
Supuestos o dudas sobre el ERS:
  1. Velocidad de desplazamiento del personaje: no está en el ERS. Uso 150 px/s provisional.
  2. Salto: el juego se mueve en 4 direcciones (vista desde arriba) pero tiene salto y doble
     salto. No hay altura ni duración de salto. Uso 0,5 s en el aire provisional.
  3. ¿Quién impide que el personaje atraviese muros o salga del mapa (rfmn1, rfmn2)?
     mover(direccion, delta) no recibe el escenario. Propuesta: que Juego o Nivel consulte
     Escenario.estaDentroDeLimites/hayObstaculoSolido antes de llamar a mover.
  4. "Incapacidad" (rfa7, CU-PER-007) no está definida. Hoy puedeActuar = no derrotado.
  5. Identificadores de habilidades para las recompensas PODER: el Anexo A.3 solo da
     nombres. Uso doble_salto, carrera_veloz, regeneracion_mana.
  6. Opciones de apariencia y valores por defecto (Anexo A.1) no están listados. Uso el
     valor "predeterminado" para rasgos no elegidos.
  7. Doble salto usado en el suelo: lo interpreto como un salto normal.
  8. No existe desequipar habilidad en el ERS: una ranura ocupada no se reemplaza.
  9. ¿La salud actual sube al aplicar tonico_vitalidad? El ERS solo habla de la máxima;
     no la subo.
  10. Formato del idReferencia: PERSONAJE_DERROTADO usa el nombre del personaje y
      PODER_DESBLOQUEADO el identificador de la habilidad.
  11. Al iniciar un nivel, ¿cómo ubica Mundo al personaje si no está derrotado?
      reaparecer no hace nada en ese caso (CU-PER-009, alternativo 1).
```
