package com.pe.automotriz_helene_back.dto.marca;

import com.pe.automotriz_helene_back.model.Marca;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MarcaResponseDTO {

    private Long id;
    private String nombre;
    private Boolean enabled;

    public MarcaResponseDTO(Marca marca) {
        this.id = marca.getId();
        this.nombre = marca.getNombre();
        this.enabled = marca.getEnabled();
    }

}
