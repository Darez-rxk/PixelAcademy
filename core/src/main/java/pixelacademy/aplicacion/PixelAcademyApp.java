package pixelacademy.aplicacion;

import com.badlogic.gdx.Game;

import pixelacademy.prototipo.PantallaPrototipo;

/**
 * Punto de entrada de LibGDX (Módulo 0). "Game" es la clase de LibGDX que
 * maneja pantallas: create() se ejecuta una vez al abrir la ventana y luego
 * LibGDX llama al render() de la pantalla activa en cada fotograma.
 *
 * <p>Hoy abre el prototipo MVP. Cuando los módulos estén listos, aquí se
 * ensambla Juego (bus, niveles, combate, misiones...) y se abre la pantalla
 * de creación de personaje (Módulo 1).</p>
 */
public class PixelAcademyApp extends Game {
    public static final String TITULO = "Pixel Academy";

    @Override
    public void create() {
        setScreen(new PantallaPrototipo());
    }

    @Override
    public void dispose() {
        if (getScreen() != null) {
            getScreen().dispose();
        }
    }
}
