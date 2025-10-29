package com.pe.automotriz_helene_back.dto.user;

import com.pe.automotriz_helene_back.model.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserResponseDTO {

    private Long id;
    private String nombre;
    private String email;
    private String dni;
    private Boolean enabled;
    private Set<String> roles;
    private LocalDateTime fechaCreacion;
    private String imagenOriginal;

    public UserResponseDTO(User user) {
        this.id = user.getId();
        this.nombre = user.getNombre();
        this.email = user.getEmail();
        this.dni = user.getDni();
        this.enabled = user.getEnabled();
        this.roles = user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());
        this.fechaCreacion = user.getFechaCreacion();
        this.imagenOriginal = user.getImagenOriginal();
    }

}
