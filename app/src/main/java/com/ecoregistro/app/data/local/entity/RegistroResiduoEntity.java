package com.ecoregistro.app.data.local.entity;

public class RegistroResiduoEntity {

    private int id;
    private int usuarioId;
    private String lugar;
    private String fecha;
    private double pesoTotalKg;
    private String fotoUri;
    private int estadoSync;
    private String fechaCreacion;

    public RegistroResiduoEntity() {
    }

    public RegistroResiduoEntity(int id, int usuarioId, String lugar, String fecha,
                                 double pesoTotalKg, String fotoUri, int estadoSync,
                                 String fechaCreacion) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.lugar = lugar;
        this.fecha = fecha;
        this.pesoTotalKg = pesoTotalKg;
        this.fotoUri = fotoUri;
        this.estadoSync = estadoSync;
        this.fechaCreacion = fechaCreacion;
    }

    public RegistroResiduoEntity(int usuarioId, String lugar, String fecha,
                                 double pesoTotalKg, String fotoUri, int estadoSync,
                                 String fechaCreacion) {
        this.usuarioId = usuarioId;
        this.lugar = lugar;
        this.fecha = fecha;
        this.pesoTotalKg = pesoTotalKg;
        this.fotoUri = fotoUri;
        this.estadoSync = estadoSync;
        this.fechaCreacion = fechaCreacion;
    }

    public int getId() {
        return id;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public String getLugar() {
        return lugar;
    }

    public String getFecha() {
        return fecha;
    }

    public double getPesoTotalKg() {
        return pesoTotalKg;
    }

    public String getFotoUri() {
        return fotoUri;
    }

    public int getEstadoSync() {
        return estadoSync;
    }

    public String getFechaCreacion() {
        return fechaCreacion;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }

    public void setLugar(String lugar) {
        this.lugar = lugar;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public void setPesoTotalKg(double pesoTotalKg) {
        this.pesoTotalKg = pesoTotalKg;
    }

    public void setFotoUri(String fotoUri) {
        this.fotoUri = fotoUri;
    }

    public void setEstadoSync(int estadoSync) {
        this.estadoSync = estadoSync;
    }

    public void setFechaCreacion(String fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}