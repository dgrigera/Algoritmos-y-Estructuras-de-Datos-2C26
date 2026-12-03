package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.vista.menus;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Dificultad;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.ranking.EntradaDeRanking;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Scanner;

/**
 * Administra la presentación de los menús por consola.
 * <p>
 * Permite solicitar decisiones y datos al jugador,
 * así como presentar mensajes informativos y errores.
 * <p>
 * No ejecuta operaciones sobre la partida ni administra
 * el ciclo de vida de la aplicación.
 */
public final class MenuConsola implements Menu {

    private final static String TITULO = "La fuga de la mazmorra";

    private final Scanner entrada;

    /**
     * Construye el administrador de menús por consola.
     *
     * @param entrada lector compartido de la entrada estándar.
     * @throws NullPointerException si el lector es nulo.
     */
    public MenuConsola(Scanner entrada) {
        this.entrada = Objects.requireNonNull(entrada);
    }

    /**
     * Presenta el menú principal y solicita una opción.
     * <p>
     * Repite la solicitud hasta recibir una opción válida
     * o hasta que finalice la entrada.
     *
     * @return opción seleccionada por el jugador.
     */
    @Override
    public OpcionDeMenuPrincipal mostrarMenuPrincipal() {
        while (true) {
            System.out.println("""

                ===============================
                   %s
                ===============================

                1. Nueva partida
                2. Cargar partida
                3. Ver ranking
                0. Salir
                """.formatted(TITULO.toUpperCase(Locale.ROOT)));

            String opcion = leer("Opción: ");

            if (opcion == null) {
                return OpcionDeMenuPrincipal.SALIR;
            }

            switch (opcion) {
                case "1" -> {
                    return OpcionDeMenuPrincipal.NUEVA_PARTIDA;
                }

                case "2" -> {
                    return OpcionDeMenuPrincipal.CARGAR_PARTIDA;
                }

                case "3" -> {
                    return OpcionDeMenuPrincipal.VER_RANKING;
                }

                case "0" -> {
                    return OpcionDeMenuPrincipal.SALIR;
                }

                default -> mostrarMensaje("Opción inválida.");
            }
        }
    }

    /**
     * Solicita el nombre del jugador.
     *
     * @return nombre introducido, o {@code null}
     *         si finaliza la entrada.
     */
    @Override
    public String solicitarNombre() {
        while (true) {
            String nombre = leer("Nombre del jugador: ");

            if (nombre == null) {
                return null;
            }

            if (!nombre.isBlank()) {
                return nombre;
            }

            mostrarMensaje(
                    "El nombre del jugador no puede estar vacío."
            );
        }
    }

    /**
     * Solicita la dificultad de una nueva partida.
     *
     * @return dificultad seleccionada, o {@code null} si se cancela.
     */
    @Override
    public Dificultad solicitarDificultad() {
        while (true) {
            System.out.println("""

                ===============================
                         DIFICULTAD
                ===============================

                1. Fácil
                2. Medio
                3. Difícil
                0. Cancelar
                """);

            String opcion = leer("Opción: ");

            if (opcion == null) {
                return null;
            }

            switch (opcion) {
                case "1" -> {
                    return Dificultad.FACIL;
                }

                case "2" -> {
                    return Dificultad.MEDIO;
                }

                case "3" -> {
                    return Dificultad.DIFICIL;
                }

                case "0" -> {
                    return null;
                }

                default -> mostrarMensaje("Opción inválida.");
            }
        }
    }

    /**
     * Presenta las opciones disponibles durante la pausa
     * y solicita una selección mediante la consola.
     *
     * @return opción seleccionada por el usuario.
     */
    @Override
    public OpcionDePausa mostrarMenuPausa() {
        while (true) {
            System.out.println("""

                ===============================
                       PARTIDA EN PAUSA
                ===============================

                1. Continuar
                2. Inventario
                3. Guardar partida
                4. Ayuda
                0. Salir al menú principal
                """);

            String opcion = leer("Opción: ");

            if (opcion == null) {
                return OpcionDePausa.ABANDONAR;
            }

            switch (opcion) {
                case "1" -> {
                    return OpcionDePausa.CONTINUAR;
                }

                case "2" -> {
                    return OpcionDePausa.INVENTARIO;
                }

                case "3" -> {
                    return OpcionDePausa.GUARDAR;
                }

                case "4" -> {
                    return OpcionDePausa.AYUDA;
                }

                case "0" -> {
                    return OpcionDePausa.ABANDONAR;
                }

                default -> mostrarMensaje("Opción inválida.");
            }
        }
    }

    /**
     * Presenta el inventario y permite seleccionar
     * un objeto para utilizar.
     *
     * @param inventario objetos y cantidades disponibles.
     * @return identificador del objeto seleccionado,
     *         o {@code null} si no se selecciona ninguno.
     */
    @Override
    public String mostrarInventario(Map<String, Integer> inventario) {
        Objects.requireNonNull(inventario);

        List<String> objetos = inventario.entrySet()
                .stream()
                .filter(entrada -> entrada.getValue() > 0)
                .map(Map.Entry::getKey)
                .sorted()
                .toList();

        if (objetos.isEmpty()) {
            mostrarMensaje("El inventario está vacío.");
            return null;
        }

        while (true) {
            System.out.println("""

                ===============================
                         INVENTARIO
                ===============================
                """);

            for (int i = 0; i < objetos.size(); i++) {
                String objeto = objetos.get(i);

                System.out.printf(
                        "%d. %s x%d%n",
                        i + 1,
                        objeto,
                        inventario.get(objeto)
                );
            }

            System.out.println("0. Volver");

            String opcion = leer("Seleccioná un objeto: ");

            if (opcion == null || opcion.equals("0")) {
                return null;
            }

            try {
                int indice = Integer.parseInt(opcion) - 1;

                if (indice >= 0 && indice < objetos.size()) {
                    return objetos.get(indice);
                }

            } catch (NumberFormatException _) {
                // La opción no representa un índice válido.
            }

            mostrarMensaje("Opción inválida.");
        }
    }

    /**
     * Presenta las entradas del ranking en el orden recibido.
     *
     * @param entradas resultados que se mostrarán.
     */
    @Override
    public void mostrarRanking(List<EntradaDeRanking> entradas) {
        Objects.requireNonNull(entradas);

        System.out.println("""

            ===============================
                         RANKING
            ===============================
            """);

        if (entradas.isEmpty()) {
            mostrarMensaje("Todavía no hay resultados.");
            return;
        }

        for (int i = 0; i < entradas.size(); i++) {
            EntradaDeRanking entrada = entradas.get(i);

            System.out.printf(
                    "%2d. %-20s | %7d puntos | %s%n",
                    i + 1,
                    entrada.nombre(),
                    entrada.puntaje(),
                    entrada.dificultad()
            );
        }
    }

    /**
     * Solicita confirmación para abandonar una partida.
     *
     * @return true si el usuario confirma el abandono.
     */
    @Override
    public boolean confirmarAbandono() {
        return confirmar(
                "¿Abandonar la partida actual?",
                true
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
                "Ya existe una partida guardada. "
                        + "¿Querés sustituirla?",
                false
        );
    }

    /**
     * Solicita una respuesta afirmativa o negativa.
     *
     * @param mensaje pregunta que se presentará.
     * @param respuestaPorDefecto respuesta ante el fin
     *                            de la entrada estándar.
     * @return respuesta del usuario.
     */
    private boolean confirmar(String mensaje, boolean respuestaPorDefecto) {
        while (true) {
            String opcion = leer(mensaje + " (S/N): ");

            if (opcion == null) {
                return respuestaPorDefecto;
            }

            if (opcion.equalsIgnoreCase("s")) {
                return true;
            }

            if (opcion.equalsIgnoreCase("n")) {
                return false;
            }

            mostrarMensaje("Opción inválida.");
        }
    }

    /** Presenta los controles y la información de ayuda. */
    @Override
    public void mostrarAyuda() {
        mostrarMensaje("""

            ===============================
                          AYUDA
            ===============================

            W / arriba       Mover hacia arriba
            S / abajo        Mover hacia abajo
            A / izquierda    Mover hacia la izquierda
            D / derecha      Mover hacia la derecha

            E                Esperar un turno
            I                Abrir inventario
            G                Guardar partida
            P                Abrir menú de pausa
            H                Mostrar ayuda
            Q                Abandonar partida

            usar OBJETO      Utilizar un objeto

            Los movimientos válidos y la utilización
            de objetos consumen un turno.

            Consultar información, guardar y abrir
            los menús no consumen turnos.
            """);
    }

    /**
     * Presenta un mensaje informativo.
     *
     * @param mensaje texto que se desea mostrar.
     * @throws NullPointerException si el mensaje es nulo.
     */
    @Override
    public void mostrarMensaje(String mensaje) {
        System.out.println(
                Objects.requireNonNull(mensaje)
        );
    }

    /**
     * Presenta un error producido durante una operación.
     *
     * @param mensaje descripción de la operación fallida.
     * @param error excepción producida.
     */
    @Override
    public void informarError(
            String mensaje,
            RuntimeException error
    ) {
        mostrarMensaje(
                mensaje + ": " + error.getMessage()
        );
    }

    /**
     * Lee una línea completa de la entrada compartida.
     * <p>
     * Elimina los espacios iniciales y finales.
     * No cierra el lector recibido por constructor.
     *
     * @param mensaje texto presentado antes de la lectura.
     * @return línea recibida, o {@code null}
     *         si finaliza la entrada.
     */
    private String leer(String mensaje) {
        System.out.print(mensaje);

        if (!entrada.hasNextLine()) {
            return null;
        }

        return entrada.nextLine().trim();
    }
}
