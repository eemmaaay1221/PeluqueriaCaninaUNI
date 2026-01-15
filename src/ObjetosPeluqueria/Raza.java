/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ObjetosPeluqueria;

/**
 * Modelo que representa una raza de mascota, incluyendo su identificador,
 * nombre y una breve descripción informativa.
 */
public class Raza {
    private int idRaza;
    private String nombre;
    private String descripcion;

    public Raza() {
    
    }

    public Raza(int idRaza, String nombre, String descripcion) {
        this.idRaza = idRaza;
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    public int getIdRaza() { 
        return idRaza; 
    }
    public void setIdRaza(int idRaza) { 
        this.idRaza = idRaza; 
    }

    public String getNombre() { 
        return nombre; 
    }
    public void setNombre(String nombre) { 
        this.nombre = nombre; 
    }

    public String getDescripcion() { 
        return descripcion; 
    }
    public void setDescripcion(String descripcion) { 
        this.descripcion = descripcion; 
    }
    
}
