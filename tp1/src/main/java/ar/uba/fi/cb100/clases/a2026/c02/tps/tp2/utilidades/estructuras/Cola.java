package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.estructuras;

import java.util.ArrayDeque;
import java.util.Deque;

public class Cola<T> {

    private final Deque<T> elementos;

    public Cola() {
        elementos = new ArrayDeque<>();
    }

    public void encolar(T elemento) {
        elementos.addLast(elemento);
    }

    public T desencolar() {
        if (estaVacia()) {
            throw new IllegalStateException("La cola está vacía");
        }
        return elementos.removeFirst();
    }

    public boolean estaVacia() {
        return elementos.isEmpty();
    }

    public T verPrimero() {
        if (estaVacia()) {
            throw new IllegalStateException("La cola está vacía");
        }
        return elementos.getFirst();
    }

    public int tamanio() {
        return elementos.size();
    }
}