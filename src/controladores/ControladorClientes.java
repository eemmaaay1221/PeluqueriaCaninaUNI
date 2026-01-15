/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controladores;
import ObjetosPeluqueria.Cliente;
import ObjetosPeluqueria.Mascota;
import java.util.ArrayList;
/**
 *
 * @author 2018i732gb1tb
 */
public class ControladorClientes {

    public void agregarMascota(Cliente c, Mascota m) {
        try {
            c.agregarMascota(m);
        } catch (Exception e) {
            System.out.println("ERROR (ControladorClientes.agregarMascota): " + e.getMessage());
        }
    }

    public ArrayList<Mascota> obtenerMascotas(Cliente c) {
        return c.getMascotas();
    }
}
