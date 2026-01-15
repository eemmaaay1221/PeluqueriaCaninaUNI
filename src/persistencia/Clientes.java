package persistencia;

import java.io.*;
import java.util.Vector;
import java.util.ArrayList;
import java.util.List;
import ObjetosPeluqueria.Cliente;
import excepciones.PersistenciaException;

/**
 * Persistencia de clientes usando archivos de acceso aleatorio
 * Estructura registro: X bytes (ajustar según necesidades)
 */
public class Clientes extends AccesoAleatorio {

    // Definir tamaño de registro (ajusta según tus campos)
    // idCliente(4) + nombre(20 chars=40) + telefono(15 chars=30) + 
    // email(25 chars=50) + direccion(30 chars=60) = 184 bytes
    private static final int TAM_REGISTRO = 184;

    public Clientes(String nomArchivo) {
        super(nomArchivo, TAM_REGISTRO);
        System.out.println("📁 Persistencia Clientes inicializada: " + nomArchivo);
    }

    /**
     * Lee un cliente del archivo - CORREGIDO
     */
    private Cliente leeCliente() throws IOException {
        Cliente cliente = new Cliente();
        
        cliente.setIdCliente(archivo.readInt());
        
        // Leer y limpiar campos
        String nombre = leeString(20);
        nombre = limpiarString(nombre);
        cliente.setNombre(nombre);
        
        String telefono = leeString(15);
        telefono = limpiarString(telefono);
        cliente.setTelefono(telefono);
        
        String email = leeString(25);
        email = limpiarString(email);
        cliente.setEmail(email);
        
        String direccion = leeString(30);
        direccion = limpiarString(direccion);
        cliente.setDireccion(direccion);
        
        return cliente;
    }

    /**
     * Escribe un cliente en el archivo - CORREGIDO
     */
    private void escribeCliente(Cliente cliente) throws IOException {
        archivo.writeInt(cliente.getIdCliente());
        
        // Validar y escribir nombre
        String nombre = cliente.getNombre();
        if (nombre == null) nombre = "";
        if (nombre.length() > 20) nombre = nombre.substring(0, 20);
        escribeString(nombre, 20);
        
        // Validar y escribir teléfono
        String telefono = cliente.getTelefono();
        if (telefono == null) telefono = "";
        if (telefono.length() > 15) telefono = telefono.substring(0, 15);
        escribeString(telefono, 15);
        
        // Validar y escribir email
        String email = cliente.getEmail();
        if (email == null) email = "";
        if (email.length() > 25) email = email.substring(0, 25);
        escribeString(email, 25);
        
        // Validar y escribir dirección
        String direccion = cliente.getDireccion();
        if (direccion == null) direccion = "";
        if (direccion.length() > 30) direccion = direccion.substring(0, 30);
        escribeString(direccion, 30);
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
        
        return texto;
    }

    /**
     * Obtiene un cliente por ID - CON MEJOR MANEJO DE ERRORES
     */
    public Cliente obten(Cliente clienteBuscar) throws PersistenciaException {
    System.out.println(">>> ESTOY EJECUTANDO Clientes.obten() NUEVO <<<");
        try {
        
         // 1. Verificar si el archivo existe y tiene datos
        File file = new File(nomArchivo);
        if (!file.exists() || file.length() == 0) {
            System.out.println("📁 [obten] Archivo " + nomArchivo + " no existe o está vacío. Cliente no encontrado.");
            return null; // No hay clientes registrados todavía
        }

        // 2. Abrir archivo en modo lectura
        System.out.println("📂 [obten] Abriendo archivo en modo lectura: " + file.getAbsolutePath());
        archivo = new RandomAccessFile(nomArchivo, "r");

        long fileSize = archivo.length();
        System.out.println("🔍 [obten] Buscando cliente ID " + clienteBuscar.getIdCliente() +
                         " en archivo de " + fileSize + " bytes");

        while (archivo.getFilePointer() < fileSize) {
            long posicion = archivo.getFilePointer();
            try {
                Cliente clienteLeido = leeCliente();

                if (clienteBuscar.getIdCliente() == clienteLeido.getIdCliente() &&
                    !clienteLeido.getNombre().isEmpty()) {
                    System.out.println("✅ Cliente encontrado: " + clienteLeido.getNombre());
                    return clienteLeido;
                }
            } catch (EOFException e) {
                break;
            } catch (Exception e) {
                // Saltar al siguiente registro si hay error
                System.out.println("⚠️  Error en posición " + posicion + ": " + e.getMessage());
                archivo.seek(posicion + tamRegistro);
            }
        }

        System.out.println("⚠️  Cliente no encontrado");
        return null;

    } catch (IOException e) {
        // Si algo raro pasa accediendo al archivo físico
        throw new PersistenciaException("Error al acceder al archivo: " + e.getMessage());
    } finally {
        cerrarArchivo();
    }
}

    /**
     * Agrega un cliente - CON VERIFICACIÓN
     */
    public void agrega(Cliente cliente) throws PersistenciaException {
        try {
            // Verificar datos antes de guardar
            if (cliente.getNombre() == null || cliente.getNombre().trim().isEmpty()) {
                throw new PersistenciaException("El nombre del cliente no puede estar vacío");
            }
            
            if (cliente.getIdCliente() <= 0) {
                throw new PersistenciaException("ID de cliente debe ser mayor a 0");
            }
            
            archivo = new RandomAccessFile(nomArchivo, "rw");
            
            // Ir al final del archivo
            long posicion = archivo.length();
            archivo.seek(posicion);
            
            // Escribir el cliente
            escribeCliente(cliente);
            
            System.out.println("✅ Cliente guardado correctamente:");
            System.out.println("   🆔 ID: " + cliente.getIdCliente());
            System.out.println("   📛 Nombre: " + cliente.getNombre());
            System.out.println("   📞 Teléfono: " + cliente.getTelefono());
            System.out.println("   📧 Email: " + cliente.getEmail());
            System.out.println("   📍 Dirección: " + cliente.getDireccion());
            System.out.println("   📏 Nuevo tamaño archivo: " + archivo.length() + " bytes");
            
        } catch (IOException e) {
            throw new PersistenciaException("Error al agregar cliente: " + e.getMessage());
        } finally {
            cerrarArchivo();
        }
    }

    /**
     * Lista todos los clientes - FILTRANDO CORRUPTOS
     */
    public Vector lista() throws PersistenciaException {
        Vector<Cliente> listaValida = new Vector<>();
        
        try {
            archivo = new RandomAccessFile(nomArchivo, "r");
            
            long fileSize = archivo.length();
            System.out.println("📋 Listando clientes de archivo de " + fileSize + " bytes");
            
            int registrosTotales = 0;
            int registrosValidos = 0;
            int registrosCorruptos = 0;
            
            while (archivo.getFilePointer() < fileSize) {
                long posicion = archivo.getFilePointer();
                registrosTotales++;
                
                try {
                    Cliente cliente = leeCliente();
                    
                    // CRITERIOS PARA CONSIDERAR VÁLIDO:
                    if (cliente.getIdCliente() > 0 &&
                        !cliente.getNombre().isEmpty() &&
                        !cliente.getNombre().contains("�") &&
                        cliente.getNombre().matches(".*[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s].*")) {
                        
                        listaValida.add(cliente);
                        registrosValidos++;
                    } else {
                        registrosCorruptos++;
                        System.out.println("   ❌ Cliente corrupto en posición " + posicion + 
                                         ": ID=" + cliente.getIdCliente() + 
                                         ", Nombre='" + cliente.getNombre() + "'");
                    }
                    
                } catch (EOFException e) {
                    break;
                } catch (Exception e) {
                    registrosCorruptos++;
                    System.out.println("⚠️  Error leyendo registro #" + registrosTotales + 
                                     " en posición " + posicion + ": " + e.getMessage());
                    // Intentar saltar al siguiente registro
                    try {
                        archivo.seek(posicion + tamRegistro);
                    } catch (Exception ex) {
                        break;
                    }
                }
            }
            
            System.out.println("📊 RESUMEN LISTA CLIENTES:");
            System.out.println("   Registros procesados: " + registrosTotales);
            System.out.println("   Registros válidos: " + registrosValidos);
            System.out.println("   Registros corruptos: " + registrosCorruptos);
            System.out.println("   Clientes retornados: " + listaValida.size());
            
            return listaValida;
            
        } catch (FileNotFoundException e) {
            // Archivo no existe, retornar vector vacío
            System.out.println("📁 Archivo no existe, retornando lista vacía");
            return new Vector();
        } catch (IOException e) {
            throw new PersistenciaException("Error al listar clientes: " + e.getMessage());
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
            
            System.out.println("\n🧹 INICIANDO LIMPIEZA DE ARCHIVO CLIENTES CORRUPTO");
            System.out.println("   Archivo original: " + archivoOriginal.length() + " bytes");
            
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
                    // Leer registro
                    int id = rafOriginal.readInt();
                    
                    // Leer nombre (20 caracteres = 40 bytes)
                    StringBuilder nombreBuilder = new StringBuilder();
                    for (int i = 0; i < 20; i++) {
                        char c = rafOriginal.readChar();
                        nombreBuilder.append(c);
                    }
                    String nombre = nombreBuilder.toString().replace('\u0000', ' ').trim();
                    
                    // Leer teléfono (15 caracteres = 30 bytes)
                    StringBuilder telefonoBuilder = new StringBuilder();
                    for (int i = 0; i < 15; i++) {
                        char c = rafOriginal.readChar();
                        telefonoBuilder.append(c);
                    }
                    String telefono = telefonoBuilder.toString().replace('\u0000', ' ').trim();
                    
                    // Leer email (25 caracteres = 50 bytes)
                    StringBuilder emailBuilder = new StringBuilder();
                    for (int i = 0; i < 25; i++) {
                        char c = rafOriginal.readChar();
                        emailBuilder.append(c);
                    }
                    String email = emailBuilder.toString().replace('\u0000', ' ').trim();
                    
                    // Leer dirección (30 caracteres = 60 bytes)
                    StringBuilder direccionBuilder = new StringBuilder();
                    for (int i = 0; i < 30; i++) {
                        char c = rafOriginal.readChar();
                        direccionBuilder.append(c);
                    }
                    String direccion = direccionBuilder.toString().replace('\u0000', ' ').trim();
                    
                    // Verificar si es válido
                    boolean esValido = id > 0 && 
                                     !nombre.isEmpty() && 
                                     !nombre.contains("�") &&
                                     nombre.matches(".*[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s].*");
                    
                    if (esValido) {
                        // Escribir en archivo temporal
                        rafTemporal.writeInt(id);
                        
                        // Escribir nombre
                        for (int i = 0; i < 20; i++) {
                            char c = (i < nombre.length()) ? nombre.charAt(i) : ' ';
                            rafTemporal.writeChar(c);
                        }
                        
                        // Escribir teléfono
                        for (int i = 0; i < 15; i++) {
                            char c = (i < telefono.length()) ? telefono.charAt(i) : ' ';
                            rafTemporal.writeChar(c);
                        }
                        
                        // Escribir email
                        for (int i = 0; i < 25; i++) {
                            char c = (i < email.length()) ? email.charAt(i) : ' ';
                            rafTemporal.writeChar(c);
                        }
                        
                        // Escribir dirección
                        for (int i = 0; i < 30; i++) {
                            char c = (i < direccion.length()) ? direccion.charAt(i) : ' ';
                            rafTemporal.writeChar(c);
                        }
                        
                        registrosGuardados++;
                        System.out.println("   ✅ Guardado: " + nombre + " (ID: " + id + ")");
                    } else {
                        registrosDescartados++;
                        System.out.println("   ❌ Descartado en posición " + posicion + 
                                         ": ID=" + id + ", Nombre='" + nombre + "'");
                    }
                    
                } catch (EOFException e) {
                    break;
                } catch (Exception e) {
                    registrosDescartados++;
                    System.out.println("   ⚠️  Error en posición " + posicion + ", descartado");
                    // Saltar al siguiente registro
                    try {
                        rafOriginal.seek(posicion + tamRegistro);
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
            } else {
                System.out.println("❌ No se pudo reemplazar el archivo original");
            }
            
        } catch (Exception e) {
            throw new PersistenciaException("Error al limpiar archivo: " + e.getMessage());
        }
    }

    /**
     * Actualiza un cliente existente - CORREGIDO
     */
    public void actualiza(Cliente cliente) throws PersistenciaException {
        try {
            archivo = new RandomAccessFile(nomArchivo, "rw");
            
            while (archivo.getFilePointer() < archivo.length()) {
                long posicion = archivo.getFilePointer();
                try {
                    Cliente leido = leeCliente();
                    if (cliente.getIdCliente() == leido.getIdCliente()) {
                        archivo.seek(posicion);
                        escribeCliente(cliente);
                        System.out.println("✅ Cliente actualizado: " + cliente.getNombre());
                        return;
                    }
                } catch (EOFException e) {
                    break;
                } catch (Exception e) {
                    // Saltar registro corrupto
                    archivo.seek(posicion + tamRegistro);
                }
            }
            throw new PersistenciaException("El cliente no existe");
            
        } catch (IOException e) {
            throw new PersistenciaException("Error al actualizar cliente: " + e.getMessage());
        } finally {
            cerrarArchivo();
        }
    }

    /**
     * Elimina un cliente del archivo - CORREGIDO
     */
    public void elimina(Cliente cliente) throws PersistenciaException {
        try {
            archivo = new RandomAccessFile(nomArchivo, "rw");
            
            while (archivo.getFilePointer() < archivo.length()) {
                long posicion = archivo.getFilePointer();
                try {
                    Cliente leido = leeCliente();
                    if (cliente.getIdCliente() == leido.getIdCliente()) {
                        archivo.seek(posicion);
                        borraRegistro();
                        empaca();
                        System.out.println("✅ Cliente eliminado: ID " + cliente.getIdCliente());
                        return;
                    }
                } catch (EOFException e) {
                    break;
                } catch (Exception e) {
                    // Saltar registro corrupto
                    archivo.seek(posicion + tamRegistro);
                }
            }
            throw new PersistenciaException("El cliente no existe");
            
        } catch (IOException e) {
            throw new PersistenciaException("Error al eliminar cliente: " + e.getMessage());
        } finally {
            cerrarArchivo();
        }
    }
    
    /**
     * Métodos compatibles con ICrud (para mantener interfaz)
     */
    public void agregar(Cliente cliente) throws PersistenciaException {
        agrega(cliente);
    }
    
    public Cliente buscar(int id) throws PersistenciaException {
        Cliente clienteBuscar = new Cliente();
        clienteBuscar.setIdCliente(id);
        return obten(clienteBuscar);
    }
    
    public Cliente[] listar() throws PersistenciaException {
        Vector vector = lista();
        List<Cliente> lista = new ArrayList<>();
        for (Object obj : vector) {
            if (obj instanceof Cliente) {
                lista.add((Cliente) obj);
            }
        }
        return lista.toArray(new Cliente[0]);
    }
    
    /**
     * Verificar integridad del archivo
     */
    public void verificarIntegridad() {
        try {
            File archivo = new File(nomArchivo);
            if (!archivo.exists()) {
                System.out.println("📁 Archivo no existe: " + nomArchivo);
                return;
            }
            
            System.out.println("\n🔍 VERIFICANDO INTEGRIDAD DE " + nomArchivo);
            System.out.println("   Tamaño: " + archivo.length() + " bytes");
            System.out.println("   Registros esperados: " + (archivo.length() / tamRegistro));
            
            RandomAccessFile raf = new RandomAccessFile(archivo, "r");
            int registros = 0;
            
            while (raf.getFilePointer() < raf.length()) {
                long pos = raf.getFilePointer();
                try {
                    int id = raf.readInt();
                    
                    // Leer nombre
                    StringBuilder nombre = new StringBuilder();
                    for (int i = 0; i < 20; i++) {
                        char c = raf.readChar();
                        nombre.append(c);
                    }
                    String nombreStr = nombre.toString().replace('\u0000', ' ').trim();
                    
                    // Leer teléfono (saltar 30 bytes)
                    for (int i = 0; i < 15; i++) raf.readChar();
                    
                    // Leer email (saltar 50 bytes) 
                    for (int i = 0; i < 25; i++) raf.readChar();
                    
                    // Leer dirección (saltar 60 bytes)
                    for (int i = 0; i < 30; i++) raf.readChar();
                    
                    System.out.println(String.format("   Registro %2d: ID=%-4d Nombre='%-20s'", 
                        ++registros, id, nombreStr));
                    
                } catch (EOFException e) {
                    break;
                }
            }
            
            raf.close();
            System.out.println("✅ Verificación completada: " + registros + " registros leídos");
            
        } catch (Exception e) {
            System.out.println("❌ Error en verificación: " + e.getMessage());
        }
    }
}