    /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package estructuras;

public class Vertice {
    public int id;            // Identificador numérico único (0, 1, 2...) útil para Dijkstra
    public String nombre;     // Nombre visible de la intersección (ej. "V0", "V1")
    public int x;             // Coordenada horizontal en el mapa gráfico
    public int y;             // Coordenada vertical en el mapa gráfico
    public Vertice sigV;      // Puntero al siguiente vértice de la ciudad
    public Arco sigA;         // Puntero a la primera calle (arco) que sale de este vértice

    public Vertice(int id, String nombre, int x, int y) {
        this.id = id;
        this.nombre = nombre;
        this.x = x;
        this.y = y;
        this.sigV = null;
        this.sigA = null;
    }
}
