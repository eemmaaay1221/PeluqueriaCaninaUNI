/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
    package Pruebas;
    
    import fachadas.FachadaArchivos;
    import interfaces.IFachada;

    import ObjetosServicio.ServicioPagos;
    import ObjetosServicio.ServicioFacturacion;
    import ObjetosPeluqueria.Empleado;
    import ObjetosPeluqueria.Pago;
    import ObjetosPeluqueria.Cita;
    import ObjetosPeluqueria.Mascota;
    import ObjetosPeluqueria.PrecioPorTipo;
    import ObjetosPeluqueria.Peluqueria;
    import ObjetosPeluqueria.Facturacion;
    import ObjetosPeluqueria.Servicio;
    import ObjetosPeluqueria.Cliente;

import java.util.Date;
/**
 *
 * @author 2018i732gb1tb
 */
public class Prueba {

    public static void main(String[] args) {

        
        try {
            // ============================
            // 1. Crear FACHADA
            // ============================
            IFachada fachada = new FachadaArchivos();


            Peluqueria p = new Peluqueria("PeluExpress", "Calle 10", "099888777");

            // ============================
            // 2. Cliente y mascota
            // ============================
            Cliente c = new Cliente(1, "Juan Perez", "099999999","juan@example.com", "Av. Principal 123");
            fachada.registrarCliente(c);

            Mascota m = new Mascota(1, "Firulais", 3, 12.5f, "Marrón");
            fachada.agregarMascotaACliente(c, m);

            // ============================
            // 3. Empleado
            // ============================
            Empleado e = new Empleado(1, "Carlos Gomez", "Estilista Senior","08888888", "carlos@peluqueria.com");
            fachada.registrarEmpleado(e);

            // ============================
            // 4. Servicio
            // ============================
            Servicio s = new Servicio(1, "Baño Completo","Baño, secado y perfume", 30);
            s.agregarPrecio(new PrecioPorTipo("general", 15f));
            fachada.registrarServicio(s);

            // ============================
            // 5. Cita (a través de la fachada)
            // ============================
            Cita cita = fachada.crearCita(1, new Date(), "10:00", m, e, s);
            fachada.confirmarCita(cita);

            // ============================
            // 6. Facturación y pago
            // ============================
            ServicioFacturacion sf = new ServicioFacturacion();
            Facturacion factura = sf.generarFactura(1, cita);

            ServicioPagos sp = new ServicioPagos();
            Pago pago = sp.procesarPago(1, factura, "EFECTIVO", factura.getTotal());

            // =====================================================
            // 7. IMPRESIÓN COMPLETA DEL SISTEMA
            // =====================================================
            System.out.println("\n" + "=".repeat(70));
            System.out.println("                    SISTEMA DE GESTION PELUQUERIA CANINA");
            System.out.println("                             DEMOSTRACION COMPLETA");
            System.out.println("=".repeat(70));

            System.out.println("\nINFORMACION GENERAL DE LA PELUQUERIA:");
            System.out.println("   Nombre:     " + p.getNombre());
            System.out.println("   Direccion:  " + p.getDireccion());
            System.out.println("   Telefono:   " + p.getTelefono());

            System.out.println("\nDETALLE DEL CLIENTE:");
            System.out.println("   ID:                 " + c.getIdCliente());
            System.out.println("   Nombre completo:    " + c.getNombre());
            System.out.println("   Telefono:           " + c.getTelefono());
            System.out.println("   Email:              " + c.getEmail());
            System.out.println("   Direccion:          " + c.getDireccion());

            System.out.println("\nDETALLE DE LA MASCOTA:");
            System.out.println("   ID:                 " + m.getIdMascota());
            System.out.println("   Nombre:             " + m.getNombre());
            System.out.println("   Edad:               " + m.getEdad() + " años");
            System.out.println("   Peso:               " + m.getPeso() + " kg");
            System.out.println("   Color:              " + m.getColor());

            System.out.println("\nDETALLE DEL EMPLEADO:");
            System.out.println("   ID:                 " + e.getIdEmpleado());
            System.out.println("   Nombre:             " + e.getNombre());
            System.out.println("   Cargo:              " + e.getCargo());
            System.out.println("   Telefono:           " + e.getTelefono());
            System.out.println("   Email:              " + e.getEmail());

            System.out.println("\nDETALLE DEL SERVICIO:");
            System.out.println("   ID:                 " + s.getIdServicio());
            System.out.println("   Nombre:             " + s.getNombre());
            System.out.println("   Descripcion:        " + s.getDescripcion());
            System.out.println("   Duracion:           " + s.getDuracionMin() + " minutos");
            System.out.println("   Precio:             $" + s.calcularPrecio(m));

            System.out.println("\nDETALLE DE LA CITA:");
            System.out.println("   ID Cita:            " + cita.getIdCita());
            System.out.println("   Fecha:              " + ObjetosServicio.FechaUtil.formatearFecha(cita.getFecha()));
            System.out.println("   Hora:               " + cita.getHora());
            System.out.println("   Estado:             " + cita.getEstado());
            System.out.println("   Mascota:            " + cita.getMascota().getNombre());
            System.out.println("   Empleado:           " + cita.getEmpleado().getNombre());
            System.out.println("   Servicio:           " + cita.getServicio().getNombre());

            System.out.println("\nDETALLE DE FACTURACION:");
            System.out.println("   ID Factura:         " + factura.getIdFactura());
            System.out.println("   Total:              $" + String.format("%.2f", factura.getTotal()));
            System.out.println("   Fecha Emision:      " + ObjetosServicio.FechaUtil.formatearFecha(factura.getFechaEmision()));
            System.out.println("   Servicio Facturado: " + factura.getCita().getServicio().getNombre());

            System.out.println("\nDETALLE DEL PAGO:");
            System.out.println("   ID Pago:            " + pago.getIdPago());
            System.out.println("   Metodo:             " + pago.getMetodoPago());
            System.out.println("   Monto Pagado:       $" + String.format("%.2f", pago.getMonto()));
            System.out.println("   Fecha Pago:         " + ObjetosServicio.FechaUtil.formatearFecha(pago.getFechaPago()));

        } catch (Exception e) {
            System.out.println("ERROR en la ejecución: " + e.getMessage());
        }
    }
    
}
