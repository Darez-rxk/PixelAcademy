package pixelacademy.combate;

import com.badlogic.gdx.math.Vector2;

/**
 * Base común de todo lo que pelea: Personaje (módulo 1), Enemigo y Jefe.
 *
 * Decisiones de diseño:
 * - Plantilla (Template Method): recibirAtaque aplica la defensa y delega en
 *   recibirDanio; cuando la salud llega a 0 se llama una sola vez a
 *   alSerDerrotado, que cada subclase implementa (RN-24: la derrota del
 *   personaje la declara Personajes, no Combate).
 * - Los atributos son privados: las subclases solo cambian el estado mediante
 *   los métodos protegidos (punto de integración 1).
 * - Abierto/cerrado: Personaje cambia calcularAtaque (arma, RN-22) y Jefe cambia
 *   recibirDanio (fases, RN-30) sin tocar esta clase.
 */
public abstract class Combatiente {
    /** Tolerancia para comparar tiempos en segundos. */
    static final float EPSILON = 1e-4f;

    private int saludActual;
    private int saludMaxima;
    private int ataqueBase;
    private int defensa;
    private Vector2 posicion;
    private EstadoVital estado;
    private float recargaAtaque;
    private float tiempoRestanteAtaque;

    /**
     * Constructor que deben usar las subclases.
     *
     * @param saludMaxima   salud máxima y actual inicial (mayor que 0)
     * @param ataqueBase    ataque base (RN-01: 10 para el personaje; Anexo D.1 para enemigos)
     * @param defensa       defensa (mayor o igual a 0)
     * @param posicion      posición inicial en píxeles (se copia)
     * @param recargaAtaque tiempo de recarga del ataque básico en segundos (RN-25: 0,40 s)
     */
    protected Combatiente(int saludMaxima, int ataqueBase, int defensa, Vector2 posicion, float recargaAtaque) {
        if (saludMaxima <= 0) throw new IllegalArgumentException("saludMaxima debe ser mayor que 0");
        if (ataqueBase < 0 || defensa < 0) throw new IllegalArgumentException("ataque y defensa no pueden ser negativos");
        if (recargaAtaque < 0f) throw new IllegalArgumentException("recargaAtaque no puede ser negativa");
        this.saludMaxima = saludMaxima;
        this.saludActual = saludMaxima;
        this.ataqueBase = ataqueBase;
        this.defensa = defensa;
        this.posicion = posicion == null ? new Vector2() : new Vector2(posicion);
        this.estado = EstadoVital.ACTIVO;
        this.recargaAtaque = recargaAtaque;
        this.tiempoRestanteAtaque = 0f;
    }

    /**
     * Constructor de transición: solo existe para que el esqueleto actual de
     * Personaje siga compilando (su constructor llama a super() implícito).
     * Contrato v4: Personaje llama a super(100, 10, 5, puntoInicio, 0.40f); cuando M0 integre
     * esa versión de Personaje, este constructor se borra.
     */
    @Deprecated
    protected Combatiente() {
        this(1, 0, 0, new Vector2(), 0f);
    }

    // ---------------------------------------------------------------- ataque

    /** Ataque básico contra un objetivo: respeta la recarga (rfhc12) y el estado vital. */
    public void atacar(Combatiente objetivo) {
        if (objetivo == null || objetivo == this || !puedeAtacar() || objetivo.estaDerrotado()) return;
        golpear(objetivo);
        iniciarRecarga();
    }

    /** Aplica un ataque bruto: daño = máx(1, ataque - defensa) (RN-22, RN-23). */
    public void recibirAtaque(int ataque) {
        if (estaDerrotado()) return;
        recibirDanio(Math.max(1, ataque - defensa));
    }

    /** Descuenta daño neto sin bajar de 0; al llegar a 0 llama una sola vez a alSerDerrotado. */
    public void recibirDanio(int danio) {
        if (estaDerrotado() || danio <= 0) return;
        saludActual = Math.max(0, saludActual - danio);
        if (saludActual == 0) {
            estado = EstadoVital.DERROTADO;
            alSerDerrotado();
        }
    }

    /**
     * Daño como fracción de la salud máxima (obstáculos peligrosos, RN-08).
     * @param porcentaje fracción entre 0 y 1 (0.15 = 15 %)
     */
    public void recibirDanioPorcentual(float porcentaje) {
        if (porcentaje <= 0f) return;
        float fraccion = Math.min(1f, porcentaje);
        recibirDanio(Math.max(1, Math.round(saludMaxima * fraccion)));
    }

    public boolean estaDerrotado() {
        return estado == EstadoVital.DERROTADO;
    }

    public boolean puedeAtacar() {
        return !estaDerrotado() && tiempoRestanteAtaque <= 0f;
    }

    public float distanciaA(Combatiente otro) {
        return posicion.dst(otro.posicion);
    }

    /** True si este combatiente está a "alcance" píxeles o menos de la posición (contrato v4, pedido P2 de M2). */
    public boolean estaEnRango(Vector2 posicion, float alcance) {
        return posicion != null && this.posicion.dst(posicion) <= alcance;
    }

    public void actualizarRecarga(float delta) {
        if (delta <= 0f) return;
        tiempoRestanteAtaque -= delta;
        if (tiempoRestanteAtaque < EPSILON) tiempoRestanteAtaque = 0f; // evita restos de redondeo de float
    }

    // ------------------------------------------------- métodos para subclases

    protected abstract void alSerDerrotado();

    /** Ataque bruto antes de la defensa del objetivo. Personaje le suma el arma (RN-22). */
    protected int calcularAtaque() {
        return ataqueBase;
    }

    /** Recupera salud: requiere estar activo y bajo el máximo; nunca supera el máximo (RN-02). */
    protected boolean curar(int cantidad) {
        if (cantidad <= 0 || estaDerrotado() || saludActual >= saludMaxima) return false;
        saludActual = Math.min(saludMaxima, saludActual + cantidad);
        return true;
    }

    /** Sube la salud máxima (mejora permanente). Los topes los valida EvolucionPersonaje (RN-06). */
    protected void ampliarSaludMaxima(int cantidad) {
        if (cantidad > 0) saludMaxima += cantidad;
    }

    /** Vuelve a estado activo con salud máxima en la posición dada (reaparición, rfen4, rfa9). */
    protected void restablecer(Vector2 posicion) {
        saludActual = saludMaxima;
        estado = EstadoVital.ACTIVO;
        tiempoRestanteAtaque = 0f;
        if (posicion != null) this.posicion.set(posicion);
    }

    /** Mueve la posición en la dirección indicada (se normaliza) la distancia indicada. */
    protected void desplazar(Vector2 direccion, float distancia) {
        if (direccion == null || direccion.isZero() || distancia <= 0f) return;
        Vector2 paso = new Vector2(direccion).nor().scl(distancia);
        posicion.add(paso);
    }

    /** Salud actual / salud máxima, entre 0 y 1 (fases del jefe, RN-30). */
    protected float porcentajeSalud() {
        return (float) saludActual / saludMaxima;
    }

    // ------------------------------------- uso interno del paquete combate

    /** Aplica el ataque de este combatiente sobre otro, sin tocar la recarga. */
    void golpear(Combatiente objetivo) {
        objetivo.recibirAtaque(calcularAtaque());
    }

    /** Arranca la recarga del ataque básico (rfhc12). */
    void iniciarRecarga() {
        iniciarRecarga(recargaAtaque);
    }

    /** Arranca la recarga con otra duración, p. ej. la del arma equipada (Anexo C.3, RN-25). */
    void iniciarRecarga(float segundos) {
        tiempoRestanteAtaque = Math.max(0f, segundos);
    }

    /** Distancia de este combatiente a un punto. */
    float distanciaA(Vector2 punto) {
        return posicion.dst(punto);
    }

    /** Coloca al combatiente exactamente en un punto (fin del retorno del enemigo). */
    void colocarEn(Vector2 punto) {
        posicion.set(punto);
    }

    // ----------------- consultas para pantallas (regla 5 del contrato, rfsc9)

    /** Copia de la posición, para dibujar y para buscar enemigos en rango. */
    public Vector2 getPosicion() {
        return new Vector2(posicion);
    }

    public int getSaludActual() {
        return saludActual;
    }

    public int getSaludMaxima() {
        return saludMaxima;
    }
}
