/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controladores;
import ObjetosPeluqueria.Usuario;
import ObjetosServicio.ServicioAutenticacion;
/**
 *
 * @author 2018i732gb1tb
 */
public class ControladorUsuarios {

    private ServicioAutenticacion sa;

    public ControladorUsuarios() {
        sa = new ServicioAutenticacion();
    }

    public boolean login(Usuario u, String user, String pass) {
        return sa.iniciarSesion(u, user, pass);
    }
}
