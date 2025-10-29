package com.pe.automotriz_helene_back.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponseDTO {

    private Long id;
    private String nombre;
    private String email;
    private String imagenOriginal;
    private Set<String> roles;
    private String token;
    private String message;

}
