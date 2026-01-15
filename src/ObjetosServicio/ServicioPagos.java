/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ObjetosServicio;
import ObjetosPeluqueria.Pago;
import ObjetosPeluqueria.Facturacion;
import java.util.Date;

/**
 * Esta clase permite crear objetos de tipo pago, con un constructor que posee 
 * los parametros pertinentes para aquello
 */
public class ServicioPagos {

    public Pago procesarPago(int idPago, Facturacion factura, String metodo, float monto) {
        Pago p = new Pago(idPago, factura, metodo, new Date(), monto);
        p.procesarPago();
        return p;
    }
}
