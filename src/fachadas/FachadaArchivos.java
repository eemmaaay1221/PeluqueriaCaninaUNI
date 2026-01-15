package fachadas;

import interfaces.IFachada;
import persistencia.*;  // Clases de persistencia con archivos
import ObjetosPeluqueria.*;
import excepciones.FachadaException;
import excepciones.PersistenciaException;  // Importar la excepción específica
import java.io.EOFException;
import java.io.File;
import java.io.RandomAccessFile;
import java.util.Date;
import java.util.Vector;

/**
 * Fachada principal del sistema de peluquería CON PERSISTENCIA COMPLETA EN ARCHIVOS
 */
public class FachadaArchivos implements IFachada {

    // OBJETOS DE PERSISTENCIA EN ARCHIVOS (TODOS)
    private Clientes persistenciaClientes;
    private Mascotas persistenciaMascotas;
    private Empleados persistenciaEmpleados;
    private Servicios persistenciaServicios;
    private Citas persistenciaCitas;
    private Pagos persistenciaPagos;
    private Facturaciones persistenciaFacturaciones;
    private Usuarios persistenciaUsuarios;

    public FachadaArchivos() {
        // Inicializa TODA la persistencia EN ARCHIVOS
        this.persistenciaClientes = new Clientes("clientes.dat");
        this.persistenciaMascotas = new Mascotas("mascotas.dat");
        this.persistenciaEmpleados = new Empleados("empleados.dat");
        this.persistenciaServicios = new Servicios("servicios.dat");
        this.persistenciaCitas = new Citas("citas.dat");
        this.persistenciaPagos = new Pagos("pagos.dat");
        this.persistenciaFacturaciones = new Facturaciones("facturaciones.dat");
        this.persistenciaUsuarios = new Usuarios("usuarios.dat");
        

    }

    // ================== CLIENTES ==================
    @Override
public void registrarCliente(Cliente c) throws FachadaException {

    if (c == null) {
        throw new FachadaException("El cliente no puede ser nulo.");
    }

    validarDatosCliente(c.getNombre(), c.getTelefono(), c.getEmail());

    // 🔴 DESACTIVAMOS TEMPORALMENTE LA VALIDACIÓN DE DUPLICADOS
    /*
    if (existeClientePorId(c.getIdCliente())) {
        throw new FachadaException("Ya existe un cliente con el ID: " + c.getIdCliente());
    }
    */

    try {
        // ESTO SÍ CREA EL ARCHIVO SI NO EXISTE
        persistenciaClientes.agrega(c);
        System.out.println("✅ Cliente guardado en ARCHIVO (forzado): " + c.getNombre());

    } catch (PersistenciaException e) {
        throw new FachadaException("Error al guardar cliente: " + e.getMessage(), e);
    }
}

    /**
     * Verifica si ya existe un cliente con el mismo ID en archivo
     */
    private boolean existeClientePorId(int id) throws FachadaException {
        try {
            Cliente buscado = new Cliente();
            buscado.setIdCliente(id);
            Cliente encontrado = persistenciaClientes.obten(buscado);
            return encontrado != null;
        } catch (PersistenciaException e) {
            throw new FachadaException("Error al verificar cliente duplicado: " + e.getMessage(), e);
        }
    }

    //Validar teléfono y email//
    private void validarDatosCliente(String nombre, String telefono, String email) throws FachadaException {

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new FachadaException("El nombre no puede estar vacío.");
        }

        // Teléfono: exactamente 10 dígitos numéricos
        if (telefono == null || !telefono.matches("\\d{10}")) {
            throw new FachadaException("El teléfono debe tener exactamente 10 dígitos y solo números.");
        }

        // Correo: debe contener @
        if (email == null || !email.contains("@")) {
            throw new FachadaException("El correo electrónico debe contener '@'.");
        }
    }



    
    // ================== USUARIOS ==================

    /**
     * Registra un nuevo usuario en el archivo de usuarios.
     */
    public void registrarUsuario(Usuario usuario) throws FachadaException {
        if (usuario == null) {
            throw new FachadaException("El usuario no puede ser nulo.");
        }
        try {
            // Validar que no se repita el username
            Usuario existente = persistenciaUsuarios.obtenPorUsername(usuario.getUsername());
            if (existente != null) {
                throw new FachadaException("Ya existe un usuario con nombre: " + usuario.getUsername());
            }

            persistenciaUsuarios.agrega(usuario);
            System.out.println("✅ Usuario registrado en ARCHIVO: " + usuario.getUsername());
        } catch (PersistenciaException e) {
            throw new FachadaException("Error al registrar usuario: " + e.getMessage(), e);
        }
    }

    /**
     * Verifica si existe un usuario con el username indicado.
     */
    public boolean existeUsuario(String username) throws FachadaException {
        try {
            Usuario u = persistenciaUsuarios.obtenPorUsername(username);
            return u != null;
        } catch (PersistenciaException e) {
            throw new FachadaException("Error al verificar usuario: " + e.getMessage(), e);
        }
    }

    /**
     * Autentica un usuario usando username y password.
     * Retorna el objeto Usuario si las credenciales son correctas, o null en caso contrario.
     */
    public Usuario autenticarUsuario(String username, String password) throws FachadaException {
        if (username == null || password == null) {
            throw new FachadaException("Usuario y contraseña son requeridos.");
        }
        try {
            Usuario u = persistenciaUsuarios.obtenPorUsernameYPassword(username, password);
            if (u != null) {
                System.out.println("✅ Usuario autenticado: " + u.getUsername());
            } else {
                System.out.println("❌ Credenciales incorrectas para usuario: " + username);
            }
            return u;
        } catch (PersistenciaException e) {
            throw new FachadaException("Error al autenticar usuario: " + e.getMessage(), e);
        }
    }


// ================== MASCOTAS ==================
    @Override
    public void agregarMascotaACliente(Cliente c, Mascota m) throws FachadaException {

        if (c == null || m == null) {
            throw new FachadaException("Cliente y mascota no pueden ser nulos.");
        }

        try {

            boolean existe = false;

            for (Cliente cli : listarClientes()) {
                if (cli.getIdCliente() == c.getIdCliente()) {
                    existe = true;
                    break;
                }
            }

            if (!existe) {
                throw new FachadaException("No existe un cliente con ID: " + c.getIdCliente());
            }

            persistenciaMascotas.agrega(m);
            System.out.println("Mascota guardada en ARCHIVO: " + m.getNombre());

        } catch (PersistenciaException e) {
            throw new FachadaException("Error al guardar mascota: " + e.getMessage(), e);
        }
    }


    public void registrarMascota(Mascota mascota, int idCliente) throws FachadaException {

        if (mascota == null) {
            throw new FachadaException("La mascota no puede ser nula.");
        }

        try {

            boolean existe = false;

            for (Cliente cli : listarClientes()) {
                if (cli.getIdCliente() == idCliente) {
                    existe = true;
                    break;
                }
            }

            if (!existe) {
                throw new FachadaException("No existe un cliente con ID: " + idCliente);
            }

            persistenciaMascotas.agrega(mascota);
            System.out.println("Mascota guardada en ARCHIVO: " + mascota.getNombre());

        } catch (PersistenciaException e) {
            throw new FachadaException("Error al guardar mascota: " + e.getMessage(), e);
        }
    }


    // ================== EMPLEADOS ==================
    @Override
    public void registrarEmpleado(Empleado e) throws FachadaException {
        if (e == null) {
            throw new FachadaException("El empleado no puede ser nulo.");
        }
        
        try {
            // Guardar en ARCHIVO (empleados.dat)
            persistenciaEmpleados.agrega(e);
            System.out.println("✅ Empleado guardado en ARCHIVO: " + e.getNombre());
        } catch (PersistenciaException ex) {
            throw new FachadaException("Error al guardar empleado: " + ex.getMessage(), ex);
        }
    }

    // ================== SERVICIOS ==================
    @Override
    public void registrarServicio(Servicio s) throws FachadaException {
        if (s == null) {
            throw new FachadaException("El servicio no puede ser nulo.");
        }
        
        try {
            // Guardar en ARCHIVO (servicios.dat)
            persistenciaServicios.agrega(s);
            System.out.println("✅ Servicio guardado en ARCHIVO: " + s.getNombre());
        } catch (PersistenciaException e) {
            throw new FachadaException("Error al guardar servicio: " + e.getMessage(), e);
        }
    }

    // ================== CITAS ==================
    @Override
    public Cita crearCita(int id, Date fecha, String hora,
                          Mascota m, Empleado e, Servicio s) throws FachadaException {
        if (fecha == null || hora == null || m == null || e == null || s == null) {
            throw new FachadaException("Datos incompletos para crear la cita.");
        }
        
        // Crear cita
        Cita cita = new Cita();
        cita.setIdCita(id);
        cita.setFecha(fecha);
        cita.setHora(hora);
        cita.setMascota(m);
        cita.setEmpleado(e);
        cita.setServicio(s);
        cita.setEstado("PENDIENTE");
        
        try {
            // Guardar en ARCHIVO (citas.dat)
            persistenciaCitas.agrega(cita);
            System.out.println("✅ Cita guardada en ARCHIVO: ID " + cita.getIdCita());
        } catch (PersistenciaException ex) {
            throw new FachadaException("Error al guardar cita: " + ex.getMessage(), ex);
        }
        
        return cita;
    }
// ================== MÉTODOS PARA CITAS (INTERFAZ GRÁFICA) ==================

/**
 * Método para registrar cita desde interfaz gráfica
 */
public void registrarCita(Cita cita) throws FachadaException {
    if (cita == null) {
        throw new FachadaException("La cita no puede ser nula.");
    }
    
    try {
        // Verificar que existan los objetos relacionados
        if (cita.getMascota() == null || cita.getEmpleado() == null || cita.getServicio() == null) {
            throw new FachadaException("La cita debe tener mascota, empleado y servicio asignados.");
        }
        
        // Guardar en ARCHIVO (citas.dat)
        persistenciaCitas.agrega(cita);
        System.out.println("✅ Cita guardada en ARCHIVO: ID " + cita.getIdCita() + 
                          " - Mascota: " + cita.getMascota().getNombre() + 
                          " - Fecha: " + cita.getFecha());
    } catch (PersistenciaException e) {
        throw new FachadaException("Error al guardar cita: " + e.getMessage(), e);
    }
}
        @Override
        public void confirmarCita(Cita c) throws FachadaException {
            if (c == null) {
                throw new FachadaException("La cita no puede ser nula.");
            }

            // Cambiar estado en memoria
            c.confirmarCita();
            System.out.println("✅ Cita confirmada (en memoria): ID " + c.getIdCita());

            // TEMPORALMENTE: No actualizar archivo para evitar error
            // try {
            //     persistenciaCitas.actualiza(c);
            //     System.out.println("✅ Cita actualizada en ARCHIVO: ID " + c.getIdCita() + " - CONFIRMADA");
            // } catch (PersistenciaException e) {
            //     throw new FachadaException("Error al confirmar cita: " + e.getMessage(), e);
            // }
        }

        @Override
        public void cancelarCita(Cita c) throws FachadaException {
            if (c == null) {
                throw new FachadaException("La cita no puede ser nula.");
            }

            try {
                // Usa el método correcto
                c.cancelarCita();  // Esto cambia el estado a "CANCELADA"

                persistenciaCitas.actualiza(c);
                System.out.println("✅ Cita actualizada en ARCHIVO: ID " + c.getIdCita() + " - CANCELADA");
            } catch (PersistenciaException e) {
                throw new FachadaException("Error al cancelar cita: " + e.getMessage(), e);
            }
        }

        @Override
        public void completarCita(Cita c) throws FachadaException {
            if (c == null) {
                throw new FachadaException("La cita no puede ser nula.");
            }

            try {
                // Usa el método correcto
                c.completarCita();  // Esto cambia el estado a "COMPLETADA"

                persistenciaCitas.actualiza(c);
                System.out.println("✅ Cita actualizada en ARCHIVO: ID " + c.getIdCita() + " - COMPLETADA");
            } catch (PersistenciaException e) {
                throw new FachadaException("Error al completar cita: " + e.getMessage(), e);
            }
        }

    // ================== MÉTODOS ADICIONALES ==================
    
    /**
     * Buscar cliente por ID desde archivo
     */
    public Cliente buscarCliente(int id) throws FachadaException {
        try {
            Cliente clienteBuscar = new Cliente();
            clienteBuscar.setIdCliente(id);
            Cliente encontrado = persistenciaClientes.obten(clienteBuscar);
            if (encontrado != null) {
                System.out.println("✅ Cliente encontrado en ARCHIVO: " + encontrado.getNombre());
            } else {
                System.out.println("⚠️  Cliente no encontrado en ARCHIVO: ID " + id);
            }
            return encontrado;
        } catch (PersistenciaException e) {
            throw new FachadaException("Error al buscar cliente: " + e.getMessage(), e);
        }
    }
    
    /**
     * Buscar mascota por ID desde archivo
     */
    public Mascota buscarMascota(int id) throws FachadaException {
        try {
            Mascota mascotaBuscar = new Mascota();
            mascotaBuscar.setIdMascota(id);
            Mascota encontrada = persistenciaMascotas.obten(mascotaBuscar);
            if (encontrada != null) {
                System.out.println("✅ Mascota encontrada en ARCHIVO: " + encontrada.getNombre());
            }
            return encontrada;
        } catch (PersistenciaException e) {
            throw new FachadaException("Error al buscar mascota: " + e.getMessage(), e);
        }
    }
    
    /**
     * Buscar empleado por ID desde archivo
     */
    public Empleado buscarEmpleado(int id) throws FachadaException {
        try {
            Empleado empleadoBuscar = new Empleado();
            empleadoBuscar.setIdEmpleado(id);
            Empleado encontrado = persistenciaEmpleados.obten(empleadoBuscar);
            if (encontrado != null) {
                System.out.println("✅ Empleado encontrado en ARCHIVO: " + encontrado.getNombre());
            }
            return encontrado;
        } catch (PersistenciaException e) {
            throw new FachadaException("Error al buscar empleado: " + e.getMessage(), e);
        }
    }
    
    /**
     * Listar todos los clientes desde archivo
     */
    public Vector<Cliente> listarClientes() throws FachadaException {
        try {
            Vector lista = persistenciaClientes.lista();
            System.out.println("✅ Listando " + lista.size() + " clientes desde ARCHIVO");
            return lista;
        } catch (PersistenciaException e) {
            throw new FachadaException("Error al listar clientes: " + e.getMessage(), e);
        }
    }
    


    /**
     * Actualiza un cliente en archivo (para operaciones de modificación en la interfaz).
     */
    public void actualizarCliente(Cliente cliente) throws FachadaException {
        if (cliente == null) {
            throw new FachadaException("El cliente no puede ser nulo.");
        }
        try {
            persistenciaClientes.actualiza(cliente);
            System.out.println("✅ Cliente actualizado en ARCHIVO: ID " + cliente.getIdCliente());
        } catch (PersistenciaException e) {
            throw new FachadaException("Error al actualizar cliente: " + e.getMessage(), e);
        }
    }

    /**
     * Elimina un cliente en archivo por ID.
     */
    public void eliminarCliente(int idCliente) throws FachadaException {
        try {
            Cliente c = new Cliente();
            c.setIdCliente(idCliente);
            persistenciaClientes.elimina(c);
            System.out.println("✅ Cliente eliminado de ARCHIVO: ID " + idCliente);
        } catch (PersistenciaException e) {
            throw new FachadaException("Error al eliminar cliente: " + e.getMessage(), e);
        }
    }

    /**
     * Listar todas las mascotas desde archivo
     */
    public Vector<Mascota> listarMascotas() throws FachadaException {
        try {
            Vector lista = persistenciaMascotas.lista();
            System.out.println("✅ Listando " + lista.size() + " mascotas desde ARCHIVO");
            return lista;
        } catch (PersistenciaException e) {
            throw new FachadaException("Error al listar mascotas: " + e.getMessage(), e);
        }
    }
    


    /**
     * Actualiza una mascota en archivo (para operaciones de modificación en la interfaz).
     */
    public void actualizarMascota(Mascota mascota) throws FachadaException {
        if (mascota == null) {
            throw new FachadaException("La mascota no puede ser nula.");
        }
        try {
            persistenciaMascotas.actualiza(mascota);
            System.out.println("✅ Mascota actualizada en ARCHIVO: ID " + mascota.getIdMascota());
        } catch (PersistenciaException e) {
            throw new FachadaException("Error al actualizar mascota: " + e.getMessage(), e);
        }
    }

    /**
     * Elimina una mascota en archivo por ID.
     */
    public void eliminarMascota(int idMascota) throws FachadaException {
        try {
            Mascota msc = new Mascota();
            msc.setIdMascota(idMascota);
            persistenciaMascotas.elimina(msc);
            System.out.println("✅ Mascota eliminada de ARCHIVO: ID " + idMascota);
        } catch (PersistenciaException e) {
            throw new FachadaException("Error al eliminar mascota: " + e.getMessage(), e);
        }
    }

    /**
     * Listar todos los empleados desde archivo
     */
    public Vector<Empleado> listarEmpleados() throws FachadaException {
        try {
            Vector lista = persistenciaEmpleados.lista();
            System.out.println("✅ Listando " + lista.size() + " empleados desde ARCHIVO");
            return lista;
        } catch (PersistenciaException e) {
            throw new FachadaException("Error al listar empleados: " + e.getMessage(), e);
        }
    }
    
    /**
     * Método para guardar facturación en archivo
     */
    public void guardarFacturacion(Facturacion factura) throws FachadaException {
        try {
            persistenciaFacturaciones.agrega(factura);
            System.out.println("✅ Facturación guardada en ARCHIVO: ID " + factura.getIdFactura());
        } catch (PersistenciaException e) {
            throw new FachadaException("Error al guardar facturación: " + e.getMessage(), e);
        }
    }
    
    /**
     * Método para guardar pago en archivo
     */
    public void guardarPago(Pago pago) throws FachadaException {
        try {
            persistenciaPagos.agrega(pago);
            System.out.println("✅ Pago guardado en ARCHIVO: ID " + pago.getIdPago());
        } catch (PersistenciaException e) {
            throw new FachadaException("Error al guardar pago: " + e.getMessage(), e);
        }
    }
    
    /**
     * Verificar archivos creados
     */
    public void verificarArchivos() throws FachadaException {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("VERIFICACIÓN COMPLETA DE ARCHIVOS");
        System.out.println("=".repeat(70));
        
        String[] archivos = {
            "clientes.dat", "mascotas.dat", "empleados.dat", 
            "servicios.dat", "citas.dat", "pagos.dat", "facturaciones.dat", "usuarios.dat"
        };
        
        int creados = 0;
        for (String archivo : archivos) {
            java.io.File f = new java.io.File(archivo);
            if (f.exists() && f.length() > 0) {
                System.out.println(" " + archivo + " - " + f.length() + " bytes");
                creados++;
            } else if (f.exists()) {
                System.out.println(" " + archivo + " - EXISTE pero VACÍO (0 bytes)");
            } else {
                System.out.println(" " + archivo + " - NO existe");
            }
        }
        
        System.out.println("\nRESUMEN: " + creados + "/7 archivos creados correctamente");
        if (creados == 7) {
            System.out.println(" ¡PERSISTENCIA EN ARCHIVOS FUNCIONANDO AL 100%!");
        }
    }
    
    
    public void diagnosticoCompletoMascotas() {
    System.out.println("\n" + "=".repeat(70));
    System.out.println("🔍 DIAGNÓSTICO COMPLETO - SISTEMA DE MASCOTAS");
    System.out.println("=".repeat(70));
    
    try {
        // 1. Verificar archivo físico
        File archivo = new File("mascotas.dat");
        System.out.println("1. 📂 ARCHIVO FÍSICO 'mascotas.dat':");
        System.out.println("   📍 Ruta completa: " + archivo.getAbsolutePath());
        System.out.println("   ✅ Existe: " + archivo.exists());
        System.out.println("   📏 Tamaño: " + archivo.length() + " bytes");
        System.out.println("   📊 Registros estimados: " + (archivo.length() / 64) + " (64 bytes por registro)");
        
        if (!archivo.exists()) {
            System.out.println("   ❌ PROBLEMA: El archivo NO EXISTE físicamente");
            return;
        }
        
        if (archivo.length() == 0) {
            System.out.println("   ⚠️  ADVERTENCIA: Archivo existe pero está VACÍO (0 bytes)");
            return;
        }
        
        // 2. Leer directamente con RandomAccessFile
        System.out.println("\n2. 🔎 LEYENDO DIRECTAMENTE CON RandomAccessFile:");
        RandomAccessFile raf = new RandomAccessFile(archivo, "r");
        int registrosEncontrados = 0;
        long posicion = 0;
        
        while (posicion < raf.length()) {
            try {
                raf.seek(posicion);
                
                int id = raf.readInt();
                byte[] nombreBytes = new byte[30];
                raf.read(nombreBytes);
                String nombre = new String(nombreBytes, "UTF-8").trim();
                int edad = raf.readInt();
                float peso = raf.readFloat();
                byte[] colorBytes = new byte[20];
                raf.read(colorBytes);
                String color = new String(colorBytes, "UTF-8").trim();
                
                System.out.println("   🐕 Registro #" + (++registrosEncontrados) + " (posición " + posicion + "):");
                System.out.println("     🆔 ID: " + id);
                System.out.println("     📛 Nombre: \"" + nombre + "\"");
                System.out.println("     🎨 Color: \"" + color + "\"");
                System.out.println("     📅 Edad: " + edad);
                System.out.println("     ⚖️  Peso: " + peso + " kg");
                
                posicion += 64; // Tamaño de registro
                
            } catch (EOFException e) {
                break;
            } catch (Exception e) {
                System.out.println("   ❌ Error leyendo registro en posición " + posicion + ": " + e.getMessage());
                break;
            }
        }
        raf.close();
        System.out.println("   ✅ Total registros encontrados: " + registrosEncontrados);
        
        // 3. Usar el método lista() de persistencia
        System.out.println("\n3. 📋 USANDO persistenciaMascotas.lista():");
        try {
            Vector<Mascota> lista = persistenciaMascotas.lista();
            System.out.println("   🔢 Mascotas retornadas por lista(): " + lista.size());
            
            if (!lista.isEmpty()) {
                for (int i = 0; i < Math.min(lista.size(), 5); i++) {
                    Mascota m = lista.get(i);
                    System.out.println("   🐾 Mascota " + (i+1) + ":");
                    System.out.println("     🆔 ID: " + m.getIdMascota());
                    System.out.println("     📛 Nombre: " + m.getNombre());
                    System.out.println("     🎨 Color: " + m.getColor());
                }
            } else {
                System.out.println("   ⚠️  lista() retornó Vector VACÍO");
            }
        } catch (Exception e) {
            System.out.println("   ❌ Error en lista(): " + e.getMessage());
        }
        
        // 4. Verificar el método listarMascotas() de la fachada
        System.out.println("\n4. 🏢 USANDO fachada.listarMascotas():");
        try {
            Vector<Mascota> mascotasFachada = this.listarMascotas();
            System.out.println("   🔢 Mascotas retornadas por fachada: " + mascotasFachada.size());
        } catch (Exception e) {
            System.out.println("   ❌ Error en listarMascotas(): " + e.getMessage());
        }
        
    } catch (Exception e) {
        System.out.println("❌ ERROR EN DIAGNÓSTICO: " + e.getMessage());
        e.printStackTrace();
    }
    
    System.out.println("=".repeat(70));
}
    
    /**
 * Listar todas las citas desde archivo
 */
public Vector<Cita> listarCitas() throws FachadaException {
    try {
        Vector lista = persistenciaCitas.lista();
        System.out.println("✅ Listando " + lista.size() + " citas desde ARCHIVO");
        return lista;
    } catch (PersistenciaException e) {
        throw new FachadaException("Error al listar citas: " + e.getMessage(), e);
    }
}
// ================== MÉTODOS PARA INTERFAZ GRÁFICA ==================

/**
 * Método simplificado para guardar cliente (para GUI)
 */
public void guardarCliente(int id, String cedula, String nombre, String telefono, String email, String direccion) throws FachadaException {

    validarDatosCliente(nombre, telefono, email);

    if (existeClientePorId(id)) {
        throw new FachadaException("No se puede guardar. Ya existe un cliente con ID: " + id);
    }

    Cliente cliente = new Cliente();
    cliente.setIdCliente(id);
    cliente.setCedula(cedula); 
    cliente.setNombre(nombre);
    cliente.setTelefono(telefono);
    cliente.setEmail(email);
    cliente.setDireccion(direccion);

    this.registrarCliente(cliente);
}



/**
 * Método simplificado para guardar mascota (para GUI)
 */
public void guardarMascota(int id, String nombre, int edad, float peso, String color, int idCliente) throws FachadaException {

    Mascota mascota = new Mascota();
    mascota.setIdMascota(id);
    mascota.setNombre(nombre);
    mascota.setEdad(edad);
    mascota.setPeso(peso);
    mascota.setColor(color);

    this.registrarMascota(mascota, idCliente);
}


/**
 * Método para listar servicios (si no existe)
 */
public Vector<Servicio> listarServicios() throws FachadaException {
    try {
        Vector lista = persistenciaServicios.lista();
        System.out.println("✅ Listando " + lista.size() + " servicios desde ARCHIVO");
        return lista;
    } catch (PersistenciaException e) {
        throw new FachadaException("Error al listar servicios: " + e.getMessage(), e);
    }
}



/**
 * Actualiza un servicio en archivo (para operaciones de modificación en la interfaz).
 */
public void actualizarServicio(Servicio servicio) throws FachadaException {
    if (servicio == null) {
        throw new FachadaException("El servicio no puede ser nulo.");
    }
    try {
        persistenciaServicios.actualiza(servicio);
        System.out.println("✅ Servicio actualizado en ARCHIVO: ID " + servicio.getIdServicio());
    } catch (PersistenciaException e) {
        throw new FachadaException("Error al actualizar servicio: " + e.getMessage(), e);
    }
}

/**
 * Elimina un servicio en archivo por ID.
 */
public void eliminarServicio(int idServicio) throws FachadaException {
    try {
        Servicio s = new Servicio();
        s.setIdServicio(idServicio);
        persistenciaServicios.elimina(s);
        System.out.println("✅ Servicio eliminado de ARCHIVO: ID " + idServicio);
    } catch (PersistenciaException e) {
        throw new FachadaException("Error al eliminar servicio: " + e.getMessage(), e);
    }
}

/**
 * Método para diagnóstico de clientes
 */
public void diagnosticoClientes() {
    System.out.println("\n" + "=".repeat(60));
    System.out.println("🔍 DIAGNÓSTICO DE CLIENTES");
    System.out.println("=".repeat(60));
    
    try {
        // 1. Verificar archivo físico
        File archivo = new File("clientes.dat");
        System.out.println("📂 Archivo clientes.dat:");
        System.out.println("   Existe: " + archivo.exists());
        System.out.println("   Tamaño: " + archivo.length() + " bytes");
        
        if (archivo.exists() && archivo.length() > 0) {
            // 2. Leer con RandomAccessFile
            RandomAccessFile raf = new RandomAccessFile(archivo, "r");
            System.out.println("\n🔍 Leyendo registros:");
            
            int tamRegistro = 184; // Tamaño de registro de cliente
            int registros = (int) (archivo.length() / tamRegistro);
            
            for (int i = 0; i < Math.min(registros, 5); i++) {
                raf.seek(i * tamRegistro);
                int id = raf.readInt();
                
                StringBuilder nombre = new StringBuilder();
                for (int j = 0; j < 20; j++) {
                    nombre.append(raf.readChar());
                }
                
                System.out.println("   [" + (i+1) + "] ID: " + id + ", Nombre: '" + nombre.toString().trim() + "'");
            }
            raf.close();
        }
        
        // 3. Usar listarClientes()
        System.out.println("\n📋 Usando listarClientes():");
        Vector<Cliente> clientes = this.listarClientes();
        System.out.println("   Clientes encontrados: " + clientes.size());
        
    } catch (Exception e) {
        System.out.println("❌ Error en diagnóstico: " + e.getMessage());
    }
    
    System.out.println("=".repeat(60));
}


public void verificarArchivoMascotas() {
    try {
        // Acceder a la persistencia de mascotas
        java.lang.reflect.Field campo = this.getClass()
            .getDeclaredField("mascotasPersistencia");
        campo.setAccessible(true);
        persistencia.Mascotas persistencia = (persistencia.Mascotas) campo.get(this);
        
        persistencia.verificarEstadoArchivo();
        persistencia.diagnosticarArchivo();
    } catch (Exception e) {
        System.out.println("❌ Error verificando archivo mascotas: " + e.getMessage());
    }
}
// ================== MÉTODOS ADICIONALES PARA INTERFAZ ==================

/**
 * Método para obtener mascotas de un cliente
 */
public Vector<Mascota> obtenerMascotasDeCliente(int idCliente) throws FachadaException {
    try {
        Vector<Mascota> todasMascotas = listarMascotas();
        Vector<Mascota> mascotasCliente = new Vector<>();
        
        for (Mascota mascota : todasMascotas) {
            if (mascota.getIdCliente() == idCliente) {
                mascotasCliente.add(mascota);
            }
        }
        
        return mascotasCliente;
    } catch (Exception e) {
        throw new FachadaException("Error al obtener mascotas del cliente: " + e.getMessage(), e);
    }
}

/**
 * Método para buscar cita por ID
 */
public Cita buscarCita(int id) throws FachadaException {
    try {
        Cita citaBuscar = new Cita();
        citaBuscar.setIdCita(id);
        Cita encontrada = persistenciaCitas.obten(citaBuscar);
        if (encontrada != null) {
            System.out.println("✅ Cita encontrada en ARCHIVO: ID " + encontrada.getIdCita());
        }
        return encontrada;
    } catch (PersistenciaException e) {
        throw new FachadaException("Error al buscar cita: " + e.getMessage(), e);
    }
}
/**
 * Método para eliminar una cita (eliminación lógica - marca como CANCELADA)
 */
public void eliminarCita(int idCita) throws FachadaException {
    try {
        // Buscar la cita
        Cita citaBuscar = new Cita();
        citaBuscar.setIdCita(idCita);
        Cita cita = persistenciaCitas.obten(citaBuscar);
        
        if (cita == null) {
            throw new FachadaException("No existe una cita con ID: " + idCita);
        }
        
        // Verificar si ya está cancelada
        if ("CANCELADA".equalsIgnoreCase(cita.getEstado())) {
            System.out.println("ℹ️  La cita ya está cancelada: ID " + idCita);
            return;
        }
        
        // Eliminación lógica: cambiar estado a CANCELADA
        cita.cancelarCita(); // Esto cambia el estado a "CANCELADA"
        
        // Agregar observación
        String observacionActual = cita.getObservacion() != null ? cita.getObservacion() : "";
        cita.setObservacion(observacionActual + "\n[CITA ELIMINADA - " + new java.util.Date() + "]");
        
        // Actualizar en archivo
        persistenciaCitas.actualiza(cita);
        
        System.out.println("✅ Cita marcada como CANCELADA (eliminación lógica): ID " + idCita);
        
    } catch (PersistenciaException e) {
        throw new FachadaException("Error al eliminar cita: " + e.getMessage(), e);
    }
}
/**
 * Método para actualizar una cita existente (para interfaz gráfica)
 */
public void actualizarCita(Cita cita) throws FachadaException {
    if (cita == null) {
        throw new FachadaException("La cita no puede ser nula.");
    }
    
    try {
        persistenciaCitas.actualiza(cita);
        System.out.println("✅ Cita actualizada en ARCHIVO: ID " + cita.getIdCita());
    } catch (PersistenciaException e) {
        throw new FachadaException("Error al actualizar cita: " + e.getMessage(), e);
    }
}
}