/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ObjetosPeluqueria;
import interfaces.IEntidad;
import interfaces.INotificable;
import java.util.Date;

/**
 * Gestiona las notificaciones generadas a partir de una cita, incluyendo 
 * su tipo, mensaje, fecha de envío y destinatario. Permite crear el mensaje 
 * asociado y enviar confirmaciones al cliente.
 */
public class Notificacion implements IEntidad, INotificable {

    private int idNotificacion;
    private String tipo;
    private String mensaje;
    private Date fechaEnvio;
    private String destinatario;
    private Cita cita;

    public Notificacion() {
    
    }

    public Notificacion(int idNotificacion, String tipo, String mensaje, Date fechaEnvio, String destinatario) {
        this.idNotificacion = idNotificacion;
        this.tipo = tipo;
        this.mensaje = mensaje;
        this.fechaEnvio = fechaEnvio;
        this.destinatario = destinatario;
    }
    
    @Override
    public String generarMensaje() {
        return "Notificación generada para cita #" + cita.getId();
    }

    @Override
    public void enviarConfirmacion() {
        System.out.println("Confirmación enviada al cliente.");
    }

    @Override 
    public int getId() {
        return this.idNotificacion;  
    }

    @Override 
    public void setId(int id) {
        this.idNotificacion = id;    
    }


    public int getIdNotificacion() { 
        return idNotificacion; 
    }
    public void setIdNotificacion(int idNotificacion) { 
        this.idNotificacion = idNotificacion; 
    }

    public String getTipo() { 
        return tipo; 
    }
    public void setTipo(String tipo) { 
        this.tipo = tipo; 
    }

    public String getMensaje() { 
        return mensaje; 
    }
    public void setMensaje(String mensaje) { 
        this.mensaje = mensaje; 
    }

    public Date getFechaEnvio() { 
        return fechaEnvio; 
    }
    public void setFechaEnvio(Date fechaEnvio) { 
        this.fechaEnvio = fechaEnvio; 
    }

    public String getDestinatario() { 
        return destinatario; 
    }
    public void setDestinatario(String destinatario) { 
        this.destinatario = destinatario; 
    }

    public Cita getCita() { 
        return cita; 
    }
    public void setCita(Cita cita) { 
        this.cita = cita; 
    }
    
}
