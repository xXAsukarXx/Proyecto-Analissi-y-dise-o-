/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import estructuras.Vertice;

public class Sede {
    public String nombre;         // Ej. "Hospital 1", "Bomberos 2"
    public TipoServicio tipo;     // HOSPITAL, BOMBEROS o POLICIA
    public Vertice ubicacion;     // Vértice del grafo donde está ubicada la sede
    public Sede sigSede;          // Puntero a la siguiente sede en la lista enlazada

    public Sede(String nombre, TipoServicio tipo, Vertice ubicacion) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.ubicacion = ubicacion;
        this.sigSede = null;
    }
}