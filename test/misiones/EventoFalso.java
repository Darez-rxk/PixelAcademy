package pixelacademy.misiones;

import java.util.Objects;
import pixelacademy.nucleo.EventoJuego;
import pixelacademy.nucleo.TipoEvento;

/**
 * Doble de EventoJuego (núcleo aún sin implementar). coincideCon con idReferencia null
 * significa "cualquier entidad", que es lo que se pide a M0 en el reporte.
 */
class EventoFalso extends EventoJuego {
    private final TipoEvento tipo;
    private final String idReferencia;

    EventoFalso(TipoEvento tipo, String idReferencia) {
        super(tipo, idReferencia);
        this.tipo = tipo;
        this.idReferencia = idReferencia;
    }

    @Override
    public boolean coincideCon(TipoEvento otroTipo, String otraReferencia) {
        return tipo == otroTipo && (otraReferencia == null || Objects.equals(idReferencia, otraReferencia));
    }
}
