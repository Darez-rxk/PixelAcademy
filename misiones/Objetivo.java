package pixelacademy.misiones;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.*;
import pixelacademy.inventario.*;
import pixelacademy.mundo.*;
import pixelacademy.nucleo.*;
import pixelacademy.personajes.*;

public class Objetivo {
    private String descripcion;
    private TipoEvento tipoEvento;
    private String idReferencia;
    private int meta;
    private int progreso;

    public void registrarAvance(EventoJuego evento) { /* TODO */ }
    public boolean estaCumplido() { return false; /* TODO */ }
}
