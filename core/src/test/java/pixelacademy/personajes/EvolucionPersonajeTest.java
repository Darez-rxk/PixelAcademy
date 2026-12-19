package pixelacademy.personajes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pixelacademy.misiones.Recompensa;
import pixelacademy.misiones.TipoRecompensa;

@DisplayName("EvolucionPersonaje (rfep16 a rfep20, Anexo A.4)")
class EvolucionPersonajeTest {
    private EvolucionPersonaje evolucion;

    @BeforeEach
    void crear() {
        evolucion = new EvolucionPersonaje();
    }

    @Test
    void autorizaHastaElTopeYRechazaPorEncima() {
        assertTrue(evolucion.autorizarMejora(AtributoVital.SALUD, 200));
        assertFalse(evolucion.autorizarMejora(AtributoVital.SALUD, 220));
        assertTrue(evolucion.autorizarMejora(AtributoVital.MANA, 50));
        assertFalse(evolucion.autorizarMejora(AtributoVital.MANA, 55));
    }

    @Test
    void cuentaSoloLasMejorasAplicadas() {
        evolucion.autorizarMejora(AtributoVital.SALUD, 120);
        evolucion.autorizarMejora(AtributoVital.MANA, 25);
        evolucion.autorizarMejora(AtributoVital.MANA, 55);
        assertEquals(2, evolucion.getMejorasAplicadas());
    }

    @Test
    void acumulaExperienciaDeLasRecompensas() {
        assertTrue(evolucion.recibirRecompensa(new Recompensa("r1", TipoRecompensa.EXPERIENCIA, "", 150)));
        assertTrue(evolucion.recibirRecompensa(new Recompensa("r2", TipoRecompensa.EXPERIENCIA, "", 9999)));
        assertEquals(10149, evolucion.getExperiencia());
    }

    @Test
    void rechazaCantidadesFueraDeRangoYOtrosTipos() {
        assertFalse(evolucion.recibirRecompensa(new Recompensa("r1", TipoRecompensa.EXPERIENCIA, "", 0)));
        assertFalse(evolucion.recibirRecompensa(new Recompensa("r2", TipoRecompensa.EXPERIENCIA, "", 10000)));
        assertFalse(evolucion.recibirRecompensa(new Recompensa("r3", TipoRecompensa.PODER, "doble_salto", 1)));
        assertFalse(evolucion.recibirRecompensa(null));
        assertEquals(0, evolucion.getExperiencia());
    }

    @Test
    void ganarExperienciaIgnoraPuntosNoPositivos() {
        evolucion.ganarExperiencia(-5);
        evolucion.ganarExperiencia(0);
        assertEquals(0, evolucion.getExperiencia());
    }
}
