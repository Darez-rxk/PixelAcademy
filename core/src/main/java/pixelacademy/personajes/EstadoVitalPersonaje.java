package pixelacademy.personajes;

/**
 * Encapsula el maná (mediante {@link AtributoVital}), la ventana de invulnerabilidad
 * y el registro único de derrota (SRP).
 */
final class EstadoVitalPersonaje {
    private final int manaBase;
    private AtributoVital mana;
    private float tiempoInvulnerable;
    private boolean derrotaNotificada;

    EstadoVitalPersonaje(int manaBase) {
        this.manaBase = manaBase;
        restablecerBase();
    }

    void restablecerBase() {
        this.mana = new AtributoVital(TipoAtributo.MANA, manaBase);
        this.tiempoInvulnerable = 0f;
        this.derrotaNotificada = false;
    }

    void restablecerAlReaparecer() {
        this.mana.restablecerAlMaximo();
        this.tiempoInvulnerable = 0f;
        this.derrotaNotificada = false;
    }

    boolean consumirMana(int costo) {
        if (costo < 0) {
            return false;
        }
        if (costo == 0) {
            return true;
        }
        if (mana.getValorActual() < costo) {
            return false;
        }
        return mana.consumir(costo) == costo;
    }

    boolean recuperarMana(int cantidad) {
        return mana.recuperar(cantidad) > 0;
    }

    void aplicarRegeneracion(int puntos) {
        mana.recuperar(puntos);
    }

    void ampliarManaMaximo(int cantidad) {
        mana.aumentarMaximo(cantidad);
    }

    void activarInvulnerabilidad(float duracion) {
        tiempoInvulnerable = Math.max(tiempoInvulnerable, duracion);
    }

    boolean estaInvulnerable() {
        return tiempoInvulnerable > 0f;
    }

    void actualizarInvulnerabilidad(float delta) {
        if (delta > 0f) {
            tiempoInvulnerable = Habilidad.descontar(tiempoInvulnerable, delta);
        }
    }

    boolean marcarDerrotaSiNoNotificada() {
        if (derrotaNotificada) {
            return false;
        }
        derrotaNotificada = true;
        return true;
    }

    int getManaActual() {
        return mana.getValorActual();
    }

    int getManaMaximo() {
        return mana.getValorMaximo();
    }
}
