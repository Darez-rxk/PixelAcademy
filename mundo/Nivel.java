package pixelacademy.mundo;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.*;
import pixelacademy.inventario.*;
import pixelacademy.misiones.*;
import pixelacademy.nucleo.*;
import pixelacademy.personajes.*;

public class Nivel implements ReceptorRecompensa {
    private int numero;
    private String nombre;
    private EstadoNivel estado;
    private Vector2 puntoInicio;
    private final List<Escenario> escenarios = new ArrayList<>();   // composición 1..*
    private Jefe jefeFinal;   // asociación 1 a 1

    public void desbloquear() { /* TODO */ }
    public boolean puedeIniciarse() { return false; /* TODO */ }
    public boolean evaluarVictoria() { return false; /* TODO */ }
    public void completar() { /* TODO */ }
    public void reiniciar() { /* TODO */ }
    public void reubicar(Personaje personaje) { /* TODO */ }
    @Override public boolean recibirRecompensa(Recompensa recompensa) { return false; /* TODO */ }
}
