/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package estructuras;

public class NodoHistorial {
    // Datos requeridos por la especificación
    public int idEmergencia;
    public String tipoEmergencia;
    public String ubicacion;
    public String sedeSalida;
    public String sedeRegreso;
    public String resultado;

    // Punteros de la lista circular doblemente enlazada (estilo del profesor)
    public NodoHistorial sig;
    public NodoHistorial ant;

    public NodoHistorial(int idEmergencia, String tipoEmergencia, String ubicacion,
                         String sedeSalida, String sedeRegreso, String resultado) {
        this.idEmergencia = idEmergencia;
        this.tipoEmergencia = tipoEmergencia;
        this.ubicacion = ubicacion;
        this.sedeSalida = sedeSalida;
        this.sedeRegreso = sedeRegreso;
        this.resultado = resultado;
        this.sig = null;
        this.ant = null;
    }
}