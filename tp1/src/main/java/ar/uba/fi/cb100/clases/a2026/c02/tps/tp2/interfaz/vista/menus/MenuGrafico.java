package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.vista.menus;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Dificultad;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.ranking.EntradaDeRanking;

import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Administra la presentación de los menús gráficos.
 * <p>
 * Utiliza diálogos de Swing para solicitar decisiones
 * y datos al jugador, presentar información y comunicar
 * errores.
 * <p>
 * No ejecuta operaciones sobre la partida ni administra
 * el ciclo de vida de la aplicación.
 */
public final class MenuGrafico implements Menu {

    private static final String TITULO = "La fuga de la mazmorra";

    /**
     * Presenta el menú principal de la aplicación.
     *
     * @return opción seleccionada por el jugador.
     */
    @Override
    public OpcionDeMenuPrincipal mostrarMenuPrincipal() {
        String[] opciones = {
                "Nueva partida",
                "Cargar partida",
                "Ver ranking",
                "Salir"
        };

        int seleccion = JOptionPane.showOptionDialog(
                null,
                "Seleccioná una opción:",
                TITULO,
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]
        );

        return switch (seleccion) {
            case 0 -> OpcionDeMenuPrincipal.NUEVA_PARTIDA;
            case 1 -> OpcionDeMenuPrincipal.CARGAR_PARTIDA;
            case 2 -> OpcionDeMenuPrincipal.VER_RANKING;
            default -> OpcionDeMenuPrincipal.SALIR;
        };
    }

    /**
     * Solicita el nombre del jugador.
     *
     * @return nombre introducido, o {@code null}
     *         si se cancela la solicitud.
     */
    @Override
    public String solicitarNombre() {
        while (true) {
            String nombre = JOptionPane.showInputDialog(
                    null,
                    "Nombre del jugador:",
                    TITULO,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (nombre == null) {
                return null;
            }

            nombre = nombre.trim();

            if (!nombre.isBlank()) {
                return nombre;
            }

            mostrarMensaje(
                    "El nombre del jugador no puede estar vacío."
            );
        }
    }

    /**
     * Solicita la dificultad de una nueva partida mediante un
     * diálogo gráfico de selección.
     *
     * @return dificultad seleccionada, o {@code null} si se cancela.
     */
    @Override
    public Dificultad solicitarDificultad() {
        String[] opciones = {
                "Fácil",
                "Medio",
                "Difícil",
                "Cancelar"
        };

        int seleccion = JOptionPane.showOptionDialog(
                null,
                "Seleccioná la dificultad:",
                TITULO,
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]
        );

        return switch (seleccion) {
            case 0 -> Dificultad.FACIL;
            case 1 -> Dificultad.MEDIO;
            case 2 -> Dificultad.DIFICIL;
            default -> null;
        };
    }

    /**
     * Presenta las opciones del menú de pausa.
     *
     * @return opción seleccionada por el jugador.
     */
    @Override
    public OpcionDePausa mostrarMenuPausa() {
        String[] opciones = {
                "Continuar",
                "Inventario",
                "Guardar partida",
                "Ayuda",
                "Salir al menú principal"
        };

        int seleccion = JOptionPane.showOptionDialog(
                null,
                "Partida en pausa",
                TITULO,
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]
        );

        return switch (seleccion) {
            case 1 -> OpcionDePausa.INVENTARIO;
            case 2 -> OpcionDePausa.GUARDAR;
            case 3 -> OpcionDePausa.AYUDA;
            case 4 -> OpcionDePausa.ABANDONAR;
            default -> OpcionDePausa.CONTINUAR;
        };
    }

    /**
     * Presenta los objetos disponibles en el inventario
     * y permite seleccionar uno de ellos.
     *
     * @param inventario objetos y cantidades disponibles.
     * @return identificador del objeto seleccionado,
     *         o {@code null} si no se seleccionó ninguno.
     * @throws NullPointerException si el inventario es nulo.
     */
    @Override
    public String mostrarInventario(Map<String, Integer> inventario) {
        Objects.requireNonNull(inventario);

        List<String> nombres = new ArrayList<>();
        List<String> opciones = new ArrayList<>();

        inventario.forEach((nombre, cantidad) -> {
            if (cantidad > 0) {
                nombres.add(nombre);
                opciones.add(nombre + " x" + cantidad);
            }
        });

        if (nombres.isEmpty()) {
            mostrarMensaje("El inventario está vacío.");
            return null;
        }

        Object seleccion = JOptionPane.showInputDialog(
                null,
                "Seleccioná un objeto para utilizar:",
                "Inventario",
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones.toArray(),
                opciones.getFirst()
        );

        if (seleccion == null) {
            return null;
        }

        int indice = opciones.indexOf(seleccion.toString());

        return nombres.get(indice);
    }

    /**
     * Presenta los resultados del ranking mediante una tabla gráfica
     * no editable y con desplazamiento, conservando el orden recibido.
     *
     * @param entradas resultados que se mostrarán.
     */
    @Override
    public void mostrarRanking(List<EntradaDeRanking> entradas) {
        Objects.requireNonNull(entradas);

        if (entradas.isEmpty()) {
            mostrarMensaje("Todavía no hay resultados.");
            return;
        }

        String[] columnas = {
                "Posición",
                "Jugador",
                "Puntaje",
                "Dificultad"
        };

        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        for (int i = 0; i < entradas.size(); i++) {
            EntradaDeRanking entrada = entradas.get(i);

            modelo.addRow(new Object[] {
                    i + 1,
                    entrada.nombre(),
                    entrada.puntaje(),
                    entrada.dificultad()
            });
        }

        JTable tabla = new JTable(modelo);

        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setReorderingAllowed(false);

        JScrollPane desplazamiento =
                new JScrollPane(tabla);

        desplazamiento.setPreferredSize(
                new Dimension(480, 260)
        );

        JOptionPane.showMessageDialog(
                null,
                desplazamiento,
                "Ranking",
                JOptionPane.PLAIN_MESSAGE
        );
    }

    /**
     * Solicita la confirmación del abandono de la partida.
     *
     * @return true si el jugador confirma el abandono.
     */
    @Override
    public boolean confirmarAbandono() {
        return confirmar(
                "¿Abandonar la partida actual?\n"
                        + "Los cambios no guardados se perderán.",
                "Confirmar salida"
        );
    }

    /**
     * Solicita confirmación para sustituir una partida
     * guardada al iniciar una nueva sesión.
     *
     * @return true si se confirma la sustitución.
     */
    @Override
    public boolean confirmarReemplazoDeGuardado() {
        return confirmar(
                "Ya existe una partida guardada.\n"
                        + "¿Querés sustituirla?",
                "Sustituir guardado"
        );
    }

    /**
     * Presenta un diálogo gráfico de confirmación.
     *
     * @param mensaje pregunta que se presentará.
     * @param titulo título del diálogo.
     * @return true si el usuario selecciona la opción afirmativa.
     */
    private boolean confirmar(String mensaje, String titulo) {
        int respuesta = JOptionPane.showConfirmDialog(
                null,
                mensaje,
                titulo,
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        return respuesta == JOptionPane.YES_OPTION;
    }

    /** Presenta los controles disponibles durante la partida. */
    @Override
    public void mostrarAyuda() {
        mostrarMensaje("""
            CONTROLES DEL JUEGO

            FLECHAS       Mover al héroe
            ESPACIO       Esperar un turno
            ENTER         Abrir inventario
            RETROCESO     Guardar partida
            ESCAPE        Abrir menú de pausa

            INFORMACIÓN

            - Los movimientos válidos consumen un paso.
            - Esperar permite avanzar un turno.
            - Consultar el inventario no consume pasos.
            - Utilizar un objeto consume un paso.
            - Guardar la partida no consume pasos.

            Para continuar, cerrá esta ventana.
            """);
    }

    /**
     * Presenta un mensaje informativo mediante Swing.
     *
     * @param mensaje texto que se desea mostrar.
     */
    @Override
    public void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(
                null,
                Objects.requireNonNull(mensaje),
                TITULO,
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    /**
     * Presenta un error mediante un diálogo gráfico.
     *
     * @param mensaje descripción de la operación fallida.
     * @param error excepción producida.
     */
    @Override
    public void informarError(String mensaje, RuntimeException error) {
        JOptionPane.showMessageDialog(
                null,
                mensaje + ": " + error.getMessage(),
                TITULO,
                JOptionPane.ERROR_MESSAGE
        );
    }
}
