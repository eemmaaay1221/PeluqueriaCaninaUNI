/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ObjetosPeluqueria;
import java.util.ArrayList;
/**
 * Representa la peluquería canina, almacenando su información básica y 
 * gestionando el registro de empleados y clientes mediante arreglos internos.
 * 
 * Funciona como contenedor principal de las entidades asociadas al negocio.
 */
public class Peluqueria {

    private String nombre;
    private String direccion;
    private String telefono;

    private ArrayList<Empleado> empleados;
    private ArrayList<Cliente> clientes;

    public Peluqueria() {
        empleados = new ArrayList<>();
        clientes  = new ArrayList<>();
    }

    public Peluqueria(String nombre, String direccion, String telefono) {
        this();
        this.nombre = nombre;
        this.direccion = direccion;
        this.telefono = telefono;
    }

    public void registrarEmpleado(Empleado e) {
        if (e != null) {
            empleados.add(e);
        }
    }

    public void registrarCliente(Cliente c) {
        if (c != null) {
            clientes.add(c);
        }
    }

    public ArrayList<Empleado> getEmpleados() {
        return empleados;
    }

    public ArrayList<Cliente> getClientes() {
        return clientes;
    }

    public String getNombre() { 
        return nombre; 
    }
    
    public String getDireccion() { 
        return direccion; 
    }
    
    public String getTelefono() { 
        return telefono; 
    }
}
