package pixelacademy.misiones;

import pixelacademy.mundo.Nivel;

/** Doble de Nivel (Mundo): solo responde si puede iniciarse y si su jefe ya fue derrotado. */
class NivelFalso extends Nivel {
    private final boolean desbloqueado;
    private final boolean victoria;

    NivelFalso(boolean desbloqueado, boolean victoria) {
        this.desbloqueado = desbloqueado;
        this.victoria = victoria;
    }

    @Override
    public boolean puedeIniciarse() {
        return desbloqueado;
    }

    @Override
    public boolean evaluarVictoria() {
        return victoria;
    }
}
