package com.pe.automotriz_helene_back.dto.tipoProducto;

import com.pe.automotriz_helene_back.model.Marca;
import com.pe.automotriz_helene_back.model.TipoProducto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@AllArgsConstructor
@RequiredArgsConstructor
public class TipoProductoResponseDTO {

    private Long id;
    private String nombre;
    private Boolean enabled;

    public TipoProductoResponseDTO(TipoProducto tipoProducto) {
        this.id = tipoProducto.getId();
        this.nombre = tipoProducto.getNombre();
        this.enabled = tipoProducto.getEnabled();
    }

}
