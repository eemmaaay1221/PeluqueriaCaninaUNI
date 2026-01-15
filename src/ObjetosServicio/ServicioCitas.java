/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ObjetosServicio;
import ObjetosPeluqueria.Cita;
import ObjetosPeluqueria.Mascota;
import ObjetosPeluqueria.Empleado;
import ObjetosPeluqueria.Servicio;
import java.util.Date;

/**
 * Esta clase permite crear objetos de tipo cita con sus elementos correspondientes
 * Lanza excepcion cuando los datos no esten presentes
 */
    public class ServicioCitas {

    public Cita crearCita(int id, Date fecha, String hora, Mascota m, Empleado e, Servicio s) {
        try {
            if (fecha == null || hora == null || m == null || e == null || s == null)
                throw new Exception("Datos de cita incompletos");
            return new Cita(id, fecha, hora, m, e, s);
        } catch (Exception ex) {
            System.err.println("ERROR crearCita: " + ex.getMessage());
            return null;
        }
    }
    public void confirmar(Cita c) {
        c.confirmarCita();
    }

    public void cancelar(Cita c) {
        c.cancelarCita();
    }

    public void completar(Cita c) {
        c.completarCita();
    }
}
