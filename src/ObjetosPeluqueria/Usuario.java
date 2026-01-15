/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ObjetosPeluqueria;

import interfaces.IAutenticable;
import interfaces.IEntidad;

/**
 * Representa a un usuario del sistema, incluyendo credenciales de acceso,
 * rol asignado y vínculo opcional con un cliente.
 * La funcion principal de esta clase es la autenticacion del usuario
 * (su validacion).
 */
public class Usuario implements IEntidad, IAutenticable {

    private int idUsuario;
    private String username;
    private String password;
    private String rol;
    private Cliente cliente;

    public Usuario() {

    }

    public Usuario(int idUsuario, String username, String password, String rol) {
        this.idUsuario = idUsuario;
        this.username = username;
        this.password = password;
        this.rol = rol;
    }

    @Override
    public int getId() {
        return this.idUsuario;
    }

    @Override
    public void setId(int id) {
        this.idUsuario = id;
    }

    @Override
    public boolean validarCredenciales(String user, String pass) {
        return username.equals(user) && password.equals(pass);
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public String getUsername() {
        return username;
    }
    public String getPassword() {
        return password;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRol() {
        return rol;
    }
    public void setRol(String rol) {
        this.rol = rol;
    }

    public Cliente getCliente() {
        return cliente;
    }
    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

}