package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.aplicacion;

import java.util.Objects;

/**
 * Identifica las modalidades de interacción
 * disponibles en la aplicación.
 */
public enum ModalidadDeInterfaz {
    CONSOLA,
    GRAFICA;

    private static final String ARGUMENTO_CONSOLA = "--consola";
    private static final String ARGUMENTO_GRAFICA = "--grafica";

    /**
     * Determina la modalidad de interfaz a partir
     * de los argumentos de ejecución.
     * <p>
     * Si no se especifica ninguna modalidad,
     * se utiliza la interfaz de consola.
     *
     * @param argumentos argumentos de ejecución.
     * @return modalidad de interfaz seleccionada.
     * @throws NullPointerException si los argumentos son nulos.
     * @throws IllegalArgumentException si los argumentos
     *         son desconocidos o incompatibles.
     */
    public static ModalidadDeInterfaz desde(String[] argumentos) {
        Objects.requireNonNull(argumentos);

        if (argumentos.length == 0) {
            return GRAFICA;
        }

        if (argumentos.length != 1) {
            throw new IllegalArgumentException(
                    "Debe especificarse una única modalidad de interfaz."
            );
        }

        return switch (argumentos[0]) {
            case ARGUMENTO_CONSOLA -> CONSOLA;
            case ARGUMENTO_GRAFICA -> GRAFICA;

            default -> throw new IllegalArgumentException(
                    "Argumento desconocido: " + argumentos[0]
            );
        };
    }
}
