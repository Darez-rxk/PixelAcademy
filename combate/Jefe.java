package pixelacademy.combate;

import java.util.*;
import com.badlogic.gdx.math.Vector2;
import pixelacademy.inventario.*;
import pixelacademy.misiones.*;
import pixelacademy.mundo.*;
import pixelacademy.nucleo.*;
import pixelacademy.personajes.*;

public class Jefe extends Enemigo {
    private int fase;
    private boolean habilitado;
    private static final float UMBRAL_FASE_2 = 0.5f;
    private HabilidadEnemigo definitiva;   // composición 1 a 0..1

    public void habilitar() { /* TODO */ }
    @Override public void recibirDanio(int danio) { /* TODO */ }
    private void cambiarFase() { /* TODO */ }
    @Override protected void alSerDerrotado() { /* TODO */ }
    @Override public void reiniciar() { /* TODO */ }
}
