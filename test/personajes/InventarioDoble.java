package pixelacademy.personajes;

import pixelacademy.inventario.Inventario;

/** Doble de Inventario (Módulo 3): simula un arma equipada con un bono fijo. */
class InventarioDoble extends Inventario {
    private final int bonoArma;
    private int ultimoAtaqueBaseRecibido = -1;

    InventarioDoble(int bonoArma) {
        this.bonoArma = bonoArma;
    }

    @Override
    public int calcularAtaqueConArma(int ataqueBase) {
        ultimoAtaqueBaseRecibido = ataqueBase;
        return ataqueBase + bonoArma;
    }

    int ultimoAtaqueBaseRecibido() {
        return ultimoAtaqueBaseRecibido;
    }
}
