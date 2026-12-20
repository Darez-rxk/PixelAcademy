package pixelacademy.personajes;

import java.util.List;
import java.util.Locale;

import com.badlogic.gdx.math.Vector2;

import pixelacademy.combate.Combatiente;
import pixelacademy.combate.Enemigo;
import pixelacademy.inventario.CatalogoObjetos;
import pixelacademy.inventario.Inventario;
import pixelacademy.inventario.VistaInventario;
import pixelacademy.misiones.GestorMisiones;
import pixelacademy.misiones.TipoRecompensa;
import pixelacademy.mundo.Interactuable;
import pixelacademy.mundo.ReceptorDeObjeto;
import pixelacademy.nucleo.BusEventos;
import pixelacademy.nucleo.EventoJuego;
import pixelacademy.nucleo.TipoEvento;

/**
 * Personaje del jugador (Módulo 1, rfcp1 a rfep20).
 *
 * Decisiones de diseño:
 * - Hereda de Combatiente (punto 1): la salud, el ataque, la defensa y la posición son de
 *   Combatiente; Personaje solo agrega maná, invulnerabilidad, movimiento y habilidades.
 * - Personajes es el único que declara la derrota (RN-04, RN-24): derrotar publica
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
    /** RN-25: recarga base del ataque básico. */
    static final float RECARGA_ATAQUE_BASE = 0.40f;
    /** Alcance del ataque básico sin arma, acordado con Combate en la v4. */
    static final float ALCANCE_SIN_ARMA = 48f;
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
    private float tiempoEnAire;
    private float tiempoCarrera;
    private float multiplicadorVelocidad = 1f;
    private float tiempoRegeneracion;
    private float regeneracionTranscurrida;
    private int manaPorSegundoRegeneracion;
    private int manaRegenerado;
    private boolean derrotaNotificada;

    /**
     * rfcp1, rfcp4 (contrato v4). El nombre ya llega validado por Juego.validarNombre
     * (3 a 20 caracteres alfanuméricos). Recibe el bus porque publica eventos y el
     * catálogo para crear su Inventario (composición).
     */
    public Personaje(String nombre, Apariencia apariencia, BusEventos busEventos, CatalogoObjetos catalogo) {
        this(crearInventario(catalogo, busEventos), nombre, apariencia, busEventos);
    }

    /**
     * Inventario exige catálogo y bus. Los dobles de prueba de otros módulos crean
     * new Personaje("tester", null, bus, null): con catálogo nulo se usa uno vacío.
     */
    private static Inventario crearInventario(CatalogoObjetos catalogo, BusEventos busEventos) {
        return new Inventario(catalogo != null ? catalogo : new CatalogoObjetos(),
                busEventos != null ? busEventos : new BusEventos());
    }

    /**
     * Para pruebas: permite usar un doble de Inventario. El Inventario va primero para
     * no chocar con el constructor público cuando el último argumento es null.
     */
    Personaje(Inventario inventario, String nombre, Apariencia apariencia, BusEventos busEventos) {
        super(SALUD_BASE, ATAQUE_BASE, DEFENSA_BASE, new Vector2(), RECARGA_ATAQUE_BASE);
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
    public int recibirDanio(int danio) {
        if (danio <= 0 || !verificarVida() || tiempoInvulnerable > 0f) {
            return 0;
        }
        int aplicado = super.recibirDanio(danio);
        if (verificarVida()) {
            tiempoInvulnerable = INVULNERABILIDAD_TRAS_IMPACTO;
        }
        return aplicado;
    }

    /** rfa7, rfa8, CU-PER-008: deshabilita acciones y notifica la derrota una sola vez. */
    @Override
    protected void derrotar() {
        if (derrotaNotificada) {
            return;
        }
        derrotaNotificada = true;
        cancelarEfectos();
        if (busEventos != null) {
            busEventos.publicar(new EventoJuego(TipoEvento.PERSONAJE_DERROTADO, idEvento()));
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
    public boolean recuperar(TipoAtributo atributo, int cantidad) {
        if (atributo == null || cantidad <= 0 || !puedeActuar()) {
            return false;
        }
        if (atributo == TipoAtributo.SALUD) {
            return curar(cantidad) > 0;
        }
        return recuperarMana(cantidad);
    }

    /**
     * rfep16, rfep17, rfep19 (CU-PER-015 a CU-PER-017): mejora permanente del máximo si
     * EvolucionPersonaje la autoriza según el tope. false = Inventario no descuenta.
     */
    public boolean aplicarEvolucion(TipoAtributo atributo, int cantidad) {
        if (atributo == null || cantidad <= 0 || !puedeActuar()) {
            return false;
        }
        if (atributo == TipoAtributo.SALUD) {
            int nuevoMaximo = getSaludMaxima() + cantidad;
            if (!evolucionPersonaje.autorizarMejora(TipoAtributo.SALUD, nuevoMaximo)) {
                return false;
            }
            ampliarSaludMaxima(cantidad);
            return true;
        }
        int nuevoMaximo = manaMaximo + cantidad;
        if (!evolucionPersonaje.autorizarMejora(TipoAtributo.MANA, nuevoMaximo)) {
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
        return verificarVida();
    }

    /**
     * rfa9, CU-PER-009, RN-41: Mundo lo ubica en el punto de inicio tras la derrota;
     * se restablecen salud y maná a sus máximos y se habilitan las acciones. Se conservan
     * mejoras, experiencia, habilidades e inventario. Si no está derrotado, no cambia nada.
     */
    public void reaparecer(Vector2 puntoInicio) {
        if (verificarVida() || puntoInicio == null) {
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

    /**
     * Desplaza al personaje sin validar el escenario. Se conserva para pruebas; en el
     * juego, Juego usa calcularSiguientePosicion + Escenario + ubicarEn (contrato v4).
     */
    public void mover(Direccion direccion, float delta) {
        ubicarEn(calcularSiguientePosicion(direccion, delta));
    }

    /**
     * Movimiento validado (rfmn1, rfmn2): dice dónde quedaría el personaje sin moverlo.
     * Carrera veloz multiplica la velocidad por 1,5. Si no puede actuar, devuelve la
     * posición actual.
     */
    public Vector2 calcularSiguientePosicion(Direccion direccion, float delta) {
        Vector2 actual = getPosicion();
        if (direccion == null || delta <= 0f || !puedeActuar()) {
            return actual;
        }
        float distancia = VELOCIDAD_BASE * multiplicadorVelocidad * delta;
        return actual.add(direccion.sentidoX() * distancia, direccion.sentidoY() * distancia);
    }

    /**
     * Coloca al personaje en una posición sin restablecer salud ni maná (movimiento
     * validado por Juego y PuntoConexion.cruzar). Derrotado no se mueve.
     */
    public void ubicarEn(Vector2 posicion) {
        if (posicion == null || !puedeActuar()) {
            return;
        }
        Vector2 diferencia = new Vector2(posicion).sub(getPosicion());
        desplazar(diferencia, diferencia.len());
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

    /** Punto 9: registra sus receptores EXPERIENCIA, PODER y OBJETO en Misiones. */
    public void registrarReceptores(GestorMisiones gestorMisiones) {
        gestorMisiones.registrarReceptor(TipoRecompensa.EXPERIENCIA, evolucionPersonaje);
        gestorMisiones.registrarReceptor(TipoRecompensa.PODER, gestorHabilidades);
        gestorMisiones.registrarReceptor(TipoRecompensa.OBJETO, inventario);
    }

    // ---------- Delegaciones al Inventario (contrato v4: nadie fuera de Personaje lo toca) ----------

    /** Casillero (punto 6): entrega objetos al inventario del personaje. */
    public boolean recibirEntrega(String idEntrega, List<String> idsObjetos) {
        return inventario.recibirEntrega(idEntrega, idsObjetos);
    }

    /** Botín de un enemigo derrotado (punto 6): el enemigo lo entrega al inventario. */
    public boolean recogerBotin(Enemigo enemigo) {
        return enemigo != null && enemigo.entregarBotin(inventario);
    }

    /**
     * Para Combate (Anexo G.2, pedido de M4 en la v4): ¿un objetivo a esta distancia está
     * al alcance del ataque básico? Con arma equipada manda su alcance; sin arma, 48 px.
     */
    public boolean estaEnAlcanceDeAtaque(float distancia) {
        return inventario.estaEnAlcanceConArma(distancia, ALCANCE_SIN_ARMA);
    }

    /**
     * Para Combate (Anexo C.3, G.2, RN-25): recarga del ataque básico con el arma
     * equipada; sin arma, 0,40 s. Combate la usa al iniciar la recarga tras cada ataque,
     * porque la recarga de Combatiente es privada y fija desde su constructor.
     */
    public float calcularRecargaDeAtaque() {
        return inventario.calcularRecargaConArma(RECARGA_ATAQUE_BASE);
    }

    /** Rueda del mouse o clic sobre el espacio. */
    public void seleccionarObjeto(int indice) {
        inventario.seleccionarSlot(indice);
    }

    /**
     * Tecla Q: sin receptor se usa sobre el personaje (consumibles); con receptor, sobre
     * el elemento del escenario (llaves y herramientas). RN-16: no si no puede actuar.
     */
    public boolean usarObjetoSeleccionado(ReceptorDeObjeto receptor) {
        if (!puedeActuar()) {
            return false;
        }
        return receptor == null
                ? inventario.usarSobrePersonaje(this)
                : inventario.usarSobreElemento(this, receptor);
    }

    /** Tecla X. */
    public boolean descartarObjetoSeleccionado() {
        return inventario.descartarSeleccionado();
    }

    /** HUD del inventario. */
    public void mostrarInventarioEn(VistaInventario vista) {
        inventario.mostrarEn(vista);
    }

    /** Anexo C.5, RN-40: guarda el estado del inventario al entrar a un nivel. */
    public void registrarEstadoDeIngreso() {
        inventario.registrarEstadoDeIngreso();
    }

    /** RN-40: al reiniciar el nivel, vuelve al estado guardado al entrar. */
    public void restablecerEstadoDeIngreso() {
        inventario.restablecerEstadoDeIngreso();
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

    /** Tabla de idReferencia del contrato v4: nombre en minúsculas (Anexo E.1.2). */
    private String idEvento() {
        return nombre.toLowerCase(Locale.ROOT);
    }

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
