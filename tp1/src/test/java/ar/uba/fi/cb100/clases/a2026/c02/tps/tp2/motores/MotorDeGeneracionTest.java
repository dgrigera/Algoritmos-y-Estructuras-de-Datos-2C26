package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.motores;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Partida;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.configuracion.ConfiguracionDeDificultad;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres.Cofre;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Mazmorra;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Dificultad;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion.GeneradorVitaliciosDeClaude;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion.Generador;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion.GeneradorDeLaberinto;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.ConfiguracionesDePrueba;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MotorDeGeneracionTest {

    private static final String JSON_VALIDO = """
            {
              "version": 1,
              "dificultad": "FACIL",
              "filas": 8,
              "columnas": 9,
              "semilla": 12345,
              "cofres": 2,
              "monstruos": 3,
              "conSalida": true
            }
            """;

    private static final long SEMILLA = 12345;
    private static final int ENERGIA_INICIAL = 100;

    private final MotorDeGeneracion motor = new MotorDeGeneracion();

    @Test
    void generaSimbolosConLasDimensionesSolicitadas() {
        String[] simbolos = motor.generarSimbolos(JSON_VALIDO);

        assertEquals(8, simbolos.length);

        for (String fila : simbolos) {
            assertEquals(9, fila.length());
        }
    }

    @Test
    void losMismosParametrosGeneranLosMismosSimbolos() {
        String[] primero = motor.generarSimbolos(JSON_VALIDO);
        String[] segundo = motor.generarSimbolos(JSON_VALIDO);

        assertArrayEquals(primero, segundo);
    }

    @Test
    void rechazaParametrosInvalidos() {
        assertThrows(IllegalArgumentException.class,
                () -> motor.generarSimbolos("{}"));
    }

    @Test
    void generaUnPlanoConEntrada() {
        Plano plano = motor.generarPlano(JSON_VALIDO, SEMILLA);

        assertNotNull(plano.posicionDeEntrada());
    }

    @Test
    void generaUnPlanoConLaCantidadDeMonstruosSolicitada() {
        Plano plano = motor.generarPlano(JSON_VALIDO, SEMILLA);

        assertEquals(3, plano.monstruos().size());
    }

    @Test
    void generaUnaMazmorraConUnPrimerPlano() {
        Mazmorra mazmorra = motor.generarMazmorra(
                JSON_VALIDO, SEMILLA);

        assertNotNull(mazmorra.tablero(0).piso(0));
    }

    @Test
    void generaUnaPartidaQueTodaviaNoTermino() {
        Partida partida = motor.generarPartida(
                ConfiguracionesDePrueba.conEnergia(100),
                Dificultad.FACIL,
                "Jugador de prueba"
        );

        assertFalse(partida.ganada());
        assertFalse(partida.perdida());
    }

    @Test
    void generaMazmorraDeDificultadFacil() {
        ConfiguracionDeDificultad configuracion =
                new ConfiguracionDeDificultad(1, 1, 25, 40, 12, 4);

        Mazmorra mazmorra = motor.generarMazmorra(
                Dificultad.FACIL, configuracion, SEMILLA);

        assertEquals(1, mazmorra.tableros().size());
        assertEquals(1, mazmorra.tablero(0).cantidadDePisos());

        Plano plano = mazmorra.tablero(0).piso(0);

        assertEquals(25, plano.filas());
        assertEquals(40, plano.columnas());

        assertEquals(4, plano.monstruos().size());
        assertEquals(12, contarCofres(plano));
        assertEquals(1, contarSalidas(plano));
    }

    @Test
    void generaMazmorraDeDificultadMedia() {
        ConfiguracionDeDificultad configuracion =
                new ConfiguracionDeDificultad(1, 3, 15, 20, 6, 6);

        Mazmorra mazmorra = motor.generarMazmorra(
                Dificultad.MEDIO, configuracion, SEMILLA);

        assertEquals(1, mazmorra.tableros().size());
        assertEquals(3, mazmorra.tablero(0).cantidadDePisos());

        for (int p = 0; p < 3; p++) {
            Plano plano = mazmorra.tablero(0).piso(p);

            assertEquals(15, plano.filas());
            assertEquals(20, plano.columnas());

            assertEquals(2, plano.monstruos().size());
            assertEquals(2, contarCofres(plano));
        }
    }

    @Test
    void generaMazmorraDeDificultadDificil() {
        ConfiguracionDeDificultad configuracion =
                new ConfiguracionDeDificultad(3, 3, 15, 20, 3, 10);

        Mazmorra mazmorra = motor.generarMazmorra(
                Dificultad.DIFICIL, configuracion, SEMILLA);

        assertEquals(3, mazmorra.tableros().size());

        int cantidadMonstruos = 0;

        for (int t = 0; t < 3; t++) {

            assertEquals(3, mazmorra.tablero(t).cantidadDePisos());

            for (int p = 0; p < 3; p++) {
                Plano plano = mazmorra.tablero(t).piso(p);

                assertEquals(15, plano.filas());
                assertEquals(20, plano.columnas());

                cantidadMonstruos += plano.monstruos().size();
            }
        }

        assertEquals(10, cantidadMonstruos);
    }

    @Test
    void distribuyeCofresEnDificultadDificil() {
        ConfiguracionDeDificultad configuracion =
                new ConfiguracionDeDificultad(3, 3, 15, 20, 3, 10);

        Mazmorra mazmorra = motor.generarMazmorra(
                Dificultad.DIFICIL, configuracion, SEMILLA);

        int cantidadCofres = 0;

        for (int t = 0; t < 3; t++) {
            for (int p = 0; p < 3; p++) {
                cantidadCofres += contarCofres(
                        mazmorra.tablero(t).piso(p));
            }
        }

        assertEquals(3, cantidadCofres);
    }

    /**
     * cuenta la cantidad de cofres presentes en un plano
     * recorriendo sus celdas y consultando sus entidades.
     *
     * Pre: el plano no es null.
     * Post: no modifica el estado del plano.
     *
     * @param plano plano cuyos cofres se desean contar.
     * @return cantidad de cofres presentes en el plano.
     */
    private int contarCofres(Plano plano) {
        int cantidad = 0;

        for (int f = 0; f < plano.filas(); f++) {
            for (int c = 0; c < plano.columnas(); c++) {
                for (var entidad : plano.obtenerCelda(
                        new Posicion(f, c)).entidades()) {

                    if (entidad instanceof Cofre) {
                        cantidad++;
                    }
                }
            }
        }

        return cantidad;
    }

    /**
     * cuenta las celdas de salida presentes en un plano.
     *
     * Pre: el plano no es null.
     * Post: no modifica el estado del plano.
     *
     * @param plano plano que se desea recorrer.
     * @return cantidad de salidas presentes.
     */
    private int contarSalidas(Plano plano) {
        int cantidad = 0;

        for (int f = 0; f < plano.filas(); f++) {
            for (int c = 0; c < plano.columnas(); c++) {
                if (plano.obtenerCelda(new Posicion(f, c)).esSalida()) {
                    cantidad++;
                }
            }
        }

        return cantidad;
    }

    @Test
    void laSalidaEnDificultadMediaEstaEnElUltimoPiso() {
        ConfiguracionDeDificultad configuracion =
                new ConfiguracionDeDificultad(1, 3, 15, 20, 6, 6);

        Mazmorra mazmorra = motor.generarMazmorra(
                Dificultad.MEDIO, configuracion, SEMILLA);

        assertEquals(0, contarSalidas(mazmorra.tablero(0).piso(0)));
        assertEquals(0, contarSalidas(mazmorra.tablero(0).piso(1)));
        assertEquals(1, contarSalidas(mazmorra.tablero(0).piso(2)));
    }

    @Test
    void existeUnaUnicaSalidaEnDificultadDificil() {
        ConfiguracionDeDificultad configuracion =
                new ConfiguracionDeDificultad(3, 3, 15, 20, 3, 10);

        Mazmorra mazmorra = motor.generarMazmorra(
                Dificultad.DIFICIL, configuracion, SEMILLA);

        int cantidadSalidas = 0;

        for (int t = 0; t < 3; t++) {
            for (int p = 0; p < 3; p++) {
                cantidadSalidas += contarSalidas(
                        mazmorra.tablero(t).piso(p));
            }
        }

        assertEquals(1, cantidadSalidas);
    }

    @Test
    void conectaLosPisosEnDificultadMedia() {
        ConfiguracionDeDificultad configuracion =
                new ConfiguracionDeDificultad(1, 3, 15, 20, 6, 6);

        Mazmorra mazmorra = motor.generarMazmorra(
                Dificultad.MEDIO, configuracion, SEMILLA);

        assertEquals(4, mazmorra.conexiones().size());

        for (var conexion : mazmorra.conexiones()) {
            assertEquals(
                    conexion.origen().tablero(),
                    conexion.destino().tablero()
            );

            assertEquals(1, Math.abs(
                    conexion.origen().piso() -
                            conexion.destino().piso()
            ));

            assertTrue(conexion.resolverDestino().esConexion());
        }
    }

    @Test
    void conectaLosPisosYTablerosEnDificultadDificil() {
        ConfiguracionDeDificultad configuracion =
                new ConfiguracionDeDificultad(3, 3, 15, 20, 3, 10);

        Mazmorra mazmorra = motor.generarMazmorra(
                Dificultad.DIFICIL, configuracion, SEMILLA);

        int conexionesVerticales = 0;
        int conexionesHorizontales = 0;

        for (var conexion : mazmorra.conexiones()) {

            if (conexion.origen().tablero() ==
                    conexion.destino().tablero()) {

                conexionesVerticales++;

                assertEquals(1, Math.abs(
                        conexion.origen().piso() -
                                conexion.destino().piso()
                ));

            } else {

                conexionesHorizontales++;

                assertEquals(
                        conexion.origen().piso(),
                        conexion.destino().piso()
                );
            }

            assertTrue(conexion.resolverDestino().esConexion());
        }

        assertEquals(12, conexionesVerticales);
        assertEquals(6, conexionesHorizontales);
    }

    @Test
    void utilizaElGeneradorRecibido() {
        boolean[] generadorInvocado = {false};

        GeneradorDeLaberinto generadorAlternativo = parametros -> {
            generadorInvocado[0] = true;
            return new Generador().generar(parametros);
        };

        MotorDeGeneracion motorAlternativo =
                new MotorDeGeneracion(generadorAlternativo);

        Plano plano = motorAlternativo.generarPlano(
                JSON_VALIDO, SEMILLA);

        assertTrue(generadorInvocado[0]);
        assertEquals(8, plano.filas());
        assertEquals(9, plano.columnas());
        assertEquals(3, plano.monstruos().size());
        assertNotNull(plano.posicionDeEntrada());
    }
}