package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.entrada;

/**
 * Define el mecanismo de recepción de acciones
 * introducidas por el jugador.
 * <p>
 * Desacopla la interpretación de las entradas
 * de la ejecución de las operaciones del juego.
 */
public interface Entrada {

    /**
     * Recibe e interpreta una acción del jugador.
     * <p>
     * Espera hasta recibir una acción válida o hasta
     * que finalice el mecanismo de entrada.
     *
     * @return acción recibida, nunca {@code null}.
     */
    Accion recibirAccion();
}
