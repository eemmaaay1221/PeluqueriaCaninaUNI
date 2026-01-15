/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ObjetosPeluqueria;

import interfaces.IEntidad;
import java.util.ArrayList;

/**
 * Esta clase almacena la información básica del empleado, incluyendo su nombre,
 * cargo, teléfono y correo electrónico. Además, administra los horarios laborales
 * asignados a dicho empleado mediante un arreglo de objetos Horario.
 *
 * Implementa la interfaz IEntidad para estandarizar el manejo de identificadores
 * dentro de los repositorios y permitir operaciones CRUD de manera uniforme.
 *
 * Su propósito principal es servir como recurso humano dentro del sistema, 
 * participando en la asignación de citas y la organización del trabajo diario 
 * de la peluquería.
 */
public class Empleado implements IEntidad {

    private int idEmpleado;
    private String nombre;
    private String cargo;
    private String telefono;
    private String email;
    private ArrayList<Horario> horarios;

    public Empleado() { 
        horarios = new ArrayList<>();
    }

    public Empleado(int idEmpleado, String nombre, String cargo, String telefono, String email) {
        this();
        this.idEmpleado = idEmpleado;
        this.nombre = nombre;
        this.cargo = cargo;
        this.telefono = telefono;
        this.email = email;
    }
    
    @Override
    public int getId() {
        return this.idEmpleado;
    }

    @Override
    public void setId(int id) {
        this.idEmpleado = id;
    }

    public void asignarHorario(Horario h) {
        if (h != null) {
            horarios.add(h);
        }
    }

    public int getIdEmpleado() { 
        return idEmpleado; 
    }
    public void setIdEmpleado(int idEmpleado) { 
        this.idEmpleado = idEmpleado; 
    }

    public String getNombre() { 
        return nombre; 
    }
    public void setNombre(String nombre) { 
        this.nombre = nombre; 
    }

    public String getCargo() { 
        return cargo; 
    }
    public void setCargo(String cargo) { 
        this.cargo = cargo; 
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

    public ArrayList<Horario> getHorarios() { 
        return horarios; 
    }
}
