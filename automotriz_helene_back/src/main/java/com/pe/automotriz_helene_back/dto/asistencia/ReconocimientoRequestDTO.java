package com.pe.automotriz_helene_back.dto.asistencia;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class ReconocimientoRequestDTO {
    @NotBlank(message = "La imagen es obligatoria")
    private String imagen;

    private boolean verificarParpadeo = false;
}
