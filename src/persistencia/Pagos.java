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
 * Persistencia de pagos usando archivos de acceso aleatorio
 * Estructura registro: 72 bytes
 * idPago(4) + idFactura(4) + metodo(10 chars=20) + monto(4 float) + fecha(10) = 38 → 72 ajustado
 */
public class Pagos extends AccesoAleatorio {

    public Pagos(String nomArchivo) {
        super(nomArchivo, 72);
    }

    /**
     * Lee un pago del archivo
     */
    private Pago leePago() throws IOException {
        Pago pago = new Pago();
        
        pago.setIdPago(archivo.readInt());
        archivo.readInt(); // idFactura (leer pero descartar)
        pago.setMetodoPago(leeString(10));
        pago.setMonto(archivo.readFloat());  // ✅ CAMBIADO: readFloat
        pago.setFechaPago(null); 
        
        return pago;
    }

    /**
     * Escribe un pago en el archivo
     */
    private void escribePago(Pago pago) throws IOException {
        archivo.writeInt(pago.getIdPago());
        archivo.writeInt(0); // idFactura fijo
        escribeString(pago.getMetodoPago() != null ? pago.getMetodoPago() : "EFECTIVO", 10);
        archivo.writeFloat(pago.getMonto() != 0 ? pago.getMonto() : 25.0f); // ✅ CAMBIADO: writeFloat
        escribeFechaString("01/01/2025"); // ✅ CAMBIADO: String fija
    }

    /**
     * Obtiene un pago por ID
     */
    public Pago obten(Pago pago) throws PersistenciaException {
        try {
            archivo = new RandomAccessFile(nomArchivo, "r");
            while (true) {
                Pago leido = leePago();
                if (pago.getIdPago() == leido.getIdPago()) {
                    return leido;
                }
            }
        } catch (EOFException e) {
            return null;
        } catch (IOException e) {
            throw new PersistenciaException("Error al acceder al archivo pagos.dat");
        } finally {
            try {
                if (archivo != null) archivo.close();
            } catch (IOException e) {
                throw new PersistenciaException("Error al cerrar el archivo");
            }
        }
    }

    /**
     * Agrega un pago al final del archivo
     */
    public void agrega(Pago pago) throws PersistenciaException {
        try {
            archivo = new RandomAccessFile(nomArchivo, "rw");
            archivo.seek(archivo.length());
            escribePago(pago);
            System.out.println("✅ pagos.dat creado/actualizado");
        } catch (IOException e) {
            throw new PersistenciaException("Error al agregar pago");
        } finally {
            try {
                if (archivo != null) archivo.close();
            } catch (IOException e) {
                throw new PersistenciaException("Error al cerrar el archivo");
            }
        }
    }

    /**
     * Actualiza un pago existente
     */
    public void actualiza(Pago pago) throws PersistenciaException {
        try {
            archivo = new RandomAccessFile(nomArchivo, "rw");
            while (true) {
                Pago leido = leePago();
                if (pago.getIdPago() == leido.getIdPago()) {
                    archivo.seek(archivo.getFilePointer() - tamRegistro);
                    escribePago(pago);
                    return;
                }
            }
        } catch (EOFException e) {
            throw new PersistenciaException("El pago no existe");
        } catch (IOException e) {
            throw new PersistenciaException("Error al actualizar pago");
        } finally {
            try {
                if (archivo != null) archivo.close();
            } catch (IOException e) {
                throw new PersistenciaException("Error al cerrar el archivo");
            }
        }
    }

    /**
     * Elimina un pago del archivo
     */
    public void elimina(Pago pago) throws PersistenciaException {
        try {
            archivo = new RandomAccessFile(nomArchivo, "rw");
            while (true) {
                Pago leido = leePago();
                if (pago.getIdPago() == leido.getIdPago()) {
                    archivo.seek(archivo.getFilePointer() - tamRegistro);
                    borraRegistro();
                    empaca();
                    return;
                }
            }
        } catch (EOFException e) {
            throw new PersistenciaException("El pago no existe");
        } catch (IOException e) {
            throw new PersistenciaException("Error al eliminar pago");
        } finally {
            try {
                if (archivo != null) archivo.close();
            } catch (IOException e) {
                throw new PersistenciaException("Error al cerrar el archivo");
            }
        }
    }

    /**
     * Lista todos los pagos
     */
    public Vector lista() throws PersistenciaException {
        Vector lista = new Vector();
        try {
            archivo = new RandomAccessFile(nomArchivo, "r");
            while (true) {
                lista.add(leePago());
            }
        } catch (EOFException e) {
            return lista;
        } catch (IOException e) {
            throw new PersistenciaException("Error al listar pagos");
        } finally {
            try {
                if (archivo != null) archivo.close();
            } catch (IOException e) {
                throw new PersistenciaException("Error al cerrar el archivo");
            }
        }
    }
}
