/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controladores;
import ObjetosPeluqueria.Cita;
import ObjetosPeluqueria.Mascota;
import ObjetosPeluqueria.Empleado;
import ObjetosPeluqueria.Servicio;
import ObjetosServicio.ServicioCitas;
import java.util.Date;
/**
 *
 * @author 2018i732gb1tb
 */
public class ControladorCitas {

    private ServicioCitas sc;

    public ControladorCitas() {
        sc = new ServicioCitas();
    }

    public Cita crear(int id, Date fecha, String hora, Mascota m, Empleado e, Servicio s) {
        return sc.crearCita(id, fecha, hora, m, e, s);
    }

 
    public void confirmar(Cita c) { 
        sc.confirmar(c); 
    }
    
    public void cancelar(Cita c) { 
        sc.cancelar(c); 
    }
    
    public void completar(Cita c) { 
        sc.completar(c); 
    }
}
