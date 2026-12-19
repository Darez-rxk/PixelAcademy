package pixelacademy.nucleo;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.combate.*;
import pixelacademy.inventario.*;
import pixelacademy.misiones.*;
import pixelacademy.mundo.*;
import pixelacademy.personajes.*;

public interface ReceptorRecompensa {
    boolean recibirRecompensa(Recompensa recompensa);
}
