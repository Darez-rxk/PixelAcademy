package pixelacademy.personajes;

import com.badlogic.gdx.math.Vector2;

import pixelacademy.combate.Combatiente;
import pixelacademy.inventario.Inventario;
import pixelacademy.misiones.GestorMisiones;
import pixelacademy.misiones.TipoRecompensa;
import pixelacademy.mundo.Interactuable;
import pixelacademy.nucleo.BusEventos;
import pixelacademy.nucleo.EventoJuego;
import pixelacademy.nucleo.TipoEvento;

/**
 * Personaje del jugador (Módulo 1, rfcp1 a rfep20).
 *
 * Decisiones de diseño:
 * - Hereda de Combatiente (punto 1): la salud, el ataque, la defensa y la posición son de
 *   Combatiente; Personaje solo agrega maná, invulnerabilidad, movimiento y habilidades.
 * - Personajes es el único que declara la derrota (RN-04, RN-24): alSerDerrotado publica
 *   PERSONAJE_DERROTADO en el bus una sola vez.
 * - Delegación (SRP): las habilidades las gestiona GestorHabilidades, los topes y la
 *   experiencia EvolucionPersonaje, y el arma el Inventario (punto 2).
 * - Pedir acciones, no datos: Inventario no lee la salud; llama a recuperar o
 *   aplicarEvolucion y Personaje responde true o false.
 */
public class Personaje extends Combatiente {
    // Valores base del Anexo A.2 (rfcp4, RN-01).
    static final int SALUD_BASE = 100;
    static final int MANA_BASE = 20;
    static final int ATAQUE_BASE = 10;
    static final int DEFENSA_BASE = 5;
    /** RN-25: ventana de invulnerabilidad tras un impacto válido. */
    static final float INVULNERABILIDAD_TRAS_IMPACTO = 0.60f;
    /** PROVISIONAL (no está en el ERS): velocidad de desplazamiento en píxeles por segundo. */
    static final float VELOCIDAD_BASE = 150f;
    /** PROVISIONAL (no está en el ERS): segundos que dura un salto. */
    static final float DURACION_SALTO = 0.5f;

    private final String nombre;
    private int manaActual;
    private int manaMaximo;
    private float tiempoInvulnerable;
    private Apariencia apariencia;                          // composición 1 a 1
    private final GestorHabilidades gestorHabilidades;      // composición 1 a 1
    private final Inventario inventario;                    // composición 1 a 1
    private final EvolucionPersonaje evolucionPersonaje;    // composición 1 a 1
    private final BusEventos busEventos;

    // Estado interno de movimiento y de efectos sostenidos de habilidades.
    private int saludMaximaActual;
    private float tiempoEnAire;
    private float tiempoCarrera;
    private float multiplicadorVelocidad = 1f;
    private float tiempoRegeneracion;
    private float regeneracionTranscurrida;
    private int manaPorSegundoRegeneracion;
    private int manaRegenerado;
    private boolean derrotaNotificada;

    /**
     * rfcp1, rfcp4. El nombre ya llega validado por Juego.validarNombre (3 a 20
     * caracteres alfanuméricos). Recibe el bus porque publica eventos (contrato: "Las
     * clases que publican reciben el BusEventos por constructor").
     */
    public Personaje(String nombre, Apariencia apariencia, BusEventos busEventos) {
        this(nombre, apariencia, busEventos, new Inventario());
    }

    /** Para pruebas: permite usar un doble de Inventario. */
    Personaje(String nombre, Apariencia apariencia, BusEventos busEventos, Inventario inventario) {
        super(SALUD_BASE, ATAQUE_BASE, DEFENSA_BASE, new Vector2());
        this.nombre = nombre;
        this.apariencia = apariencia != null ? apariencia : Apariencia.porDefecto();
        this.busEventos = busEventos;
        this.inventario = inventario;
        this.gestorHabilidades = new GestorHabilidades(busEventos);
        this.evolucionPersonaje = new EvolucionPersonaje();
        inicializarAtributosBase();
    }

    /**
     * CU-PER-004: salud 100 y ataque 10 y defensa 5 los fija el constructor de Combatiente;
     * aquí se fijan el maná (20/20) y el estado interno, con las acciones habilitadas.
     */
    private void inicializarAtributosBase() {
        manaMaximo = MANA_BASE;
        manaActual = MANA_BASE;
        saludMaximaActual = SALUD_BASE;
        tiempoInvulnerable = 0f;
        cancelarEfectos();
        derrotaNotificada = false;
    }

    /** rfcp2: los rasgos no seleccionados ya vienen por defecto desde Apariencia. */
    public void personalizarApariencia(Apariencia apariencia) {
        if (apariencia != null) {
            this.apariencia = apariencia;
        }
    }

    /**
     * rfa5, CU-PER-005: Combate (RN-23) y los obstáculos (RN-08) envían el daño neto.
     * Durante la invulnerabilidad (RN-25) o si ya está derrotado, el daño se ignora.
     */
    @Override
    public void recibirDanio(int danio) {
        if (danio <= 0 || estaDerrotado() || tiempoInvulnerable > 0f) {
            return;
        }
        super.recibirDanio(danio);
        if (!estaDerrotado()) {
            tiempoInvulnerable = INVULNERABILIDAD_TRAS_IMPACTO;
        }
    }

    /** rfa7, rfa8, CU-PER-008: deshabilita acciones y notifica la derrota una sola vez. */
    @Override
    protected void alSerDerrotado() {
        if (derrotaNotificada) {
            return;
        }
        derrotaNotificada = true;
        cancelarEfectos();
        if (busEventos != null) {
            busEventos.publicar(new EventoJuego(TipoEvento.PERSONAJE_DERROTADO, nombre));
        }
    }

    /** Punto 2 y RN-22: ataque base más el bono del arma equipada, calculado por Inventario. */
    @Override
    protected int calcularAtaque() {
        return inventario.calcularAtaqueConArma(super.calcularAtaque());
    }

    /**
     * rfa6 y rfa10 (CU-PER-006, CU-PER-010): recupera sin superar el máximo.
     * Devuelve true solo si el efecto se aplicó, para que Inventario descuente el consumible.
     */
    public boolean recuperar(AtributoVital atributo, int cantidad) {
        if (atributo == null || cantidad <= 0 || !puedeActuar()) {
            return false;
        }
        if (atributo == AtributoVital.SALUD) {
            return curar(cantidad);
        }
        return recuperarMana(cantidad);
    }

    /**
     * rfep16, rfep17, rfep19 (CU-PER-015 a CU-PER-017): mejora permanente del máximo si
     * EvolucionPersonaje la autoriza según el tope. false = Inventario no descuenta.
     */
    public boolean aplicarEvolucion(AtributoVital atributo, int cantidad) {
        if (atributo == null || cantidad <= 0 || !puedeActuar()) {
            return false;
        }
        if (atributo == AtributoVital.SALUD) {
            int nuevoMaximo = saludMaximaActual + cantidad;
            if (!evolucionPersonaje.autorizarMejora(AtributoVital.SALUD, nuevoMaximo)) {
                return false;
            }
            ampliarSaludMaxima(cantidad);
            saludMaximaActual = nuevoMaximo;
            return true;
        }
        int nuevoMaximo = manaMaximo + cantidad;
        if (!evolucionPersonaje.autorizarMejora(AtributoVital.MANA, nuevoMaximo)) {
            return false;
        }
        manaMaximo = nuevoMaximo;
        return true;
    }

    /** rfh15, CU-PER-014: descuenta solo si las acciones están habilitadas y alcanza el maná. */
    public boolean consumirMana(int costo) {
        if (costo < 0 || !puedeActuar() || manaActual < costo) {
            return false;
        }
        manaActual -= costo;
        return true;
    }

    /** rfa7: las acciones están habilitadas mientras el personaje no esté derrotado. */
    public boolean puedeActuar() {
        return !estaDerrotado();
    }

    /**
     * rfa9, CU-PER-009, RN-41: Mundo lo ubica en el punto de inicio tras la derrota;
     * se restablecen salud y maná a sus máximos y se habilitan las acciones. Se conservan
     * mejoras, experiencia, habilidades e inventario. Si no está derrotado, no cambia nada.
     */
    public void reaparecer(Vector2 puntoInicio) {
        if (!estaDerrotado() || puntoInicio == null) {
            return;
        }
        restablecer(puntoInicio);
        manaActual = manaMaximo;
        tiempoInvulnerable = 0f;
        cancelarEfectos();
        derrotaNotificada = false;
    }

    /** rfh14: el jugador activa la habilidad de la ranura 1, 2 o 3. */
    public boolean usarHabilidad(int ranura) {
        if (!puedeActuar()) {
            return false;
        }
        return gestorHabilidades.activar(ranura, this);
    }

    /** Desplaza al personaje según su velocidad; Carrera veloz la multiplica por 1,5. */
    public void mover(Direccion direccion, float delta) {
        if (direccion == null || delta <= 0f || !puedeActuar()) {
            return;
        }
        Vector2 sentido = new Vector2(direccion.sentidoX(), direccion.sentidoY());
        desplazar(sentido, VELOCIDAD_BASE * multiplicadorVelocidad * delta);
    }

    /** Barra espaciadora: salta si está en el suelo. El salto adicional lo da DobleSalto. */
    public void saltar() {
        if (puedeActuar() && !estaEnElAire()) {
            tiempoEnAire = DURACION_SALTO;
        }
    }

    /** Tecla E: pide al elemento cercano que reaccione (puerta, casillero, NPC...). */
    public void interactuar(Interactuable elemento) {
        if (elemento != null && puedeActuar()) {
            elemento.interactuar(this);
        }
    }

    /**
     * Avance del tiempo de juego: recarga del ataque (Combatiente), invulnerabilidad,
     * salto, efectos de habilidades y recargas de habilidades.
     */
    @Override
    public void actualizarRecarga(float delta) {
        super.actualizarRecarga(delta);
        if (delta <= 0f) {
            return;
        }
        tiempoInvulnerable = Habilidad.descontar(tiempoInvulnerable, delta);
        tiempoEnAire = Habilidad.descontar(tiempoEnAire, delta);
        actualizarCarrera(delta);
        actualizarRegeneracion(delta);
        gestorHabilidades.actualizarRecargas(delta);
    }

    // ---------- Acciones nuevas que piden otros módulos (ver reporte de integración) ----------

    /** CU-PER-012: el jugador equipa una habilidad desbloqueada en una ranura. */
    public boolean equiparHabilidad(String idHabilidad, int ranura) {
        return gestorHabilidades.equipar(idHabilidad, ranura);
    }

    /** Punto 9: registra a sus dos receptores (EXPERIENCIA y PODER) en Misiones. */
    public void registrarReceptores(GestorMisiones gestorMisiones) {
        gestorMisiones.registrarReceptor(TipoRecompensa.EXPERIENCIA, evolucionPersonaje);
        gestorMisiones.registrarReceptor(TipoRecompensa.PODER, gestorHabilidades);
    }

    /** Para Juego.seleccionarPersonaje (rfcp3): pedir una acción en vez de leer el nombre. */
    public boolean tieneNombre(String otroNombre) {
        return nombre.equals(otroNombre);
    }

    // ---------- Consultas para pantallas y HUD (regla 5 del contrato) ----------

    public String getNombre() {
        return nombre;
    }

    public int getManaActual() {
        return manaActual;
    }

    public int getManaMaximo() {
        return manaMaximo;
    }

    public boolean estaEnElAire() {
        return tiempoEnAire > 0f;
    }

    // ---------- Efectos que piden las habilidades (solo dentro del paquete) ----------

    /** DobleSalto: un salto adicional estando en el aire; en el suelo es un salto normal. */
    void saltarEnElAire() {
        tiempoEnAire = DURACION_SALTO;
    }

    /** CarreraVeloz: multiplica la velocidad y da invulnerabilidad breve (RN-29). */
    void acelerar(float multiplicador, float duracion, float invulnerabilidad) {
        multiplicadorVelocidad = multiplicador;
        tiempoCarrera = duracion;
        tiempoInvulnerable = Math.max(tiempoInvulnerable, invulnerabilidad);
    }

    /** RegeneracionMana: maná por segundo durante la duración, sin superar el máximo. */
    void regenerarMana(int manaPorSegundo, float duracion) {
        manaPorSegundoRegeneracion = manaPorSegundo;
        tiempoRegeneracion = duracion;
        regeneracionTranscurrida = 0f;
        manaRegenerado = 0;
    }

    /** Usado por pruebas y por el doble de Mundo para saber si está invulnerable. */
    boolean estaInvulnerable() {
        return tiempoInvulnerable > 0f;
    }

    // ---------- Privados ----------

    private boolean recuperarMana(int cantidad) {
        if (manaActual >= manaMaximo) {
            return false;
        }
        manaActual = Math.min(manaMaximo, manaActual + cantidad);
        return true;
    }

    private void actualizarCarrera(float delta) {
        if (tiempoCarrera <= 0f) {
            return;
        }
        tiempoCarrera = Habilidad.descontar(tiempoCarrera, delta);
        if (tiempoCarrera == 0f) {
            multiplicadorVelocidad = 1f;
        }
    }

    /** Entrega maná en puntos enteros según el tiempo transcurrido (2/s durante 5 s = 10). */
    private void actualizarRegeneracion(float delta) {
        if (tiempoRegeneracion <= 0f) {
            return;
        }
        float paso = Math.min(delta, tiempoRegeneracion);
        tiempoRegeneracion = Habilidad.descontar(tiempoRegeneracion, paso);
        regeneracionTranscurrida += paso;
        int total = Math.round(manaPorSegundoRegeneracion * (regeneracionTranscurrida + tiempoRegeneracion));
        int objetivo = tiempoRegeneracion <= 0f
                ? total
                : Math.min(total, (int) Math.floor(manaPorSegundoRegeneracion * regeneracionTranscurrida + 1e-3));
        int puntos = objetivo - manaRegenerado;
        if (puntos > 0) {
            manaRegenerado = objetivo;
            if (puedeActuar()) {
                manaActual = Math.min(manaMaximo, manaActual + puntos);
            }
        }
    }

    private void cancelarEfectos() {
        tiempoEnAire = 0f;
        tiempoCarrera = 0f;
        multiplicadorVelocidad = 1f;
        tiempoRegeneracion = 0f;
        manaRegenerado = 0;
    }
}
