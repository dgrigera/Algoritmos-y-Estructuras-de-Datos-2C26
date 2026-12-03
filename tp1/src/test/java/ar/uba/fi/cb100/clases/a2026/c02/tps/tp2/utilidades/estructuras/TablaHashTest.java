package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.estructuras;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TablaHashTest {

    @Test
    void guardarYObtenerUnElemento() {
        TablaHash<String, Integer> tabla = new TablaHash<>();

        tabla.reservar("espada", 1);

        assertEquals(1, tabla.obtener("espada"));
    }

    @Test
    void actualizarUnElementoExistente() {
        TablaHash<String, Integer> tabla = new TablaHash<>();

        tabla.reservar("espada", 1);
        tabla.reservar("espada", 5);

        assertEquals(5, tabla.obtener("espada"));
    }

    @Test
    void obtenerClaveInexistenteDevuelveNull() {
        TablaHash<String, Integer> tabla = new TablaHash<>();

        assertNull(tabla.obtener("arco"));
    }

    @Test
    void contieneRespondeTrueSoloSiLaClaveEsta() {
        TablaHash<String, Integer> tabla = new TablaHash<>();

        tabla.reservar("espada", 1);

        assertTrue(tabla.contiene("espada"));
        assertFalse(tabla.contiene("arco"));
    }

    @Test
    void guardarDosClavesConColision() {
        TablaHash<String, Integer> tabla = new TablaHash<>();

        tabla.reservar("Aa", 10);
        tabla.reservar("BB", 20);

        assertEquals(10, tabla.obtener("Aa"));
        assertEquals(20, tabla.obtener("BB"));
    }

    @Test
    void actualizarClaveConColision() {
        TablaHash<String, Integer> tabla = new TablaHash<>();

        tabla.reservar("Aa", 10);
        tabla.reservar("BB", 20);

        tabla.reservar("Aa", 50);

        assertEquals(50, tabla.obtener("Aa"));
        assertEquals(20, tabla.obtener("BB"));
    }

    @Test
    void actualizarNoAumentaLaCantidad() {
        TablaHash<String, Integer> tabla = new TablaHash<>();

        tabla.reservar("espada", 1);
        tabla.reservar("escudo", 2);
        tabla.reservar("espada", 5);

        assertEquals(2, tabla.cantidad());
    }

    @Test
    void tablaNuevaTieneCantidadCero() {
        TablaHash<String, Integer> tabla = new TablaHash<>();

        assertEquals(0, tabla.cantidad());
    }

    @Test
    void guardarVariasClavesYRecuperarSusValores() {
        TablaHash<String, Integer> tabla = new TablaHash<>();

        for (int i = 0; i < 100; i++) {
            tabla.reservar("clave" + i, i);
        }

        assertEquals(100, tabla.cantidad());

        for (int i = 0; i < 100; i++) {
            assertEquals(i, tabla.obtener("clave" + i));
        }
    }
}