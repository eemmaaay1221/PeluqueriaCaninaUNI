package ObjetosPeluqueria;

import interfaces.IEntidad;
import java.util.ArrayList;

/**
 * Representa un servicio ofrecido por la peluquería
 */
public class Servicio implements IEntidad {
    private int idServicio;
    private String nombre;
    private String descripcion;
    private int duracionMin;
    private float precio;
    private String tipoMascota; // "PERRO" o "GATO"
    private String tamanoMascota; // "PEQUEÑO", "MEDIANO", "GRANDE"
    
    private ArrayList<PrecioPorTipo> preciosPorTipo;

    public Servicio() {
        preciosPorTipo = new ArrayList<>();
    }

    public Servicio(int idServicio, String nombre, String descripcion, int duracionMin) {
        this();
        this.idServicio = idServicio;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.duracionMin = duracionMin;
        this.precio = precio;
        this.tipoMascota = tipoMascota;
        this.tamanoMascota = tamanoMascota;
    }
    
    @Override
    public int getId() {
        return this.idServicio;
    }

    @Override
    public void setId(int id) {
        this.idServicio = id;
    }

    public void agregarPrecio(PrecioPorTipo ppt) {
        if (ppt != null) {
            preciosPorTipo.add(ppt);
        }
    }

    public float calcularPrecio(Mascota m) {
        // Si la mascota coincide con el tipo y tamaño del servicio
        if (m != null && 
            tipoMascota != null && 
            tipoMascota.equalsIgnoreCase(m.getTipo()) &&
            tamanoMascota != null && 
            tamanoMascota.equalsIgnoreCase(m.getTamano())) {
            return precio;
        }
        
        // Buscar precio por tipo "general"
        for (PrecioPorTipo ppt : preciosPorTipo) {
            if (ppt.getTipo().equalsIgnoreCase("general")) {
                return ppt.getPrecio();
            }
        }
        return 0;
    }

    // Getters y Setters
    public int getIdServicio() { 
        return idServicio; 
    }
    public void setIdServicio(int idServicio) { 
        this.idServicio = idServicio; 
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

    public int getDuracionMin() { 
        return duracionMin; 
    }
    public void setDuracionMin(int duracionMin) { 
        this.duracionMin = duracionMin; 
    }

    public float getPrecio() { 
        return precio; 
    }
    public void setPrecio(float precio) { 
        this.precio = precio; 
    }

    public String getTipoMascota() { 
        return tipoMascota; 
    }
    public void setTipoMascota(String tipoMascota) { 
        this.tipoMascota = tipoMascota; 
    }

    public String getTamanoMascota() { 
        return tamanoMascota; 
    }
    public void setTamanoMascota(String tamanoMascota) { 
        this.tamanoMascota = tamanoMascota; 
    }

    public ArrayList<PrecioPorTipo> getPreciosPorTipo() { 
        return preciosPorTipo; 
    }
    
    @Override
    public String toString() {
        return nombre + " (" + tipoMascota + " - " + tamanoMascota + ") - $" + precio;
    }
}