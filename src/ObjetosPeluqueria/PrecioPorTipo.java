/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ObjetosPeluqueria;

/**
 * Representa el precio asociado a un tipo específico de servicio o categoría,
 * almacenando el nombre del tipo y el valor correspondiente.
 */
public class PrecioPorTipo {

    private String tipo;
    private float precio;

    public PrecioPorTipo() {
    
    }

    public PrecioPorTipo(String tipo, float precio) {
        this.tipo = tipo;
        this.precio = precio;
    }

    public String getTipo() { 
        return tipo; 
    }
    public void setTipo(String tipo) { 
        this.tipo = tipo; 
    }

    public float getPrecio() { 
        return precio; 
    }
    public void setPrecio(float precio) { 
        this.precio = precio; 
    }
    
}