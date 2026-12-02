/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

public enum TipoServicio {
    HOSPITAL("Accidente", "Ambulancia"),
    BOMBEROS("Incendio", "Camión de Bomberos"),
    POLICIA("Asalto", "Patrulla");

    public final String nombreEmergencia;
    public final String nombreVehiculo;

    TipoServicio(String nombreEmergencia, String nombreVehiculo) {
        this.nombreEmergencia = nombreEmergencia;
        this.nombreVehiculo = nombreVehiculo;
    }
}