package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion;

/**
 * Administra las estadísticas acumuladas durante
 * una partida.
 * <p>
 * Conserva la cantidad de cofres abiertos y permite
 * calcular el puntaje a partir de la energía restante
 * y los pasos transcurridos.
 */
public final class Estadisticas {

    private static final int PUNTOS_POR_COFRE = 100;
    private static final int PUNTOS_POR_ENERGIA = 2;
    private static final int PUNTOS_POR_PASO = 1;

    private int cofresAbiertos;

    /** Inicializa las estadísticas de una partida nueva. */
    public Estadisticas() {
        this(0);
    }

    /**
     * Inicializa las estadísticas con una cantidad
     * previamente acumulada de cofres abiertos.
     *
     * @param cofresAbiertos cantidad de cofres abiertos.
     * @throws IllegalArgumentException si la cantidad
     *         es negativa.
     */
    public Estadisticas(int cofresAbiertos) {
        if (cofresAbiertos < 0) {
            throw new IllegalArgumentException(
                    "La cantidad de cofres abiertos no puede ser negativa."
            );
        }

        this.cofresAbiertos = cofresAbiertos;
    }

    /**
     * Registra la apertura de un nuevo cofre.
     */
    public void registrarCofreAbierto() {
        cofresAbiertos++;
    }

    /**
     * @return cantidad acumulada de cofres abiertos.
     */
    public int cofresAbiertos() {
        return cofresAbiertos;
    }

    /**
     * Calcula el puntaje correspondiente al estado
     * actual de la partida.
     *
     * @param energiaRestante energía actual del héroe.
     * @param pasosTranscurridos cantidad de pasos ejecutados.
     * @return puntaje, que puede resultar negativo.
     */
    public int calcularPuntaje(int energiaRestante, int pasosTranscurridos) {
        return cofresAbiertos * PUNTOS_POR_COFRE
                + energiaRestante * PUNTOS_POR_ENERGIA
                - pasosTranscurridos * PUNTOS_POR_PASO;
    }
}
