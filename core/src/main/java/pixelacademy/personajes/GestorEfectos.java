package pixelacademy.personajes;

/**
 * Gestiona los efectos temporales de habilidades sobre el personaje:
 * carrera veloz y regeneración sostenida de maná (SRP).
 */
final class GestorEfectos {
    private float tiempoCarrera;
    private float multiplicadorVelocidad = 1f;
    private float tiempoRegeneracion;
    private float regeneracionTranscurrida;
    private int manaPorSegundoRegeneracion;
    private int manaRegenerado;

    void activarCarrera(float multiplicador, float duracion) {
        this.multiplicadorVelocidad = multiplicador;
        this.tiempoCarrera = duracion;
    }

    void activarRegeneracionMana(int manaPorSegundo, float duracion) {
        this.manaPorSegundoRegeneracion = manaPorSegundo;
        this.tiempoRegeneracion = duracion;
        this.regeneracionTranscurrida = 0f;
        this.manaRegenerado = 0;
    }

    float getMultiplicadorVelocidad() {
        return multiplicadorVelocidad;
    }

    /**
     * Avanza los temporizadores activos y devuelve los puntos enteros de maná
     * generados en este fotograma.
     */
    int actualizar(float delta) {
        if (delta <= 0f) {
            return 0;
        }
        actualizarCarrera(delta);
        return actualizarRegeneracion(delta);
    }

    void cancelar() {
        tiempoCarrera = 0f;
        multiplicadorVelocidad = 1f;
        tiempoRegeneracion = 0f;
        regeneracionTranscurrida = 0f;
        manaPorSegundoRegeneracion = 0;
        manaRegenerado = 0;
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
    private int actualizarRegeneracion(float delta) {
        if (tiempoRegeneracion <= 0f) {
            return 0;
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
            return puntos;
        }
        return 0;
    }
}
