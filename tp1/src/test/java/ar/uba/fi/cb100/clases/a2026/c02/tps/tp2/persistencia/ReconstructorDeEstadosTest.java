package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.persistencia;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.Juego;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.Juego.Direccion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Eventos;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Conexion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.conexiones.Escalera;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Catalogo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Entidad;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Proteccion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres.CofreDePuntos;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.Guardian;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.Ladron;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.Monstruo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Mazmorra;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Tablero;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Ubicacion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Dificultad;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Partida;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.persistencia.estados.EstadoDePartida;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.ConfiguracionesDePrueba;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReconstructorDeEstadosTest {

    private static final int ENERGIA_INICIAL = 100;
    private static final String NOMBRE_JUGADOR = "Jugador de prueba";

    private static final Posicion POSICION_ESCALERA = new Posicion(2, 2);

    private static final Ubicacion EXTREMO_INFERIOR = new Ubicacion(0, 0, POSICION_ESCALERA);
    private static final Ubicacion EXTREMO_SUPERIOR = new Ubicacion(0, 1, POSICION_ESCALERA);

    private final Catalogo catalogo = new Catalogo();

    @Test
    void conservaElEstadoEnUnRecorridoDeIdaYVuelta() {
        Partida original = crearPartidaDePrueba();

        EstadoDePartida antes = ExtractorDeEstados.desde(original);

        Partida restaurada = ReconstructorDeEstados.desde(antes, catalogo);

        EstadoDePartida despues = ExtractorDeEstados.desde(restaurada);

        assertEquals(antes, despues);

        assertEquals(
                antes,
                ExtractorDeEstados.desde(original)
        );

        assertEquals(
                original.puntaje(),
                restaurada.puntaje()
        );

        assertFalse(restaurada.terminada());
    }

    @Test
    void conservaLosAtributosLasPosicionesYElOrdenDeLosMonstruos() {
        Partida original = crearPartidaDePrueba();

        Partida restaurada = reconstruir(original);

        Plano superior = restaurada.mazmorra().tablero(0).piso(1);

        List<Monstruo> monstruos = superior.monstruos();

        assertEquals(2, monstruos.size());

        Guardian guardian = assertInstanceOf(
                Guardian.class,
                monstruos.get(0)
        );

        Ladron ladron = assertInstanceOf(
                Ladron.class,
                monstruos.get(1)
        );

        assertAll(
                "Estado del guardián",

                () -> assertEquals(
                        Guardian.NOMBRE_EN_CATALOGO,
                        guardian.tipo()
                ),

                () -> assertEquals(
                        5,
                        guardian.obtenerRadio()
                ),

                () -> assertEquals(
                        new Posicion(2, 3),
                        guardian.obtenerPosicionInicial()
                ),

                () -> assertEquals(
                        new Posicion(2, 1),
                        guardian.localizar()
                ),

                () -> assertTrue(
                        guardian.estaDormido()
                )
        );

        assertAll(
                "Estado del ladrón",

                () -> assertEquals(
                        Ladron.NOMBRE_EN_CATALOGO,
                        ladron.tipo()
                ),

                () -> assertEquals(
                        "BRUJULA",
                        ladron.atributos().get("objetoQueRoba")
                ),

                () -> assertEquals(
                        new Posicion(3, 1),
                        ladron.obtenerPosicionInicial()
                ),

                () -> assertEquals(
                        new Posicion(1, 2),
                        ladron.localizar()
                ),

                () -> assertFalse(
                        ladron.estaDormido()
                )
        );
    }

    @Test
    void restableceLasReferenciasEspacialesDeLasEntidades() {
        Partida original = crearPartidaDePrueba();

        Partida restaurada = reconstruir(original);

        Mazmorra mazmorra = restaurada.mazmorra();

        comprobarUbicacion(mazmorra, restaurada.heroe());

        for (Tablero tablero : mazmorra.tableros()) {
            for (Plano plano : tablero.pisos()) {

                for (Monstruo monstruo : plano.monstruos()) {
                    comprobarUbicacion(mazmorra, monstruo);

                    assertSame(
                            plano,
                            monstruo.celda().plano()
                    );
                }

                for (int fila = 0;
                     fila < plano.filas();
                     fila++) {

                    for (int columna = 0;
                         columna < plano.columnas();
                         columna++) {

                        Posicion posicion = new Posicion(fila, columna);

                        Celda celda = plano.obtenerCelda(posicion);

                        assertSame(plano, celda.plano());

                        for (Entidad entidad : celda.entidades()) {
                            assertSame(celda, entidad.celda());
                            comprobarUbicacion(mazmorra, entidad);
                        }
                    }
                }
            }
        }
    }

    @Test
    void restableceLasConexionesDelMundo() {
        Partida original = crearPartidaDePrueba();

        Partida restaurada = reconstruir(original);

        Mazmorra mazmorra = restaurada.mazmorra();

        assertEquals(2, mazmorra.conexiones().size());

        Escalera inferior = assertInstanceOf(
                Escalera.class,
                mazmorra.celdaEn(EXTREMO_INFERIOR)
        );

        Escalera superior = assertInstanceOf(
                Escalera.class,
                mazmorra.celdaEn(EXTREMO_SUPERIOR)
        );

        Conexion subida = inferior.conexion();
        Conexion bajada = superior.conexion();

        assertAll(
                "Conexión ascendente",

                () -> assertEquals(
                        EXTREMO_INFERIOR,
                        subida.origen()
                ),

                () -> assertEquals(
                        EXTREMO_SUPERIOR,
                        subida.destino()
                ),

                () -> assertSame(
                        mazmorra,
                        subida.mazmorra()
                ),

                () -> assertSame(
                        superior,
                        subida.resolverDestino()
                )
        );

        assertAll(
                "Conexión descendente",

                () -> assertEquals(
                        EXTREMO_SUPERIOR,
                        bajada.origen()
                ),

                () -> assertEquals(
                        EXTREMO_INFERIOR,
                        bajada.destino()
                ),

                () -> assertSame(
                        mazmorra,
                        bajada.mazmorra()
                ),

                () -> assertSame(
                        inferior,
                        bajada.resolverDestino()
                )
        );

        assertTrue(
                mazmorra.conexiones().contains(subida)
        );

        assertTrue(
                mazmorra.conexiones().contains(bajada)
        );

        assertNotSame(
                original.mazmorra().celdaEn(EXTREMO_INFERIOR),
                inferior
        );

        assertNotSame(
                original.mazmorra().celdaEn(EXTREMO_SUPERIOR),
                superior
        );
    }

    @Test
    void reconstruyeUnModeloIndependienteDelOriginal() {
        Partida original = crearPartidaDePrueba();

        EstadoDePartida antes = ExtractorDeEstados.desde(original);

        Partida restaurada = reconstruir(original);

        assertAll(
                "Independencia de instancias",

                () -> assertNotSame(
                        original,
                        restaurada
                ),

                () -> assertNotSame(
                        original.mazmorra(),
                        restaurada.mazmorra()
                ),

                () -> assertNotSame(
                        original.heroe(),
                        restaurada.heroe()
                ),

                () -> assertNotSame(
                        original.agenda(),
                        restaurada.agenda()
                ),

                () -> assertNotSame(
                        original.estadisticas(),
                        restaurada.estadisticas()
                ),

                () -> assertNotSame(
                        original.heroe().celda(),
                        restaurada.heroe().celda()
                )
        );

        restaurada.heroe().disminuirEnergia(10);

        restaurada.heroe().anadirAlInventario("LLAVE", 3);

        restaurada.heroe().quitarProteccionDe(Proteccion.LAVA);

        restaurada.agenda().avanzarPaso();

        restaurada.planoActual().marcarTodoVisitado();

        restaurada.estadisticas().registrarCofreAbierto();

        Plano superior = restaurada.mazmorra().tablero(0).piso(1);

        superior.monstruos().getFirst().despertar();

        assertEquals(
                antes,
                ExtractorDeEstados.desde(original)
        );

        assertNotEquals(
                antes,
                ExtractorDeEstados.desde(restaurada)
        );
    }

    /**
     * Extrae y reconstruye una partida sin realizar
     * operaciones de almacenamiento.
     */
    private Partida reconstruir(Partida partida) {
        return ReconstructorDeEstados.desde(
                ExtractorDeEstados.desde(partida),
                catalogo
        );
    }

    /**
     * Comprueba que una entidad pertenece efectivamente
     * a la celda identificada por su ubicación global.
     */
    private void comprobarUbicacion(Mazmorra mazmorra, Entidad entidad) {

        Ubicacion ubicacion = entidad.obtenerUbicacion();

        assertNotNull(ubicacion);
        assertNotNull(entidad.celda());

        Celda celda = mazmorra.celdaEn(ubicacion);

        assertSame(celda, entidad.celda());

        assertEquals(
                ubicacion.posicion(),
                entidad.localizar()
        );

        assertTrue(
                celda.entidades().contains(entidad)
        );
    }

    /**
     * Construye una partida avanzada y determinista
     * que reúne diferentes componentes del modelo.
     * <p>
     * Incluye dos pisos conectados, cofres abiertos
     * y pendientes, monstruos parametrizados,
     * posiciones visitadas, inventario, protecciones
     * y eventos temporales.
     */
    private Partida crearPartidaDePrueba() {
        Plano inferior = new Plano(new String[] {
                "#####",
                "#E..#",
                "#...#",
                "#.~^#",
                "#####"
        });

        Plano superior = new Plano(new String[] {
                "#####",
                "#E..#",
                "#...#",
                "#..S#",
                "#####"
        });

        Mazmorra mazmorra = new Mazmorra();

        mazmorra.agregarTablero(
                List.of(inferior, superior)
        );

        mazmorra.agregarConexion(
                new Escalera(POSICION_ESCALERA),
                EXTREMO_INFERIOR,
                EXTREMO_SUPERIOR
        );

        mazmorra.agregarConexion(
                new Escalera(POSICION_ESCALERA),
                EXTREMO_SUPERIOR,
                EXTREMO_INFERIOR
        );

        inferior.agregarCofre(
                new CofreDePuntos(),
                new Posicion(1, 2)
        );

        superior.agregarCofre(
                new CofreDePuntos(),
                new Posicion(1, 3)
        );

        Guardian guardian = new Guardian(
                new Posicion(2, 3),
                5
        );

        Ladron ladron = new Ladron(
                new Posicion(3, 1),
                "BRUJULA"
        );

        superior.agregarMonstruo(guardian);
        superior.agregarMonstruo(ladron);

        guardian.ubicarseEn(
                superior.obtenerCelda(
                        new Posicion(2, 1)
                )
        );

        ladron.ubicarseEn(
                superior.obtenerCelda(
                        new Posicion(1, 2)
                )
        );

        mazmorra.finalizarRestauracion();

        Partida partida = Partida.nueva(
                mazmorra,
                NOMBRE_JUGADOR,
                Dificultad.MEDIO,
                ConfiguracionesDePrueba.conEnergia(
                        ENERGIA_INICIAL
                )
        );

        Juego juego = new Juego(partida);

        juego.mover(Direccion.DERECHA);

        partida.heroe().disminuirEnergia(20);

        partida.heroe().anadirAlInventario("LLAVE", 3);
        partida.heroe().anadirAlInventario("BRUJULA", 1);

        partida.heroe().protegerDe(Proteccion.LAVA);

        guardian.dormir();

        partida.agenda().programar(
                partida.paso() + 10,
                Eventos.despertarMonstruo(
                        superior.ubicacionDe(
                                guardian.obtenerPosicionInicial()
                        )
                )
        );

        partida.agenda().programar(
                partida.paso() + 20,
                Eventos.vencerProteccion(Proteccion.LAVA)
        );

        inferior.marcarVisitada(new Posicion(1, 1));
        inferior.marcarVisitada(new Posicion(1, 2));
        inferior.marcarVisitada(new Posicion(2, 2));

        superior.marcarVisitada(new Posicion(2, 2));

        return partida;
    }
}
