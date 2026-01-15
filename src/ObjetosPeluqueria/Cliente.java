/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ObjetosPeluqueria;

import interfaces.IEntidad;
import java.util.ArrayList;

/**
 * Esta clase contiene los datos personales del cliente como nombre, teléfono,
 * correo y dirección. Además, gestiona la colección de mascotas que pertenecen
 * a dicho cliente, permitiendo agregarlas o eliminarlas.
 *
 * Implementa la interfaz IEntidad para unificar el manejo de identificadores 
 * en las operaciones CRUD realizadas por los repositorios del sistema.
 *
 * Su función principal es servir como entidad base para las citas,
 * el registro de mascotas y la administración general de la información
 * del cliente dentro del negocio.
 */
public class Cliente implements IEntidad {

    private int idCliente;
    private String cedula;  // NUEVO ATRIBUTO AÑADIDO
    private String nombre;
    private String telefono;
    private String email;
    private String direccion;
    private ArrayList<Mascota> mascotas;

    public Cliente() {
        mascotas = new ArrayList<>();
    }

    // Constructor ORIGINAL (mantener para compatibilidad)
    public Cliente(int idCliente, String nombre, String telefono, String email, String direccion) {
        this();
        this.idCliente = idCliente;
        this.nombre = nombre;
        this.telefono = telefono;
        this.email = email;
        this.direccion = direccion;
        this.cedula = ""; // Valor por defecto
    }

    // NUEVO Constructor con cédula
    public Cliente(int idCliente, String cedula, String nombre, String telefono, String email, String direccion) {
        this();
        this.idCliente = idCliente;
        this.cedula = cedula;
        this.nombre = nombre;
        this.telefono = telefono;
        this.email = email;
        this.direccion = direccion;
    }

    @Override
    public int getId() {
        return this.idCliente;
    }

    @Override
    public void setId(int id) {
        this.idCliente = id;
    }


    // MÉTODOS PARA MANEJO DE MASCOTAS

    public void agregarMascota(Mascota m) throws Exception {  
        if (m == null) {
            throw new Exception("La mascota no puede ser nula.");
        }
        mascotas.add(m);
    }

    public void eliminarMascota(int index) {
        try {
            if (index < 0 || index >= mascotas.size()) {
                throw new Exception("Índice inválido. No existe una mascota en esa posición.");
            }
            mascotas.remove(index);
        } catch (Exception e) {
            System.out.println("ERROR (eliminarMascota): " + e.getMessage());
        }
    }


    // GETTERS Y SETTERS

    public int getIdCliente() { 
        return idCliente; 
    }
    
    public void setIdCliente(int idCliente) { 
        this.idCliente = idCliente; 
    }

    // NUEVOS GETTER Y SETTER PARA CÉDULA
    public String getCedula() {
        return cedula;
    }
    
    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    public String getNombre() { 
        return nombre; 
    }
    public void setNombre(String nombre) { 
        this.nombre = nombre; 
    }

    public String getTelefono() { 
        return telefono; 
    }
    public void setTelefono(String telefono) { 
        this.telefono = telefono; 
    }

    public String getEmail() { 
        return email; 
    }
    public void setEmail(String email) { 
        this.email = email; 
    }

    public String getDireccion() { 
        return direccion; 
    }
    public void setDireccion(String direccion) { 
        this.direccion = direccion; 
    }

    public ArrayList<Mascota> getMascotas() { 
        return mascotas; 
    }
}