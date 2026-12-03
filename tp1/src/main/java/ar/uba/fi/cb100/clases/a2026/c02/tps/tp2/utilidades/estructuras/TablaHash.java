package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.estructuras;

import java.util.HashMap;
import java.util.Map;

/**
 * Tabla hash genérica basada en la API de Java.
 *
 * @param <K> tipo de las claves.
 * @param <V> tipo de los valores.
 */
public class TablaHash<K, V> {

    private final Map<K, V> tabla;

    public TablaHash() {
        this.tabla = new HashMap<>();
    }

    public void reservar(K clave, V valor) {
        tabla.put(clave, valor);
    }

    public V obtener(K clave) {
        return tabla.get(clave);
    }

    public boolean contiene(K clave) {
        return tabla.containsKey(clave);
    }

    public int cantidad() {
        return tabla.size();
    }
}
