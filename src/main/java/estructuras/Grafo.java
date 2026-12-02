/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package estructuras;

public class Grafo {
    public Vertice inicio;       // Primer vértice de la lista principal del grafo
    public int totalVertices;    // Contador de intersecciones creadas

    public Grafo() {
        this.inicio = null;
        this.totalVertices = 0;
    }

    // Inserta una nueva intersección (vértice) al final de la lista de vértices
    public Vertice insertarVertice(String nombre, int x, int y) {
        Vertice nuevo = new Vertice(totalVertices, nombre, x, y);
        totalVertices++;

        if (inicio == null) {
            inicio = nuevo;
        } else {
            Vertice temp = inicio;
            while (temp.sigV != null) {
                temp = temp.sigV;
            }
            temp.sigV = nuevo;
        }
        return nuevo;
    }

    // Inserta una calle de UN SOLO SENTIDO (origen -> destino) con un peso/distancia
    public void insertarArco(Vertice origen, Vertice destino, int peso) {
        if (origen == null || destino == null) return;

        Arco nuevo = new Arco(destino, peso);
        if (origen.sigA == null) {
            origen.sigA = nuevo;
        } else {
            Arco aux = origen.sigA;
            while (aux.sigA != null) {
                aux = aux.sigA;
            }
            aux.sigA = nuevo;
        }
    }

    // Inserta una calle de DOBLE SENTIDO (origen <-> destino)
    public void insertarDobleVia(Vertice v1, Vertice v2, int peso) {
        insertarArco(v1, v2, peso);
        insertarArco(v2, v1, peso);
    }

    // Busca y devuelve un vértice según su identificador numérico (id)
    public Vertice buscarPorId(int id) {
        Vertice temp = inicio;
        while (temp != null) {
            if (temp.id == id) {
                return temp;
            }
            temp = temp.sigV;
        }
        return null;
    }

    // Construye el mapa de la ciudad con 16 intersecciones, calles de 1 y 2 vías y pesos variados
    public void construirCiudad() {
        // Reiniciamos el grafo por si se vuelve a generar
        inicio = null;
        totalVertices = 0;

        // Creamos una matriz auxiliar temporal solo para conectar fácilmente la cuadrícula 4x4
        Vertice[][] mapa = new Vertice[4][4];
        int contador = 0;

        for (int fila = 0; fila < 4; fila++) {
            for (int col = 0; col < 4; col++) {
                int posX = 90 + (col * 170);
                int posY = 80 + (fila * 130);
                mapa[fila][col] = insertarVertice("V" + contador, posX, posY);
                contador++;
            }
        }

        // --- CONEXIONES HORIZONTALES (Calles Este - Oeste) ---
        // Fila 0 (Avenida Norte - Doble vía)
        insertarDobleVia(mapa[0][0], mapa[0][1], 12);
        insertarDobleVia(mapa[0][1], mapa[0][2], 15);
        insertarDobleVia(mapa[0][2], mapa[0][3], 10);

        // Fila 1 (Calle 1 - Un solo sentido hacia el Este ->)
        insertarArco(mapa[1][0], mapa[1][1], 8);
        insertarArco(mapa[1][1], mapa[1][2], 14);
        insertarArco(mapa[1][2], mapa[1][3], 9);

        // Fila 2 (Calle 2 - Un solo sentido hacia el Oeste <-)
        insertarArco(mapa[2][3], mapa[2][2], 11);
        insertarArco(mapa[2][2], mapa[2][1], 7);
        insertarArco(mapa[2][1], mapa[2][0], 13);

        // Fila 3 (Avenida Sur - Doble vía)
        insertarDobleVia(mapa[3][0], mapa[3][1], 14);
        insertarDobleVia(mapa[3][1], mapa[3][2], 10);
        insertarDobleVia(mapa[3][2], mapa[3][3], 16);

        // --- CONEXIONES VERTICALES (Avenidas Norte - Sur) ---
        // Columna 0 (Avenida Oeste - Doble vía)
        insertarDobleVia(mapa[0][0], mapa[1][0], 10);
        insertarDobleVia(mapa[1][0], mapa[2][0], 12);
        insertarDobleVia(mapa[2][0], mapa[3][0], 9);

        // Columna 1 (Calle Central 1 - Un solo sentido hacia el Sur v)
        insertarArco(mapa[0][1], mapa[1][1], 6);
        insertarArco(mapa[1][1], mapa[2][1], 15);
        insertarArco(mapa[2][1], mapa[3][1], 8);

        // Columna 2 (Calle Central 2 - Un solo sentido hacia el Norte ^)
        insertarArco(mapa[3][2], mapa[2][2], 9);
        insertarArco(mapa[2][2], mapa[1][2], 7);
        insertarArco(mapa[1][2], mapa[0][2], 11);

        // Columna 3 (Avenida Este - Doble vía)
        insertarDobleVia(mapa[0][3], mapa[1][3], 13);
        insertarDobleVia(mapa[1][3], mapa[2][3], 10);
        insertarDobleVia(mapa[2][3], mapa[3][3], 12);

        // --- DIAGONALES ESTRATÉGICAS (Atajos de un solo sentido) ---
        insertarArco(mapa[0][0], mapa[1][1], 18);
        insertarArco(mapa[2][2], mapa[3][3], 14);
        insertarArco(mapa[2][1], mapa[1][2], 9);
    }

    // Método de recorrido en amplitud (estilo del profesor) para verificar la estructura en consola
    public void imprimirGrafoConsola() {
        if (inicio == null) {
            System.out.println("No hay grafo");
            return;
        }
        Vertice temp = inicio;
        while (temp != null) {
            System.out.print("Intersección " + temp.nombre + " -> ");
            Arco aux = temp.sigA;
            while (aux != null) {
                System.out.print("[" + aux.destino.nombre + " | peso:" + aux.peso + "] ");
                aux = aux.sigA;
            }
            System.out.println();
            temp = temp.sigV;
        }
    }
}
