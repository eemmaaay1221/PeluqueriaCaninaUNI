/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package interfaces;
import excepciones.PersistenciaException;
/**
 *
 * @author 2018i732gb1tb
 * @param <T>
 */
public interface ICrud<T> {

    void agregar(T t) throws PersistenciaException;

    boolean eliminar(int id) throws PersistenciaException;

    T buscar(int id) throws PersistenciaException;

    T[] listar();
}