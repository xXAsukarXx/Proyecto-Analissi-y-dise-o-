/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package estructuras;

public class Arco {
    public int peso;          // Distancia o costo de recorrer esta calle
    public Vertice destino;   // Intersección a la que llega esta calle
    public Arco sigA;         // Puntero a la siguiente calle que sale del mismo vértice origen

    public Arco(Vertice destino, int peso) {
        this.destino = destino;
        this.peso = peso;
        this.sigA = null;
    }
}
