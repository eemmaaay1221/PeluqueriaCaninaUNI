/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ObjetosPeluqueria;
import interfaces.IEntidad;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.ArrayList;

/**
 * Esta clase modela toda la información necesaria para agendar y gestionar
 * una cita, incluyendo la fecha, hora, la mascota atendida, el empleado asignado
 * y el servicio solicitado. 
 * Además, administra el estado de la cita (pendiente, confirmada, cancelada,
 * completada) y permite registrar notificaciones relacionadas con la misma.
 * 
 * Implementa la interfaz IEntidad para unificar el manejo de identificadores
 * dentro de los repositorios y facilitar operaciones CRUD.
 */

public class Cita implements IEntidad {

    private int idCita;
    private Date fecha;
    private String hora;
    private Mascota mascota;
    private Empleado empleado;
    private Servicio servicio;
    private String estado;
    private String observacion; // Nuevo atributo para observaciones
    private ArrayList<Notificacion> notificaciones;

    public Cita() {
        notificaciones = new ArrayList<>();
        this.estado = "PENDIENTE"; 
        this.observacion = ""; // Inicializar observación vacía
    }

    public Cita(int idCita, Date fecha, String hora, Mascota mascota, Empleado empleado, Servicio servicio) {
        this();
        this.idCita = idCita;
        this.fecha = fecha;
        this.hora = hora;
        this.mascota = mascota;
        this.empleado = empleado;
        this.servicio = servicio;
    }

    public Cita(int idCita, Date fecha, String hora, Mascota mascota, Empleado empleado, Servicio servicio, String observacion) {
        this(idCita, fecha, hora, mascota, empleado, servicio);
        this.observacion = observacion;
    }

    // ======================================
    //      IMPLEMENTACIÓN DE IEntidad
    // ======================================
    @Override
    public int getId() {
        return this.idCita;
    }

    @Override
    public void setId(int id) {
        this.idCita = id;
    }

    // ======================================
    //           MÉTODOS DE ESTADO
    // ======================================
    public void confirmarCita() { 
        estado = "CONFIRMADA"; 
    }
    
    public void cancelarCita() { 
        estado = "CANCELADA"; 
    }
    
    public void completarCita() { 
        estado = "COMPLETADA"; 
    }
    
    public void setEnProceso() {
        estado = "EN PROCESO";
    }

    // ======================================
    //              NOTIFICACIONES
    // ======================================
    public void agregarNotificacion(Notificacion n) {
        try {
            if (n == null) {
                throw new Exception("La notificación no puede ser nula.");
            }
            notificaciones.add(n);
        } catch (Exception e) {
            System.out.println("ERROR (agregarNotificacion): " + e.getMessage());
        }
    }
    
    public void agregarObservacion(String nuevaObservacion) {
        if (observacion == null || observacion.isEmpty()) {
            observacion = nuevaObservacion;
        } else {
            observacion += "\n" + nuevaObservacion;
        }
    }
    
    public void limpiarObservaciones() {
        observacion = "";
    }

    // ======================================
    //           GETTERS Y SETTERS
    // ======================================
    public int getIdCita() { 
        return idCita; 
    }
    public void setIdCita(int idCita) { 
        this.idCita = idCita; 
    }

    public Date getFecha() { 
        return fecha; 
    }
    public void setFecha(Date fecha) { 
        this.fecha = fecha; 
    }

    public String getHora() { 
        return hora; 
    }
    public void setHora(String hora) { 
        this.hora = hora; 
    }

    public Mascota getMascota() { 
        return mascota; 
    }
    public void setMascota(Mascota mascota) { 
        this.mascota = mascota; 
    }

    public Empleado getEmpleado() { 
        return empleado; 
    }
    public void setEmpleado(Empleado empleado) { 
        this.empleado = empleado; 
    }

    public Servicio getServicio() { 
        return servicio; 
    }
    public void setServicio(Servicio servicio) { 
        this.servicio = servicio; 
    }

    public void setEstado(String estado) { 
        this.estado = estado; 
    }
    public String getEstado() { 
        return estado; 
    }
    
    public String getObservacion() {
        return observacion;
    }
    
    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public ArrayList<Notificacion> getNotificaciones() { 
        return notificaciones;
    }
    
    public void setNotificaciones(ArrayList<Notificacion> notificaciones) {
        this.notificaciones = notificaciones;
    }
    
    // ======================================
    //           MÉTODOS ADICIONALES
    // ======================================
    
    /**
     * Valida si la cita está en un estado que permita modificaciones
     * @return true si la cita está pendiente o confirmada
     */
    public boolean esModificable() {
        return estado.equals("PENDIENTE") || estado.equals("CONFIRMADA");
    }
    
    /**
     * Verifica si la cita está programada para hoy
     * @return true si la fecha de la cita es hoy
     */
    public boolean esHoy() {
        if (fecha == null) return false;
        Date hoy = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        return sdf.format(fecha).equals(sdf.format(hoy));
    }
    
    /**
     * Obtiene información resumida de la cita
     * @return String con información básica de la cita
     */
    public String getResumen() {
        String nombreMascota = (mascota != null) ? mascota.getNombre() : "Sin mascota";
        String nombreCliente = (mascota != null && mascota.getDueño() != null) 
            ? mascota.getDueño().getNombre() : "Sin cliente";
        String fechaStr = (fecha != null) ? new SimpleDateFormat("dd/MM/yyyy").format(fecha) : "Sin fecha";
        
        return String.format("Cita #%d - %s (%s) - %s a las %s - Estado: %s", 
            idCita, nombreMascota, nombreCliente, fechaStr, hora, estado);
    }
    
    @Override
    public String toString() {
        return getResumen();
    }
}