package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.persistencia;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.conexiones.CeldaDeConexion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Entidad;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres.Cofre;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Mazmorra;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Tablero;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Partida;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.persistencia.estados.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Extrae representaciones persistibles de los componentes
 * estructurales de una partida.
 * <p>
 * Recorre la partida, la mazmorra, los tableros, los planos
 * y la agenda para construir sus respectivos snapshots.
 * <p>
 * Delega la representación de entidades, eventos
 * y componentes individuales en {@link RepresentadorDeEstados}.
 * <p>
 * No modifica los objetos recibidos, no serializa
 * documentos JSON y no realiza operaciones de archivo.
 */
public final class ExtractorDeEstados {

    /**
     * Impide la creación de instancias de esta clase
     * de utilidad, cuyos métodos son estáticos.
     */
    private ExtractorDeEstados() {}

    /**
     * Extrae una representación persistible de una partida
     * que se encuentra en curso.
     * <p>
     * Reúne los estados del héroe, la mazmorra, la agenda,
     * la configuración y las estadísticas.
     * Conserva también el nombre del jugador
     * y la dificultad seleccionada.
     * <p>
     * Los efectos activos se representan mediante
     * el estado de las entidades y los eventos
     * pendientes de ejecución.
     * <p>
     * Delega la extracción de las estructuras compuestas
     * y la representación de los componentes individuales
     * en los métodos especializados.
     *
     * @param partida partida cuyo estado se extraerá.
     * @return representación persistible de la partida completa.
     * @throws NullPointerException si la partida es nula
     *         o alguno de sus componentes obligatorios es nulo.
     * @throws IllegalStateException si la partida terminó.
     * @throws IllegalArgumentException si alguno de los estados
     *         extraídos incumple las restricciones de su record.
     */
    public static EstadoDePartida desde(Partida partida) {
        Objects.requireNonNull(partida);

        if (partida.terminada()) {
            throw new IllegalStateException(
                    "No se puede guardar una partida terminada."
            );
        }

        return new EstadoDePartida(
                RepresentadorDeEstados.desde(partida.heroe()),
                desde(partida.mazmorra()),
                desde(partida.agenda()),
                RepresentadorDeEstados.desde(
                        partida.configuracion()
                ),
                RepresentadorDeEstados.desde(
                        partida.cofresAbiertos()
                ),
                partida.nombreJugador(),
                partida.dificultad()
        );
    }

    /**
     * Extrae la estructura persistible de una mazmorra.
     * <p>
     * Recorre sus tableros en el orden original
     * y construye una representación persistible
     * de cada uno de ellos.
     *
     * @param mazmorra mazmorra cuyo estado se extraerá.
     * @return representación persistible de la mazmorra.
     * @throws NullPointerException si la mazmorra es nula
     *         o contiene tableros nulos.
     */
    public static EstadoDeMazmorra desde(Mazmorra mazmorra) {
        Objects.requireNonNull(mazmorra);

        List<EstadoDeTablero> tableros = mazmorra.tableros()
                .stream()
                .map(ExtractorDeEstados::desde)
                .toList();

        return new EstadoDeMazmorra(tableros);
    }

    /**
     * Extrae los estados persistibles de los planos de un tablero.
     * <p>
     * Recorre los pisos en su orden original
     * y construye una representación de cada plano.
     *
     * @param tablero tablero cuyos planos se extraerán.
     * @return representación persistible del tablero.
     * @throws NullPointerException si el tablero es nulo
     *         o contiene planos nulos.
     */
    public static EstadoDeTablero desde(Tablero tablero) {
        Objects.requireNonNull(tablero);

        List<EstadoDePlano> planos = tablero.pisos()
                .stream()
                .map(ExtractorDeEstados::desde)
                .toList();

        return new EstadoDeTablero(planos);
    }

    /**
     * Extrae la disposición y las entidades persistibles
     * de un plano.
     * <p>
     * Recorre todas sus celdas por filas y columnas,
     * representando sus terrenos mediante caracteres.
     * <p>
     * Conserva los símbolos especiales de entrada y salida,
     * mientras que las celdas de conexión se representan
     * como terreno de piso ordinario.
     * <p>
     * Extrae los cofres presentes en las celdas
     * y registra por separado las conexiones.
     * <p>
     * Los monstruos se extraen en su orden original
     * de registro en el plano, independientemente
     * de sus posiciones actuales.
     * <p>
     * Conserva también las posiciones de las celdas
     * visitadas hasta el momento de la extracción.
     *
     * @param plano plano cuyo estado se extraerá.
     * @return representación persistible del plano.
     * @throws NullPointerException si el plano es nulo
     *         o contiene componentes inválidos.
     * @throws IllegalArgumentException si alguna entidad
     *         o conexión no puede representarse correctamente.
     */
    public static EstadoDePlano desde(Plano plano) {
        Objects.requireNonNull(plano);

        List<String> terrenos = new ArrayList<>(plano.filas());
        List<EstadoDeCofre> cofres = new ArrayList<>();
        List<EstadoDeConector> conexiones = new ArrayList<>();

        for (int fila = 0; fila < plano.filas(); fila++) {
            StringBuilder simbolos =
                    new StringBuilder(plano.columnas());

            for (int columna = 0;
                 columna < plano.columnas();
                 columna++) {

                Posicion posicion = new Posicion(fila, columna);

                Celda celda = plano.obtenerCelda(posicion);

                simbolos.append(simboloDe(celda));

                extraerCofres(celda, cofres);

                if (celda instanceof CeldaDeConexion conector) {
                    conexiones.add(
                            RepresentadorDeEstados.desde(
                                    conector
                            )
                    );
                }
            }

            terrenos.add(simbolos.toString());
        }

        List<EstadoDeMonstruo> monstruos = plano.monstruos()
                .stream()
                .map(RepresentadorDeEstados::desde)
                .toList();

        return new EstadoDePlano(
                terrenos,
                monstruos,
                cofres,
                conexiones,
                plano.celdasVisitadas()
        );
    }

    /**
     * Extrae el estado persistible de una agenda.
     * <p>
     * Conserva el paso actual y representa todos
     * los eventos pendientes de ejecución.
     * <p>
     * Obtiene los eventos mediante la consulta de la agenda
     * y los convierte en snapshots individuales.
     * No consume eventos ni modifica su programación.
     *
     * @param agenda agenda cuyo estado se extraerá.
     * @return representación persistible de la agenda.
     * @throws NullPointerException si la agenda es nula
     *         o contiene eventos inválidos.
     * @throws IllegalArgumentException si algún evento
     *         no puede representarse correctamente.
     */
    public static EstadoDeAgenda desde(Agenda agenda) {
        Objects.requireNonNull(agenda);

        List<EstadoDeEvento> eventos =
                agenda.obtenerEventosPendientes()
                        .stream()
                        .map(RepresentadorDeEstados::desde)
                        .toList();

        return new EstadoDeAgenda(
                agenda.pasoActual(),
                eventos
        );
    }

    /**
     * Incorpora las representaciones persistibles
     * de los cofres presentes en una celda.
     * <p>
     * No modifica las entidades ni su pertenencia
     * a la celda recorrida.
     *
     * @param celda celda cuyas entidades se recorrerán.
     * @param cofres lista donde se reunirán los estados
     *               de los cofres encontrados.
     */
    private static void extraerCofres(Celda celda, List<EstadoDeCofre> cofres) {
        for (Entidad entidad : celda.entidades()) {
            if (entidad instanceof Cofre cofre) {
                cofres.add(
                        RepresentadorDeEstados.desde(cofre)
                );
            }
        }
    }

    /**
     * Obtiene el símbolo persistible de una celda.
     * <p>
     * Las celdas de conexión se representan mediante
     * el símbolo del piso ordinario, dado que sus
     * conexiones se conservan independientemente.
     * <p>
     * Para las demás celdas utiliza directamente
     * el símbolo proporcionado por el modelo.
     *
     * @param celda celda cuyo símbolo se obtendrá.
     * @return carácter que representa la celda
     *         en la grilla persistible.
     * @throws NullPointerException si la celda es nula.
     */
    private static char simboloDe(Celda celda) {
        Objects.requireNonNull(celda);

        if (celda instanceof CeldaDeConexion) {
            return '.';
        }

        return celda.simbolo();
    }
}
