/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package excepciones;

/**
 *
 * @author 2018i732gb1tb
 */
public class FachadaException extends Exception {

    public FachadaException() {
        super();
    }

    public FachadaException(String mensaje) {
        super(mensaje);
    }

    public FachadaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}