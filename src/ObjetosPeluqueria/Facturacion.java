/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ObjetosPeluqueria;
import interfaces.IEntidad;
import interfaces.IPagable;
import java.util.Date;

/**
 * Representa el proceso de facturación de una cita, almacenando la información 
 * de la factura, el cálculo del total a pagar y la fecha de emisión. 
 * Permite procesar el pago y calcular el costo en base al servicio de la cita.
 */
public class Facturacion implements IEntidad, IPagable {

    private int idFactura;
    private Cita cita;
    private float total;
    private Date fechaEmision;

    public Facturacion() {
    }

    public Facturacion(int idFactura, Cita cita, Date fechaEmision) {
        this.idFactura = idFactura;
        this.cita = cita;
        this.fechaEmision = fechaEmision;
    }
    
    @Override
    public int getId() {
        return this.idFactura;
    }

    @Override
    public void setId(int id) {
        this.idFactura = id;
    }

    @Override
    public void procesarPago() {
        System.out.println("Pago procesado correctamente.");
    }

    public void calcularTotal() {
        this.total = cita.getServicio().calcularPrecio(cita.getMascota());
    }

    public int getIdFactura() { 
        return idFactura; 
    }
    public void setIdFactura(int idFactura) { 
        this.idFactura = idFactura; 
    }

    public Cita getCita() { 
        return cita; 
    }
    public void setCita(Cita cita) { 
        this.cita = cita; 
    }

    public float getTotal() { 
        return total; 
    }
    public void setTotal(float total) { 
        this.total = total; 
    }

    public Date getFechaEmision() { 
        return fechaEmision; 
    }
    public void setFechaEmision(Date fechaEmision) { 
        this.fechaEmision = fechaEmision; 
    }
    
}
