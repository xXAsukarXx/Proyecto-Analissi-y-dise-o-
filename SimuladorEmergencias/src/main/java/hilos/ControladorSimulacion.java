package hilos;

import estructuras.Grafo;
import estructuras.ListaCircularDobleHistorial;
import estructuras.Vertice;
import java.util.Random;
import modelo.Emergencia;
import modelo.Sede;
import modelo.TipoServicio;

public class ControladorSimulacion {
    public final Grafo grafo;
    public Sede inicioSedes;
    public final ListaCircularDobleHistorial historial;
    public Emergencia inicioEmergencias; // Lista enlazada sin límite de emergencias
    public int contadorEmergencias;
    private ObservadorSimulacion observador;
    private final Random random;

    public ControladorSimulacion() {
        this.grafo = new Grafo();
        this.historial = new ListaCircularDobleHistorial();
        this.inicioEmergencias = null;
        this.contadorEmergencias = 0;
        this.random = new Random();
    }

    public void setObservador(ObservadorSimulacion observador) {
        this.observador = observador;
    }

    // Inicializa la ciudad y genera aleatoriamente las sedes (mínimo 1 de cada tipo, en vértices distintos)
    public void inicializarSimulacion() {
        grafo.construirCiudad();
        inicioSedes = null;
        inicioEmergencias = null;
        contadorEmergencias = 0;

        boolean[] verticesOcupados = new boolean[grafo.totalVertices];

        // Generar entre 1 y 3 sedes de cada tipo
        generarSedesPorTipo(TipoServicio.HOSPITAL, "Hospital", 1 + random.nextInt(3), verticesOcupados);
        generarSedesPorTipo(TipoServicio.BOMBEROS, "Bomberos", 1 + random.nextInt(3), verticesOcupados);
        generarSedesPorTipo(TipoServicio.POLICIA, "Policía", 1 + random.nextInt(3), verticesOcupados);
    }

    private void generarSedesPorTipo(TipoServicio tipo, String prefijo, int cantidad, boolean[] ocupados) {
        for (int i = 1; i <= cantidad; i++) {
            int idVertice;
            do {
                idVertice = random.nextInt(grafo.totalVertices);
            } while (ocupados[idVertice]);

            ocupados[idVertice] = true;
            Vertice ubicacion = grafo.buscarPorId(idVertice);
            Sede nueva = new Sede(prefijo + " " + i, tipo, ubicacion);

            if (inicioSedes == null) {
                inicioSedes = nueva;
            } else {
                Sede temp = inicioSedes;
                while (temp.sigSede != null) {
                    temp = temp.sigSede;
                }
                temp.sigSede = nueva;
            }
        }
    }

    // Genera 1 nueva emergencia en un hilo independiente (sin límite)
    public synchronized void generarEmergencia() {
        contadorEmergencias++;

        // Seleccionar tipo de emergencia aleatorio
        TipoServicio[] tipos = TipoServicio.values();
        TipoServicio tipoAleatorio = tipos[random.nextInt(tipos.length)];

        // Seleccionar intersección aleatoria
        Vertice verticeAleatorio = grafo.buscarPorId(random.nextInt(grafo.totalVertices));

        Emergencia nuevaEmergencia = new Emergencia(contadorEmergencias, tipoAleatorio, verticeAleatorio);

        // Insertar al final de la lista enlazada de emergencias
        if (inicioEmergencias == null) {
            inicioEmergencias = nuevaEmergencia;
        } else {
            Emergencia temp = inicioEmergencias;
            while (temp.sigEmergencia != null) {
                temp = temp.sigEmergencia;
            }
            temp.sigEmergencia = nuevaEmergencia;
        }

        // Lanzar hilo independiente para atender esta emergencia
        HiloEmergencia hilo = new HiloEmergencia(grafo, inicioSedes, nuevaEmergencia, historial, observador);
        hilo.start();
    }

    // Genera un lote de 3 emergencias simultáneas (cada una con su propio hilo)
    public void generarTresEmergencias() {
        for (int i = 0; i < 3; i++) {
            generarEmergencia();
        }
    }
}