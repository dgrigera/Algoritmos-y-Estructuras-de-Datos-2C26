package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.configuracion;

/**
 * Agrupa los parámetros que determinan las dimensiones
 * y el contenido de una mazmorra para una dificultad.
 *
 * @param tableros cantidad de tableros de la mazmorra.
 * @param pisos cantidad de pisos por tablero.
 * @param filas cantidad de filas de cada plano.
 * @param columnas cantidad de columnas de cada plano.
 * @param cofres cantidad de cofres por plano.
 * @param monstruos cantidad de monstruos por plano.
 */
public record ConfiguracionDeDificultad(
        int tableros,
        int pisos,
        int filas,
        int columnas,
        int cofres,
        int monstruos
) {}
