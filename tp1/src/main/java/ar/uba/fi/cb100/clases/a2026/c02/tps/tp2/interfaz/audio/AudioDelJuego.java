package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.audio;

import ar.uba.fi.cb100.librerias.sonido.ReproductorDeSonido;

import java.net.URL;

/**
 * Administra los recursos de audio utilizados por el juego.
 * <p>
 * Utiliza la biblioteca ReproductorDeSonido
 * para reproducir música y efectos sonoros.
 * <p>
 * Carga los efectos de pasos, agua y tesoros,
 * y configura sus niveles de volumen.
 * <p>
 * Implementa {@link AutoCloseable} para liberar
 * los recursos de reproducción.
 */
public final class AudioDelJuego implements AutoCloseable {

    private static final String DIRECTORIO_AUDIO = "/mazmorra/audio/";

    private final ReproductorDeSonido reproductor;

    /**
     * Inicializa el sistema de audio del juego.
     * <p>
     * Crea el reproductor, carga los efectos sonoros
     * y establece los volúmenes de música y efectos.
     * <p>
     * Si ocurre un error durante la inicialización,
     * cierra el reproductor antes de propagarlo.
     */
    public AudioDelJuego() {
        reproductor = new ReproductorDeSonido();

        try {
            cargarEfecto("paso");
            cargarEfecto("agua");
            cargarEfecto("tesoro");

            reproductor.setVolumenDeEfectos(60);
            reproductor.setVolumenDeMusica(25);
        } catch (RuntimeException e) {
            reproductor.close();
            throw e;
        }
    }

    /**
     * Inicia la reproducción de la música del juego.
     * <p>
     * Comprueba que no exista música reproduciéndose
     * antes de solicitar una nueva reproducción.
     *
     * @throws IllegalStateException si el archivo
     *         de música no está disponible.
     */
    public void iniciarMusica() {
        if (!reproductor.hayMusicaSonando()) {
            reproductor.reproducirMusica(
                    recursoDeAudio("musica.wav")
            );
        }
    }

    /** Detiene la reproducción de la música del juego. */
    public void detenerMusica() {
        reproductor.detenerMusica();
    }

    /**
     * Reproduce el efecto sonoro asociado
     * a un desplazamiento ordinario.
     */
    public void reproducirPaso() {
        reproductor.reproducirEfecto("paso");
    }

    /**
     * Reproduce el efecto sonoro asociado
     * al desplazamiento sobre agua.
     */
    public void reproducirAgua() {
        reproductor.reproducirEfecto("agua");
    }

    /**
     * Reproduce el efecto sonoro asociado
     * a la apertura de un cofre.
     */
    public void reproducirTesoro() {
        reproductor.reproducirEfecto("tesoro");
    }

    /**
     * Carga un efecto sonoro en el reproductor.
     * <p>
     * Obtiene la ruta del archivo WAV correspondiente
     * al nombre recibido y registra el efecto
     * mediante ese mismo identificador.
     *
     * @param nombre identificador del efecto sonoro.
     * @throws IllegalStateException si el archivo
     *         de audio no está disponible.
     */
    private void cargarEfecto(String nombre) {
        reproductor.cargarEfecto(
                nombre,
                recursoDeAudio(nombre + ".wav")
        );
    }

    /** Localiza un recurso de audio dentro del classpath. */
    private static URL recursoDeAudio(String archivo) {
        URL recurso = AudioDelJuego.class.getResource(
                DIRECTORIO_AUDIO + archivo
        );

        if (recurso == null) {
            throw new IllegalStateException(
                    "No se encontró el audio: " + archivo
            );
        }

        return recurso;
    }

    /**
     * Cierra el reproductor de sonido
     * y libera los recursos de audio asociados.
     */
    @Override
    public void close() {
        reproductor.close();
    }
}
