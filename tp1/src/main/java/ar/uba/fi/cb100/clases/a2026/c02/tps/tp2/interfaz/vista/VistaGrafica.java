package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.vista;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.vista.paneles.PanelDeEstado;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.vista.recursos.CatalogoDeSprites;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.conexiones.Escalera;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.conexiones.Pasillo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Entidad;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres.Cofre;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.Monstruo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Ubicacion;
import ar.uba.fi.cb100.librerias.imagen.JuegoVisual;

import java.awt.*;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.util.*;
import javax.swing.SwingUtilities;

/**
 * Representa gráficamente los planos de la mazmorra
 * mediante la biblioteca JuegoVisual.
 * <p>
 * Administra la ventana, los recursos visuales y las
 * representaciones de las entidades del modelo.
 * <p>
 * Adapta las celdas a símbolos compatibles con JuegoVisual
 * y mantiene las entidades como elementos superpuestos.
 * <p>
 * No modifica el modelo recibido.
 */
public final class VistaGrafica implements Vista, AutoCloseable {

    private static final String TITULO = "La fuga de la mazmorra";

    private static final int TAMANO_CELDA_MAXIMO = 48;
    private static final int TAMANO_CELDA_MINIMO = 8;

    private final Map<Entidad, String> identificadores = new IdentityHashMap<>();

    private long siguienteIdentificador;

    private JuegoVisual ventana;
    private PanelDeEstado panelDeEstado;
    private Plano ultimoPlano;

    /**
     * Prepara la representación de un plano inicial.
     * <p>
     * Cierra la ventana anterior, descarta las
     * representaciones registradas y crea una ventana
     * compatible con el plano recibido.
     *
     * @param plano plano inicial que se representará.
     * @throws NullPointerException si el plano es nulo.
     */
    public void iniciar(Plano plano) {
        Objects.requireNonNull(plano);

        close();
        prepararVentana(plano);
    }

    /**
     * Presenta el plano y el héroe.
     * <p>
     * Garantiza una ventana compatible, adapta las
     * celdas y sincroniza las entidades gráficas.
     *
     * @param plano plano que se representará.
     * @param heroe héroe que se representará.
     */
    @Override
    public void mostrar(Plano plano, Heroe heroe) {
        Objects.requireNonNull(
                plano, "El plano no puede ser nulo."
        );
        Objects.requireNonNull(
                heroe, "El héroe no puede ser nulo."
        );

        asegurarVentana(plano);

        if (plano != ultimoPlano) {
            retirarRepresentaciones();
        }

        ventana.cargar(convertirPlano(plano));

        sincronizarEntidades(plano, heroe);

        ultimoPlano = plano;
    }

    /**
     * Actualiza los indicadores gráficos del héroe
     * y del progreso de la partida.
     *
     * @param heroe héroe cuya información se mostrará.
     * @param paso número de paso de la partida.
     * @throws NullPointerException si el héroe es nulo
     *         o no posee una ubicación.
     * @throws IllegalStateException si no hay una
     *         ventana gráfica activa.
     */
    public void actualizarInformacion(Heroe heroe, int paso) {
        Objects.requireNonNull(heroe);

        ventana();

        Ubicacion ubicacion = Objects.requireNonNull(
                heroe.obtenerUbicacion(),
                "El héroe no posee una ubicación."
        );

        int energia = heroe.obtenerEnergia();
        int energiaMaxima = heroe.obtenerEnergiaMaxima();

        enElHiloDeSwing(() -> {
            panelDeEstado.actualizarUbicacion(
                    ubicacion.tablero() + 1,
                    ubicacion.piso() + 1,
                    ubicacion.posicion().fila() + 1,
                    ubicacion.posicion().columna() + 1,
                    paso
            );

            panelDeEstado.actualizarEnergia(
                    energia,
                    energiaMaxima
            );
        });
    }

    /**
     * Presenta un mensaje en la ventana, si existe.
     *
     * @param mensaje texto que se mostrará.
     */
    public void mostrarMensaje(String mensaje) {
        Objects.requireNonNull(mensaje);

        if (ventana != null && ventana.estaAbierta()) {
            ventana.mostrarMensaje(mensaje);
        }
    }

    /**
     * Devuelve la ventana gráfica activa.
     *
     * @return ventana utilizada para la interacción.
     * @throws IllegalStateException si no hay ventana activa.
     */
    public JuegoVisual ventana() {
        if (ventana == null || !ventana.estaAbierta()) {
            throw new IllegalStateException(
                    "No existe una ventana gráfica activa."
            );
        }

        return ventana;
    }

    /**
     * Devuelve la ventana asociada a la vista, incluso
     * si todavía no se ha iniciado o ya fue cerrada.
     *
     * @return ventana asociada, o {@code null} si no existe.
     */
    public JuegoVisual ventanaActual() {
        return ventana;
    }

    /** Crea y configura una ventana para el plano recibido. */
    private void prepararVentana(Plano plano) {
        Rectangle area = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();

        int anchoDisponible = (int) (area.width * 0.95);
        int altoDisponible = (int) (area.height * 0.95);

        int altoTableroDisponible = Math.max(1, altoDisponible - 120);

        int tamanoCelda = Math.min(
                TAMANO_CELDA_MAXIMO,
                Math.min(
                        anchoDisponible / plano.columnas(),
                        altoTableroDisponible / plano.filas()
                )
        );

        tamanoCelda = Math.max(
                TAMANO_CELDA_MINIMO,
                tamanoCelda
        );

        ventana = new JuegoVisual(
                TITULO,
                plano.filas(),
                plano.columnas(),
                tamanoCelda
        );

        configurarApariencias();
        configurarPanelDeEstado();

        ventana.mostrar();
    }

    /**
     * Reemplaza la ventana cuando no existe, está cerrada
     * o sus dimensiones no coinciden con el plano.
     */
    private void asegurarVentana(Plano plano) {
        boolean necesitaVentana =
                ventana == null
                        || !ventana.estaAbierta()
                        || ventana.getFilas() != plano.filas()
                        || ventana.getColumnas() != plano.columnas();

        if (necesitaVentana) {
            close();
            prepararVentana(plano);
        }
    }

    /**
     * Configura los símbolos del tablero utilizando
     * sprites o colores alternativos.
     */
    private void configurarApariencias() {
        definirCelda('#', CatalogoDeSprites.PARED,
                new Color(74, 74, 74));

        definirCelda('.', CatalogoDeSprites.PISO,
                new Color(225, 215, 195));

        definirCelda('~', CatalogoDeSprites.AGUA,
                new Color(75, 160, 220));

        definirCelda('^', CatalogoDeSprites.LAVA,
                new Color(235, 105, 55));

        definirCelda('E', CatalogoDeSprites.ENTRADA,
                new Color(110, 190, 115));

        definirCelda('S', CatalogoDeSprites.SALIDA,
                new Color(45, 160, 90));

        definirCelda('X', CatalogoDeSprites.ESCALERA,
                new Color(175, 115, 200));

        definirCelda('=', CatalogoDeSprites.PASILLO,
                new Color(175, 160, 135));
    }

    /**
     * Construye el panel de estado y lo incorpora
     * a la región superior de la ventana gráfica.
     */
    private void configurarPanelDeEstado() {
        enElHiloDeSwing(() -> {
            panelDeEstado = new PanelDeEstado();

            ventana.establecerComponente(
                    BorderLayout.NORTH,
                    panelDeEstado
            );
        });
    }

    /** Asocia un símbolo con su sprite o color alternativo. */
    private void definirCelda(
            char simbolo,
            CatalogoDeSprites sprite,
            Color colorAlternativo
    ) {
        URL recurso = sprite.recursoOpcional();

        if (recurso != null) {
            ventana.definirCelda(simbolo, recurso);
        } else {
            ventana.definirCelda(simbolo, colorAlternativo);
        }
    }

    /**
     * Convierte un plano en una grilla textual compatible
     * con JuegoVisual.
     * <p>
     * No incorpora entidades, ya que estas se representan
     * mediante personajes gráficos superpuestos.
     */
    private String[] convertirPlano(Plano plano) {
        String[] grilla = new String[plano.filas()];

        for (int fila = 0; fila < plano.filas(); fila++) {
            StringBuilder contenido =
                    new StringBuilder(plano.columnas());

            for (int columna = 0;
                 columna < plano.columnas();
                 columna++) {

                Posicion posicion =
                        new Posicion(fila, columna);

                Celda celda = plano.obtenerCelda(posicion);

                contenido.append(simboloDe(celda));
            }

            grilla[fila] = contenido.toString();
        }

        return grilla;
    }

    /**
     * Obtiene el símbolo visual de una celda.
     * <p>
     * Distingue las escaleras de los pasillos
     * y utiliza el símbolo propio de la celda
     * en los demás casos.
     */
    private char simboloDe(Celda celda) {
        Objects.requireNonNull(celda);

        if (celda instanceof Escalera) {
            return 'X';
        }

        if (celda instanceof Pasillo) {
            return '=';
        }

        return celda.simbolo();
    }

    /**
     * Sincroniza las entidades del plano con sus
     * representaciones gráficas.
     * <p>
     * Incorpora los monstruos, cofres presentes
     * en las celdas y al héroe.
     * Retira las representaciones que ya no son visibles.
     */
    private void sincronizarEntidades(Plano plano, Heroe heroe) {
        Set<Entidad> visibles =
                Collections.newSetFromMap(
                        new IdentityHashMap<Entidad, Boolean>()
                );

        for (int fila = 0; fila < plano.filas(); fila++) {
            for (int columna = 0;
                 columna < plano.columnas();
                 columna++) {

                Posicion posicion =
                        new Posicion(fila, columna);

                Celda celda = plano.obtenerCelda(posicion);

                for (Entidad entidad : celda.entidades()) {

                    if (entidad instanceof Monstruo) {
                        visibles.add(entidad);

                        sincronizarEntidad(
                                entidad,
                                CatalogoDeSprites.MONSTRUO,
                                posicion
                        );

                    } else if (entidad instanceof Cofre) {

                        visibles.add(entidad);

                        sincronizarEntidad(
                                entidad,
                                CatalogoDeSprites.COFRE,
                                posicion
                        );
                    }
                }
            }
        }

        visibles.add(heroe);

        sincronizarEntidad(
                heroe,
                CatalogoDeSprites.HEROE,
                heroe.localizar()
        );

        retirarEntidadesNoVisibles(visibles);
    }

    /**
     * Crea o actualiza un personaje gráfico asociado
     * a una entidad del modelo.
     * <p>
     * Convierte las coordenadas del modelo, basadas
     * en cero, a las coordenadas de JuegoVisual.
     */
    private void sincronizarEntidad(
            Entidad entidad,
            CatalogoDeSprites sprite,
            Posicion posicion
    ) {
        String identificador = identificadores.get(entidad);

        int fila = posicion.fila() + 1;
        int columna = posicion.columna() + 1;

        if (identificador == null) {
            identificador =
                    "entidad-" + siguienteIdentificador++;

            ventana.agregarPersonaje(
                    identificador,
                    sprite.recurso(),
                    fila,
                    columna
            );

            identificadores.put(entidad, identificador);
            return;
        }

        if (ventana.getFilaDe(identificador) != fila
                || ventana.getColumnaDe(identificador) != columna) {

            ventana.moverPersonaje(
                    identificador,
                    fila,
                    columna
            );
        }
    }

    /** Retira los personajes que dejaron de estar visibles. */
    private void retirarEntidadesNoVisibles(Set<Entidad> visibles) {
        Iterator<Map.Entry<Entidad, String>> iterador =
                identificadores.entrySet().iterator();

        while (iterador.hasNext()) {
            Map.Entry<Entidad, String> entrada =
                    iterador.next();

            if (!visibles.contains(entrada.getKey())) {
                String identificador = entrada.getValue();

                if (ventana.tienePersonaje(identificador)) {
                    ventana.quitarPersonaje(identificador);
                }

                iterador.remove();
            }
        }
    }

    /**
     * Retira las representaciones registradas
     * y reinicia sus identificadores.
     */
    private void retirarRepresentaciones() {
        if (ventana != null && ventana.estaAbierta()) {
            for (String identificador : identificadores.values()) {
                if (ventana.tienePersonaje(identificador)) {
                    ventana.quitarPersonaje(identificador);
                }
            }
        }

        identificadores.clear();
        siguienteIdentificador = 0;
    }

    /**
     * Ejecuta una operación gráfica en el hilo
     * de eventos de Swing.
     * <p>
     * Espera a que la operación haya finalizado
     * antes de continuar.
     *
     * @param accion operación gráfica que se ejecutará.
     */
    private void enElHiloDeSwing(Runnable accion) {
        if (SwingUtilities.isEventDispatchThread()) {
            accion.run();
            return;
        }

        try {
            SwingUtilities.invokeAndWait(accion);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Se interrumpió la actualización gráfica.",
                    e
            );

        } catch (InvocationTargetException e) {
            throw new IllegalStateException(
                    "No se pudo ejecutar la operación gráfica.",
                    e.getCause()
            );
        }
    }

    /**
     * Cierra la ventana y descarta su estado gráfico.
     * <p>
     * Puede invocarse repetidamente.
     */
    @Override
    public void close() {
        try {
            if (ventana != null) {
                ventana.cerrar();
            }
        } finally {
            ventana = null;
            panelDeEstado = null;

            identificadores.clear();
            siguienteIdentificador = 0;
            ultimoPlano = null;
        }
    }
}
