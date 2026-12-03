package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.estructuras;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ColaPrioridadTest {

    @Test
    void consultarLosElementosNoModificaLaCola() {
        ColaPrioridad<Integer> cola = new ColaPrioridad<>();

        cola.insertar(10);
        cola.insertar(3);
        cola.insertar(7);

        List<Integer> elementos = cola.elementos();

        assertEquals(3, elementos.size());

        assertTrue(elementos.containsAll(
                List.of(3, 7, 10)
        ));

        assertEquals(3, cola.quitarProximo());
        assertEquals(7, cola.quitarProximo());
        assertEquals(10, cola.quitarProximo());

        assertTrue(cola.estaVacia());
    }

    @Test
    void losElementosSalenEnOrdenDePrioridad() {
        ColaPrioridad<Integer> cola = new ColaPrioridad<>();

        cola.insertar(5);
        cola.insertar(1);
        cola.insertar(3);

        assertEquals(1, cola.quitarProximo());
        assertEquals(3, cola.quitarProximo());
        assertEquals(5, cola.quitarProximo());
    }

    @Test
    void devuelveUnaInstantaneaInmutableEIndependiente() {
        ColaPrioridad<Integer> cola = new ColaPrioridad<>();

        cola.insertar(5);

        List<Integer> instantanea = cola.elementos();

        cola.insertar(10);
        cola.quitarProximo();

        assertEquals(List.of(5), instantanea);
        assertEquals(List.of(10), cola.elementos());

        assertThrows(
                UnsupportedOperationException.class,
                instantanea::clear
        );
    }

    @Test
    void verProximoNoQuitaElElemento() {
        ColaPrioridad<Integer> cola = new ColaPrioridad<>();

        cola.insertar(7);
        cola.insertar(2);

        assertEquals(2, cola.verProximo());
        assertEquals(2, cola.quitarProximo());
        assertEquals(7, cola.verProximo());
    }

    @Test
    void quitarDeUnaColaVaciaInterrumpe() {
        ColaPrioridad<Integer> cola = new ColaPrioridad<>();

        assertThrows(IllegalStateException.class, cola::quitarProximo);
    }

    @Test
    void insertarMuchosElementosMantieneElOrden() {
        ColaPrioridad<Integer> cola = new ColaPrioridad<>();
        List<Integer> salida = new ArrayList<>();

        for (int numero : new int[] { 9, 4, 7, 1, 8, 2, 6, 3, 5 }) {
            cola.insertar(numero);
        }
        while (!cola.estaVacia()) {
            salida.add(cola.quitarProximo());
        }

        assertEquals(List.of(1, 2, 3, 4, 5, 6, 7, 8, 9), salida);
    }

    @Test
    void ordenaConComparadorExterno() {
        // un record de prueba sin Comparable: el comparador define la prioridad
        record Tarea(String nombre, int prioridad) {}
        ColaPrioridad<Tarea> cola = new ColaPrioridad<>(java.util.Comparator.comparingInt(Tarea::prioridad));

        cola.insertar(new Tarea("baja", 30));
        cola.insertar(new Tarea("alta", 1));
        cola.insertar(new Tarea("media", 10));

        assertEquals("alta", cola.quitarProximo().nombre());
        assertEquals("media", cola.quitarProximo().nombre());
        assertEquals("baja", cola.quitarProximo().nombre());
    }

    @Test
    void ordenaInversoConComparadorExterno() {
        ColaPrioridad<Integer> cola = new ColaPrioridad<>(java.util.Comparator.<Integer>reverseOrder());
        cola.insertar(1);
        cola.insertar(5);
        cola.insertar(3);

        assertEquals(5, cola.quitarProximo());
        assertEquals(3, cola.quitarProximo());
        assertEquals(1, cola.quitarProximo());
    }
}
