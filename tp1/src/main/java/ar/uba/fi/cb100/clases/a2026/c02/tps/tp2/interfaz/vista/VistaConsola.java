package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.vista;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.conexiones.Escalera;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.conexiones.Pasillo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Entidad;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres.Cofre;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.Monstruo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Ubicacion;

import java.util.List;
import java.util.Objects;

/**
 * Representa un plano de la mazmorra mediante texto.
 * <p>
 * Asigna caracteres a los terrenos, celdas especiales
 * y entidades presentes en cada posición.
 * <p>
 * Prioriza visualmente al héroe, los monstruos
 * y los cofres sobre los elementos de la celda.
 * <p>
 * Agrega la información de energía del héroe
 * y presenta el resultado dentro de un marco textual.
 * No modifica el modelo recibido.
 */
public final class VistaConsola implements Vista {

    /**
     * Construye e imprime la representación textual
     * de un plano y del héroe.
     *
     * @param plano plano que se representará.
     * @param heroe héroe cuya energía se mostrará.
     * @throws NullPointerException si alguno
     *         de los argumentos es nulo.
     */
    @Override
    public void mostrar(Plano plano, Heroe heroe) {
        Objects.requireNonNull(plano, "El plano no puede ser nulo.");
        Objects.requireNonNull(heroe, "El héroe no puede ser nulo.");

        String imagen = construirImagen(plano, heroe);

        imprimirPorConsola(imagen);
    }

    /**
     * Compone una representación textual del plano y del héroe.
     * <p>
     * Concatena el mapa de caracteres,
     * una separación de línea y la información de energía.
     *
     * @param plano plano que se representará.
     * @param heroe héroe cuya información se incorporará.
     * @return cadena con la representación completa.
     */
    private String construirImagen(Plano plano, Heroe heroe) {
        StringBuilder imagen = new StringBuilder();

        imagen.append(componerMapa(plano));
        imagen.append("\n");
        imagen.append(componerHeroe(heroe));

        return imagen.toString();
    }

    /**
     * Construye el mapa textual de un plano.
     * <p>
     * Recorre todas sus celdas por filas y columnas,
     * incorporando el símbolo visual correspondiente
     * a cada posición.
     *
     * @param plano plano que se representará.
     * @return cadena con las filas del mapa.
     */
    private String componerMapa(Plano plano) {
        StringBuilder imagenPlano = new StringBuilder();

        for (int fila = 0; fila < plano.filas(); fila++) {
            for (int columna = 0; columna < plano.columnas(); columna++) {
                Posicion posicion = new Posicion(fila, columna);
                Celda celda = plano.obtenerCelda(posicion);

                imagenPlano.append(representar(celda));
            }

            imagenPlano.append("\n");
        }

        return imagenPlano.toString();
    }

    /**
     * Compone la información textual del héroe.
     * <p>
     * Incluye su energía actual y máxima,
     * así como su ubicación dentro de la mazmorra
     * cuando se encuentra disponible.
     *
     * @param heroe héroe cuya información se consultará.
     * @return cadena con la información del héroe.
     */
    private String componerHeroe(Heroe heroe) {
        StringBuilder informacion = new StringBuilder();

        informacion.append("Energía: ");
        informacion.append(heroe.obtenerEnergia());
        informacion.append(" / ");
        informacion.append(heroe.obtenerEnergiaMaxima());

        Ubicacion ubicacion = heroe.obtenerUbicacion();

        if (ubicacion != null) {
            informacion.append("\n");
            informacion.append(String.format(
                    "Ubicación: Tablero %d | Piso %d | Fila %d | Columna %d",
                    ubicacion.tablero() + 1,
                    ubicacion.piso() + 1,
                    ubicacion.posicion().fila() + 1,
                    ubicacion.posicion().columna() + 1
            ));
        }

        return informacion.toString();
    }

    /**
     * Obtiene el símbolo visual de una celda.
     * <p>
     * Prioriza las entidades presentes, distingue
     * las escaleras de los pasillos y utiliza el
     * símbolo propio de la celda en los demás casos.
     *
     * @param celda celda que se representará.
     * @return símbolo visual correspondiente.
     */
    private char representar(Celda celda) {
        List<Entidad> entidades = celda.entidades();

        if (!entidades.isEmpty()) {
            return simboloDe(entidades);
        }

        if (celda instanceof Escalera) {
            return 'X';
        }

        if (celda instanceof Pasillo) {
            return '=';
        }

        return celda.simbolo();
    }

    /**
     * Selecciona el símbolo de mayor prioridad visual
     * entre las entidades de una celda.
     * <p>
     * Prioriza al héroe, después a los monstruos
     * y finalmente a los cofres.
     * <p>
     * Devuelve un signo de interrogación
     * cuando no encuentra una entidad reconocida.
     *
     * @param entidades lista de entidades que se examinará.
     * @return símbolo de la entidad de mayor prioridad.
     */
    private char simboloDe(List<Entidad> entidades) {
        for (Entidad entidad : entidades) {
            if (entidad instanceof Heroe) {
                return 'H';
            }
        }

        for (Entidad entidad : entidades) {
            if (entidad instanceof Monstruo) {
                return 'M';
            }
        }

        for (Entidad entidad : entidades) {
            if (entidad instanceof Cofre) {
                return 'C';
            }
        }

        return '?';
    }

    /**
     * Imprime una representación textual dentro de un marco.
     * <p>
     * Determina el ancho máximo de las líneas recibidas
     * y agrega espacios de relleno para alinearlas.
     * <p>
     * Utiliza líneas horizontales y delimitadores
     * verticales para encerrar el contenido.
     *
     * @param imagen representación textual que se imprimirá.
     * @throws NullPointerException si la imagen es nula.
     */
    private void imprimirPorConsola(String imagen) {
        String[] lineas = imagen.split("\n");

        int ancho = 0;

        for (String linea : lineas) {
            ancho = Math.max(ancho, linea.length());
        }

        StringBuilder impresion = new StringBuilder();

        impresion.repeat("-", ancho + 2);
        impresion.append("\n");

        for (String linea : lineas) {
            impresion.append("|");
            impresion.append(linea);

            impresion.repeat(" ", ancho - linea.length());

            impresion.append("|");
            impresion.append("\n");
        }

        impresion.repeat("-", ancho + 2);

        System.out.println(impresion);
    }
}
