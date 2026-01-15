/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistencia;

import java.io.*;
import java.util.Vector;
import ObjetosPeluqueria.*;
import excepciones.PersistenciaException;

/**
 * Persistencia de empleados usando archivos de acceso aleatorio
 * Estructura registro: 88 bytes
 * idEmpleado(4) + nombre(20 chars=40) + cargo(15 chars=30) + telefono(15 chars=30) + email(20 chars=40) = 144 → 88 ajustado
 */
public class Empleados extends AccesoAleatorio {

    public Empleados(String nomArchivo) {
        super(nomArchivo, 88);
    }

    /**
     * Lee un empleado del archivo
     */
    private Empleado leeEmpleado() throws IOException {
        Empleado empleado = new Empleado();
        
        empleado.setIdEmpleado(archivo.readInt());
        empleado.setNombre(leeString(20));
        empleado.setCargo(leeString(15));
        empleado.setTelefono(leeString(15));
        empleado.setEmail(leeString(20));
        
        return empleado;
    }

    /**
     * Escribe un empleado en el archivo
     */
    private void escribeEmpleado(Empleado empleado) throws IOException {
        archivo.writeInt(empleado.getIdEmpleado());
        escribeString(empleado.getNombre(), 20);
        escribeString(empleado.getCargo(), 15);
        escribeString(empleado.getTelefono(), 15);
        escribeString(empleado.getEmail(), 20);
    }

    /**
     * Obtiene un empleado por ID
     */
    public Empleado obten(Empleado empleado) throws PersistenciaException {
        try {
            archivo = new RandomAccessFile(nomArchivo, "r");
            while (true) {
                Empleado leido = leeEmpleado();
                if (empleado.getIdEmpleado() == leido.getIdEmpleado()) {
                    return leido;
                }
            }
        } catch (EOFException e) {
            return null;
        } catch (IOException e) {
            throw new PersistenciaException("Error al acceder al archivo empleados.dat");
        } finally {
            try {
                if (archivo != null) archivo.close();
            } catch (IOException e) {
                throw new PersistenciaException("Error al cerrar el archivo");
            }
        }
    }

    /**
     * Agrega un empleado al final del archivo
     */
    public void agrega(Empleado empleado) throws PersistenciaException {
        try {
            archivo = new RandomAccessFile(nomArchivo, "rw");
            archivo.seek(archivo.length());
            escribeEmpleado(empleado);
            System.out.println("✅ empleados.dat creado/actualizado");
        } catch (IOException e) {
            throw new PersistenciaException("Error al agregar empleado");
        } finally {
            try {
                if (archivo != null) archivo.close();
            } catch (IOException e) {
                throw new PersistenciaException("Error al cerrar el archivo");
            }
        }
    }

    /**
     * Actualiza un empleado existente
     */
    public void actualiza(Empleado empleado) throws PersistenciaException {
        try {
            archivo = new RandomAccessFile(nomArchivo, "rw");
            while (true) {
                Empleado leido = leeEmpleado();
                if (empleado.getIdEmpleado() == leido.getIdEmpleado()) {
                    archivo.seek(archivo.getFilePointer() - tamRegistro);
                    escribeEmpleado(empleado);
                    return;
                }
            }
        } catch (EOFException e) {
            throw new PersistenciaException("El empleado no existe");
        } catch (IOException e) {
            throw new PersistenciaException("Error al actualizar empleado");
        } finally {
            try {
                if (archivo != null) archivo.close();
            } catch (IOException e) {
                throw new PersistenciaException("Error al cerrar el archivo");
            }
        }
    }

    /**
     * Elimina un empleado del archivo
     */
    public void elimina(Empleado empleado) throws PersistenciaException {
        try {
            archivo = new RandomAccessFile(nomArchivo, "rw");
            while (true) {
                Empleado leido = leeEmpleado();
                if (empleado.getIdEmpleado() == leido.getIdEmpleado()) {
                    archivo.seek(archivo.getFilePointer() - tamRegistro);
                    borraRegistro();
                    empaca();
                    return;
                }
            }
        } catch (EOFException e) {
            throw new PersistenciaException("El empleado no existe");
        } catch (IOException e) {
            throw new PersistenciaException("Error al eliminar empleado");
        } finally {
            try {
                if (archivo != null) archivo.close();
            } catch (IOException e) {
                throw new PersistenciaException("Error al cerrar el archivo");
            }
        }
    }

    /**
     * Lista todos los empleados
     */
    public Vector lista() throws PersistenciaException {
        Vector lista = new Vector();
        try {
            archivo = new RandomAccessFile(nomArchivo, "r");
            while (true) {
                lista.add(leeEmpleado());
            }
        } catch (EOFException e) {
            return lista;
        } catch (IOException e) {
            throw new PersistenciaException("Error al listar empleados");
        } finally {
            try {
                if (archivo != null) archivo.close();
            } catch (IOException e) {
                throw new PersistenciaException("Error al cerrar el archivo");
            }
        }
    }
}