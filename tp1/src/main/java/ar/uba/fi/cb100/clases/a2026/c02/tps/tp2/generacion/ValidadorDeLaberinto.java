package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion.datos.JsonSalida;

public interface ValidadorDeLaberinto {
    /** Valida que el laberinto cumpla sus condiciones: dimensiones validas,
     *  simbolos permitidos, borde de paredes, una entrada y salida coherentes
     *  con su coordenada, todas las celdas transitables alcanzables desde la
     *  entrada, bifurcaciones suficientes, proporcion de transitables entre
     *  30% y 60%, cantidades de cofres y monstruos segun los parametros,
     *  salida en la celda mas lejana, agua y lava dentro del 25% de las
     *  transitables y monstruos a distancia Manhattan mayor o igual a tres
     *  de la entrada.
     *  Pre: jsonSalida trae sus parametros cargados y el plano como
     *  cadenas, una por fila.
     *  Post: devuelve true si todas las condiciones se cumplen; si alguna
     *  falla, interrumpe con excepcion con el detalle de lo invalido. */
    public boolean validar(JsonSalida jsonSalida);

    /** Valida el laberinto a partir de su texto JSON, delegando en la
     *  version que recibe el objeto ya parseado.
     *  Pre: jsonSalida es un objeto JSON con el formato de salida del
     *  generador.
     *  Post: devuelve true si todas las condiciones se cumplen; si alguna
     *  falla o el JSON no es valido, interrumpe con excepcion. */
    public boolean validar(String jsonSalida);
}
