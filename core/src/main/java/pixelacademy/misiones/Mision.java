package pixelacademy.misiones;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.*;
import pixelacademy.inventario.*;
import pixelacademy.mundo.*;
import pixelacademy.nucleo.*;
import pixelacademy.personajes.*;

public class Mision {
    private String id;
    private String titulo;
    private String descripcion;
    private boolean obligatoria;
    private EstadoMision estado;
    private final List<Objetivo> objetivos = new ArrayList<>();   // composición 1..*
    private final List<Mision> prerrequisitos = new ArrayList<>();   // asociación 0..* a 0..*
    private final List<Recompensa> recompensas = new ArrayList<>();   // asociación 1 a 0..*

    public boolean puedeActivarse() { return false; /* TODO */ }
    public boolean activar() { return false; /* TODO */ }
    public void registrarEvento(EventoJuego evento) { /* TODO */ }
    public boolean estaCompleta() { return false; /* TODO */ }
    public void marcarReclamada() { /* TODO */ }
}
