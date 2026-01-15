/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ObjetosServicio;
import ObjetosPeluqueria.Cita;
import ObjetosPeluqueria.Facturacion;
import java.util.Date;

/**
 * Esta clase permite generar la factura(objetos de tipo facturacion), con un 
 * constructor que cuenta con los parametros pertinentes
 */
public class ServicioFacturacion {

    public Facturacion generarFactura(int idFactura, Cita cita) {
        Facturacion f = new Facturacion(idFactura, cita, new Date());
        f.calcularTotal();
        return f;
    }
}
