package pixelacademy.mundo;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.*;
import pixelacademy.inventario.*;
import pixelacademy.misiones.*;
import pixelacademy.nucleo.*;
import pixelacademy.personajes.*;

public class Barricada extends ElementoEscenario implements ReceptorDeObjeto {
    private int golpesRestantes;

    public void recibirGolpe() { /* TODO */ }
    @Override public boolean recibirObjeto(UtilizableEnEscenario objeto) { return false; /* TODO */ }
    @Override public boolean bloqueaPaso(Vector2 posicion) { return false; /* TODO */ }
}
