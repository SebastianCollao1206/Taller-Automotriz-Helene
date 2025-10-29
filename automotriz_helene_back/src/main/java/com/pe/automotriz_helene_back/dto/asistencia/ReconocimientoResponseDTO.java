package com.pe.automotriz_helene_back.dto.asistencia;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class ReconocimientoResponseDTO {
    private boolean success;
    private Long userId;
    private String nombre;
    private String email;
    private Double confianza;
    private Boolean parpadeoDetectado;
    private String mensaje;
}
