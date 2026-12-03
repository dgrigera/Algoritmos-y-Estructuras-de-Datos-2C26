package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.*;

public class GeneradorVitaliciosDeClaude implements GeneradorDeLaberinto {
    //Gson
    private static final Gson GSON = new GsonBuilder().serializeNulls().create();

    //Mensajes de error
    private static final String ERROR_PARAMETROS_NULL = "Parámetros no debe ser null";
    private static final String ERROR_JSON_INVALIDO = "El JSON es inválido: ";
    private static final String ERROR_JSON_VACIO = "El JSON no debe estar vacío";
    private static final String ERROR_VERSION_INVALIDA = "La version debe ser 1";
    private static final String ERROR_DIFICULTAD_NULL = "La dificultad no debe ser null";
    private static final String ERROR_FILAS_INVALIDAS = "La cantidad de filas debe ser mayor o igual a 5";
    private static final String ERROR_COLUMNAS_INVALIDAS = "La cantidad de columnas debe ser mayor o igual a 5";
    private static final String ERROR_COFRES_NEGATIVOS = "La cantidad de cofres no debe ser negativa";
    private static final String ERROR_MONSTRUOS_NEGATIVOS = "La cantidad de monstruos no debe ser negativa";
    private static final String ERROR_COFRES_EXCESIVOS = "No debe haber más cofres que celdas";
    private static final String ERROR_MONSTRUOS_EXCESIVOS = "No debe haber más monstruos que celdas";
    private static final String ERROR_ENTIDADES_EXCESIVAS = "Hay demasiados cofres y monstruos para el tamaño del plano";
    private static final String ERROR_PLANO_INVALIDO = "El plano no tiene la transitablilidad necesaria";
    private static final String ERROR_ESPACIO_INSUFICIENTE = "No hay suficiente espacio para todas las entidades";
    private static final String ERROR_SALIDA_SIN_ESPACIO = "No hay lugar para la salida";
    private static final String ERROR_COFRES_MONSTRUOS_ESPACIO = "No hay suficiente espacio para cofres y monstruos";
    private static final String ERROR_DIFICULTAD_INVALIDA = "La dificultad es inválida";

    //Símbolos del plano
    private static final char PARED = '#';
    private static final char PISO = '.';
    private static final char ENTRADA = 'E';
    private static final char SALIDA = 'S';
    private static final char COFRE = 'C';
    private static final char MONSTRUO = 'M';
    private static final char AGUA = '~';
    private static final char LAVA = '^';

    //Nombres de claves
    private static final String NOMBRE_GENERADOR = "GeneradorVitaliciosDeClaude";
    private static final String CLAVE_VERSION = "version";
    private static final String CLAVE_GENERADOR = "generador";
    private static final String CLAVE_PARAMETROS = "parametros";
    private static final String CLAVE_ENTRADA = "entrada";
    private static final String CLAVE_SALIDA = "salida";
    private static final String CLAVE_PLANO = "plano";
    private static final String CLAVE_FILA = "fila";
    private static final String CLAVE_COLUMNA = "columna";

    //Reglas del laberinto
    private static final double PORCENTAJE_MINIMO_BIFURCACIONES = 0.10;
    private static final double PORCENTAJE_MAXIMO_TRANSITABLE = 0.60;
    private static final double PORCENTAJE_MINIMO_TRANSITABLE = 0.30;

    @Override
    /**
     * Genera un laberinto a partir de los parámetros recibidos en formato JSON.
     * Valida los parámetros, crea el plano, genera los caminos y coloca las entidades correspondientes.
     *
     * @param parametrosJson parámetros de generación en formato JSON.
     * @return laberinto generado en formato JSON.
     */
    public String generar(String parametrosJson){
        if (parametrosJson == null) throw new IllegalArgumentException(ERROR_PARAMETROS_NULL);
        Parametros param = leerJson(parametrosJson);

        if (param.version() != 1){ throw new IllegalArgumentException(ERROR_VERSION_INVALIDA);}
        if (param.dificultad() == null) {throw new IllegalArgumentException(ERROR_DIFICULTAD_NULL);}
        if (param.filas() < 5) {throw new IllegalArgumentException(ERROR_FILAS_INVALIDAS);}
        if (param.columnas() < 5){ throw new IllegalArgumentException(ERROR_COLUMNAS_INVALIDAS);}
        if (param.cofres() < 0){ throw new IllegalArgumentException(ERROR_COFRES_NEGATIVOS);}
        if (param.monstruos() < 0){ throw new IllegalArgumentException(ERROR_MONSTRUOS_NEGATIVOS);}
        if (param.cofres() > param.columnas() * param.filas()){throw new IllegalArgumentException(ERROR_COFRES_EXCESIVOS);}
        if (param.monstruos() > param.columnas() * param.filas()) {throw new IllegalArgumentException(ERROR_MONSTRUOS_EXCESIVOS);}

        int espacioInterior = Math.max(0, (param.filas()-2)* (param.columnas()-2));
        if (param.cofres() + param.monstruos() > espacioInterior){throw new IllegalArgumentException(ERROR_ENTIDADES_EXCESIVAS);}

        char[][] planoBase = crearPlanoBase(param.filas(), param.columnas());

        Random semillaRnd = param.semilla() == null
                ? new Random()
                : new Random(param.semilla());

        ResultadoGeneracion resultado = backtrackingConPila(planoBase, semillaRnd, param);

        return generarJsonSalida(param, resultado);
    }

    /**
     * Convierte el JSON recibido en un objeto Parametros.
     *
     * @param parametrosJson  cadena JSON con los parámetros de generación.
     * @return objeto Parametros obtenido del JSON.
     */
    private Parametros leerJson(String parametrosJson){
        try {
            Parametros parametros = GSON.fromJson(parametrosJson, Parametros.class);

            if (parametros == null){
                throw new IllegalArgumentException(ERROR_JSON_VACIO);
            }
            return parametros;
        } catch (com.google.gson.JsonParseException e){
            throw new IllegalArgumentException(ERROR_JSON_INVALIDO, e);
        }
    }

    /**
     * Construye el JSON con los parámetros, la entrada, la salida y el plano del laberinto generado.
     *
     * @param param  parámetros utilizados para generar el laberinto.
     * @param res resultado de la generación.
     * @return representación JSON del laberinto.
     */
    private String generarJsonSalida(Parametros param, ResultadoGeneracion res){
        String[] plano = res.plano();
        Celda e = res.entrada(), s = res.salida();

        Map<String, Object> salida = new LinkedHashMap<>();
        salida.put(CLAVE_VERSION, 1);
        salida.put(CLAVE_GENERADOR, NOMBRE_GENERADOR);
        salida.put(CLAVE_PARAMETROS, param);

        salida.put(CLAVE_ENTRADA, Map.of(CLAVE_FILA, e.fil() + 1, CLAVE_COLUMNA, e.col() + 1));
        salida.put(CLAVE_SALIDA, param.conSalida() ? Map.of(CLAVE_FILA, s.fil() + 1, CLAVE_COLUMNA, s.col() + 1) : null);
        salida.put(CLAVE_PLANO, Arrays.asList(plano));

        return GSON.toJson(salida);
    }

    /**
     * Crea un plano inicial compuesto únicamente por paredes.
     *
      * @param filas cantidad de filas del plano.
     * @param columnas cantidad de columnas del plano.
     * @return matriz inicializada con paredes.
     */
    private char[][] crearPlanoBase(int filas, int columnas){
        char[][] plano = new char[filas][columnas];
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++){
                plano[i][j]=PARED;
            }
        }
        return plano;
    }

    /**
     * Genera los caminos, abre paredes adicionales para crear ciclos y bifurcaciones,
     * verifica las condiciones del plano y coloca los elementos correpondientes según la dificultad.
     *
     * @param plano matriz del laberinto.
     * @param rnd generador de números aleatorios.
     * @param param parámetros de generación.
     * @return resultado con el plano generado y las posiciones de entrada y salida.
     */
    private ResultadoGeneracion backtrackingConPila(char[][] plano, Random rnd, Parametros param){
        generarCaminos(plano, rnd);
        abrirBifurcaciones(plano, rnd);

        if (!planoConSuficientesBifurcaciones(plano) || !planoMayormenteTransitable(plano)){
            throw new IllegalArgumentException(ERROR_PLANO_INVALIDO);
        }
        decorarAguaYLava(plano, param.dificultad(), rnd);
        Celda[] EntradaYSalida = colocarEntradaSalidaYEntidades(plano, param, rnd);
        return new ResultadoGeneracion(convertirAStrings(plano), EntradaYSalida[0], EntradaYSalida[1]);
    }

    /**
     * Genera los caminos del laberinto mediante una búsqueda en profundidad (DFS iterativa,
     * utilizando una pila para realizaar el backtrsacking.
     * Cada celda nueva se conecta con la anterios, formando un árbol generador.
     * @param planoBase matriz base (todas sus celdas son pared) donde se generan los caminos-
     * @param rnd generador de números aleatorios.
     */
    private void generarCaminos(char[][] planoBase, Random rnd) {

        int filas = (planoBase.length-1)/2;
        int columnas = (planoBase[0].length -1)/2;

        boolean[][] visitadas = new boolean[filas][columnas];

        int f= rnd.nextInt(filas);
        int c = rnd.nextInt(columnas);

        ArrayDeque<Celda> pila = new ArrayDeque<>();

        visitadas[f][c] = true;
        planoBase[1+2*f][1+2*c] = PISO;
        pila.push(new Celda(f,c));

        int[][] dirs = {{-1,0},{1,0},{0,-1},{0,1}};

        while (!pila.isEmpty()) {
            Celda actual = pila.peek();
            List<Celda> vecinos = new ArrayList<>();

            //Buscar vecinos a dist = 2
            for (int[] d : dirs) {
                int nf = actual.fil() + d[0];
                int nc = actual.col() + d[1];
                if (nf >= 0 && nf < filas &&
                        nc >= 0 && nc < columnas &&
                        !visitadas[nf][nc]){
                    vecinos.add(new Celda(nf, nc));
                }
            }

            if (vecinos.isEmpty()){
                pila.pop();
                continue;
            }

            //Elige un vecino al azar
            Celda sig = vecinos.get(rnd.nextInt(vecinos.size()));

            int f1 = 1 + 2 * actual.fil();
            int c1 = 1 + 2 * actual.col();

            int f2 = 1 + 2 * sig.fil();
            int c2 = 1 + 2 * sig.col();

            planoBase[(f1 + f2) / 2][(c1 + c2) / 2] = PISO;
            planoBase[f2][c2] = PISO;

            visitadas[sig.fil()][sig.col()]=true;
            pila.push(sig);
        }
    }

    /**
     * Abre paredes que separan dos celdas transitables para generar ciclos
     * y caminos alternativos en el laberinto.
     *
     * @param plano matriz del laberinto.
     * @param rnd generador de números aleatorios.
     */
    private void abrirBifurcaciones(char[][] plano, Random rnd){
        List<Celda> paredes = new ArrayList<>();

        for (int f = 1; f < plano.length-1; f++){
            for (int c = 1; c < plano[0].length-1; c++){
                if (plano[f][c] != PARED) continue;

                boolean horizontal = plano[f][c-1] == PISO && plano[f][c+1] == PISO;
                boolean vertical = plano[f-1][c] == PISO && plano[f+1][c] == PISO;

                if (horizontal || vertical){
                    paredes.add(new Celda(f,c));
                }
            }
        }
        Collections.shuffle(paredes, rnd);

        int cantidad = paredes.isEmpty() ? 0 : Math.max(1, Math.min(paredes.size() / 10, paredes.size()));

        for(int i = 0; i<cantidad; i++){
            Celda p = paredes.get(i);
            plano[p.fil()][p.col()] = PISO;
        }
    }

    /**
     * Coloca agua y lava en posiciones aleatorias del plano según los porcentajes establecidos
     * para cada dificultad.
     *
     * @param plano matriz del laberinto.
     * @param dificultad nivel de dificultad del laberinto.
     * @param rnd generador de números aleatorios.
     */
    private void decorarAguaYLava(char[][] plano, Dificultad dificultad, Random rnd) {
        double porcentajeAgua, porcentajeLava;
        switch (dificultad) {
            case FACIL -> { porcentajeAgua = 0.01; porcentajeLava = 0.0; }
            case MEDIO -> { porcentajeAgua = 0.02; porcentajeLava = 0.01; }
            case DIFICIL -> { porcentajeAgua = 0.03; porcentajeLava = 0.02; }
            default -> throw new IllegalArgumentException(ERROR_DIFICULTAD_INVALIDA);
        }

        List<Celda> pisos = obtenerPosicionesPiso(plano);
        Collections.shuffle(pisos, rnd);

        int total = pisos.size();
        int agua = (int)Math.round(total * porcentajeAgua);
        int lava= (int)Math.round(total * porcentajeLava);


        int idx = 0;
        for (; idx < agua && idx < pisos.size(); idx++) {
            Celda p = pisos.get(idx);
            colocarCelda(plano, p, AGUA);
        }
        for (; idx < agua + lava && idx < pisos.size(); idx++) {
            Celda p = pisos.get(idx);
            colocarCelda(plano, p ,LAVA);
        }
    }

    /**
     * Obtiene las posiciones del plano que contienen piso y están disponibles para colocar otros elementos.
     * @param plano matriz del laberinto.
     * @return lista de posicionesq que contienen piso.
     */
    private List<Celda> obtenerPosicionesPiso(char[][] plano) {
        int filas= plano.length, cols = plano[0].length;

        List<Celda> posiciones = new ArrayList<>();

        for (int f = 1; f < filas-1; f++) {
            for (int c = 1; c < cols-1; c++) {
                if (plano[f][c] == PISO) {
                    posiciones.add(new Celda(f,c));
                }
            }
        }
        return posiciones;
    }

    /**
     * Coloca la entrada, la salida (si corresponde) y los cofres y monstruso
     * en posiciones disponibles del laberinto.
     *
     * @param plano matriz del laberinto.
     * @param parametros parámetros de generación.
     * @param rnd generador de números aleatorios.
     * @return arreglo con la entrada en la posición 0 y la salida en la posición 1
     * (si no corresponde va null).
     */
    private Celda[] colocarEntradaSalidaYEntidades(char[][] plano, Parametros parametros, Random rnd) {
        List<Celda> pisoLibre = obtenerPosicionesPiso(plano);

        int necesarios = parametros.cofres() + parametros.monstruos() + 1;

        if (parametros.conSalida()){
            necesarios++;
        }
        if (necesarios > pisoLibre.size()){
            throw new IllegalArgumentException(ERROR_ESPACIO_INSUFICIENTE);
        }

        Collections.shuffle(pisoLibre, rnd);

        //1. Entrada
        Celda entrada = pisoLibre.remove(0);
        colocarCelda(plano, entrada, ENTRADA);

        //2. Salida (si corresponde)
        Celda salida = null;
        if (parametros.conSalida()) {
            salida = calcularSalidaMasLejana(plano, entrada, rnd);

            if (salida == null){
                throw new IllegalArgumentException(ERROR_SALIDA_SIN_ESPACIO);
            }

            colocarCelda(plano, salida, SALIDA);
            Celda salidaFinal = salida;

            pisoLibre.removeIf(p -> p.fil()==salidaFinal.fil() && p.col()==salidaFinal.col());
        }

        colocarCofresYMonstruos(plano, pisoLibre, parametros, rnd, entrada);

        return new Celda[]{entrada, salida};
    }

    /**
     * Asigna un símbolo a una posición determinada del plano.
     *
     * @param plano matriz del laberinto.
     * @param posicion coordenadas de la celda que se desea modificar.
     * @param simbolo símbolo del objeto que se colocara en la celda.
     */
    private void colocarCelda(char[][] plano, Celda posicion, char simbolo){
        plano[posicion.fil()][posicion.col()] = simbolo;
    }

    /**
     * Coloca los cofres y los monstruos en posiciones disponibles, evitando colocarlos demasiado cerca de la entrada.
     * @param plano matriz del laberinto.
     * @param pisoLibre lista de posiciones disponibles.
     * @param parametros parámetros que indican la cantidad de entidades.
     * @param rnd generador de números aleatorios.
     * @param entrada posición de entrada del laberinto.
     */
    private void colocarCofresYMonstruos(char[][] plano, List<Celda> pisoLibre, Parametros parametros, Random rnd, Celda entrada){

        pisoLibre.removeIf(p -> demasiadoCerca(p,entrada));

        int necesarios = parametros.cofres() + parametros.monstruos();

        if (necesarios > pisoLibre.size()){
            throw new IllegalArgumentException(ERROR_COFRES_MONSTRUOS_ESPACIO);
        }

        Collections.shuffle(pisoLibre, rnd);

        int idx = 0;
        for (int k = 0; k < parametros.cofres(); k++) {
            Celda p = pisoLibre.get(idx++);
            colocarCelda(plano, p, COFRE);
        }
        for (int k = 0; k < parametros.monstruos(); k++) {
            Celda p = pisoLibre.get(idx++);
            colocarCelda(plano, p, MONSTRUO);
        }
    }

    /**
     * Comprueba si dos celdas están a menos de tres unidades de distancia Manhattan entre sí.
     *
     * @param a primera celda.
     * @param b segunda celda.
     * @return true si están a menos de tres unidades de distancia, y false si no.
     */
    private boolean demasiadoCerca(Celda a, Celda b){
        if (b == null){return false;}

        int dist = Math.abs(a.fil() - b.fil()) + Math.abs(a.col() - b.col());

        return dist < 3;
    }

    /**
     * Busca mediante BFS una celda de piso que se encuentre a la mayor distancia posible de la entrada.
     * Si hay varias, selecciona una aleatoriamente entre ellas.
     *
     * @param plano matriz del laberinto.
     * @param entrada posición de la entrada.
     * @param rnd generador de números aleatorios.
     * @return posición de salida elegida o null si no hay posiciones disponibles.
     */
    private Celda calcularSalidaMasLejana(char[][] plano, Celda entrada, Random rnd) {
        int filas = plano.length;
        int columnas = plano[0].length;

        int[][] dist = new int[filas][columnas];

        for (int[] fila : dist) {
            Arrays.fill(fila, -1);
        }

        ArrayDeque<Celda> cola = new ArrayDeque<>();
        dist[entrada.fil()][entrada.col()] = 0;
        cola.add(new Celda(entrada.fil(), entrada.col()));

        int[][] dirs = {{-1,0},{1,0},{0,-1},{0,1}};

        while (!cola.isEmpty()) {
            Celda actual = cola.remove();
            int f = actual.fil();
            int c = actual.col();

            for ( int[] d : dirs) {
                int nf = f + d[0];
                int nc = c + d[1];

                if(nf < 0 || nf >= filas || nc < 0 || nc >= columnas){
                    continue;
                }
                if ( plano[nf][nc]==PARED || plano[nf][nc] == ENTRADA || dist[nf][nc] != -1){
                    continue;
                }
                dist[nf][nc]=dist[f][c] + 1;
                cola.add(new Celda(nf, nc));
            }
        }
        int maxDist = -1;
        List<Celda> lejanas = new ArrayList<>();

        for (int f = 1; f < filas -1; f++) {
            for (int c = 1; c < columnas - 1; c++) {
                if (plano[f][c] != PISO || dist[f][c]==-1){
                    continue;
                }
                if (dist[f][c] > maxDist){
                    maxDist = dist[f][c];
                    lejanas.clear();
                }
                if (dist[f][c] == maxDist){
                    lejanas.add(new Celda(f,c));
                }
            }
        }

        if (lejanas.isEmpty()){
            return null;
        }
        return lejanas.get(rnd.nextInt(lejanas.size()));
    }

    /**
     * Cuenta las celdas transitables que tienen al menos tres vecinos transitables, considerándolas bifurcaciones.
     * @param plano matriz del laberinto.
     * @return cantidad de celdas que cumplen la condición.
     */
    private int contarBifurcaciones(char[][] plano){
        int cant = 0;

        for (int f=1; f < plano.length -1; f++){
            for (int c=1; c < plano[0].length -1; c++){

                if (plano[f][c] == PARED){
                    continue;
                }

                Celda[] vecinos = {
                        new Celda(f-1, c),
                        new Celda(f+1, c),
                        new Celda(f, c-1),
                        new Celda(f, c+1)
                };

                int transitables = 0;

                for (Celda vecino : vecinos){
                    if (plano[vecino.fil()][vecino.col()] != PARED){
                        transitables++;
                    }
                }

                if (transitables >= 3){
                    cant++;
                }
            }
        }
        return cant;
    }

    /**
     * Cuenta las celdas transitables del interior del plano.
     *
     * @param plano matriz del laberinto.
     * @return cantidad de celdas que cumplen la condición.
     */
    private int contarTransitables(char[][] plano){
        int cant= 0;

        for (int f=1; f < plano.length -1; f++) {
            for (int c = 1; c < plano[0].length - 1; c++) {
                if (plano[f][c] != PARED){
                    cant++;
                }
            }
        }
        return cant;
    }

    /**
     * Verifica que la cantidad de bifurcacines alcance el porcentaje
     * mínimo requerido respoecto de las celdas transitables.
     *
     * @param plano matriz del laberinto.
     * @return true si cumple con la cantidad mínima de bifurcaciones.
     */
    private boolean planoConSuficientesBifurcaciones(char[][] plano) {
        int transitables = contarTransitables(plano);
        int bifurcaciones = contarBifurcaciones(plano);

        return bifurcaciones >= Math.ceil(transitables*PORCENTAJE_MINIMO_BIFURCACIONES);
    }

    /**
     * Verifica que la proporción de celdas transitables respecto del tamaño total del pĺano se
     * encuentre dentro de los porcentajes permitidos.
     *
     * @param plano matriz del laberinto.
     * @return true si la poroporción de celdas transitables es válida.
     */
    private boolean planoMayormenteTransitable(char[][] plano){
        int transitables = contarTransitables(plano);
        int total = plano.length * plano[0].length;

        double proporcion = (double) transitables / total;
        return proporcion >= PORCENTAJE_MINIMO_TRANSITABLE && proporcion <= PORCENTAJE_MAXIMO_TRANSITABLE;
    }

    /**
     * Convierte una matriz de caracteres en un arreglo de cadenas,
     * donde cada fila del plano se representa mediante un String.
     *
     * @param plano matriz del laberinto.
     * @return arreglo de candenas que representa las filas del plano.
     */
    private String[] convertirAStrings(char[][] plano) {
        String[] res = new String[plano.length];
        for (int i = 0; i < plano.length; i++) res[i] = new String(plano[i]);
        return res;
    }

    enum Dificultad {
        FACIL,
        MEDIO,
        DIFICIL
    }

    private record Parametros(int version, Dificultad dificultad, int filas, int columnas, Long semilla, int cofres, int monstruos, boolean conSalida){}

    private record Celda(int fil, int col){}

    private record ResultadoGeneracion(String[] plano, Celda entrada, Celda salida){}

    }


