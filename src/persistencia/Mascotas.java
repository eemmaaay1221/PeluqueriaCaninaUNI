package persistencia;

import java.io.*;
import java.util.Vector;
import java.util.ArrayList;
import java.util.List;
import ObjetosPeluqueria.Mascota;
import excepciones.PersistenciaException;

/**
 * Persistencia de mascotas usando archivos de acceso aleatorio
 * Estructura registro: 68 bytes
 * idMascota(4) + nombre(15 chars=30) + edad(4) + peso(4 float) + color(10 chars=20) + idCliente(4) = 66 → 68 ajustado
 */
public class Mascotas extends AccesoAleatorio {

    public Mascotas(String nomArchivo) {
        super(nomArchivo, 68);
        System.out.println("📁 Persistencia Mascotas inicializada: " + nomArchivo + " (68 bytes/registro)");
    }

    /**
     * Lee una mascota del archivo - MODIFICADO para leer idCliente
     */
    private Mascota leeMascota() throws IOException {
        Mascota mascota = new Mascota();
        
        // Leer ID de la mascota
        mascota.setIdMascota(archivo.readInt());
        
        // Leer nombre (15 caracteres = 30 bytes)
        String nombre = leeString(15);
        nombre = limpiarString(nombre);
        mascota.setNombre(nombre);
        
        // Leer edad
        mascota.setEdad(archivo.readInt());
        
        // Leer peso
        mascota.setPeso(archivo.readFloat());
        
        // Leer color (10 caracteres = 20 bytes)
        String color = leeString(10);
        color = limpiarString(color);
        mascota.setColor(color);
        
        // NUEVO: Leer ID del cliente (4 bytes)
        int idCliente = archivo.readInt();
        mascota.setIdCliente(idCliente);
        
        System.out.println("📖 Mascota leída - ID: " + mascota.getIdMascota() + 
                         ", ID Cliente: " + idCliente);
        
        return mascota;
    }

    /**
     * Escribe una mascota en el archivo - MODIFICADO para escribir idCliente
     */
    private void escribeMascota(Mascota mascota) throws IOException {
        // Escribir ID de la mascota
        archivo.writeInt(mascota.getIdMascota());
        
        // Escribir nombre (máximo 15 caracteres)
        String nombre = mascota.getNombre();
        if (nombre == null) nombre = "";
        if (nombre.length() > 15) nombre = nombre.substring(0, 15);
        escribeString(nombre, 15);
        
        // Escribir edad
        archivo.writeInt(mascota.getEdad());
        
        // Escribir peso
        archivo.writeFloat(mascota.getPeso());
        
        // Escribir color (máximo 10 caracteres)
        String color = mascota.getColor();
        if (color == null) color = "";
        if (color.length() > 10) color = color.substring(0, 10);
        escribeString(color, 10);
        
        // NUEVO: Escribir ID del cliente
        int idCliente = mascota.getIdCliente();
        archivo.writeInt(idCliente);
        
        System.out.println("📝 Mascota escrita - ID: " + mascota.getIdMascota() + 
                         ", ID Cliente: " + idCliente);
    }
    
    /**
     * Método para limpiar strings de caracteres corruptos
     */
    private String limpiarString(String texto) {
        if (texto == null) return "";
        
        // 1. Reemplazar caracteres nulos
        texto = texto.replace('\u0000', ' ');
        
        // 2. Eliminar caracteres no imprimibles
        texto = texto.replaceAll("[^\\p{Print}\\p{Space}]", "");
        
        // 3. Eliminar patrones corruptos
        texto = texto.replaceAll("AH", "");
        texto = texto.replaceAll("�", "");
        
        // 4. Trim final
        texto = texto.trim();
        
        // 5. Si queda vacío, retornar string vacío
        if (texto.isEmpty()) {
            return "";
        }
        
        return texto;
    }

    /**
     * Obtiene una mascota por ID - CON MEJOR MANEJO DE ERRORES
     */
    public Mascota obten(Mascota mascotaBuscar) throws PersistenciaException {
        try {
            archivo = new RandomAccessFile(nomArchivo, "r");
            
            long fileSize = archivo.length();
            System.out.println("🔍 Buscando mascota ID " + mascotaBuscar.getIdMascota() + 
                             " en archivo de " + fileSize + " bytes");
            
            while (archivo.getFilePointer() < fileSize) {
                long posicion = archivo.getFilePointer();
                try {
                    Mascota mascotaLeida = leeMascota();
                    
                    if (mascotaBuscar.getIdMascota() == mascotaLeida.getIdMascota() && 
                        !mascotaLeida.getNombre().isEmpty()) {
                        System.out.println("✅ Mascota encontrada: " + mascotaLeida.getNombre() +
                                         ", ID Cliente: " + mascotaLeida.getIdCliente());
                        return mascotaLeida;
                    }
                } catch (EOFException e) {
                    break;
                } catch (Exception e) {
                    // Saltar al siguiente registro si hay error
                    System.out.println("⚠️  Error en posición " + posicion + ": " + e.getMessage());
                    archivo.seek(posicion + tamRegistro);
                }
            }
            
            System.out.println("⚠️  Mascota no encontrada");
            return null;
            
        } catch (IOException e) {
            throw new PersistenciaException("Error al acceder al archivo: " + e.getMessage());
        } finally {
            cerrarArchivo();
        }
    }

    /**
     * Agrega una mascota - CON VERIFICACIÓN MEJORADA (incluye idCliente)
     */
    public void agrega(Mascota mascota) throws PersistenciaException {
        try {
            // Verificar datos antes de guardar
            if (mascota.getNombre() == null || mascota.getNombre().trim().isEmpty()) {
                throw new PersistenciaException("El nombre de la mascota no puede estar vacío");
            }
            
            if (mascota.getIdMascota() <= 0) {
                throw new PersistenciaException("ID de mascota debe ser mayor a 0");
            }
            
            if (mascota.getIdCliente() <= 0) {
                throw new PersistenciaException("ID de cliente debe ser mayor a 0");
            }
            
            archivo = new RandomAccessFile(nomArchivo, "rw");
            
            // Ir al final del archivo
            long posicion = archivo.length();
            archivo.seek(posicion);
            
            // Escribir la mascota
            escribeMascota(mascota);
            
            System.out.println("✅ Mascota guardada correctamente:");
            System.out.println("   🆔 ID Mascota: " + mascota.getIdMascota());
            System.out.println("   📛 Nombre: " + mascota.getNombre());
            System.out.println("   🎨 Color: " + mascota.getColor());
            System.out.println("   📅 Edad: " + mascota.getEdad());
            System.out.println("   ⚖️  Peso: " + mascota.getPeso());
            System.out.println("   👤 ID Cliente: " + mascota.getIdCliente());
            System.out.println("   📏 Nuevo tamaño archivo: " + archivo.length() + " bytes");
            System.out.println("   📊 Registros totales: " + (archivo.length() / 68));
            
        } catch (IOException e) {
            throw new PersistenciaException("Error al agregar mascota: " + e.getMessage());
        } finally {
            cerrarArchivo();
        }
    }

    /**
     * Lista todas las mascotas - FILTRANDO CORRUPTOS (ahora incluye idCliente)
     */
    public Vector lista() throws PersistenciaException {
        Vector<Mascota> listaValida = new Vector<>();
        
        try {
            archivo = new RandomAccessFile(nomArchivo, "r");
            
            long fileSize = archivo.length();
            System.out.println("📋 Listando mascotas de archivo de " + fileSize + " bytes");
            System.out.println("📊 Registros esperados: " + (fileSize / 68));
            
            int registrosTotales = 0;
            int registrosValidos = 0;
            int registrosCorruptos = 0;
            
            while (archivo.getFilePointer() < fileSize) {
                long posicion = archivo.getFilePointer();
                registrosTotales++;
                
                try {
                    Mascota mascota = leeMascota();
                    
                    // CRITERIOS PARA CONSIDERAR VÁLIDA:
                    if (mascota.getIdMascota() > 0 &&
                        !mascota.getNombre().isEmpty() &&
                        !mascota.getNombre().contains("�") &&
                        mascota.getNombre().matches(".*[a-zA-ZáéíóúÁÉÍÓÚñÑ].*")) {
                        
                        listaValida.add(mascota);
                        registrosValidos++;
                        System.out.println("   ✅ Registro #" + registrosTotales + 
                                         " - ID: " + mascota.getIdMascota() +
                                         ", Cliente: " + mascota.getIdCliente());
                    } else {
                        registrosCorruptos++;
                        System.out.println("   ⚠️  Registro #" + registrosTotales + " corrupto");
                    }
                    
                } catch (EOFException e) {
                    break;
                } catch (Exception e) {
                    registrosCorruptos++;
                    System.out.println("   ❌ Error leyendo registro #" + registrosTotales + 
                                     " en posición " + posicion + ": " + e.getMessage());
                    // Intentar saltar al siguiente registro
                    try {
                        archivo.seek(posicion + tamRegistro);
                    } catch (Exception ex) {
                        break;
                    }
                }
            }
            
            System.out.println("\n📊 RESUMEN LISTA MASCOTAS:");
            System.out.println("   Registros procesados: " + registrosTotales);
            System.out.println("   Registros válidos: " + registrosValidos);
            System.out.println("   Registros corruptos: " + registrosCorruptos);
            System.out.println("   Mascotas retornadas: " + listaValida.size());
            
            // Mostrar diagnóstico de las mascotas cargadas
            if (!listaValida.isEmpty()) {
                System.out.println("\n📋 MASCOTAS CARGADAS:");
                for (Mascota m : listaValida) {
                    System.out.println("   🆔 " + m.getIdMascota() + 
                                     " - " + m.getNombre() +
                                     " (Cliente: " + m.getIdCliente() + ")");
                }
            }
            
            return listaValida;
            
        } catch (FileNotFoundException e) {
            // Archivo no existe, retornar vector vacío
            System.out.println("📁 Archivo no existe, retornando lista vacía");
            return new Vector();
        } catch (IOException e) {
            throw new PersistenciaException("Error al listar mascotas: " + e.getMessage());
        } finally {
            cerrarArchivo();
        }
    }
    
    /**
     * Método auxiliar para cerrar archivo de manera segura
     */
    private void cerrarArchivo() {
        try {
            if (archivo != null) {
                archivo.close();
                archivo = null;
            }
        } catch (IOException e) {
            System.out.println("⚠️  Error al cerrar archivo: " + e.getMessage());
        }
    }
    
    /**
     * Limpia el archivo eliminando registros corruptos
     */
    public void limpiarArchivoCorrupto() throws PersistenciaException {
        try {
            File archivoOriginal = new File(nomArchivo);
            if (!archivoOriginal.exists() || archivoOriginal.length() == 0) {
                System.out.println("📁 Archivo no existe o está vacío, no hay nada que limpiar");
                return;
            }
            
            System.out.println("\n🧹 INICIANDO LIMPIEZA DE ARCHIVO CORRUPTO");
            System.out.println("   Archivo original: " + archivoOriginal.length() + " bytes");
            System.out.println("   Registros originales: " + (archivoOriginal.length() / 68));
            
            // Crear archivo temporal
            File archivoTemporal = new File(nomArchivo + ".tmp");
            RandomAccessFile rafOriginal = new RandomAccessFile(archivoOriginal, "r");
            RandomAccessFile rafTemporal = new RandomAccessFile(archivoTemporal, "rw");
            
            int registrosOriginales = 0;
            int registrosGuardados = 0;
            int registrosDescartados = 0;
            
            while (rafOriginal.getFilePointer() < rafOriginal.length()) {
                long posicion = rafOriginal.getFilePointer();
                registrosOriginales++;
                
                try {
                    // Leer registro completo (68 bytes)
                    int id = rafOriginal.readInt();
                    
                    StringBuilder nombreBuilder = new StringBuilder();
                    for (int i = 0; i < 15; i++) {
                        char c = rafOriginal.readChar();
                        nombreBuilder.append(c);
                    }
                    String nombre = nombreBuilder.toString().replace('\u0000', ' ').trim();
                    
                    int edad = rafOriginal.readInt();
                    float peso = rafOriginal.readFloat();
                    
                    StringBuilder colorBuilder = new StringBuilder();
                    for (int i = 0; i < 10; i++) {
                        char c = rafOriginal.readChar();
                        colorBuilder.append(c);
                    }
                    String color = colorBuilder.toString().replace('\u0000', ' ').trim();
                    
                    // Leer ID del cliente
                    int idCliente = rafOriginal.readInt();
                    
                    // Verificar si es válido
                    boolean esValido = id > 0 && 
                                     !nombre.isEmpty() && 
                                     !nombre.contains("�") &&
                                     nombre.matches(".*[a-zA-ZáéíóúÁÉÍÓÚñÑ].*");
                    
                    if (esValido) {
                        // Escribir en archivo temporal
                        rafTemporal.writeInt(id);
                        for (int i = 0; i < 15; i++) {
                            char c = (i < nombre.length()) ? nombre.charAt(i) : ' ';
                            rafTemporal.writeChar(c);
                        }
                        rafTemporal.writeInt(edad);
                        rafTemporal.writeFloat(peso);
                        for (int i = 0; i < 10; i++) {
                            char c = (i < color.length()) ? color.charAt(i) : ' ';
                            rafTemporal.writeChar(c);
                        }
                        rafTemporal.writeInt(idCliente); // Guardar ID del cliente
                        
                        registrosGuardados++;
                    } else {
                        registrosDescartados++;
                    }
                    
                } catch (EOFException e) {
                    break;
                } catch (Exception e) {
                    registrosDescartados++;
                    // Saltar al siguiente registro (68 bytes)
                    try {
                        rafOriginal.seek(posicion + 68);
                    } catch (Exception ex) {
                        break;
                    }
                }
            }
            
            rafOriginal.close();
            rafTemporal.close();
            
            // Reemplazar archivo original con temporal
            if (archivoOriginal.delete()) {
                archivoTemporal.renameTo(archivoOriginal);
                System.out.println("\n✅ LIMPIEZA COMPLETADA:");
                System.out.println("   Registros originales: " + registrosOriginales);
                System.out.println("   Registros guardados: " + registrosGuardados);
                System.out.println("   Registros descartados: " + registrosDescartados);
                System.out.println("   Nuevo tamaño: " + archivoOriginal.length() + " bytes");
                System.out.println("   Nuevos registros: " + (archivoOriginal.length() / 68));
            } else {
                System.out.println("❌ No se pudo reemplazar el archivo original");
            }
            
        } catch (Exception e) {
            throw new PersistenciaException("Error al limpiar archivo: " + e.getMessage());
        }
    }

    /**
     * Actualiza una mascota existente - CORREGIDO
     */
    public void actualiza(Mascota mascota) throws PersistenciaException {
        try {
            archivo = new RandomAccessFile(nomArchivo, "rw");
            
            while (archivo.getFilePointer() < archivo.length()) {
                long posicion = archivo.getFilePointer();
                try {
                    Mascota leida = leeMascota();
                    if (mascota.getIdMascota() == leida.getIdMascota()) {
                        archivo.seek(posicion);
                        escribeMascota(mascota);
                        System.out.println("✅ Mascota actualizada: " + mascota.getNombre() +
                                         " (Cliente: " + mascota.getIdCliente() + ")");
                        return;
                    }
                } catch (EOFException e) {
                    break;
                } catch (Exception e) {
                    // Saltar registro corrupto
                    archivo.seek(posicion + tamRegistro);
                }
            }
            throw new PersistenciaException("La mascota no existe");
            
        } catch (IOException e) {
            throw new PersistenciaException("Error al actualizar mascota: " + e.getMessage());
        } finally {
            cerrarArchivo();
        }
    }

    /**
     * Elimina una mascota del archivo - CORREGIDO
     */
    public void elimina(Mascota mascota) throws PersistenciaException {
        try {
            archivo = new RandomAccessFile(nomArchivo, "rw");
            
            while (archivo.getFilePointer() < archivo.length()) {
                long posicion = archivo.getFilePointer();
                try {
                    Mascota leida = leeMascota();
                    if (mascota.getIdMascota() == leida.getIdMascota()) {
                        archivo.seek(posicion);
                        borraRegistro();
                        empaca();
                        System.out.println("✅ Mascota eliminada: ID " + mascota.getIdMascota());
                        return;
                    }
                } catch (EOFException e) {
                    break;
                } catch (Exception e) {
                    // Saltar registro corrupto
                    archivo.seek(posicion + tamRegistro);
                }
            }
            throw new PersistenciaException("La mascota no existe");
            
        } catch (IOException e) {
            throw new PersistenciaException("Error al eliminar mascota: " + e.getMessage());
        } finally {
            cerrarArchivo();
        }
    }
    
    /**
     * Métodos compatibles con ICrud (para mantener interfaz)
     */
    public void agregar(Mascota mascota) throws PersistenciaException {
        agrega(mascota);
    }
    
    public Mascota buscar(int id) throws PersistenciaException {
        Mascota mascotaBuscar = new Mascota();
        mascotaBuscar.setIdMascota(id);
        return obten(mascotaBuscar);
    }
    
    public Mascota[] listar() throws PersistenciaException {
        Vector vector = lista();
        List<Mascota> lista = new ArrayList<>();
        for (Object obj : vector) {
            if (obj instanceof Mascota) {
                lista.add((Mascota) obj);
            }
        }
        return lista.toArray(new Mascota[0]);
    }
    
    /**
     * Método para diagnosticar el archivo actual
     */
    public void diagnosticarArchivo() {
        try {
            File archivoFile = new File(nomArchivo);
            System.out.println("\n🔍 DIAGNÓSTICO DE ARCHIVO MASCOTAS:");
            System.out.println("   Nombre: " + nomArchivo);
            System.out.println("   Existe: " + archivoFile.exists());
            if (archivoFile.exists()) {
                System.out.println("   Tamaño: " + archivoFile.length() + " bytes");
                System.out.println("   Registros: " + (archivoFile.length() / 68) + " (68 bytes/registro)");
                
                if (archivoFile.length() > 0) {
                    // Leer todos los registros para diagnóstico
                    archivo = new RandomAccessFile(nomArchivo, "r");
                    int registro = 0;
                    while (archivo.getFilePointer() < archivo.length()) {
                        long posicion = archivo.getFilePointer();
                        try {
                            Mascota m = leeMascota();
                            System.out.println("   📝 Registro #" + registro + 
                                             ": ID=" + m.getIdMascota() + 
                                             ", Nombre='" + m.getNombre() + 
                                             "', Cliente=" + m.getIdCliente());
                            registro++;
                        } catch (Exception e) {
                            System.out.println("   ❌ Registro corrupto en posición " + posicion + ": " + e.getMessage());
                            break;
                        }
                    }
                    cerrarArchivo();
                }
            }
        } catch (Exception e) {
            System.out.println("   ❌ Error en diagnóstico: " + e.getMessage());
        }
    }
    
    
    /**
 * Verifica si el archivo existe y tiene datos
 */
public void verificarEstadoArchivo() {
    try {
        File archivo = new File(nomArchivo);
        System.out.println("\n🔍 VERIFICACIÓN DE ARCHIVO MASCOTAS:");
        System.out.println("   📂 Archivo: " + nomArchivo);
        System.out.println("   📍 Ruta: " + archivo.getAbsolutePath());
        System.out.println("   ✅ Existe: " + archivo.exists());
        
        if (archivo.exists()) {
            System.out.println("   📏 Tamaño: " + archivo.length() + " bytes");
            System.out.println("   📊 Registros: " + (archivo.length() / 68));
            
            if (archivo.length() > 0) {
                // Leer el primer registro
                RandomAccessFile raf = new RandomAccessFile(archivo, "r");
                System.out.println("   🔍 Primer registro:");
                System.out.println("      ID Mascota: " + raf.readInt());
                
                // Leer nombre
                StringBuilder nombre = new StringBuilder();
                for (int i = 0; i < 15; i++) {
                    nombre.append(raf.readChar());
                }
                System.out.println("      Nombre: '" + nombre.toString().trim() + "'");
                
                raf.close();
            } else {
                System.out.println("   ⚠️  Archivo vacío");
            }
        } else {
            System.out.println("   ❌ Archivo NO existe - se creará al guardar");
        }
    } catch (Exception e) {
        System.out.println("   ❌ Error en verificación: " + e.getMessage());
    }
}



}