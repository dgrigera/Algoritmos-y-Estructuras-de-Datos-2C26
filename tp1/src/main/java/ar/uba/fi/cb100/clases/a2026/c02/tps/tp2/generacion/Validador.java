package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.estructuras.Cola;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion.datos.Coordenada;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion.datos.JsonEntrada;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion.datos.JsonSalida;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Validador implements ValidadorDeLaberinto {
    private static final int MINIMO_DIMENSION = 5;
    private static final int CANTIDAD_ENTRADAS = 1;
    private static final int CANTIDAD_VECINOS_BIFURCACION = 3;
    private static final int PORCENTAJE_MINIMO_BIFURCACIONES = 10;
    private static final int PORCENTAJE_MINIMO_TRANSITABLE = 30;
    private static final int PORCENTAJE_MAXIMO_TRANSITABLE = 60;
    private static final int PORCENTAJE_MAXIMO_TERRENO_HOSTIL = 25;
    private static final int DISTANCIA_MINIMA_MONSTRUO = 3;

    private static final char SIMBOLO_PARED = '#';
    private static final char SIMBOLO_PISO = '.';
    private static final char SIMBOLO_AGUA = '~';
    private static final char SIMBOLO_LAVA = '^';
    private static final char SIMBOLO_COFRE = 'C';
    private static final char SIMBOLO_MONSTRUO = 'M';
    private static final char SIMBOLO_ENTRADA = 'E';
    private static final char SIMBOLO_SALIDA = 'S';
    private static final char[] SIMBOLOS_VALIDOS = {
            SIMBOLO_PARED, SIMBOLO_PISO, SIMBOLO_AGUA, SIMBOLO_LAVA,
            SIMBOLO_COFRE, SIMBOLO_MONSTRUO, SIMBOLO_ENTRADA, SIMBOLO_SALIDA
    };
    private static final int[][] DIRECCIONES = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
    private static final String SEPARADOR_ERRORES = System.lineSeparator();
    private static final String FORMATO_REGLA = "R%d: %s";
    private static final String MENSAJE_DIMENSIONES = "dimensiones del plano inválidas.";
    private static final String MENSAJE_SIMBOLOS = "el plano contiene símbolos no permitidos.";
    private static final String MENSAJE_BORDE = "el borde del plano debe ser todo pared.";
    private static final String MENSAJE_ENTRADA_SALIDA = "la cantidad o coordenadas de entrada/salida no coinciden.";
    private static final String MENSAJE_CONEXION = "no todas las celdas transitables son alcanzables desde la entrada.";
    private static final String MENSAJE_BIFURCACIONES =
            "no hay suficientes celdas con tres o más vecinos transitables.";
    private static final String MENSAJE_PROPORCION = "la proporción de celdas transitables debe estar entre 30% y 60%.";
    private static final String MENSAJE_CANTIDADES =
            "la cantidad de cofres o monstruos no coincide con los parámetros.";
    private static final String MENSAJE_SALIDA_LEJANA = "la salida no está a la distancia máxima desde la entrada.";
    private static final String MENSAJE_TERRENO_HOSTIL = "agua y lava superan el 25% de las celdas transitables.";
    private static final String MENSAJE_MONSTRUOS = "hay monstruos a menos de tres celdas Manhattan de la entrada.";
    private static final String MENSAJE_ENTRADA_INVALIDA = "los datos del plano o sus parámetros son nulos.";
    private static final String FORMATO_ERROR_VALIDACION = "El generacion no es válido:%s%s";

    private static class Conteos {
        private int entradas;
        private int salidas;
        private int transitables;
        private int cofres;
        private int monstruos;
        private int agua;
        private int lava;

        /** Acumula el simbolo en el contador que corresponda: todo lo que
         *  no es pared cuenta como transitable.
         *  Post: los contadores quedan incrementados segun el simbolo. */
        private void contar(char simbolo) {
            if (simbolo != SIMBOLO_PARED) {
                transitables++;
            }
            entradas += simbolo == SIMBOLO_ENTRADA ? 1 : 0;
            salidas += simbolo == SIMBOLO_SALIDA ? 1 : 0;
            cofres += simbolo == SIMBOLO_COFRE ? 1 : 0;
            monstruos += simbolo == SIMBOLO_MONSTRUO ? 1 : 0;
            agua += simbolo == SIMBOLO_AGUA ? 1 : 0;
            lava += simbolo == SIMBOLO_LAVA ? 1 : 0;
        }
    }

    private record ResultadoBfs(int[][] distancias, int alcanzadas) {}

    /** Valida que el laberinto cumpla sus condiciones: dimensiones
     *  validas, simbolos permitidos, borde de paredes, una entrada y salida
     *  coherentes con su coordenada, todas las celdas transitables
     *  alcanzables desde la entrada, bifurcaciones suficientes, proporcion
     *  de transitables entre 30% y 60%, cantidades de cofres y monstruos
     *  segun los parametros, salida en la celda mas lejana, agua y lava
     *  dentro del 25% de las transitables y monstruos a distancia Manhattan
     *  mayor o igual a tres de la entrada.
     *  Pre: jsonSalida trae sus parametros cargados y el plano como
     *  cadenas, una por fila.
     *  Post: devuelve true si todas las condiciones se cumplen; si alguna
     *  falla, interrumpe con excepcion con el detalle de lo invalido. */
    @Override
    public boolean validar(JsonSalida jsonSalida) {
        if (jsonSalida == null || jsonSalida.plano == null) {
            throw new IllegalArgumentException(MENSAJE_ENTRADA_INVALIDA);
        }
        String[] plano = jsonSalida.plano;
        boolean dimensionesValidas = dimensionesValidas(jsonSalida);
        boolean simbolosValidos = simbolosValidos(plano);
        boolean bordeValido = bordeValido(plano);
        Conteos conteos = contar(plano);
        ResultadoBfs bfs = recorrerSiPosible(plano, jsonSalida.entrada, dimensionesValidas);
        List<String> errores = erroresDeReglas(
                jsonSalida, dimensionesValidas, simbolosValidos, bordeValido, conteos, bfs);
        lanzarErroresSiExisten(errores);

        return true;
    }

    /** Valida el laberinto a partir de su texto JSON, delegando en la
     *  version que recibe el objeto ya parseado.
     *  Pre: jsonSalida es un objeto JSON con el formato de salida del
     *  generador.
     *  Post: devuelve true si todas las condiciones se cumplen; si alguna
     *  falla o el JSON no es valido, interrumpe con excepcion. */
    @Override
    public boolean validar(String jsonSalida) {
        if (jsonSalida == null) {
            throw new IllegalArgumentException(MENSAJE_ENTRADA_INVALIDA);
        }

        return this.validar(new JsonSalida(jsonSalida));
    }

    /** Indica si las dimensiones del plano cumplen: filas y columnas de los
     *  parametros >= 5, y el plano tiene exactamente esas dimensiones.
     *  Pre: salida.parametros cargado.
     *  Post: no modifica nada. */
    private static boolean dimensionesValidas(JsonSalida salida) {
        return salida.parametros.filas >= MINIMO_DIMENSION && salida.parametros.columnas >= MINIMO_DIMENSION
                && salida.plano.length == salida.parametros.filas
                && filasTienenDimension(salida.plano, salida.parametros.columnas);
    }

    /** Indica si todas las filas del plano no son null y tienen el largo de
     *  columnas.
     *  Pre: nada.
     *  Post: no modifica nada. */
    private static boolean filasTienenDimension(String[] plano, int columnas) {
        boolean validas = true;
        int indice = 0;
        while (validas && indice < plano.length) {
            String fila = plano[indice];
            validas = fila != null && fila.length() == columnas;
            indice++;
        }


        return validas;
    }

    /** Arma la lista de mensajes de lo invalido que se encontro, en el
     *  orden en que se verifican las condiciones.
     *  Pre: conteos y bfs coherentes con el plano de la salida (bfs puede
     *  ser null si no se pudo recorrer).
     *  Post: devuelve una lista nueva; modificarla no altera el validador. */
    private static List<String> erroresDeReglas(
            JsonSalida salida, boolean dimensiones, boolean simbolos,
            boolean borde, Conteos conteos, ResultadoBfs bfs) {
        List<String> errores = new ArrayList<>();
        registrarError(errores, !dimensiones, 1, MENSAJE_DIMENSIONES);
        registrarError(errores, !simbolos, 2, MENSAJE_SIMBOLOS);
        registrarError(errores, !borde, 3, MENSAJE_BORDE);
        registrarError(errores, !entradaSalidaValida(salida, conteos), 4, MENSAJE_ENTRADA_SALIDA);
        registrarError(errores, !conectividadValida(bfs, conteos), 5, MENSAJE_CONEXION);
        registrarError(errores, !bifurcacionesValidas(salida.plano, conteos), 6, MENSAJE_BIFURCACIONES);
        registrarError(errores, !proporcionValida(salida.plano, conteos), 7, MENSAJE_PROPORCION);
        registrarError(errores, !cantidadesValidas(salida.parametros, conteos), 8, MENSAJE_CANTIDADES);
        registrarError(errores, !salidaMasLejana(salida, bfs), 9, MENSAJE_SALIDA_LEJANA);
        registrarError(errores, !terrenoHostilValido(conteos), 10, MENSAJE_TERRENO_HOSTIL);
        registrarError(errores, !distanciaMonstruosValida(salida.plano, salida.entrada), 11, MENSAJE_MONSTRUOS);

        return errores;
    }

    /** Recorre el plano desde la entrada con BFS, si las dimensiones y la
     *  coordenada de entrada son validas.
     *  Pre: nada.
     *  Post: devuelve el resultado del recorrido, o null si no se pudo
     *  recorrer. */
    private static ResultadoBfs recorrerSiPosible(String[] plano, Coordenada entrada, boolean dimensionesValidas) {
        boolean entradaValida = entrada != null && coordenadaEnRango(plano, entrada)
                && coincideConSimbolo(plano, entrada, SIMBOLO_ENTRADA);

        return dimensionesValidas && entradaValida ? recorrerDesdeEntrada(plano, entrada) : null;
    }

    /** Indica si todas las filas no son null y solo tienen simbolos de los
     *  ocho validos.
     *  Pre: nada.
     *  Post: no modifica nada. */
    private static boolean simbolosValidos(String[] plano) {
        boolean validos = true;
        int fila = 0;
        while (validos && fila < plano.length) {
            validos = plano[fila] != null && filaTieneSimbolosValidos(plano[fila]);
            fila++;
        }

        return validos;
    }

    /** Indica si una fila solo tiene simbolos validos.
     *  Pre: fila != null.
     *  Post: no modifica nada. */
    private static boolean filaTieneSimbolosValidos(String fila) {
        boolean validos = true;
        int columna = 0;
        while (validos && columna < fila.length()) {
            validos = simboloValido(fila.charAt(columna));
            columna++;
        }

        return validos;
    }

    /** Indica si el simbolo es uno de los ocho validos.
     *  Pre: nada.
     *  Post: no modifica nada. */
    private static boolean simboloValido(char simbolo) {
        boolean valido = false;
        int indice = 0;
        while (!valido && indice < SIMBOLOS_VALIDOS.length) {
            valido = SIMBOLOS_VALIDOS[indice] == simbolo;
            indice++;
        }

        return valido;
    }

    /** Indica si el borde del plano es todo pared: primera y ultima
     *  columna de cada fila, y las filas primera y ultima enteras.
     *  Pre: nada.
     *  Post: no modifica nada. */
    private static boolean bordeValido(String[] plano) {
        boolean valido = plano.length > 0;
        int fila = 0;
        while (valido && fila < plano.length) {
            valido = plano[fila] != null && filaDeBordeValida(plano[fila], fila, plano.length);
            fila++;
        }

        return valido;
    }

    /** Indica si la fila tiene pared en sus extremos y, si es una fila
     *  horizontal de borde, si es toda pared.
     *  Pre: fila no vacia.
     *  Post: no modifica nada. */
    private static boolean filaDeBordeValida(String fila, int indice, int cantidadFilas) {
        boolean valido = !fila.isEmpty() && fila.charAt(0) == SIMBOLO_PARED
                && fila.charAt(fila.length() - 1) == SIMBOLO_PARED;
        boolean filaHorizontalDeBorde = indice == 0 || indice == cantidadFilas - 1;

        return valido && (!filaHorizontalDeBorde || filaDeParedes(fila));
    }

    /** Indica si la fila es toda pared.
     *  Pre: nada.
     *  Post: no modifica nada. */
    private static boolean filaDeParedes(String fila) {
        boolean paredes = true;
        int columna = 0;
        while (paredes && columna < fila.length()) {
            paredes = fila.charAt(columna) == SIMBOLO_PARED;
            columna++;
        }

        return paredes;
    }

    /** Indica si hay una sola entrada en la coordenada indicada y, segun
     *  conSalida, una sola salida en su coordenada o ninguna y coordenada
     *  null.
     *  Pre: conteos contado sobre el plano de la salida.
     *  Post: no modifica nada. */
    private static boolean entradaSalidaValida(JsonSalida salida, Conteos conteos) {
        boolean entradaValida = conteos.entradas == CANTIDAD_ENTRADAS
                && coincideConSimbolo(salida.plano, salida.entrada, SIMBOLO_ENTRADA);
        boolean salidaValida = salida.parametros.conSalida
                ? conteos.salidas == CANTIDAD_ENTRADAS
                    && coincideConSimbolo(salida.plano, salida.salida, SIMBOLO_SALIDA)
                : conteos.salidas == 0 && salida.salida == null;

        return entradaValida && salidaValida;
    }

    /** Indica si la coordenada existe y la celda del plano tiene el
     *  simbolo pedido.
     *  Pre: plano con sus filas no null.
     *  Post: no modifica nada. */
    private static boolean coincideConSimbolo(String[] plano, Coordenada coordenada, char simbolo) {
        return coordenada != null && coordenadaEnRango(plano, coordenada)
                && plano[coordenada.fila - 1].charAt(coordenada.columna - 1) == simbolo;
    }

    /** Indica si la coordenada esta dentro de los limites del plano
     *  (numerado desde 1).
     *  Pre: plano con sus filas no null.
     *  Post: no modifica nada. */
    private static boolean coordenadaEnRango(String[] plano, Coordenada coordenada) {
        return coordenada.fila >= 1 && coordenada.fila <= plano.length
                && plano[coordenada.fila - 1] != null
                && coordenada.columna >= 1 && coordenada.columna <= plano[coordenada.fila - 1].length();
    }

    /** Indica si se recorrio el plano y se alcanzaron todas las celdas
     *  transitables desde la entrada.
     *  Pre: conteos contado sobre el plano recorrido.
     *  Post: no modifica nada. */
    private static boolean conectividadValida(ResultadoBfs bfs, Conteos conteos) {
        return bfs != null && bfs.alcanzadas == conteos.transitables;
    }

    /** Indica si al menos el 10% de las celdas transitables son
     *  bifurcaciones: celdas con tres o mas vecinos transitables.
     *  Pre: conteos contado sobre el plano.
     *  Post: no modifica nada. */
    private static boolean bifurcacionesValidas(String[] plano, Conteos conteos) {
        int bifurcaciones = contarBifurcaciones(plano);

        return conteos.transitables > 0
                && bifurcaciones * 100 >= conteos.transitables * PORCENTAJE_MINIMO_BIFURCACIONES;
    }

    /** @return la cantidad de celdas transitables con tres o mas vecinos
     *  transitables */
    private static int contarBifurcaciones(String[] plano) {
        int bifurcaciones = 0;
        for (int fila = 0; fila < plano.length; fila++) {
            for (int columna = 0; plano[fila] != null && columna < plano[fila].length(); columna++) {
                if (transitable(plano, fila, columna) && contarVecinosTransitables(plano, fila, columna)
                        >= CANTIDAD_VECINOS_BIFURCACION) {
                    bifurcaciones++;
                }
            }
        }

        return bifurcaciones;
    }

    /** @return la cantidad de vecinas ortogonales transitables de la celda,
     *  sin contar fuera del plano */
    private static int contarVecinosTransitables(String[] plano, int fila, int columna) {
        int vecinos = 0;
        for (int[] direccion : DIRECCIONES) {
            vecinos += transitable(plano, fila + direccion[0], columna + direccion[1]) ? 1 : 0;
        }

        return vecinos;
    }

    /** Indica si la proporcion de celdas transitables esta entre el 30% y
     *  el 60% del total de celdas del plano.
     *  Pre: conteos contado sobre el plano.
     *  Post: no modifica nada. */
    private static boolean proporcionValida(String[] plano, Conteos conteos) {
        long totalCeldas = contarCeldasPlano(plano);

        return totalCeldas > 0
                && conteos.transitables * 100L >= totalCeldas * PORCENTAJE_MINIMO_TRANSITABLE
                && conteos.transitables * 100L <= totalCeldas * PORCENTAJE_MAXIMO_TRANSITABLE;
    }

    /** @return la cantidad de celdas del plano, sin contar filas null */
    private static long contarCeldasPlano(String[] plano) {
        long total = 0;
        for (String fila : plano) {
            total += fila == null ? 0 : fila.length();
        }

        return total;
    }

    /** @return el largo de la fila mas larga del plano */
    private static int longitudMaxima(String[] plano) {
        int columnas = 0;
        for (String fila : plano) {
            if (fila != null) {
                columnas = Math.max(columnas, fila.length());
            }
        }

        return columnas;
    }

    /** Indica si las cantidades de cofres y monstruos del plano coinciden
     *  con las de los parametros.
     *  Pre: conteos contado sobre el plano.
     *  Post: no modifica nada. */
    private static boolean cantidadesValidas(JsonEntrada entrada, Conteos conteos) {
        return conteos.cofres == entrada.cofres && conteos.monstruos == entrada.monstruos;
    }

    /** Indica si, cuando la salida es pedida, su coordenada es la celda
     *  transitable mas lejana a la entrada.
     *  Pre: bfs es el recorrido desde la entrada del plano.
     *  Post: no modifica nada. */
    private static boolean salidaMasLejana(JsonSalida salida, ResultadoBfs bfs) {
        return !salida.parametros.conSalida || salida.salida == null
                || bfs != null && coordenadaEsMasLejana(bfs, salida.salida);
    }

    /** Indica si la coordenada es la celda alcanzable con mayor distancia
     *  del recorrido.
     *  Pre: la coordenada esta dentro de los limites de la matriz de
     *  distancias.
     *  Post: no modifica nada. */
    private static boolean coordenadaEsMasLejana(ResultadoBfs bfs, Coordenada salida) {
        if (salida.fila < 1 || salida.fila > bfs.distancias.length
                || salida.columna < 1 || salida.columna > bfs.distancias[0].length) {

            return false;
        }

        int distanciaSalida = bfs.distancias[salida.fila - 1][salida.columna - 1];
        int maxima = Arrays.stream(bfs.distancias).flatMapToInt(Arrays::stream).max().orElse(-1);

        return distanciaSalida >= 0 && distanciaSalida == maxima;
    }

    /** Indica si agua y lava suman a lo sumo el 25% de las celdas
     *  transitables.
     *  Pre: conteos contado sobre el plano.
     *  Post: no modifica nada. */
    private static boolean terrenoHostilValido(Conteos conteos) {
        return conteos.transitables > 0
                && (conteos.agua + conteos.lava) * 100
                        <= conteos.transitables * PORCENTAJE_MAXIMO_TERRENO_HOSTIL;
    }

    /** Indica si todos los monstruos del plano estan a distancia Manhattan
     *  mayor o igual a 3 de la entrada.
     *  Pre: la entrada esta dentro de los limites del plano.
     *  Post: no modifica nada. */
    private static boolean distanciaMonstruosValida(String[] plano, Coordenada entrada) {
        boolean distanciaValida = entrada != null && coordenadaEnRango(plano, entrada);
        int fila = 0;
        while (distanciaValida && fila < plano.length) {
            int columna = 0;
            while (distanciaValida && plano[fila] != null && columna < plano[fila].length()) {
                if (plano[fila].charAt(columna) == SIMBOLO_MONSTRUO) {
                    int distancia = Math.abs(fila + 1 - entrada.fila) + Math.abs(columna + 1 - entrada.columna);
                    distanciaValida = distancia >= DISTANCIA_MINIMA_MONSTRUO;
                }
                columna++;
            }
            fila++;
        }

        return distanciaValida;
    }

    /** Recorre en ancho el plano desde la entrada: calcula la distancia a
     *  cada celda transitable alcanzable y cuenta cuantas alcanzo.
     *  Pre: la entrada esta dentro de los limites del plano y su celda es
     *  la de entrada.
     *  Post: devuelve la matriz de distancias (con -1 para las celdas no
     *  alcanzadas) y la cantidad de celdas alcanzadas; no modifica el
     *  plano. */
    private static ResultadoBfs recorrerDesdeEntrada(String[] plano, Coordenada entrada) {
        int[][] distancias = crearDistancias(plano);
        Cola<Coordenada> pendientes = new Cola<>();
        pendientes.encolar(entrada);
        distancias[entrada.fila - 1][entrada.columna - 1] = 0;
        int alcanzadas = 0;
        while (!pendientes.estaVacia()) {
            Coordenada actual = pendientes.desencolar();
            alcanzadas += 1;
            agregarVecinasAlBfs(plano, distancias, pendientes, actual);
        }

        return new ResultadoBfs(distancias, alcanzadas);
    }

    /** @return una matriz del tamanio del plano, con todas las posiciones
     *  en -1 */
    private static int[][] crearDistancias(String[] plano) {
        int columnas = longitudMaxima(plano);
        int[][] distancias = new int[plano.length][columnas];
        for (int[] fila : distancias) {
            Arrays.fill(fila, -1);
        }

        return distancias;
    }

    /** Agrega al recorrido las vecinas no visitadas y transitables de la
     *  celda actual: les asigna la distancia y las encola.
     *  Pre: actual tiene distancia asignada en la matriz.
     *  Post: las vecinas estan en la cola y con su distancia asignada; las
     *  demas celdas quedan como estaban. */
    private static void agregarVecinasAlBfs(
            String[] plano, int[][] distancias, Cola<Coordenada> pendientes, Coordenada actual) {
        for (int[] direccion : DIRECCIONES) {
            Coordenada vecina = new Coordenada(actual.fila + direccion[0], actual.columna + direccion[1]);
            if (transitable(plano, vecina.fila - 1, vecina.columna - 1)
                    && distancias[vecina.fila - 1][vecina.columna - 1] == -1) {
                distancias[vecina.fila - 1][vecina.columna - 1] =
                        distancias[actual.fila - 1][actual.columna - 1] + 1;
                pendientes.encolar(vecina);
            }
        }
    }

    /** Indica si la celda de la posicion esta dentro del plano y no es
     *  pared (numerado desde 0, para recorrer los arreglos).
     *  Pre: nada.
     *  Post: no modifica nada. */
    private static boolean transitable(String[] plano, int fila, int columna) {
        return fila >= 0 && fila < plano.length && plano[fila] != null
                && columna >= 0 && columna < plano[fila].length()
                && plano[fila].charAt(columna) != SIMBOLO_PARED;
    }

    /** @return cuantos simbolos hay de cada tipo en el plano */
    private static Conteos contar(String[] plano) {
        Conteos conteos = new Conteos();
        for (String fila : plano) {
            if (fila != null) {
                for (int i = 0; i < fila.length(); i++) {
                    conteos.contar(fila.charAt(i));
                }
            }
        }

        return conteos;
    }

    /** Agrega el mensaje a la lista si la condicion es invalida.
     *  Post: la lista queda con el mensaje agregado si corresponde; si no,
     *  queda como estaba. */
    private static void registrarError(List<String> errores, boolean invalido, int regla, String mensaje) {
        if (invalido) {
            errores.add(String.format(FORMATO_REGLA, regla, mensaje));
        }
    }

    /** Interrumpe con excepcion si la lista de errores no esta vacia.
     *  Post: no modifica nada; si hay errores, interrumpe con excepcion con
     *  todos los mensajes juntos. */
    private static void lanzarErroresSiExisten(List<String> errores) {
        if (!errores.isEmpty()) {
            throw new IllegalArgumentException(String.format(
                    FORMATO_ERROR_VALIDACION, SEPARADOR_ERRORES, String.join(SEPARADOR_ERRORES, errores)));
        }
    }
}
