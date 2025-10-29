package com.pe.automotriz_helene_back.dto.asistencia;

import com.pe.automotriz_helene_back.model.Asistencia;
import com.pe.automotriz_helene_back.model.enun.EstadoAsistencia;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@RequiredArgsConstructor
public class AsistenciaResponseDTO {
    private Long id;
    private String nombreUsuario;
    private LocalDateTime horaEntrada;
    private String estado;
    private String mensaje;

    public AsistenciaResponseDTO(Asistencia asistencia) {
        this.id = asistencia.getId();
        this.nombreUsuario = asistencia.getUser().getNombre();
        this.horaEntrada = asistencia.getHoraEntrada();
        this.estado = asistencia.getEstado().name();

        if (asistencia.getEstado() == EstadoAsistencia.PRESENTE) {
            this.mensaje = "¡Asistencia registrada a tiempo!";
        } else {
            this.mensaje = "Asistencia registrada con tardanza";
        }
    }
}
