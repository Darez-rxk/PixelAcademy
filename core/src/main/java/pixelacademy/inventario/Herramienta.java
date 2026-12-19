package pixelacademy.inventario;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.*;
import pixelacademy.misiones.*;
import pixelacademy.mundo.*;
import pixelacademy.nucleo.*;
import pixelacademy.personajes.*;

public class Herramienta extends Objeto implements UtilizableEnEscenario {
    private String tipoCompatible;

    @Override public boolean esCompatibleCon(String idElemento) { return false; /* TODO */ }
    @Override public boolean seConsumeAlUsar() { return false; /* TODO */ }
}
