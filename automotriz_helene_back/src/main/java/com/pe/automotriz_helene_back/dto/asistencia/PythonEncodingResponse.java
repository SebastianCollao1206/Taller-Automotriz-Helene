package com.pe.automotriz_helene_back.dto.asistencia;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class PythonEncodingResponse {
    private Boolean success;
    private List<Double> encoding;
    private String mensaje;
}
