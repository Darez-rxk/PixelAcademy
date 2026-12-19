# Módulo 4 · Combate y enemigos (`pixelacademy.combate`)

Requisitos: rfen1–rfen4, rfsc5–rfsc9, rfhc10–rfhc12, rfjf13–rfjf15, Anexo D, RN-22 a RN-33.
Contrato base: `contrato_integracion_v3.md`.

## Diagrama de clases del módulo (v3 + propuestas)

Lo marcado con «propuesta» no está en el contrato v3 y espera aprobación del chat de integración (M0).
`~` = visible solo dentro del paquete `pixelacademy.combate` (no es firma pública ni protegida).

```mermaid
classDiagram
    direction TB

    class Combatiente {
        <<abstract>>
        -saludActual: int
        -saludMaxima: int
        -ataqueBase: int
        -defensa: int
        -posicion: Vector2
        -estado: EstadoVital
        -recargaAtaque: float
        -tiempoRestanteAtaque: float
        #Combatiente(saludMaxima, ataqueBase, defensa, posicion, recargaAtaque) «propuesta»
        +atacar(objetivo: Combatiente) void
        +recibirAtaque(ataque: int) void
        +recibirDanio(danio: int) void
        +recibirDanioPorcentual(porcentaje: float) void
        +estaDerrotado() boolean
        +puedeAtacar() boolean
        +distanciaA(otro: Combatiente) float
        +actualizarRecarga(delta: float) void
        #alSerDerrotado()* void
        #calcularAtaque() int
        #curar(cantidad: int) boolean
        #ampliarSaludMaxima(cantidad: int) void
        #restablecer(posicion: Vector2) void
        #desplazar(direccion: Vector2, distancia: float) void
        #porcentajeSalud() float
        +getPosicion() Vector2 «pantalla»
        +getSaludActual() int «pantalla»
        +getSaludMaxima() int «pantalla»
    }

    class EstadoVital {
        <<enumeration>>
        ACTIVO
        DERROTADO
    }

    class Enemigo {
        -id: String
        -nombre: String
        -velocidad: float
        -rangoDeteccion: float
        -rangoRetorno: float
        -posicionInicial: Vector2
        -estadoIA: EstadoEnemigo
        -botin: List~String~
        +Enemigo(id, nombre, salud, ataque, defensa, velocidad, posicionInicial, botin, probabilidadBotin, especial, bus) «propuesta»
        +actualizarComportamiento(delta: float, objetivo: Combatiente) void
        +estaEnRangoDeAtaque(objetivo: Combatiente) boolean
        +usarHabilidadEspecial(objetivo: Combatiente) boolean
        +entregarBotin(inventario: Inventario) boolean
        #alSerDerrotado() void
        +reiniciar() void
        +getNombre() String «pantalla»
        +getEstadoIA() EstadoEnemigo «pantalla»
        +tieneBotinPendiente() boolean «pantalla»
    }

    class Jefe {
        -fase: int
        -habilitado: boolean
        -UMBRAL_FASE_2: float = 0.5$
        +Jefe(..., especial, definitiva, requiereHabilitacion, bus) «propuesta»
        +habilitar() void
        +recibirDanio(danio: int) void
        -cambiarFase() void
        +usarHabilidadEspecial(objetivo: Combatiente) boolean «redefinido»
        #alSerDerrotado() void
        +reiniciar() void
        +estaHabilitado() boolean «pantalla»
        +getFase() int «pantalla»
    }

    class HabilidadEnemigo {
        -nombre: String
        -multiplicador: float
        -alcance: float
        -tiempoRecarga: float
        -tiempoRestante: float
        +HabilidadEnemigo(nombre, multiplicador, alcance, tiempoRecarga) «propuesta»
        +estaDisponible() boolean
        +activar() void
        +actualizarRecarga(delta: float) void
        +reducirRecarga(porcentaje: float) void
        +calcularAtaque(ataqueBase: int) int
    }

    class EstadoEnemigo {
        <<enumeration>>
        PATRULLANDO
        PERSIGUIENDO
        RETORNANDO
    }

    class SistemaCombate {
        -hostilidadSuspendida: boolean
        +SistemaCombate(jefes: List~Jefe~) «propuesta»
        +actualizar(delta: float, personaje: Personaje, escenario: Escenario) void
        +procesarAtaquePersonaje(personaje: Personaje, escenario: Escenario) void
        +suspenderHostilidad() void
        +alRecibirEvento(evento: EventoJuego) void
        +recibirRecompensa(recompensa: Recompensa) boolean
    }

    class CatalogoEnemigos {
        <<propuesta punto 3>>
        +crearEnemigo(idEntidad: String, posicion: Vector2, bus: BusEventos)$ Enemigo
        +crearJefe(idEntidad: String, posicion: Vector2, requiereHabilitacion: boolean, bus: BusEventos)$ Jefe
        +existe(idEntidad: String)$ boolean
    }

    class Personaje
    class Escenario
    class Barricada
    class Inventario
    class BusEventos
    class ObservadorEventos
    <<interface>> ObservadorEventos
    class ReceptorRecompensa
    <<interface>> ReceptorRecompensa

    Combatiente <|-- Enemigo
    Combatiente <|-- Personaje
    Enemigo <|-- Jefe
    Combatiente --> EstadoVital
    Enemigo --> EstadoEnemigo
    Enemigo *-- "1" HabilidadEnemigo : especial
    Jefe *-- "0..1" HabilidadEnemigo : definitiva
    Enemigo --> "1" BusEventos : publica
    Enemigo ..> Inventario : entregarBotin
    SistemaCombate ..|> ObservadorEventos
    SistemaCombate ..|> ReceptorRecompensa
    SistemaCombate --> "0..3" Jefe : jefes
    SistemaCombate ..> Escenario : buscarEnemigosEnRango
    SistemaCombate ..> Barricada : recibirGolpe
    SistemaCombate ..> Personaje
    CatalogoEnemigos ..> Enemigo : crea
    CatalogoEnemigos ..> Jefe : crea
```

## Decisiones de diseño (para exponer)

- **Template Method en `Combatiente`.** `recibirAtaque` resta la defensa (RN-22, RN-23) y llama a
  `recibirDanio`; al llegar a 0 llama **una sola vez** a `alSerDerrotado`, que implementa cada
  subclase. Así Combate nunca declara la derrota del personaje (RN-24) y los eventos no se
  duplican (RN-32).
- **Abierto/cerrado y Liskov.** `Personaje` cambia `calcularAtaque` (arma), `Jefe` cambia
  `recibirDanio` (fases) y `alSerDerrotado` (JEFE_DERROTADO), sin tocar la clase base. Un `Jefe`
  se puede usar donde se espera un `Enemigo` (el Escenario no los distingue).
- **Responsabilidad única.** `HabilidadEnemigo` solo sabe multiplicador, alcance y recarga;
  `Enemigo` decide cuándo atacar; `SistemaCombate` solo coordina el fotograma.
- **Pedir acciones, no datos.** `SistemaCombate` pide `personaje.puedeActuar()`,
  `escenario.buscarEnemigosEnRango(...)`, `barricada.recibirGolpe()`; nunca lee la salud de otros.
- **Inversión de dependencias.** El `BusEventos` llega por constructor y el `Inventario` como
  parámetro de `entregarBotin`; por eso las pruebas usan dobles.
- **Segregación de interfaces.** `SistemaCombate` implementa dos interfaces pequeñas
  (`ObservadorEventos` y `ReceptorRecompensa`).
- **Máquina de estados de la IA.** PATRULLANDO → PERSIGUIENDO a 220 px; PERSIGUIENDO → RETORNANDO
  a más de 380 px o sin objetivo; RETORNANDO → PATRULLANDO al llegar, con salud máxima (RN-26).
- **Fábrica `CatalogoEnemigos` (propuesta).** Mundo solo pasa el id y el punto de aparición.
  Los datos están en el código para el MVP; después se leerán de `enemigos.json` (rfen1).

## Cómo correr las pruebas (mientras M0 arma Gradle)

```bash
# Descargar una vez: gdx-1.13.1.jar y junit-platform-console-standalone-1.11.4.jar (Maven Central)
javac -d out -cp gdx-1.13.1.jar:junit-platform-console-standalone-1.11.4.jar $(find . -name '*.java')
java -jar junit-platform-console-standalone-1.11.4.jar -cp out:gdx-1.13.1.jar --select-package pixelacademy.combate
```

Las pruebas están en `test/combate/` (mismo paquete, para usar los métodos internos) y los dobles
de los otros módulos en `test/combate/Dobles.java`.
