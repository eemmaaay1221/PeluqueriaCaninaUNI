/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ObjetosServicio;

/**
 *
 * @author 2018i732gb1tb
 */
public class Validaciones {

    public static boolean textoVacio(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean numeroPositivo(float n) {
        return n > 0;
    }

    public static boolean emailValido(String email) {
        return email.contains("@") && email.contains(".");
    }
}
