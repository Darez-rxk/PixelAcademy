package pixelacademy.mundo;

import com.badlogic.gdx.math.Vector2;
import pixelacademy.inventario.UtilizableEnEscenario;
import pixelacademy.nucleo.BusEventos;
import pixelacademy.nucleo.EventoJuego;
import pixelacademy.nucleo.TipoEvento;

/**
 * Barricada (Anexo B.3, rfeic21, RN-09, RN-28). Se rompe al tercer golpe del ataque
 * básico (SistemaCombate llama a recibirGolpe, punto 4) o de una vez con
 * herramienta_laboratorio (Inventario llama a recibirObjeto, punto 5).
 * Al romperse publica DESAFIO_SALA_SUPERADO una sola vez, con el id de la barricada.
 */
public class Barricada extends ElementoEscenario implements ReceptorDeObjeto {
    private static final int GOLPES_PARA_ROMPER = 3;

    private final BusEventos busEventos;
    private int golpesRestantes = GOLPES_PARA_ROMPER;

    public Barricada(String id, Vector2 posicion, float ancho, float alto, BusEventos busEventos) {
        super(id, posicion, ancho, alto, true);
        if (busEventos == null) {
            throw new IllegalArgumentException("La barricada necesita el bus de eventos");
        }
        this.busEventos = busEventos;
    }

    public void recibirGolpe() {
        if (estaRota()) {
            return;
        }
        golpesRestantes--;
        if (golpesRestantes == 0) {
            alRomperse();
        }
    }

    /** Punto 5: devuelve true solo si la barricada se rompió con este objeto. */
    @Override
    public boolean recibirObjeto(UtilizableEnEscenario objeto) {
        if (estaRota() || objeto == null || !objeto.verificarCompatibilidad(getId())) {
            return false;
        }
        golpesRestantes = 0;
        alRomperse();
        return true;
    }

    @Override
    public boolean bloqueaPaso(Vector2 posicion) {
        return !estaRota() && super.bloqueaPaso(posicion);
    }

    @Override
    boolean permitePaso() {
        return estaRota();
    }

    @Override
    void restablecerEstado() {
        golpesRestantes = GOLPES_PARA_ROMPER;
    }

    private boolean estaRota() {
        return golpesRestantes == 0;
    }

    private void alRomperse() {
        busEventos.publicar(new EventoJuego(TipoEvento.DESAFIO_SALA_SUPERADO, getId()));
    }
}
