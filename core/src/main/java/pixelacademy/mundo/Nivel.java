package pixelacademy.mundo;

import java.util.ArrayList;
import java.util.List;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.Jefe;
import pixelacademy.misiones.Recompensa;
import pixelacademy.misiones.TipoRecompensa;
import pixelacademy.nucleo.ReceptorRecompensa;
import pixelacademy.personajes.Personaje;

/**
 * Nivel del juego (Anexo B.1): un edificio del campus con sus escenarios.
 * Responsabilidad: su estado (bloqueado, desbloqueado, completado), su punto de inicio
 * y su condición de victoria. Juego decide cuándo llamar a cada acción.
 */
public class Nivel implements ReceptorRecompensa {
    static final String NIVEL_BLOQUEADO = "Nivel bloqueado";
    static final String SIN_PUNTO_INICIO = "Punto de inicio no definido";

    private final int numero;
    private final String nombre;
    private EstadoNivel estado;
    private final Vector2 puntoInicio;
    private final List<Escenario> escenarios = new ArrayList<>();   // composición 1..*
    private final Jefe jefeFinal;   // asociación 1 a 1
    private Escenario escenarioActual;
    private String ultimoMensaje = "";

    /**
     * @param escenarios el primero es el escenario donde está el punto de inicio
     * @param puntoInicio puede ser null: entonces reubicar avisa "Punto de inicio no definido"
     */
    public Nivel(int numero, String nombre, EstadoNivel estadoInicial, Vector2 puntoInicio,
                 List<Escenario> escenarios, Jefe jefeFinal) {
        if (escenarios == null || escenarios.isEmpty()) {
            throw new IllegalArgumentException("Un nivel tiene al menos un escenario");
        }
        this.numero = numero;
        this.nombre = nombre;
        this.estado = estadoInicial == null ? EstadoNivel.BLOQUEADO : estadoInicial;
        this.puntoInicio = puntoInicio == null ? null : new Vector2(puntoInicio);
        this.escenarios.addAll(escenarios);
        this.jefeFinal = jefeFinal;
        this.escenarioActual = this.escenarios.get(0);
    }

    /** RN-42: un nivel completado no vuelve a quedar solo desbloqueado. */
    public void desbloquear() {
        if (estado == EstadoNivel.BLOQUEADO) {
            estado = EstadoNivel.DESBLOQUEADO;
        }
    }

    /** rfmn3 y rfmn7. */
    public boolean verificarIngreso() {
        if (estado == EstadoNivel.BLOQUEADO) {
            ultimoMensaje = NIVEL_BLOQUEADO;
            return false;
        }
        ultimoMensaje = "";
        return true;
    }

    /** rfmn5, RN-31: hay victoria cuando el jefe final del nivel está derrotado. */
    public boolean evaluarVictoria() {
        return jefeFinal != null && !jefeFinal.verificarVida();
    }

    /** rfmn9: solo tras una victoria; si ya estaba completado se mantiene. */
    public void completar() {
        if (evaluarVictoria()) {
            estado = EstadoNivel.COMPLETADO;
        }
    }

    /**
     * rfmn11: devuelve barricadas, casilleros, puertas, objetos desplazables y todos
     * los enemigos (incluido el jefe) a su estado inicial (RN-33). El estado del nivel
     * en la lista (desbloqueado o completado) no cambia. El escenario en curso vuelve
     * a ser el inicial (contrato v4).
     */
    public void reiniciar() {
        escenarios.forEach(Escenario::restablecerTodo);
        if (jefeFinal != null) {
            jefeFinal.reiniciarCompleto();
        }
        escenarioActual = escenarios.get(0);
    }

    /**
     * rfmn4 y rfmn10: ubica al personaje en el punto de inicio del nivel y reinicia a
     * los enemigos comunes (RN-33, RN-41). Tras una derrota usa reaparecer, que además
     * restablece sus atributos (rfa9). Al iniciar o reiniciar el nivel usa ubicarEn,
     * que conserva salud y maná (RN-05).
     */
    public void reubicar(Personaje personaje) {
        if (puntoInicio == null) {
            ultimoMensaje = SIN_PUNTO_INICIO;
            return;
        }
        ultimoMensaje = "";
        escenarioActual = escenarios.get(0);
        if (!personaje.verificarVida()) {
            personaje.reaparecer(new Vector2(puntoInicio));
        } else {
            personaje.ubicarEn(new Vector2(puntoInicio));
        }
        escenarios.forEach(Escenario::reiniciarEnemigos);
    }

    /**
     * Punto 9, DESBLOQUEO_ZONA (rfef15): desbloquea el escenario cuyo id trae la
     * recompensa. Devuelve false si no es de ese tipo o el lugar no es de este nivel.
     */
    @Override
    public boolean recibirRecompensa(Recompensa recompensa) {
        if (recompensa == null || recompensa.getTipo() != TipoRecompensa.DESBLOQUEO_ZONA) {
            return false;
        }
        return desbloquearEscenario(recompensa.getIdReferencia());
    }

    /**
     * Juego la llama al recibir ZONA_INGRESADA (contrato v4). Devuelve false si el
     * escenario no pertenece a este nivel.
     */
    public boolean establecerEscenarioActual(String idEscenario) {
        for (Escenario escenario : escenarios) {
            if (escenario.tieneId(idEscenario)) {
                escenarioActual = escenario;
                return true;
            }
        }
        return false;
    }

    // ---------- Uso interno del paquete ----------

    boolean desbloquearEscenario(String idEscenario) {
        for (Escenario escenario : escenarios) {
            if (escenario.tieneId(idEscenario)) {
                escenario.desbloquear();
                return true;
            }
        }
        return false;
    }

    // ---------- Consultas para la pantalla (rfmn6) y Juego ----------

    public int getNumero() {
        return numero;
    }

    public String getNombre() {
        return nombre;
    }

    public EstadoNivel getEstado() {
        return estado;
    }

    public Escenario getEscenarioActual() {
        return escenarioActual;
    }

    public Escenario getEscenarioInicial() {
        return escenarios.get(0);
    }

    public String getUltimoMensaje() {
        return ultimoMensaje;
    }
}
