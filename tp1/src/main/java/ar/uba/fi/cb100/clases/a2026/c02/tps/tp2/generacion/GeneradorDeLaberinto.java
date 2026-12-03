package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion;

public interface GeneradorDeLaberinto {
    /** Genera un laberinto a partir del pedido en formato JSON: version,
     *  dificultad, filas, columnas, semilla, cofres, monstruos y conSalida.
     *  Pre: parametrosJson es un objeto JSON con esos campos bien formados
     *  y dentro de sus rangos (version 1, filas y columnas >= 5,
     *  cantidades >= 0).
     *  Post: devuelve el JSON de salida con el plano generado como cadenas,
     *  la coordenada de entrada y, si corresponde, la de salida; si el
     *  pedido no cumple, interrumpe con excepcion. */
    String generar(String parametrosJson);
}
