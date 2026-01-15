/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ObjetosServicio;
import ObjetosPeluqueria.Usuario;

/**
 * Esta clase permite acceder al usuario al sistema, autenticandolo
 * Retorna true o false
 */
public class ServicioAutenticacion {

    public boolean iniciarSesion(Usuario u, String user, String pass) {
        return u.validarCredenciales(user, pass);
    }

    public void cerrarSesion() {
        System.out.println("Sesión finalizada.");
    }
}
