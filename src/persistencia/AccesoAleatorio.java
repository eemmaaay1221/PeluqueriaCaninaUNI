/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*
 * AccesoAleatorio.java
 * Creada el 15 de septiembre de 2007, 12:21 PM
 */
package persistencia;

import java.io.*;

/**
 * Esta clase contiene rutinas para trabajar con archivos de acceso aleatorio
 *
 * @author mdomitsu
 */
public class AccesoAleatorio {

    protected RandomAccessFile archivo;
    protected String nomArchivo;
    protected int tamRegistro;
    protected byte blancos[];

    /**
     * Constructor de la clase.
     * Establece el nombre del archivo, el tamaño de cada registro
     * y crea un arreglo de bytes en ceros para borrar un registro
     *
     * @param nomArchivo Nombre del archivo
     * @param tamRegistro Tamaño del registro
     */
    public AccesoAleatorio(String nomArchivo, int tamRegistro) {
        this.nomArchivo = nomArchivo;
        this.tamRegistro = tamRegistro;

        // Crea un arreglo de bytes en ceros
        blancos = new byte[tamRegistro];
        for (int i = 0; i < tamRegistro; i++) {
            blancos[i] = 0;
        }
    }

    /**
     * Lee una secuencia de caracteres de un archivo de acceso aleatorio
     * y los regresa en un String
     *
     * @param tam Número de caracteres a leer del archivo
     * @return Un String con los caracteres leídos
     * @throws IOException Si hay un error de entrada o salida
     */
    public String leeString(int tam) throws IOException {
        char cadena[] = new char[tam];

        // Lee tam caracteres del archivo
        for (int i = 0; i < tam; i++) {
            cadena[i] = archivo.readChar();
        }

        // Convierte el arreglo en String
        String sCadena = new String(cadena);

        // Reemplaza caracteres nulos por espacios
        sCadena = sCadena.replace('\u0000', ' ');

        // Elimina espacios en blanco
        sCadena = sCadena.trim();

        return sCadena;
    }

    /**
     * Escribe una secuencia de caracteres en un archivo
     *
     * @param sCadena String con los caracteres a escribir
     * @param tam Número de caracteres a escribir
     * @throws IOException Si hay un error de entrada o salida
     */
    public void escribeString(String sCadena, int tam) throws IOException {
        StringBuffer cadena;

        if (sCadena != null) {
            cadena = new StringBuffer(sCadena);
        } else {
            cadena = new StringBuffer(tam);
        }

        // Ajusta el tamaño
        cadena.setLength(tam);

        // Escribe la cadena
        archivo.writeChars(cadena.toString());
    }

    /**
     * ✅ NUEVO: Lee fecha como String "DD/MM/YYYY"
     */
    public String leeFechaString() throws IOException {
        return leeString(10); // "DD/MM/YYYY"
    }

    /**
     * ✅ NUEVO: Escribe fecha como String "DD/MM/YYYY"
     */
    public void escribeFechaString(String fecha) throws IOException {
        escribeString(fecha, 10);
    }

    /**
     * Escribe un registro con tamRegistro bytes en 0
     *
     * @throws IOException Si hay un error de entrada o salida
     */
    public void borraRegistro() throws IOException {
        archivo.write(blancos);
    }

    /**
     * Verifica si un registro contiene solo ceros
     *
     * @param registro Arreglo de bytes
     * @return true si está borrado, false si no
     */
    public boolean estaRegistroBorrado(byte registro[]) {
        for (int i = 0; i < tamRegistro; i++) {
            if (registro[i] != 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * Elimina físicamente los registros borrados del archivo
     *
     * @throws IOException Si hay un error de entrada o salida
     */
    public void empaca() throws IOException {
        byte registro[] = new byte[tamRegistro];
        int registrosBorrados = 0;

        int numRegistros = (int) archivo.length() / tamRegistro;

        for (int i = 0; i < numRegistros; i++) {
            archivo.seek(i * tamRegistro);
            archivo.read(registro);

            if (estaRegistroBorrado(registro)) {
                for (int j = i; j < numRegistros - 1; j++) {
                    archivo.seek((j + 1) * tamRegistro);
                    archivo.read(registro);

                    archivo.seek(j * tamRegistro);
                    archivo.write(registro);
                }

                numRegistros--;
                registrosBorrados++;
                i--; // vuelve a revisar la posición actual
            }
        }

        archivo.setLength(
            archivo.length() - registrosBorrados * tamRegistro
        );
    }
}
