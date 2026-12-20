package pixelacademy.mundo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.Enemigo;
import pixelacademy.combate.Jefe;
import pixelacademy.personajes.Personaje;

/**
 * Lugar de un nivel (patio, aula, laboratorio...). Responsabilidad única: saber qué
 * hay dentro de sus límites y coordinar a sus elementos (Anexos B.1 y B.3).
 *
 * Los enemigos los crea Combate y se entregan ya construidos (punto 3, propuesta):
 * Escenario solo los contiene, los busca por rango y los reinicia (RN-27, RN-33).
 */
public class Escenario {
    private static final int MAX_ENEMIGOS_COMUNES = 8;   // RN-27
    private static final int MAX_JEFES = 1;              // RN-27

    private final String id;
    private final String nombre;
    private final float ancho;
    private final float alto;
    private boolean desbloqueado;
    private final List<ElementoEscenario> elementos = new ArrayList<>();   // composición 1 a 0..*
    private final List<PuntoConexion> puntosConexion = new ArrayList<>();   // composición 1 a 0..*
    private final List<Enemigo> enemigos = new ArrayList<>();   // composición 1 a 0..9

    public Escenario(String id, String nombre, float ancho, float alto, boolean desbloqueado,
                     List<ElementoEscenario> elementos, List<Enemigo> enemigos) {
        if (id == null || id.isBlank() || ancho <= 0 || alto <= 0) {
            throw new IllegalArgumentException("Escenario con id o tamaño inválido");
        }
        this.id = id;
        this.nombre = nombre;
        this.ancho = ancho;
        this.alto = alto;
        this.desbloqueado = desbloqueado;
        if (elementos != null) {
            elementos.forEach(this::agregarElemento);
        }
        if (enemigos != null) {
            validarCapacidad(enemigos);
            this.enemigos.addAll(enemigos);
        }
    }

    /** rfmn1: el jugador no sale de los límites jugables. */
    public boolean verificarDentroDeLimites(Vector2 posicion) {
        return posicion != null
                && posicion.x >= 0 && posicion.x <= ancho
                && posicion.y >= 0 && posicion.y <= alto;
    }

    /** rfmn2: hay un muro, puerta cerrada, barricada u otro elemento sólido en esa posición. */
    public boolean verificarObstaculoSolido(Vector2 posicion) {
        for (ElementoEscenario elemento : elementos) {
            if (elemento.bloqueaPaso(posicion)) {
                return true;
            }
        }
        return false;
    }

    /** Elemento más cercano dentro del radio de interacción, o null si no hay ninguno. */
    public ElementoEscenario buscarElementoCercano(Vector2 posicion) {
        ElementoEscenario masCercano = null;
        float menorDistancia = Float.MAX_VALUE;
        for (ElementoEscenario elemento : elementos) {
            if (elemento.verificarCercania(posicion)) {
                float distancia = elemento.distanciaA(posicion);
                if (distancia < menorDistancia) {
                    menorDistancia = distancia;
                    masCercano = elemento;
                }
            }
        }
        return masCercano;
    }

    /**
     * Punto 4: enemigos no derrotados a una distancia menor o igual al alcance.
     * Usa Combatiente.estaEnRango (pedido P2 aprobado en el contrato v4). Nunca devuelve null.
     */
    public List<Enemigo> buscarEnemigosEnRango(Vector2 posicion, float alcance) {
        if (posicion == null) {
            return List.of();
        }
        List<Enemigo> enRango = new ArrayList<>();
        for (Enemigo enemigo : enemigos) {
            if (enemigo.verificarVida() && enemigo.estaEnRango(posicion, alcance)) {
                enRango.add(enemigo);
            }
        }
        return enRango;
    }

    /**
     * RN-33 y RN-41 (tras una derrota): los enemigos comunes vuelven a su posición
     * inicial; un jefe ya derrotado sigue derrotado.
     */
    public void reiniciarEnemigos() {
        for (Enemigo enemigo : enemigos) {
            if (enemigo instanceof Jefe && !enemigo.verificarVida()) {
                continue;
            }
            enemigo.reiniciar();
        }
    }

    /** rfef15: lo usa Nivel al recibir una recompensa DESBLOQUEO_ZONA. */
    public void desbloquear() {
        desbloqueado = true;
    }

    // ---------- Acciones adicionales propuestas a M0 (ver reporte) ----------

    /**
     * rfeic19 y rfeic20: avisa a los elementos colisionables que el jugador intenta
     * pasar de {@code desde} a {@code hasta}. Se llama antes de comprobar
     * verificarObstaculoSolido, para que un objeto desplazable pueda apartarse.
     */
    public void aplicarColisiones(Personaje personaje, Vector2 desde, Vector2 hasta) {
        if (desde == null || hasta == null) {
            return;
        }
        Vector2 desplazamiento = new Vector2(hasta).sub(desde);
        for (ElementoEscenario elemento : List.copyOf(elementos)) {
            if (elemento instanceof Colisionable colisionable && elemento.contiene(hasta)) {
                if (elemento instanceof ObjetoDesplazable desplazable) {
                    desplazable.prepararEmpuje(desplazamiento);
                }
                colisionable.alColisionar(personaje);
            }
        }
    }

    /** rfef13: punto de conexión que el jugador tiene al alcance, o null. */
    public PuntoConexion buscarPuntoConexionCercano(Vector2 posicion) {
        for (PuntoConexion punto : puntosConexion) {
            if (punto.verificarCercania(posicion)) {
                return punto;
            }
        }
        return null;
    }

    // ---------- Uso interno del paquete ----------

    void agregarPuntoConexion(PuntoConexion punto) {
        punto.vincularOrigen(this);
        puntosConexion.add(punto);
    }

    boolean estaDesbloqueado() {
        return desbloqueado;
    }

    boolean tieneId(String otroId) {
        return id.equals(otroId);
    }

    /** rfef14: la condición de acceso se cumple si el elemento indicado ya permite el paso. */
    boolean elementoPermitePaso(String idElemento) {
        for (ElementoEscenario elemento : elementos) {
            if (elemento.getId().equals(idElemento)) {
                return elemento.permitePaso();
            }
        }
        return false;
    }

    /** CU-MUN-019: destino dentro de los límites y sin otro elemento sólido encima. */
    boolean puedeOcupar(ElementoEscenario movido, Vector2 destino) {
        boolean dentro = destino.x >= 0 && destino.y >= 0
                && destino.x + movido.getAncho() <= ancho
                && destino.y + movido.getAlto() <= alto;
        if (!dentro) {
            return false;
        }
        for (ElementoEscenario otro : elementos) {
            if (otro != movido && otro.esSolido() && !otro.permitePaso()
                    && otro.seSuperponeCon(destino, movido.getAncho(), movido.getAlto())) {
                return false;
            }
        }
        return true;
    }

    /** rfmn11: reinicio manual completo, incluidos jefes y elementos (RN-33). */
    void restablecerTodo() {
        elementos.forEach(ElementoEscenario::restablecer);
        enemigos.forEach(Enemigo::reiniciar);
        // Los lugares desbloqueados por misiones siguen desbloqueados: la recompensa
        // se entrega una sola vez (RN-14).
    }

    private void agregarElemento(ElementoEscenario elemento) {
        if (elemento instanceof ObjetoDesplazable desplazable) {
            desplazable.vincularCon(this);
        }
        elementos.add(elemento);
    }

    private static void validarCapacidad(List<Enemigo> enemigos) {
        long jefes = enemigos.stream().filter(e -> e instanceof Jefe).count();
        long comunes = enemigos.size() - jefes;
        if (jefes > MAX_JEFES || comunes > MAX_ENEMIGOS_COMUNES) {
            throw new IllegalArgumentException(
                    "RN-27: máximo 8 enemigos comunes y 1 jefe por escenario");
        }
    }

    // ---------- Consultas para la pantalla ----------

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public float getAncho() {
        return ancho;
    }

    public float getAlto() {
        return alto;
    }

    public List<ElementoEscenario> getElementos() {
        return Collections.unmodifiableList(elementos);
    }

    public List<PuntoConexion> getPuntosConexion() {
        return Collections.unmodifiableList(puntosConexion);
    }

    public List<Enemigo> getEnemigos() {
        return Collections.unmodifiableList(enemigos);
    }
}
