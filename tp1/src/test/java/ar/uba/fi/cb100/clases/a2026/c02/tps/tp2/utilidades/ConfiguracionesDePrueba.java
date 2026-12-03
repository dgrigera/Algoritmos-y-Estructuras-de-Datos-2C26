package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.configuracion.Configuracion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.configuracion.ConfiguracionDeDificultad;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Dificultad;

import java.util.Map;

/**
 * Proporciona configuraciones controladas para
 * la construcción de partidas durante las pruebas.
 */
public final class ConfiguracionesDePrueba {

    private ConfiguracionesDePrueba() {}

    /**
     * Construye una configuración con la energía
     * inicial indicada y una semilla fija.
     *
     * @param energiaInicial energía inicial del héroe.
     * @return configuración utilizada en las pruebas.
     */
    public static Configuracion conEnergia(int energiaInicial) {
        return new Configuracion(
                energiaInicial,
                Map.of(
                        "piso", 1,
                        "agua", 3,
                        "lava", 8
                ),
                42L,
                Map.of(
                        Dificultad.FACIL,
                        new ConfiguracionDeDificultad(
                                1, 1, 25, 40, 12, 4
                        ),

                        Dificultad.MEDIO,
                        new ConfiguracionDeDificultad(
                                1, 3, 15, 20, 6, 6
                        ),

                        Dificultad.DIFICIL,
                        new ConfiguracionDeDificultad(
                                3, 3, 15, 20, 3, 10
                        )
                )
        );
    }
}
