/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package hilos;

public interface ObservadorSimulacion {
    void onActualizarMapa();
    void onRegistrarEvento(String mensaje);
    void onHistorialActualizado();
}