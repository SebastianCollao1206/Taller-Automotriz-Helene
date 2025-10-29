package com.pe.automotriz_helene_back.dto.proveedor;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProveedorResponseDTO {

    private Long id;
    private String nombre;
    private String telefono;
    private String email;
    private String direccion;
    private String ruc;
    private Boolean enabled;
    private java.time.LocalDateTime fechaCreacion;

    public ProveedorResponseDTO(com.pe.automotriz_helene_back.model.Proveedor proveedor) {
        this.id = proveedor.getId();
        this.nombre = proveedor.getNombre();
        this.telefono = proveedor.getTelefono();
        this.email = proveedor.getEmail();
        this.direccion = proveedor.getDireccion();
        this.ruc = proveedor.getRuc();
        this.enabled = proveedor.getEnabled();
        this.fechaCreacion = proveedor.getFechaCreacion();
    }

}
