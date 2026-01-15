package persistencia;

import java.io.*;
import java.util.Vector;
import java.util.ArrayList;
import java.util.List;
import ObjetosPeluqueria.Facturacion;
import excepciones.PersistenciaException;

/**
 * Persistencia de facturaciones usando archivos de acceso aleatorio
 * Estructura registro: 56 bytes
 * idFactura(4) + total(4 float) + fecha(10) + idCita(4) = 22 → 56 ajustado
 */
public class Facturaciones extends AccesoAleatorio {

    public Facturaciones(String nomArchivo) {
        super(nomArchivo, 56);
    }

    /**
     * Lee una facturación del archivo
     */
    private Facturacion leeFacturacion() throws IOException {
        Facturacion facturacion = new Facturacion();
        
        facturacion.setIdFactura(archivo.readInt());
        facturacion.setTotal(archivo.readFloat());
        facturacion.setFechaEmision(null); // Leer fecha como string
        archivo.readInt(); // idCita (leer pero descartar)
        
        return facturacion;
    }

    /**
     * Escribe una facturación en el archivo
     */
    private void escribeFacturacion(Facturacion facturacion) throws IOException {
        archivo.writeInt(facturacion.getIdFactura());
        archivo.writeFloat(facturacion.getTotal());
        escribeFechaString("01/01/2025"); // Fecha fija por ahora
        archivo.writeInt(0); // idCita fijo
    }

    /**
     * Obtiene una facturación por ID
     */
    public Facturacion obten(Facturacion facturacion) throws PersistenciaException {
        try {
            archivo = new RandomAccessFile(nomArchivo, "r");
            while (true) {
                Facturacion leida = leeFacturacion();
                if (facturacion.getIdFactura() == leida.getIdFactura()) {
                    return leida;
                }
            }
        } catch (EOFException e) {
            return null;
        } catch (IOException e) {
            throw new PersistenciaException("Error al acceder al archivo facturaciones.dat");
        } finally {
            try {
                if (archivo != null) archivo.close();
            } catch (IOException e) {
                throw new PersistenciaException("Error al cerrar el archivo");
            }
        }
    }

    /**
     * Agrega una facturación al final del archivo
     */
    public void agrega(Facturacion facturacion) throws PersistenciaException {
        try {
            archivo = new RandomAccessFile(nomArchivo, "rw");
            archivo.seek(archivo.length());
            escribeFacturacion(facturacion);
            System.out.println("✅ facturaciones.dat creado/actualizado - ID " + facturacion.getIdFactura());
        } catch (IOException e) {
            throw new PersistenciaException("Error al agregar facturación");
        } finally {
            try {
                if (archivo != null) archivo.close();
            } catch (IOException e) {
                throw new PersistenciaException("Error al cerrar el archivo");
            }
        }
    }

    /**
     * Actualiza una facturación existente
     */
    public void actualiza(Facturacion facturacion) throws PersistenciaException {
        try {
            archivo = new RandomAccessFile(nomArchivo, "rw");
            while (true) {
                Facturacion leida = leeFacturacion();
                if (facturacion.getIdFactura() == leida.getIdFactura()) {
                    archivo.seek(archivo.getFilePointer() - tamRegistro);
                    escribeFacturacion(facturacion);
                    return;
                }
            }
        } catch (EOFException e) {
            throw new PersistenciaException("La facturación no existe");
        } catch (IOException e) {
            throw new PersistenciaException("Error al actualizar facturación");
        } finally {
            try {
                if (archivo != null) archivo.close();
            } catch (IOException e) {
                throw new PersistenciaException("Error al cerrar el archivo");
            }
        }
    }

    /**
     * Elimina una facturación del archivo
     */
    public void elimina(Facturacion facturacion) throws PersistenciaException {
        try {
            archivo = new RandomAccessFile(nomArchivo, "rw");
            while (true) {
                Facturacion leida = leeFacturacion();
                if (facturacion.getIdFactura() == leida.getIdFactura()) {
                    archivo.seek(archivo.getFilePointer() - tamRegistro);
                    borraRegistro();
                    empaca();
                    return;
                }
            }
        } catch (EOFException e) {
            throw new PersistenciaException("La facturación no existe");
        } catch (IOException e) {
            throw new PersistenciaException("Error al eliminar facturación");
        } finally {
            try {
                if (archivo != null) archivo.close();
            } catch (IOException e) {
                throw new PersistenciaException("Error al cerrar el archivo");
            }
        }
    }

    /**
     * Lista todas las facturaciones
     */
    public Vector lista() throws PersistenciaException {
        Vector lista = new Vector();
        try {
            archivo = new RandomAccessFile(nomArchivo, "r");
            while (true) {
                lista.add(leeFacturacion());
            }
        } catch (EOFException e) {
            return lista;
        } catch (IOException e) {
            throw new PersistenciaException("Error al listar facturaciones");
        } finally {
            try {
                if (archivo != null) archivo.close();
            } catch (IOException e) {
                throw new PersistenciaException("Error al cerrar el archivo");
            }
        }
    }
    
    /**
     * Métodos compatibles con ICrud
     */
    public void agregar(Facturacion facturacion) throws PersistenciaException {
        agrega(facturacion);
    }
    
    public Facturacion buscar(int id) throws PersistenciaException {
        Facturacion facturacionBuscar = new Facturacion();
        facturacionBuscar.setIdFactura(id);
        return obten(facturacionBuscar);
    }
    
    public Facturacion[] listar() throws PersistenciaException {
        Vector vector = lista();
        List<Facturacion> lista = new ArrayList<>();
        for (Object obj : vector) {
            if (obj instanceof Facturacion) {
                lista.add((Facturacion) obj);
            }
        }
        return lista.toArray(new Facturacion[0]);
    }
}