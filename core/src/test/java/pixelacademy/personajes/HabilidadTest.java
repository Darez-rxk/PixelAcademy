package pixelacademy.personajes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Habilidad: validación, costo y recarga (rfh14, rfh15, Anexo A.3)")
class HabilidadTest {
    private Personaje personaje;

    @BeforeEach
    void crear() {
        personaje = new Personaje("Lia", null, new BusEventosEspia(), new InventarioDoble(0));
    }

    @Test
    void alEjecutarseDescuentaSuCostoYEntraEnRecarga() {
        Habilidad doble = new DobleSalto();
        assertTrue(doble.ejecutar(personaje));
        assertEquals(16, personaje.getManaActual());
        assertFalse(doble.estaDisponible());
        assertFalse(doble.ejecutar(personaje), "Habilidad en recarga");
        assertEquals(16, personaje.getManaActual());
    }

    @Test
    void vuelveAEstarDisponibleAlTerminarLaRecarga() {
        Habilidad carrera = new CarreraVeloz();
        carrera.ejecutar(personaje);
        carrera.actualizarRecarga(4.9f);
        assertFalse(carrera.estaDisponible());
        carrera.actualizarRecarga(0.1f);
        assertTrue(carrera.estaDisponible());
    }

    @Test
    void sinManaSuficienteNoAplicaEfectoNiEntraEnRecarga() {
        personaje.consumirMana(15);   // quedan 5
        Habilidad carrera = new CarreraVeloz();
        assertFalse(carrera.ejecutar(personaje), "Maná insuficiente para ejecutar la habilidad");
        assertEquals(5, personaje.getManaActual());
        assertTrue(carrera.estaDisponible());
        assertFalse(personaje.estaInvulnerable(), "no se aplicó el efecto");
    }

    @Test
    void losCostosSonLosDelAnexoA3() {
        new RegeneracionMana().ejecutar(personaje);
        assertEquals(18, personaje.getManaActual());
        new CarreraVeloz().ejecutar(personaje);
        assertEquals(12, personaje.getManaActual());
        new DobleSalto().ejecutar(personaje);
        assertEquals(8, personaje.getManaActual());
    }

    @Test
    void lasRecargasSonLasDelAnexoA3() {
        Habilidad regeneracion = new RegeneracionMana();
        regeneracion.ejecutar(personaje);
        regeneracion.actualizarRecarga(14.9f);
        assertFalse(regeneracion.estaDisponible());
        regeneracion.actualizarRecarga(0.1f);
        assertTrue(regeneracion.estaDisponible());
    }
}
