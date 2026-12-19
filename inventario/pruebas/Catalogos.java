package pixelacademy.inventario;

/** Carga el catálogo real del Anexo C.2 para las pruebas. */
final class Catalogos {
    static final String RUTA = "catalogo_objetos.properties";

    private Catalogos() {
    }

    static CatalogoObjetos real() {
        CatalogoObjetos catalogo = new CatalogoObjetos();
        catalogo.cargar(RUTA);
        return catalogo;
    }
}
