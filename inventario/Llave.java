package pixelacademy.inventario;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.*;
import pixelacademy.misiones.*;
import pixelacademy.mundo.*;
import pixelacademy.nucleo.*;
import pixelacademy.personajes.*;

public class Llave extends Objeto implements UtilizableEnEscenario {
    private String idPuerta;
    private boolean seConsume;

    @Override public boolean esCompatibleCon(String idElemento) { return false; /* TODO */ }
    @Override public boolean seConsumeAlUsar() { return false; /* TODO */ }
}
