/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ObjetosPeluqueria;

import interfaces.IEntidad;
import java.util.ArrayList;

/**
 * Representa una mascota dentro del sistema, incluyendo su información básica, 
 * lista de razas asociadas y su historial de citas. Permite gestionar razas, 
 * agregar o eliminar citas y mantener su relación con un dueño.
 */
public class Mascota implements IEntidad {

    private int idMascota;
    private String nombre;
    private int edad;
    private float peso;
    private String color;
    private String tipo; // Perro o Gato
    private Cliente dueño;
    private ArrayList<Raza> razas; 
    private ArrayList<Cita> historialCitas;
    private int idCliente; // Para persistencia del ID del dueño

    // Razas de perros (COINCIDENTE CON CAPTURAMASCOTA)
    public static final String[] RAZAS_PERROS = {
        "Labrador Retriever", "Golden Retriever", "Pastor Alemán", 
        "Bulldog Francés", "Bulldog Inglés", "Poodle", "Beagle", 
        "Rottweiler", "Yorkshire Terrier", "Boxer", "Dachshund", 
        "Shiba Inu", "Husky Siberiano", "Doberman", "Gran Danés", 
        "Chihuahua", "Border Collie", "Corgi Galés", "Pug", "Mestizo"
    };
    
    // Razas de gatos (COINCIDENTE CON CAPTURAMASCOTA)
    public static final String[] RAZAS_GATOS = {
        "Siamés", "Persa", "Maine Coon", "Bengalí", "Esfinge", 
        "Ragdoll", "British Shorthair", "Scottish Fold", 
        "Abisinio", "Birmano", "Azul Ruso", "Angora Turco", 
        "Mestizo"
    };

    public Mascota() {
        this.razas = new ArrayList<>();
        this.historialCitas = new ArrayList<>();
        this.idCliente = 0; // Inicializar
        this.tipo = "Perro"; // Valor por defecto
    }

    public Mascota(int idMascota, String nombre, int edad, float peso, String color) {
        this();
        this.idMascota = idMascota;
        this.nombre = nombre;
        this.edad = edad;
        this.peso = peso;
        this.color = color;
    }
    
    // NUEVO CONSTRUCTOR COMPLETO
    public Mascota(int idMascota, String nombre, int edad, float peso, String color, String tipo) {
        this();
        this.idMascota = idMascota;
        this.nombre = nombre;
        this.edad = edad;
        this.peso = peso;
        this.color = color;
        this.tipo = tipo != null ? tipo : "Perro"; // Valor por defecto si es null
    }

    // IMPLEMENTACIÓN DE IEntidad

    @Override
    public int getId() {
        return this.idMascota;
    }

    @Override
    public void setId(int id) {
        this.idMascota = id;
    }

    // ======================================
    // MANEJO DE RAZAS
    // ======================================
    public void agregarRaza(Raza r) {
        try {
            if (r == null) {
                throw new Exception("La raza no puede ser nula.");
            }
            razas.add(r);
        } catch (Exception e) {
            System.out.println("ERROR (agregarRaza): " + e.getMessage());
        }
    }

    // ======================================
    // HISTORIAL DE CITAS
    // ======================================
    public void agregarCita(Cita cita) {
        try {
            if (cita == null) {
                throw new Exception("La cita no puede ser nula.");
            }
            historialCitas.add(cita);
        } catch (Exception e) {
            System.out.println("ERROR (agregarCita): " + e.getMessage());
        }
    }

    public void eliminarCita(int index) {
        try {
            if (index < 0 || index >= historialCitas.size()) {
                throw new Exception("Índice inválido para eliminar cita.");
            }
            historialCitas.remove(index);
        } catch (Exception e) {
            System.out.println("ERROR (eliminarCita): " + e.getMessage());
        }
    }

    // ======================================
    // GETTERS Y SETTERS
    // ======================================
    public int getIdMascota() { 
        return idMascota; 
    }
    public void setIdMascota(int idMascota) { 
        this.idMascota = idMascota; 
    }

    public String getNombre() { 
        return nombre; 
    }
    public void setNombre(String nombre) { 
        this.nombre = nombre; 
    }

    public int getEdad() { 
        return edad; 
    }
    public void setEdad(int edad) { 
        this.edad = edad; 
    }

    public float getPeso() { 
        return peso; 
    }
    public void setPeso(float peso) { 
        this.peso = peso; 
    }

    public String getColor() { 
        return color; 
    }
    public void setColor(String color) { 
        this.color = color; 
    }
    
    // NUEVO: GETTER Y SETTER PARA TIPO
    public String getTipo() { 
        return tipo != null ? tipo : "Perro"; // Valor por defecto si es null
    }
    
    public void setTipo(String tipo) { 
        this.tipo = tipo != null ? tipo : "Perro"; // Valor por defecto si es null
    }
    
    // MÉTODOS PARA VALIDAR TIPO
    public boolean esPerro() {
        return "Perro".equalsIgnoreCase(tipo);
    }
    
    public boolean esGato() {
        return "Gato".equalsIgnoreCase(tipo);
    }

    public Cliente getDueño() { 
        return dueño; 
    }
    
    public void setDueño(Cliente dueño) { 
        this.dueño = dueño; 
        if (dueño != null) {
            this.idCliente = dueño.getIdCliente();
        }
    }
    
    // MÉTODOS PARA MANEJAR EL ID DEL DUEÑO EN PERSISTENCIA
    public int getIdCliente() {
        if (dueño != null) {
            return dueño.getIdCliente();
        }
        return idCliente; // Retorna el ID guardado para persistencia
    }
    
    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
        // Si ya tenemos un objeto Cliente, actualizar su ID
        if (dueño != null) {
            dueño.setIdCliente(idCliente);
        }
    }
    
    // Método para obtener cliente temporal (para mostrar en tablas)
    public Cliente getClienteParaTabla() {
        if (dueño != null) {
            return dueño;
        }
        // Si no hay objeto cliente pero tenemos ID, crear uno temporal
        if (idCliente > 0) {
            Cliente temp = new Cliente();
            temp.setIdCliente(idCliente);
            temp.setNombre("Cliente ID: " + idCliente); // Nombre temporal
            return temp;
        }
        return null;
    }

    public ArrayList<Raza> getRazas() { 
        return razas; 
    }
    
    public ArrayList<Cita> getHistorialCitas() { 
        return historialCitas; 
    }
    
    // ======================================
    // MÉTODOS ADICIONALES
    // ======================================
    
    /**
     * Devuelve una lista de tipos de mascotas disponibles
     */
    public static String[] getTiposDisponibles() {
        return new String[] {"Perro", "Gato"}; // Solo Perro y Gato
    }
    
    /**
     * Verifica si el tipo de mascota es válido (solo Perro o Gato)
     */
    public static boolean esTipoValido(String tipo) {
        if (tipo == null || tipo.trim().isEmpty()) {
            return false;
        }
        String tipoLimpio = tipo.trim();
        return tipoLimpio.equalsIgnoreCase("Perro") || tipoLimpio.equalsIgnoreCase("Gato");
    }
    
    /**
     * Obtiene las razas disponibles para un tipo específico
     */
    public static String[] getRazasPorTipo(String tipo) {
        if (tipo == null) return RAZAS_PERROS;
        
        if (tipo.equalsIgnoreCase("Perro")) {
            return RAZAS_PERROS;
        } else if (tipo.equalsIgnoreCase("Gato")) {
            return RAZAS_GATOS;
        }
        return RAZAS_PERROS; // Por defecto
    }
    
    /**
     * Verifica si una raza es válida para un tipo específico
     */
    public static boolean esRazaValida(String tipo, String raza) {
        if (tipo == null || raza == null) return false;
        
        String[] razasPermitidas = getRazasPorTipo(tipo);
        for (String razaPermitida : razasPermitidas) {
            if (razaPermitida.equalsIgnoreCase(raza.trim())) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Método para formatear el peso con 2 decimales
     */
    public String getPesoFormateado() {
        return String.format("%.2f", peso);
    }
    
    /**
     * Método para obtener información resumida de la mascota
     */
    public String getInfoResumida() {
        return nombre + " (" + getTipo() + ") - " + edad + " años - " + getPesoFormateado() + " kg";
    }
    
    /**
     * Obtiene edad máxima recomendada según el tipo
     */
    public static int getEdadMaximaPorTipo(String tipo) {
        if (tipo == null) return 25;
        
        if (tipo.equalsIgnoreCase("Perro")) {
            return 25;
        } else if (tipo.equalsIgnoreCase("Gato")) {
            return 30;
        }
        return 25;
    }
    
    /**
     * Obtiene peso máximo recomendado según el tipo
     */
    public static float getPesoMaximoPorTipo(String tipo) {
        if (tipo == null) return 100.0f;
        
        if (tipo.equalsIgnoreCase("Perro")) {
            return 100.0f;
        } else if (tipo.equalsIgnoreCase("Gato")) {
            return 15.0f;
        }
        return 100.0f;
    }
    
    /**
     * Obtiene peso mínimo recomendado según el tipo
     */
    public static float getPesoMinimoPorTipo(String tipo) {
        if (tipo == null) return 0.5f;
        
        if (tipo.equalsIgnoreCase("Perro")) {
            return 0.5f;
        } else if (tipo.equalsIgnoreCase("Gato")) {
            return 0.8f;
        }
        return 0.5f;
    }
    
    // NUEVO: Método toString para diagnóstico
    @Override
    public String toString() {
        return "Mascota{" +
                "idMascota=" + idMascota +
                ", nombre='" + nombre + '\'' +
                ", tipo='" + getTipo() + '\'' + // Incluye el tipo
                ", edad=" + edad +
                ", peso=" + peso +
                ", color='" + color + '\'' +
                ", idCliente=" + idCliente +
                ", tieneDueñoObj=" + (dueño != null) +
                '}';
    }
    
    // NUEVO: Método equals para comparar mascotas
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Mascota mascota = (Mascota) obj;
        return idMascota == mascota.idMascota;
    }
    
    // NUEVO: Método hashCode
    @Override
    public int hashCode() {
        return idMascota;
    }

    String getTamano() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}