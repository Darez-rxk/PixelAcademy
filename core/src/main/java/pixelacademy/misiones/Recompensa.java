package pixelacademy.misiones;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.*;
import pixelacademy.inventario.*;
import pixelacademy.mundo.*;
import pixelacademy.nucleo.*;
import pixelacademy.personajes.*;

public class Recompensa {
    private String id;
    private TipoRecompensa tipo;
    private String idReferencia;
    private int cantidad;
    private boolean entregada;

    public boolean entregarA(ReceptorRecompensa receptor) { return false; /* TODO */ }
}
