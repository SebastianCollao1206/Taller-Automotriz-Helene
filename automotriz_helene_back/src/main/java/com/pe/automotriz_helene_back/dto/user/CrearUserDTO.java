package com.pe.automotriz_helene_back.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.Set;

@Data
@AllArgsConstructor
@RequiredArgsConstructor
public class CrearUserDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe de tener entre 2 y 100 caracteres")
    private String nombre;

    @NotBlank(message = "El correo es requerido")
    @Email(message = "El correo debe de tener un formato valido")
    @Size(max = 100, message = "El correo no puede superar los 100 caracteres")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 6, message = "La contraseña debe de tener mínimo 6 caracteres")
    private String password;

    @NotBlank(message = "El DNI es requerido")
    @Size(min = 8, max = 8, message = "El DNI debe de tener 8 caracteres")
    private String dni;

    @NotEmpty(message = "Debe asignar al menos un rol")
    private Set<Long> roleIds;

}
