package com.pe.automotriz_helene_back.dto.categoria;

import com.pe.automotriz_helene_back.model.Categoria;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@AllArgsConstructor
@RequiredArgsConstructor
public class CategoriaResponseDTO {

    private Long id;
    private String nombre;
    private Boolean enabled;

    public CategoriaResponseDTO(Categoria categoria) {
        this.id = categoria.getId();
        this.nombre = categoria.getNombre();
        this.enabled = categoria.getEnabled();
    }

}
