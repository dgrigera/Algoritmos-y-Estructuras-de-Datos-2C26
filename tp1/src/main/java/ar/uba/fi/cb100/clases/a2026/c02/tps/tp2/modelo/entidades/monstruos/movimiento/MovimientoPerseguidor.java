package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.movimiento;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

import java.util.Comparator;
import java.util.HashMap;
import java.util.PriorityQueue;
import java.util.Random;

/*
 * estrategia que persigue al heroe: calcula con Dijkstra el camino de menor
 * costo de pisar cada tipo de celda y da un paso por el
 * no guarda nada, por eso se comparte entre varios monstruos
 * la usa el Cazador
 *
 * Dijkstra expande siempre la celda pendiente mas barata, asi que cuando
 * llega al heroe ese es el camino minimo
 * los costos los pone el plano: piso 1, agua 3, lava 8, por eso rodea antes que cruzar
 */
public class MovimientoPerseguidor implements EstrategiaDeMovimiento {

    private record Candidato(Posicion posicion, int costo) {}

    // devuelve la primera celda del camino mas barato hacia el heroe (o la actual si no hay camino)
    // inicial y azar no se usan en esta estrategia
    @Override
    public Posicion proponer(Plano plano, Posicion actual, Posicion inicial, Posicion heroe, Random azar) {
        Posicion origen = actual; // el origen es donde esta el monstruo
        if (origen.equals(heroe)) { // si ya esta sobre el heroe
            return origen; // no se mueve
        }

        // ----empieza Dijkstra-----

        //------preparacion para el Dijkstra------
        // EXPLICACION GENERAL: yendo hacia atras armo el camino completo desde el heroe hasta el cazador
        // Dijkstra tiene 3 estructuras
        HashMap<Posicion, Integer> costos = new HashMap<>(); // guarda cuanto cuesta llegar a cada celda
        HashMap<Posicion, Posicion> anteriores = new HashMap<>(); // guarda para cada celda desde que celda se llego a ella, o sea la anterior
        PriorityQueue<Candidato> pendientes = new PriorityQueue<>(Comparator.comparingInt(Candidato::costo)); // cola de prioridad con las celdas que faltan revisar
        // la cola de prioridad guarda candidatos, o sea celdas con su costo, y siempre saca primero el de menor costo

        costos.put(origen, 0); // punto de partida: llegar al origen cuesta 0
        pendientes.add(new Candidato(origen, 0)); // arranca la cola con el origen
        // -------termina preparacion para el Dijkstra--------------

        while (!pendientes.isEmpty()) { // mientras haya celdas que faltan revisar
            Candidato candidato = pendientes.poll(); // saca la de menor costo acumulado
            if (candidato.posicion().equals(heroe)) { // si es la celda del heroe
                break; // termina: ya se encontro el camino mas barato hasta el heroe
            }
            // la cola puede tener entradas viejas de una celda que despues se alcanzo mas barato
            if (candidato.costo() > costos.get(candidato.posicion())) { // si ya se encontro un camino mejor a esta celda
                continue; // descarta esta entrada vieja
            }
            for (Posicion vecina : plano.vecinasTransitables(candidato.posicion())) { // recorre las vecinas transitables
                // costo nuevo = lo acumulado hasta la actual + lo que cuesta pisar la vecina
                int costoNuevo = candidato.costo() + plano.costoDePisar(vecina);
                Integer costoConocido = costos.get(vecina); // costo que se conocia para la vecina (null si ninguno)
                if (costoConocido == null || costoNuevo < costoConocido) { // si no tenia costo o el nuevo es menor
                    costos.put(vecina, costoNuevo); // actualiza su costo
                    anteriores.put(vecina, candidato.posicion()); // anota que se llego desde la actual
                    pendientes.add(new Candidato(vecina, costoNuevo)); // la mete en la cola
                }
            }
        }
        // ------termina Dijkstra-----

        // reconstruccion del camino: se va para atras desde el heroe, usando "anteriores"
        if (!anteriores.containsKey(heroe)) { // si el heroe nunca recibio un anterior, no se llego a el
            return origen; // el monstruo se queda donde esta
        }
        Posicion paso = heroe; // si hay camino se retrocede desde el heroe
        while (!anteriores.get(paso).equals(origen)) { // de celda en celda usando anteriores
            paso = anteriores.get(paso); // hasta quedar en la que viene justo despues del origen
        }
        // solo se devuelve el PRIMER paso del camino, no todo: el monstruo da un paso por turno
        return paso; // en el turno siguiente el calculo se repite desde la nueva posicion
    }
}