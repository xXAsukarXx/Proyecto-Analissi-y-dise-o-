/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package algoritmos;

import estructuras.Vertice;

public class RutaResultado {
    public boolean alcanzable;    // true si existe camino válido respetando sentidos
    public int costoTotal;        // Suma de los pesos de las calles recorridas
    public Vertice[] camino;      // Arreglo ordenado desde el vértice origen hasta el destino

    public RutaResultado(boolean alcanzable, int costoTotal, Vertice[] camino) {
        this.alcanzable = alcanzable;
        this.costoTotal = costoTotal;
        this.camino = camino;
    }
}