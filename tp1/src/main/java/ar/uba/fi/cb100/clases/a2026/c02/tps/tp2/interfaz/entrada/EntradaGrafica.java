package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.entrada;

import ar.uba.fi.cb100.librerias.imagen.JuegoVisual;
import ar.uba.fi.cb100.librerias.imagen.Tecla;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * Administra la recepción de acciones del jugador
 * mediante una ventana gráfica.
 * <p>
 * Traduce las teclas recibidas desde {@link JuegoVisual}
 * a acciones independientes de su ejecución.
 * <p>
 * No modifica el modelo ni administra el ciclo de vida
 * de la partida o de la ventana gráfica.
 */
public final class EntradaGrafica implements Entrada {

    private final Supplier<JuegoVisual> proveedorDeVentana;

    /**
     * Construye una entrada vinculada dinámicamente
     * a la ventana gráfica de la partida.
     *
     * @param proveedor proveedor de la ventana actual.
     */
    public EntradaGrafica(Supplier<JuegoVisual> proveedor) {
        this.proveedorDeVentana = Objects.requireNonNull(proveedor);
    }

    /**
     * Recibe e interpreta una acción del jugador.
     * <p>
     * Ignora las teclas sin una acción asignada.
     * Si se cierra la ventana, devuelve una acción de salida.
     *
     * @return acción solicitada por el jugador.
     */
    @Override
    public Accion recibirAccion() {
        JuegoVisual ventana = proveedorDeVentana.get();

        if (ventana == null) {
            return Accion.de(Accion.Tipo.SALIR);
        }

        while (ventana.estaAbierta()) {
            Tecla tecla = ventana.esperarTecla();

            Accion accion = interpretarTecla(tecla);

            if (accion != null) {
                return accion;
            }
        }

        return Accion.de(Accion.Tipo.SALIR);
    }

    /**
     * Traduce una tecla a la acción correspondiente.
     *
     * @param tecla tecla recibida desde la ventana gráfica.
     * @return acción correspondiente, o {@code null}
     *         si la tecla no tiene una acción asignada.
     */
    private Accion interpretarTecla(Tecla tecla) {
        return switch (tecla) {
            case ARRIBA ->
                    Accion.de(Accion.Tipo.MOVER_ARRIBA);

            case ABAJO ->
                    Accion.de(Accion.Tipo.MOVER_ABAJO);

            case IZQUIERDA ->
                    Accion.de(Accion.Tipo.MOVER_IZQUIERDA);

            case DERECHA ->
                    Accion.de(Accion.Tipo.MOVER_DERECHA);

            case ESPACIO ->
                    Accion.de(Accion.Tipo.ESPERAR);

            case ENTER ->
                    Accion.de(Accion.Tipo.INVENTARIO);

            case RETROCESO ->
                    Accion.de(Accion.Tipo.GUARDAR);

            case ESCAPE ->
                    Accion.de(Accion.Tipo.PAUSA);

            case CERRAR ->
                    Accion.de(Accion.Tipo.SALIR);

            default -> null;
        };
    }
}
