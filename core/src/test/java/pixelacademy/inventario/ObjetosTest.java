package pixelacademy.inventario;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import pixelacademy.personajes.AtributoVital;

class ObjetosTest {
    private final CatalogoObjetos catalogo = Catalogos.real();

    @Test
    void consumibleDeRecuperacionPideRecuperar() {
        PersonajeFalso personaje = new PersonajeFalso();
        Consumible bebida = (Consumible) catalogo.crearObjeto("bebida_energetica");
        assertTrue(bebida.aplicarA(personaje));
        assertEquals("recuperar", personaje.ultimaLlamada);
        assertEquals(AtributoVital.SALUD, personaje.ultimoAtributo);
        assertEquals(20, personaje.ultimaCantidad);
    }

    @Test
    void consumibleDevuelveFalseSiPersonajeRechaza() {
        PersonajeFalso personaje = new PersonajeFalso();
        personaje.aceptaEfecto = false;
        assertFalse(((Consumible) catalogo.crearObjeto("cafe_politico")).aplicarA(personaje));
    }

    @Test
    void consumibleDeEvolucionPideAplicarEvolucion() {
        PersonajeFalso personaje = new PersonajeFalso();
        Consumible esencia = (Consumible) catalogo.crearObjeto("esencia_mana");
        assertInstanceOf(ConsumibleEvolucion.class, esencia);
        assertTrue(esencia.aplicarA(personaje));
        assertEquals("aplicarEvolucion", personaje.ultimaLlamada);
        assertEquals(AtributoVital.MANA, personaje.ultimoAtributo);
        assertEquals(5, personaje.ultimaCantidad);
    }

    @Test
    void consumibleDeEvolucionTambienSeApila() {
        Objeto tonico = catalogo.crearObjeto("tonico_vitalidad");
        assertTrue(tonico.puedeApilarseCon(catalogo.crearObjeto("tonico_vitalidad"), 9));
        assertFalse(tonico.puedeApilarseCon(catalogo.crearObjeto("tonico_vitalidad"), 10));
    }

    @Test
    void armaSumaBonoYUsaSuAlcanceYRecarga() {
        Arma manual = (Arma) catalogo.crearObjeto("manual_algoritmos");
        assertEquals(22, manual.calcularAtaque(10));
        assertTrue(manual.estaEnAlcance(60f));
        assertFalse(manual.estaEnAlcance(61f));
        assertEquals(0.5f, manual.calcularRecarga(0.4f), 1e-6);

        Arma laser = (Arma) catalogo.crearObjeto("herramienta_laser");
        assertEquals(32, laser.calcularAtaque(10));
        assertTrue(laser.estaEnAlcance(180f));
        assertEquals(0.8f, laser.calcularRecarga(0.4f), 1e-6);
    }

    @Test
    void herramientaEsCompatibleConBarricadasYNoSeConsume() {
        Herramienta herramienta = (Herramienta) catalogo.crearObjeto("herramienta_laboratorio");
        assertTrue(herramienta.esCompatibleCon("barricada"));
        assertTrue(herramienta.esCompatibleCon("barricada_lab_01"));
        assertFalse(herramienta.esCompatibleCon("puerta_nivel_2"));
        assertFalse(herramienta.esCompatibleCon(null));
        assertFalse(herramienta.seConsumeAlUsar());
    }

    @Test
    void llaveDeNivelAbreSuPuertaSeConservaYEsEsencial() {
        Llave llave = (Llave) catalogo.crearObjeto("llave_mecanica");
        assertTrue(llave.esCompatibleCon("puerta_nivel_2"));
        assertFalse(llave.esCompatibleCon("puerta_nivel_3"));
        assertFalse(llave.seConsumeAlUsar());
        assertFalse(llave.puedeDescartarse());
    }

    @Test
    void objetosNoEsencialesSePuedenDescartar() {
        assertTrue(catalogo.crearObjeto("bebida_energetica").puedeDescartarse());
        assertTrue(catalogo.crearObjeto("manual_algoritmos").puedeDescartarse());
        assertFalse(catalogo.crearObjeto("sello_excelencia_epn").puedeDescartarse());
    }
}
