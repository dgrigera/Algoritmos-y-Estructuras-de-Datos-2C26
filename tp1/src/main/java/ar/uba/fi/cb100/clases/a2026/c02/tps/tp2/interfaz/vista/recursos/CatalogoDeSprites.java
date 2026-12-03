package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.vista.recursos;

import java.net.URL;

/**
 * Identifica los recursos gráficos utilizados
 * para representar el mundo y sus entidades.
 * <p>
 * Asocia cada tipo de terreno, celda especial
 * o entidad con el nombre de su archivo de imagen.
 * <p>
 * Permite consultar recursos opcionales
 * o exigir la disponibilidad de un sprite.
 */
public enum CatalogoDeSprites {

    PARED("pared.png"),
    PISO("piso.png"),
    AGUA("agua.png"),
    LAVA("lava.png"),

    ENTRADA("entrada.png"),
    SALIDA("salida.png"),
    ESCALERA("escalera.png"),
    PASILLO("pasillo.png"),

    HEROE("heroe.png"),
    MONSTRUO("monstruo.png"),
    COFRE("cofre.png");

    private static final String DIRECTORIO =
            "/mazmorra/sprites/";

    private final String archivo;

    /**
     * Asocia una constante del catálogo
     * con el nombre de su archivo gráfico.
     *
     * @param archivo nombre del archivo de imagen.
     */
    CatalogoDeSprites(String archivo) {
        this.archivo = archivo;
    }

    /**
     * Busca el recurso gráfico asociado a esta constante.
     *
     * @return URL del sprite correspondiente,
     *         o {@code null} si no está disponible.
     */
    public URL recursoOpcional() {
        return CatalogoDeSprites.class.getResource(
                DIRECTORIO + archivo
        );
    }

    /**
     * Obtiene el recurso gráfico obligatorio
     * asociado a esta constante.
     *
     * @return URL del sprite correspondiente.
     * @throws IllegalStateException si el archivo
     *         gráfico no está disponible.
     */
    public URL recurso() {
        URL url = recursoOpcional();

        if (url == null) {
            throw new IllegalStateException(
                    "No se encontró el sprite: " + archivo
            );
        }

        return url;
    }
}
