package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.estructuras;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ArbolAVLTest {

    @Test
    void arbolNuevoEstaVacio() {
        ArbolAVL<Integer> arbol = new ArbolAVL<>();

        assertTrue(arbol.estaVacio());
        assertEquals(0, arbol.tamanio());
    }

    @Test
    void insertarElementosActualizaTamanio() {
        ArbolAVL<Integer> arbol = new ArbolAVL<>();

        arbol.insertar(30);
        arbol.insertar(20);
        arbol.insertar(10);

        assertEquals(3, arbol.tamanio());
        assertFalse(arbol.estaVacio());

        assertTrue(arbol.buscar(30));
        assertTrue(arbol.buscar(20));
        assertTrue(arbol.buscar(10));
    }

    @Test
    void insertarDuplicadosNoAumentaTamanio() {
        ArbolAVL<Integer> arbol = new ArbolAVL<>();

        arbol.insertar(20);
        arbol.insertar(10);
        arbol.insertar(30);

        // Intentamos insertar elementos que ya existen.
        arbol.insertar(20);
        arbol.insertar(10);

        // El árbol debe conservar solamente 3 elementos.
        assertEquals(3, arbol.tamanio());

        // Comprobamos que los elementos siguen disponibles.
        assertTrue(arbol.buscar(10));
        assertTrue(arbol.buscar(20));
        assertTrue(arbol.buscar(30));

        // Comprobamos que no hay valores repetidos.
        assertEquals(
                List.of(10, 20, 30),
                arbol.recorrerEnOrden()
        );
    }

    @Test
    void buscarElementosExistentesEInexistentes() {
        ArbolAVL<Integer> arbol = new ArbolAVL<>();

        arbol.insertar(40);
        arbol.insertar(20);
        arbol.insertar(60);
        arbol.insertar(10);
        arbol.insertar(30);

        // Elementos que existen.
        assertTrue(arbol.buscar(40));
        assertTrue(arbol.buscar(10));
        assertTrue(arbol.buscar(30));

        // Elementos que no existen.
        assertFalse(arbol.buscar(50));
        assertFalse(arbol.buscar(100));
        assertFalse(arbol.buscar(5));

        // Buscar no debe modificar el árbol.
        assertEquals(5, arbol.tamanio());
    }

    @Test
    void eliminarNodoHoja() {
        ArbolAVL<Integer> arbol = new ArbolAVL<>();

        arbol.insertar(20);
        arbol.insertar(10);
        arbol.insertar(30);

        // Eliminamos el nodo 10, que no tiene hijos.
        arbol.eliminar(10);

        // El elemento eliminado ya no debe existir.
        assertFalse(arbol.buscar(10));

        // Los demás elementos deben conservarse.
        assertTrue(arbol.buscar(20));
        assertTrue(arbol.buscar(30));

        // El tamaño debe disminuir en uno.
        assertEquals(2, arbol.tamanio());

        // Los elementos restantes deben seguir ordenados.
        assertEquals(
                List.of(20, 30),
                arbol.recorrerEnOrden()
        );
    }

    @Test
    void eliminarNodoConUnHijo() {
        ArbolAVL<Integer> arbol = new ArbolAVL<>();

        arbol.insertar(20);
        arbol.insertar(10);
        arbol.insertar(30);
        arbol.insertar(40);

        // Eliminamos el nodo 30, que tiene un solo hijo.
        arbol.eliminar(30);

        // El nodo eliminado ya no debe existir.
        assertFalse(arbol.buscar(30));

        // Los demás elementos deben conservarse.
        assertTrue(arbol.buscar(20));
        assertTrue(arbol.buscar(10));
        assertTrue(arbol.buscar(40));

        // El tamaño debe disminuir de 4 a 3.
        assertEquals(3, arbol.tamanio());

        // El recorrido debe mantener los elementos ordenados.
        assertEquals(
                List.of(10, 20, 40),
                arbol.recorrerEnOrden()
        );
    }

    @Test
    void eliminarNodoConDosHijos() {
        ArbolAVL<Integer> arbol = new ArbolAVL<>();

        arbol.insertar(40);
        arbol.insertar(20);
        arbol.insertar(60);
        arbol.insertar(10);
        arbol.insertar(30);
        arbol.insertar(50);
        arbol.insertar(70);

        // Eliminamos la raíz, que tiene dos hijos.
        arbol.eliminar(40);

        // El elemento eliminado ya no debe existir.
        assertFalse(arbol.buscar(40));

        // Los demás elementos deben conservarse.
        assertTrue(arbol.buscar(10));
        assertTrue(arbol.buscar(20));
        assertTrue(arbol.buscar(30));
        assertTrue(arbol.buscar(50));
        assertTrue(arbol.buscar(60));
        assertTrue(arbol.buscar(70));

        // El tamaño debe disminuir de 7 a 6.
        assertEquals(6, arbol.tamanio());

        // Los elementos deben continuar ordenados.
        assertEquals(
                List.of(10, 20, 30, 50, 60, 70),
                arbol.recorrerEnOrden()
        );
    }

    @Test
    void eliminarElementoInexistente() {
        ArbolAVL<Integer> arbol = new ArbolAVL<>();

        arbol.insertar(20);
        arbol.insertar(10);
        arbol.insertar(30);

        // Intentamos eliminar un elemento que no existe.
        arbol.eliminar(50);

        // El tamaño no debe cambiar.
        assertEquals(3, arbol.tamanio());

        // Los elementos originales deben seguir existiendo.
        assertTrue(arbol.buscar(10));
        assertTrue(arbol.buscar(20));
        assertTrue(arbol.buscar(30));

        // El recorrido debe permanecer igual.
        assertEquals(
                List.of(10, 20, 30),
                arbol.recorrerEnOrden()
        );
    }

    @Test
    void rotacionSimpleDerecha() {
        ArbolAVL<Integer> arbol = new ArbolAVL<>();

        arbol.insertar(30);
        arbol.insertar(20);
        arbol.insertar(10);

        // Los tres elementos deben conservarse.
        assertEquals(3, arbol.tamanio());

        assertTrue(arbol.buscar(10));
        assertTrue(arbol.buscar(20));
        assertTrue(arbol.buscar(30));

        // El recorrido debe seguir ordenado.
        assertEquals(
                List.of(10, 20, 30),
                arbol.recorrerEnOrden()
        );
    }

    @Test
    void rotacionSimpleIzquierda() {
        ArbolAVL<Integer> arbol = new ArbolAVL<>();

        arbol.insertar(10);
        arbol.insertar(20);
        arbol.insertar(30);

        // Los tres elementos deben conservarse.
        assertEquals(3, arbol.tamanio());

        assertTrue(arbol.buscar(10));
        assertTrue(arbol.buscar(20));
        assertTrue(arbol.buscar(30));

        // El recorrido debe seguir ordenado.
        assertEquals(
                List.of(10, 20, 30),
                arbol.recorrerEnOrden()
        );
    }

    @Test
    void rotacionDobleIzquierdaDerecha() {
        ArbolAVL<Integer> arbol = new ArbolAVL<>();

        arbol.insertar(30);
        arbol.insertar(10);
        arbol.insertar(20);

        // Los tres elementos deben conservarse.
        assertEquals(3, arbol.tamanio());

        assertTrue(arbol.buscar(10));
        assertTrue(arbol.buscar(20));
        assertTrue(arbol.buscar(30));

        // El recorrido debe mantener los elementos ordenados.
        assertEquals(
                List.of(10, 20, 30),
                arbol.recorrerEnOrden()
        );
    }

    @Test
    void rotacionDobleDerechaIzquierda() {
        ArbolAVL<Integer> arbol = new ArbolAVL<>();

        arbol.insertar(10);
        arbol.insertar(30);
        arbol.insertar(20);

        assertEquals(3, arbol.tamanio());

        assertTrue(arbol.buscar(10));
        assertTrue(arbol.buscar(20));
        assertTrue(arbol.buscar(30));

        assertEquals(
                List.of(10, 20, 30),
                arbol.recorrerEnOrden()
        );
    }

    @Test
    void arbolMantieneAlturaBalanceada() {
        ArbolAVL<Integer> arbol = new ArbolAVL<>();

        // Insertamos números ordenados para provocar rotaciones.
        for (int i = 1; i <= 7; i++) {
            arbol.insertar(i);
        }

        assertEquals(7, arbol.tamanio());

        assertEquals(
                List.of(1, 2, 3, 4, 5, 6, 7),
                arbol.recorrerEnOrden()
        );

        // Verificamos que todos los elementos sean accesibles.
        for (int i = 1; i <= 7; i++) {
            assertTrue(arbol.buscar(i));
        }
    }

    @Test
    void arbolSeBalanceaDespuesDeEliminar() {
        ArbolAVL<Integer> arbol = new ArbolAVL<>();

        arbol.insertar(40);
        arbol.insertar(20);
        arbol.insertar(60);
        arbol.insertar(10);
        arbol.insertar(30);
        arbol.insertar(50);
        arbol.insertar(70);
        arbol.insertar(5);

        // Eliminamos elementos para modificar la estructura.
        arbol.eliminar(70);
        arbol.eliminar(60);
        arbol.eliminar(50);

        assertEquals(5, arbol.tamanio());

        assertEquals(
                List.of(5, 10, 20, 30, 40),
                arbol.recorrerEnOrden()
        );

        assertFalse(arbol.buscar(70));
        assertFalse(arbol.buscar(60));
        assertFalse(arbol.buscar(50));

        assertTrue(arbol.buscar(5));
        assertTrue(arbol.buscar(10));
        assertTrue(arbol.buscar(20));
        assertTrue(arbol.buscar(30));
        assertTrue(arbol.buscar(40));
    }

    @Test
    void verificarAlturaDespuesDeRotaciones() {
        ArbolAVL<Integer> arbol = new ArbolAVL<>();

        for (int i = 1; i <= 7; i++) {
            arbol.insertar(i);
        }

        assertEquals(3, arbol.alturaArbol());
    }

    @Test
    void obtenerElementoExistente() {
        ArbolAVL<Integer> arbol = new ArbolAVL<>();

        arbol.insertar(20);
        arbol.insertar(10);
        arbol.insertar(30);

        assertEquals(10, arbol.obtener(10));
        assertEquals(20, arbol.obtener(20));
        assertEquals(30, arbol.obtener(30));
    }

    @Test
    void obtenerElementoInexistenteDevuelveNull() {
        ArbolAVL<Integer> arbol = new ArbolAVL<>();

        arbol.insertar(20);
        arbol.insertar(10);

        assertNull(arbol.obtener(50));
    }

    @Test
    void obtenerEnArbolVacioDevuelveNull() {
        ArbolAVL<Integer> arbol = new ArbolAVL<>();

        assertNull(arbol.obtener(10));
    }

    @Test
    void obtenerNoModificaElArbol() {
        ArbolAVL<Integer> arbol = new ArbolAVL<>();

        arbol.insertar(20);
        arbol.insertar(10);
        arbol.insertar(30);

        int alturaAnterior = arbol.alturaArbol();

        arbol.obtener(10);
        arbol.obtener(50);

        assertEquals(3, arbol.tamanio());
        assertEquals(alturaAnterior, arbol.alturaArbol());
    }

    @Test
    void obtenerDevuelveLaReferenciaAlElementoAlmacenado() {
        ArbolAVL<String> arbol = new ArbolAVL<>();

        String original = new String("jugador");
        String buscado = new String("jugador");

        arbol.insertar(original);

        assertSame(original, arbol.obtener(buscado));
    }

}