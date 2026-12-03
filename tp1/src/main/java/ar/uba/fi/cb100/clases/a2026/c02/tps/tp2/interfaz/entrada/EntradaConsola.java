package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.entrada;

import java.util.Locale;
import java.util.Objects;
import java.util.Scanner;

/**
 * Administra la recepción de acciones del jugador por consola.
 * <p>
 * Interpreta los comandos introducidos por teclado y los
 * convierte en acciones independientes de su ejecución.
 * <p>
 * No modifica el modelo ni administra el ciclo de vida
 * de la partida.
 */
public final class EntradaConsola implements Entrada {

    private final Scanner entrada;

    /**
     * Construye el controlador de entrada por consola.
     *
     * @param entrada lector de comandos compartido.
     * @throws NullPointerException si el lector es nulo.
     */
    public EntradaConsola(Scanner entrada) {
        this.entrada = Objects.requireNonNull(entrada);
    }

    /**
     * Recibe e interpreta una acción del jugador.
     * <p>
     * Repite la lectura hasta recibir un comando válido.
     * Si finaliza la entrada, devuelve una acción de salida.
     *
     * @return acción solicitada por el jugador.
     */
    @Override
    public Accion recibirAccion() {
        while (true) {
            String comando = leerComando();

            if (comando == null) {
                return Accion.de(Accion.Tipo.SALIR);
            }

            Accion accion = interpretarComando(comando);

            if (accion != null) {
                return accion;
            }
        }
    }

    /**
     * Traduce un comando textual a una acción.
     *
     * @param comando texto introducido por el jugador.
     * @return acción correspondiente, o {@code null}
     *         si el comando no es válido.
     */
    private Accion interpretarComando(String comando) {
        String normalizado =
                comando.trim().toLowerCase(Locale.ROOT);

        return switch (normalizado) {
            case "w", "arriba" ->
                    Accion.de(Accion.Tipo.MOVER_ARRIBA);

            case "s", "abajo" ->
                    Accion.de(Accion.Tipo.MOVER_ABAJO);

            case "a", "izquierda" ->
                    Accion.de(Accion.Tipo.MOVER_IZQUIERDA);

            case "d", "derecha" ->
                    Accion.de(Accion.Tipo.MOVER_DERECHA);

            case "e", "esperar" ->
                    Accion.de(Accion.Tipo.ESPERAR);

            case "g", "guardar" ->
                    Accion.de(Accion.Tipo.GUARDAR);

            case "i", "inventario" ->
                    Accion.de(Accion.Tipo.INVENTARIO);

            case "p", "pausa" ->
                    Accion.de(Accion.Tipo.PAUSA);

            case "h", "ayuda" ->
                    Accion.de(Accion.Tipo.AYUDA);

            case "q", "salir" ->
                    Accion.de(Accion.Tipo.SALIR);

            default -> interpretarComandoEspecial(comando);
        };
    }

    /**
     * Interpreta comandos que pueden contener argumentos.
     *
     * @param comando texto introducido por el jugador.
     * @return acción correspondiente, o {@code null}
     *         si el comando no es válido.
     */
    private Accion interpretarComandoEspecial(String comando) {
        String[] partes = comando.strip().split("\\s+", 2);

        if (partes[0].equalsIgnoreCase("usar")) {
            if (partes.length < 2 || partes[1].isBlank()) {
                System.out.println(
                        "Indicá el objeto que querés usar."
                );
                return null;
            }

            String objeto = partes[1]
                    .strip()
                    .toUpperCase(Locale.ROOT);

            return Accion.usar(objeto);
        }

        if (!comando.isBlank()) {
            System.out.println(
                    "Comando desconocido. Escribí H."
            );
        }

        return null;
    }

    /**
     * Lee un comando introducido por el jugador.
     *
     * @return comando sin espacios en los extremos,
     *         o {@code null} si termina la entrada.
     */
    private String leerComando() {
        System.out.print("\n> ");

        if (!entrada.hasNextLine()) {
            return null;
        }

        return entrada.nextLine().trim();
    }
}
