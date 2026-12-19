package pixelacademy.combate;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.inventario.*;
import pixelacademy.misiones.*;
import pixelacademy.mundo.*;
import pixelacademy.nucleo.*;
import pixelacademy.personajes.*;

public class SistemaCombate implements ObservadorEventos, ReceptorRecompensa {
    private boolean hostilidadSuspendida;
    private final List<Jefe> jefes = new ArrayList<>();   // asociación 1 a 0..3

    public void actualizar(float delta, Personaje personaje, Escenario escenario) { /* TODO */ }
    public void procesarAtaquePersonaje(Personaje personaje, Escenario escenario) { /* TODO */ }
    public void suspenderHostilidad() { /* TODO */ }
    @Override public void alRecibirEvento(EventoJuego evento) { /* TODO */ }
    @Override public boolean recibirRecompensa(Recompensa recompensa) { return false; /* TODO */ }
}
