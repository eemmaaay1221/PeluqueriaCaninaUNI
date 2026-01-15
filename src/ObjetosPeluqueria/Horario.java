/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
    package ObjetosPeluqueria;
    import java.util.Date;

/**
 * Modelo que representa un horario disponible para citas, incluyendo fecha, 
 * rango de horas y estado de disponibilidad. 
 * 
 * Permite reservar o liberar el horario.
 */
public class Horario {

    private int idHorario;
    private Date fecha;
    private String horaInicio;
    private String horaFin;
    private boolean disponibilidad;

    public Horario() {
    }

    public Horario(int idHorario, Date fecha, String horaInicio, String horaFin) {
        this.idHorario = idHorario;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.disponibilidad = true;
    }

    public boolean isDisponible() { 
        return disponibilidad; 
    }
    
    public void reservarHorario() { 
        disponibilidad = false; 
    }
    
    public void liberarHorario() { 
        disponibilidad = true; 
    }

    public int getIdHorario() { 
        return idHorario; 
    }
    
    public void setIdHorario(int idHorario) { 
        this.idHorario = idHorario; 
    }

    public Date getFecha() { 
        return fecha; 
    }
    public void setFecha(Date fecha) { 
        this.fecha = fecha; 
    }

    public String getHoraInicio() { 
        return horaInicio; 
    }
    
    public void setHoraInicio(String horaInicio) { 
        this.horaInicio = horaInicio; 
    }

    public String getHoraFin() { 
        return horaFin; 
    }
    public void setHoraFin(String horaFin) { 
        this.horaFin = horaFin; 
    }
}