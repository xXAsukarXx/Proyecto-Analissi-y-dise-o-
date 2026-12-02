/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package algoritmos;

import estructuras.Arco;
import estructuras.Grafo;
import estructuras.Vertice;
import modelo.Sede;
import modelo.TipoServicio;

public class Dijkstra {

    // Calcula el camino mínimo dirigido entre 'origen' y 'destino'
    public static RutaResultado calcularRuta(Grafo grafo, Vertice origen, Vertice destino) {
        int n = grafo.totalVertices;
        if (origen == null || destino == null || n == 0) {
            return new RutaResultado(false, Integer.MAX_VALUE, new Vertice[0]);
        }

        int[] distancias = new int[n];
        boolean[] visitados = new boolean[n];
        Vertice[] previos = new Vertice[n];

        for (int i = 0; i < n; i++) {
            distancias[i] = Integer.MAX_VALUE;
            visitados[i] = false;
            previos[i] = null;
        }

        distancias[origen.id] = 0;

        for (int i = 0; i < n; i++) {
            // Buscar el vértice no visitado con la menor distancia acumulada
            int u = -1;
            int minDist = Integer.MAX_VALUE;
            for (int v = 0; v < n; v++) {
                if (!visitados[v] && distancias[v] < minDist) {
                    minDist = distancias[v];
                    u = v;
                }
            }

            // Si no hay más vértices alcanzables o ya llegamos al destino, detenemos
            if (u == -1 || u == destino.id) {
                break;
            }

            visitados[u] = true;
            Vertice actual = grafo.buscarPorId(u);

            // Recorrer las calles (arcos) salientes del vértice actual
            Arco aux = actual.sigA;
            while (aux != null) {
                int v = aux.destino.id;
                if (!visitados[v] && distancias[u] != Integer.MAX_VALUE) {
                    int nuevaDist = distancias[u] + aux.peso;
                    if (nuevaDist < distancias[v]) {
                        distancias[v] = nuevaDist;
                        previos[v] = actual;
                    }
                }
                aux = aux.sigA;
            }
        }

        // Si la distancia al destino sigue siendo infinito, no hay ruta válida
        if (distancias[destino.id] == Integer.MAX_VALUE) {
            return new RutaResultado(false, Integer.MAX_VALUE, new Vertice[0]);
        }

        // Contar cuántos vértices conforman el camino para crear el arreglo exacto
        int pasos = 0;
        Vertice temp = destino;
        while (temp != null) {
            pasos++;
            temp = previos[temp.id];
        }

        // Rellenar el arreglo desde el final hacia el inicio
        Vertice[] camino = new Vertice[pasos];
        temp = destino;
        for (int i = pasos - 1; i >= 0; i--) {
            camino[i] = temp;
            temp = previos[temp.id];
        }

        return new RutaResultado(true, distancias[destino.id], camino);
    }

    // Evalúa todas las sedes compatibles y devuelve la ruta hacia/desde la más cercana por costo real
    public static RutaResultado buscarRutaSedeMasCercana(
            Grafo grafo, Sede inicioSedes, TipoServicio tipoRequerido,
            Vertice puntoEmergencia, boolean haciaEmergencia, Sede[] sedeElegidaOut) {

        RutaResultado mejorRuta = new RutaResultado(false, Integer.MAX_VALUE, new Vertice[0]);
        Sede mejorSede = null;

        Sede actual = inicioSedes;
        while (actual != null) {
            if (actual.tipo == tipoRequerido) {
                RutaResultado rutaCandidata;
                if (haciaEmergencia) {
                    // Ida: desde la sede hasta la emergencia
                    rutaCandidata = calcularRuta(grafo, actual.ubicacion, puntoEmergencia);
                } else {
                    // Regreso: desde la emergencia hasta la sede
                    rutaCandidata = calcularRuta(grafo, puntoEmergencia, actual.ubicacion);
                }

                if (rutaCandidata.alcanzable && rutaCandidata.costoTotal < mejorRuta.costoTotal) {
                    mejorRuta = rutaCandidata;
                    mejorSede = actual;
                }
            }
            actual = actual.sigSede;
        }

        if (sedeElegidaOut != null && sedeElegidaOut.length > 0) {
            sedeElegidaOut[0] = mejorSede;
        }
        return mejorRuta;
    }
}