package pixelacademy.misiones;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.*;
import pixelacademy.inventario.*;
import pixelacademy.mundo.*;
import pixelacademy.nucleo.*;
import pixelacademy.personajes.*;

public class Logro {
    private String id;
    private String nombre;
    private TipoEvento tipoEvento;
    private int meta;
    private int progreso;
    private boolean desbloqueado;
    private Recompensa recompensa;   // asociación 1 a 0..1

    public boolean evaluar(EventoJuego evento) { return false; /* TODO */ }
}
