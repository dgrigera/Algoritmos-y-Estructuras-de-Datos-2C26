package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.estructuras;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.HashSet;
import java.util.Set;
import java.util.Collections;
import java.util.Comparator;


/*
 * grafo con pesos generico: vertices de cualquier tipo V y aristas que
 * conectan dos vertices con un peso. lo usan el plano (vertice = posicion
 * de celda transitable, arista = movimiento entre vecinas, peso = costo del
 * terreno) y el mundo (vertice = plano, arista = conexion, peso = 1).
 *
 * es un grafo dirigido: conectar(origen, destino, peso) crea la arista
 * origen -> destino; para una arista de ida y vuelta se conecta en los dos
 * sentidos, que es como se registran las escaleras y los pasillos.
 */
public class Grafo<V> {

    private static final String MENSAJE_VERTICE_NULO = "El vertice no puede ser null";
    private static final String MENSAJE_VERTICES_NULOS = "Los vertices de la arista no pueden ser null";
    private static final String MENSAJE_VERTICE_INEXISTENTE = "El vertice no esta en el grafo";
    private static final String MENSAJE_PESO_NEGATIVO = "El peso de una arista no puede ser negativo";

    // adyacencia: cada vertice con la lista de sus vecinos y el peso de la arista que lleva a cada uno
    private final Map<V, List<Arista<V>>> adyacencia = new HashMap<>();

    /** agrega un vertice al grafo, sin aristas todavia. agregarlo dos veces
     *  no tiene efecto.
     *  Pre: vertice != null.
     *  Post: el vertice queda en el grafo. */
    public void agregarVertice(V vertice) {
        Objects.requireNonNull(vertice, MENSAJE_VERTICE_NULO);
        adyacencia.computeIfAbsent(vertice, clave -> new ArrayList<>());
    }

    /** conecta dos vertices con una arista de origen a destino y el peso
     *  indicado. los vertices se agregan si todavia no estaban.
     *  Pre: origen y destino != null, peso >= 0.
     *  Post: la arista queda en el grafo; si ya habia una entre los mismos
     *  vertices, queda la de menor peso (es lo que necesita Dijkstra). */
    public void conectar(V origen, V destino, int peso) {
        Objects.requireNonNull(origen, MENSAJE_VERTICES_NULOS);
        Objects.requireNonNull(destino, MENSAJE_VERTICES_NULOS);
        if (peso < 0) {
            throw new IllegalArgumentException(MENSAJE_PESO_NEGATIVO);
        }
        agregarVertice(origen);
        agregarVertice(destino);
        List<Arista<V>> aristas = adyacencia.get(origen);
        for (Arista<V> existente : aristas) {
            if (existente.destino().equals(destino)) {
                if (peso < existente.peso()) {
                    aristas.set(aristas.indexOf(existente), new Arista<>(destino, peso));
                }
                return; // ya habia arista entre los dos: no se duplica
            }
        }
        aristas.add(new Arista<>(destino, peso));
    }

    /** @return los vecinos del vertice, con el peso de la arista a cada uno.
     *  Pre: el vertice esta en el grafo.
     *  Post: devuelve una lista nueva; modificarla no altera el grafo. */
    public List<Arista<V>> aristasDe(V vertice) {
        validarVertice(vertice);
        return new ArrayList<>(adyacencia.get(vertice));
    }

    /** @return los vertices que reciben una arista del vertice.
     *  Pre: el vertice esta en el grafo.
     *  Post: no modifica el grafo. */
    public List<V> vecinosDe(V vertice) {
        List<V> vecinos = new ArrayList<>();
        for (Arista<V> arista : aristasDe(vertice)) {
            vecinos.add(arista.destino());
        }
        return vecinos;
    }

    /** @return el peso de la arista directa de origen a destino, o null si
     *  no hay arista entre los dos.
     *  Pre: los dos vertices estan en el grafo.
     *  Post: no modifica el grafo. */
    public Integer pesoDe(V origen, V destino) {
        validarVertice(origen);
        for (Arista<V> arista : adyacencia.get(origen)) {
            if (arista.destino().equals(destino)) {
                return arista.peso();
            }
        }
        return null;
    }

    /** @return todos los vertices del grafo.
     *  Pre: nada.
     *  Post: devuelve una lista nueva; modificarla no altera el grafo. */
    public List<V> vertices() {
        return new ArrayList<>(adyacencia.keySet());
    }

    /** @return cuantos vertices tiene el grafo */
    public int cantidadDeVertices() {
        return adyacencia.size();
    }

    /** @return cuantas aristas tiene el grafo, contando cada direccion */
    public int cantidadDeAristas() {
        int cantidad = 0;
        for (List<Arista<V>> aristas : adyacencia.values()) {
            cantidad += aristas.size();
        }
        return cantidad;
    }

    /** @return true si el vertice esta en el grafo */
    public boolean tieneVertice(V vertice) {
        return adyacencia.containsKey(vertice);
    }

    /**
     * obtiene todos los vertices alcanzables desde el origen
     * mediante una busqueda en anchura (BFS).
     *
     * Pre: el vertice de origen pertenece al grafo.
     * Post: devuelve los vertices alcanzables, incluyendo
     * el origen, sin modificar el grafo.
     *
     * @param origen vertice desde el cual comienza el recorrido.
     * @return conjunto de vertices alcanzables.
     *
     * Complejidad temporal: O(V + A).
     * Complejidad espacial: O(V).
     */
    public Set<V> verticesAlcanzablesDesde(V origen) {
        validarVertice(origen);

        Set<V> visitados = new HashSet<>();
        Cola<V> pendientes = new Cola<>();

        visitados.add(origen);
        pendientes.encolar(origen);

        while (!pendientes.estaVacia()) {
            V actual = pendientes.desencolar();

            for (V vecino : vecinosDe(actual)) {
                if (!visitados.contains(vecino)) {
                    visitados.add(vecino);
                    pendientes.encolar(vecino);
                }
            }
        }

        return visitados;
    }

    /**
     * valida que el vertice este en el grafo: si no esta, interrumpe con
     * excepcion.
     *
     * Pre: nada.
     *
     * Post: no modifica nada.
     */
    private void validarVertice(V vertice) {
        if (!adyacencia.containsKey(vertice)) {
            throw new IllegalArgumentException(MENSAJE_VERTICE_INEXISTENTE);
        }
    }

    /** una arista del grafo: su destino y lo que cuesta recorrerla. el
     *  origen es implicito: es el vertice que la guarda en su adyacencia */
    public record Arista<V>(V destino, int peso) {
    }

    /**
     * representa un vertice candidato y su costo acumulado
     * desde el origen.
     */
    private record Candidato<V>(V vertice, long costo) {
    }

    /**
     * obtiene el camino de menor costo entre dos vertices
     * mediante el algoritmo de Dijkstra.
     *
     * Pre: origen y destino pertenecen al grafo.
     * los pesos de las aristas son no negativos.
     *
     * Post: devuelve el camino de menor costo incluyendo
     * origen y destino, o una lista vacia si no existe.
     * no modifica el grafo.
     *
     * @param origen vertice inicial.
     * @param destino vertice final.
     * @return camino de menor costo.
     * @throws IllegalArgumentException si alguno de los
     * vertices no pertenece al grafo.
     */
    public List<V> caminoDeMenorCosto(V origen, V destino) {
        validarVertice(origen);
        validarVertice(destino);

        Map<V, Long> distancias = new HashMap<>();
        Map<V, V> predecesores = new HashMap<>();

        ColaPrioridad<Candidato<V>> pendientes =
                new ColaPrioridad<>(
                        Comparator.comparingLong(Candidato<V>::costo));

        distancias.put(origen, 0L);
        pendientes.insertar(new Candidato<>(origen, 0));

        while (!pendientes.estaVacia()) {
            Candidato<V> actual = pendientes.quitarProximo();

            if (actual.costo() > distancias.get(actual.vertice())) {
                continue;
            }

            if (actual.vertice().equals(destino)) {
                return reconstruirCamino(predecesores, origen, destino);
            }

            for (Arista<V> arista : aristasDe(actual.vertice())) {
                V vecino = arista.destino();

                long nuevoCosto = actual.costo() + arista.peso();

                if (nuevoCosto <
                        distancias.getOrDefault(vecino, Long.MAX_VALUE)) {

                    distancias.put(vecino, nuevoCosto);
                    predecesores.put(vecino, actual.vertice());

                    pendientes.insertar(
                            new Candidato<>(vecino, nuevoCosto));
                }
            }
        }

        return List.of();
    }

    /**
     * reconstruye el camino desde el destino hasta el origen
     * utilizando los predecesores registrados.
     *
     * Pre: existe un camino entre origen y destino y
     * los predecesores permiten reconstruirlo.
     *
     * Post: devuelve el camino ordenado desde el origen
     * hasta el destino.
     *
     * @param predecesores vertices anteriores del camino.
     * @param origen vertice inicial.
     * @param destino vertice final.
     * @return camino reconstruido.
     *
     * Complejidad temporal: O(V).
     * Complejidad espacial: O(V).
     */
    private List<V> reconstruirCamino(
            Map<V, V> predecesores, V origen, V destino) {

        List<V> camino = new ArrayList<>();

        V actual = destino;

        while (!actual.equals(origen)) {
            camino.add(actual);
            actual = predecesores.get(actual);
        }

        camino.add(origen);

        Collections.reverse(camino);

        return camino;
    }
}
