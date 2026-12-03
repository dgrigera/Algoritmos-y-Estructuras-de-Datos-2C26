package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.entrada;

import java.util.Objects;

/**
 * Representa una acción solicitada por el jugador,
 * independientemente de su mecanismo de entrada.
 *
 * @param tipo tipo de acción solicitada.
 * @param objeto identificador del objeto, cuando corresponde.
 */
public record Accion(Tipo tipo, String objeto) {

    /** Identifica las acciones disponibles durante la interacción. */
    public enum Tipo {
        MOVER_ARRIBA,
        MOVER_ABAJO,
        MOVER_IZQUIERDA,
        MOVER_DERECHA,
        ESPERAR,
        INVENTARIO,
        USAR_OBJETO,
        GUARDAR,
        AYUDA,
        PAUSA,
        SALIR
    }

    /**
     * Valida la consistencia de la acción solicitada.
     *
     * @throws NullPointerException si el tipo es nulo.
     * @throws IllegalArgumentException si el argumento
     *         no corresponde al tipo de acción.
     */
    public Accion {
        Objects.requireNonNull(tipo);

        if (tipo == Tipo.USAR_OBJETO) {
            if (objeto == null || objeto.isBlank()) {
                throw new IllegalArgumentException(
                        "La acción requiere un objeto."
                );
            }

            objeto = objeto.strip();
        } else if (objeto != null) {
            throw new IllegalArgumentException(
                    "La acción no admite un objeto."
            );
        }
    }

    /**
     * Construye una acción sin argumentos.
     *
     * @param tipo tipo de acción.
     * @return acción construida.
     */
    public static Accion de(Tipo tipo) {
        return new Accion(tipo, null);
    }

    /**
     * Construye una acción de utilización de objeto.
     *
     * @param objeto identificador del objeto.
     * @return acción construida.
     */
    public static Accion usar(String objeto) {
        return new Accion(Tipo.USAR_OBJETO, objeto);
    }
}
