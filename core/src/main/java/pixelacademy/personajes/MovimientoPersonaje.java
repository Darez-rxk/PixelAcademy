package pixelacademy.personajes;

import com.badlogic.gdx.math.Vector2;

import pixelacademy.combate.Combatiente;

/**
 * Controla el desplazamiento y el salto del personaje (Módulo 1).
 */
public class MovimientoPersonaje {
    static final float VELOCIDAD_BASE = 150f;
    static final float DURACION_SALTO = 0.5f;

    private final Combatiente duenio;
    private final float velocidadBase;
    private float velocidadActual;
    private final float fuerzaSalto;
    private int saltosMaximos = 1;
    private int saltosRealizados;
    private boolean enSuelo = true;
    private float tiempoEnAire;

    public MovimientoPersonaje(Combatiente duenio) {
        this.duenio = duenio;
        this.velocidadBase = VELOCIDAD_BASE;
        this.velocidadActual = VELOCIDAD_BASE;
        this.fuerzaSalto = DURACION_SALTO;
    }

    public void mover(Direccion direccion, float delta) {
        if (duenio == null || direccion == null || delta <= 0f) {
            return;
        }
        Vector2 siguiente = calcularSiguientePosicion(duenio.getPosicion(), direccion, 1f, delta);
        if (duenio instanceof Personaje) {
            ((Personaje) duenio).ubicarEn(siguiente);
        }
    }

    public Vector2 calcularSiguientePosicion(Vector2 actual, Direccion direccion,
                                             float factorExterno, float delta) {
        if (direccion == null || delta <= 0f) {
            return actual;
        }
        float distancia = velocidadActual * factorExterno * delta;
        return new Vector2(actual).add(direccion.sentidoX() * distancia, direccion.sentidoY() * distancia);
    }

    public boolean saltar() {
        if (!enSuelo && saltosRealizados >= saltosMaximos) {
            return false;
        }
        enSuelo = false;
        saltosRealizados++;
        tiempoEnAire = fuerzaSalto;
        return true;
    }

    public void forzarSaltoEnAire() {
        enSuelo = false;
        tiempoEnAire = fuerzaSalto;
    }

    public boolean estaEnElAire() {
        return !enSuelo || tiempoEnAire > 0f;
    }

    public void actualizar(float delta) {
        if (delta <= 0f || tiempoEnAire <= 0f) {
            return;
        }
        tiempoEnAire = Habilidad.descontar(tiempoEnAire, delta);
        if (tiempoEnAire == 0f) {
            enSuelo = true;
            saltosRealizados = 0;
        }
    }

    public void modificarVelocidad(float factor) {
        this.velocidadActual = factor > 0f ? velocidadBase * factor : velocidadBase;
    }

    public void configurarSaltos(int maximo) {
        this.saltosMaximos = Math.max(1, maximo);
    }

    public void reiniciar() {
        tiempoEnAire = 0f;
        enSuelo = true;
        saltosRealizados = 0;
        velocidadActual = velocidadBase;
    }
}
