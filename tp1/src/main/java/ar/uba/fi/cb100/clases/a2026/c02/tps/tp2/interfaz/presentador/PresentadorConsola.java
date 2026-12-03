package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.presentador;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.vista.VistaBmp;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.vista.VistaConsola;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Partida;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Coordina la presentación de una partida por consola.
 * <p>
 * Muestra mensajes de inicio, acontecimientos,
 * información de ubicación y resultados finales.
 * <p>
 * Delega la representación textual del plano
 * en {@link VistaConsola} y permite generar
 * imágenes mediante una {@link VistaBmp} opcional.
 * <p>
 * Mantiene un registro de acontecimientos pendientes
 * y controla la generación de imágenes según
 * el avance de los pasos de la partida.
 */
public final class PresentadorConsola implements Presentador {

    private final VistaConsola consola;
    private final VistaBmp bmp;

    private Partida ultimaPartida;
    private int ultimoPasoMostrado;

    private final List<String> acontecimientosPendientes = new ArrayList<>();

    /**
     * Construye un presentador para consola.
     * <p>
     * Conserva la vista textual obligatoria
     * y una vista BMP opcional para generar imágenes.
     *
     * @param consola vista utilizada para mostrar los planos.
     * @param bmp vista opcional para generar imágenes BMP.
     * @throws NullPointerException si la vista de consola es nula.
     */
    public PresentadorConsola(VistaConsola consola, VistaBmp bmp) {
        this.consola = Objects.requireNonNull(consola);
        this.bmp = bmp;
    }

    /**
     * Presenta el inicio de una partida.
     * <p>
     * Reinicia el seguimiento de la partida anterior,
     * elimina los acontecimientos pendientes
     * y prepara la salida de imágenes BMP.
     * <p>
     * Imprime el título del juego, su objetivo
     * y los controles disponibles.
     *
     * @param partida partida que comenzará a presentarse.
     * @throws NullPointerException si la partida es nula.
     */
    @Override
    public void mostrarInicio(Partida partida) {
        Objects.requireNonNull(partida);

        prepararNuevaPartida();
        acontecimientosPendientes.clear();

        System.out.println("""

            ===============================
               LA FUGA DE LA MAZMORRA
            ===============================
            Encontrá la salida antes de
            quedarte sin energía.

            CONTROLES
            W/A/S/D       Mover
            E             Esperar
            I             Inventario
            USAR OBJETO   Usar un objeto
            G             Guardar partida
            H             Ayuda
            Q             Salir de la aplicación
            """);
    }

    /**
     * Presenta el resultado final de una partida.
     * <p>
     * Imprime un mensaje de victoria o derrota
     * y la puntuación final obtenida.
     *
     * @param partida partida finalizada.
     * @throws NullPointerException si la partida es nula.
     * @throws IllegalArgumentException si la partida
     *         todavía no ha terminado.
     */
    @Override
    public void mostrarFinal(Partida partida) {
        Objects.requireNonNull(partida);

        if (!partida.terminada()) {
            throw new IllegalArgumentException(
                    "La partida todavía no ha terminado."
            );
        }

        String mensaje = partida.ganada()
                ? "¡ESCAPASTE DE LA MAZMORRA!"
                : "FIN DE LA PARTIDA";

        System.out.printf(
                "%n%s%nPuntaje final: %d%n",
                mensaje,
                partida.puntaje()
        );
    }

    /**
     * Presenta el estado actual de una partida.
     * <p>
     * Muestra los acontecimientos pendientes
     * y el número de paso actual.
     * <p>
     * Delega la representación del plano y del héroe
     * en la vista de consola.
     * <p>
     * Si existe una vista BMP, genera una imagen
     * cuando el paso actual supera el último
     * paso representado de la misma partida.
     *
     * @param partida partida cuyo estado se mostrará.
     * @throws NullPointerException si la partida es nula.
     */
    @Override
    public void mostrarEstado(Partida partida) {
        Objects.requireNonNull(partida);

        int paso = partida.paso();

        System.out.println();

        if (!acontecimientosPendientes.isEmpty()) {
            for (String acontecimiento : acontecimientosPendientes) {
                System.out.println("• " + acontecimiento);
            }

            System.out.println();
            acontecimientosPendientes.clear();
        }

        System.out.printf("Paso %d%n", paso);

        Plano plano = partida.planoActual();

        consola.mostrar(plano, partida.heroe());

        if (partida != ultimaPartida) {
            ultimaPartida = partida;
            ultimoPasoMostrado = -1;
        }

        if (bmp != null && paso > ultimoPasoMostrado) {
            bmp.mostrarEnPaso(plano, partida.heroe(), paso);
            ultimoPasoMostrado = paso;
        }
    }

    /**
     * Imprime un mensaje informativo en la consola.
     *
     * @param mensaje mensaje que se mostrará.
     * @throws NullPointerException si el mensaje es nulo.
     */
    @Override
    public void mostrarMensaje(String mensaje) {
        System.out.println(
                Objects.requireNonNull(mensaje)
        );
    }

    /**
     * Registra un acontecimiento pendiente de presentación.
     * <p>
     * Conserva el mensaje hasta la siguiente actualización
     * del estado de la partida, cuando se imprimirá
     * junto con los demás acontecimientos pendientes.
     *
     * @param acontecimiento mensaje que se registrará.
     * @throws NullPointerException si el acontecimiento es nulo.
     */
    @Override
    public void registrarAcontecimiento(String acontecimiento) {
        acontecimientosPendientes.add(
                Objects.requireNonNull(acontecimiento)
        );
    }

    /**
     * Reinicia el seguimiento visual de una partida.
     * <p>
     * Si existe una vista BMP, solicita la limpieza
     * de sus archivos de salida anteriores.
     * <p>
     * Descarta la referencia a la última partida
     * y reinicia el contador del último paso representado.
     */
    private void prepararNuevaPartida() {
        if (bmp != null) {
            bmp.limpiarSalida();
        }

        ultimaPartida = null;
        ultimoPasoMostrado = -1;
    }
}
