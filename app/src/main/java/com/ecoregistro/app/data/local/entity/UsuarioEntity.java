package com.ecoregistro.app.data.local.entity;

public class UsuarioEntity {

    private int id;
    private String dni;
    private String nombre;
    private String password;
    private int activo;

    public UsuarioEntity() {
    }

    public UsuarioEntity(int id, String dni, String nombre, String password, int activo) {
        this.id = id;
        this.dni = dni;
        this.nombre = nombre;
        this.password = password;
        this.activo = activo;
    }

    public UsuarioEntity(String dni, String nombre, String password, int activo) {
        this.dni = dni;
        this.nombre = nombre;
        this.password = password;
        this.activo = activo;
    }

    public int getId() {
        return id;
    }

    public String getDni() {
        return dni;
    }

    public String getNombre() {
        return nombre;
    }

    public String getPassword() {
        return password;
    }

    public int getActivo() {
        return activo;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setActivo(int activo) {
        this.activo = activo;
    }
}