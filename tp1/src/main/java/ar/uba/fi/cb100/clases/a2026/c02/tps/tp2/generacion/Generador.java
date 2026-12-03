package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion;

import java.util.*;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;

/*
 * GENERADOR DE LABERINTOS - GRUPO AAA ("Equipo AAA").
 *
 * JSON DE SALIDA DE EJEMPLO - uno por dificultad, generados con semilla 1
 * Estan en ejemplos/:
 * ejemplos/plano-FACIL-semilla1.json, plano-MEDIO-semilla1.json y
 * plano-DIFICIL-semilla1.json. Se regeneran con estos pedidos:
 *
 *   new Generador().generar("{...}") con estos pedidos:
 *   - FACIL:   {"version":1,"dificultad":"FACIL","filas":25,"columnas":40,
 *               "semilla":1,"cofres":12,"monstruos":4,"conSalida":true}
 *   - MEDIO:   {"version":1,"dificultad":"MEDIO","filas":15,"columnas":20,
 *               "semilla":1,"cofres":6,"monstruos":6,"conSalida":true}
 *   - DIFICIL: {"version":1,"dificultad":"DIFICIL","filas":15,"columnas":20,
 *               "semilla":1,"cofres":3,"monstruos":10,"conSalida":true}
 *
 * (el JSON de salida que devuelve cada uno ya trae sus parametros como
 * copia exacta del pedido: es autoexplicativo y regenerable).
 */
public class Generador implements GeneradorDeLaberinto {
    private static final int VERSION = 1;
    private static final String DIFICULTAD_FACIL = "FACIL";
    private static final String DIFICULTAD_MEDIO = "MEDIO";
    private static final String DIFICULTAD_DIFICIL = "DIFICIL";
    private static final String NOMBRE_GENERADOR = "Equipo AAA";
    private static final char SIMBOLO_PARED = '#';
    private static final char SIMBOLO_PISO = '.';
    private static final char SIMBOLO_AGUA = '~';
    private static final char SIMBOLO_LAVA = '^';
    private static final char SIMBOLO_COFRE = 'C';
    private static final char SIMBOLO_MONSTRUO = 'M';
    private static final char SIMBOLO_ENTRADA = 'E';
    private static final char SIMBOLO_SALIDA = 'S';
    private static final int DISTANCIA_MINIMA_MONSTRUOS = 3;

    private static final String MENSAJE_CANTIDAD_CELDAS_INSUFICIENTE =
            "No hay suficientes celdas para ubicar todos los elementos solicitados.";
    private static final String MENSAJE_MONSTRUOS_UBICACION_IMPOSIBLE =
            "No hay suficientes celdas para ubicar los monstruos a la distancia mínima de la entrada.";
    private static final String MENSAJE_ENTRADA_BFS_INVALIDA =
            "La coordenada de inicio del BFS debe ser transitable.";

    public static final int PORCENTAJE_BIFURCACIONES = 10;
    public static final int MINIMO_BIFURCACIONES = 1;
    public static final int PORCENTAJE_MAXIMO_TERRENO_HOSTIL = 25;
    public static final int FACTOR_HOSTIL_FACIL = 40;
    public static final int FACTOR_HOSTIL_MEDIO = 70;
    public static final int FACTOR_HOSTIL_DIFICIL = 100;
    public static final int PORCENTAJE_AGUA_FACIL = 5;
    public static final int PORCENTAJE_AGUA_MEDIO = 10;
    public static final int PORCENTAJE_AGUA_DIFICIL = 16;
    public static final int PORCENTAJE_LAVA_FACIL = 3;
    public static final int PORCENTAJE_LAVA_MEDIO = 5;
    public static final int PORCENTAJE_LAVA_DIFICIL = 8;

    private static class JsonEntrada {
        private static final String CAMPO_VERSION = "version";
        private static final String CAMPO_DIFICULTAD = "dificultad";
        private static final String CAMPO_FILAS = "filas";
        private static final String CAMPO_COLUMNAS = "columnas";
        private static final String CAMPO_SEMILLA = "semilla";
        private static final String CAMPO_COFRES = "cofres";
        private static final String CAMPO_MONSTRUOS = "monstruos";
        private static final String CAMPO_CON_SALIDA = "conSalida";
        private static final String MENSAJE_JSON_ENTRADA_VACIO =
                "El JSON de entrada no puede ser nulo ni vacío.";
        private static final String MENSAJE_JSON_INVALIDO = "El JSON de entrada no es válido.";
        private static final String MENSAJE_JSON_DEBE_SER_OBJETO = "El JSON de entrada debe ser un objeto.";
        private static final String MENSAJE_JSON_VALORES_INVALIDOS =
                "El JSON de entrada tiene valores con formato inválido.";
        private static final String MENSAJE_CAMPO_VERSION_INVALIDA = "El campo 'version' debe ser 1.";
        private static final String MENSAJE_CAMPO_DIFICULTAD_TEXTO = "El campo 'dificultad' debe ser un texto.";
        private static final String MENSAJE_CAMPO_DIFICULTAD_INVALIDA =
                "El campo 'dificultad' debe ser FACIL, MEDIO o DIFICIL.";
        private static final String MENSAJE_CAMPO_FILAS_MINIMAS =
                "El campo 'filas' debe ser mayor o igual a 5.";
        private static final String MENSAJE_CAMPO_COLUMNAS_MINIMAS =
                "El campo 'columnas' debe ser mayor o igual a 5.";
        private static final String MENSAJE_CAMPO_SEMILLA_ENTERA =
                "El campo 'semilla' debe ser un número entero.";
        private static final String MENSAJE_CAMPO_SEMILLA_ENTERA_VALIDA =
                "El campo 'semilla' debe ser un número entero válido.";
        private static final String MENSAJE_CAMPO_COFRES_NO_NEGATIVO =
                "El campo 'cofres' debe ser mayor o igual a 0.";
        private static final String MENSAJE_CAMPO_MONSTRUOS_NO_NEGATIVO =
                "El campo 'monstruos' debe ser mayor o igual a 0.";
        private static final String MENSAJE_CAMPO_CON_SALIDA_BOOLEANO =
                "El campo 'conSalida' debe ser booleano.";
        private static final String FORMATO_CAMPO_ENTERO = "El campo '%s' debe ser un número entero.";
        private static final String FORMATO_CAMPO_ENTERO_VALIDO =
                "El campo '%s' debe ser un número entero válido.";
        private static final String FORMATO_CAMPO_OBLIGATORIO = "Falta el campo obligatorio '%s'.";

        private JsonElement elemento;
        private JsonObject objeto;

        public int version; // Debe ser 1
        public String dificultad; // enum FACIL MEDIO DIFICIL arbitrario de cantidad de lava y agua
        public int filas; // Debe ser mayor igual 5 representa el tamaño del tablero
        public int columnas; // Debe ser mayor igual 5 representa el tamaño del tablero
        public long semilla; // Semilla del random
        public int cofres; // Mayor o igual a 0, representa cantidad en este plano
        public int monstruos; // Mayor o igual a 0, representa cantidad en este plano
        public boolean conSalida; // Si debe incluir salida

        /** Crea una entrada leyendo y validando el JSON del pedido: los
         *  campos deben estar presentes, con tipos y rangos correctos
         *  (version 1, dificultad FACIL/MEDIO/DIFICIL, filas y columnas
         *  >= 5, cofres y monstruos >= 0).
         *  Pre: parametrosJson es un objeto JSON valido.
         *  Post: la entrada queda cargada con los valores del JSON; si el
         *  texto no es un objeto valido o algun campo no cumple,
         *  interrumpe con excepcion. */
        public JsonEntrada(String parametrosJson) {
            elemento = validarJsonElement(parametrosJson);
            objeto = elemento.getAsJsonObject();
            try {
                new Gson().fromJson(objeto, JsonEntrada.class).copyTo(this);

            } catch (JsonParseException e) {
                throw new IllegalArgumentException(MENSAJE_JSON_VALORES_INVALIDOS, e);
            }

            validarVersion();
            validarDificultad();
            validarFilas();
            validarColumnas();
            validarSemilla();
            validarCofres();
            validarMonstruos();
            validarConSalida();
        }

        /** Copia los valores de esta entrada en la recibida.
         *  Pre: destino != null.
         *  Post: destino queda con los mismos valores que esta entrada. */
        private void copyTo(JsonEntrada destino) {
            destino.version = this.version;
            destino.dificultad = this.dificultad;
            destino.filas = this.filas;
            destino.columnas = this.columnas;
            destino.semilla = this.semilla;
            destino.cofres = this.cofres;
            destino.monstruos = this.monstruos;
            destino.conSalida = this.conSalida;
        }

        /** Valida que el texto sea un JSON no vacio y que sea un objeto.
         *  Post: no modifica nada; devuelve el elemento JSON, o interrumpe
         *  con excepcion si el texto no cumple. */
        private JsonElement validarJsonElement(String parametrosJson) {
            if (parametrosJson == null || parametrosJson.isBlank()) {
                throw new IllegalArgumentException(MENSAJE_JSON_ENTRADA_VACIO);
            }

            JsonElement elemento;

            try {
                elemento = JsonParser.parseString(parametrosJson);

            } catch (JsonParseException e) {
                throw new IllegalArgumentException(MENSAJE_JSON_INVALIDO, e);
            }

            if (!elemento.isJsonObject()) {
                throw new IllegalArgumentException(MENSAJE_JSON_DEBE_SER_OBJETO);
            }

            return elemento;
        }

        /** Valida que version valga 1 y este presente. */
        private void validarVersion() {
            validarEnteroPresente(objeto, CAMPO_VERSION);

            if (this.version != 1) {
                throw new IllegalArgumentException(MENSAJE_CAMPO_VERSION_INVALIDA);
            }
        }

        /** Valida que dificultad sea FACIL, MEDIO o DIFICIL y este
         *  presente. */
        private void validarDificultad() {
            validarCampoPresente(objeto, CAMPO_DIFICULTAD);
            JsonElement valor = objeto.get(CAMPO_DIFICULTAD);

            if (!valor.isJsonPrimitive() || !valor.getAsJsonPrimitive().isString()) {
                throw new IllegalArgumentException(MENSAJE_CAMPO_DIFICULTAD_TEXTO);
            }

            if (!this.dificultad.equals(DIFICULTAD_FACIL)
                    && !this.dificultad.equals(DIFICULTAD_MEDIO)
                    && !this.dificultad.equals(DIFICULTAD_DIFICIL)) {
                throw new IllegalArgumentException(MENSAJE_CAMPO_DIFICULTAD_INVALIDA);
            }
        }

        /** Valida que filas valga 5 o mas y este presente. */
        private void validarFilas() {
            validarEnteroPresente(objeto, CAMPO_FILAS);

            if (this.filas < 5) {
                throw new IllegalArgumentException(MENSAJE_CAMPO_FILAS_MINIMAS);
            }
        }

        /** Valida que columnas valga 5 o mas y este presente. */
        private void validarColumnas() {
            validarEnteroPresente(objeto, CAMPO_COLUMNAS);

            if (this.columnas < 5) {
                throw new IllegalArgumentException(MENSAJE_CAMPO_COLUMNAS_MINIMAS);
            }
        }

        /** Valida que semilla sea un numero entero y este presente. */
        private void validarSemilla() {
            validarCampoPresente(objeto, CAMPO_SEMILLA);
            JsonElement elemento = objeto.get(CAMPO_SEMILLA);

            if (!elemento.isJsonPrimitive() || !elemento.getAsJsonPrimitive().isNumber()) {
                throw new IllegalArgumentException(MENSAJE_CAMPO_SEMILLA_ENTERA);
            }

            JsonPrimitive valor = elemento.getAsJsonPrimitive();

            try {
                valor.getAsBigDecimal().longValueExact();

            } catch (ArithmeticException | NumberFormatException e) {
                throw new IllegalArgumentException(MENSAJE_CAMPO_SEMILLA_ENTERA_VALIDA, e);
            }
        }

        /** Valida que cofres valga 0 o mas y este presente. */
        private void validarCofres() {
            validarEnteroPresente(objeto, CAMPO_COFRES);

            if (this.cofres < 0) {
                throw new IllegalArgumentException(MENSAJE_CAMPO_COFRES_NO_NEGATIVO);
            }
        }

        /** Valida que monstruos valga 0 o mas y este presente. */
        private void validarMonstruos() {
            validarEnteroPresente(objeto, CAMPO_MONSTRUOS);

            if (this.monstruos < 0) {
                throw new IllegalArgumentException(MENSAJE_CAMPO_MONSTRUOS_NO_NEGATIVO);
            }
        }

        /** Valida que conSalida sea un booleano y este presente. */
        private void validarConSalida() {
            validarCampoPresente(objeto, CAMPO_CON_SALIDA);
            JsonElement elemento = objeto.get(CAMPO_CON_SALIDA);

            if (!elemento.isJsonPrimitive() || !elemento.getAsJsonPrimitive().isBoolean()) {
                throw new IllegalArgumentException(MENSAJE_CAMPO_CON_SALIDA_BOOLEANO);
            }
        }

        /** Valida que el campo entero este presente, sea numero y no pierda
         *  precision al convertirse.
         *  Post: no modifica nada; interrumpe con excepcion si no cumple. */
        private void validarEnteroPresente(JsonObject objeto, String campo) {
            validarCampoPresente(objeto, campo);
            JsonElement elemento = objeto.get(campo);

            if (!elemento.isJsonPrimitive() || !elemento.getAsJsonPrimitive().isNumber()) {
                throw new IllegalArgumentException(String.format(FORMATO_CAMPO_ENTERO, campo));
            }

            JsonPrimitive valor = elemento.getAsJsonPrimitive();

            try {
                valor.getAsBigDecimal().intValueExact();

            } catch (ArithmeticException | NumberFormatException e) {
                throw new IllegalArgumentException(String.format(FORMATO_CAMPO_ENTERO_VALIDO, campo), e);
            }
        }

        /** Valida que el campo este presente en el objeto y no sea null.
         *  Post: no modifica nada; interrumpe con excepcion si no cumple. */
        private void validarCampoPresente(JsonObject objeto, String campo) {
            if (!objeto.has(campo) || objeto.get(campo).isJsonNull()) {
                throw new IllegalArgumentException(String.format(FORMATO_CAMPO_OBLIGATORIO, campo));
            }
        }
    }

    private static class JsonSalida {
        public int version; // Debe ser 1
        public String generador;
        public JsonEntrada parametros;
        public Coordenada entrada;
        public Coordenada salida;
        public String[] plano;

        /** Crea la salida del generador con los datos de contexto.
        *  Post: la salida queda lista para completarle entrada, salida y
        *  plano. */
        public JsonSalida(int version, String generador, JsonEntrada parametros) {
            this.version = version;
            this.generador = generador;
            this.parametros = parametros;
        }

        /** @return la salida serializada como texto JSON */
        @Override
        public String toString() {
            return new Gson().toJson(this);
        }
    }

    private static class Coordenada {
        public int fila;
        public int columna;

        /** Crea una coordenada del plano, numerada desde 1.
         *  Post: la coordenada queda lista para usarse, sin validar
         *  limites. */
        Coordenada(int fila, int columna) {
            this.fila = fila;
            this.columna = columna;
        }

        /** @return la distancia Manhattan hasta la coordenada recibida */
        public int distanciaManhattan(Coordenada o) {
            return Math.abs(o.fila - this.fila) + Math.abs(o.columna - this.columna);
        }

        /** Indica si la coordenada es igual a la recibida: misma fila y
         *  misma columna.
         *  Pre: nada.
         *  Post: no modifica la coordenada. */
        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            Coordenada that = (Coordenada) o;
            return fila == that.fila && columna == that.columna;
        }

        /** @return el codigo hash de la coordenada, coherente con equals */
        @Override
        public int hashCode() {
            return Objects.hash(fila, columna);
        }
    }

    private static class Plano {
        private static final int[][] DIRECCIONES = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        private final String FORMATO_FUERA_DE_RANGO = "Coordenada fuera de rango";
        final int tope_filas;
        final int tope_columnas;
        char[][] plano;

        /** Crea un plano cuadrado de paredes con los limites pedidos.
         *  Pre: filas y columnas mayores a 0.
         *  Post: el plano queda sin celdas(visibles): todas con el caracter
         *  por defecto, listo para tallarse. */
        Plano(int filas, int columnas) {
            this.tope_filas = filas;
            this.tope_columnas = columnas;
            this.plano = new char[filas][columnas];
        }

        /** Indica si la coordenada esta dentro de los limites del plano
         *  completo (incluye el borde).
         *  Pre: cord != null.
         *  Post: no modifica el plano. */
        public boolean enPlano(Coordenada cord) {
            return cord.fila > 0 && cord.columna > 0 && cord.fila <= tope_filas && cord.columna <= tope_columnas;
        }

        /** Indica si la coordenada esta dentro del interior del plano: sin
         *  contar el borde de pared.
         *  Pre: cord != null.
         *  Post: no modifica el plano. */
        private boolean enPlanoInterior(Coordenada cord) {
            return cord.fila > 1 && cord.columna > 1 && cord.fila < tope_filas && cord.columna < tope_columnas;
        }

        /** Devuelve el caracter de la celda de la coordenada.
         *  Pre: la coordenada esta dentro de los limites del plano.
         *  Post: no modifica el plano. */
        public char getCelda(Coordenada cord) {
            if (!enPlano(cord)) {
                throw new IllegalArgumentException(FORMATO_FUERA_DE_RANGO);
            }
            return plano[cord.fila - 1][cord.columna - 1];
        }

        /** Cambia el caracter de la celda de la coordenada.
         *  Pre: la coordenada esta dentro de los limites del plano.
         *  Post: la celda de la coordenada tiene el simbolo recibido. */
        public void setCelda(Coordenada cord, char simbolo) {
            if (!enPlano(cord)) {
                throw new IllegalArgumentException(FORMATO_FUERA_DE_RANGO);
            }
            plano[cord.fila - 1][cord.columna - 1] = simbolo;
        }

        /** Cambia la celda intermedia entre inicio y fin, si son vecinas a
         *  distancia dos en linea recta: es el paso que se quita al avanzar
         *  de a dos al tallar.
         *  Pre: inicio y fin dentro de los limites del plano y alineadas en
         *  fila o en columna.
         *  Post: la celda intermedia queda con el simbolo recibido, y si
         *  inicio y fin no estan alineadas, no se cambia ninguna celda. */
        public Coordenada setCeldaMedio(Coordenada inicio, Coordenada fin, char simbolo) {
            if (!enPlano(inicio) || !enPlano(fin)) {
                throw new IllegalArgumentException(FORMATO_FUERA_DE_RANGO);
            }

            Coordenada diferencia = new Coordenada(fin.fila - inicio.fila, fin.columna - inicio.columna);
            Coordenada objetivo = null;

            if (diferencia.fila == 0 && diferencia.columna != 0) {
                objetivo = new Coordenada(inicio.fila, inicio.columna + diferencia.columna / 2);
                setCelda(objetivo, simbolo);

            } else if (diferencia.fila != 0 && diferencia.columna == 0) {
                objetivo = new Coordenada(inicio.fila + diferencia.fila / 2, inicio.columna);
                setCelda(objetivo, simbolo);
            }

            return objetivo;
        }

        /** Devuelve las coordenadas vecinas ortogonales de la coordenada a
         *  la distancia dada que estan dentro del interior y tienen el
         *  simbolo pedido.
         *  Pre: cord dentro de los limites del plano, distancia mayor a 0.
         *  Post: devuelve un arreglo nuevo; modificarlo no altera el plano. */
        public Coordenada[] vecinas(Coordenada cord, int distancia, char tipo) {
            List<Coordenada> candidatas = new ArrayList<>();

            for (int[] direccion : DIRECCIONES) {
                Coordenada candidata = new Coordenada(
                        cord.fila + direccion[0] * distancia, cord.columna + direccion[1] * distancia);

                if (enPlanoInterior(candidata) && getCelda(candidata) == tipo) {
                    candidatas.add(candidata);
                }
            }

            return candidatas.toArray(new Coordenada[0]);
        }

        /** @return la coordenada minima del interior del plano */
        public Coordenada coordenadaMinimaInterior() {
            return new Coordenada(2, 2);
        }

        /** @return la coordenada maxima del interior del plano */
        public Coordenada coordenadaMaximaInterior() {
            return new Coordenada(tope_filas - 1, tope_columnas - 1);
        }

        /** Devuelve la coordenada transitable mas lejana a la inicial,
         *  recorriendo el plano con BFS (sin contar el costo del terreno).
         *  Pre: la inicial esta dentro de los limites y no es pared.
         *  Post: no modifica el plano; si la inicial no cumple, interrumpe
         *  con excepcion. */
        public Coordenada coordenadaMasLejana(Coordenada inicio, char pared) {
            if (!enPlano(inicio) || getCelda(inicio) == pared) {
                throw new IllegalArgumentException(MENSAJE_ENTRADA_BFS_INVALIDA);
            }

            int[][] distancias = new int[tope_filas][tope_columnas];

            for (int[] fila : distancias) {
                Arrays.fill(fila, -1);
            }

            Deque<Coordenada> pendientes = new ArrayDeque<>(); // la cola del BFS
            pendientes.addLast(inicio);
            distancias[inicio.fila - 1][inicio.columna - 1] = 0;
            Coordenada masLejana = inicio;

            while (!pendientes.isEmpty()) {
                masLejana = visitarVecinas(pendientes.poll(), pendientes, distancias, masLejana, pared);
            }

            return masLejana;
        }

        /** Recorre las vecinas de la celda actual en el BFS: les asigna su
         *  distancia, las encola y actualiza la mas lejana encontrada.
         *  Pre: actual tiene distancia asignada en el arreglo de distancias.
         *  Post: las vecinas no visitadas y no pared quedan con distancia
         *  asignada y encoladas; devuelve la mas lejana actualizada. */
        private Coordenada visitarVecinas(
                Coordenada actual, Deque<Coordenada> pendientes, int[][] distancias,
                Coordenada masLejana, char pared) {
            int distancia = distancias[actual.fila - 1][actual.columna - 1] + 1;
            for (int[] direccion : DIRECCIONES) {
                Coordenada vecina = new Coordenada(
                        actual.fila + direccion[0], actual.columna + direccion[1]);

                if (enPlano(vecina) && getCelda(vecina) != pared
                        && distancias[vecina.fila - 1][vecina.columna - 1] == -1) {
                    distancias[vecina.fila - 1][vecina.columna - 1] = distancia;
                    pendientes.addLast(vecina);

                    if (distancia > distancias[masLejana.fila - 1][masLejana.columna - 1]) {
                        masLejana = vecina;
                    }
                }
            }

            return masLejana;
        }

        /** Devuelve las coordenadas del interior con el simbolo pedido,
         *  recorriendo el plano en orden: primero por filas, despues por
         *  columnas.
         *  Pre: nada.
         *  Post: devuelve una lista nueva; modificarla no altera el plano. */
        public List<Coordenada> celdasCon(char simbolo) {
            List<Coordenada> celdas = new ArrayList<>();

            for (int fila = 2; fila < tope_filas; fila++) {
                for (int columna = 2; columna < tope_columnas; columna++) {
                    Coordenada celda = new Coordenada(fila, columna);

                    if (getCelda(celda) == simbolo) {
                        celdas.add(celda);
                    }
                }
            }

            return celdas;
        }

        /** Devuelve las paredes del interior que separan dos pisos, ya sea
         *  horizontal o verticalmente: son candidatas a bifurcacion.
         *  Pre: nada.
         *  Post: devuelve una lista nueva; modificarla no altera el plano. */
        public List<Coordenada> paredesEntrePisos() {
            List<Coordenada> paredes = new ArrayList<>();
            for (int fila = 2; fila < tope_filas; fila++) {
                for (int columna = 2; columna < tope_columnas; columna++) {
                    agregarParedSiUnePisos(paredes, new Coordenada(fila, columna));
                }
            }

            return paredes;
        }

        /** Agrega la coordenada a la lista si es pared con piso a ambos
         *  lados, ya sea horizontal o verticalmente.
         *  Pre: la coordenada esta dentro del interior del plano.
         *  Post: la lista queda con la coordenada agregada si cumple; si
         *  no, queda como estaba. */
        private void agregarParedSiUnePisos(List<Coordenada> paredes, Coordenada pared) {
            if (getCelda(pared) != SIMBOLO_PARED) {
                return;
            }

            boolean uneHorizontal = getCelda(new Coordenada(pared.fila, pared.columna - 1)) == SIMBOLO_PISO
                    && getCelda(new Coordenada(pared.fila, pared.columna + 1)) == SIMBOLO_PISO;

            boolean uneVertical = getCelda(new Coordenada(pared.fila - 1, pared.columna)) == SIMBOLO_PISO
                    && getCelda(new Coordenada(pared.fila + 1, pared.columna)) == SIMBOLO_PISO;

            if (uneHorizontal || uneVertical) {
                paredes.add(pared);
            }
        }

        /** Cambia a piso la primera pared del interior que toca un piso, si
         *  existe.
         *  Pre: nada.
         *  Post: si abrio una pared, el plano tiene una celda transitable
         *  mas; si no encontro ninguna candidata, el plano queda intacto. */
        public boolean abrirParedAdyacente() {
            boolean abierta = false;

            for (int fila = 2; fila < tope_filas; fila++) {
                for (int columna = 2; columna < tope_columnas; columna++) {
                    Coordenada candidata = new Coordenada(fila, columna);

                    if (!abierta && getCelda(candidata) == SIMBOLO_PARED && tocaPiso(candidata)) {
                        setCelda(candidata, SIMBOLO_PISO);
                        abierta = true;
                    }
                }
            }
            return abierta;
        }

        /** Indica si alguna vecina ortogonal de la celda no es pared.
         *  Pre: la celda esta dentro de los limites del plano y todas sus
         *  vecinas tambien.
         *  Post: no modifica el plano. */
        private boolean tocaPiso(Coordenada celda) {
            boolean toca = false;

            int paso = 0;
            int[] direccion = null;

            while (!toca && paso < DIRECCIONES.length) {
                direccion = DIRECCIONES[paso];
                Coordenada vecina = new Coordenada(celda.fila + direccion[0], celda.columna + direccion[1]);
                toca = getCelda(vecina) != SIMBOLO_PARED;
                paso ++;
            }

            return toca;
        }

        /** @return el plano como cadenas, una por fila */
        public String[] toStringArray() {
            String[] destino = new String[tope_filas];
            int fila = 0;

            while (fila < tope_filas) {
                destino[fila] = new String(plano[fila]);
                fila++;
            }

            return destino;
        }
    }

    private Random generadorRandom;

    /** Genera el laberinto: parsea y valida el pedido, talla el laberinto
     *  con una semilla fija, abre bifurcaciones y reparte entrada, salida,
     *  monstruos, agua, lava y cofres.
     *  Pre: parametrosJson es un objeto JSON con el formato del pedido,
     *  bien formado y dentro de sus rangos.
     *  Post: devuelve el JSON de salida con el plano como cadenas, la
     *  coordenada de entrada y, si corresponde, la de salida; si el pedido
     *  no cumple o no hay celdas suficientes para ubicar todo, interrumpe
     *  con excepcion. */
    @Override
    public String generar(String parametrosJson) {
        JsonEntrada jsonEntrada = new JsonEntrada(parametrosJson);
        generadorRandom = new Random(jsonEntrada.semilla);
        Plano plano = new Plano(jsonEntrada.filas, jsonEntrada.columnas);
        llenarConPared(plano, jsonEntrada.filas, jsonEntrada.columnas);
        tallarLaberinto(plano);
        abrirBifurcaciones(plano);
        JsonSalida jsonSalida = new JsonSalida(VERSION, NOMBRE_GENERADOR, jsonEntrada);
        popularPlano(plano, jsonEntrada, jsonSalida);
        jsonSalida.plano = plano.toStringArray();

        return jsonSalida.toString();
    }

    /** Talla el laberinto sobre la grilla de paredes con recorrido en
     *  profundidad: desde una celda interior sorteada, avanza dos posiciones
     *  por vez hacia paredes vecinas, convierte en piso la celda de en medio
     *  y la destino, y retrocede al no tener mas avanzes.
     *  Pre: el plano esta lleno de paredes.
     *  Post: el plano queda con el laberinto tallado: todas las celdas
     *  interiores a paso par desde el minimo quedan conectadas. */
    private void tallarLaberinto(Plano plano) {
        Deque<Coordenada> pila = new ArrayDeque<>();

        Coordenada celdaInicial = coordenadaRandom(plano.coordenadaMinimaInterior(), plano.coordenadaMaximaInterior());
        plano.setCelda(celdaInicial, SIMBOLO_PISO);
        pila.push(celdaInicial);

        while (!pila.isEmpty()) {
            Coordenada celdaActual = pila.peek();
            Coordenada[] vecinasPared = plano.vecinas(celdaActual, 2, SIMBOLO_PARED);
            if (vecinasPared.length > 0) {
                int indiceVecina = generadorRandom.nextInt(vecinasPared.length);
                Coordenada vecina = vecinasPared[indiceVecina];
                plano.setCeldaMedio(celdaActual, vecina, SIMBOLO_PISO);
                plano.setCelda(vecina, SIMBOLO_PISO);
                pila.push(vecina);

            } else {
                pila.pop();
            }
        }
    }

    /** Convierte en piso un porcentaje de las paredes que separan dos
     *  pisos, para crear ciclos en el laberinto; al menos una si hay
     *  candidatas.
     *  Pre: el laberinto ya esta tallado en el plano.
     *  Post: la cantidad calculada de paredes candidatas (10% minimo 1)
     *  queda como piso y la lista de candidatas queda reducida en esas
     *  mismas celdas. */
    private void abrirBifurcaciones(Plano plano) {
        List<Coordenada> candidatas = plano.paredesEntrePisos();
        // El 10% de las candidatas será convertida a piso, pero si eso resulta en 0,
        // entonces mínimo 1 a menos que candidatas.size es 0
        int cantidad = Math.min(candidatas.size(), Math.max(MINIMO_BIFURCACIONES, candidatas.size() / PORCENTAJE_BIFURCACIONES));
        for (int abiertas = 0; abiertas < cantidad; abiertas++) {
            int indice = generadorRandom.nextInt(candidatas.size());
            plano.setCelda(candidatas.remove(indice), SIMBOLO_PISO);
        }
    }

    /** Reparte los elementos del pedido sobre los pisos del plano: entrada
     *  sorteada, salida en la celda mas lejana por BFS, monstruos a
     *  distancia minima de la entrada y, por ultimo, agua, lava y cofres
     *  sorteados.
     *  Pre: el plano ya tiene el laberinto tallado y sus bifurcaciones
     *  abiertas.
     *  Post: el plano queda con todos los elementos del pedido ubicados, la
     *  salida registra entrada, salida (o null) y las coordenadas; si no
     *  hay celdas suficientes, interrumpe con excepcion. */
    private void popularPlano(Plano plano, JsonEntrada jsonEntrada, JsonSalida jsonSalida) {
        // El agua y la lava salen del 25% de las celdas transitables
        // que el tallado dejo, repartido por dificultad:
        // FACIL usa el 40% del tope, MEDIO el 70% y DIFICIL el tope entero.
        int transitables = plano.celdasCon(SIMBOLO_PISO).size();
        int topeHostil = transitables * PORCENTAJE_MAXIMO_TERRENO_HOSTIL / 100;
        int factor = jsonEntrada.dificultad.equals(DIFICULTAD_FACIL) ? FACTOR_HOSTIL_FACIL
                : jsonEntrada.dificultad.equals(DIFICULTAD_MEDIO) ? FACTOR_HOSTIL_MEDIO : FACTOR_HOSTIL_DIFICIL;
        int totalHostil = topeHostil * factor / 100;

        // el reparto agua/lava respeta la proporcion de la dificultad
        int pedidaAgua = cantidadDeAgua(jsonEntrada.dificultad, jsonEntrada.filas, jsonEntrada.columnas);
        int pedidaLava = cantidadDeLava(jsonEntrada.dificultad, jsonEntrada.filas, jsonEntrada.columnas);
        int cantidadAgua = pedidaAgua * totalHostil / Math.max(pedidaAgua + pedidaLava, 1);
        int cantidadLava = totalHostil - cantidadAgua; // el resto, para no perder celdas por el redondeo

        // El 1 es para la entrada
        int celdasNecesarias = cantidadAgua + cantidadLava + jsonEntrada.cofres + jsonEntrada.monstruos
                + 1 + (jsonEntrada.conSalida ? 1 : 0);
        asegurarCeldasDisponibles(plano, celdasNecesarias);

        List<Coordenada> libres = plano.celdasCon(SIMBOLO_PISO);

        Coordenada entrada = libres.remove(generadorRandom.nextInt(libres.size()));
        plano.setCelda(entrada, SIMBOLO_ENTRADA);
        Coordenada salida;
        if (jsonEntrada.conSalida) {
            salida = plano.coordenadaMasLejana(entrada, SIMBOLO_PARED);
            libres.removeIf(celda -> celda.equals(salida));
            plano.setCelda(salida, SIMBOLO_SALIDA);

        } else {
            salida = null;
        }

        jsonSalida.entrada = entrada;
        jsonSalida.salida = salida;

        ubicarMonstruos(plano, libres, entrada, jsonEntrada.monstruos);
        ubicarDecoracion(plano, libres, SIMBOLO_AGUA, cantidadAgua);
        ubicarDecoracion(plano, libres, SIMBOLO_LAVA, cantidadLava);
        ubicarDecoracion(plano, libres, SIMBOLO_COFRE, jsonEntrada.cofres);
    }

    /** Sortea posiciones para los monstruos entre las celdas libres que
     *  estan a distancia Manhattan mayor o igual a tres de la entrada, y las
     *  marca en el plano.
     *  Pre: todas las celdas de la lista libres son piso en el plano y la
     *  entrada ya esta ubicada.
     *  Post: las celdas sorteadas quedan como monstruo en el plano y
     *  removidas de libres; si no alcanzan las celdas validas, interrumpe
     *  con excepcion y el plano queda sin monstruos. */
    private void ubicarMonstruos(
            Plano plano, List<Coordenada> libres, Coordenada entrada, int cantidad) {
        List<Coordenada> celdasValidas = new ArrayList<>();

        for (Coordenada celda : libres) {
            if (celda.distanciaManhattan(entrada) >= DISTANCIA_MINIMA_MONSTRUOS) {
                celdasValidas.add(celda);
            }
        }

        if (celdasValidas.size() < cantidad) {
            throw new IllegalArgumentException(MENSAJE_MONSTRUOS_UBICACION_IMPOSIBLE);
        }

        for (int i = 0; i < cantidad; i++) {
            Coordenada monstruo = celdasValidas.remove(generadorRandom.nextInt(celdasValidas.size()));
            libres.removeIf(celda -> celda.equals(monstruo));
            plano.setCelda(monstruo, SIMBOLO_MONSTRUO);
        }
    }

    /** Abre paredes hasta que la cantidad de pisos alcance la pedida.
     *  Pre: el laberinto ya esta tallado.
     *  Post: el plano queda con al menos la cantidad necesaria de pisos; si
     *  no quedan paredes que tocar un piso, interrumpe con excepcion. */
    private void asegurarCeldasDisponibles(Plano plano, int necesarias) {
        while (plano.celdasCon(SIMBOLO_PISO).size() < necesarias) {
            if (!plano.abrirParedAdyacente()) {
                throw new IllegalArgumentException(MENSAJE_CANTIDAD_CELDAS_INSUFICIENTE);
            }
        }
    }

    /** Sortea celdas de la lista de libres y las marca con el simbolo.
     *  Pre: la lista libres tiene al menos la cantidad de celdas pedida y
     *  todas son piso en el plano.
     *  Post: las celdas sorteadas quedan con el simbolo en el plano y
     *  removidas de libres. */
    private void ubicarDecoracion(Plano plano, List<Coordenada> libres, char simbolo, int cantidad) {
        for (int i = 0; i < cantidad; i++) {
            int indice = generadorRandom.nextInt(libres.size());
            plano.setCelda(libres.remove(indice), simbolo);
        }
    }

    /** @return la cantidad de celdas de agua segun el porcentaje de la
     *  dificultad, sobre el interior del plano */
    private int cantidadDeAgua(String dificultad, int filas, int columnas) {
        int porcentaje = dificultad.equals(DIFICULTAD_FACIL) ? PORCENTAJE_AGUA_FACIL
                : dificultad.equals(DIFICULTAD_MEDIO) ? PORCENTAJE_AGUA_MEDIO : PORCENTAJE_AGUA_DIFICIL;

        return (filas - 2) * (columnas - 2) * porcentaje / 100;
    }

    /** @return la cantidad de celdas de lava segun el porcentaje de la
     *  dificultad, sobre el interior del plano */
    private int cantidadDeLava(String dificultad, int filas, int columnas) {
        int porcentaje = dificultad.equals(DIFICULTAD_FACIL) ? PORCENTAJE_LAVA_FACIL
                : dificultad.equals(DIFICULTAD_MEDIO) ? PORCENTAJE_LAVA_MEDIO : PORCENTAJE_LAVA_DIFICIL;

        return (filas - 2) * (columnas - 2) * porcentaje / 100;
    }

    /** @return una coordenada interior sorteada entre los limites recibidos,
     *  inclusive */
    private Coordenada coordenadaRandom(Coordenada minimos, Coordenada maximos) {
        return new Coordenada(generadorRandom.nextInt(minimos.fila, maximos.fila + 1),
                generadorRandom.nextInt(minimos.columna, maximos.columna + 1));
    }

    /** Llena todas las celdas del plano con pared.
     *  Pre: nada.
     *  Post: toda la grilla del plano queda con paredes. */
    private void llenarConPared(Plano plano, int tope_filas, int tope_columnas) {
        for (int fila = 1; fila <= tope_filas; fila++) {
            for (int columna = 1; columna <= tope_columnas; columna++) {
                plano.setCelda(new Coordenada(fila, columna), SIMBOLO_PARED);
            }
        }
    }
}
