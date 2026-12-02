/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hilos;

import algoritmos.Dijkstra;
import algoritmos.RutaResultado;
import estructuras.Grafo;
import estructuras.ListaCircularDobleHistorial;
import estructuras.Vertice;
import javax.swing.SwingUtilities;
import modelo.Emergencia;
import modelo.Sede;

public class HiloEmergencia extends Thread {
    private final Grafo grafo;
    private final Sede inicioSedes;
    private final Emergencia emergencia;
    private final ListaCircularDobleHistorial historial;
    private final ObservadorSimulacion observador;

    public HiloEmergencia(Grafo grafo, Sede inicioSedes, Emergencia emergencia,
                          ListaCircularDobleHistorial historial, ObservadorSimulacion observador) {
        this.grafo = grafo;
        this.inicioSedes = inicioSedes;
        this.emergencia = emergencia;
        this.historial = historial;
        this.observador = observador;
    }

    @Override
    public void run() {
        try {
            // 1. Buscar la sede compatible con menor costo real hacia la emergencia
            Sede[] sedeIdaOut = new Sede[1];
            RutaResultado rutaIda = Dijkstra.buscarRutaSedeMasCercana(
                    grafo, inicioSedes, emergencia.tipo, emergencia.ubicacion, true, sedeIdaOut);

            if (!rutaIda.alcanzable || sedeIdaOut[0] == null) {
                emergencia.estado = "Sin ruta de ida";
                notificarLog("Emergencia #" + emergencia.id + " (" + emergencia.tipo.nombreEmergencia
                        + " en " + emergencia.ubicacion.nombre + "): No existe ruta desde ninguna sede.");
                historial.insertarFinal(emergencia.id, emergencia.tipo.nombreEmergencia,
                        emergencia.ubicacion.nombre, "Ninguna alcanzable", "No aplica", "Sin ruta de ida");
                notificarHistorial();
                notificarMapa();
                return;
            }

            emergencia.sedeSalida = sedeIdaOut[0];
            emergencia.vehiculoX = emergencia.sedeSalida.ubicacion.x;
            emergencia.vehiculoY = emergencia.sedeSalida.ubicacion.y;
            emergencia.vehiculoVisible = true;
            emergencia.estado = "En camino (" + emergencia.sedeSalida.nombre + ")";

            notificarLog("Emergencia #" + emergencia.id + " [" + emergencia.tipo.nombreEmergencia
                    + " en " + emergencia.ubicacion.nombre + "] -> Sale "
                    + emergencia.tipo.nombreVehiculo + " desde " + emergencia.sedeSalida.nombre
                    + " (Costo: " + rutaIda.costoTotal + ")");
            notificarMapa();

            // 2. Animar desplazamiento de IDA siguiendo los vértices del camino mínimo
            animarRecorrido(rutaIda.camino);

            // 3. Simular tiempo de atención en el sitio de la emergencia
            emergencia.estado = "Atendiendo en " + emergencia.ubicacion.nombre;
            notificarLog("Emergencia #" + emergencia.id + ": Unidad en sitio atendiendo "
                    + emergencia.tipo.nombreEmergencia + "...");
            notificarMapa();
            Thread.sleep(1200);

            // 4. Recalcular desde la emergencia hacia TODAS las sedes compatibles para el REGRESO
            Sede[] sedeRegresoOut = new Sede[1];
            RutaResultado rutaRegreso = Dijkstra.buscarRutaSedeMasCercana(
                    grafo, inicioSedes, emergencia.tipo, emergencia.ubicacion, false, sedeRegresoOut);

            if (!rutaRegreso.alcanzable || sedeRegresoOut[0] == null) {
                emergencia.sedeRegreso = null;
                emergencia.estado = "Atendida (sin ruta regreso)";
                emergencia.vehiculoVisible = false;
                notificarLog("Emergencia #" + emergencia.id + ": Atendida, pero no hay vía de regreso a sede.");
                historial.insertarFinal(emergencia.id, emergencia.tipo.nombreEmergencia,
                        emergencia.ubicacion.nombre, emergencia.sedeSalida.nombre,
                        "Sin ruta de regreso", "Atendida (sin retorno)");
                notificarHistorial();
                notificarMapa();
                return;
            }

            emergencia.sedeRegreso = sedeRegresoOut[0];
            emergencia.estado = "Regresando a " + emergencia.sedeRegreso.nombre;
            notificarLog("Emergencia #" + emergencia.id + ": Regresando hacia "
                    + emergencia.sedeRegreso.nombre + " (Costo regreso: " + rutaRegreso.costoTotal + ")");
            notificarMapa();

            // 5. Animar desplazamiento de REGRESO
            animarRecorrido(rutaRegreso.camino);

            // 6. Finalizar atención y guardar en la Lista Circular Doblemente Enlazada
            emergencia.vehiculoVisible = false;
            emergencia.estado = "Finalizada";
            notificarLog("Emergencia #" + emergencia.id + " completada. Unidad arribó a "
                    + emergencia.sedeRegreso.nombre + ".");

            historial.insertarFinal(
                    emergencia.id,
                    emergencia.tipo.nombreEmergencia,
                    emergencia.ubicacion.nombre,
                    emergencia.sedeSalida.nombre,
                    emergencia.sedeRegreso.nombre,
                    "Atendida con éxito"
            );
            notificarHistorial();
            notificarMapa();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // Mueve suavemente el vehículo tramo a tramo por cada arista del camino calculado
    private void animarRecorrido(Vertice[] camino) throws InterruptedException {
        if (camino == null || camino.length == 0) return;

        emergencia.vehiculoX = camino[0].x;
        emergencia.vehiculoY = camino[0].y;
        notificarMapa();

        for (int i = 0; i < camino.length - 1; i++) {
            Vertice origen = camino[i];
            Vertice destino = camino[i + 1];

            int pasos = 25; // Cantidad de fotogramas intermedios por calle
            for (int p = 1; p <= pasos; p++) {
                double t = (double) p / pasos;
                emergencia.vehiculoX = origen.x + (destino.x - origen.x) * t;
                emergencia.vehiculoY = origen.y + (destino.y - origen.y) * t;
                notificarMapa();
                Thread.sleep(35); // Velocidad fluida (~35 ms por paso)
            }
        }
    }

    private void notificarMapa() {
        if (observador != null) {
            SwingUtilities.invokeLater(() -> observador.onActualizarMapa());
        }
    }

    private void notificarLog(String msg) {
        if (observador != null) {
            SwingUtilities.invokeLater(() -> observador.onRegistrarEvento(msg));
        }
    }

    private void notificarHistorial() {
        if (observador != null) {
            SwingUtilities.invokeLater(() -> observador.onHistorialActualizado());
        }
    }
}