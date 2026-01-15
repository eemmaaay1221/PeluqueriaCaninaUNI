/*
 * Persistencia de usuarios en archivo binario de acceso aleatorio.
 */
package persistencia;

import java.io.EOFException;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Vector;
import ObjetosPeluqueria.Usuario;
import excepciones.PersistenciaException;

/**
 * Maneja la persistencia de objetos Usuario usando RandomAccessFile.
 * 
 * Estructura de registro (bytes):
 *   idUsuario : int         -> 4 bytes
 *   username  : 20 chars    -> 40 bytes
 *   password  : 20 chars    -> 40 bytes
 *   rol       : 15 chars    -> 30 bytes
 *   -----------------------------------
 *   TOTAL                     114 bytes
 */
public class Usuarios extends AccesoAleatorio {

    public Usuarios(String nomArchivo) {
        super(nomArchivo, 114);
    }

    /** Lee un usuario desde la posición actual del archivo */
    private Usuario leeUsuario() throws IOException {
        Usuario u = new Usuario();

        // ID
        int id = archivo.readInt();
        u.setId(id);

        // Cadenas almacenadas como tamaño fijo de caracteres
        String username = leeString(20);
        String password = leeString(20);
        String rol      = leeString(15);

        u.setUsername(username);
        u.setPassword(password);
        u.setRol(rol);

        return u;
    }

    /** Escribe un usuario en la posición actual del archivo */
    private void escribeUsuario(Usuario u) throws IOException {
        // ID
        archivo.writeInt(u.getId());

        // Username
        String username = u.getUsername();
        if (username == null) {
            username = "";
        }
        if (username.length() > 20) {
            username = username.substring(0, 20);
        }
        escribeString(username, 20);

        // Password
        String password = u.getPassword();
        if (password == null) {
            password = "";
        }
        if (password.length() > 20) {
            password = password.substring(0, 20);
        }
        escribeString(password, 20);

        // Rol
        String rol = u.getRol();
        if (rol == null) {
            rol = "";
        }
        if (rol.length() > 15) {
            rol = rol.substring(0, 15);
        }
        escribeString(rol, 15);
    }

    /** Agrega un nuevo usuario al final del archivo */
    public void agrega(Usuario u) throws PersistenciaException {
        try {
            archivo = new RandomAccessFile(nomArchivo, "rw");
            archivo.seek(archivo.length());
            escribeUsuario(u);

            System.out.println("✅ Usuario guardado en ARCHIVO: " + u.getUsername());
            System.out.println("   🆔 ID: " + u.getId());
            System.out.println("   📏 Nuevo tamaño archivo usuarios.dat: " + archivo.length() + " bytes");

        } catch (IOException e) {
            throw new PersistenciaException("Error al agregar usuario: " + e.getMessage(), e);
        } finally {
            cerrarArchivo();
        }
    }

    /** Lista todos los usuarios almacenados en el archivo */
    public Vector<Usuario> lista() throws PersistenciaException {
        Vector<Usuario> usuarios = new Vector<>();

        try {
            File file = new File(nomArchivo);
            if (!file.exists() || file.length() == 0) {
                System.out.println("📭 Archivo '" + nomArchivo + "' no existe o está vacío");
                return usuarios;
            }

            archivo = new RandomAccessFile(nomArchivo, "r");
            while (true) {
                try {
                    Usuario u = leeUsuario();
                    usuarios.add(u);
                } catch (EOFException e) {
                    break;
                }
            }

            System.out.println("✅ " + usuarios.size() + " usuarios leídos de ARCHIVO");

        } catch (IOException e) {
            throw new PersistenciaException("Error al listar usuarios: " + e.getMessage(), e);
        } finally {
            cerrarArchivo();
        }

        return usuarios;
    }

    /** Obtiene un usuario por su username, o null si no existe */
    public Usuario obtenPorUsername(String usernameBuscar) throws PersistenciaException {
        if (usernameBuscar == null) {
            return null;
        }

        try {
            File file = new File(nomArchivo);
            if (!file.exists() || file.length() == 0) {
                return null;
            }

            archivo = new RandomAccessFile(nomArchivo, "r");
            while (true) {
                try {
                    Usuario u = leeUsuario();
                    if (u.getUsername() != null &&
                        u.getUsername().equals(usernameBuscar)) {
                        return u;
                    }
                } catch (EOFException e) {
                    break;
                }
            }

            return null;

        } catch (IOException e) {
            throw new PersistenciaException("Error al buscar usuario: " + e.getMessage(), e);
        } finally {
            cerrarArchivo();
        }
    }

    /** Obtiene un usuario por username y password (para login) */
    public Usuario obtenPorUsernameYPassword(String usernameBuscar, String passwordBuscar)
            throws PersistenciaException {

        if (usernameBuscar == null || passwordBuscar == null) {
            return null;
        }

        try {
            File file = new File(nomArchivo);
            if (!file.exists() || file.length() == 0) {
                return null;
            }

            archivo = new RandomAccessFile(nomArchivo, "r");
            while (true) {
                try {
                    Usuario u = leeUsuario();
                    if (u.getUsername() != null &&
                        u.getPassword() != null &&
                        u.getUsername().equals(usernameBuscar) &&
                        u.getPassword().equals(passwordBuscar)) {
                        return u;
                    }
                } catch (EOFException e) {
                    break;
                }
            }

            return null;

        } catch (IOException e) {
            throw new PersistenciaException("Error al autenticar usuario: " + e.getMessage(), e);
        } finally {
            cerrarArchivo();
        }
    }


    /**
     * Cierra de forma segura el archivo de usuarios.
     */
    private void cerrarArchivo() {
        try {
            if (archivo != null) {
                archivo.close();
                archivo = null;
            }
        } catch (IOException e) {
            System.out.println("⚠️  Error al cerrar archivo de usuarios: " + e.getMessage());
        }
    }

}
