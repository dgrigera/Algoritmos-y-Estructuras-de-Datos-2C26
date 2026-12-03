package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.presentador;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.audio.AudioDelJuego;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.vista.VistaBmp;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.vista.VistaGrafica;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.terrenos.Agua;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Ubicacion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Partida;
import ar.uba.fi.cb100.librerias.imagen.JuegoVisual;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Coordina la presentación gráfica de una partida.
 * <p>
 * Delega la representación del mundo y la administración
 * de la ventana en VistaGrafica.
 * <p>
 * Coordina los acontecimientos, el audio y la generación
 * opcional de imágenes BMP.
 * <p>
 * No administra el ciclo de vida del sistema de audio
 * recibido por constructor.
 */
public final class PresentadorGrafico implements Presentador, AutoCloseable {

    private final VistaGrafica vista;
    private final VistaBmp bmp;
    private final AudioDelJuego audio;

    private final List<String> acontecimientosPendientes = new ArrayList<>();

    private Ubicacion ultimaUbicacionSonora;

    /**
     * Construye un presentador sin salida BMP.
     *
     * @param vista representación gráfica del juego.
     * @param audio sistema de reproducción de sonidos.
     */
    public PresentadorGrafico(
            VistaGrafica vista,
            AudioDelJuego audio
    ) {
        this(vista, null, audio);
    }

    /**
     * Construye un presentador con salida BMP opcional.
     *
     * @param vista representación gráfica del juego.
     * @param bmp salida BMP opcional.
     * @param audio sistema de reproducción de sonidos.
     */
    public PresentadorGrafico(
            VistaGrafica vista,
            VistaBmp bmp,
            AudioDelJuego audio
    ) {
        this.vista = Objects.requireNonNull(vista);
        this.bmp = bmp;
        this.audio = Objects.requireNonNull(audio);
    }

    /**
     * Obtiene la ventana gráfica activa.
     * <p>
     * Conserva la compatibilidad con los controladores
     * de entrada y menú existentes.
     */
    public JuegoVisual ventana() {
        return vista.ventana();
    }

    /**
     * Prepara la presentación de una nueva partida.
     * <p>
     * Reinicia los acontecimientos, limpia la salida BMP,
     * prepara la vista y comienza la música.
     *
     * @param partida partida que comenzará a presentarse.
     */
    @Override
    public void mostrarInicio(Partida partida) {
        Objects.requireNonNull(partida);

        acontecimientosPendientes.clear();
        ultimaUbicacionSonora = null;

        if (bmp != null) {
            bmp.limpiarSalida();
        }

        vista.iniciar(partida.planoActual());

        audio.iniciarMusica();
    }

    /**
     * Presenta el estado actual de la partida.
     * <p>
     * Actualiza el audio de movimiento, delega
     * la representación gráfica y muestra los
     * acontecimientos pendientes.
     * <p>
     * Genera una imagen BMP cuando está habilitado.
     *
     * @param partida partida cuyo estado se mostrará.
     */
    @Override
    public void mostrarEstado(Partida partida) {
        Objects.requireNonNull(partida);

        Ubicacion ubicacion = Objects.requireNonNull(
                partida.heroe().obtenerUbicacion()
        );

        actualizarSonidoDeMovimiento(partida, ubicacion);

        Plano plano = partida.planoActual();

        vista.mostrar(plano, partida.heroe());

        vista.actualizarInformacion(
                partida.heroe(),
                partida.paso()
        );

        if (!acontecimientosPendientes.isEmpty()) {
            vista.mostrarMensaje(
                    String.join(" · ", acontecimientosPendientes)
            );

            acontecimientosPendientes.clear();
        }

        if (bmp != null) {
            bmp.mostrarEnPaso(
                    plano,
                    partida.heroe(),
                    partida.paso()
            );
        }
    }

    /** Presenta un mensaje informativo. */
    @Override
    public void mostrarMensaje(String mensaje) {
        vista.mostrarMensaje(
                Objects.requireNonNull(mensaje)
        );
    }

    /**
     * Presenta el resultado definitivo de una partida.
     * <p>
     * Detiene la música y muestra el mensaje final
     * junto con el puntaje obtenido.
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

        audio.detenerMusica();

        mostrarMensaje(
                mensaje + " | Puntaje final: " + partida.puntaje()
        );
    }

    /**
     * Registra un acontecimiento para mostrarlo
     * en la próxima actualización gráfica.
     * <p>
     * Reproduce provisionalmente el sonido de tesoro
     * cuando reconoce la apertura de un cofre.
     */
    @Override
    public void registrarAcontecimiento(String acontecimiento) {
        Objects.requireNonNull(acontecimiento);

        acontecimientosPendientes.add(acontecimiento);

        if (acontecimiento.startsWith("¡Cofre abierto!")) {
            audio.reproducirTesoro();
        }
    }

    /**
     * Detecta desplazamientos del héroe y reproduce
     * el efecto sonoro correspondiente a la celda.
     * <p>
     * No reproduce sonido para la primera ubicación
     * registrada ni cuando el héroe permanece inmóvil.
     */
    private void actualizarSonidoDeMovimiento(Partida partida, Ubicacion ubicacion) {

        if (ultimaUbicacionSonora != null
                && !ultimaUbicacionSonora.equals(ubicacion)) {

            Celda celda = partida.heroe().celda();

            if (celda instanceof Agua) {
                audio.reproducirAgua();
            } else {
                audio.reproducirPaso();
            }
        }

        ultimaUbicacionSonora = ubicacion;
    }

    /**
     * Libera definitivamente los recursos gráficos
     * y sonoros del presentador.
     */
    @Override
    public void close() {
        try {
            cerrarSesion();
        } finally {
            audio.close();
        }
    }

    /**
     * Detiene la música y cierra la ventana
     * correspondiente a la sesión actual.
     */
    @Override
    public void cerrarSesion() {
        try {
            audio.detenerMusica();
        } finally {
            vista.close();
        }
    }
}
