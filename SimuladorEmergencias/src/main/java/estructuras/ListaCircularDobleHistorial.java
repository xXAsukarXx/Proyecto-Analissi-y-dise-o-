/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package estructuras;

public class ListaCircularDobleHistorial {
    public NodoHistorial inicio;
    public NodoHistorial fin;
    public NodoHistorial actual;   // Nodo seleccionado actualmente por el usuario en la vista
    public int tamano;

    public ListaCircularDobleHistorial() {
        this.inicio = null;
        this.fin = null;
        this.actual = null;
        this.tamano = 0;
    }

    // Inserta un registro atendido al final de la lista circular doble (siguiendo el código del profesor)
    public synchronized void insertarFinal(int idEmergencia, String tipoEmergencia, String ubicacion,
                                           String sedeSalida, String sedeRegreso, String resultado) {
        NodoHistorial nuevo = new NodoHistorial(idEmergencia, tipoEmergencia, ubicacion,
                                                sedeSalida, sedeRegreso, resultado);
        if (inicio == null) { // ¿Lista vacía?
            fin = inicio = nuevo;
            inicio.sig = inicio;
            inicio.ant = inicio;
            actual = inicio;
        } else {
            nuevo.sig = inicio;
            inicio.ant = nuevo;
            fin.sig = nuevo;
            nuevo.ant = fin;
            fin = nuevo;
            // Si el usuario aún no estaba viendo ningún nodo, apuntamos al primero
            if (actual == null) {
                actual = inicio;
            }
        }
        tamano++;
    }

    // Botón «Primera»
    public NodoHistorial irPrimera() {
        if (inicio != null) {
            actual = inicio;
        }
        return actual;
    }

    // Botón «Última»
    public NodoHistorial irUltima() {
        if (fin != null) {
            actual = fin;
        }
        return actual;
    }

    // Botón «Siguiente» (si está en fin, fin.sig lo lleva automáticamente a inicio)
    public NodoHistorial irSiguiente() {
        if (actual != null) {
            actual = actual.sig;
        }
        return actual;
    }

    // Botón «Anterior» (si está en inicio, inicio.ant lo lleva automáticamente a fin)
    public NodoHistorial irAnterior() {
        if (actual != null) {
            actual = actual.ant;
        }
        return actual;
    }

    public boolean estaVacia() {
        return inicio == null;
    }
}