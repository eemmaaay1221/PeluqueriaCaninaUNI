/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ObjetosPeluqueria;
import interfaces.IEntidad;
import interfaces.IPagable;
import java.util.Date;

/**
 * Representa un pago realizado a partir de una factura, registrando el método 
 * de pago, fecha y monto. Permite procesar el pago y mantener su relación con 
 * la facturación correspondiente.
 */ 
public class Pago implements IEntidad, IPagable {

    private int idPago;
    private Facturacion factura;
    private String metodoPago;
    private Date fechaPago;
    private float monto;

    public Pago() {
    
    }

    public Pago(int idPago, Facturacion factura, String metodoPago, Date fechaPago, float monto) {
        this.idPago = idPago;
        this.factura = factura;
        this.metodoPago = metodoPago;
        this.fechaPago = fechaPago;
        this.monto = monto;
    }

    @Override
    public int getId() {
        return this.idPago;
    }

    @Override
    public void setId(int id) {
        this.idPago = id;
    }
    
    @Override
    public void procesarPago() {
        System.out.println("Pago procesado correctamente.");
    }


    public int getIdPago() { 
        return idPago; 
    }
    public void setIdPago(int idPago) { 
        this.idPago = idPago; 
    }

    public Facturacion getFactura() { 
        return factura; 
    }
    public void setFactura(Facturacion factura) { 
        this.factura = factura; 
    }

    public String getMetodoPago() { 
        return metodoPago; 
    }
    public void setMetodoPago(String metodoPago) { 
        this.metodoPago = metodoPago; 
    }

    public Date getFechaPago() { 
        return fechaPago; 
    }
    public void setFechaPago(Date fechaPago) { 
        this.fechaPago = fechaPago; 
    }

    public float getMonto() { 
        return monto; 
    }
    public void setMonto(float monto) { 
        this.monto = monto; 
    }
    
}
