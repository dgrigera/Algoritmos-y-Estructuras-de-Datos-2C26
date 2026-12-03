package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion.datos.Coordenada;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion.datos.JsonEntrada;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion.datos.JsonSalida;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion.Validador;
import org.junit.jupiter.api.Test;

class ValidadorTest {
    private static final int FILAS = 10;
    private static final int COLUMNAS = 10;
    private static final char PARED = '#';
    private static final char PISO = '.';
    private static final char AGUA = '~';
    private static final char COFRE = 'C';
    private static final char MONSTRUO = 'M';
    private static final char ENTRADA = 'E';
    private static final char SALIDA = 'S';

    private final Validador validador = new Validador();

    @Test
    void aceptaUnLaberintoQueCumpleLasOnceReglas() {
        PlanoPrueba prueba = planoValido();

        assertTrue(validador.validar(prueba.salida));
    }

    @Test
    void acumulaErroresDeVariasReglasEnUnaExcepcion() {
        PlanoPrueba prueba = planoValido();
        prueba.salida.plano[0] = "??????????";
        prueba.salida.parametros.filas = 11;

        String mensaje = validarYObtenerMensaje(prueba);

        assertTrue(mensaje.contains("R1:"));
        assertTrue(mensaje.contains("R2:"));
        assertTrue(mensaje.contains("R3:"));
        assertTrue(mensaje.contains("R5:"));
    }

    @Test
    void rechazaDimensionesIncorrectas() {
        PlanoPrueba prueba = planoValido();
        prueba.entrada.filas = 4;

        assertReglaInvalida(prueba, 1);
    }

    @Test
    void rechazaSimbolosNoPermitidos() {
        PlanoPrueba prueba = planoValido();
        setCelda(prueba.salida.plano, 4, 4, '?');

        assertReglaInvalida(prueba, 2);
    }

    @Test
    void rechazaBordesQueNoSonDePared() {
        PlanoPrueba prueba = planoValido();
        setCelda(prueba.salida.plano, 1, 2, PISO);

        assertReglaInvalida(prueba, 3);
    }

    @Test
    void rechazaCantidadOCoordenadasDeEntradaYSalidaIncorrectas() {
        PlanoPrueba prueba = planoValido();
        prueba.salida.entrada = new Coordenada(2, 3);

        assertReglaInvalida(prueba, 4);
    }

    @Test
    void rechazaCeldasTransitablesDesconectadas() {
        PlanoPrueba prueba = planoValido();
        aislarCelda(prueba.salida.plano, 4, 4);

        assertReglaInvalida(prueba, 5);
    }

    @Test
    void rechazaUnPlanoSinSuficientesBifurcaciones() {
        PlanoPrueba prueba = planoSinBifurcaciones();

        assertReglaInvalida(prueba, 6);
    }

    @Test
    void rechazaUnaProporcionDeCeldasTransitablesFueraDeRango() {
        PlanoPrueba prueba = planoValido();
        llenarInteriorConParedes(prueba.salida.plano);

        assertReglaInvalida(prueba, 7);
    }

    @Test
    void rechazaCantidadesDeCofresOMonstruosIncorrectas() {
        PlanoPrueba prueba = planoValido();
        prueba.entrada.cofres = 2;

        assertReglaInvalida(prueba, 8);
    }

    @Test
    void rechazaSalidaQueNoEsLaMasLejana() {
        PlanoPrueba prueba = planoValido();
        reemplazarSalida(prueba.salida, 7, 6);

        assertReglaInvalida(prueba, 9);
    }

    @Test
    void rechazaAguaYLavaPorEncimaDelTope() {
        PlanoPrueba prueba = planoValido();
        agregarAgua(prueba.salida.plano, 12);

        assertReglaInvalida(prueba, 10);
    }

    @Test
    void rechazaMonstruosDemasiadoCercaDeLaEntrada() {
        PlanoPrueba prueba = planoValido();
        setCelda(prueba.salida.plano, 5, 5, PISO);
        setCelda(prueba.salida.plano, 2, 3, MONSTRUO);

        assertReglaInvalida(prueba, 11);
    }

    @Test
    void rechazaArgumentosNulosConErrorClaro() {
        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class, () -> validador.validar((String) null));

        assertTrue(error.getMessage().contains("nulos"));
    }

    private PlanoPrueba planoValido() {
        JsonEntrada entrada = new JsonEntrada();
        entrada.filas = FILAS;
        entrada.columnas = COLUMNAS;
        entrada.cofres = 1;
        entrada.monstruos = 1;
        entrada.conSalida = true;

        JsonSalida salida = new JsonSalida();
        salida.parametros = entrada;
        salida.plano = new String[]{
                "##########",
                "#E.....###",
                "#.C....###",
                "#......###",
                "#......###",
                "#....M.###",
                "#......###",
                "#.....S###",
                "##########",
                "##########"
        };
        salida.entrada = new Coordenada(2, 2);
        salida.salida = new Coordenada(8, 7);
        return new PlanoPrueba(entrada, salida);
    }

    private PlanoPrueba planoSinBifurcaciones() {
        PlanoPrueba prueba = planoValido();
        prueba.entrada.cofres = 1;
        prueba.entrada.monstruos = 1;
        prueba.salida.plano = new String[]{
                "##########",
                "#E.....C##",
                "#######.##",
                "#.......##",
                "#.########",
                "#.......##",
                "#######.##",
                "#S.M....##",
                "##########",
                "##########"
        };
        prueba.salida.entrada = new Coordenada(2, 2);
        prueba.salida.salida = new Coordenada(8, 2);
        return prueba;
    }

    private String validarYObtenerMensaje(PlanoPrueba prueba) {
        return assertThrows(IllegalArgumentException.class,
                () -> validador.validar(prueba.salida)).getMessage();
    }

    private void assertReglaInvalida(PlanoPrueba prueba, int regla) {
        assertTrue(validarYObtenerMensaje(prueba).contains("R" + regla + ":"));
    }

    private void setCelda(String[] plano, int fila, int columna, char simbolo) {
        char[] celdas = plano[fila - 1].toCharArray();
        celdas[columna - 1] = simbolo;
        plano[fila - 1] = new String(celdas);
    }

    private void aislarCelda(String[] plano, int fila, int columna) {
        setCelda(plano, fila, columna, PISO);
        setCelda(plano, fila - 1, columna, PARED);
        setCelda(plano, fila + 1, columna, PARED);
        setCelda(plano, fila, columna - 1, PARED);
        setCelda(plano, fila, columna + 1, PARED);
    }

    private void llenarInteriorConParedes(String[] plano) {
        for (int fila = 2; fila < plano.length; fila++) {
            for (int columna = 2; columna < plano[fila].length(); columna++) {
                setCelda(plano, fila, columna, PARED);
            }
        }
    }

    private void reemplazarSalida(JsonSalida salida, int fila, int columna) {
        setCelda(salida.plano, salida.salida.fila, salida.salida.columna, PISO);
        setCelda(salida.plano, fila, columna, SALIDA);
        salida.salida = new Coordenada(fila, columna);
    }

    private void agregarAgua(String[] plano, int cantidad) {
        int agregada = 0;
        for (int fila = 2; fila < plano.length && agregada < cantidad; fila++) {
            for (int columna = 2; columna < plano[fila].length() && agregada < cantidad; columna++) {
                if (plano[fila - 1].charAt(columna - 1) == PISO) {
                    setCelda(plano, fila, columna, AGUA);
                    agregada++;
                }
            }
        }
    }

    private static class PlanoPrueba {
        private final JsonEntrada entrada;
        private final JsonSalida salida;

        PlanoPrueba(JsonEntrada entrada, JsonSalida salida) {
            this.entrada = entrada;
            this.salida = salida;
        }
    }
}
