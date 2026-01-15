package interfaces;

import ObjetosPeluqueria.*;
import java.util.Date;
import java.util.Vector;

public interface IFachada {
    // Métodos existentes
    void registrarCliente(Cliente c) throws Exception;
    void agregarMascotaACliente(Cliente c, Mascota m) throws Exception;
    void registrarEmpleado(Empleado e) throws Exception;
    void registrarServicio(Servicio s) throws Exception;
    Cita crearCita(int id, Date fecha, String hora, Mascota m, Empleado e, Servicio s) throws Exception;
    void confirmarCita(Cita c) throws Exception;
    void cancelarCita(Cita c) throws Exception;
    void completarCita(Cita c) throws Exception;
    
    // ======== ¡AÑADE ESTOS MÉTODOS! ========
    
    // Métodos de consulta
    Cliente buscarCliente(int id) throws Exception;
    Vector<Cliente> listarClientes() throws Exception;
    
    // Métodos de verificación
    void verificarArchivos() throws Exception;
}