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
 * <p>Coordina sus componentes especializados cumpliendo SRP e ISP:</p>
 * <ul>
 *   <li>{@link ControladorMovimiento}: desplazamiento y salto.</li>
 *   <li>{@link GestorEfectos}: carrera veloz y regeneración sostenida.</li>
 *   <li>{@link EstadoVitalPersonaje}: maná, invulnerabilidad y registro de derrota.</li>
 *   <li>{@link GestorHabilidades}, {@link EvolucionPersonaje} e {@link Inventario}.</li>
 * </ul>
 */
public class Personaje extends Combatiente implements Atacante, PortadorInventario, EstadoPersonajeVista {
    static final int SALUD_BASE = 100;
    static final int MANA_BASE = 20;
    static final int ATAQUE_BASE = 10;
    static final int DEFENSA_BASE = 5;
    static final float RECARGA_ATAQUE_BASE = 0.40f;
    static final float ALCANCE_SIN_ARMA = 48f;
    static final float INVULNERABILIDAD_TRAS_IMPACTO = 0.60f;
    static final float VELOCIDAD_BASE = MovimientoPersonaje.VELOCIDAD_BASE;
    static final float DURACION_SALTO = MovimientoPersonaje.DURACION_SALTO;

    private final String nombre;
    private Apariencia apariencia;
    private final BusEventos busEventos;
    private final Inventario inventario;
    private final GestorHabilidades gestorHabilidades;
    private final EvolucionPersonaje evolucionPersonaje;
    private final MovimientoPersonaje movimiento;
    private final GestorEfectos efectos;
    private final EstadoVitalPersonaje estadoVital;

    public Personaje(String nombre, Apariencia apariencia, BusEventos busEventos, CatalogoObjetos catalogo) {
        this(crearInventario(catalogo, busEventos), nombre, apariencia, busEventos);
    }

    private static Inventario crearInventario(CatalogoObjetos catalogo, BusEventos busEventos) {
        return new Inventario(catalogo != null ? catalogo : new CatalogoObjetos(),
                busEventos != null ? busEventos : new BusEventos());
    }

    Personaje(Inventario inventario, String nombre, Apariencia apariencia, BusEventos busEventos) {
        super(SALUD_BASE, ATAQUE_BASE, DEFENSA_BASE, new Vector2(), RECARGA_ATAQUE_BASE);
        this.nombre = nombre;
        this.apariencia = apariencia != null ? apariencia : Apariencia.porDefecto();
        this.busEventos = busEventos;
        this.inventario = inventario;
        this.gestorHabilidades = new GestorHabilidades(busEventos);
        this.evolucionPersonaje = new EvolucionPersonaje();
        this.movimiento = new MovimientoPersonaje(this);
        this.efectos = new GestorEfectos();
        this.estadoVital = new EstadoVitalPersonaje(MANA_BASE);
    }

    public void personalizarApariencia(Apariencia apariencia) {
        if (apariencia != null) {
            this.apariencia = apariencia;
        }
    }

    @Override
    public void recibirDanio(int danio) {
        if (danio <= 0 || estaDerrotado() || estadoVital.estaInvulnerable()) {
            return;
        }
        super.recibirDanio(danio);
        if (!estaDerrotado()) {
            estadoVital.activarInvulnerabilidad(INVULNERABILIDAD_TRAS_IMPACTO);
        }
    }

    @Override
    protected void alSerDerrotado() {
        if (!estadoVital.marcarDerrotaSiNoNotificada()) {
            return;
        }
        cancelarEfectos();
        if (busEventos != null) {
            busEventos.publicar(new EventoJuego(TipoEvento.PERSONAJE_DERROTADO, idEvento()));
        }
    }

    @Override
    protected int calcularAtaque() {
        return inventario.calcularAtaqueConArma(super.calcularAtaque());
    }

    public boolean recuperar(TipoAtributo atributo, int cantidad) {
        if (atributo == null || cantidad <= 0 || !puedeActuar()) {
            return false;
        }
        return atributo == TipoAtributo.SALUD ? curar(cantidad) : estadoVital.recuperarMana(cantidad);
    }

    public boolean aplicarEvolucion(TipoAtributo atributo, int cantidad) {
        if (atributo == null || cantidad <= 0 || !puedeActuar()) {
            return false;
        }
        if (atributo == TipoAtributo.SALUD) {
            if (!evolucionPersonaje.autorizarMejora(TipoAtributo.SALUD, getSaludMaxima() + cantidad)) {
                return false;
            }
            ampliarSaludMaxima(cantidad);
            return true;
        }
        if (!evolucionPersonaje.autorizarMejora(TipoAtributo.MANA, estadoVital.getManaMaximo() + cantidad)) {
            return false;
        }
        estadoVital.ampliarManaMaximo(cantidad);
        return true;
    }

    public boolean consumirMana(int costo) {
        return puedeActuar() && estadoVital.consumirMana(costo);
    }

    public boolean puedeActuar() {
        return !estaDerrotado();
    }

    public void reaparecer(Vector2 puntoInicio) {
        if (!estaDerrotado() || puntoInicio == null) {
            return;
        }
        restablecer(puntoInicio);
        estadoVital.restablecerAlReaparecer();
        cancelarEfectos();
    }

    public boolean usarHabilidad(int ranura) {
        return puedeActuar() && gestorHabilidades.activar(ranura, this);
    }

    public void mover(Direccion direccion, float delta) {
        ubicarEn(calcularSiguientePosicion(direccion, delta));
    }

    public Vector2 calcularSiguientePosicion(Direccion direccion, float delta) {
        Vector2 actual = getPosicion();
        if (!puedeActuar()) {
            return actual;
        }
        return movimiento.calcularSiguientePosicion(actual, direccion, efectos.getMultiplicadorVelocidad(), delta);
    }

    public void ubicarEn(Vector2 posicion) {
        if (posicion == null || !puedeActuar()) {
            return;
        }
        Vector2 diferencia = new Vector2(posicion).sub(getPosicion());
        desplazar(diferencia, diferencia.len());
    }

    public void saltar() {
        if (puedeActuar()) {
            movimiento.saltar();
        }
    }

    public void interactuar(Interactuable elemento) {
        if (elemento != null && puedeActuar()) {
            elemento.interactuar(this);
        }
    }

    @Override
    public void actualizarRecarga(float delta) {
        super.actualizarRecarga(delta);
        if (delta <= 0f) {
            return;
        }
        estadoVital.actualizarInvulnerabilidad(delta);
        movimiento.actualizar(delta);
        int puntosMana = efectos.actualizar(delta);
        if (puedeActuar()) {
            estadoVital.aplicarRegeneracion(puntosMana);
        }
        gestorHabilidades.actualizarRecargas(delta);
    }

    public boolean equiparHabilidad(String idHabilidad, int ranura) {
        return gestorHabilidades.equipar(idHabilidad, ranura);
    }

    public void registrarReceptores(GestorMisiones gestorMisiones) {
        gestorMisiones.registrarReceptor(TipoRecompensa.EXPERIENCIA, evolucionPersonaje);
        gestorMisiones.registrarReceptor(TipoRecompensa.PODER, gestorHabilidades);
        gestorMisiones.registrarReceptor(TipoRecompensa.OBJETO, inventario);
    }

    // ---------- PortadorInventario & Atacante (ISP) ----------

    @Override
    public boolean recibirEntrega(String idEntrega, List<String> idsObjetos) {
        return inventario.recibirEntrega(idEntrega, idsObjetos);
    }

    @Override
    public boolean recogerBotin(Enemigo enemigo) {
        return enemigo != null && enemigo.entregarBotin(inventario);
    }

    @Override
    public boolean estaEnAlcanceDeAtaque(float distancia) {
        return inventario.estaEnAlcanceConArma(distancia, ALCANCE_SIN_ARMA);
    }

    @Override
    public float calcularRecargaDeAtaque() {
        return inventario.calcularRecargaConArma(RECARGA_ATAQUE_BASE);
    }

    @Override
    public void seleccionarObjeto(int indice) {
        inventario.seleccionarSlot(indice);
    }

    @Override
    public boolean usarObjetoSeleccionado(ReceptorDeObjeto receptor) {
        if (!puedeActuar()) {
            return false;
        }
        return receptor == null
                ? inventario.usarSobrePersonaje(this)
                : inventario.usarSobreElemento(this, receptor);
    }

    @Override
    public boolean descartarObjetoSeleccionado() {
        return inventario.descartarSeleccionado();
    }

    @Override
    public void mostrarInventarioEn(VistaInventario vista) {
        inventario.mostrarEn(vista);
    }

    @Override
    public void registrarEstadoDeIngreso() {
        inventario.registrarEstadoDeIngreso();
    }

    @Override
    public void restablecerEstadoDeIngreso() {
        inventario.restablecerEstadoDeIngreso();
    }

    // ---------- EstadoPersonajeVista (ISP) ----------

    @Override
    public String getNombre() {
        return nombre;
    }

    @Override
    public int getManaActual() {
        return estadoVital.getManaActual();
    }

    @Override
    public int getManaMaximo() {
        return estadoVital.getManaMaximo();
    }

    @Override
    public boolean estaEnElAire() {
        return movimiento.estaEnElAire();
    }

    @Override
    public Apariencia getApariencia() {
        return apariencia;
    }

    public int getExperiencia() {
        return evolucionPersonaje.getExperiencia();
    }

    public GestorHabilidades getGestorHabilidades() {
        return gestorHabilidades;
    }

    // ---------- Efectos que piden las habilidades (paquete) ----------

    void saltarEnElAire() {
        movimiento.forzarSaltoEnAire();
    }

    void acelerar(float multiplicador, float duracion, float invulnerabilidad) {
        efectos.activarCarrera(multiplicador, duracion);
        estadoVital.activarInvulnerabilidad(invulnerabilidad);
    }

    void regenerarMana(int manaPorSegundo, float duracion) {
        efectos.activarRegeneracionMana(manaPorSegundo, duracion);
    }

    boolean estaInvulnerable() {
        return estadoVital.estaInvulnerable();
    }

    private String idEvento() {
        return nombre.toLowerCase(Locale.ROOT);
    }

    private void cancelarEfectos() {
        movimiento.reiniciar();
        efectos.cancelar();
    }
}
