package com.pe.automotriz_helene_back.model.enun;

public enum RoleName {

    ROLE_ADMIN("Administrador"),
    ROLE_SELLER("Vendedor"),
    ROLE_MANAGER("Gerente"),
    ROLE_EMPLOYEE("Empleado"),
    ROLE_SUPERVISOR("Supervisor");

    private String value;

    private RoleName(String value){
        this.value =  value;
    }

    public String getValue(){
        return value;
    }

}
