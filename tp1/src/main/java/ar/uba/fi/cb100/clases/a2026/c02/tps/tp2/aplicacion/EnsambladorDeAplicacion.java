package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.aplicacion;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.configuracion.Configuracion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.configuracion.LectorDeConfiguracionJson;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.audio.AudioDelJuego;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.entrada.Entrada;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.entrada.EntradaConsola;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.entrada.EntradaGrafica;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.presentador.Presentador;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.presentador.PresentadorConsola;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.presentador.PresentadorGrafico;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.vista.VistaBmp;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.vista.VistaConsola;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.vista.VistaGrafica;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.vista.menus.Menu;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.vista.menus.MenuConsola;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.vista.menus.MenuGrafico;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Catalogo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.motores.MotorDeGeneracion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.motores.MotorDePersistencia;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.ranking.RepositorioDeRankingJson;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Scanner;

/**
 * Construye y vincula las dependencias necesarias
 * para ejecutar la aplicación.
 * <p>
 * Selecciona las implementaciones de interfaz según
 * la modalidad de ejecución y reúne los componentes
 * de configuración, generación, persistencia y ranking.
 * <p>
 * No ejecuta sesiones ni interviene en las operaciones
 * posteriores de los componentes construidos.
 */
public final class EnsambladorDeAplicacion {

    private static final Path DIRECTORIO_DE_PARTIDAS = Path.of("partidas");

    private static final Path ARCHIVO_DE_GUARDADO = DIRECTORIO_DE_PARTIDAS.resolve("partida.json");
    private static final Path ARCHIVO_DE_RANKING = DIRECTORIO_DE_PARTIDAS.resolve("ranking.json");

    private EnsambladorDeAplicacion() {}

    /**
     * Reúne los componentes de interacción de una modalidad
     * y la operación de liberación de sus recursos.
     */
    private record ComponentesDeInterfaz(
            Menu menu,
            Entrada entrada,
            Presentador presentador,
            Runnable liberarRecursos
    ) {}

    /**
     * Construye una aplicación a partir de sus argumentos
     * de ejecución.
     *
     * @param argumentos argumentos de ejecución.
     * @return aplicación con sus dependencias inicializadas.
     */
    public static Aplicacion crear(String[] argumentos) {
        ModalidadDeInterfaz modalidad = ModalidadDeInterfaz.desde(argumentos);

        Configuracion configuracion = new LectorDeConfiguracionJson().cargar();

        Catalogo catalogo = new Catalogo();

        MotorDeGeneracion generacion = new MotorDeGeneracion();
        MotorDePersistencia persistencia = new MotorDePersistencia(catalogo);

        RepositorioDeRankingJson repositorioDeRanking = new RepositorioDeRankingJson(ARCHIVO_DE_RANKING);

        VistaBmp bmp = new VistaBmp();

        ComponentesDeInterfaz interfaz = switch (modalidad) {
            case CONSOLA -> crearInterfazDeConsola(bmp);
            case GRAFICA -> crearInterfazGrafica(bmp);
        };

        ControladorDePartida controlador =
                new ControladorDePartida(
                        interfaz.menu(),
                        interfaz.entrada(),
                        interfaz.presentador(),
                        persistencia,
                        ARCHIVO_DE_GUARDADO
                );

        return new Aplicacion(
                interfaz.menu(),
                configuracion,
                generacion,
                persistencia,
                repositorioDeRanking,
                controlador,
                ARCHIVO_DE_GUARDADO,
                interfaz.liberarRecursos()
        );
    }

    /**
     * Construye los componentes de interacción por consola.
     *
     * @param bmp vista complementaria de generación de imágenes.
     * @return componentes de la interfaz de consola.
     */
    private static ComponentesDeInterfaz crearInterfazDeConsola(VistaBmp bmp) {
        Scanner scanner = new Scanner(
                System.in,
                StandardCharsets.UTF_8
        );

        Menu menu = new MenuConsola(scanner);

        Entrada entrada = new EntradaConsola(scanner);

        Presentador presentador = new PresentadorConsola(
                new VistaConsola(),
                bmp
        );

        return new ComponentesDeInterfaz(
                menu,
                entrada,
                presentador,
                scanner::close
        );
    }

    /**
     * Construye los componentes de interacción gráfica.
     *
     * @param bmp vista complementaria de generación de imágenes.
     * @return componentes de la interfaz gráfica.
     */
    private static ComponentesDeInterfaz crearInterfazGrafica(VistaBmp bmp) {
        VistaGrafica vista = new VistaGrafica();
        AudioDelJuego audio = new AudioDelJuego();

        PresentadorGrafico presentador = new PresentadorGrafico(vista, bmp, audio);

        Menu menu = new MenuGrafico();

        Entrada entrada = new EntradaGrafica(
                vista::ventanaActual
        );

        return new ComponentesDeInterfaz(
                menu,
                entrada,
                presentador,
                presentador::close
        );
    }
}
