package persistencia;

import java.io.*;
import java.util.Vector;
import ObjetosPeluqueria.*;
import excepciones.PersistenciaException;

/**
 * Persistencia REAL de citas en archivo - VERSIÓN CORREGIDA
 */
public class Citas extends AccesoAleatorio {

    private static final int TAM_REGISTRO = 120; // Tamaño fijo de cada registro
    
    public Citas(String nomArchivo) {
        super(nomArchivo, TAM_REGISTRO);
    }

    /**
     * Lee una cita desde el archivo en la posición actual - VERSIÓN CORREGIDA
     */
    private Cita leeCita() throws IOException {
        Cita cita = new Cita();
        
        try {
            // 1. Leer ID (4 bytes)
            int id = archivo.readInt();
            cita.setIdCita(id);
            
            // 2. Leer fecha como timestamp (8 bytes)
            long fechaLong = archivo.readLong();
            if (fechaLong != 0) {
                try {
                    cita.setFecha(new java.util.Date(fechaLong));
                } catch (Exception e) {
                    System.out.println("⚠️  Fecha inválida para cita ID " + id + ": " + fechaLong);
                }
            }
            
            // 3. Leer hora (20 caracteres = 40 bytes) - CORREGIDO
            char[] horaChars = new char[20];
            for (int i = 0; i < 20; i++) {
                horaChars[i] = archivo.readChar();
            }
            String hora = new String(horaChars);
            // Limpiar caracteres nulos y espacios
            hora = hora.replace("\u0000", "").trim();
            
            // Validar formato de hora básico
            if (!hora.isEmpty() && hora.length() <= 5 && hora.contains(":")) {
                cita.setHora(hora);
            } else {
                cita.setHora("00:00"); // Hora por defecto
            }
            
            // 4. Leer ID mascota (4 bytes)
            int idMascota = archivo.readInt();
            if (idMascota > 0) {
                Mascota mascota = new Mascota();
                mascota.setIdMascota(idMascota);
                mascota.setNombre("Mascota " + idMascota);
                cita.setMascota(mascota);
            }
            
            // 5. Leer ID empleado (4 bytes)
            int idEmpleado = archivo.readInt();
            if (idEmpleado > 0) {
                Empleado empleado = new Empleado();
                empleado.setIdEmpleado(idEmpleado);
                empleado.setNombre("Empleado " + idEmpleado);
                cita.setEmpleado(empleado);
            }
            
            // 6. Leer ID servicio (4 bytes)
            int idServicio = archivo.readInt();
            if (idServicio > 0) {
                Servicio servicio = new Servicio();
                servicio.setIdServicio(idServicio);
                servicio.setNombre("Servicio " + idServicio);
                cita.setServicio(servicio);
            }
            
            // 7. Leer estado (20 caracteres = 40 bytes) - CORREGIDO
            char[] estadoChars = new char[20];
            for (int i = 0; i < 20; i++) {
                estadoChars[i] = archivo.readChar();
            }
            String estado = new String(estadoChars);
            estado = estado.replace("\u0000", "").trim();
            
            if (!estado.isEmpty()) {
                cita.setEstado(estado);
            } else {
                cita.setEstado("PENDIENTE");
            }
            
        } catch (EOFException e) {
            throw e;
        }
        
        return cita;
    }

    /**
     * Escribe una cita en el archivo en la posición actual - VERSIÓN CORREGIDA
     */
    private void escribeCita(Cita cita) throws IOException {
        // DEPURACIÓN: Ver qué se está guardando
        System.out.println("✍️ ESCRIBIENDO CITA:");
        System.out.println("   ID: " + cita.getIdCita());
        System.out.println("   Hora a guardar: '" + cita.getHora() + "'");
        System.out.println("   Estado: " + cita.getEstado());
        
        // 1. Escribir ID (4 bytes)
        archivo.writeInt(cita.getIdCita());
        
        // 2. Escribir fecha como timestamp (8 bytes)
        if (cita.getFecha() != null) {
            archivo.writeLong(cita.getFecha().getTime());
        } else {
            archivo.writeLong(0);
        }
        
        // 3. Escribir hora (20 caracteres = 40 bytes) - CORREGIDO
        String hora = (cita.getHora() != null) ? cita.getHora() : "00:00";
        // Asegurar formato HH:mm
        if (!hora.matches("^\\d{2}:\\d{2}$")) {
            hora = "00:00"; // Formato por defecto si está mal
        }
        
        for (int i = 0; i < 20; i++) {
            if (i < hora.length()) {
                archivo.writeChar(hora.charAt(i));
            } else {
                archivo.writeChar(0); // Rellenar con null
            }
        }
        
        // 4. Escribir ID mascota (4 bytes)
        int idMascota = (cita.getMascota() != null) ? cita.getMascota().getIdMascota() : 0;
        archivo.writeInt(idMascota);
        
        // 5. Escribir ID empleado (4 bytes)
        int idEmpleado = (cita.getEmpleado() != null) ? cita.getEmpleado().getIdEmpleado() : 0;
        archivo.writeInt(idEmpleado);
        
        // 6. Escribir ID servicio (4 bytes)
        int idServicio = (cita.getServicio() != null) ? cita.getServicio().getIdServicio() : 0;
        archivo.writeInt(idServicio);
        
        // 7. Escribir estado (20 caracteres = 40 bytes)
        String estado = (cita.getEstado() != null) ? cita.getEstado() : "PENDIENTE";
        for (int i = 0; i < 20; i++) {
            if (i < estado.length()) {
                archivo.writeChar(estado.charAt(i));
            } else {
                archivo.writeChar(0); // Rellenar con null
            }
        }
        
        // Rellenar para completar 120 bytes
        for (int i = 0; i < 16; i++) {
            archivo.writeByte(0);
        }
    }

    /**
     * Agrega una cita al final del archivo
     */
    public void agrega(Cita cita) throws PersistenciaException {
        try {
            archivo = new RandomAccessFile(nomArchivo, "rw");
            long posicion = archivo.length();
            archivo.seek(posicion);
            
            System.out.println("📝 GUARDANDO CITA EN ARCHIVO:");
            System.out.println("   ID: " + cita.getIdCita());
            System.out.println("   Fecha: " + cita.getFecha());
            System.out.println("   Hora: " + cita.getHora());
            System.out.println("   ID Mascota: " + (cita.getMascota() != null ? cita.getMascota().getIdMascota() : 0));
            System.out.println("   ID Empleado: " + (cita.getEmpleado() != null ? cita.getEmpleado().getIdEmpleado() : 0));
            System.out.println("   ID Servicio: " + (cita.getServicio() != null ? cita.getServicio().getIdServicio() : 0));
            System.out.println("   Estado: " + cita.getEstado());
            System.out.println("   Posición en archivo: " + posicion);
            
            escribeCita(cita);
            
            long nuevoTamano = archivo.length();
            System.out.println("✅ CITA GUARDADA EXITOSAMENTE");
            System.out.println("   Tamaño archivo ahora: " + nuevoTamano + " bytes");
            
        } catch (IOException e) {
            throw new PersistenciaException("Error al agregar cita: " + e.getMessage());
        } finally {
            cerrarArchivo();
        }
    }

    /**
     * Lista TODAS las citas del archivo - VERSIÓN MEJORADA
     */
    public Vector<Cita> lista() throws PersistenciaException {
        Vector<Cita> citas = new Vector<>();
        
        try {
            File file = new File(nomArchivo);
            if (!file.exists() || file.length() == 0) {
                System.out.println("📭 Archivo '" + nomArchivo + "' no existe o está vacío");
                return citas;
            }
            
            archivo = new RandomAccessFile(nomArchivo, "r");
            long fileSize = archivo.length();
            
            System.out.println("\n🔍 LEYENDO CITAS DESDE ARCHIVO '" + nomArchivo + "':");
            System.out.println("   Tamaño: " + fileSize + " bytes");
            System.out.println("   Tamaño registro: " + TAM_REGISTRO + " bytes");
            System.out.println("   Registros esperados: " + (fileSize / TAM_REGISTRO));
            
            long posicion = 0;
            int registrosLeidos = 0;
            int citasValidas = 0;
            
            while (posicion < fileSize) {
                try {
                    archivo.seek(posicion);
                    
                    Cita cita = leeCita();
                    registrosLeidos++;
                    
                    // Filtrar citas corruptas
                    if (cita.getIdCita() <= 0 || 
                        cita.getHora() == null || 
                        cita.getHora().contains("�") ||
                        cita.getHora().contains("ACT")) {
                        
                        System.out.println("   ⚠️  Cita corrupta omitida - Posición: " + posicion + 
                                         ", ID: " + cita.getIdCita());
                    } else {
                        citasValidas++;
                        citas.add(cita);
                        
                        if (citasValidas <= 3) { // Mostrar solo las primeras 3 para depuración
                            System.out.println("   ✅ Cita válida #" + citasValidas + ":");
                            System.out.println("      ID: " + cita.getIdCita());
                            System.out.println("      Hora: '" + cita.getHora() + "'");
                            System.out.println("      Estado: " + cita.getEstado());
                        }
                    }
                    
                    posicion += TAM_REGISTRO;
                    
                } catch (EOFException e) {
                    System.out.println("   ⚠️  EOF alcanzado en posición " + posicion);
                    break;
                } catch (Exception e) {
                    System.out.println("   ❌ Error leyendo registro en posición " + posicion + ": " + e.getMessage());
                    // Saltar al siguiente registro
                    posicion += TAM_REGISTRO;
                }
            }
            
            System.out.println("   📊 RESUMEN:");
            System.out.println("      Registros leídos: " + registrosLeidos);
            System.out.println("      Citas válidas: " + citasValidas);
            System.out.println("      Citas corruptas: " + (registrosLeidos - citasValidas));
            
        } catch (FileNotFoundException e) {
            System.out.println("📭 Archivo '" + nomArchivo + "' no encontrado");
            return citas; // Vector vacío
        } catch (IOException e) {
            throw new PersistenciaException("Error al listar citas: " + e.getMessage());
        } finally {
            cerrarArchivo();
        }
        
        return citas;
    }

    /**
     * Obtiene una cita por ID
     */
    public Cita obten(Cita citaBuscar) throws PersistenciaException {
        try {
            archivo = new RandomAccessFile(nomArchivo, "r");
            long fileSize = archivo.length();
            long posicion = 0;
            
            while (posicion < fileSize) {
                archivo.seek(posicion);
                Cita cita = leeCita();
                
                if (cita.getIdCita() == citaBuscar.getIdCita()) {
                    cerrarArchivo();
                    return cita;
                }
                
                posicion += TAM_REGISTRO;
            }
            
            cerrarArchivo();
            return null;
            
        } catch (IOException e) {
            throw new PersistenciaException("Error al buscar cita: " + e.getMessage());
        }
    }

    /**
     * Actualiza una cita existente
     */
    public void actualiza(Cita cita) throws PersistenciaException {
        try {
            archivo = new RandomAccessFile(nomArchivo, "rw");
            long fileSize = archivo.length();
            long posicion = 0;
            
            while (posicion < fileSize) {
                archivo.seek(posicion);
                Cita citaActual = leeCita();
                
                if (citaActual.getIdCita() == cita.getIdCita()) {
                    // Volver al inicio del registro y sobreescribir
                    archivo.seek(posicion);
                    escribeCita(cita);
                    System.out.println("✅ Cita actualizada en archivo: ID " + cita.getIdCita());
                    cerrarArchivo();
                    return;
                }
                
                posicion += TAM_REGISTRO;
            }
            
            cerrarArchivo();
            throw new PersistenciaException("Cita no encontrada para actualizar: ID " + cita.getIdCita());
            
        } catch (IOException e) {
            throw new PersistenciaException("Error al actualizar cita: " + e.getMessage());
        }
    }

    /**
     * Elimina una cita (no implementado)
     */
    public void elimina(Cita cita) throws PersistenciaException {
        throw new PersistenciaException("Método elimina no implementado");
    }

    /**
     * Cierra el archivo de forma segura
     */
    private void cerrarArchivo() {
        try {
            if (archivo != null) {
                archivo.close();
                archivo = null;
            }
        } catch (IOException e) {
            System.out.println("⚠️  Error cerrando archivo: " + e.getMessage());
        }
    }
}