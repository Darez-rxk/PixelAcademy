package pixelacademy.mundo;

/**
 * Tabla del Anexo B.3 y RN-08. Auxiliar interna del paquete: evita escribir los
 * porcentajes a mano al construir los escenarios.
 */
enum TipoObstaculo {
    DERRAME_QUIMICOS(0.15f),
    CABLE_ELECTRICO_EXPUESTO(0.10f),
    VIDRIOS_ROTOS(0.08f),
    TRAMPA(0.07f),
    PINCHOS(0.05f);

    private final float porcentajeDanio;

    TipoObstaculo(float porcentajeDanio) {
        this.porcentajeDanio = porcentajeDanio;
    }

    float porcentajeDanio() {
        return porcentajeDanio;
    }
}
