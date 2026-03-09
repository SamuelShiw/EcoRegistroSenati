package com.ecoregistro.app.data.local.entity;

public class RegistroTipoResiduoEntity {

    private int id;
    private int registroId;
    private int tipoResiduoId;

    public RegistroTipoResiduoEntity() {
    }

    public RegistroTipoResiduoEntity(int id, int registroId, int tipoResiduoId) {
        this.id = id;
        this.registroId = registroId;
        this.tipoResiduoId = tipoResiduoId;
    }

    public RegistroTipoResiduoEntity(int registroId, int tipoResiduoId) {
        this.registroId = registroId;
        this.tipoResiduoId = tipoResiduoId;
    }

    public int getId() {
        return id;
    }

    public int getRegistroId() {
        return registroId;
    }

    public int getTipoResiduoId() {
        return tipoResiduoId;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setRegistroId(int registroId) {
        this.registroId = registroId;
    }

    public void setTipoResiduoId(int tipoResiduoId) {
        this.tipoResiduoId = tipoResiduoId;
    }
}