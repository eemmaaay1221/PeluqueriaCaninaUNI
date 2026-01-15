/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ObjetosServicio;

/**
 *
 * @author 2018i732gb1tb
 */
public class GeneradorID {

    private static int contador = 1;

    public static int generarID() {
        return contador++;
    }
}
