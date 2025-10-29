package com.pe.automotriz_helene_back.dto.unidadMedida;

import com.pe.automotriz_helene_back.model.UnidadMedida;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@AllArgsConstructor
@RequiredArgsConstructor
public class UnidadMedidaResponseDTO {

    private Long id;
    private String nombre;
    private Boolean enabled;

    public UnidadMedidaResponseDTO(UnidadMedida unidadMedida) {
        this.id = unidadMedida.getId();
        this.nombre = unidadMedida.getNombre();
        this.enabled = unidadMedida.getEnabled();
    }

}
