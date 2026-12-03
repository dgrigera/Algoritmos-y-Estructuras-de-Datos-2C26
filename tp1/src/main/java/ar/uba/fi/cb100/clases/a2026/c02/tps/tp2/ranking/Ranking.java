package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.ranking;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.estructuras.ArbolAVL;

/**
 * Administra los resultados de partidas ordenados
 * por puntuación descendente.
 * <p>
 * Conserva el orden de inserción entre resultados
 * con la misma puntuación y admite duplicados.
 * No realiza operaciones de persistencia.
 */
public final class Ranking {

    /** Arbol AVL que almacena los resultados agrupados por puntaje. */
    private final ArbolAVL<GrupoDePuntaje> resultados = new ArbolAVL<>();
    private int cantidad;

    /**
     * Incorpora una entrada al ranking.
     * Si ya existe un grupo con el mismo puntaje, agrega
     * la entrada a ese grupo. De lo contrario, crea uno nuevo.
     * Pre: la entrada no es null.
     * Post: la entrada queda registrada y aumenta la cantidad
     * de resultados, conservando el orden de insercion en empates.
     *
     * @param entrada resultado que se incorporara.
     * @throws NullPointerException si la entrada es nula.
     */
    public void registrar(EntradaDeRanking entrada) {
        Objects.requireNonNull(entrada);

        GrupoDePuntaje grupo =
                resultados.obtener(new GrupoDePuntaje(entrada.puntaje()));

        if (grupo == null) {
            grupo = new GrupoDePuntaje(entrada.puntaje());
            resultados.insertar(grupo);
        }

        grupo.agregar(entrada);

        cantidad++;
    }

    /**
     * Obtiene todos los resultados del ranking mediante
     * un recorrido inorden del AVL.
     *
     * Post: no modifica el estado del ranking.
     *
     * @return lista inmutable ordenada por puntaje descendente.
     */
    public List<EntradaDeRanking> resultados() {
        List<EntradaDeRanking> lista =
                new ArrayList<>(cantidad);

        for (GrupoDePuntaje grupo : resultados.recorrerEnOrden()) {
            lista.addAll(grupo.entradas());
        }

        return List.copyOf(lista);
    }

    /**
     * Obtiene una cantidad limitada de los mejores resultados.
     *
     * @param limite cantidad máxima de resultados.
     * @return lista inmutable con los mejores resultados.
     * @throws IllegalArgumentException si el límite es negativo.
     */
    /**
     * Obtiene una cantidad limitada de los mejores resultados
     * mediante un recorrido inorden del AVL.
     *
     * Pre: el limite es mayor o igual a cero.
     * Post: no modifica el estado del ranking.
     *
     * @param limite cantidad maxima de resultados.
     * @return lista inmutable con los mejores resultados.
     * @throws IllegalArgumentException si el limite es negativo.
     */
    public List<EntradaDeRanking> mejores(int limite) {
        if (limite < 0) {
            throw new IllegalArgumentException(
                    "El límite no puede ser negativo."
            );
        }

        List<EntradaDeRanking> mejores =
                new ArrayList<>(Math.min(limite, cantidad));

        for (GrupoDePuntaje grupo : resultados.recorrerEnOrden()) {
            for (EntradaDeRanking entrada : grupo.entradas()) {

                if (mejores.size() == limite) {
                    return List.copyOf(mejores);
                }

                mejores.add(entrada);
            }
        }

        return List.copyOf(mejores);
    }

    /**
     * Obtiene la cantidad total de resultados registrados.
     *
     * @return cantidad de entradas del ranking.
     */
    public int cantidad() {
        return cantidad;
    }
}
