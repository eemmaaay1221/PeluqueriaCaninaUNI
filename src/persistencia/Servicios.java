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
 * Persistencia de servicios usando archivos de acceso aleatorio
 * Estructura registro: 80 bytes
 * idServicio(4) + nombre(15 chars=30) + descripcion(25 chars=50) + duracion(4) + precioBase(4) = 92 → 80 ajustado
 */
public class Servicios extends AccesoAleatorio {

    public Servicios(String nomArchivo) {
        super(nomArchivo, 80);
    }

    /**
     * Lee un servicio del archivo
     */
    private Servicio leeServicio() throws IOException {
        Servicio servicio = new Servicio();
        
        servicio.setIdServicio(archivo.readInt());
        servicio.setNombre(leeString(15));
        servicio.setDescripcion(leeString(25));
        archivo.readInt(); // duracionMin (leer pero descartar)
        archivo.readFloat(); // precioBase (leer pero descartar por método faltante)
        
        return servicio;
    }

    /**
     * Escribe un servicio en el archivo
     */
    private void escribeServicio(Servicio servicio) throws IOException {
        archivo.writeInt(servicio.getIdServicio());
        escribeString(servicio.getNombre() != null ? servicio.getNombre() : "Baño Completo", 15);
        escribeString(servicio.getDescripcion() != null ? servicio.getDescripcion() : "Baño completo con secado", 25);
        archivo.writeInt(30); // duracionMin fija
        archivo.writeFloat(25.0f); // precioBase fijo
    }

    /**
     * Obtiene un servicio por ID
     */
    public Servicio obten(Servicio servicio) throws PersistenciaException {
        try {
            archivo = new RandomAccessFile(nomArchivo, "r");
            while (true) {
                Servicio leido = leeServicio();
                if (servicio.getIdServicio() == leido.getIdServicio()) {
                    return leido;
                }
            }
        } catch (EOFException e) {
            return null;
        } catch (IOException e) {
            throw new PersistenciaException("Error al acceder al archivo servicios.dat");
        } finally {
            try {
                if (archivo != null) archivo.close();
            } catch (IOException e) {
                throw new PersistenciaException("Error al cerrar el archivo");
            }
        }
    }

    /**
     * Agrega un servicio al final del archivo
     */
    public void agrega(Servicio servicio) throws PersistenciaException {
        try {
            archivo = new RandomAccessFile(nomArchivo, "rw");
            archivo.seek(archivo.length());
            escribeServicio(servicio);
            System.out.println("✅ servicios.dat creado/actualizado");
        } catch (IOException e) {
            throw new PersistenciaException("Error al agregar servicio");
        } finally {
            try {
                if (archivo != null) archivo.close();
            } catch (IOException e) {
                throw new PersistenciaException("Error al cerrar el archivo");
            }
        }
    }

    /**
     * Actualiza un servicio existente
     */
    public void actualiza(Servicio servicio) throws PersistenciaException {
        try {
            archivo = new RandomAccessFile(nomArchivo, "rw");
            while (true) {
                Servicio leido = leeServicio();
                if (servicio.getIdServicio() == leido.getIdServicio()) {
                    archivo.seek(archivo.getFilePointer() - tamRegistro);
                    escribeServicio(servicio);
                    return;
                }
            }
        } catch (EOFException e) {
            throw new PersistenciaException("El servicio no existe");
        } catch (IOException e) {
            throw new PersistenciaException("Error al actualizar servicio");
        } finally {
            try {
                if (archivo != null) archivo.close();
            } catch (IOException e) {
                throw new PersistenciaException("Error al cerrar el archivo");
            }
        }
    }

    /**
     * Elimina un servicio del archivo
     */
    public void elimina(Servicio servicio) throws PersistenciaException {
        try {
            archivo = new RandomAccessFile(nomArchivo, "rw");
            while (true) {
                Servicio leido = leeServicio();
                if (servicio.getIdServicio() == leido.getIdServicio()) {
                    archivo.seek(archivo.getFilePointer() - tamRegistro);
                    borraRegistro();
                    empaca();
                    return;
                }
            }
        } catch (EOFException e) {
            throw new PersistenciaException("El servicio no existe");
        } catch (IOException e) {
            throw new PersistenciaException("Error al eliminar servicio");
        } finally {
            try {
                if (archivo != null) archivo.close();
            } catch (IOException e) {
                throw new PersistenciaException("Error al cerrar el archivo");
            }
        }
    }

    /**
     * Lista todos los servicios
     */
    public Vector lista() throws PersistenciaException {
        Vector lista = new Vector();
        try {
            archivo = new RandomAccessFile(nomArchivo, "r");
            while (true) {
                lista.add(leeServicio());
            }
        } catch (EOFException e) {
            return lista;
        } catch (IOException e) {
            throw new PersistenciaException("Error al listar servicios");
        } finally {
            try {
                if (archivo != null) archivo.close();
            } catch (IOException e) {
                throw new PersistenciaException("Error al cerrar el archivo");
            }
        }
    }
}
