package pixelacademy.nucleo;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.regex.Pattern;

import pixelacademy.combate.SistemaCombate;
import pixelacademy.misiones.GestorGuardado;
import pixelacademy.misiones.GestorMisiones;
import pixelacademy.misiones.Progreso;
import pixelacademy.misiones.TipoRecompensa;
import pixelacademy.mundo.Nivel;
import pixelacademy.personajes.Apariencia;
import pixelacademy.personajes.Direccion;
import pixelacademy.personajes.Personaje;

/**
 * Coordinador de la partida (Módulo 0). Requisitos: rfcp1, rfcp3, rfmn3 a
 * rfmn11 y la comunicación entre módulos (rfa8, rfmp3, rfmp8).
 *
 * <p>Decisiones de diseño:</p>
 * <ul>
 *   <li>Juego orquesta y delega: no calcula daño, no valida colisiones ni
 *       cuenta misiones. Cada regla vive en su módulo (SRP).</li>
 *   <li>Recibe sus partes por constructor (inyección de dependencias, DIP):
 *       en producción las crea el ensamblado de la aplicación y en las
 *       pruebas se pasan dobles. Sigue siendo composición: Juego es dueño
 *       de su ciclo de vida y nadie más las usa.</li>
 *   <li>Se entera de la derrota y de la victoria por el BusEventos, no
 *       porque Personaje o Jefe lo llamen (Observador).</li>
 *   <li>Los mensajes del ERS ("Nivel bloqueado", "Victoria"...) quedan en
 *       {@link #consultarMensaje()} para que la pantalla los muestre; es el
 *       único get y existe porque una pantalla lo necesita (regla 5).</li>
 * </ul>
 */
public class Juego implements ObservadorEventos {
    static final String MSG_NOMBRE_INVALIDO = "Nombre de personaje no válido";
    static final String MSG_SELECCIONAR = "Debe seleccionar un personaje";
    static final String MSG_NIVEL_BLOQUEADO = "Nivel bloqueado";
    static final String MSG_SIN_NIVEL = "No hay un nivel en curso";
    static final String MSG_VICTORIA = "Victoria";
    static final String MSG_DERROTA = "Derrota";

    /** Anexo A.1: alfanumérico, 3 a 20 caracteres, sin espacios ni símbolos. */
    private static final Pattern NOMBRE_VALIDO = Pattern.compile("^[A-Za-z0-9]{3,20}$");

    private boolean enPausa;
    private final Map<String, Personaje> personajes = new LinkedHashMap<>();
    private final List<Nivel> niveles;
    private final BusEventos busEventos;
    private final SistemaCombate sistemaCombate;
    private final GestorMisiones gestorMisiones;
    private final Progreso progreso;
    private final GestorGuardado gestorGuardado;
    private final BiFunction<String, Apariencia, Personaje> fabricaPersonajes;

    private Personaje personajeActivo;
    private Nivel nivelActual;
    private String mensaje = "";
    private final Set<Direccion> movimientosPendientes = EnumSet.noneOf(Direccion.class);

    public Juego(BusEventos busEventos, List<Nivel> niveles, SistemaCombate sistemaCombate,
                 GestorMisiones gestorMisiones, Progreso progreso, GestorGuardado gestorGuardado) {
        this(busEventos, niveles, sistemaCombate, gestorMisiones, progreso, gestorGuardado, Personaje::new);
    }

    /** Solo para pruebas: permite que crearPersonaje devuelva un doble de Personaje. */
    Juego(BusEventos busEventos, List<Nivel> niveles, SistemaCombate sistemaCombate,
          GestorMisiones gestorMisiones, Progreso progreso, GestorGuardado gestorGuardado,
          BiFunction<String, Apariencia, Personaje> fabricaPersonajes) {
        this.fabricaPersonajes = Objects.requireNonNull(fabricaPersonajes);
        this.busEventos = Objects.requireNonNull(busEventos);
        this.niveles = new ArrayList<>(Objects.requireNonNull(niveles));
        this.sistemaCombate = Objects.requireNonNull(sistemaCombate);
        this.gestorMisiones = Objects.requireNonNull(gestorMisiones);
        this.progreso = Objects.requireNonNull(progreso);
        this.gestorGuardado = Objects.requireNonNull(gestorGuardado);
        conectarModulos();
    }

    /** Punto 8 y 9 del contrato: suscribe observadores y registra receptores fijos. */
    private void conectarModulos() {
        busEventos.suscribir(this);
        busEventos.suscribir(sistemaCombate);
        busEventos.suscribir(gestorMisiones);
        gestorMisiones.registrarReceptor(TipoRecompensa.HABILITAR_JEFE, sistemaCombate);
    }

    // ---------------------------------------------------------------- personajes

    /** rfcp1 / CU-PER-001. Devuelve null y deja el mensaje si el nombre no es válido. */
    public Personaje crearPersonaje(String nombre, Apariencia apariencia) {
        if (!validarNombre(nombre)) {
            mensaje = MSG_NOMBRE_INVALIDO;
            return null;
        }
        Personaje nuevo = fabricaPersonajes.apply(nombre, apariencia);
        personajes.put(nombre, nuevo);
        mensaje = "";
        return nuevo;
    }

    /**
     * Anexo A.1. Un nombre repetido también se rechaza porque el nombre es el
     * alias del archivo de progreso (Anexo E.1.3): dos personajes con el mismo
     * nombre se pisarían el guardado. (Supuesto anotado en el reporte.)
     */
    private boolean validarNombre(String nombre) {
        return nombre != null && NOMBRE_VALIDO.matcher(nombre).matches() && !personajes.containsKey(nombre);
    }

    /** rfcp3 / CU-PER-003. */
    public Personaje seleccionarPersonaje(String nombre) {
        Personaje elegido = nombre == null ? null : personajes.get(nombre);
        if (elegido == null) {
            mensaje = MSG_SELECCIONAR;
            return null;
        }
        personajeActivo = elegido;
        mensaje = "";
        return elegido;
    }

    // ---------------------------------------------------------------- niveles

    /** rfmn3, rfmn4, rfmn7. Los niveles se numeran 1, 2 y 3 (Anexo B.1). */
    public boolean iniciarNivel(int numero) {
        if (personajeActivo == null) {
            mensaje = MSG_SELECCIONAR;
            return false;
        }
        if (numero < 1 || numero > niveles.size() || !niveles.get(numero - 1).puedeIniciarse()) {
            mensaje = MSG_NIVEL_BLOQUEADO;
            return false;
        }
        nivelActual = niveles.get(numero - 1);
        gestorMisiones.registrarReceptor(TipoRecompensa.DESBLOQUEO_ZONA, nivelActual);
        nivelActual.reubicar(personajeActivo);
        enPausa = false;
        movimientosPendientes.clear();
        mensaje = "";
        return true;
    }

    /** rfmn11 / CU-MUN-011 y RN-33: el nivel se restablece y el jugador vuelve al inicio. */
    public void reiniciarNivel() {
        if (nivelActual == null) {
            mensaje = MSG_SIN_NIVEL;
            return;
        }
        nivelActual.reiniciar();
        nivelActual.reubicar(personajeActivo);
        movimientosPendientes.clear();
        mensaje = "";
    }

    public void pausar() {
        enPausa = true;
    }

    public void reanudar() {
        enPausa = false;
    }

    // ---------------------------------------------------------------- bucle

    /**
     * Pedido del jugador ya traducido por {@link Jugador}. Los movimientos se
     * guardan y se aplican en {@link #actualizar(float)}, que es donde se conoce
     * el delta (tiempo del fotograma).
     */
    public void ejecutarAccion(AccionJugador accion) {
        if (accion == AccionJugador.PAUSAR) {
            enPausa = !enPausa;
            return;
        }
        if (enPausa || personajeActivo == null || nivelActual == null) {
            return;
        }
        if (accion.esMovimiento()) {
            movimientosPendientes.add(accion.direccion());
        } else if (accion == AccionJugador.SALTAR) {
            personajeActivo.saltar();
        } else if (accion.ranuraHabilidad() > 0) {
            personajeActivo.usarHabilidad(accion.ranuraHabilidad());
        }
        // INTERACTUAR, ATACAR, USAR_OBJETO y DESCARTAR_OBJETO necesitan el
        // escenario en curso y el inventario del personaje: pendientes de los
        // pedidos a Mundo, Personajes e Inventario (ver REPORTE de M0).
        // PLEGAR_MISIONES, ABRIR_AYUDA y ABRIR_HISTORIAL los atiende la pantalla.
    }

    /** Llamado por la pantalla una vez por fotograma. En pausa no avanza nada. */
    public void actualizar(float delta) {
        if (enPausa || personajeActivo == null || nivelActual == null) {
            return;
        }
        for (Direccion direccion : movimientosPendientes) {
            personajeActivo.mover(direccion, delta);
        }
        movimientosPendientes.clear();
        personajeActivo.actualizarRecarga(delta);
        // SistemaCombate.actualizar(delta, personaje, escenario) necesita el
        // escenario en curso del nivel: pendiente del pedido a Mundo.
    }

    // ---------------------------------------------------------------- eventos

    @Override
    public void alRecibirEvento(EventoJuego evento) {
        if (nivelActual == null) {
            return;
        }
        if (evento.coincideCon(TipoEvento.PERSONAJE_DERROTADO, null)) {
            procesarDerrota();
        } else if (evento.coincideCon(TipoEvento.JEFE_DERROTADO, null)) {
            procesarPosibleVictoria();
        }
    }

    /** rfmn8 y rfmn10 (RN-41): mostrar "Derrota" y reaparecer en el inicio del nivel. */
    private void procesarDerrota() {
        mensaje = MSG_DERROTA;
        nivelActual.reubicar(personajeActivo);
        movimientosPendientes.clear();
    }

    /**
     * rfmn5, rfmn9 y RN-42. Juego no compara el id del jefe: Nivel conoce a su
     * jefeFinal y responde si la condición de victoria se cumple (pedir acciones).
     */
    private void procesarPosibleVictoria() {
        if (!nivelActual.evaluarVictoria()) {
            return;
        }
        nivelActual.completar();
        int siguiente = niveles.indexOf(nivelActual) + 1;
        if (siguiente < niveles.size()) {
            niveles.get(siguiente).desbloquear();
        }
        mensaje = MSG_VICTORIA;
    }

    /** Texto que la pantalla debe mostrar ("" si no hay). */
    public String consultarMensaje() {
        return mensaje;
    }

    public boolean estaEnPausa() {
        return enPausa;
    }
}
