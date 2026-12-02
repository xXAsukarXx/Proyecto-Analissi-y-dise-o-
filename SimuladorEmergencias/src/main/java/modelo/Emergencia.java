package modelo;

import estructuras.Vertice;

public class Emergencia {
    public int id;                // Identificador correlativo (1, 2, 3, 4...)
    public TipoServicio tipo;     // Tipo de servicio requerido
    public Vertice ubicacion;     // Vértice donde ocurrió la emergencia
    public Sede sedeSalida;       // Sede más cercana que envió la unidad
    public Sede sedeRegreso;      // Sede más cercana calculada para el retorno
    public String estado;         // Ej. "En camino", "Atendiendo", "Regresando", "Finalizada"

    // Coordenadas para la animación visual del vehículo en movimiento
    public double vehiculoX;
    public double vehiculoY;
    public boolean vehiculoVisible;

    // Puntero para enlazar emergencias ilimitadas en lista dinámica
    public Emergencia sigEmergencia;

    public Emergencia(int id, TipoServicio tipo, Vertice ubicacion) {
        this.id = id;
        this.tipo = tipo;
        this.ubicacion = ubicacion;
        this.sedeSalida = null;
        this.sedeRegreso = null;
        this.estado = "Pendiente";
        this.vehiculoX = ubicacion.x;
        this.vehiculoY = ubicacion.y;
        this.vehiculoVisible = false;
        this.sigEmergencia = null;
    }
}