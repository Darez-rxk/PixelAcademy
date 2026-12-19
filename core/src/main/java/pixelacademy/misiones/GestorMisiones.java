package pixelacademy.misiones;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.*;
import pixelacademy.inventario.*;
import pixelacademy.mundo.*;
import pixelacademy.nucleo.*;
import pixelacademy.personajes.*;

public class GestorMisiones implements ObservadorEventos {
    private final List<Mision> misiones = new ArrayList<>();   // composición 1..*
    private final List<Logro> logros = new ArrayList<>();   // composición 1 a 0..*
    private final Map<TipoRecompensa, ReceptorRecompensa> receptores = new EnumMap<>(TipoRecompensa.class);   // asociación 1..*

    public void cargarCatalogo(String ruta) { /* TODO */ }
    public void registrarReceptor(TipoRecompensa tipo, ReceptorRecompensa receptor) { /* TODO */ }
    public boolean activarMision(String idMision) { return false; /* TODO */ }
    @Override public void alRecibirEvento(EventoJuego evento) { /* TODO */ }
    public boolean reclamarRecompensas(Mision mision) { return false; /* TODO */ }
}
