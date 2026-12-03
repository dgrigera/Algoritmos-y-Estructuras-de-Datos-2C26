package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.estructuras;

import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;

/**
 * Cola de prioridad genérica basada en la API de Java.
 * Los elementos salen según su orden natural o según
 * el comparador proporcionado al construir la cola.
 *
 * @param <T> tipo de elemento almacenado.
 */
public class ColaPrioridad<T> {

    private final Queue<T> elementos;

    /** Crea la cola con el orden natural de los elementos. */
    public ColaPrioridad() {
        this(null);
    }

    /**
     * Crea la cola con el criterio de prioridad definido
     * por el comparador recibido.
     * Si es null, utiliza el orden natural de los elementos.
     *
     * @param comparador criterio de ordenamiento.
     */
    public ColaPrioridad(Comparator<T> comparador) {
        this.elementos = new PriorityQueue<>(comparador);
    }

    /**
     * Incorpora un elemento a la cola.
     *
     * @param elemento elemento no nulo a insertar.
     */
    public void insertar(T elemento) {
        elementos.add(elemento);
    }

    /**
     * Devuelve una copia de los elementos almacenados en la cola,
     * sin retirarlos ni modificar su estado.
     * <p>
     * No garantiza que los elementos estén ordenados por prioridad.
     *
     * @return copia inmodificable de los elementos almacenados.
     */
    public List<T> elementos() {
        return List.copyOf(elementos);
    }

    /**
     * Devuelve el elemento de mayor prioridad sin quitarlo.
     *
     * @return próximo elemento de la cola.
     * @throws IllegalStateException si la cola está vacía.
     */
    public T verProximo() {
        validarNoVacia();
        return elementos.peek();
    }

    /**
     * Quita y devuelve el elemento de mayor prioridad.
     *
     * @return próximo elemento de la cola.
     * @throws IllegalStateException si la cola está vacía.
     */
    public T quitarProximo() {
        validarNoVacia();
        return elementos.poll();
    }

    /**
     * Indica si la cola no contiene elementos.
     *
     * @return true si está vacía, false en caso contrario.
     */
    public boolean estaVacia() {
        return elementos.isEmpty();
    }

    /** Interrumpe con una excepción si la cola está vacía. */
    private void validarNoVacia() {
        if (elementos.isEmpty()) {
            throw new IllegalStateException("La cola de prioridad esta vacia");
        }
    }
}
