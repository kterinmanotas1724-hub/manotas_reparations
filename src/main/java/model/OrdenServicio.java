package model;

public class OrdenServicio {
    private int idOrden;
    private String fechaIngreso;  // Formato YYYY-MM-DD
    private String fechaEstimada; // ETA - Formato YYYY-MM-DD
    private String estado;        // Recibido, En latoneria, En soldadura, En pintura, Terminado, Entregado
    private int idCliente;
    private int idVehiculo;

    public OrdenServicio() {
    }

    public OrdenServicio(int idOrden, String fechaIngreso, String estado, int idCliente, int idVehiculo) {
        this.idOrden = idOrden;
        this.fechaIngreso = fechaIngreso;
        this.estado = estado;
        this.idCliente = idCliente;
        this.idVehiculo = idVehiculo;
    }

    public OrdenServicio(int idOrden, String fechaIngreso, String fechaEstimada, String estado, int idCliente, int idVehiculo) {
        this.idOrden = idOrden;
        this.fechaIngreso = fechaIngreso;
        this.fechaEstimada = fechaEstimada;
        this.estado = estado;
        this.idCliente = idCliente;
        this.idVehiculo = idVehiculo;
    }

    public int getIdOrden() {
        return idOrden;
    }

    public void setIdOrden(int idOrden) {
        this.idOrden = idOrden;
    }

    public String getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(String fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public String getFechaEstimada() {
        return fechaEstimada;
    }

    public void setFechaEstimada(String fechaEstimada) {
        this.fechaEstimada = fechaEstimada;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public int getIdVehiculo() {
        return idVehiculo;
    }

    public void setIdVehiculo(int idVehiculo) {
        this.idVehiculo = idVehiculo;
    }
}