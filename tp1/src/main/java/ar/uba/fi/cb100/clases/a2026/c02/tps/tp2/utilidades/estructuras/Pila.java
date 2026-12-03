package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.estructuras;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Pila genérica basada en la API de Java.
 * Respeta el criterio LIFO.
 *
 * @param <T> tipo de elemento que almacena la pila.
 */
public class Pila<T> {

    private final Deque<T> elementos;

    public Pila() {
        this.elementos = new ArrayDeque<>();
    }

    public void apilar(T elemento) {
        elementos.push(elemento);
    }

    public boolean estaVacia() {
        return elementos.isEmpty();
    }

    public T desapilar() {
        if (estaVacia()) {
            throw new IllegalStateException("La pila está vacía");
        }
        return elementos.pop();
    }

    public T verTope() {
        if (estaVacia()) {
            throw new IllegalStateException("La pila está vacía");
        }
        return elementos.peek();
    }

    public int tamanio() {
        return elementos.size();
    }
}