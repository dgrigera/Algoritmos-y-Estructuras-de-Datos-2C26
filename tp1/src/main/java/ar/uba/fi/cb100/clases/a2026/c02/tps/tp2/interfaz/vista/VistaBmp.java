package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.vista;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Entrada;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Salida;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.conexiones.Escalera;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.conexiones.Pasillo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.terrenos.Agua;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.terrenos.Lava;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.terrenos.Pared;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.terrenos.Piso;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Entidad;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres.Cofre;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.Monstruo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Ubicacion;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Representa planos de la mazmorra mediante imágenes BMP.
 * <p>
 * Dibuja los terrenos, celdas especiales y entidades
 * utilizando colores y marcas geométricas.
 * <p>
 * Incorpora un panel lateral con la energía
 * y ubicación actual del héroe.
 * <p>
 * Guarda cada representación en un archivo BMP
 * dentro del directorio de salida configurado.
 * No modifica el modelo recibido.
 */
public final class VistaBmp implements Vista {

    private static final int ALTO_MINIMO_PANEL = 240;
    private static final int ANCHO_PANEL = 180;
    private static final int MARGEN_PANEL = 20;

    private static final int TAM_CELDA = 20;
    private static final Path DIRECTORIO_DE_SALIDA =
            Path.of("salida");

    private int numeroDePaso = 1;

    /**
     * Genera y guarda una representación BMP del plano.
     * <p>
     * Construye la imagen del mundo y del héroe,
     * y la guarda utilizando la numeración interna
     * de la vista.
     *
     * @param plano plano que se representará.
     * @param heroe héroe cuya información se mostrará.
     * @throws NullPointerException si algún argumento es nulo.
     * @throws UncheckedIOException si no puede guardarse la imagen.
     */
    @Override
    public void mostrar(Plano plano, Heroe heroe) {
        Objects.requireNonNull(
                plano,
                "El plano no puede ser nulo."
        );

        Objects.requireNonNull(
                heroe,
                "El héroe no puede ser nulo."
        );

        BufferedImage imagen = construirImagen(plano, heroe);
        guardarImagen(imagen);
    }

    /**
     * Genera una imagen BMP asociada a un paso de la partida.
     * <p>
     * Utiliza el número de paso recibido para determinar
     * el nombre del archivo, independientemente
     * del contador interno de la vista.
     *
     * @param plano plano que se representará.
     * @param heroe héroe cuya información se mostrará.
     * @param paso número de paso asociado a la imagen.
     * @throws NullPointerException si el plano o el héroe son nulos.
     * @throws IllegalArgumentException si el paso es negativo.
     * @throws UncheckedIOException si no puede guardarse la imagen.
     */
    public void mostrarEnPaso(Plano plano, Heroe heroe, int paso) {
        Objects.requireNonNull(plano);
        Objects.requireNonNull(heroe);

        if (paso < 0) {
            throw new IllegalArgumentException(
                    "El número de paso no puede ser negativo."
            );
        }

        BufferedImage imagen = construirImagen(plano, heroe);
        guardarImagen(imagen, paso);
    }

    /**
     * Construye una imagen del plano y del héroe.
     * <p>
     * Calcula las dimensiones necesarias para el mapa
     * y el panel lateral de información.
     * <p>
     * Dibuja cada celda y posteriormente incorpora
     * el panel de energía y ubicación del héroe.
     * <p>
     * Libera el contexto gráfico al finalizar.
     *
     * @param plano plano que se representará.
     * @param heroe héroe cuya información se incorporará.
     * @return imagen construida en memoria.
     */
    private BufferedImage construirImagen(Plano plano, Heroe heroe) {

        int anchoMapa = plano.columnas() * TAM_CELDA;
        int ancho = anchoMapa + ANCHO_PANEL;
        int alto = Math.max(
                plano.filas() * TAM_CELDA,
                ALTO_MINIMO_PANEL
        );

        BufferedImage imagen = new BufferedImage(
                ancho,
                alto,
                BufferedImage.TYPE_INT_RGB
        );

        Graphics2D graficos = imagen.createGraphics();

        try {
            graficos.setColor(new Color(35, 39, 46));
            graficos.fillRect(0, 0, ancho, alto);

            for (int fila = 0; fila < plano.filas(); fila++) {
                for (int columna = 0; columna < plano.columnas(); columna++) {

                    Posicion posicion = new Posicion(fila, columna);
                    Celda celda = plano.obtenerCelda(posicion);

                    int x = columna * TAM_CELDA;
                    int y = fila * TAM_CELDA;

                    dibujarCelda(graficos, celda, x, y);
                }
            }

            dibujarPanelDelHeroe(graficos, heroe, anchoMapa);

        } finally {
            graficos.dispose();
        }

        return imagen;
    }

    /**
     * Dibuja el panel informativo del héroe.
     * <p>
     * Representa su energía actual y máxima
     * mediante una barra proporcional.
     * <p>
     * También muestra el tablero, piso, fila
     * y columna de su ubicación actual,
     * cuando se encuentra disponible.
     *
     * @param graficos contexto gráfico donde se dibujará.
     * @param heroe héroe cuya información se representará.
     * @param anchoMapa ancho del mapa, utilizado
     *         para posicionar el panel lateral.
     */
    private void dibujarPanelDelHeroe(
            Graphics2D graficos,
            Heroe heroe,
            int anchoMapa
    ) {
        int x = anchoMapa + MARGEN_PANEL;
        int y = 30;

        graficos.setColor(Color.WHITE);
        graficos.drawString("ENERGIA", x, y);

        int energia = heroe.obtenerEnergia();
        int energiaMaxima = heroe.obtenerEnergiaMaxima();

        int anchoBarra = ANCHO_PANEL - 2 * MARGEN_PANEL;
        int altoBarra = 18;
        int yBarra = y + 15;

        graficos.setColor(Color.DARK_GRAY);
        graficos.fillRect(
                x,
                yBarra,
                anchoBarra,
                altoBarra
        );

        double proporcion = energiaMaxima > 0
                ? Math.clamp(
                (double) energia / energiaMaxima,
                0.0,
                1.0
        )
                : 0.0;

        int anchoRelleno = (int) Math.round(
                anchoBarra * proporcion
        );

        graficos.setColor(Color.GREEN);
        graficos.fillRect(
                x,
                yBarra,
                anchoRelleno,
                altoBarra
        );

        graficos.setColor(Color.WHITE);
        graficos.drawRect(
                x,
                yBarra,
                anchoBarra,
                altoBarra
        );

        graficos.drawString(
                energia + " / " + energiaMaxima,
                x,
                yBarra + altoBarra + 20
        );

        Ubicacion ubicacion = heroe.obtenerUbicacion();

        int yUbicacion = yBarra + altoBarra + 55;

        graficos.drawString("UBICACION", x, yUbicacion);

        if (ubicacion == null) {
            graficos.drawString(
                    "Sin ubicacion",
                    x,
                    yUbicacion + 22
            );

            return;
        }

        graficos.drawString(
                "Tablero: " + (ubicacion.tablero() + 1),
                x,
                yUbicacion + 22
        );

        graficos.drawString(
                "Piso: " + (ubicacion.piso() + 1),
                x,
                yUbicacion + 42
        );

        graficos.drawString(
                "Fila: " + (ubicacion.posicion().fila() + 1),
                x,
                yUbicacion + 62
        );

        graficos.drawString(
                "Columna: " + (ubicacion.posicion().columna() + 1),
                x,
                yUbicacion + 82
        );
    }

    /**
     * Dibuja una celda del plano.
     * <p>
     * Representa primero el color de su terreno,
     * después la marca de su función especial
     * y finalmente la entidad de mayor prioridad visual.
     *
     * @param graficos contexto gráfico utilizado.
     * @param celda celda que se representará.
     * @param x coordenada horizontal en píxeles.
     * @param y coordenada vertical en píxeles.
     */
    private void dibujarCelda(
            Graphics2D graficos,
            Celda celda,
            int x,
            int y
    ) {
        graficos.setColor(colorDe(celda));

        graficos.fillRect(
                x,
                y,
                TAM_CELDA,
                TAM_CELDA
        );

        Color colorEspecial = colorEspecialDe(celda);

        if (colorEspecial != null) {
            dibujarMarca(
                    graficos,
                    colorEspecial,
                    x,
                    y
            );
        }

        Entidad entidad = entidadVisible(celda.entidades());

        if (entidad != null) {
            dibujarMarca(
                    graficos,
                    colorDe(entidad),
                    x,
                    y
            );
        }
    }

    /**
     * Dibuja una marca cuadrada centrada en una celda.
     * <p>
     * Utiliza un margen proporcional al tamaño
     * de la celda para diferenciar visualmente
     * la marca del terreno de fondo.
     *
     * @param graficos contexto gráfico utilizado.
     * @param color color de la marca.
     * @param x coordenada horizontal de la celda.
     * @param y coordenada vertical de la celda.
     */
    private void dibujarMarca(
            Graphics2D graficos,
            Color color,
            int x,
            int y
    ) {
        int margen = TAM_CELDA / 4;
        int tamMarca = TAM_CELDA - 2 * margen;

        graficos.setColor(color);

        graficos.fillRect(
                x + margen,
                y + margen,
                tamMarca,
                tamMarca
        );
    }

    /**
     * Selecciona la entidad de mayor prioridad visual.
     * <p>
     * Busca primero un héroe, después un monstruo
     * y finalmente un cofre.
     * <p>
     * Devuelve {@code null} cuando no encuentra
     * ninguna entidad de esos tipos.
     *
     * @param entidades entidades presentes en la celda.
     * @return entidad seleccionada, o {@code null}
     *         si ninguna tiene representación reconocida.
     */
    private Entidad entidadVisible(List<Entidad> entidades) {

        for (Entidad entidad : entidades) {
            if (entidad instanceof Heroe) {
                return entidad;
            }
        }

        for (Entidad entidad : entidades) {
            if (entidad instanceof Monstruo) {
                return entidad;
            }
        }

        for (Entidad entidad : entidades) {
            if (entidad instanceof Cofre) {
                return entidad;
            }
        }

        return null;
    }

    /**
     * Obtiene el color de fondo de una celda.
     * <p>
     * Las celdas especiales utilizan el color
     * correspondiente a un piso normal.
     * <p>
     * Utiliza un color alternativo para los tipos
     * de celda no reconocidos.
     *
     * @param celda celda cuyo color se consultará.
     * @return color de fondo correspondiente.
     * @throws NullPointerException si la celda es nula.
     */
    private Color colorDe(Celda celda) {
        return switch (celda) {
            case Pared pared -> Color.DARK_GRAY;
            case Agua agua -> Color.BLUE;
            case Lava lava -> Color.ORANGE;
            case Piso piso -> Color.GRAY;

            case Entrada entrada -> Color.GRAY;
            case Salida salida -> Color.GRAY;
            case Escalera escalera -> Color.GRAY;
            case Pasillo pasillo -> Color.GRAY;

            default -> Color.MAGENTA;
        };
    }

    /**
     * Obtiene el color visual asociado a una entidad.
     * <p>
     * Utiliza colores específicos para héroes,
     * monstruos y cofres, y un color alternativo
     * para otros tipos de entidades.
     *
     * @param entidad entidad cuyo color se consultará.
     * @return color correspondiente a la entidad.
     */
    private Color colorDe(Entidad entidad) {

        if (entidad instanceof Heroe) {
            return Color.CYAN;
        }

        if (entidad instanceof Monstruo) {
            return Color.RED;
        }

        if (entidad instanceof Cofre) {
            return Color.YELLOW;
        }

        return Color.MAGENTA;
    }

    /**
     * Obtiene el color de una celda especial.
     * <p>
     * Reconoce entradas, salidas, escaleras y pasillos.
     *
     * @param celda celda cuyo color especial se consultará.
     * @return color de su función especial,
     *         o {@code null} si no corresponde.
     */
    private Color colorEspecialDe(Celda celda) {

        if (celda instanceof Entrada) {
            return Color.GREEN;
        }

        if (celda instanceof Salida) {
            return Color.WHITE;
        }

        if (celda instanceof Escalera) {
            return Color.PINK;
        }

        if (celda instanceof Pasillo) {
            return Color.LIGHT_GRAY;
        }

        return null;
    }

    /**
     * Elimina los archivos BMP de pasos anteriores.
     * <p>
     * Crea el directorio de salida cuando no existe
     * y elimina únicamente los archivos regulares
     * cuyos nombres coinciden con el patrón
     * utilizado para representar pasos.
     * <p>
     * Reinicia el contador interno de imágenes.
     *
     * @throws UncheckedIOException si ocurre un error
     *         al acceder al directorio o eliminar archivos.
     */
    public void limpiarSalida() {
        try {
            Files.createDirectories(DIRECTORIO_DE_SALIDA);

            try (Stream<Path> archivos =
                         Files.list(DIRECTORIO_DE_SALIDA)) {

                for (Path archivo : archivos.toList()) {
                    String nombre = archivo.getFileName().toString();

                    if (Files.isRegularFile(archivo)
                            && nombre.matches("paso-\\d{4,}\\.bmp")) {

                        Files.delete(archivo);
                    }
                }
            }

            numeroDePaso = 1;

        } catch (IOException e) {
            throw new UncheckedIOException(
                    "No se pudo limpiar el directorio de BMP.",
                    e
            );
        }
    }

    /**
     * Guarda una imagen BMP utilizando la numeración interna.
     * <p>
     * Crea el directorio de salida si es necesario
     * y escribe la imagen con el número de paso actual.
     * <p>
     * Incrementa el contador únicamente después
     * de completar correctamente la escritura.
     *
     * @param imagen imagen que se guardará.
     * @throws UncheckedIOException si no puede escribirse el archivo.
     */
    private void guardarImagen(BufferedImage imagen) {
        guardarImagen(imagen, numeroDePaso);
        numeroDePaso++;
    }

    /**
     * Guarda una imagen BMP con un número de paso explícito.
     * <p>
     * Utiliza el paso recibido para formar el nombre
     * del archivo y no modifica el contador interno.
     *
     * @param imagen imagen que se guardará.
     * @param paso número de paso utilizado en el nombre.
     * @throws UncheckedIOException si no puede escribirse el archivo.
     */
    private void guardarImagen(BufferedImage imagen, int paso) {
        String nombre = String.format("paso-%04d.bmp", paso);

        Path archivo = DIRECTORIO_DE_SALIDA.resolve(nombre);

        try {
            Files.createDirectories(DIRECTORIO_DE_SALIDA);

            boolean guardada = ImageIO.write(
                    imagen,
                    "bmp",
                    archivo.toFile()
            );

            if (!guardada) {
                throw new IOException(
                        "No existe un escritor BMP disponible."
                );
            }

        } catch (IOException e) {
            throw new UncheckedIOException(
                    "No se pudo guardar " + archivo,
                    e
            );
        }
    }
}
