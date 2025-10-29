package com.pe.automotriz_helene_back.model.enun;

public enum EstadoAsistencia {

    PRESENTE("Presente"),
    TARDANZA("Tardanza"),
    FALTA("Falto");

    private String value;
    EstadoAsistencia(String value){
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
