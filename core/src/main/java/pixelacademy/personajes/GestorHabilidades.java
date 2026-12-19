package pixelacademy.personajes;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.*;
import pixelacademy.inventario.*;
import pixelacademy.misiones.*;
import pixelacademy.mundo.*;
import pixelacademy.nucleo.*;

public class GestorHabilidades implements ReceptorRecompensa {
    private static final int MAX_EQUIPADAS = 3;
    private final List<Habilidad> desbloqueadas = new ArrayList<>();   // asociación 1 a 0..*
    private final Habilidad[] equipadas = new Habilidad[MAX_EQUIPADAS];   // asociación 1 a 0..3

    public void desbloquear(Habilidad habilidad) { /* TODO */ }
    public boolean equipar(Habilidad habilidad, int ranura) { return false; /* TODO */ }
    public boolean activar(int ranura, Personaje personaje) { return false; /* TODO */ }
    public void actualizarRecargas(float delta) { /* TODO */ }
    @Override public boolean recibirRecompensa(Recompensa recompensa) { return false; /* TODO */ }
    private boolean estaDesbloqueada(String nombre) { return false; /* TODO */ }
}
