package pixelacademy.mundo;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.*;
import pixelacademy.inventario.*;
import pixelacademy.misiones.*;
import pixelacademy.nucleo.*;
import pixelacademy.personajes.*;

public interface ReceptorDeObjeto {
    boolean recibirObjeto(UtilizableEnEscenario objeto);
}
